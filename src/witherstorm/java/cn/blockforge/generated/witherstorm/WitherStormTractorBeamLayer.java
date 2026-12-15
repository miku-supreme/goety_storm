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
        pose.pushPose();
        this.getParentModel().root().getChild("back_mouth").translateAndRotate(pose);
        // 脸前缘在局部 -60 像素，眼睛位于脸部中线。
        pose.translate(0, -0.75, -3.76);
        StormBeam.draw(pose, buffers, head, partial, head.isSplitting() ? 1f : 2f, 128, 0.42f);
        pose.popPose();
    }
}
