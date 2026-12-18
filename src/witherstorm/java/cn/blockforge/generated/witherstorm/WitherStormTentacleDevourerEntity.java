package cn.blockforge.generated.witherstorm;

import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class WitherStormTentacleDevourerEntity extends StormStrikingTentacle {

    private static final double SPLASH_RANGE = 6.0D;

    private static final float MAX_HEALTH_DAMAGE_FRACTION = 0.15F;

    public WitherStormTentacleDevourerEntity(EntityType<? extends WitherStormTentacleDevourerEntity> type,
            Level level) {
        super(type, level, true);
        this.xpReward = 600;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 256.0D)
                .add(Attributes.ATTACK_DAMAGE, 150.0D)
                .add(Attributes.ARMOR, 20.0D);
    }

    @Override
    protected float partEyeHeight() {
        return 6.0F;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target!=null && this.isInvisible()) {
            return;
        }
        super.setTarget(target);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (!hit || this.level().isClientSide) {
            return hit;
        }
        if (!isSilent()) level().playSound(null, target.getX(), target.getY(0.5), target.getZ(),
                WitherStormSounds.WITHER_STORM_TENTACLE_WHACK.get(), getSoundSource(), 10.0F, 0.85F);
        applyMaxHealthDamage(target);
        AABB splash = target.getBoundingBox().inflate(SPLASH_RANGE);
        for (LivingEntity nearby : this.level().getEntitiesOfClass(LivingEntity.class, splash)) {
            if (nearby != target && nearby.isAlive() && !this.isAlliedTo(nearby)
                    && !(nearby instanceof WitherStormPartEntity)) {
                super.doHurtTarget(nearby);
            }
        }
        return true;
    }

    @Override
    protected boolean damagedByStormSkull(Entity source) {
        return source instanceof WitherStormSkullEntity;
    }

    private void applyMaxHealthDamage(Entity target) {
        if (!(target instanceof LivingEntity victim) || !victim.isAlive()) {
            return;
        }
        victim.invulnerableTime = 0;
        victim.hurt(victim.damageSources().mobAttack(this),
                victim.getMaxHealth() * WitherStormConfig.MAW_RATIO.get().floatValue());
    }
}
