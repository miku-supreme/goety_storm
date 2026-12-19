package cn.blockforge.generated.witherstorm;

import cn.blockforge.generated.goetysupreme.entity.WitherServant;
import cn.blockforge.generated.goetysupreme.model.WitherServantModel;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.WitherSkeletonServant;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.client.event.RenderLivingEvent;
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
    private static final RenderType EYES=StormLayers.glow(ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID,"textures/entity/storm_skeleton_eyes.png"));
    private StormSkeletonEyes(LivingEntityRenderer<AbstractSkeletonServant,SkeletonModel<AbstractSkeletonServant>> parent){super(parent);}

    @SubscribeEvent public static void register(EntityRenderersEvent.AddLayers event){
        LivingEntityRenderer<AbstractSkeletonServant,SkeletonModel<AbstractSkeletonServant>> renderer=
                event.getRenderer(ModEntityType.WITHER_SKELETON_SERVANT.get());
        if(renderer!=null && renderer.getModel() instanceof SkeletonModel<?>)renderer.addLayer(new StormSkeletonEyes(renderer));
        if(!SupremeFeatures.WITHER_EYES){
            LivingEntityRenderer<WitherServant,WitherServantModel> wither=event.getRenderer(ModEntityTypes.WITHER_SERVANT.get());
            if(wither!=null && wither.getModel() instanceof WitherServantModel)wither.addLayer(new WitherEyes(wither));
        }
    }
    @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,AbstractSkeletonServant entity,
            float swing,float amplitude,float partial,float age,float yaw,float pitch){
        if(entity.isInvisible() || !StormMinions.SKELETON.equals(entity.getPersistentData().getString(StormMinions.KEY_MINION)))return;
        getParentModel().head.render(pose,buffers.getBuffer(EYES),
                LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
    }

    private static final class WitherEyes extends RenderLayer<WitherServant,WitherServantModel>{
        private static final RenderType MASK=StormLayers.glow(ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID,"textures/entity/wither_servant_storm_eyes.png"));
        WitherEyes(LivingEntityRenderer<WitherServant,WitherServantModel> parent){super(parent);}
        @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,WitherServant entity,
                float swing,float amount,float partial,float age,float yaw,float pitch){
            if(entity.isInvisible() || entity.isStarEmbedded() || !StormMinions.isPlainWitherServant(entity))return;
            getParentModel().renderToBuffer(pose,buffers.getBuffer(MASK),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,1,1,1,1);
        }
    }

    @Mod.EventBusSubscriber(modid=WitherStormMod.MOD_ID,value=Dist.CLIENT)
    public static final class Scale {
        private static boolean applies(RenderLivingEvent<?,?> event){
            return !SupremeFeatures.SKELETON_SCALE && event.getEntity() instanceof WitherSkeletonServant mob
                    && mob.getPersistentData().getBoolean(StormMinions.LARGE)
                    && StormMinions.SKELETON.equals(mob.getPersistentData().getString(StormMinions.KEY_MINION));
        }
        @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST)
        public static void before(RenderLivingEvent.Pre<?,?> event){
            if(applies(event)){
                event.getPoseStack().pushPose();event.getPoseStack().scale(1.2F,1.2F,1.2F);
            }
        }
        @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
        public static void after(RenderLivingEvent.Post<?,?> event){
            if(applies(event))event.getPoseStack().popPose();
        }
    }
}
