package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** 使用原版着色器。云和光束只写颜色，不遮住后续半透明对象。 */
abstract class StormLayers extends RenderType {
    private StormLayers() {
        super("storm", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 256, false, false, () -> {}, () -> {});
    }

    static final RenderType LIGHT = create("goety_storm_light", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 65536, false, false, CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    static final RenderType[] CLOUDS = {cloud(0), cloud(1)};
    static final RenderType OUTLINE = RenderType.entityTranslucentEmissive(texture("white"), false);

    // 与至高原色遮罩使用相同混合状态；CF 9933199 的同名方法是私有的。
    static RenderType glow(ResourceLocation mask) {
        return create("storm_servant_glow", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS,
                256, false, true, CompositeState.builder()
                        .setShaderState(RENDERTYPE_EYES_SHADER)
                        .setTextureState(new TextureStateShard(mask, false, false))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID, "textures/storm/" + name + ".png");
    }

    private static RenderType cloud(int index) {
        return create("goety_storm_vortex_" + index, DefaultVertexFormat.POSITION_COLOR_TEX,
                VertexFormat.Mode.QUADS, 65536, false, false, CompositeState.builder()
                        .setShaderState(POSITION_COLOR_TEX_SHADER)
                        .setTextureState(new TextureStateShard(texture("vortex" + index), true, false))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
                        .setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    }
}
