package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

final class CommandBlockWitherCommandBlockLayer
        extends RenderLayer<CommandBlockWitherEntity, CommandBlockWitherModel> {

    CommandBlockWitherCommandBlockLayer(
            RenderLayerParent<CommandBlockWitherEntity, CommandBlockWitherModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
            CommandBlockWitherEntity wither, float limbSwing, float limbSwingAmount,
            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (wither.getSize() >= 6000 || wither.isInvisible() || !wither.isAlive()) {
            return;
        }
        poseStack.pushPose();
        this.getParentModel().spine.translateAndRotate(poseStack);
        poseStack.mulPose(Axis.XP.rotationDegrees(100.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(-11.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-43.0F));
        poseStack.scale(1.40F, 1.40F, 1.40F);
        poseStack.translate(0.09F, -0.32F, -0.23F);
        Minecraft.getInstance().getItemRenderer().renderStatic(wither,
                new ItemStack(Blocks.COMMAND_BLOCK), ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                false, poseStack, buffer, wither.level(), packedLight, OverlayTexture.NO_OVERLAY,
                wither.getId());
        poseStack.popPose();
    }
}
