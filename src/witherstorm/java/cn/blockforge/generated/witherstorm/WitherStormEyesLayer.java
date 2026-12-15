package cn.blockforge.generated.witherstorm;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

final class WitherStormEyesLayer extends EyesLayer<WitherStormHeadEntity, WitherStormHeadModel> {

    private static final RenderType RENDER_TYPE = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(
            WitherStormMod.MOD_ID, "textures/storm/wither_storm_head.png"));

    WitherStormEyesLayer(RenderLayerParent<WitherStormHeadEntity, WitherStormHeadModel> parent) {
        super(parent);
    }

    @Override
    public void render(com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers,
            int light, WitherStormHeadEntity head, float swing, float amount, float partial, float age, float yaw, float pitch) {
        if (!head.isInvisible()) {
            super.render(pose, buffers, light, head, swing, amount, partial, age, yaw, pitch);
        }
    }

    @Override
    public RenderType renderType() {
        return RENDER_TYPE;
    }
}
