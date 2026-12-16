package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

/** 复用工程模型烘焙出的独立副本，不创建假实体，也不改变实际实体的姿态。 */
final class StormSilhouette {
    private static StormSilhouette cached;
    private final ModelPart core, body, tentacle, head;
    private final StormTentacleMotion motion;
    StormSilhouette(ModelPart core, ModelPart body, ModelPart tentacle, ModelPart head) {
        this.core=core;
        this.body=body;
        this.tentacle=tentacle;
        this.head=head;
        motion=new StormTentacleMotion(tentacle,false);
    }
    static void clear() { cached=null; }
    static void draw(MultiBufferSource buffers, PoseStack pose, StormHorizon.View v, Vec3 offset, float yaw, float fade, double time) {
        if (cached==null) {
            var models = Minecraft.getInstance().getEntityModels();
            cached=new StormSilhouette(models.bakeLayer(WitherStormModel.LAYER), models.bakeLayer(WitherStormBodyModel.LAYER),
                    models.bakeLayer(WitherStormTentacleModel.LAYER), models.bakeLayer(WitherStormHeadModel.LAYER));
        }
        cached.emit(buffers.getBuffer(StormLayers.OUTLINE),pose,v,offset,yaw,fade,time);
    }
    void emit(VertexConsumer out, PoseStack pose, StormHorizon.View v, Vec3 offset, float yaw, float fade, double time) {
        pose.pushPose();
        float projection=(float)Math.min(1,16/offset.length());
        pose.scale(projection,projection,projection);
        pose.translate(offset.x,offset.y,offset.z);
        pose.mulPose(Axis.YP.rotationDegrees(180-yaw));
        float s=v.split()?WitherStormEntity.SPLIT_SCALE:1;
        pose.scale(-s,-s,s);
        pose.translate(0,-1.501,0);
        core.getChild("command_block").visible=!v.split();
        paint(core,pose,out,fade);
        pose.pushPose();
        WitherStormBodyLayer.transformBody(pose,v.split()?1000f:v.maxHealth(),v.size(),v.shifting(),0);
        paint(body,pose,out,fade);
        pose.popPose();
        for(int i=-1;i<=1;i++) {
            pose.pushPose();
            pose.translate(i*20,i==0?0:-10,i==0?-7:-4);
            pose.scale(2,2,2);
            paint(head,pose,out,fade);
            pose.popPose();
        }
        for(int i=0;i<5;i++) {
            motion.apply(v.id()*31+i,time);
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(i*72));
            pose.translate(0,i%2==0?7:-4,0);
            pose.scale(1.5f,1.5f,1.5f);
            paint(tentacle,pose,out,fade);
            pose.popPose();
        }
        if(!v.split()) {
            var transform=StormGrowthArms.transform(v.maxHealth(),v.size(),v.shifting(),(float)(time%24000));
            for(int i=0;i<StormGrowthArms.SLOTS;i++) {
                float g=StormGrowthArms.growth(i,v.maxHealth())*StormStrikingTentacle.armScale(false,false);
                if(g<=0) continue;
                var point=transform.transformPosition(StormGrowthArms.local(i));
                pose.pushPose();pose.translate(point.x,point.y,point.z);
                pose.mulPose(Axis.YP.rotationDegrees(-StormGrowthArms.heading(i,0)));
                pose.scale(g,g,g);
                motion.apply(v.id()*31+i,time);
                paint(tentacle,pose,out,fade);pose.popPose();
            }
        }
        pose.popPose();
    }
    private static void paint(ModelPart model,PoseStack pose,VertexConsumer out,float fade) {
        model.render(pose,out,0xf000f0,OverlayTexture.NO_OVERLAY,0.065f,0.031f,0.102f,fade);
    }
}
