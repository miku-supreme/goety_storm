package cn.blockforge.generated.witherstorm;

import cn.blockforge.generated.goetysupreme.entity.EnhancedWitherSkull;
import cn.blockforge.generated.goetysupreme.api.EntityDamageCapHolder;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.OwnerBoundLoot;
import cn.blockforge.generated.goetysupreme.util.ProjectileIntercept;
import cn.blockforge.generated.goetysupreme.util.SupremeBossHurt;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.WitherSkeletonServant;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

public class CommandBlockWitherEntity extends Summoned
        implements RangedAttackMob, StormJukeboxDance.Dancer, EntityDamageCapHolder {

    public static final int EVOLVE_SIZE = 12500;
    final StormOrders orders=new StormOrders(this);
    void clearSideTargets(){java.util.Arrays.fill(sideHeadTargetId,0);}

    private static final int[] FORM_THRESHOLDS = {1000, 3000, 5000, 5250, 6000, 12000, 12250};

    private static final int SKELETON_SUMMON_INTERVAL = 20 * 60;

    private static final double MAX_CLIMB_SPEED = 0.35D;

    private static final double GRAVITY = 0.08D;

    private static final double OWNER_FOLLOW_STANDOFF = 4.0D;

    private static final double OWNER_FOLLOW_ABOVE = 2.0D;

    private static final double PEACEFUL_MOVE_SPEED = 0.45D;

    private static final float HEAD_TRACK_YAW = 180.0F;
    private static final float HEAD_TRACK_PITCH = 40.0F;

    private static final double GROUND_PROBE_DEPTH = 0.1D;

    private static final EntityDataAccessor<Integer> DATA_SIZE =
            SynchedEntityData.defineId(CommandBlockWitherEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Integer> DATA_INVUL =
            SynchedEntityData.defineId(CommandBlockWitherEntity.class, EntityDataSerializers.INT);

    private final float[] smoothedPitch = new float[2];
    private final float[] smoothedYaw = new float[2];

    private static final int SIDE_HEAD_FIRE_INTERVAL = 50;

    private static final double SIDE_HEAD_RANGE = 32.0D;
    private static final double SIDE_HEAD_RANGE_SQR = SIDE_HEAD_RANGE * SIDE_HEAD_RANGE;

    private static final float SIDE_HEAD_SKULL_MAX_HEALTH_FRACTION = 0.03F;

    private static final float DAMAGE_CAP_HEALTH_THRESHOLD = 5250.0F;
    private static final float DAMAGE_CAP_MAX_HEALTH_FRACTION = 0.10F;

    private static final float SIDE_HEAD_SKULL_EXPLOSION_POWER = 1.75F;

    private static final int SIDE_HEAD_RETARGET_MIN = 30;
    private static final int SIDE_HEAD_RETARGET_SPAN = 31;

    private final int[] sideHeadCooldown = {20, 45};

    private final int[] sideHeadTargetId = {0, 0};
    private final int[] sideHeadRetargetCooldown = {0, 0};

    private int blockBreakCounter;

    private static final EntityDataAccessor<java.util.Optional<BlockPos>> DANCE_POS=SynchedEntityData.defineId(CommandBlockWitherEntity.class,EntityDataSerializers.OPTIONAL_BLOCK_POS);

    private final ServerBossEvent bossEvent = new StormBossEvent(false,
            Component.translatable("entity.goety_storm.command_block_wither"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    public CommandBlockWitherEntity(EntityType<? extends CommandBlockWitherEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setNoGravity(true);
        this.setHostile(false);
        this.moveControl = new CommandBlockWitherMoveControl(this);
        this.xpReward = 500;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Summoned.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FLYING_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.ATTACK_DAMAGE, 22.5D)
                .add(Attributes.ARMOR, 30.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 20.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        return super.isAlliedTo(entity) || WitherStormAllies.isAllyOf(this.getTrueOwner(), entity);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DANCE_POS,java.util.Optional.empty());
        // 初始 size 必须等于血量基数 300：grow() 用的是 Math.max(300, size)，
        // 如果这里从 0 起，size 涨到 300 之前的成长全都看不见（上限一直卡 300），
        // 过了 300 才突然跳成实际值（用户 2026-12-09 实测「一开始血量上限不涨、后面突然几百血」）。
        // 改从 300 起：上限从一开始就等于 size，成长立刻可见，成长速度与 12500 进化阈值都不变。
        this.entityData.define(DATA_SIZE, 300);
        this.entityData.define(DATA_INVUL, 0);
    }

    public int getSize() {
        return this.entityData.get(DATA_SIZE);
    }

    public void grow(int size) {
        this.entityData.set(DATA_SIZE, Math.max(0, size));
        if (!this.level().isClientSide) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.max(300, size));
        }
    }

    public int getFormStage() {
        int stage = 0;
        for (int threshold : FORM_THRESHOLDS) {
            if (this.getSize() >= threshold) {
                stage++;
            }
        }
        return stage;
    }

    private void tickSummons() {
        if(!orders.enabled(1)) return;
        if (this.getTrueOwner() == null || this.tickCount <= 0) {
            return;
        }
        if (this.tickCount % SKELETON_SUMMON_INTERVAL == 0) {
            int count = this.getFormStage();
            if (count > 0) {
                StormMinions.summonSkeletons(this, count);
            }
        }
    }

    public int getInvulTime() {
        return this.entityData.get(DATA_INVUL);
    }

    public void setInvulTime(int ticks) {
        this.entityData.set(DATA_INVUL, ticks);
    }

    public boolean isSpawning() {
        return this.getInvulTime() > 0;
    }

    @Override
    public boolean isEffectiveAi() {
        return super.isEffectiveAi() && !this.isSpawning();
    }

    @Nullable
    @Override
    public BlockPos getJukeboxToDanceTo() {
        return this.entityData.get(DANCE_POS).orElse(null);
    }

    @Override
    public void setJukeboxToDanceTo(@Nullable BlockPos pos) {
        if(!level().isClientSide)this.entityData.set(DANCE_POS,java.util.Optional.ofNullable(pos));
    }

    public void startSpawnInvulnerability() {
        this.setInvulTime(220);
        this.setHealth(this.getMaxHealth() / 3.0F);
    }

    public boolean isArmored() {
        return this.getSize() >= 3000;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.getSize() >= 1000
                ? EntityDimensions.scalable(2.0F, 4.0F)
                : EntityDimensions.scalable(1.0F, 3.3F);
    }

    @Override
    public float getEyeHeight(Pose pose) {
        return 2.75F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Invul", this.getInvulTime());
        tag.putInt("Growth", this.getSize());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setInvulTime(tag.getInt("Invul"));
        this.grow(tag.getInt("Growth"));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        this.startSpawnInvulnerability();
        return data;
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanPassDoors(false);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(3, new RangedAttackGoal(this, 1.0D, 40, 32.0F));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void targetSelectGoal(){
        targetSelector.addGoal(1,new com.Polarice3.Goety.common.entities.ai.SummonTargetGoal(this){
            @Override public boolean canUse(){return orders.enabled(5) && super.canUse();}
            @Override public boolean canContinueToUse(){return orders.enabled(5) && super.canContinueToUse();}
        });
    }

    @Override
    public void followGoal() {
    }

    public boolean hasHostileTarget() {
        LivingEntity target = this.getTarget();
        return target != null && target.isAlive() && !this.isAlliedTo(target);
    }

    @Override
    public void travel(Vec3 input) {
        if(!level().isClientSide && !isSpawning() && orders.steer()){move(MoverType.SELF,getDeltaMovement());return;}
        this.moveRelative(this.getFlyingSpeed(), input);
        this.move(MoverType.SELF, this.getDeltaMovement());
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(motion.x * 0.91D, motion.y * 0.98D, motion.z * 0.91D);
        this.calculateEntityAnimation(false);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean addEffect(MobEffectInstance effect, @Nullable Entity source) {
        return effect.getEffect().isBeneficial() && super.addEffect(effect, source);
    }

    @Override
    public MobType getMobType() {
        return WitherStormMobTypes.WITHER_STORM;
    }

    @Override
    public void aiStep() {
        StormJukeboxDance.tick(this, this);
        if (!this.level().isClientSide) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.max(300, this.getSize()));
            this.xpReward = this.getSize();
            this.tickBossBar();
            this.tickSummons();
            if(orders.enabled(0)) StormSoulGrowth.tickOwnerSoulGrowth(this, this.tickCount, this.hasHostileTarget());
            if (this.isSpawning()) {
                this.tickSpawnCharge();
            }
        }
        if (!this.level().isClientSide && !this.isSpawning() && !orders.manual()) {
            this.tickFlight();
        }
        this.tickBlockDevouring();
        this.tickVacuum();
        this.tickTargetInteraction();
        this.tickGrowthSounds();
        if (!this.level().isClientSide && this.getSize() >= WitherStormConfig.EVOLVE.get()) {
            this.evolveIntoStorm();
        }
        this.refreshDimensions();

        super.aiStep();

        for (int i = 0; i < 2; i++) {
            this.smoothedPitch[i] = Mth.approachDegrees(this.smoothedPitch[i], this.getXRot(), 40.0F);
            this.smoothedYaw[i] = Mth.approachDegrees(this.smoothedYaw[i], this.yBodyRot, 10.0F);
        }

        if (this.level().isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> WitherStormMusic.tick(this));
            this.clientParticles();
        }
    }

    public float getSmoothedHeadPitch(int index) {
        return this.smoothedPitch[Mth.clamp(index, 0, 1)];
    }

    public float getSmoothedHeadYaw(int index) {
        return this.smoothedYaw[Mth.clamp(index, 0, 1)];
    }

    private void tickFlight() {
        Vec3 motion = this.getDeltaMovement();
        double mx = motion.x;
        double my = motion.y;
        double mz = motion.z;

        if (this.getY() < this.level().getMinBuildHeight()) {
            my += (0.5D - my) * 0.6D;
        }
        mx = Mth.clamp(mx, -1.0D, 1.0D);
        my = Mth.clamp(my, -1.0D, 1.0D);
        mz = Mth.clamp(mz, -1.0D, 1.0D);

        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && !this.isAlliedTo(target)) {
            double hoverY = target.getY() + 4.0D + target.getEyeHeight();
            if (this.getY() < hoverY) {
                if (my < 0.0D) {
                    my = 0.0D;
                }
                my += (MAX_CLIMB_SPEED - my) * 0.6D;
            }
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double horizontal = dx * dx + dz * dz;
            if (horizontal > 64.0D) {
                if (mx * mx + mz * mz > 1.0E-4D) {
                    float yaw = (float) (Mth.atan2(mz, mx) * (180.0D / Math.PI)) - 90.0F;
                    this.setYRot(yaw);
                    this.yBodyRot = yaw;
                }
                double distance = Math.sqrt(horizontal);
                mx += (dx / distance * 0.35D - mx) * 0.6D;
                mz += (dz / distance * 0.35D - mz) * 0.6D;
            }
        } else {
            LivingEntity owner = this.getTrueOwner();
            boolean followingOwner = owner != null && owner.isAlive() && owner.level() == this.level()
                    && this.isFollowing();
            Vec3 destination = null;
            Vec3 lookAt = null;
            if (this.commandPosEntity != null && this.commandPosEntity.isAlive()) {
                destination = this.commandPosEntity.position()
                        .add(0.0D, this.commandPosEntity.getBbHeight() + 2.0D, 0.0D);
                lookAt = this.commandPosEntity.getEyePosition();
            } else if (this.commandPos != null) {
                destination = Vec3.atCenterOf(this.commandPos).add(0.0D, 2.0D, 0.0D);
                lookAt = Vec3.atCenterOf(this.commandPos);
            } else if (followingOwner) {
                lookAt = owner.getEyePosition();
            }
            if (lookAt != null) {
                this.getLookControl().setLookAt(lookAt.x, lookAt.y, lookAt.z,
                        HEAD_TRACK_YAW, HEAD_TRACK_PITCH);
            }
            if (destination != null) {
                this.moveToward(destination.x, this.groundYAt(destination.x, destination.z),
                        destination.z, PEACEFUL_MOVE_SPEED);
            } else if (followingOwner) {
                this.hoverNearOwner(owner);
            } else {
                this.moveToward(this.getX(), this.groundYAt(this.getX(), this.getZ()),
                        this.getZ(), PEACEFUL_MOVE_SPEED);
            }
            this.faceDirectionOfTravel(8.0F);
            return;
        }
        if (my < 0.0D) {
            my *= 0.6D;
        }
        my -= GRAVITY;
        this.setDeltaMovement(mx, my, mz);
    }

    private void moveToward(double x, double y, double z, double maxSpeed) {
        Vec3 offset = new Vec3(x - this.getX(), y - this.getY(), z - this.getZ());
        double distance = offset.length();
        if (distance < 0.25D) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.55D));
            return;
        }
        Vec3 desired = offset.scale(Math.min(maxSpeed, distance * 0.12D) / distance);
        this.setDeltaMovement(this.getDeltaMovement().scale(0.72D).add(desired.scale(0.28D)));
    }

    private double groundYAt(double x, double z) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, this.getY() + 1.0D, z);
        int floor = this.level().getMinBuildHeight();
        while (cursor.getY() > floor) {
            cursor.setY(cursor.getY() - 1);
            if (this.level().getBlockState(cursor).blocksMotion()) {
                return cursor.getY() + 1.0D;
            }
        }
        return this.getY();
    }

    private void hoverNearOwner(LivingEntity owner) {
        double dx = this.getX() - owner.getX();
        double dz = this.getZ() - owner.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal < 1.0E-3D) {
            float yaw = owner.getYRot() * Mth.DEG_TO_RAD;
            dx = Mth.sin(yaw) * OWNER_FOLLOW_STANDOFF;
            dz = -Mth.cos(yaw) * OWNER_FOLLOW_STANDOFF;
        } else {
            dx = dx / horizontal * OWNER_FOLLOW_STANDOFF;
            dz = dz / horizontal * OWNER_FOLLOW_STANDOFF;
        }
        double targetY = owner.getY() + owner.getBbHeight() + OWNER_FOLLOW_ABOVE;
        this.moveToward(owner.getX() + dx, targetY, owner.getZ() + dz, PEACEFUL_MOVE_SPEED);
    }

    private void faceDirectionOfTravel(float maxDegreesPerTick) {
        Vec3 motion = this.getDeltaMovement();
        if (motion.horizontalDistanceSqr() > 1.0E-4D) {
            float wantedYaw = Mth.wrapDegrees((float) Mth.atan2(-motion.x, motion.z) * Mth.RAD_TO_DEG);
            this.setYRot(rotlerp(this.getYRot(), wantedYaw, maxDegreesPerTick));
        }
        this.setXRot(rotlerp(this.getXRot(), 0.0F, maxDegreesPerTick));
    }

    private static float rotlerp(float source, float target, float maxDelta) {
        float delta = Mth.wrapDegrees(target - source);
        return source + Mth.clamp(delta, -maxDelta, maxDelta);
    }

    private void tickFlightLift() {
        if (this.level().isClientSide) {
            return;
        }
        if (!this.hasGroundSupport()) {
            return;
        }
        Vec3 motion = this.getDeltaMovement();
        if (motion.y < 0.0D) {
            this.setDeltaMovement(motion.x, 0.0D, motion.z);
        }
    }

    private boolean hasGroundSupport() {
        int minY = this.level().getMinBuildHeight();
        double half = this.getBbWidth() * 0.5D + 0.1D;
        for (int i = 0; i < 12; i++) {
            int x = Mth.floor(this.getX() - half + this.random.nextDouble() * half * 2.0D);
            int y = Mth.floor(this.getY() - 0.05D - this.random.nextDouble() * GROUND_PROBE_DEPTH);
            int z = Mth.floor(this.getZ() - half + this.random.nextDouble() * half * 2.0D);
            if (y < minY || !this.level().getBlockState(new BlockPos(x, y, z)).isAir()) {
                return true;
            }
        }
        return false;
    }

    static final class CommandBlockWitherMoveControl extends MoveControl {
        private final CommandBlockWitherEntity wither;

        CommandBlockWitherMoveControl(CommandBlockWitherEntity wither) {
            super(wither);
            this.wither = wither;
        }

        @Override
        public void tick() {
            if (this.operation != Operation.MOVE_TO) {
                return;
            }
            this.operation = Operation.WAIT;
            double dx = this.wantedX - this.wither.getX();
            double dy = this.wantedY - this.wither.getY();
            double dz = this.wantedZ - this.wither.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist < 1.0E-4D) {
                return;
            }
            double thrust = 0.02D * this.speedModifier;
            this.wither.setDeltaMovement(this.wither.getDeltaMovement().add(
                    dx / dist * thrust, dy / dist * thrust, dz / dist * thrust));
        }
    }

    private void tickBlockDevouring() {
        this.tickFlightLift();
        if (this.level().isClientSide || !this.isAlive() || this.isNoAi()) {
            return;
        }
        if (!orders.enabled(4) || !WitherStormConfig.blockDestructionAllowed()
                || !this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return;
        }
        int attempts = Math.min(1500, 1 + this.getSize());
        for (int i = 0; i < attempts; i++) {
            if (this.random.nextInt(50) != 0) {
                continue;
            }
            int y = Mth.floor(this.getY() + 1.0D)
                    + Mth.nextInt(this.random, 2, 24) * Mth.nextInt(this.random, -1, 1);
            int x = Mth.floor(this.getX())
                    + Mth.nextInt(this.random, 2, 24) * Mth.nextInt(this.random, -1, 1);
            int z = Mth.floor(this.getZ())
                    + Mth.nextInt(this.random, 2, 24) * Mth.nextInt(this.random, -1, 1);
            BlockPos pos = new BlockPos(x, y, z);
            if (!this.level().hasChunkAt(pos) || !this.level().canSeeSky(pos)) {
                continue;
            }
            BlockState state = this.level().getBlockState(pos);
            if (state.isAir() || state.getDestroySpeed(this.level(), pos) == -1.0F) {
                continue;
            }
            StormSoulGrowth.consumeBlock(this);
            if (!state.getFluidState().isEmpty()) {
                this.level().removeBlock(pos, false);
            } else {
                FallingBlockEntity.fall(this.level(), pos, state);
            }
        }
    }

    private void tickVacuum() {
        if (this.level().isClientSide || !this.isAlive()) {
            return;
        }
        for (FallingBlockEntity falling : this.level().getEntitiesOfClass(FallingBlockEntity.class,
                this.getBoundingBox().inflate(64.0D))) {
            Vec3 pull = this.pullVector(falling, 1.5D, 0.5D);
            falling.setDeltaMovement(falling.getDeltaMovement().add(pull));
            for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class,
                    falling.getBoundingBox())) {
                if (!this.isAlliedTo(victim)) {
                    victim.hurt(this.damageSources().inWall(), WitherStormConfig.COMMAND_CRUSH.get().floatValue());
                }
            }
        }
        for (FallingBlockEntity falling : this.level().getEntitiesOfClass(FallingBlockEntity.class,
                this.getBoundingBox())) {
            falling.discard();
            StormSoulGrowth.consumeBlock(this);
        }

        for (ItemEntity item : this.level().getEntitiesOfClass(ItemEntity.class,
                this.getBoundingBox().inflate(256.0D))) {
            if(!StormDiet.accepts(this,item.getItem())) continue;
            Vec3 pull = this.pullVector(item, 1.5D, 0.6D);
            item.setDeltaMovement(item.getDeltaMovement().add(pull));
        }
        for (ItemEntity item : this.level().getEntitiesOfClass(ItemEntity.class,
                this.getBoundingBox().inflate(4.0D))) {
            if(!StormDiet.accepts(this,item.getItem())) continue;
            int count = item.getItem().getCount();
            item.discard();
            StormSoulGrowth.consumeStack(this,count);
        }
    }

    private StormBeamVolume previousBeam;
    private void tickTargetInteraction() {
        if (level().isClientSide || getSize()<6000 || isInvisible() || !isAlive()) {
            previousBeam=null;
            return;
        }
        StormBeamVolume beam=StormBeamVolume.of(this,true,false);
        for(LivingEntity target:beam.hits(this,null,previousBeam)) {
            if(target.isInvulnerable() || isAllyWith(target)) continue;
            target.addEffect(new MobEffectInstance(MobEffects.WITHER,-1,1));
            if (StormBeamDamage.isBoss(target)) {
                StormBeamDamage.apply(this, target);
            } else {
                StormBeamVolume.pull(this,getEyeHeight(),target);
            }
        }
        previousBeam=beam;
        // 贴身吞噬仍保留原先的目标要求，避免无目标时误伤周围生物。
        LivingEntity primary=getTarget();
        if(primary==null || !primary.isAlive() || isAlliedTo(primary)) return;

        for (LivingEntity near : this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(1.0D))) {
            if (!near.isAlive() || this.isAlliedTo(near) || near instanceof WitherStormEntity) {
                continue;
            }
            StormSoulGrowth.consumeMob(this,near);
            near.hurt(this.damageSources().mobAttack(this), Float.MAX_VALUE);
        }
    }

    private static final byte HUM=-105,GROW=-106,IDLE=-107,BELLOW=-108,SPAWN=-109;

    private void earlySound(byte event) {
        if(!level().isClientSide && !isSilent()) level().broadcastEntityEvent(this,event);
    }

    @Override public void playAmbientSound() { earlySound(IDLE); }

    @Override public void handleEntityEvent(byte event) {
        if(event>HUM || event<SPAWN) {super.handleEntityEvent(event);return;}
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
            if(event==HUM) StormVoices.early(this,WitherStormSounds.COMMAND_BLOCK_WITHER_HUM.get(),getSize()>=5250?.25f:5f,1);
            else if(event==GROW) StormVoices.early(this,WitherStormSounds.COMMAND_BLOCK_WITHER_GROW.get(),2,1);
            else if(event==IDLE) StormVoices.early(this,getAmbientSound(),getSoundVolume(),getVoicePitch());
            else if(event==BELLOW) StormVoices.early(this,WitherStormSounds.WITHER_STORM_FIRST_ROAR.get(),100,1);
            else StormVoices.early(this,WitherStormSounds.COMMAND_BLOCK_WITHER_SPAWN.get(),Float.MAX_VALUE,1);
        });
    }

    private void tickGrowthSounds() {
        if(level().isClientSide) return;
        if ((this.tickCount + this.getId()) % 100 == 0) {
            earlySound(HUM);
        }
        if (this.tickCount % 160 == 0) {
            earlySound(GROW);
        }
        if (this.tickCount % 30 == 0 && this.getSize() > 5000) {
            this.playAmbientSound();
        }
        if (this.tickCount % 60 == 0 && this.getSize() > 12000) {
            earlySound(BELLOW);
        }
    }

    private void tickBossBar() {
        if (this.getSize() >= 12250 && this.tickCount % 2 == 0) {
            this.bossEvent.setColor(BossEvent.BossBarColor.PURPLE);
        } else {
            this.bossEvent.setColor(BossEvent.BossBarColor.RED);
        }
        this.bossEvent.setDarkenScreen(true);
        this.bossEvent.setPlayBossMusic(false);
        this.bossEvent.setProgress(this.getHealth() / Math.max(1.0F, this.getMaxHealth()));
        double range = this.getAttributeValue(Attributes.FOLLOW_RANGE);
        double rangeSqr = range * range;
        for (ServerPlayer player : ((ServerLevel) this.level()).players()) {
            if (this.distanceToSqr(player) <= rangeSqr) {
                this.bossEvent.addPlayer(player);
            } else {
                this.bossEvent.removePlayer(player);
            }
        }
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (this.level().isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> WitherStormMusic.release(this));
        } else {
            this.bossEvent.removeAllPlayers();
        }
        super.remove(reason);
    }

    private void clientParticles() {
        for (int i = 0; i < 2; i++) {
            this.level().addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,
                    this.getX() + (this.random.nextDouble() - 0.5D) * this.getBbWidth(),
                    this.getY() + this.random.nextDouble() * this.getBbHeight(),
                    this.getZ() + (this.random.nextDouble() - 0.5D) * this.getBbWidth(),
                    0.0D, 0.0D, 0.0D);
        }
        for (int head = 0; head < 3; head++) {
            this.level().addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,
                    this.headX(head) + this.random.nextGaussian() * 0.3D,
                    this.headY(head) + this.random.nextGaussian() * 0.3D,
                    this.headZ(head) + this.random.nextGaussian() * 0.3D,
                    0.0D, 0.0D, 0.0D);
        }
        if (this.getInvulTime() > 0) {
            for (int i = 0; i < 3; i++) {
                this.level().addParticle(net.minecraft.core.particles.ParticleTypes.EFFECT,
                        this.getX() + this.random.nextGaussian() * 1.0D,
                        this.getY() + this.random.nextFloat() * 3.3D,
                        this.getZ() + this.random.nextGaussian() * 1.0D,
                        0.7D, 0.7D, 0.9D);
            }
        }
    }

    boolean evolveIntoStorm() {
        if(level().isClientSide || !isAlive()) return false;
        WitherStormEntity storm = WitherStormEntities.WITHER_STORM.get().create(this.level());
        if (storm == null) {
            return false;
        }
        storm.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
        storm.setNoAi(this.isNoAi());
        LivingEntity owner = this.getTrueOwner();
        if (owner != null) {
            storm.setTrueOwner(owner);
        }
        storm.grow(WitherStormEntity.MIN_SIZE);
        storm.orders.inherit(orders);
        if(!this.level().addFreshEntity(storm)) return false;
        storm.awardFullGrowthAdvancement();
        StormHorizon.transition(this,storm,false,false);
        for(StormVanguard guard:serverLevelGuards()){
            guard.setTrueOwner(storm);
            StormMinions.refreshVanguard(guard);
        }
        for (WitherSkeletonServant servant : this.level().getEntitiesOfClass(
                WitherSkeletonServant.class, this.getBoundingBox().inflate(256.0D))) {
            if (servant.isAlive() && servant.getTrueOwner() == this) {
                servant.setTrueOwner(storm);
            }
        }
        this.grow(0);
        this.discard();
        return true;
    }

    private java.util.List<StormVanguard> serverLevelGuards(){
        java.util.List<StormVanguard> result=new java.util.ArrayList<>();
        if(level() instanceof ServerLevel server)server.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(StormVanguard.class),
                v->v.isAlive() && getUUID().equals(v.getOwnerId()) && StormMinions.VANGUARD.equals(v.getPersistentData().getString(StormMinions.KEY_MINION)),result);
        return result;
    }

    private Vec3 pullVector(Entity target, double eyeY, double factor) {
        double dx = this.getX() - target.getX();
        double dy = this.getY() + eyeY - target.getY();
        double dz = this.getZ() - target.getZ();
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance < 1.0E-4D) {
            return Vec3.ZERO;
        }
        Vec3 original = target.getDeltaMovement();
        Vec3 desired = new Vec3(dx / distance * factor * factor, dy / distance * factor * factor,
                dz / distance * factor * factor);
        return desired.add(original.scale(factor).subtract(original));
    }

    private void tickSpawnCharge() {
        int invul = this.getInvulTime() - 1;
        if (invul <= 0) {
            earlySound(SPAWN);
            this.level().explode(this, this.getX(), this.getY() + this.getEyeHeight(), this.getZ(),
                    7.0F, Level.ExplosionInteraction.NONE);
            for (ServerPlayer player : ((ServerLevel) this.level()).players()) {
                player.displayClientMessage(Component.translatable("message.goety_storm.summoned",
                        this.level().dimension().location().toString())
                        .withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE), true);
            }
        }
        this.setInvulTime(invul);
        this.heal(1.0F);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.tickCount % 20 == 0 && this.getTrueOwner() instanceof ServerPlayer owner
                && this.level().getServer() != null) {
            net.minecraft.advancements.Advancement advancement = this.level().getServer().getAdvancements()
                    .getAdvancement(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                            "goety_storm", "summon_command_block_wither"));
            if (advancement != null) {
                owner.getAdvancements().award(advancement, "summon_command_block_wither");
            }
        }

        if (this.blockBreakCounter > 0) {
            this.blockBreakCounter--;
            if (this.blockBreakCounter == 0
                    && orders.enabled(4) && WitherStormConfig.blockDestructionAllowed()
                    && this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                boolean broke = false;
                int baseX = Mth.floor(this.getX());
                int baseY = Mth.floor(this.getY());
                int baseZ = Mth.floor(this.getZ());
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        for (int dy = 0; dy <= 3; dy++) {
                            BlockPos pos = new BlockPos(baseX + dx, baseY + dy, baseZ + dz);
                            BlockState state = this.level().getBlockState(pos);
                            if (!state.isAir() && state.getDestroySpeed(this.level(), pos) != -1.0F
                                    && canDestroyBlock(state)) {
                                broke |= this.level().destroyBlock(pos, true, this);
                            }
                        }
                    }
                }
                if (broke) {
                    this.level().levelEvent(1022, this.blockPosition(), 0);
                }
            }
        }
        if (this.tickCount % 20 == 0) {
            this.heal(1.0F);
        }
        this.tickSideHeads();
    }

    public static boolean canDestroyBlock(BlockState state) {
        return !state.is(Blocks.BEDROCK) && !state.is(Blocks.END_PORTAL)
                && !state.is(Blocks.END_PORTAL_FRAME) && !state.is(Blocks.COMMAND_BLOCK)
                && !state.is(Blocks.REPEATING_COMMAND_BLOCK) && !state.is(Blocks.CHAIN_COMMAND_BLOCK)
                && !state.is(Blocks.BARRIER);
    }

    private void launchWitherSkull(int index, LivingEntity target) {
        double fromX = this.headX(index);
        double fromY = this.headY(index);
        double fromZ = this.headZ(index);
        double dx = target.getX() - fromX;
        double dy = target.getY() + target.getBbHeight() * 0.75D - fromY;
        double dz = target.getZ() - fromZ;
        WitherStormSkullEntity skull = new WitherStormSkullEntity(this.level(), this, dx, dy, dz);
        skull.setPos(fromX, fromY, fromZ);
        skull.damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        skull.setForcePierce(false);
        if (index == 0 && this.random.nextFloat() < 0.001F) {
            skull.setInvulnerable(true);
        }
        this.level().levelEvent(1024, this.blockPosition(), 0);
        this.level().addFreshEntity(skull);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        if (!this.isAlliedTo(target)) {
            this.launchWitherSkull(0, target);
        }
    }

    private void tickSideHeads() {
        if (this.getInvulTime() > 0 || this.isNoAi()) {
            return;
        }
        LivingEntity mainTarget = this.getTarget();
        for (int index = 0; index < 2; index++) {
            int head = index + 1;
            this.updateSideHeadTarget(index, mainTarget);
            if (--this.sideHeadCooldown[index] > 0) {
                continue;
            }
            this.sideHeadCooldown[index] = SIDE_HEAD_FIRE_INTERVAL;
            LivingEntity sideTarget = this.sideHeadTarget(index, mainTarget);
            if (sideTarget != null && this.hasLineOfSight(sideTarget)) {
                this.launchEnhancedSkull(head, sideTarget);
            }
        }
    }

    private void updateSideHeadTarget(int index, @Nullable LivingEntity mainTarget) {
        if (--this.sideHeadRetargetCooldown[index] > 0) {
            return;
        }
        this.sideHeadRetargetCooldown[index] = SIDE_HEAD_RETARGET_MIN
                + this.random.nextInt(SIDE_HEAD_RETARGET_SPAN);
        int otherId = this.sideHeadTargetId[1 - index];
        List<LivingEntity> candidates = this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(SIDE_HEAD_RANGE, 24.0D, SIDE_HEAD_RANGE),
                candidate -> this.isSideHeadCandidate(candidate, mainTarget)
                        && this.hasLineOfSight(candidate));
        List<LivingEntity> preferred = new ArrayList<>();
        for (LivingEntity candidate : candidates) {
            if (candidate != mainTarget && candidate.getId() != otherId) {
                preferred.add(candidate);
            }
        }
        List<LivingEntity> pool = preferred.isEmpty() ? candidates : preferred;
        this.sideHeadTargetId[index] = pool.isEmpty() ? 0
                : pool.get(this.random.nextInt(pool.size())).getId();
    }

    @Nullable
    private LivingEntity sideHeadTarget(int index, @Nullable LivingEntity mainTarget) {
        Entity watched = this.level().getEntity(this.sideHeadTargetId[index]);
        if (watched instanceof LivingEntity living && this.isSideHeadCandidate(living, mainTarget)) {
            return living;
        }
        return this.isSideHeadCandidate(mainTarget, mainTarget) ? mainTarget : null;
    }

    private boolean isSideHeadCandidate(@Nullable LivingEntity candidate, @Nullable LivingEntity mainTarget) {
        if(!orders.enabled(5) && candidate!=mainTarget) return false;
        if (candidate == null || candidate == this || !candidate.isAlive()
                || candidate.isSpectator() || this.isAlliedTo(candidate)) {
            return false;
        }
        if (candidate instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        if (this.distanceToSqr(candidate) > SIDE_HEAD_RANGE_SQR) {
            return false;
        }
        // 副手目标必须和主手用同一套过滤：主手的 SummonTargetGoal 走的是
        // MobUtil.isOwnedTargetable（内含无名套/巫袍/地脉/霜冻等全套中立判断），
        // 原来这里只用 instanceof Enemy + 原版 canAttack，无名套中立后副手照样开火（用户 2026-12-09）。
        return candidate == mainTarget
                || (candidate instanceof Enemy
                        && this.canAttack(candidate)
                        && com.Polarice3.Goety.utils.MobUtil.isOwnedTargetable(this, candidate));
    }

    private void launchEnhancedSkull(int head, LivingEntity target) {
        Vec3 spawn = new Vec3(this.headX(head), this.headY(head), this.headZ(head));
        Vec3 aim = ProjectileIntercept.solveForTarget(spawn, target,
                EnhancedWitherSkull.SPEED_POWER, 0.95D);
        Vec3 dir = aim.subtract(spawn);
        if (dir.lengthSqr() < 1.0E-4D) {
            dir = new Vec3(0.0D, 0.0D, 1.0D);
        }
        EnhancedWitherSkull skull = new EnhancedWitherSkull(this.level(), this, dir);
        skull.setMainHeadShot(false);
        skull.setMaxHealthBonusFraction(WitherStormConfig.SIDE_SKULL.get().floatValue());
        skull.getPersistentData().putBoolean("goety_storm:side_skull",true);
        skull.setExplosionPower(SIDE_HEAD_SKULL_EXPLOSION_POWER);
        skull.setPosRaw(spawn.x, spawn.y, spawn.z);
        this.level().addFreshEntity(skull);
        if (!this.isSilent()) {
            this.level().levelEvent(1024, this.blockPosition(), 0);
        }
    }

    private double headX(int index) {
        if (index <= 0) {
            return this.getX();
        }
        return this.getX() + Mth.cos(this.headAngle(index)) * 1.25D;
    }

    private double headY(int index) {
        return index <= 0 ? this.getY() + 1.75D : this.getY() + 2.25D;
    }

    private double headZ(int index) {
        if (index <= 0) {
            return this.getZ();
        }
        return this.getZ() + Mth.sin(this.headAngle(index)) * 1.25D;
    }

    private float headAngle(int index) {
        return (this.yBodyRot + 180.0F * (index - 1)) / 180.0F * (float) Math.PI;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(ModDamageSource.DISMISSED)) {
            return super.hurt(source, amount);
        }
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION) || source.is(DamageTypeTags.IS_DROWNING)) {
            return false;
        }
        if (this.getInvulTime() > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        if (this.getSize() >= 1000
                && (source.is(DamageTypeTags.IS_PROJECTILE)
                        || source.getEntity() instanceof AbstractSkeleton)) {
            return false;
        }
        if (this.getSize() >= 5250 && source.is(DamageTypeTags.WITCH_RESISTANT_TO)) {
            return false;
        }
        if (this.blockBreakCounter <= 0) {
            this.blockBreakCounter = 20;
        }
        if (source.is(DamageTypeTags.WITCH_RESISTANT_TO) && this.getSize() < 5000) {
            amount *= 100.0F;
        }
        return super.hurt(source, amount);
    }

    @Override
    public float entityDamageCap() {
        return this.getHealth() > WitherStormConfig.THRESHOLD.get().floatValue()
                ? this.getMaxHealth() * WitherStormConfig.COMMAND_CAP.get().floatValue() : 0.0F;
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        if (source.is(ModDamageSource.DISMISSED)) {
            super.actuallyHurt(source, amount);
            return;
        }
        float cap = this.entityDamageCap();
        if (cap > 0.0F) {
            SupremeBossHurt.hurt(this, source, amount, cap);
        } else {
            super.actuallyHurt(source, amount);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getSize() >= 5000
                ? WitherStormSounds.COMMAND_BLOCK_WITHER_IDLE.get()
                : SoundEvents.WITHER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        OwnerBoundLoot.deliver(this, new ItemStack(WitherStormMod.FAKE_COMMAND_BLOCK_ITEM.get()));
        if (this.getTrueOwner() != null) {
            OwnerBoundLoot.deliver(this, new ItemStack(GeneratedMod.EVIL_STAR.get()));
        }
    }

    @Override
    public void tryKill(Player player) {
        if (level().isClientSide()) {
            return;
        }
        if (getKillChance() <= 0) {
            warnKill(player);
            return;
        }
        hurt(ModDamageSource.getDamageSource(level(), ModDamageSource.DISMISSED), Float.MAX_VALUE);
    }

    @Override
    protected void tickDeath() {
        if (!this.level().isClientSide && this.deathTime == 1) {
            for (ServerPlayer player : ((ServerLevel) this.level()).players()) {
                this.level().playSound(null, player.blockPosition(), this.getDeathSound(),
                        this.getSoundSource(), this.getSoundVolume(), 1.1F);
                this.level().playSound(null, player.blockPosition(), this.getDeathSound(),
                        this.getSoundSource(), this.getSoundVolume(), 1.0F);
                this.level().playSound(null, player.blockPosition(), this.getDeathSound(),
                        this.getSoundSource(), this.getSoundVolume(), 0.9F);
            }
            LivingEntity owner = this.getTrueOwner();
            if (owner instanceof ServerPlayer serverPlayer) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.goety_storm.command_block_wither_killed"), false);
            }
        }
        super.tickDeath();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    public boolean usesCyclopticTexture() {
        return this.getSize() >= 5000;
    }

    @Nullable
    public LivingEntity currentTarget() {
        return this.getTarget();
    }
}
