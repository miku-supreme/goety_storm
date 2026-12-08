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

    private StormMinionEvents() {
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
            StormSkeletonFollowGoal.attach(skeleton, skeleton.getTrueOwner());
            StormSkeletonTargetGoal.attach(skeleton, skeleton.getTrueOwner());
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
