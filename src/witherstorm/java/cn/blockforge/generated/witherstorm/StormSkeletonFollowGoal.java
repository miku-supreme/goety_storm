package cn.blockforge.generated.witherstorm;

import cn.blockforge.generated.goetysupreme.util.MinionGroundPlacement;
import com.Polarice3.Goety.api.entities.ally.IServant;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

public final class StormSkeletonFollowGoal<T extends Mob & IServant> extends Goal {

    public static final double FOLLOW_RANGE = 48.0D;

    public static final double START_DISTANCE = 32.0D;

    public static final double STOP_DISTANCE = 16.0D;

    public static final double DEFAULT_FOLLOW_RANGE = 16.0D;
    public static final double DEFAULT_START_DISTANCE = 10.0D;
    public static final double DEFAULT_STOP_DISTANCE = 2.0D;

    private static final double FLYING_HEIGHT = 3.0D;

    private static final int RECALC_INTERVAL = 10;

    private static final int TELEPORT_ATTEMPTS = 8;

    private static final double WANDER_RADIUS_MIN = 4.0D;
    private static final double WANDER_RADIUS_MAX = 20.0D;

    private static final int WANDER_PAUSE_MIN = 40;
    private static final int WANDER_PAUSE_SPAN = 60;

    private static final int WANDER_TIMEOUT = 200;

    private static final double WANDER_ARRIVE_SQR = 4.0D;

    private static final int WANDER_ATTEMPTS = 10;

    private final T minion;

    private final LivingEntity summoner;
    private LivingEntity owner;
    private int recalcPath;

    private double followRange = DEFAULT_FOLLOW_RANGE;
    private double startDistance = DEFAULT_START_DISTANCE;
    private double stopDistance = DEFAULT_STOP_DISTANCE;

    private boolean chasing;

    private int wanderPause;

    private int wanderTicks;

    private boolean hasWanderTarget;
    private double wanderX;
    private double wanderY;
    private double wanderZ;

