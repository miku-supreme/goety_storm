package cn.blockforge.generated.witherstorm;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class WitherStormEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, WitherStormMod.MOD_ID);

    public static final RegistryObject<EntityType<StormVanguard>> STORM_VANGUARD =
            ENTITY_TYPES.register("storm_vanguard", () -> EntityType.Builder
                    .<StormVanguard>of(StormVanguard::new, MobCategory.MONSTER)
                    .sized(1.0F,3.0F).clientTrackingRange(10).build("storm_vanguard"));

    public static final RegistryObject<EntityType<WitherStormEntity>> WITHER_STORM =
            ENTITY_TYPES.register("wither_storm", () -> EntityType.Builder
                    .of(WitherStormEntity::new, MobCategory.MONSTER)
                    .sized(9.0F, 32.0F)
                    .fireImmune()
                    .clientTrackingRange(16)
                    .updateInterval(3)
                    .build("wither_storm"));

    public static final RegistryObject<EntityType<WitherStormHeadEntity>> WITHER_STORM_HEAD =
            ENTITY_TYPES.register("wither_storm_head", () -> EntityType.Builder
                    .of(WitherStormHeadEntity::new, MobCategory.MONSTER)
                    .sized(9.0F, 9.0F)
                    .fireImmune()
                    .noSave()
                    .clientTrackingRange(16)
                    .updateInterval(3)
                    .build("wither_storm_head"));

    public static final RegistryObject<EntityType<WitherStormTentacleEntity>> WITHER_STORM_TENTACLE =
            ENTITY_TYPES.register("wither_storm_tentacle", () -> EntityType.Builder
                    .of(WitherStormTentacleEntity::new, MobCategory.MONSTER)
                    .sized(6.0F, 6.0F)
                    .fireImmune()
                    .noSave()
                    .clientTrackingRange(16)
                    .updateInterval(3)
                    .build("wither_storm_tentacle"));

    public static final RegistryObject<EntityType<WitherStormTentacleDevourerEntity>>
            WITHER_STORM_TENTACLE_DEVOURER =
            ENTITY_TYPES.register("wither_storm_tentacle_devourer", () -> EntityType.Builder
                    .of(WitherStormTentacleDevourerEntity::new, MobCategory.MONSTER)
                    .sized(12.0F, 12.0F)
                    .fireImmune()
                    .noSave()
                    .clientTrackingRange(16)
                    .updateInterval(3)
                    .build("wither_storm_tentacle_devourer"));

    public static final RegistryObject<EntityType<CommandBlockWitherEntity>> COMMAND_BLOCK_WITHER =
            ENTITY_TYPES.register("command_block_wither", () -> EntityType.Builder
                    .of(CommandBlockWitherEntity::new, MobCategory.MONSTER)
                    .sized(1.0F, 3.3F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build("command_block_wither"));

    public static final RegistryObject<EntityType<WitherStormSkullEntity>> WITHER_STORM_SKULL =
            ENTITY_TYPES.register("wither_storm_skull", () -> EntityType.Builder
                    .<WitherStormSkullEntity>of(WitherStormSkullEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .fireImmune()
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build("wither_storm_skull"));

    private WitherStormEntities() {
    }
}
