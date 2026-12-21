package cn.blockforge.generated.goetysupreme.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import cn.blockforge.generated.goetysupreme.entity.AbstractBulwarkGuard;
import cn.blockforge.generated.goetysupreme.model.HeartlessBulwarkGuardModel;

/** 无心盾卫渲染器：有盾 / 无盾两套贴图，另加头盔层。 */
public final class HeartlessBulwarkGuardRenderer<T extends AbstractBulwarkGuard>
        extends MobRenderer<T, HeartlessBulwarkGuardModel<T>> {

    private static final ResourceLocation TEXTURE_SHIELD = ResourceLocation.fromNamespaceAndPath(
            "goety_supreme", "textures/entity/heartless_bulwark_guard.png");
    private static final ResourceLocation TEXTURE_BROKEN = ResourceLocation.fromNamespaceAndPath(
            "goety_supreme", "textures/entity/heartless_bulwark_guard_no_shield.png");

    public HeartlessBulwarkGuardRenderer(EntityRendererProvider.Context context) {
        super(context, new HeartlessBulwarkGuardModel<>(
                context.bakeLayer(HeartlessBulwarkGuardModel.LAYER_LOCATION)), 0.7F);
        this.addLayer(new HeartlessBulwarkGuardGlowLayer<>(this));
        this.addLayer(new HeartlessBulwarkGuardHelmetLayer<>(this, context));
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
