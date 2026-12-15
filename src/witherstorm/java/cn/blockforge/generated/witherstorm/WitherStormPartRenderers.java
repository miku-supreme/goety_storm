package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class WitherStormPartRenderers {

    private WitherStormPartRenderers() {
    }

    private static void spawnScale(int ticksExisted, float partialTick, PoseStack poseStack) {
        float f = growth(ticksExisted, partialTick);
        if (f < 1) poseStack.scale(f, f, f);
    }

    static float growth(int ticks, float partial) {
        return Mth.sqrt(Mth.clamp((ticks + partial - 1.0F) / 40.0F * 1.6F, 0, 1));
    }

    private static void splitScale(WitherStormPartEntity part, PoseStack poseStack) {
        if (part.isSplitting()) {
            poseStack.scale(WitherStormEntity.SPLIT_SCALE, WitherStormEntity.SPLIT_SCALE,
                    WitherStormEntity.SPLIT_SCALE);
        }
    }

    static final class Head extends MobRenderer<WitherStormHeadEntity, WitherStormHeadModel> {
        private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
                WitherStormMod.MOD_ID, "textures/entity/wither_storm_head.png");

        Head(EntityRendererProvider.Context context) {
            super(context, new WitherStormHeadModel(context.bakeLayer(WitherStormHeadModel.LAYER)), 4.0F);
            this.addLayer(new WitherStormTractorBeamLayer(this));
            this.addLayer(new WitherStormEyesLayer(this));
        }

        @Override
        public boolean shouldRender(WitherStormHeadEntity head, net.minecraft.client.renderer.culling.Frustum frustum,
                double x, double y, double z) {
            return super.shouldRender(head, frustum, x, y, z) || StormBeam.visible(head, frustum);
        }

        @Override
        protected void scale(WitherStormHeadEntity head, PoseStack poseStack, float partialTick) {
            poseStack.scale(2.0F, 2.0F, 2.0F);
            splitScale(head, poseStack);
            poseStack.translate(0.0F, -0.25F, 2.25F);
            spawnScale(head.tickCount, partialTick, poseStack);
        }

        @Override
        public ResourceLocation getTextureLocation(WitherStormHeadEntity head) {
            return TEXTURE;
        }
    }

    static final class Tentacle extends MobRenderer<WitherStormTentacleEntity, WitherStormTentacleModel> {
        private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
                WitherStormMod.MOD_ID, "textures/entity/wither_storm_hue.png");

        Tentacle(EntityRendererProvider.Context context) {
            super(context, new WitherStormTentacleModel(
                    context.bakeLayer(WitherStormTentacleModel.LAYER)), 3.0F);
        }

        @Override
        protected void scale(WitherStormTentacleEntity tentacle, PoseStack poseStack, float partialTick) {
            float s = StormStrikingTentacle.armScale(false, tentacle.isSplitting());
            poseStack.scale(s, s, s);
            poseStack.translate(0.0F, -0.5F, -2.0F);
            spawnScale(tentacle.tickCount, partialTick, poseStack);
        }

        @Override
        public ResourceLocation getTextureLocation(WitherStormTentacleEntity tentacle) {
            return TEXTURE;
        }
    }

    static final class Devourer
            extends MobRenderer<WitherStormTentacleDevourerEntity, WitherStormTentacleDevourerModel> {
        private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
                WitherStormMod.MOD_ID, "textures/entity/wither_storm_hue.png");

        Devourer(EntityRendererProvider.Context context) {
            super(context, new WitherStormTentacleDevourerModel(
                    context.bakeLayer(WitherStormTentacleDevourerModel.LAYER)), 6.0F);
            this.addLayer(new WitherStormTDOverlayLayer(this));
        }

        @Override
        protected void scale(WitherStormTentacleDevourerEntity devourer, PoseStack poseStack,
                float partialTick) {
            float s = StormStrikingTentacle.armScale(true, devourer.isSplitting());
            poseStack.scale(s, s, s);
            if (devourer.isInvisible()) {
                poseStack.scale(0.0F, 0.0F, 0.0F);
            }
            poseStack.translate(0.0F, -0.5F, -2.0F);
            spawnScale(devourer.tickCount, partialTick, poseStack);
        }

        @Override
        public ResourceLocation getTextureLocation(WitherStormTentacleDevourerEntity devourer) {
            return TEXTURE;
        }
    }
}
