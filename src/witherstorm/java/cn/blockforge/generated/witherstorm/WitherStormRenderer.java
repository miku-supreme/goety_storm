package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public final class WitherStormRenderer extends MobRenderer<WitherStormEntity, WitherStormModel> {
    private final net.minecraft.client.model.geom.ModelPart extra;
    private final StormTentacleMotion motion;
    private final net.minecraft.client.model.geom.ModelPart dyingBody;

    static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID, "textures/entity/wither_storm.png");

    static final ResourceLocation TEXTURE_OUTER =
            ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID, "textures/entity/wither_storm_hue.png");

    public WitherStormRenderer(EntityRendererProvider.Context context) {
        super(context, new WitherStormModel(context.bakeLayer(WitherStormModel.LAYER)), 16.0F);
        extra=context.bakeLayer(WitherStormTentacleModel.LAYER);
        motion=new StormTentacleMotion(extra,false);
        dyingBody=context.bakeLayer(WitherStormBodyModel.LAYER);
        this.addLayer(new WitherStormBodyLayer(this,
                context.bakeLayer(WitherStormBodyModel.LAYER)));
    }

    @Override
    public void render(WitherStormEntity storm, float yaw, float partial, PoseStack pose,
            net.minecraft.client.renderer.MultiBufferSource buffers, int light) {
        var shift=StormFlightView.offset(storm,partial);
        pose.pushPose();
        try {
        pose.translate(shift.x,shift.y,shift.z);
        if(storm.deathPhase()>0 && !storm.doesntContainACommandBlock()) {
            if(!storm.isInvisible()) StormFinale.draw(storm,partial,pose,buffers,getModel().root(),dyingBody);
        } else super.render(storm,yaw,partial,pose,buffers,light);
        if (!storm.isInvisible() && !StormSky.drawnInSky(storm)) {
            if(storm.isAlive()) StormDebris.body(storm,partial,pose,buffers);
            boolean dying=storm.deathPhase()>0;
            if(!storm.doesntContainACommandBlock() && (dying?storm.deathPhase()<280:storm.getHealth()>9000)) {
                float facing=net.minecraft.util.Mth.rotLerp(partial,storm.yBodyRotO,storm.yBodyRot);
                var transform=StormGrowthArms.transform(storm.getMaxHealth(),storm.getSize(),storm.isShiftKeyDown(),storm.tickCount+partial);
                var out=dying?null:buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(TEXTURE_OUTER));
                for(int i=StormGrowthArms.REAL;i<StormGrowthArms.SLOTS;i++) {
                    float s=StormGrowthArms.growth(i,storm.getMaxHealth())*StormStrikingTentacle.armScale(false,false);
                    if(s<=0) continue;
                    var p=StormGrowthArms.offset(transform,i,facing);
                    pose.pushPose();pose.translate(p.x,p.y,p.z);
                    pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180-StormGrowthArms.heading(i,facing)));
                    pose.scale(-s,-s,s);
                    motion.apply(storm.getId()*31+i,storm.level().getGameTime()+(double)partial);
                    if(dying) StormFinale.arm(buffers,pose,extra,TEXTURE_OUTER,StormSky.smooth((storm.deathPhase()+partial-80)/200));
                    else extra.render(pose,out,light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
                    pose.popPose();
                }
            }
        }
        } finally {pose.popPose();}
    }

    @Override
    public boolean shouldRender(WitherStormEntity storm, net.minecraft.client.renderer.culling.Frustum frustum,
            double x, double y, double z) {
        if (StormSky.drawnInSky(storm)) return false;
        // 成长后的外层体积远超实体碰撞箱，观察边缘时不能只按核心裁剪。
        return super.shouldRender(storm, frustum, x, y, z) || (storm.shouldRender(x, y, z)
                && frustum.isVisible(storm.getBoundingBox().inflate(Math.max(32 + storm.getMaxHealth() * 0.0012,
                        StormDebris.bounds(storm.getMaxHealth(),storm.doesntContainACommandBlock())))));
    }

    @Override
    protected void scale(WitherStormEntity storm, PoseStack poseStack, float partialTick) {
        if (storm.doesntContainACommandBlock()) {
            float birth=StormTransition.scale(storm,partialTick);
            poseStack.scale(birth,birth,birth);
            poseStack.scale(WitherStormEntity.SPLIT_SCALE, WitherStormEntity.SPLIT_SCALE,
                    WitherStormEntity.SPLIT_SCALE);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(WitherStormEntity storm) {
        return TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(WitherStormEntity storm, BlockPos pos) {
        return 15;
    }

    @Override
    protected boolean shouldShowName(WitherStormEntity storm) {
        return super.shouldShowName(storm) && storm.hasCustomName();
    }
}
