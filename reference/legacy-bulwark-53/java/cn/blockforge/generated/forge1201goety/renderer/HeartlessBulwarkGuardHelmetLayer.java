package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;

import cn.blockforge.generated.goetysupreme.entity.AbstractBulwarkGuard;
import cn.blockforge.generated.goetysupreme.model.HeartlessBulwarkGuardModel;

/**
 * 头盔层：照本工程 {@code WitherWarlordHelmetLayer} 的写法（黑大帅同款），
 * 只在头顶装备了下界合金头盔时渲染。贴图直接用原版 {@code netherite_layer_1.png}。
 */
public final class HeartlessBulwarkGuardHelmetLayer<T extends AbstractBulwarkGuard,
        M extends HeartlessBulwarkGuardModel<T>> extends RenderLayer<T, M> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/models/armor/netherite_layer_1.png");

    private final net.minecraft.client.model.HumanoidModel<?> model;
    private final TextureAtlas armorTrimAtlas;

    public HeartlessBulwarkGuardHelmetLayer(RenderLayerParent<T, M> parent, EntityRendererProvider.Context context) {
        super(parent);
        this.model = new net.minecraft.client.model.HumanoidModel<>(
                context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.ZOMBIE_INNER_ARMOR));
        this.armorTrimAtlas = context.getModelManager().getAtlas(Sheets.ARMOR_TRIMS_SHEET);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
            float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
            float netHeadYaw, float headPitch) {
        ItemStack helmet = entity.getItemBySlot(EquipmentSlot.HEAD);
        if (entity.isInvisible() || !helmet.is(Items.NETHERITE_HELMET)) {
            return;
        }
        poseStack.pushPose();
        this.getParentModel().translateHead(poseStack);
        VertexConsumer consumer = buffer.getBuffer(RenderType.armorCutoutNoCull(TEXTURE));
        this.model.head.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        ArmorTrim.getTrim(entity.level().registryAccess(), helmet).ifPresent(trim -> {
            ArmorItem armor = (ArmorItem) helmet.getItem();
            VertexConsumer trimConsumer = this.armorTrimAtlas.getSprite(trim.outerTexture(armor.getMaterial()))
                    .wrap(buffer.getBuffer(Sheets.armorTrimsSheet()));
            this.model.head.render(poseStack, trimConsumer, packedLight, OverlayTexture.NO_OVERLAY,
                    1.0F, 1.0F, 1.0F, 1.0F);
        });
        poseStack.popPose();
    }
}
