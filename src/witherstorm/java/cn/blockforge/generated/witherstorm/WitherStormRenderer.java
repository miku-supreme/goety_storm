package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public final class WitherStormRenderer extends MobRenderer<WitherStormEntity, WitherStormModel> {

    static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID, "textures/entity/wither_storm.png");

    static final ResourceLocation TEXTURE_OUTER =
            ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID, "textures/entity/wither_storm_hue.png");

    public WitherStormRenderer(EntityRendererProvider.Context context) {
        super(context, new WitherStormModel(context.bakeLayer(WitherStormModel.LAYER)), 16.0F);
        this.addLayer(new WitherStormBodyLayer(this,
                context.bakeLayer(WitherStormBodyModel.LAYER)));
    }

    @Override
    public void render(WitherStormEntity storm, float yaw, float partial, PoseStack pose,
            net.minecraft.client.renderer.MultiBufferSource buffers, int light) {
        super.render(storm,yaw,partial,pose,buffers,light);
        if (!storm.isInvisible() && storm.isAlive() && !StormSky.drawnInSky(storm)) {
            StormDebris.body(storm,partial,pose,buffers);
        }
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
