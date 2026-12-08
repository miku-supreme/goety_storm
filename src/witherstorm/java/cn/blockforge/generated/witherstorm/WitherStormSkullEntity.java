package cn.blockforge.generated.witherstorm;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import com.Polarice3.Goety.common.entities.util.AlliedEffectCloud;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.entity.PartEntity;

public class WitherStormSkullEntity extends AbstractHurtingProjectile {

    public float damage = 20.0F;

    private static final double SPEED_MULTIPLIER = 1.25D;

    private static final float COMMAND_BLOCK_WITHER_EXPLOSION_RADIUS = 2.5F;

    private static final float WITHER_STORM_SKULL_MAX_HEALTH_FRACTION = 0.10F;

    private static final float COMMAND_BLOCK_WITHER_SKULL_MAX_HEALTH_FRACTION = 0.09F;

    private static final ResourceKey<DamageType> STORM_SKULL_PIERCE =
            ResourceKey.create(Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath("goety_storm", "storm_skull_pierce"));

    private static final ResourceKey<DamageType> STORM_SKULL_PIERCE_FORCE =
            ResourceKey.create(Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath("goety_storm", "storm_skull_pierce_invuln"));

    private static final Set<LivingEntity> SHIELD_PIERCE_TARGETS =
            Collections.newSetFromMap(new WeakHashMap<>());

    public static boolean isShieldPiercing(LivingEntity blocker) {
        return SHIELD_PIERCE_TARGETS.contains(blocker);
    }

    private boolean forcePierce = true;

    public void setForcePierce(boolean forcePierce) {
        this.forcePierce = forcePierce;
    }

    private static boolean piercingHit(LivingEntity victim, Hit hit) {
        SHIELD_PIERCE_TARGETS.add(victim);
        try {
            return hit.run();
        } finally {
            SHIELD_PIERCE_TARGETS.remove(victim);
        }
    }

    private DamageSource skullSource(Entity causingEntity) {
        return this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolder(STORM_SKULL_PIERCE)
                .<DamageSource>map(holder -> new DamageSource(holder, this, causingEntity))
                .orElseGet(() -> causingEntity instanceof LivingEntity living
                        ? this.damageSources().mobProjectile(this, living)
                        : this.damageSources().magic());
    }

    private DamageSource forcedSkullSource() {
        return this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolder(STORM_SKULL_PIERCE_FORCE)
                .<DamageSource>map(holder -> new DamageSource(holder, this, this))
                .orElseGet(() -> skullSource(this));
    }

    @Nullable
    private static LivingEntity resolveVictim(Entity entityHit) {
        if (entityHit instanceof LivingEntity living) {
            return living;
        }
        if (entityHit instanceof PartEntity<?> part && part.getParent() instanceof LivingEntity parent) {
            return parent;
        }
        Entity root = entityHit.getRootVehicle();
        if (root instanceof LivingEntity living) {
            return living;
        }
        return null;
    }

    private void hurtRawEntityHit(Entity entityHit) {
        if (!entityHit.isAlive()) {
            return;
        }
        DamageSource source = skullSource(this);
        entityHit.hurt(source, this.damage);
    }

    private boolean applySkullHit(Entity hitEntity, LivingEntity victim, LivingEntity shooter,
            float amount) {
        DamageSource source = skullSource(shooter);
        victim.invulnerableTime = 0;
        boolean hurt = piercingHit(victim, () -> hitEntity.hurt(source, amount));
        if (!hurt && hitEntity != victim && victim.isAlive()) {
            victim.invulnerableTime = 0;
            hurt = piercingHit(victim, () -> victim.hurt(source, amount));
        }
        if (!hurt && victim.isAlive()) {
            victim.invulnerableTime = 0;
            DamageSource forced = skullSource(this);
            hurt = piercingHit(victim, () -> victim.hurt(forced, amount));
        }
        if (!hurt && victim.isAlive() && this.forcePierce && canForceThrough(victim)) {
            victim.invulnerableTime = 0;
            DamageSource breach = forcedSkullSource();
            hurt = piercingHit(victim, () -> victim.hurt(breach, amount));
        }
        return hurt;
    }

