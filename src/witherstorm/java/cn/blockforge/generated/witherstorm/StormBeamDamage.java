package cn.blockforge.generated.witherstorm;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

final class StormBeamDamage {

    static final int INTERVAL = 20;

    static final float BASE_DAMAGE = 20.0F;

    static final float MAX_HEALTH_FRACTION = 0.05F;

    static final String KEY_LAST = "goety_storm:beam_unpullable_last";

    private static final ResourceKey<DamageType> PIERCING_STRIKE =
            ResourceKey.create(Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath("goety_supreme", "annihilation_strike"));

    private StormBeamDamage() {
    }

    static boolean isBoss(LivingEntity entity) {
        return entity.isMultipartEntity() || entity.getMaxHealth() >= 200.0F;
    }

    static boolean apply(Entity attacker, LivingEntity entity) {
        if (entity.level().isClientSide || !entity.isAlive()) {
            return false;
        }
        CompoundTag data = entity.getPersistentData();
        long now = entity.level().getGameTime();
        long last = data.getLong(KEY_LAST);
        if (last != 0L && now - last < INTERVAL) {
            return false;
        }
        data.putLong(KEY_LAST, now);
        float damage = WitherStormConfig.BEAM_BASE.get().floatValue() + entity.getMaxHealth() * WitherStormConfig.BEAM_RATIO.get().floatValue();
        entity.invulnerableTime = 0;
        boolean applied = entity.hurt(entity.damageSources().wither(), damage);
        if (!applied) {
            return entity.hurt(new DamageSource(entity.level().registryAccess()
                    .registryOrThrow(Registries.DAMAGE_TYPE)
                    .getHolderOrThrow(PIERCING_STRIKE), attacker), damage);
        }
        return true;
    }
}
