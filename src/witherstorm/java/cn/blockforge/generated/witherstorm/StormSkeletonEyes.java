package cn.blockforge.generated.witherstorm;

import cn.blockforge.generated.goetysupreme.renderer.WitherServantGlowLayer;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.AbstractSkeletonServant;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=WitherStormMod.MOD_ID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class StormSkeletonEyes extends RenderLayer<AbstractSkeletonServant,SkeletonModel<AbstractSkeletonServant>> {
    private static final ResourceLocation EYES=ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID,"textures/entity/storm_skeleton_eyes.png");
    private StormSkeletonEyes(LivingEntityRenderer<AbstractSkeletonServant,SkeletonModel<AbstractSkeletonServant>> parent){super(parent);}

    @SubscribeEvent public static void register(EntityRenderersEvent.AddLayers event){
        LivingEntityRenderer<AbstractSkeletonServant,SkeletonModel<AbstractSkeletonServant>> renderer=
                event.getRenderer(ModEntityType.WITHER_SKELETON_SERVANT.get());
        if(renderer!=null && renderer.getModel() instanceof SkeletonModel<?>)renderer.addLayer(new StormSkeletonEyes(renderer));
    }
    @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,AbstractSkeletonServant entity,
            float swing,float amplitude,float partial,float age,float yaw,float pitch){
        if(entity.isInvisible() || !StormMinions.SKELETON.equals(entity.getPersistentData().getString(StormMinions.KEY_MINION)))return;
        getParentModel().head.render(pose,buffers.getBuffer(WitherServantGlowLayer.trueColorGlowType(EYES)),
                LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
    }
}