    private static boolean canForceThrough(LivingEntity victim) {
        return !victim.isInvulnerable() && !(victim instanceof Player);
    }

    private static float meleeDamage(Mob attacker, LivingEntity victim) {
        return (float) attacker.getAttributeValue(Attributes.ATTACK_DAMAGE)
                + EnchantmentHelper.getDamageBonus(attacker.getMainHandItem(), victim.getMobType());
    }

    private void piercingHurt(LivingEntity victim, LivingEntity attacker, float amount) {
        applySkullHit(victim, victim, attacker, amount);
    }

    @FunctionalInterface
    private interface Hit {
        boolean run();
    }

    public WitherStormSkullEntity(EntityType<? extends WitherStormSkullEntity> type, Level level) {
        super(type, level);
    }

    public WitherStormSkullEntity(Level level, LivingEntity shooter, double dx, double dy, double dz) {
        super(WitherStormEntities.WITHER_STORM_SKULL.get(), shooter, dx, dy, dz, level);
        boostSpeed();
    }

    public WitherStormSkullEntity(Level level, double x, double y, double z,
            double dx, double dy, double dz) {
        super(WitherStormEntities.WITHER_STORM_SKULL.get(), x, y, z, dx, dy, dz, level);
        boostSpeed();
    }

    private void boostSpeed() {
        this.xPower *= SPEED_MULTIPLIER;
        this.yPower *= SPEED_MULTIPLIER;
        this.zPower *= SPEED_MULTIPLIER;
    }

    @Override
    public net.minecraft.world.entity.EntityDimensions getDimensions(
            net.minecraft.world.entity.Pose pose) {
        return net.minecraft.world.entity.EntityDimensions.scalable(1.0F, 1.0F);
    }

    @Override
    protected float getInertia() {
        return 0.95F;
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return this.random.nextInt(2) == 0 ? ParticleTypes.LAVA : ParticleTypes.LARGE_SMOKE;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }

    @Override
    public float getBlockExplosionResistance(Explosion explosion, BlockGetter level, BlockPos pos,
            BlockState state, FluidState fluid, float resistance) {
        return WitherBoss.canDestroy(state) ? Math.min(0.8F, resistance) : resistance;
    }

    @Override
    protected void onHit(HitResult result) {
        if (this.level().isClientSide) {
            return;
        }
        Entity owner = this.getOwner();
        boolean fromHead = owner instanceof WitherStormHeadEntity;
        float explosionRadius = fromHead ? 6.0F
                : (owner instanceof CommandBlockWitherEntity
                        ? COMMAND_BLOCK_WITHER_EXPLOSION_RADIUS : 2.0F);

        if (result.getType() == HitResult.Type.ENTITY) {
            Entity entityHit = ((EntityHitResult) result).getEntity();
            LivingEntity victim = resolveVictim(entityHit);
            if (owner instanceof Mob mob
                    && !mob.isAlliedTo(entityHit)
                    && (victim == null || !mob.isAlliedTo(victim))) {
                Difficulty difficulty = this.level().getDifficulty();
                byte duration = 20;
                if (difficulty == Difficulty.NORMAL) {
                    duration = 40;
                } else if (difficulty == Difficulty.HARD) {
                    duration = 80;
                }

                if (victim != null) {
                    boolean hurt = applySkullHit(entityHit, victim, mob, meleeDamage(mob, victim));
                    if (hurt) {
                        this.doEnchantDamageEffects(mob, victim);
                    }
                    if (!victim.isInvulnerable()) {
                        applyStormEffects(victim, duration, difficulty);
                        for (LivingEntity other : this.level().getEntitiesOfClass(LivingEntity.class,
                                this.getBoundingBox().inflate(6.0D), e -> e != mob)) {
                            if (!mob.isAlliedTo(other)) {
                                applySkullHit(other, other, mob, meleeDamage(mob, other));
                            }
                        }
                        piercingHurt(victim, mob, this.damage);
                        applyShooterEnchantments(mob, victim);
                        applyMaxHealthDamage(mob, victim, owner);

                        spawnWitherCloud(duration, difficulty, mob);
                        if (!victim.isAlive()) {
                            mob.heal(25.0F);
                        }
                    }
                } else {
                    hurtRawEntityHit(entityHit);
                }
            }
        }

        explode(explosionRadius);
        this.discard();
    }

