package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 盾卫仆从（AbstractBulwarkGuard，含无心盾卫）的可配置数值。
 *
 * <p>7 项基础属性 + 该生物的专属数值（用户 2026-12-08 口径）。
 * 默认值全部照搬原先写死在 {@code AbstractBulwarkGuard:51-65,121-130} 的常量与字面量。
 * 无心盾卫的「盾牌上限 +2」是在这里的 {@code shield_health} 基础上再 +2（见 HeartlessBulwarkGuard）。
 */
public final class BulwarkGuardServantConfig {

    // ---- 7 项基础属性 ----
    public static ForgeConfigSpec.DoubleValue MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue ATTACK_DAMAGE;
    public static ForgeConfigSpec.DoubleValue MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue ARMOR;
    public static ForgeConfigSpec.DoubleValue ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue FOLLOW_RANGE;

    // ---- 盾卫专属 ----
    /** 盾牌血量上限（原 MAX_SHIELD_HEALTH）。 */
    public static ForgeConfigSpec.IntValue SHIELD_HEALTH;
    /** 攻击击退加成（原 Attributes.ATTACK_KNOCKBACK 的 1.0）。 */
    public static ForgeConfigSpec.DoubleValue ATTACK_KNOCKBACK;
    /** 锁定目标后的移速倍率（原 TARGET_SPEED_MULTIPLIER）。 */
    public static ForgeConfigSpec.DoubleValue TARGET_SPEED_MULTIPLIER;
    /** 冲锋时的移速倍率（原 CHARGE_SPEED_MULTIPLIER）。 */
    public static ForgeConfigSpec.DoubleValue CHARGE_SPEED_MULTIPLIER;
    /** 冲锋冷却（tick，原 CHARGE_COOLDOWN_TICKS）。 */
    public static ForgeConfigSpec.IntValue CHARGE_COOLDOWN_TICKS;
    /** 冲锋最长持续（tick，原 CHARGE_MAX_TICKS）。 */
    public static ForgeConfigSpec.IntValue CHARGE_MAX_TICKS;
    /** 普通攻击判定距离（原 ATTACK_RANGE）。 */
    public static ForgeConfigSpec.DoubleValue ATTACK_RANGE;
    /** 冲锋撞击判定距离（原 CHARGE_ATTACK_RANGE）。 */
    public static ForgeConfigSpec.DoubleValue CHARGE_ATTACK_RANGE;
    /** 冲锋撞击的伤害倍率（原冲锋里写死的 1.25）。 */
    public static ForgeConfigSpec.DoubleValue CHARGE_DAMAGE_MULTIPLIER;
    /** 技能伤害按攻击力缩放时的基准攻击力（原 scaledDamage 里写死的 12.0）。 */
    public static ForgeConfigSpec.DoubleValue SCALING_BASE_ATTACK_DAMAGE;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Bulwark guard servant.").push("bulwark_guard_servant");

        MAX_HEALTH = builder
                .defineInRange("max_health", 40.0D, 1.0D, Double.MAX_VALUE);
        ATTACK_DAMAGE = builder
                .defineInRange("attack_damage", 12.0D, 0.0D, Double.MAX_VALUE);
        MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.25D, 0.0D, Double.MAX_VALUE);
        ARMOR = builder
                .defineInRange("armor", 12.0D, 0.0D, Double.MAX_VALUE);
        ARMOR_TOUGHNESS = builder
                .defineInRange("armor_toughness", 5.0D, 0.0D, Double.MAX_VALUE);
        KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 0.6D, 0.0D, 1.0D);
        FOLLOW_RANGE = builder
                .defineInRange("follow_range", 32.0D, 1.0D, 2048.0D);

        SHIELD_HEALTH = builder
                .defineInRange("shield_health", 10, 0, 10000);
        ATTACK_KNOCKBACK = builder
                .defineInRange("attack_knockback", 1.0D, 0.0D, 128.0D);
        TARGET_SPEED_MULTIPLIER = builder
                .defineInRange("target_speed_multiplier", 1.25D, 0.0D, 16.0D);
        CHARGE_SPEED_MULTIPLIER = builder
                .defineInRange("charge_speed_multiplier", 1.5D, 0.0D, 16.0D);
        CHARGE_COOLDOWN_TICKS = builder
                .defineInRange("charge_cooldown_ticks", 200, 0, 100000);
        CHARGE_MAX_TICKS = builder
                .defineInRange("charge_max_ticks", 100, 1, 100000);
        ATTACK_RANGE = builder
                .defineInRange("attack_range", 3.5D, 0.0D, 128.0D);
        CHARGE_ATTACK_RANGE = builder
                .defineInRange("charge_attack_range", 2.5D, 0.0D, 128.0D);
        CHARGE_DAMAGE_MULTIPLIER = builder
                .defineInRange("charge_damage_multiplier", 1.25D, 0.0D, 64.0D);
        SCALING_BASE_ATTACK_DAMAGE = builder
                .defineInRange("scaling_base_attack_damage", 12.0D, 1.0E-4D, Double.MAX_VALUE);

        builder.pop();
    }

    private BulwarkGuardServantConfig() {
    }
}
