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

final class CommandBlockWitherBodyLayer
        extends RenderLayer<CommandBlockWitherEntity, CommandBlockWitherModel> {

    static final ResourceLocation TEXTURE_SMALL = ResourceLocation.fromNamespaceAndPath(
            WitherStormMod.MOD_ID, "textures/entity/wither_storm_hue_small.png");

    private static final ResourceLocation TEXTURE_TENTACLE = ResourceLocation.fromNamespaceAndPath(
            WitherStormMod.MOD_ID, "textures/entity/wither_storm_hue.png");

    private final CommandBlockWitherBodyModel modelMatter;
    private final WitherStormTentacleModel smallTentacle;

    CommandBlockWitherBodyLayer(RenderLayerParent<CommandBlockWitherEntity, CommandBlockWitherModel> parent,
            ModelPart bodyLayer, ModelPart tentacleLayer) {
        super(parent);
        this.modelMatter = new CommandBlockWitherBodyModel(bodyLayer);
        this.smallTentacle = new WitherStormTentacleModel(tentacleLayer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
            CommandBlockWitherEntity wither, float limbSwing, float limbSwingAmount,
            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        int size = wither.getSize();
        if(size>=12250) {
            float stage=StormSky.smooth((size-12250f)/(CommandBlockWitherEntity.EVOLVE_SIZE-12250));
            poseStack.pushPose();
            // 保持成熟形态的中心和已有外壳，只延续物质层，不改变独眼和光束的矩阵。
            float spread=1+stage*(StormTransition.GROWTH-1);
            poseStack.scale(spread,spread,spread);
        }

        if (size >= 1000) {
            poseStack.pushPose();
            renderMatter(poseStack, buffer, packedLight);
            poseStack.popPose();
        }
        if (size >= 5000) {
            poseStack.pushPose();
            poseStack.scale(1.51F, 1.51F, 1.51F);
            poseStack.translate(0.0F, 0.0F, 0.45F);
            renderMatter(poseStack, buffer, packedLight);
            poseStack.popPose();
        }
        if (size >= 8000) {
            poseStack.pushPose();
            poseStack.scale(0.05F, 0.05F, 0.05F);
            poseStack.translate(8.0F, -16.0F, 20.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(-30.0F));
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE_TENTACLE));
            this.smallTentacle.renderToBuffer(poseStack, consumer, packedLight,
                    OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            poseStack.popPose();
        }
        if (size >= 12250) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.scale(4.0F, 4.0F, 4.0F);
            poseStack.translate(0.0F, -0.5F, -0.5F);
            renderMatter(poseStack, buffer, packedLight);
            poseStack.popPose();
        }
        if (size >= 5250) {
            poseStack.pushPose();
            poseStack.translate(0.0F, 1.3F, -0.5F);
            poseStack.mulPose(Axis.XP.rotationDegrees(30.0F));
            renderMatter(poseStack, buffer, packedLight);
            poseStack.popPose();
        }
        if(size>=12250) poseStack.popPose();
    }

    private void renderMatter(PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        poseStack.scale(1.51F, 1.51F, 1.51F);
        poseStack.translate(0.0F, 1.0F, -0.45F);
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE_SMALL));
        this.modelMatter.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
