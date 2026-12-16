package cn.blockforge.generated.witherstorm;

import com.Polarice3.Goety.api.entities.IOwned;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.registries.ForgeRegistries;

/** 玩家共享，旧存档缺少字段时也应用安全默认值。列表只保存注册名，不保存物品堆。 */
final class StormDiet {
    private static final String ROOT="goety_storm:diet";
    static final String[] KEYS={"eat","common","uncommon","rare","epic","enchanted","named","container","durable","tagged"};
    static final String ALLOW="allow",DENY="deny";
    static final int LIMIT=256;
    static CompoundTag child(CompoundTag tag,String key) {
        if(!tag.contains(key,10)) tag.put(key,new CompoundTag());
        return tag.getCompound(key);
    }
    static CompoundTag of(Player player) {
        return child(child(player.getPersistentData(),Player.PERSISTED_NBT_TAG),ROOT);
    }
    static boolean enabled(CompoundTag tag,int index) {
        return tag.contains(KEYS[index])?tag.getBoolean(KEYS[index]):index<2 || index>=5 && index<=8;
    }
    static boolean protectedItem(ItemStack stack) {
        return stack.isEmpty() || stack.is(WitherStormMod.CONTROLLER.get()) || stack.is(WitherStormMod.CARRIER.get())
                || stack.is(WitherStormMod.STORM_CORE.get());
    }
    static boolean containsItems(ItemStack stack) {
        CompoundTag data=stack.getTag();
        if(data!=null && (!data.getList("Items",10).isEmpty() || !data.getCompound("BlockEntityTag").getList("Items",10).isEmpty()
                || data.getCompound("BlockEntityTag").contains("LootTable") || data.contains("LootTable"))) return true;
        var handler=stack.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
        if(handler!=null) for(int i=0;i<handler.getSlots();i++) if(!handler.getStackInSlot(i).isEmpty()) return true;
        return false;
    }
    private static final CompoundTag DEFAULTS=new CompoundTag();
    static boolean accepts(IOwned boss,ItemStack stack) {
        LivingEntity owner=boss.getTrueOwner();
        if(owner==null && boss.getOwnerId()!=null) return false;
        CompoundTag rules=owner instanceof Player p?of(p):DEFAULTS;
        if(!enabled(rules,0) || protectedItem(stack)) return false;
        if(enabled(rules,5) && (stack.isEnchanted() || stack.is(net.minecraft.world.item.Items.ENCHANTED_BOOK))
                || enabled(rules,6) && stack.hasCustomHoverName()
                || enabled(rules,8) && stack.getMaxDamage()>0 || enabled(rules,9) && stack.hasTag()
                || enabled(rules,7) && containsItems(stack)) return false;
        var key=ForgeRegistries.ITEMS.getKey(stack.getItem());
        if(key==null) return false;
        String id=key.toString();
        if(rules.contains(DENY) && rules.getCompound(DENY).contains(id)) return false;
        if(rules.contains(ALLOW) && rules.getCompound(ALLOW).contains(id)) return true;
        Rarity rarity=stack.getRarity();
        return rarity==Rarity.COMMON?enabled(rules,1):rarity==Rarity.UNCOMMON?enabled(rules,2):
                rarity==Rarity.RARE?enabled(rules,3):rarity==Rarity.EPIC && enabled(rules,4);
    }
}
