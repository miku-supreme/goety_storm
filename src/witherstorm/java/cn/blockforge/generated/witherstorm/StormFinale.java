package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** 直接使用原版龙消散阈值和等深贴花。只替换死亡期绘制，不产生爆炸实体。 */
final class StormFinale {
    private static final ResourceLocation MASK=ResourceLocation.fromNamespaceAndPath("minecraft","textures/entity/enderdragon/dragon_exploding.png");
    private StormFinale() {}
    static void draw(WitherStormEntity e,float partial,PoseStack pose,MultiBufferSource buffers,ModelPart core,ModelPart shell) {
        float age=e.deathPhase()+partial;
        if(age>=300) return;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180-Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot)));
        pose.scale(-1,-1,1);
        pose.translate(0,-1.501,0);
        core.visible=true;core.getChild("command_block").visible=true;
        dissolve(buffers,pose,core,WitherStormRenderer.TEXTURE,StormSky.smooth((age-150)/150));
        pose.pushPose();
        WitherStormBodyLayer.transformBody(pose,e.getMaxHealth(),e.getSize(),e.isShiftKeyDown(),e.tickCount+partial);
        dissolve(buffers,pose,shell,WitherStormRenderer.TEXTURE_OUTER,StormSky.smooth((age-80)/200));
        pose.popPose();
        rays(buffers.getBuffer(RenderType.lightning()),pose,age,StormDebris.radius(e.getMaxHealth(),false));
        pose.popPose();
    }
    static void dissolve(MultiBufferSource buffers,PoseStack pose,ModelPart model,ResourceLocation texture,float t) {
        if(t>=1) return;
        model.render(pose,buffers.getBuffer(RenderType.dragonExplosionAlpha(MASK)),0xf000f0,OverlayTexture.NO_OVERLAY,1,1,1,t);
        model.render(pose,buffers.getBuffer(RenderType.entityDecal(texture)),0xf000f0,OverlayTexture.NO_OVERLAY,1,1,1,1);
    }
    static float progress(float age,int end) {
        return StormSky.smooth((age-end*.5f)/(end*.5f));
    }
    static float segment(float t,int index) {
        return StormSky.smooth(2*t-1+index/10f);
    }
    static void arm(MultiBufferSource buffers,PoseStack pose,ModelPart root,ResourceLocation texture,float t) {
        if(t>=1) return;
        pose.pushPose();
        try {
            root.translateAndRotate(pose);
            ModelPart bone=root.getChild("tentecle_block");
            for(int i=0;i<=10;i++) {
                String name=i<4?"base_"+(i+1):i<7?"middle_"+(i-3):"tip_"+(i-6);
                ModelPart child=i==10?null:bone.getChild("tentecle_"+name);
                boolean visible=child!=null && child.visible;
                if(child!=null) child.visible=false;
                try {dissolve(buffers,pose,bone,texture,segment(t,i));}
                finally {if(child!=null) child.visible=visible;}
                bone.translateAndRotate(pose);
                bone=child;
            }
        } finally {pose.popPose();}
    }
    static void rays(VertexConsumer out,PoseStack pose,float age,float radius) {
        float t=Mth.clamp(age/300,0,1),fade=1-StormSky.smooth((age-280)/20);
        int count=(int)((t+t*t)*30)+1;
        for(int i=0;i<count;i++) {
            int key=i*137;
            float extent=radius*(.5f+StormDebris.random(key+2))*t*2;
            float width=extent*(.05f+.1f*StormDebris.random(key+3));
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(360*StormDebris.random(key+1)+age*.25f));
            pose.mulPose(Axis.XP.rotationDegrees(360*StormDebris.random(key+5)+age*.1f));
            pose.mulPose(Axis.ZP.rotationDegrees(360*StormDebris.random(key+6)));
            Matrix4f m=pose.last().pose();
            for(int side=0;side<3;side++) {
                float a=side*Mth.TWO_PI/3,b=(side+1)*Mth.TWO_PI/3;
                out.vertex(m,0,0,0).color(255,255,255,(int)(255*fade)).endVertex();
                out.vertex(m,width*Mth.cos(a),extent,width*Mth.sin(a)).color(183,65,255,0).endVertex();
                out.vertex(m,width*Mth.cos(b),extent,width*Mth.sin(b)).color(183,65,255,0).endVertex();
                out.vertex(m,0,0,0).color(255,255,255,(int)(255*fade)).endVertex();
            }
            pose.popPose();
        }
    }
}
