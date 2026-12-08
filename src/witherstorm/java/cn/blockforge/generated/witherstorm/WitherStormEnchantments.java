package cn.blockforge.generated.witherstorm;

import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class WitherStormEnchantments {

    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, WitherStormMod.MOD_ID);

    public static final RegistryObject<Enchantment> SUPER_WEAPON =
            ENCHANTMENTS.register("superweapon", EnchantmentSuperWeapon::new);

    private WitherStormEnchantments() {
    }
}
