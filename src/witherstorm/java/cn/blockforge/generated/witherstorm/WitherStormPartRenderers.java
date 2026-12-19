package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class WitherStormPartRenderers {

    private WitherStormPartRenderers() {
    }

    private static void follow(WitherStormPartEntity e,float partial,PoseStack pose){
        var shift=StormFlightView.offset(e,partial);
        pose.pushPose();pose.translate(shift.x,shift.y,shift.z);
    }

    private static boolean finale(WitherStormPartEntity part,float partial,PoseStack pose,
            net.minecraft.client.renderer.MultiBufferSource buffers,net.minecraft.client.model.geom.ModelPart root,
            ResourceLocation texture,boolean heavy) {
        int end=part.finaleEnd();
        if(end==0 || part.isSplitting()) return false;
        float t=StormFinale.progress(part.finaleAge(partial),end);
        if(t>=1 || part.isInvisible()) return true;
        pose.pushPose();
        try {
            float yaw=Mth.rotLerp(partial,part.yBodyRotO,part.yBodyRot);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180-yaw));
            if(part instanceof WitherStormHeadEntity) {
                pose.scale(-2,-2,2);pose.translate(0,-.25,2.25);pose.translate(0,-1.501,0);
                StormFinale.dissolve(buffers,pose,root,texture,t);
                // 眼睛和牙齿只在同一深度通过遮罩的像素上发光，不能重画完整头部。
                root.render(pose,buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityDecal(
                        ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID,"textures/storm/wither_storm_head.png"))),
                        0xf000f0,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,1,1,1,1-t);
            } else {
                float s=StormStrikingTentacle.armScale(heavy,false);
                pose.scale(-s,-s,s);pose.translate(0,-.5,-2);pose.translate(0,-1.501,0);
                StormFinale.arm(buffers,pose,root,texture,t);
            }
        } finally {pose.popPose();}
        return true;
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
        public void render(WitherStormHeadEntity e,float yaw,float partial,PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffers,int light) {
            if(e.finaleEnd()>0) getModel().setupAnim(e,0,0,e.tickCount+partial,
                    Mth.rotLerp(partial,e.yHeadRotO,e.yHeadRot)-Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot),e.getViewXRot(partial));
            follow(e,partial,pose);
            try {if(!finale(e,partial,pose,buffers,getModel().root(),TEXTURE,false)) super.render(e,yaw,partial,pose,buffers,light);}
            finally {pose.popPose();}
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
        public void render(WitherStormTentacleEntity e,float yaw,float partial,PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffers,int light) {
            if(e.finaleEnd()>0) getModel().setupAnim(e,0,0,e.tickCount+partial,0,0);
            follow(e,partial,pose);
            try {if(!finale(e,partial,pose,buffers,getModel().root(),TEXTURE,false)) super.render(e,yaw,partial,pose,buffers,light);}
            finally {pose.popPose();}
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
        public void render(WitherStormTentacleDevourerEntity e,float yaw,float partial,PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffers,int light) {
            if(e.finaleEnd()>0) getModel().setupAnim(e,0,0,e.tickCount+partial,0,0);
            follow(e,partial,pose);
            try {if(!finale(e,partial,pose,buffers,getModel().root(),TEXTURE,true)) super.render(e,yaw,partial,pose,buffers,light);}
            finally {pose.popPose();}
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
