package cn.blockforge.generated.witherstorm;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public final class StormControllerItem extends Item {
    public StormControllerItem(){super(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON));}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand hand){
        if(p instanceof ServerPlayer server) StormPanel.open(server,null,p.isShiftKeyDown());
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(hand),level.isClientSide);
    }
    @Override public InteractionResult interactLivingEntity(ItemStack stack,Player p,LivingEntity e,InteractionHand hand){
        if(!(e instanceof WitherStormPartEntity || e instanceof WitherStormEntity || e instanceof CommandBlockWitherEntity)) return InteractionResult.PASS;
        if(p instanceof ServerPlayer server){
            LivingEntity body=e instanceof WitherStormPartEntity part?part.getResidentWitherStorm():e;
            if(body!=null) StormPanel.open(server,body,false);
        }
        return InteractionResult.sidedSuccess(p.level().isClientSide);
    }
    @Override public void appendHoverText(ItemStack s,Level l,List<Component> lines,TooltipFlag f){
        for(String k:new String[]{"lore","use","shortcut","select"}) lines.add(Component.translatable("panel.goety_storm."+k).withStyle(k.equals("lore")?net.minecraft.ChatFormatting.LIGHT_PURPLE:net.minecraft.ChatFormatting.GRAY));
    }
}
