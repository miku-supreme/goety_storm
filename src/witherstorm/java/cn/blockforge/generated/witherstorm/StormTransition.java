package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** 只由成功进化、分裂或管理员预览事件启动。普通重载与收纳释放不触发。 */
final class StormTransition {
    // 12250 外壳宽 19.63，12500 核心宽 47.82，两侧各承接一半比例变化。
    static final float GROWTH=(float)Math.sqrt(47.82/19.63);
    private static final Map<Integer,Scene> scenes=new HashMap<>();
    private static ModelPart mature,core,head,arm;
    private static StormTentacleMotion motion;
    private record Scene(StormHorizon.Transition data,long start) {
        float progress(long now,float partial){return Mth.clamp((now-start+partial)/(data.split()?100f:StormVoices.duration("witherstormfinished")),0,1);}
    }
    static void clear(){scenes.clear();mature=core=head=arm=null;motion=null;}
    static void accept(StormHorizon.Transition data) {
        var world=Minecraft.getInstance().level;
        if(world==null || !world.dimension().location().equals(data.dimension())) return;
        StormSky.transitionWorld(world);
        scenes.put(data.preview()?~data.result():data.result(),new Scene(data,world.getGameTime()));
    }
    static float scale(WitherStormEntity storm,float partial) {
        Scene scene=scenes.get(storm.getId());
        if(scene==null) return 1;
        float t=scene.progress(storm.level().getGameTime(),partial);
        return scene.data.split()?Math.max(.01f,StormSky.smooth(t/.55f)):Mth.lerp(StormSky.smooth(t/.55f),1/GROWTH,1);
    }
    private static void prepare(){
        if(core!=null) return;
        var layers=Minecraft.getInstance().getEntityModels();
        mature=layers.bakeLayer(CommandBlockWitherBodyModel.LAYER);
        core=layers.bakeLayer(WitherStormModel.LAYER);
        head=layers.bakeLayer(WitherStormHeadModel.LAYER);
        arm=layers.bakeLayer(WitherStormTentacleModel.LAYER);
        motion=new StormTentacleMotion(arm,false);
    }
    static void render(MultiBufferSource buffers,PoseStack pose,Vec3 camera,float partial) {
        var world=Minecraft.getInstance().level;
        if(world==null || scenes.isEmpty()) return;
        prepare();
        long now=world.getGameTime();
        var it=scenes.values().iterator();
        while(it.hasNext()) {
            var scene=it.next();var data=scene.data;
            float t=scene.progress(now,partial);
            var entity=world.getEntity(data.result());
            if(t>=1 || now<scene.start || (entity==null && now-scene.start>StormHorizon.INTERVAL)) {it.remove();continue;}
            if(entity==null || !entity.isAlive() || entity.isInvisible()) continue;
            Vec3 result=entity.getPosition(partial);
            var source=world.getEntity(data.source());
            Vec3 base=source==null?data.pos():source.getPosition(partial);
            if(data.preview() && data.split()) result=base.add(new Vec3(36,0,0).yRot(-data.yaw()*Mth.DEG_TO_RAD).scale(StormSky.smooth(t/.74f)));
            if(result.distanceToSqr(camera)>StormHorizon.RANGE*StormHorizon.RANGE) continue;
            Vec3 d=result.subtract(camera);
            pose.pushPose();pose.translate(d.x,d.y,d.z);
            float yaw=Mth.rotLerp(partial,entity.yRotO,entity.getYRot());
            if(!data.split()) {
                float alpha=1-StormSky.smooth(t/.55f);
                if(alpha>0) {
                    pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(180-yaw));pose.scale(-2,-2,2);
                    pose.translate(0,.1,-.3);pose.translate(0,-1.501,0);
                    float growth=4*GROWTH*Mth.lerp(1-alpha,1,GROWTH);
                    pose.mulPose(Axis.YP.rotationDegrees(180));pose.scale(growth,growth,growth);pose.translate(0,-.5,-.5);
                    pose.mulPose(Axis.XP.rotationDegrees(180));pose.scale(1.51f,1.51f,1.51f);pose.translate(0,1,-.45);
                    pose.mulPose(Axis.XP.rotationDegrees(180));pose.mulPose(Axis.YP.rotationDegrees(180));
                    mature.render(pose,buffers.getBuffer(RenderType.entityTranslucent(CommandBlockWitherBodyLayer.TEXTURE_SMALL)),0xf000f0,OverlayTexture.NO_OVERLAY,1,1,1,alpha);
                    pose.popPose();
                }
            }
            if(data.preview()) preview(buffers,pose,scene,t,now+partial);
            Vec3 link=base.subtract(result);
            var out=buffers.getBuffer(StormLayers.LIGHT);
            float fade=StormSky.smooth((1-t)/.26f);
            for(int i=0;i<96;i++) {
                float f=i/96f,a=Mth.TWO_PI*(f+t),rad=(data.split()?12:24)*(.5f+StormDebris.random(i)*.5f);
                Vector3f p=new Vector3f(Mth.cos(a)*rad,(StormDebris.random(i+137)-.5f)*rad,Mth.sin(a)*rad);
                if(data.split() && link.lengthSqr()<128*128 && i%2==0) {
                    float narrow=1-StormSky.smooth(t/.74f);
                    p.mul(narrow).add((float)link.x*f,(float)link.y*f,(float)link.z*f);
                    StormMatter.puff(out,pose.last().pose(),p,rad*.5f,0x130d1d,155*narrow);
                } else StormMatter.puff(out,pose.last().pose(),p,rad*.5f,0x0d0914,fade*115);
            }
            pose.popPose();
        }
    }
    private static void preview(MultiBufferSource buffers,PoseStack pose,Scene scene,float t,float time) {
        float alpha=StormSky.smooth((1-t)/.26f)*StormSky.smooth(t/.32f);
        if(alpha<=0) return;
        float s=scene.data.split()?.5f*StormSky.smooth(t/.55f):Mth.lerp(StormSky.smooth(t/.55f),1/GROWTH,1);
        pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(180-scene.data.yaw()));pose.scale(-s,-s,s);pose.translate(0,-1.501,0);
        core.getChild("command_block").visible=!scene.data.split();
        core.render(pose,buffers.getBuffer(RenderType.entityTranslucent(WitherStormRenderer.TEXTURE)),0xf000f0,OverlayTexture.NO_OVERLAY,1,1,1,alpha);
        var out=buffers.getBuffer(StormLayers.OUTLINE);
        for(int i=-1;i<=1;i++) {
            pose.pushPose();pose.translate(i*20,i==0?0:-10,i==0?-7:-4);pose.scale(2,2,2);
            head.render(pose,out,0xf000f0,OverlayTexture.NO_OVERLAY,.065f,.031f,.102f,alpha);pose.popPose();
        }
        for(int i=0;i<5;i++) {
            motion.apply(scene.data.source()*31+i,time);pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(i*72));
            pose.translate(0,i%2==0?7:-4,0);pose.scale(1.5f,1.5f,1.5f);
            arm.render(pose,out,0xf000f0,OverlayTexture.NO_OVERLAY,.065f,.031f,.102f,alpha);pose.popPose();
        }
        pose.popPose();
    }
}
