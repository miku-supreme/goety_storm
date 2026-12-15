package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import java.util.*;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = WitherStormMod.MOD_ID, value = Dist.CLIENT)
public final class StormSky {
    private static final Map<Integer, Track> TRACKS = new HashMap<>();
    private static final Set<Integer> DRAWN = new HashSet<>();
    private static final MultiBufferSource.BufferSource SKY = MultiBufferSource.immediate(new BufferBuilder(262144));
    private static ClientLevel world;
    private static float strength, previous;
    private static int ticks;
    private static final int SEGMENTS = 48;
    private static final float[] X = new float[SEGMENTS+1], Z = new float[SEGMENTS+1];
    static {
        for (int i=0;i<=SEGMENTS;i++) {
            X[i]=Mth.cos(i*Mth.TWO_PI/SEGMENTS);
            Z[i]=Mth.sin(i*Mth.TWO_PI/SEGMENTS);
        }
    }

    private static final class Track {
        StormHorizon.View view;
        Vec3 from;
        float yaw, fade;
        int seen;
        Track(StormHorizon.View v) { view=v; from=v.pos(); yaw=v.yaw(); seen=ticks; }
        float progress(float partial) { return Mth.clamp((ticks-seen+partial)/StormHorizon.INTERVAL,0,1); }
        Vec3 pos(float partial) { return from.lerp(view.pos(),progress(partial)); }
        void update(StormHorizon.View next) {
            from=pos(0);
            yaw=Mth.rotLerp(progress(0),yaw,view.yaw());
            if (from.distanceToSqr(next.pos())>64*64) from=next.pos();
            seen=ticks; view=next;
        }
        float growth() {
            return view.early() ? 0.14f+0.36f*smooth((view.size()-6000)/6500f)
                    : (view.split()?0.45f:0.62f+0.38f*smooth((float)view.size()/WitherStormEntity.THUNDER_SIZE));
        }
    }

    static float smooth(float t) {
        t=Mth.clamp(t,0,1);
        return t*t*(3-2*t);
    }

    static void accept(StormHorizon.Snapshot packet) {
        ClientLevel level=Minecraft.getInstance().level;
        if (level==null || !level.dimension().location().equals(packet.dimension())) return;
        if (world!=level) clear();
        world=level;
        for (StormHorizon.View v : packet.views()) TRACKS.computeIfAbsent(v.id(), k -> new Track(v)).update(v);
        for (Track t : TRACKS.values()) if (t.seen!=ticks) t.seen=ticks-3*StormHorizon.INTERVAL;
    }

