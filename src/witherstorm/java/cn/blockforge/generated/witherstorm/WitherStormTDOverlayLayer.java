package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

final class WitherStormTDOverlayLayer
        extends RenderLayer<WitherStormTentacleDevourerEntity, WitherStormTentacleDevourerModel> {

    static final String TEXTURE_PATH = "textures/entity/wither_storm_hue.png";

    WitherStormTDOverlayLayer(
            RenderLayerParent<WitherStormTentacleDevourerEntity, WitherStormTentacleDevourerModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
            WitherStormTentacleDevourerEntity devourer, float limbSwing, float limbSwingAmount,
            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
    }
}
