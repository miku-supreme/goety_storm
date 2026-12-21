package cn.blockforge.generated.witherstorm;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

@Mod(WitherStormMod.MOD_ID)
public final class WitherStormMod {

    public static final String MOD_ID = "goety_storm";

    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final RegistryObject<Block> FAKE_COMMAND_BLOCK = BLOCKS.register(
            "fake_command_block", () -> new FakeCommandBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .requiresCorrectToolForDrops()
                    .strength(3.5F, 1200.0F)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Item> FAKE_COMMAND_BLOCK_ITEM = ITEMS.register(
            "fake_command_block", () -> new BlockItem(FAKE_COMMAND_BLOCK.get(),
                    new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> STORM_EMBLEM = ITEMS.register("storm_emblem", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CONTROLLER = ITEMS.register("storm_controller", StormControllerItem::new);
    public static final RegistryObject<Item> VANGUARD_FOCUS = ITEMS.register("storm_vanguard_focus",
            () -> new com.Polarice3.Goety.common.items.magic.MagicFocus(new StormVanguardSpell()));

    public static final RegistryObject<Item> WITHER_STORM_SPAWN_EGG = ITEMS.register(
            "wither_storm_spawn_egg", WitherStormSpawnEgg::new);

    public static final RegistryObject<Item> COMMAND_BLOCK_WITHER_SPAWN_EGG = ITEMS.register(
            "command_block_wither_spawn_egg", CommandBlockWitherSpawnEgg::new);

    public static final RegistryObject<Item> CARRIER = ITEMS.register("carrier", CarrierItem::new);

    public static final RegistryObject<Item> MUSIC_DISC_WITHER_STORM_THEME = ITEMS.register(
            "music_disc_wither_storm_theme",
            () -> new cn.blockforge.generated.goetysupreme.item.MusicDiscItem(15, WitherStormSounds.WITHER_STORM_THEME,
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 49 * 20));

    public static final RegistryObject<CreativeModeTab> STORM_TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MOD_ID + ".main"))
                    .icon(() -> new ItemStack(STORM_EMBLEM.get()))
                    .displayItems((params, output) -> {
                        output.accept(COMMAND_BLOCK_WITHER_SPAWN_EGG.get());
                        output.accept(WITHER_STORM_SPAWN_EGG.get());
                        output.accept(MUSIC_DISC_WITHER_STORM_THEME.get());
                        output.accept(CONTROLLER.get());
                        output.accept(VANGUARD_FOCUS.get());
                        output.accept(CARRIER.get());
                        output.accept(FAKE_COMMAND_BLOCK_ITEM.get());
                        ItemStack superWeaponBook = EnchantedBookItem.createForEnchantment(
                                new EnchantmentInstance(WitherStormEnchantments.SUPER_WEAPON.get(), 1));
                        output.accept(superWeaponBook);
                    })
                    .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
                    .build());

    public WitherStormMod() {
        StormHorizon.register();
        StormPanel.register();
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, StormVisualConfig.SPEC,
                "goety_storm/visuals.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, WitherStormConfig.SPEC,
                "goety_storm/common.toml");
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        WitherStormEntities.ENTITY_TYPES.register(bus);
        WitherStormSounds.SOUNDS.register(bus);
        WitherStormEnchantments.ENCHANTMENTS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        LOGGER.info("[{}] Wither Storm initialized. Dependency {} loaded: {}",
                MOD_ID, GeneratedMod.MOD_ID, ModList.get().isLoaded(GeneratedMod.MOD_ID));
    }
}
