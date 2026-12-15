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
        transformBody(poseStack, storm.getMaxHealth(), storm.getSize(), storm.isShiftKeyDown(), storm.tickCount + partialTick);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(
                WitherStormRenderer.TEXTURE_OUTER));
        this.modelMatter.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }

    /** 远景和实体共用同一套成长变换，避免切换时身体大小或重心跳变。 */
    static void transformBody(PoseStack poseStack, float maxHealth, int stageSize, boolean shifting, float t) {
        float size = maxHealth * 0.000025F;
        poseStack.scale(0.01F + size, 0.01F + size, 0.01F + size);
        poseStack.translate(0.0F, -12.0F - maxHealth * 0.0000005F, maxHealth * 0.000000625F);
        if (stageSize > WitherStormEntity.DEVOURER_SIZE) {
            poseStack.translate(0.0F, 4.0F + maxHealth * 0.0000005F, 0.5F + maxHealth * 0.00001F);
        }
        if (stageSize > WitherStormEntity.THUNDER_SIZE) {
            poseStack.translate(0.0F, 2.0F - maxHealth * 0.0000001F, 1.0F - maxHealth * 0.00001F);
        }
        poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(shifting ? -60.0F : -20.0F));
        if (maxHealth >= 300000.0F) {
            float pulse = 1.0F + (float) Math.cos(t) * 0.01F;
            float pulseZ = 1.0F + (float) Math.sin(t) * 0.01F;
            poseStack.scale(pulse, pulse, pulseZ);
        }
    }
}
