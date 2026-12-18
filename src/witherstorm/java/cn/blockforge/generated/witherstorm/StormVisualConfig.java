package cn.blockforge.generated.witherstorm;

import net.minecraftforge.common.ForgeConfigSpec;

/** 客户端可单独降级，服务端不下发画质选项。 */
final class StormVisualConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    static final ForgeConfigSpec.BooleanValue SKY = BUILDER.comment("紫黑色天空渐变","Purple-black sky gradient","默认值 | Default: true").define("sky", true);
    static final ForgeConfigSpec.BooleanValue CLOUDS = BUILDER.comment("双层风暴云","Two layers of storm clouds","默认值 | Default: true").define("clouds", true);
    static final ForgeConfigSpec.BooleanValue FOG = BUILDER.comment("紫色距离雾","Purple distance fog","默认值 | Default: true").define("fog", true);
    static final ForgeConfigSpec.BooleanValue HORIZON = BUILDER.comment("超出实体追踪距离后的轮廓","Silhouette beyond entity tracking distance","默认值 | Default: true").define("horizon", true);
    static final ForgeConfigSpec.IntValue DEBRIS = BUILDER.comment("光束碎块密度，0 同时关闭光束和环绕碎块；14 为标准密度","Beam debris density. Zero disables both beam and orbit debris; 14 is standard.","默认值 | Default: 14")
            .defineInRange("debris", 14, 0, 14);
    static final ForgeConfigSpec.IntValue ORBIT = BUILDER.comment("环绕碎块组预算，0 只保留光束碎块；旧默认值 240 自动映射到新版标准密度","Orbit cluster budget. Zero keeps only beam debris; legacy 240 maps to 3000.","默认值 | Default: 3000")
            .defineInRange("orbit_clusters", 3000, 0, 6000);
    static int orbitLimit() {
        return ORBIT.get()==240 ? 3000 : ORBIT.get();
    }
    static final ForgeConfigSpec SPEC = BUILDER.build();
}
