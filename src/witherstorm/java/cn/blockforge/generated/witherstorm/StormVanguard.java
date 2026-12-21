package cn.blockforge.generated.witherstorm;

import cn.blockforge.generated.goetysupreme.entity.AbstractBulwarkGuard;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.item.AxeItem;
import net.minecraft.sounds.SoundEvents;
import cn.blockforge.generated.goetysupreme.util.MagicDamage;

/** 风暴先锋：沿用盾卫仆从战斗、修盾、归属与同步逻辑，使用独立的旧版骨架。 */
public final class StormVanguard extends AbstractBulwarkGuard {
    private long nextBlock;
    public StormVanguard(EntityType<? extends StormVanguard> type, Level level) {
        super(type, level);setShieldHealth(getMaxShieldHealth());
    }
    public static AttributeSupplier.Builder createAttributes(){
        return AbstractBulwarkGuard.createAttributes().add(Attributes.MAX_HEALTH,50)
                .add(Attributes.ATTACK_DAMAGE,16).add(Attributes.ARMOR,15).add(Attributes.ARMOR_TOUGHNESS,7);
    }
    @Override public int getMaxShieldHealth(){return 3;}
    // 直接继承共享战斗层，以免被普通盾卫聚晶计数、召回或触发其专属进度。
    @Override protected net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand){
        var stack=player.getItemInHand(hand);
        if(player==getTrueOwner() && !hasShield() && getTarget()==null && hurtTime<=0 && isShieldRepair(stack))
            return repairShield(player,stack);
        return super.mobInteract(player,hand);
    }
    @Override public SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty,MobSpawnType type,SpawnGroupData data,CompoundTag tag){
        var result=super.finalizeSpawn(level,difficulty,type,data,tag);
        setShieldHealth(getMaxShieldHealth());return result;
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);tag.putLong("StormGuardUntil",nextBlock);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);nextBlock=tag.getLong("StormGuardUntil");
        if(!tag.contains("StormGuardUntil")){
            float hp=getHealth();
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(50);
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(16);
            getAttribute(Attributes.ARMOR).setBaseValue(15);
            getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(7);
            setHealth(hp);
        }
    }
    @Override public boolean hurt(DamageSource source,float amount){
        if(source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || MagicDamage.isMagic(source)
                || source.is(DamageTypeTags.IS_FIRE))return super.hurt(source,amount);
        if(level().getGameTime()<nextBlock)return false;
        if(!hasShield())return super.hurt(source,amount);
        if(level().isClientSide || !isAlive() || !(amount>0) || isInvulnerableTo(source))return false;
        Entity attacker=source.getEntity();
        if(attacker!=null && (attacker==getTrueOwner() || isAlliedTo(attacker) || attacker.isAlliedTo(this)))return false;
        boolean axe=attacker instanceof LivingEntity living && source.getDirectEntity()==attacker
                && (living.getMainHandItem().getItem() instanceof AxeItem || living.getOffhandItem().getItem() instanceof AxeItem);
        // 与 Goety 壁垒相同的 10 刻保护；不按伤害量追加扣层，破盾一击也完整吸收。
        nextBlock=level().getGameTime()+10;
        int remaining=getShieldHealth()-(axe?2:1);
        if(remaining<=0)breakShieldNow();
        else {setShieldHealth(remaining);playSound(SoundEvents.SHIELD_BLOCK,1F,1F);}
        if(attacker instanceof LivingEntity living && canAttack(living))setLastHurtByMob(living);
        return false;
    }
}
