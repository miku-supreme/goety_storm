package cn.blockforge.generated.witherstorm;

import net.minecraftforge.common.ForgeConfigSpec;

/** 客户端可单独降级，服务端不下发画质选项。 */
final class StormVisualConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    static final ForgeConfigSpec.BooleanValue SKY = BUILDER.comment("紫黑色天空渐变").define("sky", true);
    static final ForgeConfigSpec.BooleanValue CLOUDS = BUILDER.comment("双层风暴云").define("clouds", true);
    static final ForgeConfigSpec.BooleanValue FOG = BUILDER.comment("紫色距离雾").define("fog", true);
    static final ForgeConfigSpec.BooleanValue HORIZON = BUILDER.comment("超出实体追踪距离后的轮廓").define("horizon", true);
    static final ForgeConfigSpec.IntValue DEBRIS = BUILDER.comment("每道光束装饰方块上限，0 关闭")
            .defineInRange("debris", 14, 0, 14);
    static final ForgeConfigSpec SPEC = BUILDER.build();
}
