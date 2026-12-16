package cn.blockforge.generated.witherstorm;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 早期按实体和音效去重；完整体、各头和分裂体共享一条嘶吼声道。 */
@Mod.EventBusSubscriber(modid=WitherStormMod.MOD_ID,value=Dist.CLIENT)
public final class StormVoices {
    private StormVoices() {}
    private static final java.util.Set<WitherStormEntity> candidates=java.util.Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Map<Integer,Long> forming=new java.util.HashMap<>();
    private static WitherStormEntity leader;
    private static Voice vocal;
    private static ResourceLocation previousAmbient;
    private static int silence;
    private static net.minecraft.client.multiplayer.ClientLevel world;
    private static final java.util.Set<Voice> playing=new java.util.HashSet<>();
    // 当前 OGG 的最后一个粒度位置 / 采样率，向下取整为游戏刻。
    private static final int[] AMBIENT={252,105,30,59,68,64,110,123,312,41,31,34,39,35,29,38};
    private static final int[] ROAR={53,121,72,35,55};
    private static final int EDGE=java.util.Arrays.stream(AMBIENT).min().orElseThrow()/2;
    static int duration(String path) {
        String name=path.substring(path.lastIndexOf('/')+1);
        if(name.equals("witherstormfinished")) return 329;
        for(int i=0;i<AMBIENT.length;i++) if(name.equals("witherstormambient"+(i+1))) return AMBIENT[i];
        for(int i=0;i<ROAR.length;i++) if(name.equals("witherstormroar"+(i+1))) return ROAR[i];
        return -1; // 自定义资源交由声音引擎报告自然结束。
    }
    static boolean gone(LivingEntity e) {
        return e.isRemoved() || !e.isAlive() || e.isSilent() || (e instanceof WitherStormHeadEntity && e.isInvisible());
    }
    static void ambient(WitherStormEntity e) {
        if(!gone(e)) candidates.add(e);
    }
    static void transition(int result,boolean split) {
        var level=Minecraft.getInstance().level;
        if(level!=null && !split) forming.put(result,level.getGameTime());
    }
    static void roar(WitherStormHeadEntity e) {
        if(!gone(e) && leader!=null && vocal==null && silence>0 && forming.isEmpty()
                && StormSky.bodyFor(e,1)==leader && !headUsed) {
            headUsed=true;
            vocal=play(e,WitherStormSounds.WITHER_STORM_ROAR.get(),100,1);
        }
    }
    private static boolean headUsed;
    static void early(CommandBlockWitherEntity e,SoundEvent event,float volume,float pitch) {
        if(gone(e) || event==null) return;
        for(Voice voice:playing) if(voice.entity==e && voice.event==event && !voice.isStopped()) return;
        play(e,event,volume,pitch);
    }
    private static Voice play(LivingEntity e,SoundEvent event,float volume,float pitch) {
        Voice next=new Voice(e,event,volume,pitch);
        playing.add(next);
        Minecraft.getInstance().getSoundManager().play(next);
        return next;
    }
    @SubscribeEvent
    public static void cleanup(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END) return;
        Minecraft mc=Minecraft.getInstance();
        SoundManager manager=mc.getSoundManager();
        if(world!=mc.level || mc.player==null) {
            for(Voice v:playing) manager.stop(v);
            playing.clear();leader=null;vocal=null;silence=0;headUsed=false;previousAmbient=null;
            if(world!=null || mc.level==null) forming.clear();
            world=mc.level;
        }
        if(world==null || mc.player==null || mc.isPaused()) {candidates.clear();return;}
        playing.removeIf(v->{
            if(mc.level!=v.entity.level() || mc.player==null || v.isStopped() || !manager.isActive(v)) {
                manager.stop(v);
                if(v==vocal) {
                    vocal=null;
                    if(!(v.entity instanceof WitherStormHeadEntity)) {
                        if(v.soundId()!=null && !v.formation) previousAmbient=v.soundId();
                        silence=100+v.entity.getRandom().nextInt(80);
                        headUsed=false;
                    }
                }
                return true;
            }
            if(gone(v.entity)) v.release();
            return false;
        });
        long now=world.getGameTime();
        forming.values().removeIf(time->now<time || now-time>StormHorizon.INTERVAL);
        candidates.removeIf(e->e.level()!=world || gone(e));
        if(leader!=null && (gone(leader)||leader.level()!=world)) leader=null;
        WitherStormEntity best=leader;
        for(WitherStormEntity e:candidates) {
            if(best==null || rank(e)>rank(best) || (rank(e)==rank(best) && best!=leader && e.distanceToSqr(mc.player)<best.distanceToSqr(mc.player))) best=e;
        }
        candidates.clear();
        if(best!=leader && vocal!=null) vocal.release();
        leader=best;
        if(leader==null) return;
        if(forming.remove(leader.getId())!=null && !leader.doesntContainACommandBlock()) {
            if(vocal!=null){manager.stop(vocal);playing.remove(vocal);}
            vocal=play(leader,WitherStormSounds.WITHER_STORM_FINISH.get(),1,1);
        }
        if(silence>0) silence--;
        if(vocal==null && silence==0) vocal=play(leader,WitherStormSounds.WITHER_STORM_AMBIENT.get(),100,1);
        if((leader.tickCount+leader.getId())%100==0 && playing.stream().noneMatch(v->v.entity instanceof WitherStormEntity
                && v.event==WitherStormSounds.COMMAND_BLOCK_WITHER_HUM.get()))
            play(leader,WitherStormSounds.COMMAND_BLOCK_WITHER_HUM.get(),.25f,1);
    }
    private static int rank(WitherStormEntity e){return e.doesntContainACommandBlock()?0:forming.containsKey(e.getId())?2:1;}
    static float ramp(float time) {
        float t=Math.max(0,Math.min(1,time));
        return t*t*(3-2*t);
    }
    private static final class Voice extends AbstractTickableSoundInstance {
        final LivingEntity entity;
        final SoundEvent event;
        final float gain;
        final int fade,attack;
        final boolean formation;
        final ResourceLocation previous;
        int length=-1,overlap,age,releaseAge=-1;
        float releaseVolume;
        ResourceLocation soundId(){return sound==null?null:sound.getLocation();}
        Voice(LivingEntity e,SoundEvent event,float gain,float speed) {
            super(event,e.getSoundSource(),SoundInstance.createUnseededRandom());
            entity=e;this.event=event;this.gain=gain;
            formation=event==WitherStormSounds.WITHER_STORM_FINISH.get();
            fade=e instanceof WitherStormHeadEntity?20:30;
            previous=event==WitherStormSounds.WITHER_STORM_AMBIENT.get()?previousAmbient:null;
            attack=event==WitherStormSounds.WITHER_STORM_AMBIENT.get()?EDGE:1;
            volume=ramp(1f/attack);
            pitch=speed;
            attenuation=SoundInstance.Attenuation.NONE;
            // 素材为立体声，原版会把超过 1 的音量截平；淡出必须在有效区间内进行。
            updatePosition();
        }
        private void updatePosition(){ x=entity.getX();y=entity.getY();z=entity.getZ(); }
        private float distanceGain() {
            if(formation || sound==null) return 1;
            double range=sound.getAttenuationDistance()*Math.max(1,entity.isShiftKeyDown() && !(entity instanceof CommandBlockWitherEntity)?1:gain);
            double distance=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(entity.position());
            return Math.min(1,gain)*(float)Math.max(0,1-distance/Math.max(1,range));
        }
        @Override public boolean canStartSilent(){return true;}
        @Override public WeighedSoundEvents resolve(SoundManager manager) {
            WeighedSoundEvents pool=super.resolve(manager);
            if(pool!=null && sound!=null) {
                for(int i=0;i<AMBIENT.length && sound.getLocation().equals(previous);i++) sound=pool.getSound(random);
                length=duration(sound.getLocation().getPath());
                overlap=length<0?0:Math.min(fade,Math.min(length/2,EDGE));
                volume*=distanceGain();
            }
            return pool;
        }
        void release(){ if(releaseAge<0){releaseAge=0;releaseVolume=volume;} }
        @Override public void tick() {
            if(entity.level()!=Minecraft.getInstance().level){stop();return;}
            if(gone(entity)) release();
            else updatePosition();
            age++;
            float tail=overlap>0?ramp((length-age)/(float)overlap):1;
            volume=Math.min(ramp((age+1f)/attack),tail)*distanceGain();
            if(releaseAge>=0) {
                volume=Math.min(volume,releaseVolume*ramp(1-(++releaseAge)/(float)fade));
                if(releaseAge>=fade) stop();
            }
            if(length>0 && age>=length) stop();
        }
    }
}
