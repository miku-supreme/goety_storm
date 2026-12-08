package cn.blockforge.generated.witherstorm;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

final class WitherStormEyesLayer extends EyesLayer<WitherStormHeadEntity, WitherStormHeadModel> {

    private static final RenderType RENDER_TYPE = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(
            WitherStormMod.MOD_ID, "textures/entity/wither_storm_head.png"));

    WitherStormEyesLayer(RenderLayerParent<WitherStormHeadEntity, WitherStormHeadModel> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return RENDER_TYPE;
    }
}
