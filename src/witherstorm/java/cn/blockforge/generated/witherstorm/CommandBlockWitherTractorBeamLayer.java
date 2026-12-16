package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

final class CommandBlockWitherTractorBeamLayer extends RenderLayer<CommandBlockWitherEntity, CommandBlockWitherModel> {
    private static final RenderType EYE = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(
            WitherStormMod.MOD_ID, "textures/storm/command_block_wither_cycloptic.png"));

    CommandBlockWitherTractorBeamLayer(RenderLayerParent<CommandBlockWitherEntity, CommandBlockWitherModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, CommandBlockWitherEntity wither,
            float swing, float amount, float partial, float age, float yaw, float pitch) {
        if (wither.isInvisible() || !wither.isAlive()) return;
        if (wither.usesCyclopticTexture()) {
            getParentModel().mainHead.render(pose, buffers.getBuffer(EYE), 0xf000f0, OverlayTexture.NO_OVERLAY);
        }
        if (wither.getSize() < 6000) return;
        pose.pushPose();
        getParentModel().mainHead.translateAndRotate(pose);
        pose.translate(0, -0.25, -0.26);
        StormBeam.draw(pose, buffers, wither, partial, StormBeamVolume.earlyReach(wither.getSize()), StormBeamVolume.EARLY_START);
        pose.popPose();
    }
}
