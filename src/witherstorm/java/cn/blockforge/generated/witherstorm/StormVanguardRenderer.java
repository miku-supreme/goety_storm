package cn.blockforge.generated.witherstorm;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import cn.blockforge.generated.goetysupreme.entity.AbstractBulwarkGuard;


/** 风暴先锋渲染器：有盾 / 无盾两套贴图，另加头盔层。 */
public final class StormVanguardRenderer<T extends AbstractBulwarkGuard>
        extends MobRenderer<T, StormVanguardModel<T>> {

    private static final ResourceLocation TEXTURE_SHIELD = ResourceLocation.fromNamespaceAndPath(
            "goety_storm", "textures/entity/storm_vanguard.png");
    private static final ResourceLocation TEXTURE_BROKEN = ResourceLocation.fromNamespaceAndPath(
            "goety_storm", "textures/entity/storm_vanguard_no_shield.png");

    public StormVanguardRenderer(EntityRendererProvider.Context context) {
        super(context, new StormVanguardModel<>(
                context.bakeLayer(StormVanguardModel.LAYER_LOCATION)), 0.7F);
        this.addLayer(new StormVanguardGlowLayer<>(this));
        this.addLayer(new StormVanguardHelmetLayer<>(this, context));
    }

    @Override
    protected void scale(T entity, com.mojang.blaze3d.vertex.PoseStack poseStack, float partialTickTime) {
        float scale = 48.0F / 31.0F;
        poseStack.scale(scale, scale, scale);
        super.scale(entity, poseStack, partialTickTime);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return entity.hasShield() ? TEXTURE_SHIELD : TEXTURE_BROKEN;
    }
}
