package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.*;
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
    private static final Map<UUID, Track> TRACKS = new LinkedHashMap<>();
    private static final Set<Integer> DRAWN = new HashSet<>();
    private static final MultiBufferSource.BufferSource SKY = MultiBufferSource.immediate(new BufferBuilder(262144));
    private static ClientLevel world;
    private static float strength, previous;
    private static float skyWeight, previousSkyWeight;
    private static Track dominant;
    private static int ticks;
    private static int lastSnapshot;
    private static final int SEGMENTS = 48;
    private static final float[] X = new float[SEGMENTS+1], Z = new float[SEGMENTS+1];
    static {
        for (int i=0;i<=SEGMENTS;i++) {
            X[i]=Mth.cos(i*Mth.TWO_PI/SEGMENTS);
            Z[i]=Mth.sin(i*Mth.TWO_PI/SEGMENTS);
        }
    }

    static final class Track {
        final StormEnvelope fx=new StormEnvelope();
        final StormBeam.Trace[] beams=new StormBeam.Trace[3];
        boolean missing;
        boolean distant;
        int seed() { return view.visualId().hashCode(); }
        StormHorizon.View view;
        Vec3 from;
        float yaw, fade, share, lastShare, lastFade, localWeight, lastLocalWeight;
        Vec3 lastLocal;
        int seen;
        Track(StormHorizon.View v) { view=v; from=v.pos(); yaw=v.yaw(); seen=ticks; }
        float progress(float partial) { return Mth.clamp((ticks-seen+partial)/StormHorizon.INTERVAL,0,1); }
        Vec3 pos(float partial) { return from.lerp(view.pos(),progress(partial)); }
        Vec3 skyCenter(float partial) {
            Vec3 synced=pos(partial);
            var local=world.getEntity(view.id());
            Vec3 near=local!=null && local.isAlive() ? local.getPosition(partial) : lastLocal;
            return near==null ? synced : synced.lerp(near,Mth.lerp(partial,lastLocalWeight,localWeight));
        }
        void update(StormHorizon.View next) {
            if (view.id()!=next.id()) {
                Arrays.fill(beams,null);
                distant=false;
                lastLocal=null; localWeight=lastLocalWeight=0;
            }
            missing=false;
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
        lastSnapshot=ticks;
        for (Track t:TRACKS.values()) t.missing=true;
        for (StormHorizon.View v : packet.views()) TRACKS.computeIfAbsent(v.visualId(), k -> new Track(v)).update(v);
        while (TRACKS.size()>StormHorizon.LIMIT*2) {
            Track oldest=TRACKS.values().stream().filter(t->t.missing).min(Comparator.comparingInt(t->t.seen)).orElseThrow();
            TRACKS.remove(oldest.view.visualId());
        }
    }

    private static void clear() {
        TRACKS.clear(); DRAWN.clear(); world=null; strength=previous=0; ticks=0;
        dominant=null;
        lastSnapshot=0;
        skyWeight=previousSkyWeight=0;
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
        previousSkyWeight=skyWeight;
        float strongest=0, strongestSky=0, bestScore=0;
        Track next=null;
        Vec3 pos=mc.gameRenderer.getMainCamera().getPosition();
        for (Iterator<Track> it=TRACKS.values().iterator();it.hasNext();) {
            Track t=it.next();
            boolean gone=t.missing || ticks-t.seen>=3*StormHorizon.INTERVAL;
            t.fx.tick(!gone);
            t.lastFade=t.fade;
            t.lastLocalWeight=t.localWeight;
            var local=world.getEntity(t.view.id());
            boolean tracked=local!=null && local.isAlive();
            if (tracked) t.lastLocal=local.position();
            t.localWeight=Mth.clamp(t.localWeight+(tracked ? .1f : -.1f),0,1);
            t.fade=t.fx.sky.value;
            if (t.fx.finished()) {it.remove();continue;}
            float g=t.growth();
            float distance=(float)t.pos(0).distanceTo(pos);
            strongest=Math.max(strongest,t.fx.fog.sample(1)*g*smooth(1-distance/(320+600*g)));
            float horizontal=(float)t.skyCenter(0).subtract(pos).horizontalDistance();
            strongestSky=Math.max(strongestSky,smooth(t.fade)*g*smooth(1-horizontal/(320+600*g)));
            float score=t.fade*g*StormDome.visibility(horizontal)/(128+horizontal);
            // 两只风暴交错时保留当前主导者，直到另一只明显占优。
            if (dominant==t) score*=1.15f;
            if (score>bestScore) { bestScore=score; next=t; }
        }
        dominant=next;
        for (Track t:TRACKS.values()) {
            t.lastShare=t.share;
            t.share=Mth.clamp(t.share+(t==dominant ? .05f : -.05f),0,1);
        }
        skyWeight+=Mth.clamp(strongestSky-skyWeight,-.025f,.025f);
        // 同时存在多个风暴时只取最强的环境影响，不叠加染色。
        strength+=Mth.clamp(strongest-strength,-0.025f,0.025f);
    }

    private static boolean allowed(Camera camera) {
        if (world==null || world!=Minecraft.getInstance().level || camera.getFluidInCamera()!=FogType.NONE) return false;
        return !(camera.getEntity() instanceof LivingEntity e && (e.hasEffect(MobEffects.BLINDNESS)
                || e.hasEffect(MobEffects.DARKNESS)));
    }

    /** 客户端按需读数，不发包、不改变天气，也不常驻刷日志。 */
    @SubscribeEvent
    public static void diagnostics(net.minecraftforge.client.event.RegisterClientCommandsEvent event) {
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("stormsky").executes(context -> {
            Minecraft mc=Minecraft.getInstance();
            ClientLevel level=mc.level;
            if (level==null || mc.player==null) return 0;
            long active=TRACKS.values().stream().filter(t->!t.missing && ticks-t.seen<3*StormHorizon.INTERVAL).count();
            Vec3 cloud=level.getCloudColor(1);
            String text=String.format(Locale.ROOT,
                    "风暴：有效 %d，余效 %d，距快照 %d 刻，天空 %.3f，雾 %.3f，允许绘制 %s%n"
                    +"世界：时刻 %d，雨 %.2f，雷 %.2f，首领压暗 %s，实际压暗 %.3f，原版云色 %.2f / %.2f / %.2f",
                    active,TRACKS.size()-active,world==null?-1:ticks-lastSnapshot,skyWeight,strength,
                    allowed(mc.gameRenderer.getMainCamera()),level.getDayTime()%24000,level.getRainLevel(1),
                    level.getThunderLevel(1),mc.gui.getBossOverlay().shouldDarkenScreen(),
                    mc.gameRenderer.getDarkenWorldAmount(1),cloud.x,cloud.y,cloud.z);
            mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal(text),false);
            return 1;
        }));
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
        if (e.getStage()==RenderLevelStageEvent.Stage.AFTER_ENTITIES && world!=null && world==Minecraft.getInstance().level) {
            try {
                for (Track t:TRACKS.values()) {
                    if (t.fx.lost==0 || t.fx.lost>100) continue;
                    Vec3 at=t.lastLocal!=null?t.lastLocal:t.view.pos();
                    Vec3 delta=at.subtract(e.getCamera().getPosition());
                    if (!t.distant && !t.view.early() && delta.lengthSqr()<StormHorizon.RANGE*StormHorizon.RANGE)
                        StormDebris.remnant(SKY,e.getPoseStack().last().pose(),t,delta,e.getPartialTick(),world.getGameTime());
                    for (StormBeam.Trace trace:t.beams) if(trace!=null)
                        trace.afterglow(SKY,e.getPoseStack().last().pose(),t.fx,e.getCamera().getPosition(),e.getPartialTick(),world.getGameTime());
                }
            } finally { SKY.endBatch(); }
            return;
        }
        if (e.getStage()!=RenderLevelStageEvent.Stage.AFTER_SKY) return;
        StormDebris.beginFrame();
        DRAWN.clear();
        if (!allowed(e.getCamera())) return;
        float partial=e.getPartialTick(), w=Mth.lerp(partial,previousSkyWeight,skyWeight);
        if (TRACKS.isEmpty() && w<=0) return;
        PoseStack pose=e.getPoseStack();
        Vec3 eye=e.getCamera().getPosition();
        pose.pushPose();
        try {
            if (w>0 && world.dimensionType().hasSkyLight() && StormVisualConfig.SKY.get()) sky(pose.last().pose(),w);
            if (world.dimensionType().hasSkyLight() && (StormVisualConfig.SKY.get() || StormVisualConfig.CLOUDS.get())) {
                double phase=((world.getGameTime()%24000)+(double)partial)*Math.PI*2/24000;
                // 先混合所有方向的底色，再画两层云，切换风暴时不让底色盖住上一朵云。
                for (int pass=0;pass<2;pass++) {
                    if (!(pass==0 ? StormVisualConfig.SKY.get() : StormVisualConfig.CLOUDS.get())) continue;
                    for (Track t:TRACKS.values()) {
                        float opacity=smooth(Math.min(Mth.lerp(partial,t.lastShare,t.share),Mth.lerp(partial,t.lastFade,t.fade)));
                        if (opacity<=0) continue;
                        StormDome.draw(SKY,pose.last().pose(),t.skyCenter(partial).subtract(eye),t.growth(),opacity,phase,pass==0);
                    }
                }
            }
            SKY.endBatch();
            if (!StormVisualConfig.HORIZON.get()) return;
            for (Track t:TRACKS.values()) {
                if (t.view.early() || t.fade<=0) continue;
                Vec3 offset=t.pos(partial).subtract(eye);
                if (t.missing || t.fx.lost>0) {
                    if(t.distant && t.fx.lost<=100 && offset.lengthSqr()>1) {
                        float far=1-smooth(((float)offset.length()/StormHorizon.RANGE-0.8f)/0.2f);
                        StormDebris.horizon(SKY,pose,t.view,offset,t.fx.debris.sample(partial)*far,world.getGameTime()+(double)partial);
                    }
                    continue;
                }
                t.distant=false;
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
                    t.distant=true;
                    StormSilhouette.draw(SKY,pose,t.view,offset,
                            Mth.rotLerp(t.progress(partial),t.yaw,t.view.yaw()),t.fx.light.sample(partial)*far,world.getGameTime()+(double)partial);
                    StormDebris.horizon(SKY,pose,t.view,offset,t.fx.debris.sample(partial)*far,world.getGameTime()+(double)partial);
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

    static Track active(int id) {
        for(Track t:TRACKS.values()) if(t.view.id()==id && !t.missing && t.fx.lost==0) return t;
        return null;
    }

    /** 根据实体实际布置的三个头位匹配已追踪本体，不扫描区块，不猜测相邻分裂体。 */
    static WitherStormEntity bodyFor(WitherStormHeadEntity head, float partial) {
        if (world!=head.level()) return null;
        Vec3 pos=head.getPosition(partial);
        WitherStormEntity result=null;
        double best=36;
        for (Track track:TRACKS.values()) {
            if (track.missing || track.view.early() || track.view.split()!=head.isSplitting()) continue;
            if (!(world.getEntity(track.view.id()) instanceof WitherStormEntity body)
                    || !body.isAlive() || body.isInvisible() || drawnInSky(body)) continue;
            Vec3 local=pos.subtract(body.getPosition(partial)).yRot(Mth.rotLerp(partial,body.yHeadRotO,body.yHeadRot)*Mth.DEG_TO_RAD);
            double s=head.isSplitting()?WitherStormEntity.SPLIT_SCALE:1;
            double error=Math.min(local.distanceToSqr(0,0,7*s),
                    local.distanceToSqr(Math.copySign(20*s,local.x),10*s,4*s));
            if (error<best) { best=error; result=body; }
        }
        return result;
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
        float y=HEIGHT[k],r=StormDome.RADIUS*Mth.sqrt(1-y*y);
        int c=COLOR[k];
        out.vertex(m,X[i]*r,StormDome.RADIUS*y,Z[i]*r).color(c>>16,(c>>8)&255,c&255,(int)(w*245)).endVertex();
    }

}