    private static void clear() {
        TRACKS.clear(); DRAWN.clear(); world=null; strength=previous=0; ticks=0;
        StormSilhouette.clear();
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide() && event.getLevel()==world) clear();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase!=TickEvent.Phase.END || world==null) return;
        Minecraft mc=Minecraft.getInstance();
        if (world!=mc.level || mc.player==null) { clear(); return; }
        if (mc.isPaused()) return;
        ++ticks;
        previous=strength;
        float strongest=0;
        Vec3 pos=mc.gameRenderer.getMainCamera().getPosition();
        for (Iterator<Track> it=TRACKS.values().iterator();it.hasNext();) {
            Track t=it.next();
            boolean gone=ticks-t.seen>=3*StormHorizon.INTERVAL;
            t.fade=Mth.clamp(t.fade+(gone ? -0.05f : 0.05f),0,1);
            if (gone && t.fade<=0) {it.remove();continue;}
            float g=t.growth();
            float distance=(float)t.pos(0).distanceTo(pos);
            strongest=Math.max(strongest,t.fade*g*smooth(1-distance/(320+600*g)));
        }
        // 同时存在多个风暴时只取最强的环境影响，不叠加染色。
        strength+=Mth.clamp(strongest-strength,-0.025f,0.025f);
    }

    private static boolean allowed(Camera camera) {
        if (world==null || world!=Minecraft.getInstance().level || camera.getFluidInCamera()!=FogType.NONE) return false;
        return !(camera.getEntity() instanceof LivingEntity e && (e.hasEffect(MobEffects.BLINDNESS)
                || e.hasEffect(MobEffects.DARKNESS)));
    }

    @SubscribeEvent
    public static void color(ViewportEvent.ComputeFogColor e) {
        if (!allowed(e.getCamera()) || !StormVisualConfig.FOG.get()) return;
        float w=Mth.lerp((float)e.getPartialTick(),previous,strength)*0.88f;
        e.setRed(Mth.lerp(w,e.getRed(),0.57f));
        e.setGreen(Mth.lerp(w,e.getGreen(),0.20f));
        e.setBlue(Mth.lerp(w,e.getBlue(),0.69f));
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog e) {
        if (!allowed(e.getCamera()) || !StormVisualConfig.FOG.get() || e.getMode()!=FogRenderer.FogMode.FOG_TERRAIN) return;
        float w=Mth.lerp((float)e.getPartialTick(),previous,strength);
        if (w<=0 || e.getFarPlaneDistance()<=32 || e.getNearPlaneDistance()<=0) return;
        e.setNearPlaneDistance(Mth.lerp(w,e.getNearPlaneDistance(),Math.min(e.getNearPlaneDistance(),18f)));
        e.setFarPlaneDistance(Mth.lerp(w,e.getFarPlaneDistance(),Math.min(e.getFarPlaneDistance(),220f)));
        e.setCanceled(true);
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage()!=RenderLevelStageEvent.Stage.AFTER_SKY) return;
        DRAWN.clear();
        if (!allowed(e.getCamera())) return;
        float partial=e.getPartialTick(), w=Mth.lerp(partial,previous,strength);
        if (TRACKS.isEmpty() && w<=0) return;
        PoseStack pose=e.getPoseStack();
        Vec3 eye=e.getCamera().getPosition();
        pose.pushPose();
        try {
            if (w>0 && world.dimensionType().hasSkyLight() && StormVisualConfig.SKY.get()) sky(pose.last().pose(),w);
            Track main=null;
            float best=0;
            for (Track t:TRACKS.values()) {
                float score=t.fade*t.growth()/(128f+(float)t.pos(partial).distanceTo(eye));
                if (score>best) { best=score; main=t; }
            }
            if (main!=null && world.dimensionType().hasSkyLight() && StormVisualConfig.CLOUDS.get()) clouds(pose,main,eye,partial);
            SKY.endBatch();
            if (!StormVisualConfig.HORIZON.get()) return;
            for (Track t:TRACKS.values()) {
                if (t.view.early() || t.fade<=0) continue;
                Vec3 offset=t.pos(partial).subtract(eye);
                // 已追踪但被实体距离裁剪的情况也需要轮廓，正常可见时不可双绘。
                var live=world.getEntity(t.view.id());
                if (live!=null) {
                    if (!(live instanceof WitherStormEntity) || !live.isAlive() || live.isInvisible()) continue;
                    offset=live.getPosition(partial).subtract(eye);
                    float range=Minecraft.getInstance().gameRenderer.getRenderDistance();
                    if (range<=0 || (offset.lengthSqr()<=range*range && live.shouldRenderAtSqrDistance(offset.lengthSqr()))) continue;
                }
                float far=1-smooth(((float)offset.length()/StormHorizon.RANGE-0.8f)/0.2f);
                if (far>0 && offset.lengthSqr()>1) {
                    StormSilhouette.draw(SKY,pose,t.view,offset,
                            Mth.rotLerp(t.progress(partial),t.yaw,t.view.yaw()),t.fade*far,world.getGameTime()+(double)partial);
                    if (live!=null) DRAWN.add(t.view.id());
                }
            }
        } finally {
            pose.popPose(); SKY.endBatch();
        }
    }

    static boolean drawnInSky(WitherStormEntity storm) {
        return world==storm.level() && DRAWN.contains(storm.getId());
    }

    private static void sky(Matrix4f m,float w) {
        VertexConsumer out=SKY.getBuffer(StormLayers.LIGHT);
        for(int i=0;i<SEGMENTS;i++) for(int k=0;k<4;k++) {
            skyVertex(out,m,i,k,w);skyVertex(out,m,i+1,k,w);
            skyVertex(out,m,i+1,k+1,w);skyVertex(out,m,i,k+1,w);
        }
    }
    private static final float[] HEIGHT={-1,-0.18f,0.04f,0.38f,1};
    private static final int[] COLOR={0x321543,0x72287f,0xab49bd,0x451959,0x10091e};
    private static void skyVertex(VertexConsumer out, Matrix4f m,int i,int k,float w) {
        float y=HEIGHT[k],r=48*Mth.sqrt(1-y*y);
        int c=COLOR[k];
        out.vertex(m,X[i]*r,48*y,Z[i]*r).color(c>>16,(c>>8)&255,c&255,(int)(w*245)).endVertex();
    }

    private static void clouds(PoseStack pose,Track t,Vec3 eye,float partial) {
        float g=t.growth();
        float radius=110+360*g;
        Vec3 offset=t.pos(partial).add(0,55+95*g,0).subtract(eye);
        float fade=t.fade*(1-smooth(((float)offset.length()-1100)/436f))*smooth((float)offset.y/24);
        if (fade<=0) return;
        // 在天空阶段等比投影，地形随后正常遮挡；不需要扩大相机远裁剪面。
        pose.pushPose();
        float scale=96f/((float)offset.length()+radius);
        pose.scale(scale,scale,scale);
        pose.translate(offset.x,offset.y,offset.z);
        for(int l=0;l<2;l++) {
            pose.pushPose();
            double angle=((world.getGameTime()%24000)+(double)partial)*Math.PI*2/24000;
            pose.mulPose(Axis.YP.rotation((float)(l==0 ? 5*angle : 9*angle+1.4)));
            float r=radius*(l==0 ? 1 : 0.77f);
            pose.scale(r,r,r);
            VertexConsumer out=SKY.getBuffer(StormLayers.CLOUDS[l]);
            int a=(int)(fade*(l==0?252:168)*(0.6f+0.4f*g));
            Matrix4f m=pose.last().pose();
            emitCloud(out,m,l,a,angle);
            pose.popPose();
        }
        pose.popPose();
    }
    private static final int RINGS=24;
    // 只采样一次共享顶点，末列直接复用首列；所有时间谐波均为整数倍，跨日不跳帧。
    private static final float[] GRID=new float[(RINGS+1)*SEGMENTS*6];
    static void emitCloud(VertexConsumer out,Matrix4f m,int layer,int alpha,double phase) {
        for (int k=0;k<=RINGS;k++) {
            double r=(double)k/RINGS, inner=1-r;
            double wave=phase*(35+layer*8)+r*14;
            double twist=inner*(.42*Math.sin(phase*12+layer)+.19*Math.sin(wave));
            double uRadius=r+.15*r*inner*Math.sin(wave);
            for (int i=0;i<SEGMENTS;i++) {
                double a=i*(2*Math.PI/SEGMENTS);
                double roll=.6*Math.sin(a*3+wave)+.4*Math.cos(a*7+r*9-phase*23+layer);
                double rim=r*(1+.07*r*r*roll);
                double uvAngle=a+twist+.04*r*roll;
                int j=(k*SEGMENTS+i)*6;
                GRID[j]=(float)(X[i]*rim);
                GRID[j+1]=(float)(-.14*inner*inner-layer*.045+.027*r*roll+.013*Math.sin(wave));
                GRID[j+2]=(float)(Z[i]*rim);
                GRID[j+3]=(float)(.5+.5*uRadius*Math.cos(uvAngle));
                GRID[j+4]=(float)(.5+.5*uRadius*Math.sin(uvAngle));
                GRID[j+5]=(float)(alpha*(.86+.14*r*roll));
            }
        }
        for(int k=0;k<RINGS;k++) for(int i=0;i<SEGMENTS;i++) {
            int x=k*SEGMENTS+i, next=k*SEGMENTS+(i+1)%SEGMENTS;
            cloudVertex(out,m,x);cloudVertex(out,m,next);
            cloudVertex(out,m,next+SEGMENTS);cloudVertex(out,m,x+SEGMENTS);
        }
    }
    private static void cloudVertex(VertexConsumer out,Matrix4f m,int index) {
        int j=index*6;
        out.vertex(m,GRID[j],GRID[j+1],GRID[j+2]).color(255,255,255,(int)GRID[j+5])
                .uv(GRID[j+3],GRID[j+4]).endVertex();
    }
}
