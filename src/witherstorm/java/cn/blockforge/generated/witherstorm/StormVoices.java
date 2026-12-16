package cn.blockforge.generated.witherstorm;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 发声时机交给服务端生物自身；客户端只负责跟随实体和收纳消音。 */
@Mod.EventBusSubscriber(modid=WitherStormMod.MOD_ID,value=Dist.CLIENT)
public final class StormVoices {
    private StormVoices() {}
    private static final Set<Voice> playing=new HashSet<>();
    private static final Map<Integer,Long> forming=new HashMap<>();
    private static net.minecraft.client.multiplayer.ClientLevel world;

    private static boolean gone(LivingEntity e) {
        return !e.isAlive() || e.isSilent() || e.isRemoved()
                || (e instanceof WitherStormHeadEntity h && (h.isInvisible() || h.inFinale()));
    }
    private static void bind() {
        Minecraft mc=Minecraft.getInstance();
        if(world==mc.level) return;
        for(Voice v:playing) mc.getSoundManager().stop(v);
        playing.clear();forming.clear();world=mc.level;
    }
    static void formation(int id) {
        bind();
        if(world!=null) forming.put(id,world.getGameTime());
    }
    static void ambient(WitherStormEntity e) {
        if(!e.doesntContainACommandBlock() || !StormSky.hasCore())
            play(e,WitherStormSounds.WITHER_STORM_AMBIENT.get(),e.isShiftKeyDown()?1:100,1);
    }
    static void roar(WitherStormHeadEntity head) {
        if(gone(head)) return;
        head.openMouthCounter=30;
        play(head,WitherStormSounds.WITHER_STORM_ROAR.get(),head.isShiftKeyDown()?1:100,1);
    }
    static void early(CommandBlockWitherEntity e,SoundEvent event,float volume,float pitch) {
        play(e,event,volume,pitch);
    }
    static void play(LivingEntity entity,SoundEvent event,float volume,float pitch) {
        bind();
        if(entity.level()!=world || gone(entity) || event==null) return;
        Voice voice=new Voice(entity,event,volume,pitch);
        playing.add(voice);
        Minecraft.getInstance().getSoundManager().play(voice);
    }
    @SubscribeEvent public static void cleanup(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END) return;
        bind();
        Minecraft mc=Minecraft.getInstance();
        if(world==null || mc.isPaused()) return;
        forming.entrySet().removeIf(entry->{
            var entity=world.getEntity(entry.getKey());
            if(entity instanceof WitherStormEntity e && !e.doesntContainACommandBlock()) {
                play(e,WitherStormSounds.WITHER_STORM_FINISH.get(),Float.MAX_VALUE,1);
                return true;
            }
            return world.getGameTime()-entry.getValue()>StormHorizon.INTERVAL;
        });
        playing.removeIf(v->v.isStopped() || !mc.getSoundManager().isActive(v));
    }
    private static final class Voice extends AbstractTickableSoundInstance {
        final LivingEntity entity;
        final boolean splitAmbient;
        int remaining=-1;
        final int fade;
        final float gain;
        Voice(LivingEntity e,SoundEvent event,float gain,float speed) {
            super(event,SoundSource.MASTER,SoundInstance.createUnseededRandom());
            entity=e;volume=this.gain=gain;pitch=speed;
            splitAmbient=e instanceof WitherStormEntity s && s.doesntContainACommandBlock()
                    && event==WitherStormSounds.WITHER_STORM_AMBIENT.get();
            fade=e instanceof WitherStormHeadEntity?20:30;
            update();
        }
        void update(){x=entity.getX();y=entity.getY();z=entity.getZ();}
        @Override public void tick() {
            if(entity.level()!=Minecraft.getInstance().level){stop();return;}
            if(remaining<0 && (gone(entity) || (splitAmbient && StormSky.hasCore()))) remaining=fade;
            if(remaining<0){update();return;}
            // 距离衰减交给原版；只在退场时从引擎实际能播放的音量上限向下淡出。
            float t=--remaining/(float)fade;
            volume=Math.min(1,gain)*t*t*(3-2*t);
            if(remaining<=0) stop();
        }
    }
}
