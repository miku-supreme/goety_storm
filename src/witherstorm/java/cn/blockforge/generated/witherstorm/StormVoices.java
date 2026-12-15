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

/** 本体、分裂体和各头分别持有声道，不按声音注册名全局停止。 */
@Mod.EventBusSubscriber(modid=WitherStormMod.MOD_ID,value=Dist.CLIENT)
public final class StormVoices {
    private StormVoices() {}
    private static final Map<LivingEntity,Voice> current=new IdentityHashMap<>();
    private static final java.util.Set<Voice> playing=new java.util.HashSet<>();
    // 当前 OGG 的最后一个粒度位置 / 采样率，向下取整为游戏刻。
    private static final int[] AMBIENT={252,105,30,59,68,64,110,123,312,41,31,34,39,35,29,38};
    private static final int[] ROAR={53,121,72,35,55};
    private static final int CROSSFADE=java.util.Arrays.stream(AMBIENT).min().orElseThrow()/2;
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
        if(gone(e)) return;
        Voice prev=current.get(e);
        if(prev!=null && !prev.isStopped() && (prev.length<0 || prev.age<prev.length-prev.overlap)) return;
        play(e,WitherStormSounds.WITHER_STORM_AMBIENT.get(),prev);
    }
    static void form(WitherStormEntity e) {
        if(gone(e)) return;
        Voice prev=current.get(e);
        if(prev!=null) prev.release();
        play(e,WitherStormSounds.WITHER_STORM_FINISH.get(),null);
    }
    static void roar(WitherStormHeadEntity e) {
        if(!gone(e) && !current.containsKey(e)) play(e,WitherStormSounds.WITHER_STORM_ROAR.get(),null);
    }
    private static void play(LivingEntity e,SoundEvent event,Voice prev) {
        Voice next=new Voice(e,event,prev);
        current.put(e,next);
        playing.add(next);
        Minecraft.getInstance().getSoundManager().play(next);
    }
    @SubscribeEvent
    public static void cleanup(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END || playing.isEmpty()) return;
        Minecraft mc=Minecraft.getInstance();
        SoundManager manager=mc.getSoundManager();
        playing.removeIf(v->{
            if(mc.level!=v.entity.level() || mc.player==null || v.isStopped() || !manager.isActive(v)) {
                manager.stop(v);
                current.remove(v.entity,v);
                return true;
            }
            if(gone(v.entity)) v.release();
            return false;
        });
    }
    static float ramp(float time) {
        float t=Math.max(0,Math.min(1,time));
        return t*t*(3-2*t);
    }
    private static final class Voice extends AbstractTickableSoundInstance {
        final LivingEntity entity;
        final int fade,attack;
        final boolean formation;
        final ResourceLocation previous;
        int length=-1,overlap,age,releaseAge=-1;
        float releaseVolume;
        Voice(LivingEntity e,SoundEvent event,Voice prev) {
            super(event,e.getSoundSource(),SoundInstance.createUnseededRandom());
            entity=e;
            formation=event==WitherStormSounds.WITHER_STORM_FINISH.get();
            fade=e instanceof WitherStormHeadEntity?20:30;
            previous=prev==null || prev.sound==null?null:prev.sound.getLocation();
            attack=prev==null?1:Math.max(1,prev.overlap);
            volume=ramp(1f/attack);
            pitch=1;
            attenuation=SoundInstance.Attenuation.NONE;
            // 素材为立体声，原版会把超过 1 的音量截平；淡出必须在有效区间内进行。
            updatePosition();
        }
        private void updatePosition(){ x=entity.getX();y=entity.getY();z=entity.getZ(); }
        private float distanceGain() {
            if(formation || sound==null) return 1;
            double range=sound.getAttenuationDistance()*(entity.isShiftKeyDown()?1:100);
            double distance=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(entity.position());
            return (float)Math.max(0,1-distance/Math.max(1,range));
        }
        @Override public boolean canStartSilent(){return true;}
        @Override public WeighedSoundEvents resolve(SoundManager manager) {
            WeighedSoundEvents pool=super.resolve(manager);
            if(pool!=null && sound!=null) {
                for(int i=0;i<AMBIENT.length && sound.getLocation().equals(previous);i++) sound=pool.getSound(random);
                length=duration(sound.getLocation().getPath());
                overlap=length<0?0:Math.min(fade,Math.min(length/2,CROSSFADE));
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
