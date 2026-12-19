package cn.blockforge.generated.witherstorm;

import java.util.UUID;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/** 固定标识只替换本模组的成长项，不改装备、力量或其他模组的属性修正。 */
final class StormSkeletonGrowth {
    private static final UUID ATTACK=UUID.fromString("935aa2ae-e4d7-4b58-8467-92f7fb19db60");
    private static final UUID SPEED=UUID.fromString("12c24198-6438-484c-a932-f29fe138b48d");
    private static final UUID HEALTH=UUID.fromString("e42568c7-fe5a-43f4-86a9-01e9b9216e64");
    private StormSkeletonGrowth() {}

    static void apply(int level,AttributeInstance attack,AttributeInstance speed,AttributeInstance health){
        modify(attack,ATTACK,level/2,AttributeModifier.Operation.ADDITION);
        modify(speed,SPEED,level>=3?0.15:0,AttributeModifier.Operation.MULTIPLY_TOTAL);
        if(health!=null)modify(health,HEALTH,level>=4?30-health.getBaseValue():0,AttributeModifier.Operation.ADDITION);
    }

    private static void modify(AttributeInstance attr,UUID id,double amount,AttributeModifier.Operation op){
        if(attr==null)return;
        var old=attr.getModifier(id);
        if(old!=null && old.getAmount()==amount && old.getOperation()==op)return;
        if(old!=null)attr.removeModifier(id);
        if(amount!=0)attr.addPermanentModifier(new AttributeModifier(id,"goety_storm.growth",amount,op));
    }
}
