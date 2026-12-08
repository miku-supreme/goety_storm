package cn.blockforge.generated.witherstorm;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class WitherStormSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, WitherStormMod.MOD_ID);

    public static final RegistryObject<SoundEvent> WITHER_STORM_FIRST_ROAR = register("wither_storm_first_roar");

    public static final RegistryObject<SoundEvent> WITHER_STORM_FINISH = register("wither_storm_finish");

    public static final RegistryObject<SoundEvent> WITHER_STORM_AMBIENT = register("wither_storm_ambient");

    public static final RegistryObject<SoundEvent> WITHER_STORM_ROAR = register("wither_storm_roar");

    public static final RegistryObject<SoundEvent> WITHER_STORM_TENTACLE_WHACK = register("wither_storm_tentacle_whack");

    public static final RegistryObject<SoundEvent> WITHER_STORM_FALL = register("wither_storm_fall");

    public static final RegistryObject<SoundEvent> WITHER_STORM_HURT = register("wither_storm_hurt");

    public static final RegistryObject<SoundEvent> WITHER_STORM_HURT_COMMAND_BLOCK =
            register("wither_storm_hurt_command_block");

    public static final RegistryObject<SoundEvent> WITHER_STORM_DEATH = register("wither_storm_death");

    public static final RegistryObject<SoundEvent> CRUSH_FLESH_HEAVY = register("crush_flesh_heavy");

    public static final RegistryObject<SoundEvent> WITHER_STORM_THEME = register("witherstormtheme");

    public static final RegistryObject<SoundEvent> WITHER_STORM_THEME_DEVOURER = register("witherstormtheme2");

    public static final RegistryObject<SoundEvent> WITHER_STORM_THEME_THUNDER = register("witherstormtheme3");

    public static final RegistryObject<SoundEvent> COMMAND_BLOCK_WITHER_GROW = register("command_block_wither_grow");

    public static final RegistryObject<SoundEvent> COMMAND_BLOCK_WITHER_HUM = register("command_block_wither_hum");

    public static final RegistryObject<SoundEvent> COMMAND_BLOCK_WITHER_IDLE = register("command_block_wither_idle");

    public static final RegistryObject<SoundEvent> COMMAND_BLOCK_WITHER_SPAWN = register("command_block_wither_spawn");

    public static final RegistryObject<SoundEvent> COMMAND_BLOCK_WITHER_THEME = register("witherstormthemeinitial");

    private static RegistryObject<SoundEvent> register(String path) {
        return SOUNDS.register(path, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID, path)));
    }

    private WitherStormSounds() {
    }
}
