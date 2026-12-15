package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public final class CommandBlockWitherRenderer
        extends MobRenderer<CommandBlockWitherEntity, CommandBlockWitherModel> {

    static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            WitherStormMod.MOD_ID, "textures/entity/command_block_wither.png");
    static final ResourceLocation TEXTURE_CYCLOPTIC = ResourceLocation.fromNamespaceAndPath(
            WitherStormMod.MOD_ID, "textures/entity/command_block_wither_cycloptic.png");

    public CommandBlockWitherRenderer(EntityRendererProvider.Context context) {
        super(context, new CommandBlockWitherModel(
                context.bakeLayer(CommandBlockWitherModel.LAYER)), 1.0F);
        this.addLayer(new CommandBlockWitherBodyLayer(this,
                context.bakeLayer(CommandBlockWitherBodyModel.LAYER),
                context.bakeLayer(WitherStormTentacleModel.LAYER)));
        this.addLayer(new CommandBlockWitherTractorBeamLayer(this));
        this.addLayer(new CommandBlockWitherCommandBlockLayer(this));
        this.addLayer(new CommandBlockWitherArrowLayer(this,
                context.getEntityRenderDispatcher(), 0.5F));
    }

    @Override
    public void render(CommandBlockWitherEntity wither,float yaw,float partial,PoseStack pose,
            net.minecraft.client.renderer.MultiBufferSource buffers,int light) {
        super.render(wither,yaw,partial,pose,buffers,light);
        if(wither.isInvisible() || !wither.isAlive() || wither.getSize()<12250 || StormVisualConfig.orbitLimit()==0 || StormVisualConfig.DEBRIS.get()==0) return;
        StormSky.Track track=StormSky.active(wither.getId());
        if(track==null) return;
        float weight=StormSky.smooth((wither.getSize()-12250f)/(CommandBlockWitherEntity.EVOLVE_SIZE-12250));
        double distance=wither.getPosition(partial).distanceTo(net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
        track.matter.draw(buffers,track.matter.shift(pose.last().pose(),partial),track,
                wither.level().getGameTime()+(double)partial,distance,weight*track.fx.debris.sample(partial),0,false);
    }

    @Override
    public boolean shouldRender(CommandBlockWitherEntity wither, net.minecraft.client.renderer.culling.Frustum frustum,
            double x, double y, double z) {
        return super.shouldRender(wither, frustum, x, y, z) || (wither.getSize() >= 6000 && StormBeam.visible(wither, frustum));
    }

    @Override
    protected void scale(CommandBlockWitherEntity wither, PoseStack poseStack, float partialTick) {
        poseStack.scale(2.0F, 2.0F, 2.0F);
        if (wither.getSize() >= 1000) {
            poseStack.translate(0.0F, 0.1F, -0.3F);
        }
        if (wither.isShiftKeyDown()) {
            poseStack.translate(0.0F, 0.3F, 0.0F);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(CommandBlockWitherEntity wither) {
        return wither.usesCyclopticTexture() ? TEXTURE_CYCLOPTIC : TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(CommandBlockWitherEntity wither, BlockPos pos) {
        return 15;
    }

    @Override
    protected boolean shouldShowName(CommandBlockWitherEntity wither) {
        return super.shouldShowName(wither) && wither.hasCustomName();
    }
}
