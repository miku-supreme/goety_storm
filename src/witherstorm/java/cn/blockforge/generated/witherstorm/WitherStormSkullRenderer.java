package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

final class WitherStormSkullRenderer extends EntityRenderer<WitherStormSkullEntity> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            WitherStormMod.MOD_ID, "textures/entity/wither_storm_skull.png");

    private final WitherStormSkullModel model;

    WitherStormSkullRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new WitherStormSkullModel(context.bakeLayer(WitherStormSkullModel.LAYER));
        this.shadowRadius = 0.0F;
    }

    // 模型正脸是局部 -Z。只在渲染矩阵中旋转，避免与骨骼的偏航和俯仰叠加。
    static void faceFlight(PoseStack pose, net.minecraft.world.phys.Vec3 velocity) {
        if (velocity.lengthSqr() == 0.0D) return;
        if (velocity.horizontalDistanceSqr() != 0.0D) {
            pose.mulPose(Axis.YP.rotation((float) Math.atan2(-velocity.x, -velocity.z)));
        }
        pose.mulPose(Axis.XP.rotation((float) Math.atan2(velocity.y, velocity.horizontalDistance())));
    }

    @Override
    public void render(WitherStormSkullEntity entity, float entityYaw, float partialTick,
            PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.5F, 0.0F);
        var velocity = entity.getDeltaMovement();
        if (velocity.lengthSqr() == 0.0D) {
            velocity = new net.minecraft.world.phys.Vec3(entity.xPower, entity.yPower, entity.zPower);
        }
        faceFlight(poseStack, velocity);

        poseStack.pushPose();
        poseStack.scale(1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.0F, 0.0F);

        this.model.setupAnim(entity, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();

        poseStack.pushPose();
        tailFlame(poseStack);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                Blocks.FIRE.defaultBlockState(), poseStack, buffer, LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY);
        poseStack.popPose();

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    // 正脸为 -Z，火焰的底面中心贴在 +Z 后脑面。原生火苗沿局部 +Y 生长。
    static void tailFlame(PoseStack poseStack) {
        poseStack.translate(0.0F,0.0F,0.5F);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.scale(1.1F,1.1F,1.1F);
        poseStack.translate(-0.5F,0.0F,-0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(WitherStormSkullEntity entity) {
        return TEXTURE;
    }
}
