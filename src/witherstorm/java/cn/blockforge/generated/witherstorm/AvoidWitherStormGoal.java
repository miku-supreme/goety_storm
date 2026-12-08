package cn.blockforge.generated.witherstorm;

import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class AvoidWitherStormGoal extends Goal {

    private final PathfinderMob mob;
    private final float avoidDistance;
    private final double farSpeed;
    private final double nearSpeed;

    @Nullable
    private WitherStormEntity toAvoid;
    @Nullable
    private Path path;

    public AvoidWitherStormGoal(PathfinderMob mob, float avoidDistance, double farSpeed, double nearSpeed) {
        this.mob = mob;
        this.avoidDistance = avoidDistance;
        this.farSpeed = farSpeed;
        this.nearSpeed = nearSpeed;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        List<WitherStormEntity> storms = this.mob.level().getEntitiesOfClass(WitherStormEntity.class,
                this.mob.getBoundingBox().inflate(this.avoidDistance, this.avoidDistance, this.avoidDistance),
                storm -> storm.isAlive() && this.mob.hasLineOfSight(storm)
                        && !this.mob.isAlliedTo(storm)
                        && !WitherStormAllies.isAllyOf(storm.getTrueOwner(), this.mob));
        if (storms.isEmpty()) {
            return false;
        }
        this.toAvoid = storms.get(0);
        Vec3 away = DefaultRandomPos.getPosAway(this.mob, 16, 7, this.toAvoid.position());
        if (away == null) {
            return false;
        }
        if (!this.mob.getNavigation().isDone()) {
            return false;
        }
        if (!this.toAvoid.isAlive()) {
            return false;
        }
        if (this.toAvoid.distanceToSqr(away.x, away.y, away.z) < this.toAvoid.distanceToSqr(this.mob)) {
            return false;
        }
        this.path = this.mob.getNavigation().createPath(away.x, away.y, away.z, 0);
        return this.path != null;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.mob.getNavigation().isDone() && this.toAvoid != null && this.toAvoid.isAlive();
    }

    @Override
    public void start() {
        this.mob.getNavigation().moveTo(this.path, this.farSpeed);
    }

    @Override
    public void stop() {
        this.toAvoid = null;
        this.path = null;
    }

    @Override
    public void tick() {
        if (this.toAvoid == null) {
            return;
        }
        this.mob.getNavigation().setSpeedModifier(
                this.mob.distanceToSqr(this.toAvoid) < 49.0D ? this.nearSpeed : this.farSpeed);
    }
}
