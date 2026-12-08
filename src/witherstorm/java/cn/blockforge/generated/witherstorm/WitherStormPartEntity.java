package cn.blockforge.generated.witherstorm;

import cn.blockforge.generated.goetysupreme.util.SupremeBossHurt;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public abstract class WitherStormPartEntity extends Monster implements StormJukeboxDance.Dancer {

    private static final double PART_TARGET_RANGE = 128.0D;

    private static final double PART_TARGET_VERTICAL_RANGE = 256.0D;

    private static final int ORPHAN_SUFFOCATE_TICKS = 40;

    private static final EntityDataAccessor<Boolean> DATA_SPLIT =
            SynchedEntityData.defineId(WitherStormPartEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private WitherStormEntity residentWitherStorm;

    @Nullable
    private LivingEntity stormOwner;
    private boolean stormOwnerResolved;

    @Nullable
    private BlockPos jukeboxToDanceTo;

    private boolean restoredFromDisk;

    private int orphanTicks;

    protected WitherStormPartEntity(EntityType<? extends WitherStormPartEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
        this.setPersistenceRequired();
        this.noCulling = true;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(goal ->
                goal instanceof LookAtPlayerGoal || goal instanceof RandomLookAroundGoal
                        || goal instanceof MeleeAttackGoal
                        || goal instanceof WaterAvoidingRandomStrollGoal);
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<LivingEntity>(this,
                LivingEntity.class, 10, false, false, this::isHuntable) {
            {
                this.targetConditions = TargetingConditions.forCombat().range(0.0D)
                        .ignoreLineOfSight().ignoreInvisibilityTesting()
                        .selector(WitherStormPartEntity.this::isHuntable);
            }

            @Override
            protected AABB getTargetSearchArea(double searchRange) {
                return WitherStormPartEntity.this.getBoundingBox()
                        .inflate(PART_TARGET_RANGE, PART_TARGET_VERTICAL_RANGE, PART_TARGET_RANGE);
            }
        });
    }

    private boolean isHuntable(LivingEntity candidate) {
        return candidate instanceof Enemy
                && !(candidate instanceof WitherStormPartEntity)
                && !this.isAlliedTo(candidate);
    }

    @Nullable
    public WitherStormEntity getResidentWitherStorm() {
        return this.residentWitherStorm;
    }

    public void setResidentWitherStorm(@Nullable WitherStormEntity storm) {
        this.residentWitherStorm = storm;
        this.stormOwnerResolved = false;
    }

    public boolean isSplitting() {
        return this.entityData.get(DATA_SPLIT);
    }

    public void setSplit(boolean split) {
        if (this.entityData.get(DATA_SPLIT) != split) {
            this.entityData.set(DATA_SPLIT, split);
            this.refreshDimensions();
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SPLIT, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_SPLIT.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions base = super.getDimensions(pose);
        return this.isSplitting() ? base.scale(WitherStormEntity.SPLIT_SCALE) : base;
    }

    @Nullable
    protected LivingEntity getStormOwner() {
        WitherStormEntity storm = this.residentWitherStorm;
        if (storm == null) {
            this.stormOwner = null;
            this.stormOwnerResolved = true;
            return null;
        }
        if (!this.stormOwnerResolved) {
            this.stormOwner = storm.getTrueOwner();
            this.stormOwnerResolved = true;
        }
        return this.stormOwner;
    }

    @Nullable
    @Override
    public BlockPos getJukeboxToDanceTo() {
        return this.jukeboxToDanceTo;
    }

    @Override
    public void setJukeboxToDanceTo(@Nullable BlockPos pos) {
        this.jukeboxToDanceTo = pos;
    }

    protected boolean hasLivingResident() {
        return this.residentWitherStorm != null && this.residentWitherStorm.isAlive();
    }

    @Override
    public void tick() {
        super.tick();
        this.stormOwnerResolved = false;
        StormJukeboxDance.tick(this, this);
        if (this.getY() > 200.0D) {
            this.setPos(this.getX(), 200.0D, this.getZ());
        } else if (this.getY() < 0.0D) {
            this.setPos(this.getX(), 0.0D, this.getZ());
        }
        if (this.level().isClientSide) {
            return;
        }
        if (this.restoredFromDisk) {
            this.discard();
            return;
        }
        if (this.residentWitherStorm != null && !this.residentWitherStorm.isAlive()) {
            this.orphanTicks = 0;
            this.setAirSupply(100);
            return;
        }
        if (!this.hasLivingResident()) {
            this.residentWitherStorm = null;
            if (this.isInWater()) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.25D, 0.0D));
            }
            this.orphanTicks++;
            if (this.orphanTicks > ORPHAN_SUFFOCATE_TICKS) {
                this.discard();
                return;
            }
        } else {
            this.orphanTicks = 0;
            this.setAirSupply(100);
            if (this.residentWitherStorm.hurtTime <= 0) {
                this.residentWitherStorm.hurtTime = 10;
            }
            if (this.tickCount % 10 == 0) {
                this.heal(1.0F);
            }
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.restoredFromDisk = true;
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        WitherStormEntity storm = this.getResidentWitherStorm();
        if (storm != null && entity == storm) {
            return true;
        }
        if (storm != null && entity instanceof WitherStormPartEntity other
                && other.getResidentWitherStorm() == storm) {
            return true;
        }
        return WitherStormAllies.isAllyOf(this.getStormOwner(), entity) || super.isAlliedTo(entity);
    }

    protected static boolean isWardedOff(DamageSource source) {
        return source.is(DamageTypeTags.IS_PROJECTILE)
                || source.is(DamageTypeTags.IS_FIRE)
                || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypeTags.IS_DROWNING)
                || source.is(DamageTypeTags.WITCH_RESISTANT_TO); // 含 magic
    }

    protected boolean damagedByStormSkull(net.minecraft.world.entity.Entity source) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        if (WitherStormAllies.isAllyOf(this.getStormOwner(), source.getEntity())) {
            return false;
        }
        if (isWardedOff(source)) {
            return false;
        }
        if (this.damagedByStormSkull(source.getEntity())
                || this.damagedByStormSkull(source.getDirectEntity())) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        SupremeBossHurt.hurt(this, source, amount, this::limitPartDamage, 1.0F,
                (boss, src, rawAmount) -> {
                    if (this.residentWitherStorm != null && this.residentWitherStorm.isAlive()) {
                        this.residentWitherStorm.hurt(src, rawAmount * 0.3F);
                    }
                });
    }

    private float limitPartDamage(float damage) {
        int cap = this.damageCap();
        if (cap <= 0) {
            return damage;
        }
        float limited = damage;
        if (limited >= cap / 2.0F) {
            limited /= this.getBbHeight() + this.getBbWidth();
        }
        if (limited >= cap) {
            limited = cap;
        }
        return limited;
    }

    protected int damageCap() {
        return 50;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        if (fallDistance > 0.0F) {
            this.playSound(WitherStormSounds.WITHER_STORM_FALL.get(), 10.0F, 1.0F);
        }
        return false;
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0F;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public MobType getMobType() {
        return WitherStormMobTypes.WITHER_STORM;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !this.hasLivingResident() && super.canBeAffected(effect);
    }

    @Override
    protected float getSoundVolume() {
        return this.hasLivingResident() && !this.isShiftKeyDown() ? 100.0F : 1.0F;
    }

    @Override
    public void travel(net.minecraft.world.phys.Vec3 input) {
        if (this.isInWater()) {
            this.moveRelative(0.02F, input);
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8D));
        } else if (this.isInLava()) {
            this.moveRelative(0.02F, input);
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5D));
        } else {
            this.moveRelative(0.02F, input);
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8D));
        }
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return this.partEyeHeight();
    }

    protected abstract float partEyeHeight();
}