    public StormSkeletonFollowGoal(T minion, LivingEntity summoner) {
        this.minion = minion;
        this.summoner = summoner;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public static <T extends Mob & IServant> void attach(T minion, LivingEntity summoner) {
        boolean already = minion.goalSelector.getAvailableGoals().stream()
                .anyMatch(wrapped -> wrapped.getGoal() instanceof StormSkeletonFollowGoal);
        if (!already) {
            minion.goalSelector.addGoal(4, new StormSkeletonFollowGoal<>(minion, summoner));
        }
    }

    public static double followRangeFor(LivingEntity owner) {
        if (owner instanceof WitherStormEntity || owner instanceof CommandBlockWitherEntity) {
            return FOLLOW_RANGE;
        }
        return DEFAULT_FOLLOW_RANGE;
    }

    @Override
    public boolean canUse() {
        LivingEntity candidate = minion.getTrueOwner();
        if (candidate == null || !candidate.isAlive() || candidate.isSpectator()
                || !minion.isFollowing() || minion.isCommanded() || minion.getTarget() != null) {
            return false;
        }
        this.applyOwnerRange(this.summoner != null ? this.summoner : candidate);
        this.owner = candidate;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.owner != null && this.owner.isAlive() && this.minion.isFollowing()
                && !this.minion.isCommanded() && this.minion.getTarget() == null;
    }

    private double followDistanceSqr(LivingEntity target) {
        return this.minion.distanceToSqr(target.getX(), this.minion.getY(), target.getZ());
    }

    private void applyOwnerRange(LivingEntity candidate) {
        if (candidate instanceof WitherStormEntity || candidate instanceof CommandBlockWitherEntity) {
            followRange = FOLLOW_RANGE;
            startDistance = START_DISTANCE;
            stopDistance = STOP_DISTANCE;
            return;
        }
        followRange = DEFAULT_FOLLOW_RANGE;
        startDistance = DEFAULT_START_DISTANCE;
        stopDistance = DEFAULT_STOP_DISTANCE;
    }

    @Override
    public void start() {
        this.recalcPath = 0;
        this.chasing = false;
        this.wanderPause = 0;
        this.wanderTicks = 0;
        this.hasWanderTarget = false;
    }

    @Override
    public void stop() {
        this.owner = null;
        this.chasing = false;
        this.hasWanderTarget = false;
        this.minion.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (this.owner == null) {
            return;
        }
        double distanceSqr = followDistanceSqr(this.owner);

        if (this.chasing) {
            if (distanceSqr <= stopDistance * stopDistance) {
                enterWander();
            }
        } else if (distanceSqr > startDistance * startDistance) {
            this.chasing = true;
            this.hasWanderTarget = false;
            this.recalcPath = 0;
            this.minion.getNavigation().stop();
        }

        if (this.chasing) {
            this.minion.getLookControl().setLookAt(this.owner, 10.0F, this.minion.getMaxHeadXRot());
            tickChase(distanceSqr);
        } else {
            tickWander();
        }
    }

    private void tickChase(double distanceSqr) {
        if (--this.recalcPath > 0) {
            return;
        }
        this.recalcPath = RECALC_INTERVAL;
        if (distanceSqr > followRange * followRange && this.teleportUnderOwner()) {
            enterWander();
            return;
        }
        Vec3 target = this.navigationTarget();
        this.minion.getNavigation().moveTo(target.x, target.y, target.z, 1.0D);
    }

    private void enterWander() {
        this.chasing = false;
        this.hasWanderTarget = false;
        this.wanderTicks = 0;
        this.wanderPause = 10 + this.minion.getRandom().nextInt(20);
        this.minion.getNavigation().stop();
    }

    private void tickWander() {
        if (this.wanderPause > 0) {
            --this.wanderPause;
            return;
        }
        if (!this.hasWanderTarget) {
            if (this.pickWanderTarget()) {
                this.hasWanderTarget = true;
                this.wanderTicks = 0;
                this.minion.getNavigation().moveTo(this.wanderX, this.wanderY, this.wanderZ, 0.9D);
            } else {
                this.wanderPause = 20;
            }
            return;
        }
        ++this.wanderTicks;
        boolean arrived = this.minion.distanceToSqr(this.wanderX, this.minion.getY(), this.wanderZ)
                <= WANDER_ARRIVE_SQR;
        if (arrived || this.wanderTicks >= WANDER_TIMEOUT
                || this.minion.getNavigation().isDone()) {
            this.hasWanderTarget = false;
            this.wanderPause = WANDER_PAUSE_MIN + this.minion.getRandom().nextInt(WANDER_PAUSE_SPAN);
            this.minion.getNavigation().stop();
            return;
        }
        if (this.wanderTicks % RECALC_INTERVAL == 0) {
            this.minion.getNavigation().moveTo(this.wanderX, this.wanderY, this.wanderZ, 0.9D);
        }
    }

    private double wanderRadiusMax() {
        return Math.max(WANDER_RADIUS_MIN + 1.0D,
                Math.min(WANDER_RADIUS_MAX, this.stopDistance));
    }

    private boolean pickWanderTarget() {
        if (!(this.minion.level() instanceof ServerLevel level)) {
            return false;
        }
        for (int attempt = 0; attempt < WANDER_ATTEMPTS; ++attempt) {
            double angle = this.minion.getRandom().nextDouble() * Math.PI * 2.0D;
            double maxRadius = this.wanderRadiusMax();
            double radius = WANDER_RADIUS_MIN
                    + this.minion.getRandom().nextDouble() * (maxRadius - WANDER_RADIUS_MIN);
            double x = this.owner.getX() + Math.cos(angle) * radius;
            double z = this.owner.getZ() + Math.sin(angle) * radius;
            int feetY = (int) Math.floor(MinionGroundPlacement.groundFeetY(level, x, z,
                    this.owner.getY(), MinionGroundPlacement.SKELETON_CLEARANCE));
            if (!MinionGroundPlacement.isStandable(level, x, z, feetY,
                    MinionGroundPlacement.SKELETON_CLEARANCE)) {
                continue;
            }
            this.wanderX = x;
            this.wanderY = feetY;
            this.wanderZ = z;
            return true;
        }
        return false;
    }

    private Vec3 navigationTarget() {
        if (this.owner.getY() - this.minion.getY() > FLYING_HEIGHT) {
            return new Vec3(this.owner.getX(), this.minion.getY(), this.owner.getZ());
        }
        return this.owner.position();
    }

    private boolean teleportUnderOwner() {
        if (!(this.minion.level() instanceof ServerLevel level)) {
            return false;
        }
        for (int attempt = 0; attempt < TELEPORT_ATTEMPTS; ++attempt) {
            double radius = attempt == 0 ? 0.0D
                    : 1.0D + this.minion.getRandom().nextDouble() * 2.0D;
            double angle = this.minion.getRandom().nextDouble() * Math.PI * 2.0D;
            double x = this.owner.getX() + Math.cos(angle) * radius;
            double z = this.owner.getZ() + Math.sin(angle) * radius;
            int feetY = (int) Math.floor(MinionGroundPlacement.groundFeetY(level, x, z,
                    this.owner.getY(), MinionGroundPlacement.SKELETON_CLEARANCE));
            if (!MinionGroundPlacement.isStandable(level, x, z, feetY,
                    MinionGroundPlacement.SKELETON_CLEARANCE)) {
                continue;
            }
            this.minion.teleportTo(x, feetY, z);
            this.minion.getNavigation().stop();
            return true;
        }
        return false;
    }
}
