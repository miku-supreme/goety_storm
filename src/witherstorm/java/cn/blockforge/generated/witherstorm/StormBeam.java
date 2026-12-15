package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 在头部局部坐标中沿负 Z 轴发出。所有碎块只绘制，不添加世界实体。 */
@Mod.EventBusSubscriber(modid = WitherStormMod.MOD_ID, value = Dist.CLIENT)
public final class StormBeam {
    private static final Matrix4f BASE_INVERSE = new Matrix4f();
    private static int renderingId;

    @SubscribeEvent
    public static void before(RenderLivingEvent.Pre<?, ?> event) {
        if (event.getEntity() instanceof WitherStormHeadEntity || event.getEntity() instanceof CommandBlockWitherEntity) {
            renderingId = event.getEntity().getId();
            BASE_INVERSE.set(event.getPoseStack().last().pose()).invert();
        }
    }
    private static final int SIDES = 4;
    private static final float[] X = {-1,1,1,-1,-1}, Y = {-1,-1,1,1,-1};

    /** 仅保存上次可见光束的世界变换，不保留已收纳实体、世界或相机。 */
    record Trace(Vec3 origin, Matrix4f local, float scale, float length,
                 float start, int seed, long seen) {
        void afterglow(MultiBufferSource buffers,Matrix4f pose,StormEnvelope fx,Vec3 camera,float partial,long now) {
            if (now-seen>fx.lost+5 || now<seen || fx.lost>50) return;
            Vec3 at=origin.subtract(camera);
            Matrix4f matrix=new Matrix4f(pose).translate((float)at.x,(float)at.y,(float)at.z).mul(local);
            paint(buffers,matrix,fx,partial,now,at.length());
        }
        void paint(MultiBufferSource buffers,Matrix4f matrix,StormEnvelope fx,float partial,long now,double distance) {
            float power=fx.light.sample(partial);
            float drop=fx.lost==0?0:fx.lost-1+partial;
            if (power>.001f) emit(buffers.getBuffer(StormLayers.LIGHT),matrix,length,start,power);
            StormDebris.beam(buffers,matrix,this,now+partial*1.0,distance,fx.stream.sample(partial),drop);
        }
    }

    static boolean visible(LivingEntity head, Frustum frustum) {
        if (head.isInvisible() || !head.isAlive()) return false;
        Vec3 eye = head.getEyePosition();
        Vec3 forward = Vec3.directionFromRotation(head.getXRot(), head.getYHeadRot());
        float reach=head instanceof WitherStormHeadEntity ? StormBeamVolume.REACH : StormBeamVolume.EARLY_REACH;
        return frustum.isVisible(new AABB(eye, eye.add(forward.scale(reach+12))).inflate(24));
    }

    static void draw(PoseStack pose, MultiBufferSource buffers, LivingEntity head, float partial,
            float reach, float start) {
        Minecraft mc = Minecraft.getInstance();
        // 去掉相机与实体平移，保留骨骼实际旋转和分裂缩放，包括唱片跳舞时的额外转向。
        if (renderingId != head.getId()) return;
        Matrix4f local = new Matrix4f(BASE_INVERSE).mul(pose.last().pose());
        Vector3f startOffset = local.getTranslation(new Vector3f());
        Vector3f axis = local.transformDirection(new Vector3f(0,0,-1));
        if (!axis.isFinite() || !startOffset.isFinite() || axis.lengthSquared()<1e-6f) return;
        Vec3 eye = head.getPosition(partial).add(startOffset.x,startOffset.y,startOffset.z);
        Vec3 dir = new Vec3(axis.x,axis.y,axis.z).normalize();
        double clipped=StormBeamVolume.clip(head,eye,dir,reach);
        // 出生缩放时也按本帧的实际骨骼比例截断光束。
        float scale = axis.length();
        float length = (float)clipped / scale;
        if (length < 0.1f) return;
        WitherStormEntity body=head instanceof WitherStormHeadEntity h ? StormSky.bodyFor(h,partial) : null;
        StormSky.Track track=StormSky.active(body==null?head.getId():body.getId());
        Vec3 origin=head.getPosition(partial);
        Vec3 center=body==null?Vec3.ZERO:body.getPosition(partial).subtract(origin);
        if (track==null) {
            // 快照未到或本体暂时不可见时仍保留光束，不让追踪距离改变玩法提示。
            float power=StormSky.smooth((head.tickCount+partial)/40f);
            if(power>0) emit(buffers.getBuffer(StormLayers.LIGHT),pose.last().pose(),length,start,power);
            long time=head.level().getGameTime();
            Trace fallback=new Trace(origin,local,scale,length,start,head.getId(),time);
            StormDebris.beam(buffers,pose.last().pose(),fallback,time+(double)partial,
                    mc.gameRenderer.getMainCamera().getPosition().distanceTo(eye),power,0);
            return;
        }
        int slot=0;
        if(body!=null && center.y < -2) {
            slot=center.yRot(Mth.rotLerp(partial,body.yHeadRotO,body.yHeadRot)*Mth.DEG_TO_RAD).x>0?1:2;
        }
        long now=head.level().getGameTime();
        Trace trace=new Trace(origin,local,scale,length,start,track.seed()+slot*137,now);
        track.beams[slot]=trace;
        trace.paint(buffers,pose.last().pose(),track.fx,partial,now,mc.gameRenderer.getMainCamera().getPosition().distanceTo(eye));
    }

    static void emit(VertexConsumer out, Matrix4f matrix, float length, float start,float power) {
        // 只分层模拟透光，不复制实体，也不改变实际牵引判定。
        float slope=StormBeamVolume.slope(length*matrix.transformDirection(new Vector3f(0,0,1)).length());
        for (int shell = 0; shell < 2; shell++) {
            float width = 1f - shell * .15f;
            for (int ring = 0; ring < 3; ring++) {
                float a = ring == 0 ? 0 : ring == 1 ? 0.1f : 0.83f;
                float b = ring == 0 ? 0.1f : ring == 1 ? 0.83f : 1;
                for (int i = 0; i < SIDES; ++i) {
                    point(out,matrix,i,a,length,start,width,shell,power,slope);
                    point(out,matrix,i+1,a,length,start,width,shell,power,slope);
                    point(out,matrix,i+1,b,length,start,width,shell,power,slope);
                    point(out,matrix,i,b,length,start,width,shell,power,slope);
                }
            }
        }
    }

    private static void point(VertexConsumer out, Matrix4f matrix, int i, float t, float length,
            float start, float width, int shell,float power,float slope) {
        float z = t * length, r = (start + z * slope) * width;
        // 外缘清晰，内层淡粉；落地段保留亮度，交叠时由透明混合自然提亮。
        int alpha = (int)((shell==0 ? 155 : 115)*(1.04f-.12f*t)*power);
        out.vertex(matrix, X[i]*r, Y[i]*r, -z).color(237 + shell*18, 159 + shell*70, 255, alpha)
                .endVertex();
    }
}
