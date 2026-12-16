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

    /** 仅保存上次可见光束的世界变换，不保留已收纳实体、世界或相机。 */
    record Trace(Vec3 origin, Matrix4f local, float scale, float length,
                 float start, int seed, long seen, StormBeamSurface surface) {
        void afterglow(MultiBufferSource buffers,Matrix4f pose,StormEnvelope fx,Vec3 camera,float partial,long now) {
            if (now-seen>fx.lost+5 || now<seen || fx.lost>50) return;
            Vec3 at=origin.subtract(camera);
            Matrix4f matrix=new Matrix4f(pose).translate((float)at.x,(float)at.y,(float)at.z).mul(local);
            paint(buffers,matrix,fx,partial,now,at.length());
        }
        void paint(MultiBufferSource buffers,Matrix4f matrix,StormEnvelope fx,float partial,long now,double distance) {
            float power=fx.light.sample(partial);
            float drop=fx.lost==0?0:fx.lost-1+partial;
            if (power>.001f) surface.emit(buffers.getBuffer(StormLayers.LIGHT),matrix,power);
            StormDebris.beam(buffers,matrix,this,now+partial*1.0,distance,fx.stream.sample(partial),drop);
        }
    }

    static boolean visible(LivingEntity head, Frustum frustum) {
        if (head.isInvisible() || !head.isAlive()) return false;
        Vec3 eye = head.getEyePosition();
        Vec3 forward = Vec3.directionFromRotation(head.getXRot(), head.getYHeadRot());
        float reach=head instanceof CommandBlockWitherEntity c?StormBeamVolume.earlyReach(c.getSize()):StormBeamVolume.REACH;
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
        float scale = axis.length();
        double distance=mc.gameRenderer.getMainCamera().getPosition().distanceTo(eye);
        StormBeamSurface surface=StormBeamSurface.get(head,eye,dir,local,scale,reach,start,partial,distance);
        float length=surface.longest;
        if (length < 0.1f) return;
        WitherStormEntity body=head instanceof WitherStormHeadEntity h ? StormSky.bodyFor(h,partial) : null;
        StormSky.Track track=StormSky.active(body==null?head.getId():body.getId());
        Vec3 origin=head.getPosition(partial);
        Vec3 center=body==null?Vec3.ZERO:body.getPosition(partial).subtract(origin);
        if (track==null) {
            // 快照未到或本体暂时不可见时仍保留光束，不让追踪距离改变玩法提示。
            float power=StormSky.smooth((head.tickCount+partial)/40f);
            if(power>0) surface.emit(buffers.getBuffer(StormLayers.LIGHT),pose.last().pose(),power);
            long time=head.level().getGameTime();
            Trace fallback=new Trace(origin,local,scale,length,start,head.getId(),time,surface);
            StormDebris.beam(buffers,pose.last().pose(),fallback,time+(double)partial,
                    mc.gameRenderer.getMainCamera().getPosition().distanceTo(eye),power,0);
            return;
        }
        int slot=0;
        if(body!=null && center.y < -2) {
            slot=center.yRot(Mth.rotLerp(partial,body.yHeadRotO,body.yHeadRot)*Mth.DEG_TO_RAD).x>0?1:2;
        }
        long now=head.level().getGameTime();
        Trace trace=new Trace(origin,local,scale,length,start,track.seed()+slot*137,now,surface);
        track.beams[slot]=trace;
        trace.paint(buffers,pose.last().pose(),track.fx,partial,now,mc.gameRenderer.getMainCamera().getPosition().distanceTo(eye));
    }

}
