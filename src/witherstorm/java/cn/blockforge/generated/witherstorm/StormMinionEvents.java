package cn.blockforge.generated.witherstorm;

import cn.blockforge.generated.goetysupreme.entity.ServantWitherSkull;
import cn.blockforge.generated.goetysupreme.entity.WitherServant;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.WitherSkeletonServant;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WitherStormMod.MOD_ID)
public final class StormMinionEvents {
    // 属性注册早于公共配置加载；加入世界时只处理原始值或上次由我们设定的值。
    @SubscribeEvent
    public static void configuredAttack(net.minecraftforge.event.entity.EntityJoinLevelEvent event){
        if(event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity mob))return;
        double base,desired;
        if(mob instanceof CommandBlockWitherEntity){base=22.5;desired=WitherStormConfig.COMMAND_ATTACK.get();}
        else if(mob instanceof WitherStormEntity){base=100;desired=WitherStormConfig.STORM_ATTACK.get();}
        else if(mob instanceof WitherStormHeadEntity){base=50;desired=WitherStormConfig.HEAD_ATTACK.get();}
        else if(mob instanceof WitherStormTentacleDevourerEntity){base=150;desired=WitherStormConfig.MAW_ATTACK.get();}
        else if(mob instanceof WitherStormTentacleEntity){base=75;desired=WitherStormConfig.ARM_ATTACK.get();}
        else return;
        var attr=mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if(attr==null)return;
        var data=mob.getPersistentData();String key="goety_storm:configured_attack";
        if(attr.getBaseValue()!=base && (!data.contains(key) || data.getDouble(key)!=attr.getBaseValue()))return;
        attr.setBaseValue(desired);data.putDouble(key,desired);
    }

    private StormMinionEvents() {
    }

    @SubscribeEvent
    public static void vanguardResistance(net.minecraftforge.event.entity.living.LivingDamageEvent event){
        if(event.getEntity() instanceof StormVanguard guard && !guard.level().isClientSide){
            float reduction=guard.blackIronReduction(event.getSource());
            if(reduction>0F)event.setAmount(Math.max(0F,event.getAmount()-event.getAmount()*reduction));
        }
    }

    @SubscribeEvent public static void size(net.minecraftforge.event.entity.EntityEvent.Size event){
        if(!(event.getEntity() instanceof WitherSkeletonServant skeleton))return;
        var tag=skeleton.getPersistentData();
        if(!tag.getBoolean(StormMinions.LARGE) || !StormMinions.SKELETON.equals(tag.getString(StormMinions.KEY_MINION)))return;
        var size=event.getNewSize();
        event.setNewSize(net.minecraft.world.entity.EntityDimensions.scalable(size.width*1.2F,size.height*1.2F),false);
        event.setNewEyeHeight(event.getNewEyeHeight()*1.2F);
    }

    @SubscribeEvent public static void restore(net.minecraftforge.event.entity.EntityJoinLevelEvent event){
        if(!event.getLevel().isClientSide() && event.getEntity() instanceof WitherSkeletonServant skeleton
                && skeleton.getPersistentData().getBoolean(StormMinions.LARGE))skeleton.refreshDimensions();
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }
        if (entity instanceof WitherServant witherServant
                && witherServant.getTrueOwner() instanceof WitherStormEntity) {
            StormMinions.enforcePlainWitherLifespan(witherServant);
        }
        CompoundTag data = entity.getPersistentData();
        if (!data.contains(StormMinions.KEY_MINION)) {
            return;
        }
        if (entity instanceof WitherSkeletonServant skeleton) {
            StormMinions.refreshGrowth(skeleton);
            StormSkeletonFollowGoal.attach(skeleton, skeleton.getTrueOwner());
            StormSkeletonTargetGoal.attach(skeleton, skeleton.getTrueOwner());
        } else if(entity instanceof StormVanguard guard){
            StormMinions.refreshVanguard(guard);
            StormSkeletonFollowGoal.attach(guard,guard.getTrueOwner());
            StormSkeletonTargetGoal.attach(guard,guard.getTrueOwner());
        }
        int life = data.getInt(StormMinions.KEY_LIFE);
        if (life <= 0) {
            return;
        }
        int age = data.getInt(StormMinions.KEY_AGE) + 1;
        data.putInt(StormMinions.KEY_AGE, age);
        if (age >= life) {
            entity.kill();
        }
    }

    // 在 Goety 普通优先级的充能事件之后核对，兼容原有46版存档。
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void chargeSpeed(LivingEvent.LivingTickEvent event){
        if(event.getEntity() instanceof WitherSkeletonServant skeleton && !skeleton.level().isClientSide)
            StormMinions.syncSpeed(skeleton);
        else if(event.getEntity() instanceof StormVanguard guard && !guard.level().isClientSide)
            StormMinions.syncSpeed(guard);
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) {
            return;
        }
        Entity killerEntity = event.getSource().getEntity();

        LivingEntity stormBoss = resolveStormBoss(killerEntity);
        if (stormBoss != null) {
            StormSoulGrowth.growFromKill(stormBoss, victim);
        }

        if (killerEntity instanceof LivingEntity killer
                && StormMinions.isStormMinion(killer)
                && killer instanceof IOwned owned && owned.getTrueOwner() != null) {
            int half = StormSoulGrowth.soulValue(victim) / 2;
            StormSoulGrowth.grow(owned.getTrueOwner(), StormSoulGrowth.growthFor(half));
            CompoundTag killerData = killer.getPersistentData();
            killerData.putInt(StormMinions.KEY_SOUL,
                    killerData.getInt(StormMinions.KEY_SOUL) + half);
        }

        if (StormMinions.isStormMinion(victim)
                && victim instanceof IOwned owned && owned.getTrueOwner() != null) {
            int pool = victim.getPersistentData().getInt(StormMinions.KEY_SOUL);
            StormSoulGrowth.grow(owned.getTrueOwner(), StormSoulGrowth.growthFor(pool));
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (StormMinions.isPlainWitherServant(event.getEntity())) {
            event.getDrops().clear();
        }
    }

    private static LivingEntity resolveStormBoss(Entity killer) {
        if (killer instanceof CommandBlockWitherEntity || killer instanceof WitherStormEntity) {
            return (LivingEntity) killer;
        }
        if (killer instanceof WitherStormPartEntity part) {
            return part.getResidentWitherStorm();
        }
        if (killer instanceof WitherStormSkullEntity skull) {
            return resolveStormBoss(skull.getOwner());
        }
        if (killer instanceof ServantWitherSkull skull) {
            return resolveStormBoss(skull.getOwner());
        }
        return null;
    }
}
