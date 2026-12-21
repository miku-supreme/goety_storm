package cn.blockforge.generated.witherstorm;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

import cn.blockforge.generated.goetysupreme.entity.AbstractBulwarkGuard;


/**
 * 风暴先锋发光层（眼睛 / 盔甲符文）。照本工程 {@code SerponColonialSoldierGlowLayer}
 * 的 {@code EyesLayer + RenderType.eyes} 写法，贴图是用户给的
 * {@code storm_vanguard_glow.png}。
 */
public final class StormVanguardGlowLayer<T extends AbstractBulwarkGuard>
        extends EyesLayer<T, StormVanguardModel<T>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety_storm", "textures/entity/storm_vanguard_glow.png");

    public StormVanguardGlowLayer(RenderLayerParent<T, StormVanguardModel<T>> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return RenderType.eyes(TEXTURE);
    }
}
