package cn.blockforge.generated.witherstorm;

import net.minecraftforge.common.ForgeConfigSpec;

public final class WitherStormConfig {

    public static final ForgeConfigSpec SPEC;
    public static ForgeConfigSpec.BooleanValue BLOCK_DESTRUCTION_ENABLED;
    public static ForgeConfigSpec.IntValue WITHER_BOSS_SHARED_LIMIT;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("凋灵风暴（goety_storm）配置；修改后重启游戏生效。").push("wither_storm");
        BLOCK_DESTRUCTION_ENABLED = builder.comment(
                "是否允许凋灵风暴破坏方块（地形破坏、下落方块转化、头颅爆炸拆块、",
                "死亡演出爆炸、命令方块凋灵拆块等全部走这一个总开关）。",
                "默认关闭：风暴照常移动、索敌与造成伤害，但一块方块都不会被破坏；",
                "开启后仍受游戏规则 mobGriefing 与主人用风暴核心切换的单体开关约束。")
                .define("block_destruction_enabled", false);
        WITHER_BOSS_SHARED_LIMIT = builder.comment(
                "同一主人可同时存在的「凋灵风暴 + 命令方块凋灵」合计上限，默认 1。",
                "命令方块凋灵长大蜕变成凋灵风暴属同一只转移归属，不额外占名额；",
                "用风暴核心投放的野生凋灵风暴不归玩家所有，不受本上限约束。")
                .defineInRange("wither_boss_shared_limit", 1, 1, 8);
        builder.pop();
        SPEC = builder.build();
    }

    public static boolean blockDestructionAllowed() {
        return Boolean.TRUE.equals(BLOCK_DESTRUCTION_ENABLED.get());
    }

    private WitherStormConfig() {
    }
}
