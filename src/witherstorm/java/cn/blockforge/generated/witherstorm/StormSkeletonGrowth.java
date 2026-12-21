package cn.blockforge.generated.witherstorm;

import java.util.UUID;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/** 固定标识只替换本模组的成长项，不改装备、力量或其他模组的属性修正。 */
final class StormSkeletonGrowth {
    private static final UUID ATTACK=UUID.fromString("935aa2ae-e4d7-4b58-8467-92f7fb19db60");
    private static final UUID SPEED=UUID.fromString("12c24198-6438-484c-a932-f29fe138b48d");
    // 复用上游充能 I 的唯一标识，ChargeEffect 按该标识判断是否已经生效。
    private static final UUID CHARGED_I=UUID.fromString("d4818bbc-54ed-4ecf-95a3-a15fbf71b31d");
    private static final UUID HEALTH=UUID.fromString("e42568c7-fe5a-43f4-86a9-01e9b9216e64");
    private static final UUID ARMOR=UUID.fromString("781c0dfa-6a0a-4e02-b43b-41130bec723d");
    private StormSkeletonGrowth() {}

    static void apply(int level,AttributeInstance attack,AttributeInstance speed,AttributeInstance health){
        modify(attack,ATTACK,level/2,AttributeModifier.Operation.ADDITION);
        speed(speed,level>=3,false);
        if(health!=null)modify(health,HEALTH,level>=4?30-health.getBaseValue():0,AttributeModifier.Operation.ADDITION);
    }

    static void vanguardHealth(AttributeInstance health,int level){
        modify(health,HEALTH,level>=4?10:0,AttributeModifier.Operation.ADDITION);
    }

    static void armor(AttributeInstance attr,boolean unlocked){
        modify(attr,ARMOR,unlocked?4:0,AttributeModifier.Operation.ADDITION);
    }

    static void speed(AttributeInstance attr,boolean grown,boolean charged){
        if(attr==null)return;
        // 两项都按基础值计算，不能把成长项反算成 13.636% 再依赖另一端凑回 25%。
        // 将总加成放在同一个成长项中；部分属性面板会隐藏药水条目。
        // 用同 UUID 的零值临时标记避免 Goety 再乘一次，充能攻击及高阶充能不变。
        var charge=attr.getModifier(CHARGED_I);
        if(grown && charged){
            if(charge==null || charge.getAmount()!=0){
                if(charge!=null)attr.removeModifier(CHARGED_I);
                attr.addTransientModifier(new AttributeModifier(CHARGED_I,"Charged Speed I",0,AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }else if(charge!=null && charge.getAmount()==0)attr.removeModifier(CHARGED_I);
        modify(attr,SPEED,grown?(charged?0.15+0.10:0.15):0,AttributeModifier.Operation.MULTIPLY_BASE);
    }

    private static void modify(AttributeInstance attr,UUID id,double amount,AttributeModifier.Operation op){
        if(attr==null)return;
        var old=attr.getModifier(id);
        if(old!=null && old.getAmount()==amount && old.getOperation()==op)return;
        if(old!=null)attr.removeModifier(id);
        if(amount!=0)attr.addPermanentModifier(new AttributeModifier(id,"goety_storm.growth",amount,op));
    }
}
