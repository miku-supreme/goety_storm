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
