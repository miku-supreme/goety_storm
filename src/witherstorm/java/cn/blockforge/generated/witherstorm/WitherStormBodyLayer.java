package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

final class WitherStormBodyLayer extends RenderLayer<WitherStormEntity, WitherStormModel> {

    private final WitherStormBodyModel modelMatter;

    WitherStormBodyLayer(RenderLayerParent<WitherStormEntity, WitherStormModel> parent,
            ModelPart bodyLayer) {
        super(parent);
        this.modelMatter = new WitherStormBodyModel(bodyLayer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
            WitherStormEntity storm, float limbSwing, float limbSwingAmount, float partialTick,
            float ageInTicks, float netHeadYaw, float headPitch) {
        poseStack.pushPose();
        transformBody(poseStack, storm.doesntContainACommandBlock()?1000f:storm.getMaxHealth(), storm.getSize(), storm.isShiftKeyDown(), storm.tickCount + partialTick);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(
                WitherStormRenderer.TEXTURE_OUTER));
        this.modelMatter.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }

    /** 远景和实体共用同一套成长变换，避免切换时身体大小或重心跳变。 */
    static void transformBody(PoseStack poseStack, float maxHealth, int stageSize, boolean shifting, float t) {
        poseStack.mulPoseMatrix(StormGrowthArms.transform(maxHealth,stageSize,shifting,t));
        poseStack.last().normal().rotateX((float)Math.toRadians(shifting?-60:-20));
    }
}
