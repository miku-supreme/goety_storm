package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.api.entities.IShielded;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MobUtil;
import cn.blockforge.generated.goetysupreme.util.MagicDamage;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractBulwarkGuard extends Summoned implements IShielded {
    // 基础属性与战斗数值改由 BulwarkGuardServantConfig 提供（用户 2026-12-08）：
    // max_health / attack_damage / movement_speed / armor / armor_toughness /
    // knockback_resistance / follow_range / shield_health / attack_knockback /
    // target_speed_multiplier / charge_speed_multiplier / charge_cooldown_ticks /
    // charge_max_ticks / attack_range / charge_attack_range /
    // charge_damage_multiplier / scaling_base_attack_damage
    private static final int ATTACK_HIT_TICK = 7;
    private static final int ATTACK_ANIMATION_TICKS = 18;
    private static final int ATTACK_BROKEN_ANIMATION_TICKS = 16;
    private static final int CHARGE_END_ANIMATION_TICKS = 18;
    private static final int SHIELD_BREAK_TICKS = 29;
    private static final int CHARGE_PURSUIT_TICKS = 200;
    private static final double CHARGE_MIN_DISTANCE = 10.0D;
    private static final UUID OLD_TARGET_SPEED_UUID =
            UUID.fromString("9c2f4a71-3d58-4e6b-8a17-5b0d2c4e9f31");
    private static final EntityDataAccessor<Boolean> DATA_SHIELD =
            SynchedEntityData.defineId(AbstractBulwarkGuard.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_SHIELD_HEALTH =
            SynchedEntityData.defineId(AbstractBulwarkGuard.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_CHARGING =
            SynchedEntityData.defineId(AbstractBulwarkGuard.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_CHARGE_YAW =
            SynchedEntityData.defineId(AbstractBulwarkGuard.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> DATA_ACTION =
            SynchedEntityData.defineId(AbstractBulwarkGuard.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> DATA_COMBAT =
            SynchedEntityData.defineId(AbstractBulwarkGuard.class, EntityDataSerializers.BOOLEAN);
    public static final byte ACTION_NONE = 0;
    public static final byte ACTION_ATTACK = 1;
    public static final byte ACTION_BREAK = 2;
    public static final byte ACTION_CHARGE = 3;
    public static final byte ACTION_CHARGE_END = 4;
    public final AnimationState walkAnimation = new AnimationState();
    public final AnimationState walkBrokenAnimation = new AnimationState();
    public final AnimationState idleAnimation = new AnimationState();
    public final AnimationState idleBrokenAnimation = new AnimationState();
    public final AnimationState idleCombatAnimation = new AnimationState();
    public final AnimationState idleCombatBrokenAnimation = new AnimationState();
    public final AnimationState attackAnimation = new AnimationState();
    public final AnimationState attackBrokenAnimation = new AnimationState();
    public final AnimationState shieldBreakAnimation = new AnimationState();
    public final AnimationState chargeAnimation = new AnimationState();
    public final AnimationState chargeEndAnimation = new AnimationState();
    public final AnimationState stayAnimation = new AnimationState();
    public final AnimationState stayBrokenAnimation = new AnimationState();
    private AnimationState lastAnim;
    private int attackTick = -1;
    private int breakTick = -1;
    private int chargeTick = -1;
    private int chargeEndTick = -1;
    private int chargeCooldown;
    private int chargePursuitTicks;
    private LivingEntity chargePursuitTarget;
    private boolean chargeAfterShieldBreak;
    private float shieldDamageRemainder;

    protected AbstractBulwarkGuard(EntityType<? extends AbstractBulwarkGuard> type, Level level) {
        super(type, level);
        this.setMaxUpStep(1.0F);
        this.setPersistenceRequired();
        this.xpReward = 15;
    }

    @Override
    public double getFollowSpeed() {
        return cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.TARGET_SPEED_MULTIPLIER.get();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.MAX_HEALTH.get())
                .add(Attributes.ARMOR,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ARMOR.get())
                .add(Attributes.ARMOR_TOUGHNESS,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ARMOR_TOUGHNESS.get())
                .add(Attributes.MOVEMENT_SPEED,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.MOVEMENT_SPEED.get())
                .add(Attributes.ATTACK_DAMAGE,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_DAMAGE.get())
                .add(Attributes.ATTACK_KNOCKBACK,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_KNOCKBACK.get())
                .add(Attributes.KNOCKBACK_RESISTANCE,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.KNOCKBACK_RESISTANCE.get())
                .add(Attributes.FOLLOW_RANGE,
                        cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.FOLLOW_RANGE.get());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SHIELD, true);
        this.entityData.define(DATA_SHIELD_HEALTH,
                cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.SHIELD_HEALTH.get());
        this.entityData.define(DATA_CHARGING, false);
        this.entityData.define(DATA_CHARGE_YAW, 0.0F);
        this.entityData.define(DATA_ACTION, ACTION_NONE);
        this.entityData.define(DATA_COMBAT, false);
    }

    @Override
    public boolean hasShield() {
        return this.entityData.get(DATA_SHIELD);
    }

    @Override
    public void setShield(boolean shield) {
        boolean repaired = shield && !this.hasShield();
        this.entityData.set(DATA_SHIELD, shield);
        if (shield) {
            this.chargePursuitTicks = 0;
            this.chargePursuitTarget = null;
            this.chargeAfterShieldBreak = false;
        }
        if (repaired && !this.level().isClientSide) {
            this.attackTick = -1;
            this.breakTick = -1;
            this.chargeTick = -1;
            this.chargeEndTick = -1;
            this.setCharging(false);
            this.setAction(ACTION_NONE);
        }
        this.updateKnockbackResistance();
    }

    @Override
    public int getShieldHealth() {
        return this.entityData.get(DATA_SHIELD_HEALTH);
    }

    @Override
    public void setShieldHealth(int shieldHealth) {
        this.entityData.set(DATA_SHIELD_HEALTH, Mth.clamp(shieldHealth, 0, this.getMaxShieldHealth()));
        this.shieldDamageRemainder = 0.0F;
    }

    @Override
    public int getMaxShieldHealth() {
        return cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.SHIELD_HEALTH.get();
    }

    @Override
    public boolean isShieldRepair(ItemStack stack) {
        return stack.is(com.Polarice3.Goety.common.items.ModItems.CURSED_METAL_INGOT.get());
    }

    @Override
    public void addShieldedData(CompoundTag tag) {
        tag.putBoolean("HasShield", this.hasShield());
        tag.putInt("ShieldHealth", this.getShieldHealth());
        tag.putFloat("ShieldDamageRemainder", this.shieldDamageRemainder);
        tag.putInt("ChargeCooldown", this.chargeCooldown);
        tag.putBoolean("ChargeAfterShieldBreak", this.chargeAfterShieldBreak);
    }

    @Override
    public void readShieldedData(CompoundTag tag) {
        if (tag.contains("HasShield")) {
            this.setShield(tag.getBoolean("HasShield"));
        }
        if (tag.contains("ShieldHealth")) {
            this.setShieldHealth(tag.getInt("ShieldHealth"));
        }
        this.shieldDamageRemainder = Mth.clamp(tag.getFloat("ShieldDamageRemainder"), 0.0F, 1.0F);
        this.chargeCooldown = Math.max(0, tag.getInt("ChargeCooldown"));
        this.chargeAfterShieldBreak = !this.hasShield() && tag.getBoolean("ChargeAfterShieldBreak");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.addShieldedData(tag);
        tag.putInt("AttackTick", this.attackTick);
        tag.putInt("BreakTick", this.breakTick);
        tag.putInt("ChargeTick", this.chargeTick);
        tag.putInt("ChargeEndTick", this.chargeEndTick);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.readShieldedData(tag);
        this.attackTick = tag.contains("AttackTick") ? tag.getInt("AttackTick") : -1;
        this.breakTick = tag.contains("BreakTick") ? tag.getInt("BreakTick") : -1;
        this.chargeTick = tag.contains("ChargeTick") ? tag.getInt("ChargeTick") : -1;
        this.chargeEndTick = tag.contains("ChargeEndTick") ? tag.getInt("ChargeEndTick") : -1;
        this.setCharging(!this.hasShield() && this.chargeTick >= 0);
        this.setAction(this.isStunned() ? ACTION_BREAK : this.isCharging() ? ACTION_CHARGE
                : this.chargeEndTick >= 0 ? ACTION_CHARGE_END : this.attackTick >= 0 ? ACTION_ATTACK : ACTION_NONE);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(OLD_TARGET_SPEED_UUID);
        }
        this.updateKnockbackResistance();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || MagicDamage.isMagic(source) || source.is(DamageTypeTags.IS_FIRE) || !this.hasShield()) {
            return super.hurt(source, amount);
        }
        if (this.level().isClientSide || !this.isAlive() || !(amount > 0.0F)
                || this.isInvulnerableTo(source)) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (attacker != null && (attacker == this.getTrueOwner()
                || this.isAlliedTo(attacker) || attacker.isAlliedTo(this))) {
            return false;
        }
        if (attacker instanceof LivingEntity living && source.getDirectEntity() == attacker
                && (living.getMainHandItem().getItem() instanceof AxeItem
                || living.getOffhandItem().getItem() instanceof AxeItem)) {
            this.breakShieldNow();
            return false;
        }
        float reducedAmount = amount;
        if (!source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            reducedAmount = CombatRules.getDamageAfterAbsorb(amount,
                    (float) this.getArmorValue(),
                    (float) this.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
        }
        float accumulated = reducedAmount + this.shieldDamageRemainder;
        if (accumulated >= this.getShieldHealth()) {
            this.breakShieldNow();
        } else {
            int spent = Mth.floor(accumulated);
            this.setShieldHealth(this.getShieldHealth() - spent);
            this.shieldDamageRemainder = accumulated - spent;
            this.playSound(SoundEvents.SHIELD_BLOCK, 1.0F, 1.0F);
        }
        if (attacker instanceof LivingEntity living && this.canHarm(living)) {
            this.setLastHurtByMob(living);
        }
        return false;
    }

    public void breakShieldNow() {
        if (this.level().isClientSide || !this.hasShield()) {
            return;
        }
        this.setShield(false);
        this.setShieldHealth(0);
        this.attackTick = -1;
        this.chargeTick = -1;
        this.chargeEndTick = -1;
        this.setCharging(false);
        this.breakTick = 0;
        this.chargeAfterShieldBreak = true;
        this.getNavigation().stop();
        this.setAction(ACTION_BREAK);
        this.playSound(ModSounds.SHIELD_BREAK.get(), 1.5F, 1.0F);
    }

    private void updateKnockbackResistance() {
        AttributeInstance resistance = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (resistance != null) {
            resistance.setBaseValue(this.hasShield() || this.isCharging() ? 1.0D : 0.6D);
        }
    }

    @Override
    public void knockback(double strength, double x, double z) {
        if (!this.hasShield() && !this.isCharging()) {
            super.knockback(strength, x, z);
        }
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDeadOrDying();
    }

    public byte getAction() {
        return this.entityData.get(DATA_ACTION);
    }

    public void setAction(byte action) {
        this.entityData.set(DATA_ACTION, action);
    }

    public boolean isCharging() {
        return this.entityData.get(DATA_CHARGING);
    }

    public void setCharging(boolean charging) {
        this.entityData.set(DATA_CHARGING, charging);
        this.updateKnockbackResistance();
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new BulwarkChargeGoal(this));
        this.goalSelector.addGoal(1, new BulwarkMeleeGoal(this));
        this.goalSelector.addGoal(4, new BulwarkApproachGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            this.tickClientAnimations();
            return;
        }
        if (!this.isAlive()) {
            return;
        }
        this.updateChargePursuit();
        LivingEntity target = this.getTarget();
        this.entityData.set(DATA_COMBAT, target != null && target.isAlive());
        if (this.hasAttackFacing()) {
            this.faceAttackTarget();
        }
        if (this.chargeCooldown > 0) {
            --this.chargeCooldown;
        }
        if (this.breakTick >= 0) {
            this.stopActionMovement();
            if (++this.breakTick >= SHIELD_BREAK_TICKS) {
                this.breakTick = -1;
                this.setAction(ACTION_NONE);
            }
        } else if (this.chargeEndTick >= 0) {
            this.stopActionMovement();
            if (++this.chargeEndTick >= CHARGE_END_ANIMATION_TICKS) {
                this.chargeEndTick = -1;
                this.setAction(ACTION_NONE);
            }
        } else if (this.attackTick >= 0) {
            this.stopActionMovement();
            ++this.attackTick;
            if (this.attackTick == ATTACK_HIT_TICK) {
                this.performStab();
            }
            int length = this.hasShield() ? ATTACK_ANIMATION_TICKS : ATTACK_BROKEN_ANIMATION_TICKS;
            if (this.attackTick >= length) {
                this.attackTick = -1;
                this.setAction(ACTION_NONE);
            }
        }
    }

    private boolean hasAttackFacing() {
        byte action = this.getAction();
        return action == ACTION_ATTACK || action == ACTION_CHARGE || action == ACTION_CHARGE_END;
    }

    private void faceAttackTarget() {
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            MobUtil.instaLook(this, target);
            if (this.isCharging() && !this.level().isClientSide) {
                this.entityData.set(DATA_CHARGE_YAW, this.getYRot());
            }
        }
    }

    @Override
    public float tickHeadTurn(float yaw, float speed) {
        if (this.hasAttackFacing()) {
            if (this.isCharging()) {
                if (this.level().isClientSide) {
                    this.setYRot(this.entityData.get(DATA_CHARGE_YAW));
                } else {
                    this.faceAttackTarget();
                }
            }
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
            return speed;
        }
        return super.tickHeadTurn(yaw, speed);
    }

    @Override
    public void travel(Vec3 movement) {
        if (this.isCharging()) {
            if (!this.level().isClientSide) {
                this.faceAttackTarget();
            }
            super.travel(Vec3.ZERO);
        } else {
            super.travel(movement);
        }
    }

    private void stopActionMovement() {
        this.getNavigation().stop();
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(0.0D, motion.y, 0.0D);
        this.setSpeed(0.0F);
    }

    public boolean isStunned() {
        return this.breakTick >= 0;
    }

    private void updateChargePursuit() {
        LivingEntity target = this.getTarget();
        if (!this.isAlive() || this.hasShield() || this.isCharging() || this.isStunned()
                || this.chargeEndTick >= 0 || this.isStaying() || this.isCommanded()
                || target == null || !this.canHarm(target)) {
            this.chargePursuitTicks = 0;
            this.chargePursuitTarget = null;
            return;
        }
        if (this.chargePursuitTarget != target) {
            this.chargePursuitTarget = target;
            this.chargePursuitTicks = 0;
        }
        if (this.chargePursuitTicks < CHARGE_PURSUIT_TICKS) {
            ++this.chargePursuitTicks;
        }
    }

    public boolean canStartCharge() {
        LivingEntity target = this.getTarget();
        return !this.hasShield() && this.getAction() == ACTION_NONE
                && this.chargeCooldown <= 0 && !this.isStunned() && !this.isCommanded()
                && !this.isStaying() && target != null && this.canHarm(target)
                && ((this.chargePursuitTarget == target && this.chargePursuitTicks >= CHARGE_PURSUIT_TICKS)
                        || ((this.chargeAfterShieldBreak || this.distanceTo(target) > CHARGE_MIN_DISTANCE)
                                && this.hasLineOfSight(target)));
    }

    public void startCharge() {
        if (!this.canStartCharge()) {
            return;
        }
        this.chargeCooldown =
                cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.CHARGE_COOLDOWN_TICKS.get();
        this.chargePursuitTicks = 0;
        this.chargePursuitTarget = null;
        this.chargeAfterShieldBreak = false;
        this.chargeTick = 0;
        this.getNavigation().stop();
        this.setCharging(true);
        this.setAction(ACTION_CHARGE);
        this.faceAttackTarget();
    }

    public void tickCharge() {
        if (!this.isCharging() || this.chargeTick < 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (!this.isAlive() || this.isStaying() || this.isCommanded()
                || target == null || !this.canHarm(target)) {
            this.endCharge();
            return;
        }
        if (this.chargeTick >= cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.CHARGE_MAX_TICKS.get()) {
            this.endCharge();
            return;
        }
        ++this.chargeTick;
        this.faceAttackTarget();
        Vec3 direction = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
        if (direction.lengthSqr() > 1.0E-6D) {
            direction = direction.normalize();
            double speed = this.getAttributeValue(Attributes.MOVEMENT_SPEED)
                    * cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.CHARGE_SPEED_MULTIPLIER.get();
            this.setDeltaMovement(direction.x * speed, this.getDeltaMovement().y, direction.z * speed);
        }
        List<LivingEntity> targets = this.attackTargets(
                cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.CHARGE_ATTACK_RANGE.get());
        if (!targets.isEmpty()) {
            boolean hit = false;
            for (LivingEntity living : targets) {
                if (living.hurt(this.getServantAttack(),
                        (float) (this.getAttributeValue(Attributes.ATTACK_DAMAGE)
                                * cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.CHARGE_DAMAGE_MULTIPLIER.get()))) {
                    hit = true;
                    MobUtil.forcefulKnockBack(living,
                            this.getAttributeValue(Attributes.ATTACK_KNOCKBACK) * 0.5D,
                            Mth.sin(this.getYRot() * Mth.DEG_TO_RAD),
                            -Mth.cos(this.getYRot() * Mth.DEG_TO_RAD), 0.5D);
                }
            }
            if (hit) {
                this.playSound(ModSounds.PIKER_PIKE.get(), 1.0F, 0.9F);
            }
            this.endCharge();
        }
    }

    public void endCharge() {
        if (!this.isCharging()) {
            return;
        }
        this.chargeTick = -1;
        this.setCharging(false);
        this.stopActionMovement();
        this.chargeEndTick = 0;
        this.setAction(ACTION_CHARGE_END);
    }

    public void doBulwarkAttack() {
        if (this.getAction() != ACTION_NONE || this.isStunned()
                || this.chargeAfterShieldBreak || this.canStartCharge()) {
            return;
        }
        this.attackTick = 0;
        this.getNavigation().stop();
        this.setAction(ACTION_ATTACK);
        this.faceAttackTarget();
    }

    private float scaledDamage(float damage) {
        return (float) (damage * this.getAttributeValue(Attributes.ATTACK_DAMAGE)
                / cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.SCALING_BASE_ATTACK_DAMAGE.get());
    }

    private boolean canHarm(LivingEntity living) {
        return living != this && living.isAlive() && living.isPickable()
                && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(living)
                && living != this.getTrueOwner() && !this.isAlliedTo(living)
                && !living.isAlliedTo(this) && this.canAttack(living);
    }

    private List<LivingEntity> attackTargets(double range) {
        Vec3 look = this.getViewVector(1.0F);
        AABB area = this.getBoundingBox().expandTowards(look.scale(range));
        return this.level().getEntitiesOfClass(LivingEntity.class, area,
                living -> this.canHarm(living) && this.hasLineOfSight(living));
    }

    private void performStab() {
        boolean hit = false;
        for (LivingEntity living : this.attackTargets(cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_RANGE.get())) {
            hit |= living.hurt(this.getServantAttack(), this.scaledDamage(12.0F));
        }
        if (hit) {
            this.playSound(ModSounds.PIKER_PIKE.get(), 1.0F, 0.9F);
        }
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event == 4 || event == 5 || event == 6) {
            this.handleShieldedEvent(event);
        } else {
            super.handleEntityEvent(event);
        }
    }

    @Override
    public void animateAttack() {
        this.attackAnimation.stop();
        this.attackBrokenAnimation.stop();
        (this.hasShield() ? this.attackAnimation : this.attackBrokenAnimation).start(this.tickCount);
    }

    public void tickClientAnimations() {
        AnimationState target = this.isAlive() ? this.currentAnimState() : null;
        if (target != this.lastAnim) {
            for (AnimationState state : new AnimationState[]{this.walkAnimation, this.walkBrokenAnimation,
                    this.idleAnimation, this.idleBrokenAnimation, this.idleCombatAnimation,
                    this.idleCombatBrokenAnimation, this.attackAnimation, this.attackBrokenAnimation,
                    this.shieldBreakAnimation, this.chargeAnimation, this.chargeEndAnimation,
                    this.stayAnimation, this.stayBrokenAnimation}) {
                state.stop();
            }
            this.lastAnim = target;
        }
        if (target != null) {
            target.startIfStopped(this.tickCount);
        }
    }

    public AnimationState currentAnimState() {
        if (this.getAction() == ACTION_BREAK) {
            return this.shieldBreakAnimation;
        }
        if (this.isCharging()) {
            return this.chargeAnimation;
        }
        if (this.getAction() == ACTION_CHARGE_END) {
            return this.chargeEndAnimation;
        }
        if (this.getAction() == ACTION_ATTACK) {
            return this.hasShield() ? this.attackAnimation : this.attackBrokenAnimation;
        }
        if (this.isMoving()) {
            return this.hasShield() ? this.walkAnimation : this.walkBrokenAnimation;
        }
        if (this.isStaying() && !this.isPassenger()) {
            return this.hasShield() ? this.stayAnimation : this.stayBrokenAnimation;
        }
        if (this.entityData.get(DATA_COMBAT)) {
            return this.hasShield() ? this.idleCombatAnimation : this.idleCombatBrokenAnimation;
        }
        return this.hasShield() ? this.idleAnimation : this.idleBrokenAnimation;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_SKELETON_AMBIENT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return SoundEvents.WITHER_SKELETON_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        this.playSound(SoundEvents.WITHER_SKELETON_STEP, 0.15F, 1.0F);
    }

    @Override
    public net.minecraft.sounds.SoundSource getSoundSource() {
        return net.minecraft.sounds.SoundSource.HOSTILE;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
        return effect.getEffect() != net.minecraft.world.effect.MobEffects.WITHER && super.canBeAffected(effect);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType spawnType, SpawnGroupData spawnGroupData, CompoundTag tag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData, tag);
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
        this.setDropChance(EquipmentSlot.HEAD, 0.0F);
        this.setShield(true);
        this.setShieldHealth(
                cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.SHIELD_HEALTH.get());
        this.updateKnockbackResistance();
        return data;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
    }

    static final class BulwarkMeleeGoal extends Goal {
        private final AbstractBulwarkGuard guard;

        BulwarkMeleeGoal(AbstractBulwarkGuard guard) {
            this.guard = guard;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            byte action = this.guard.getAction();
            return action == ACTION_ATTACK || action == ACTION_BREAK || action == ACTION_CHARGE_END;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse() && this.guard.isAlive();
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }

        @Override
        public void tick() {
            this.guard.getNavigation().stop();
            LivingEntity target = this.guard.getTarget();
            if (target != null && target.isAlive()) {
                if (this.guard.hasAttackFacing()) {
                    this.guard.faceAttackTarget();
                } else {
                    this.guard.getLookControl().setLookAt(target,
                            this.guard.getMaxHeadYRot(), this.guard.getMaxHeadXRot());
                }
            }
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
    }

    static final class BulwarkApproachGoal extends MeleeAttackGoal {
        private final AbstractBulwarkGuard guard;

        BulwarkApproachGoal(AbstractBulwarkGuard guard) {
            super(guard, cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.TARGET_SPEED_MULTIPLIER.get(), true);
            this.guard = guard;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.guard.getTarget();
            return target != null && this.guard.canHarm(target) && !this.guard.isStunned()
                    && !this.guard.isCharging() && this.guard.chargeEndTick < 0
                    && this.guard.attackTick < 0
                    && ((!this.guard.isCommanded() && !this.guard.isStaying())
                            || this.guard.attackTargets(cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_RANGE.get()).contains(target))
                    && !this.guard.canStartCharge() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.guard.getTarget();
            return target != null && this.guard.canHarm(target) && !this.guard.isStunned()
                    && !this.guard.isCharging() && this.guard.chargeEndTick < 0
                    && this.guard.attackTick < 0
                    && ((!this.guard.isCommanded() && !this.guard.isStaying())
                            || this.guard.attackTargets(cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_RANGE.get()).contains(target))
                    && !this.guard.canStartCharge() && super.canContinueToUse();
        }

        @Override
        public void tick() {
            LivingEntity target = this.guard.getTarget();
            if (this.guard.isStaying() || this.guard.isCommanded()) {
                this.guard.getNavigation().stop();
                if (target != null) {
                    this.guard.getLookControl().setLookAt(target,
                            this.guard.getMaxHeadYRot(), this.guard.getMaxHeadXRot());
                    this.checkAndPerformAttack(target, this.guard.distanceToSqr(target));
                }
            } else {
                super.tick();
            }
        }

        @Override
        protected double getAttackReachSqr(LivingEntity target) {
            return cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_RANGE.get()
                    * cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_RANGE.get()
                    + target.getBbWidth();
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target, double distanceSquared) {
            if (this.isTimeToAttack() && !this.guard.chargeAfterShieldBreak
                    && this.guard.getAction() == ACTION_NONE
                    && this.guard.attackTargets(cn.blockforge.generated.goetysupreme.config.BulwarkGuardServantConfig.ATTACK_RANGE.get()).contains(target)) {
                this.guard.doBulwarkAttack();
                this.resetAttackCooldown();
            }
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
    }

    static final class BulwarkChargeGoal extends Goal {
        private final AbstractBulwarkGuard guard;

        BulwarkChargeGoal(AbstractBulwarkGuard guard) {
            this.guard = guard;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.guard.canStartCharge();
        }

        @Override
        public void start() {
            this.guard.startCharge();
        }

        @Override
        public void tick() {
            this.guard.tickCharge();
        }

        @Override
        public boolean canContinueToUse() {
            return this.guard.isCharging() && this.guard.isAlive();
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }

        @Override
        public void stop() {
            this.guard.endCharge();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
    }
}
