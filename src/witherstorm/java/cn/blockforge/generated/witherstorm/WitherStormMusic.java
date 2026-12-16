package cn.blockforge.generated.witherstorm;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.RegistryObject;

@OnlyIn(Dist.CLIENT)
public final class WitherStormMusic {

    private static final Music THEME = music(WitherStormSounds.WITHER_STORM_THEME);
    private static final Music THEME_DEVOURER = music(WitherStormSounds.WITHER_STORM_THEME_DEVOURER);
    private static final Music THEME_THUNDER = music(WitherStormSounds.WITHER_STORM_THEME_THUNDER);

    private static final Music THEME_INITIAL = music(WitherStormSounds.COMMAND_BLOCK_WITHER_THEME);

    @Nullable private static LivingEntity owner;

    private static int ownerSize;

    private static Music music(RegistryObject<SoundEvent> event) {
        Holder<SoundEvent> holder = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(event.get());
        return new Music(holder, 0, 0, true);
    }

    private static Music musicFor(int size) {
        if (size >= WitherStormEntity.THUNDER_SIZE) {
            return THEME_THUNDER;
        }
        return size >= WitherStormEntity.DEVOURER_SIZE ? THEME_DEVOURER : THEME;
    }

    public static void tick(WitherStormEntity storm) {
        if (isGone(storm)) {
            release(storm);
            return;
        }
        occupy(storm, storm.getSize(), musicFor(storm.getSize()));
    }

    public static void tick(CommandBlockWitherEntity wither) {
        if (isGone(wither)) {
            release(wither);
            return;
        }
        occupy(wither, wither.getSize(), THEME_INITIAL);
    }

    public static void clientTick() {
        if (owner == null) {
            return;
        }
        if (isGone(owner) || owner.level() != Minecraft.getInstance().level) {
            owner = null;
            ownerSize = 0;
            stopTheme();
        }
    }

    private static boolean isGone(LivingEntity entity) {
        return entity.isRemoved() || entity.isDeadOrDying() || !entity.isAlive();
    }

    private static void occupy(LivingEntity entity, int size, Music desired) {
        if (owner != null && (isGone(owner) || owner.level() != entity.level())) {
            owner = null;
        }
        if (owner != null && owner != entity && size <= ownerSize) {
            return;
        }
        owner = entity;
        ownerSize = size;
        MusicManager manager = Minecraft.getInstance().getMusicManager();
        if (!manager.isPlayingMusic(desired)) {
            stopTheme();
            manager.startPlaying(desired);
        }
    }

    public static void release(LivingEntity entity) {
        if (owner == entity || (owner != null && isGone(owner))) {
            owner = null;
            ownerSize = 0;
            stopTheme();
        }
    }

    private static void stopTheme() {
        MusicManager manager=Minecraft.getInstance().getMusicManager();
        for(Music own:new Music[]{THEME_INITIAL,THEME,THEME_DEVOURER,THEME_THUNDER}) {
            if(manager.isPlayingMusic(own)) manager.stopPlaying(own);
        }
    }

    private WitherStormMusic() {
    }
}
