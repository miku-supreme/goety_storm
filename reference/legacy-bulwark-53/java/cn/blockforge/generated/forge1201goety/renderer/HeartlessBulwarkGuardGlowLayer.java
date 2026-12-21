package cn.blockforge.generated.goetysupreme.renderer;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

import cn.blockforge.generated.goetysupreme.entity.AbstractBulwarkGuard;
import cn.blockforge.generated.goetysupreme.model.HeartlessBulwarkGuardModel;

/**
 * 无心盾卫发光层（眼睛 / 盔甲符文）。照本工程 {@code SerponColonialSoldierGlowLayer}
 * 的 {@code EyesLayer + RenderType.eyes} 写法，贴图是用户给的
 * {@code heartless_bulwark_guard_glow.png}。
 */
public final class HeartlessBulwarkGuardGlowLayer<T extends AbstractBulwarkGuard>
        extends EyesLayer<T, HeartlessBulwarkGuardModel<T>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety_supreme", "textures/entity/heartless_bulwark_guard_glow.png");

    public HeartlessBulwarkGuardGlowLayer(RenderLayerParent<T, HeartlessBulwarkGuardModel<T>> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return RenderType.eyes(TEXTURE);
    }
}