    private static void applyStormEffects(LivingEntity victim, byte duration, Difficulty difficulty) {
        int minutes = 20 * duration;
        int amp = difficulty.getId();
        victim.addEffect(new MobEffectInstance(MobEffects.CONFUSION, minutes));
        victim.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, minutes, amp));
        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, minutes, amp));
        victim.addEffect(new MobEffectInstance(MobEffects.WITHER, -1, 3));
    }

    private void spawnWitherCloud(byte duration, Difficulty difficulty, Mob owner) {
        AlliedEffectCloud cloud = new AlliedEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
        cloud.setOwner(owner);
        cloud.setParticle(ParticleTypes.SMOKE);
        cloud.addEffect(new MobEffectInstance(MobEffects.WITHER, 40 * duration, 1 + difficulty.getId()));
        cloud.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20 * duration));
        cloud.setRadius(4.0F);
        cloud.setDuration(120);
        this.level().addFreshEntity(cloud);
    }

    private void explode(float radius) {
        boolean griefing = WitherStormConfig.blockDestructionAllowed()
                && this.level().getGameRules().getBoolean(
                        net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);
        this.level().explode(this, this.getX(), this.getY(), this.getZ(), radius,
                griefing ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);
        if (this.getOwner() instanceof CommandBlockWitherEntity) {
            spawnScaledExplosionParticles(radius);
        }
    }

    private static final float EXPLOSION_PARTICLES_PER_POWER = 4.0F;

    private static final double EXPLOSION_PARTICLE_SPREAD_PER_POWER = 0.55D;

    private static final float BIG_EXPLOSION_EMITTER_RADIUS = 2.0F;

    private void spawnScaledExplosionParticles(float power) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        int extra = Math.max(1, Math.round(EXPLOSION_PARTICLES_PER_POWER * power)) - 1;
        if (extra <= 0) {
            return;
        }
        double spread = EXPLOSION_PARTICLE_SPREAD_PER_POWER * power;
        serverLevel.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(),
                extra, spread, spread, spread, 0.0D);
        if (power >= BIG_EXPLOSION_EMITTER_RADIUS) {
            serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                    this.getX(), this.getY(), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private void applyMaxHealthDamage(Mob shooter, LivingEntity victim, Entity owner) {
        float fraction = owner instanceof WitherStormHeadEntity
                ? WITHER_STORM_SKULL_MAX_HEALTH_FRACTION
                : (owner instanceof CommandBlockWitherEntity
                        ? COMMAND_BLOCK_WITHER_SKULL_MAX_HEALTH_FRACTION : 0.0F);
        if (fraction <= 0.0F || !victim.isAlive()) {
            return;
        }
        piercingHurt(victim, shooter, victim.getMaxHealth() * fraction);
    }

    private void applyShooterEnchantments(Mob shooter, LivingEntity victim) {
        ItemStack weapon = shooter.getMainHandItem();
        if (weapon.isEmpty() || !victim.isAlive()) {
            return;
        }
        float bonus = EnchantmentHelper.getDamageBonus(weapon, victim.getMobType());
        if (bonus > 0.0F) {
            piercingHurt(victim, shooter, bonus);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || this.isRemoved()) {
            return;
        }
        Entity owner = this.getOwner();
        if (owner instanceof Mob mob) {
            for (LivingEntity multi : this.level().getEntitiesOfClass(LivingEntity.class,
                    this.getBoundingBox().inflate(4.0D), LivingEntity::isMultipartEntity)) {
                if (multi.isAlive() && !mob.isAlliedTo(multi)) {
                    this.onHit(new EntityHitResult(multi));
                    break;
                }
            }
        }
    }

    @Override
    public boolean isOnFire() {
        return false;
    }
}
