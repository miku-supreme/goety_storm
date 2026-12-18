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
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

public abstract class WitherStormPartEntity extends Monster implements StormJukeboxDance.Dancer {

    private static final int ORPHAN_SUFFOCATE_TICKS = 40;

    private static final EntityDataAccessor<Boolean> DATA_SPLIT =
            SynchedEntityData.defineId(WitherStormPartEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> OUTER_ARM =
            SynchedEntityData.defineId(WitherStormPartEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Long> VANISH=SynchedEntityData.defineId(WitherStormPartEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> VANISH_END=SynchedEntityData.defineId(WitherStormPartEntity.class,EntityDataSerializers.INT);
    void beginFinale(long start,int end) {
        entityData.set(VANISH,start);
        entityData.set(VANISH_END,end);
    }
    int finaleEnd(){return entityData.get(VANISH_END);}
    float finaleAge(float partial){return level().getGameTime()-entityData.get(VANISH)+partial;}
    void markOuterArm(){entityData.set(OUTER_ARM,true);}

    @Nullable
    private WitherStormEntity residentWitherStorm;

    @Nullable
    private LivingEntity stormOwner;
    private boolean stormOwnerResolved;

    @Nullable
    private static final EntityDataAccessor<java.util.Optional<BlockPos>> DANCE_POS=SynchedEntityData.defineId(WitherStormPartEntity.class,EntityDataSerializers.OPTIONAL_BLOCK_POS);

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
        this.targetSelector.addGoal(0,new StormPartTarget(this,true));
        this.targetSelector.addGoal(2,new StormPartTarget(this,false));
    }

    boolean eligible(LivingEntity candidate,boolean automatic) {
        WitherStormEntity body=residentWitherStorm;
        if (body==null || !body.isAlive() || candidate==null || !candidate.isAlive()
                || candidate.level()!=level() || candidate.isSpectator() || WitherStormEntity.isStormFamily(candidate)
                || !canAttack(candidate) || isAlliedTo(candidate) || body.isAlliedTo(candidate)) return false;
        // 部件是原版 Monster 而非 IOwned，传部件会错误走野怪选玩家分支。
        if(this instanceof WitherStormHeadEntity head && !head.canFace(candidate)) return false;
        if(body.boarding(this)) return false;
        return !automatic || (body.orders.enabled(5) && MobUtil.isOwnedTargetable(body,candidate));
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target!=null && !eligible(target,false)) return;
        super.setTarget(target);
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
        this.entityData.define(DANCE_POS,java.util.Optional.empty());
        this.entityData.define(DATA_SPLIT, false);
        this.entityData.define(OUTER_ARM,false);
        entityData.define(VANISH,0L);
        entityData.define(VANISH_END,0);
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
        return this.entityData.get(DANCE_POS).orElse(null);
    }

    @Override
    public void setJukeboxToDanceTo(@Nullable BlockPos pos) {
        if(!level().isClientSide)this.entityData.set(DANCE_POS,java.util.Optional.ofNullable(pos));
    }

    protected boolean hasLivingResident() {
        return this.residentWitherStorm != null && this.residentWitherStorm.isAlive();
    }

    @Override
    public void tick() {
        if (!level().isClientSide && getTarget()!=null && (!eligible(getTarget(),false)
                || !StormPartTarget.inRange(distanceToSqr(getTarget()),
                getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE),false))) setTarget(null);
        super.tick();
        this.stormOwnerResolved = false;
        StormJukeboxDance.tick(this, this);
        if (!entityData.get(OUTER_ARM) && this.getY() > 200.0D) {
            this.setPos(this.getX(), 200.0D, this.getZ());
        } else if (!entityData.get(OUTER_ARM) && this.getY() < 0.0D) {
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
        return (storm!=null && entity instanceof LivingEntity living && storm.isAllyWith(living))
                || WitherStormAllies.isAllyOf(this.getStormOwner(), entity) || super.isAlliedTo(entity);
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
