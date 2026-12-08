package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

final class WitherStormTractorBeamLayer
        extends RenderLayer<WitherStormHeadEntity, WitherStormHeadModel> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            WitherStormMod.MOD_ID, "textures/entity/tractor_beam.png");

    private final WitherStormTractorBeamModel model;

    WitherStormTractorBeamLayer(RenderLayerParent<WitherStormHeadEntity, WitherStormHeadModel> parent,
            ModelPart bakedLayer) {
        super(parent);
        this.model = new WitherStormTractorBeamModel(bakedLayer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
            WitherStormHeadEntity head, float limbSwing, float limbSwingAmount, float partialTick,
            float ageInTicks, float netHeadYaw, float headPitch) {
        if (head == null || head.isInvisible()) {
            return;
        }
        poseStack.pushPose();
        ModelPart backMouth = this.getParentModel().root().getChild("back_mouth");
        backMouth.translateAndRotate(poseStack);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.scale(1.5F, 18.0F, 1.5F);
        poseStack.translate(0.025F, -0.1F, 0.475F);

        float scroll = (head.tickCount + partialTick) * -0.005F;
        VertexConsumer consumer = buffer.getBuffer(RenderType.energySwirl(TEXTURE, 0.0F, scroll));
        this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                0.75F, 0.75F, 0.75F, 1.0F);
        poseStack.popPose();
    }
}
