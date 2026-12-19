package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 仅用于缺少至高风暴弹体渲染扩展的发行版，复用同一条轨迹、材质和爆裂时间轴。 */
@Mod.EventBusSubscriber(modid=WitherStormMod.MOD_ID,value=Dist.CLIENT)
public final class LegacyStormShots {
    private LegacyStormShots() {}
    private static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID,"textures/entity/missile_fx.png");
    private static final Map<Entity,Flight> active=new IdentityHashMap<>();
    private static final List<Flight> fading=new ArrayList<>();
    private static final List<Burst> bursts=new ArrayList<>();
    private static final int STEPS=3;
    private static final Vec3[] path=new Vec3[StormMissilePath.ENHANCED_LIMIT*STEPS];
    private static ClientLevel world;
    private static long clock;

    private static final class Flight {
        final int special;
        final StormMissilePath track;
        Flight(int style){special=style;track=style==8?new StormMissilePath(StormMissilePath.ENHANCED_LIMIT):new StormMissilePath();}
    }
    private record Burst(Vec3 center,long start,float radius,Vec3[] rays,int style) {}
    private static void bind(ClientLevel level){
        if(world!=level){active.clear();fading.clear();bursts.clear();clock=0;world=level;}
    }
    @SubscribeEvent public static void unload(LevelEvent.Unload e){ if(world==e.getLevel())bind(null); }
    static void receive(StormHorizon.SkullView packet){
        var level=Minecraft.getInstance().level;
        if(level==null || !packet.dimension().equals(level.dimension().location()))return;
        bind(level);
        if(packet.radius()>0){
            if(!Float.isFinite(packet.radius()))return;
            bursts.add(new Burst(packet.position(),clock,2*packet.radius(),rays(level,packet.style()==8?32:16),packet.style()));
            return;
        }
        var entity=level.getEntity(packet.id());
        if(!(entity instanceof net.minecraft.world.entity.projectile.AbstractHurtingProjectile skull)
                || !entity.getUUID().equals(packet.uuid()))return;
        skull.setDeltaMovement(packet.velocity());
        skull.xPower=packet.power().x;skull.yPower=packet.power().y;skull.zPower=packet.power().z;
        active.put(entity,new Flight(packet.style()));
    }
    private static Vec3[] rays(ClientLevel level,int count){
        Vec3[] rays=new Vec3[count];
        for(int i=0;i<rays.length;i++) {
            double phi=(i+level.random.nextDouble())*2*Math.PI/rays.length;
            double dy=level.random.nextDouble()*2-1, horizontal=Math.sqrt(1-dy*dy);
            rays[i]=new Vec3(horizontal*Math.cos(phi),dy,horizontal*Math.sin(phi)).scale(0.5+level.random.nextDouble()*0.5);
        }
        return rays;
    }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END || world==null)return;
        var mc=Minecraft.getInstance();
        if(world!=mc.level){bind(null);return;}
        if(mc.isPaused())return;
        clock++;
        active.entrySet().removeIf(entry->{
            Entity e=entry.getKey();Flight flight=entry.getValue();
            if(e.isRemoved() || e.level()!=world){
                if(flight.track.size()>1 && e.level()==world){flight.track.stop(clock);fading.add(flight);}
                return true;
            }
            if(e.isInvisible())return true;
            flight.track.sample(e.getBoundingBox().getCenter());return false;
        });
        fading.removeIf(f->f.track.fade(clock,0)<=0);
        bursts.removeIf(b->clock-b.start>=StormMissilePath.LIMIT);
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES || world==null || world!=Minecraft.getInstance().level
                || active.isEmpty() && fading.isEmpty() && bursts.isEmpty())return;
        var buffers=Minecraft.getInstance().renderBuffers().bufferSource();
        RenderType layer=RenderType.entityTranslucentEmissive(ATLAS,false);
        VertexConsumer out=buffers.getBuffer(layer);
        PoseStack.Pose matrix=event.getPoseStack().last();
        Vec3 camera=event.getCamera().getPosition();
        Vec3 right=new Vec3(event.getCamera().getLeftVector()).reverse();
        Vec3 up=new Vec3(event.getCamera().getUpVector());
        float partial=event.getPartialTick();
        for(Flight f:active.values()) drawFlight(f,event,matrix,out,camera,partial);
        for(Flight f:fading) drawFlight(f,event,matrix,out,camera,partial);
        for(Burst b:bursts) {
            if(event.getFrustum().isVisible(new AABB(b.center,b.center).inflate(b.radius*2)))
                drawBurst(b,matrix,out,camera,right,up,(clock-b.start+partial)/StormMissilePath.LIMIT);
        }
        buffers.endBatch(layer);
    }
    private static void drawFlight(Flight f, RenderLevelStageEvent event, PoseStack.Pose matrix, VertexConsumer out,
                                   Vec3 camera,float partial) {
        StormMissilePath history=f.track;
        if(history.size()<2) return;
        float fade=history.fade(clock,partial);
        if(fade<=0) return;
        Vec3 head=history.head();
        if(!event.getFrustum().isVisible(new AABB(head,head).inflate(4*history.size()))) return;
        // 远处降低轨迹细分。
        boolean near=camera.distanceToSqr(head)<32*32;
        int n=history.interpolate(path,camera,partial,near?STEPS:1,fade);
        if(n<2) return;
        if(f.special==7 || f.special==8){
            Vec3 prior=null;
            int color=f.special==7?0:0xCFD3DE;
            double width=f.special==7?0.65:0.5;
            for(int i=1;i<n;i++){
                Vec3 a=path[i-1],b=path[i];
                var side=StormMissilePath.side(b.subtract(a).normalize(),a,prior);
                float start=fade*(1-(i-1F)/(n-1)),end=fade*(1-i/(float)(n-1));
                strip(matrix,out,a,b,prior==null?side:prior,side,width*start,width*end,start,end,color,2,0.5F,0.5F);
                prior=side;
            }
            return;
        }
    }
    private static void drawBurst(Burst b,PoseStack.Pose m,VertexConsumer out,Vec3 camera,Vec3 right,Vec3 up,float t){
        if(t>=1) return;
        Vec3 origin=b.center.subtract(camera);
        float fade=1-t;
        double r=b.radius, expansion=1-fade*fade*fade;
        StormBlastCore.render(m,out,origin,r,t,b.style);
        if(b.style==7 || b.style==8){
            int color=b.style==7?0:0xCFD3DE;
            for(var ray:b.rays){
                var tip=origin.add(ray.scale(r*expansion));
                var side=StormMissilePath.side(ray,origin,right);
                strip(m,out,origin.lerp(tip,t),tip,side,side,r*0.12*fade,0,fade,0,color,2,0,1);
                sprite(m,out,tip,right,up,r*0.07*fade,r*0.07*fade,color,fade,5);
            }
            return;
        }
    }
    static void strip(PoseStack.Pose m,VertexConsumer out,Vec3 a,Vec3 b,Vec3 u,Vec3 v,
                              double wa,double wb,float aa,float ab,int color,int tile,float va,float vb){
        float left=(tile+0.5F/64)/6, right=(tile+63.5F/64)/6;
        Vec3 da=u.scale(wa), db=v.scale(wb);
        vertex(m,out,a.subtract(da),left,va,color,aa);vertex(m,out,a.add(da),right,va,color,aa);
        vertex(m,out,b.add(db),right,vb,color,ab);vertex(m,out,b.subtract(db),left,vb,color,ab);
    }
    static void sprite(PoseStack.Pose m,VertexConsumer out,Vec3 p,Vec3 right,Vec3 up,double x,double y,int color,float alpha,int tile){
        Vec3 dy=up.scale(y);
        strip(m,out,p.add(dy),p.subtract(dy),right,right,x,x,alpha,alpha,color,tile,0.5F/64,63.5F/64);
    }
    static void vertex(PoseStack.Pose m,VertexConsumer out,Vec3 v,float u,float w,int color,float alpha){
        out.vertex(m.pose(),(float)v.x,(float)v.y,(float)v.z).color(color>>16&255,color>>8&255,color&255,(int)(255*alpha))
                .uv(u,w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(m.normal(),0,1,0).endVertex();
    }
}
