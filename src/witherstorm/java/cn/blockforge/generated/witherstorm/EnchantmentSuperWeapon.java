package cn.blockforge.generated.witherstorm;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public final class EnchantmentSuperWeapon extends Enchantment {

    public EnchantmentSuperWeapon() {
        super(Rarity.VERY_RARE, EnchantmentCategory.BREAKABLE,
                new EquipmentSlot[] {EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMinCost(int level) {
        return level * 50;
    }

    @Override
    public int getMaxCost(int level) {
        return this.getMinCost(level) + 50;
    }

    @Override
    public boolean isTreasureOnly() {
        return true;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }

    @Override
    public float getDamageBonus(int level, MobType creatureType) {
        return creatureType == WitherStormMobTypes.WITHER_STORM ? 25000.0F : 50.0F;
    }
}
