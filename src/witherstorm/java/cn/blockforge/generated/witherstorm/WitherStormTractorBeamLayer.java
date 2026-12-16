package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

final class WitherStormTractorBeamLayer extends RenderLayer<WitherStormHeadEntity, WitherStormHeadModel> {
    WitherStormTractorBeamLayer(RenderLayerParent<WitherStormHeadEntity, WitherStormHeadModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, WitherStormHeadEntity head,
            float swing, float amount, float partial, float age, float yaw, float pitch) {
        if (head.isInvisible() || !head.isAlive() || head.tickCount < 1) return;
        if(head.inFinale() || head.preparingRide()) return;
        pose.pushPose();
        this.getParentModel().root().getChild("back_mouth").translateAndRotate(pose);
        // 面部前侧 UV 从 (8,104) 起，眼睛占 (24,116) 到 (32,124) 共九像素。
        pose.translate(.5/16, -11.5/16, -3.76);
        StormBeam.draw(pose, buffers, head, partial, StormBeamVolume.REACH, StormBeamVolume.START);
        pose.popPose();
    }
}
