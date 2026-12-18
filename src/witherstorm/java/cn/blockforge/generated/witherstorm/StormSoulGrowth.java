package cn.blockforge.generated.witherstorm;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class StormSoulGrowth {

    public static final int SOUL_PER_GROWTH = 10;

    public static final int MAX_GROWTH_PER_SETTLE = 100;

    public static final int IDLE_SOUL_COST_PER_SECOND = 2;

    public static final int BUSY_SOUL_COST_PER_TWO_SECONDS = 1;

    private static final String KEY_OWNER_SOUL_POOL = "StormOwnerSoulPool";

    private StormSoulGrowth() {
    }

    public static int soulValue(LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        return Math.max(0, SEHelper.getSoulGiven(entity));
    }

    public static int growthFor(int soulAmount) {
        if (soulAmount <= 0) {
            return 0;
        }
        return WitherStormConfig.ENEMY_ENABLED.get() ? Math.min(WitherStormConfig.KILL_CAP.get(), soulAmount / WitherStormConfig.ENEMY_RATE.get()) : 0;
    }

    public static void grow(LivingEntity boss, int amount) {
        if (boss == null || amount <= 0) {
            return;
        }
        gain(boss, amount * WitherStormConfig.SOUL.get());
    }

    // 只缩放自然增长。指令、存档恢复和分裂扣减继续直调 grow(size)。
    static void gain(LivingEntity boss, double raw) {
        if (!(raw > 0) || boss.level().isClientSide) return;
        var data=boss.getPersistentData();
        double value=raw*WitherStormConfig.TOTAL.get()+data.getDouble("StormGrowthRemainder");
        if (!(value>0))return;
        long whole=(long)Math.min(Integer.MAX_VALUE,value);
        data.putDouble("StormGrowthRemainder",value-Math.floor(value));
        if(whole==0)return;
        if (boss instanceof CommandBlockWitherEntity command) command.grow((int)Math.min(Integer.MAX_VALUE,command.getSize()+whole));
        else if (boss instanceof WitherStormEntity storm) storm.grow((int)Math.min(Integer.MAX_VALUE,storm.getSize()+whole));
    }

    static void consumeBlock(LivingEntity boss){
        gain(boss,WitherStormConfig.BLOCK.get());
        boss.heal((boss instanceof CommandBlockWitherEntity?WitherStormConfig.COMMAND_BLOCK_HEAL:WitherStormConfig.BLOCK_HEAL).get().floatValue());
    }
    static void consumeStack(LivingEntity boss,int count){
        gain(boss,WitherStormConfig.STACK.get()+(double)count*WitherStormConfig.ITEM.get());
        boss.heal((float)(WitherStormConfig.STACK_HEAL.get()+count*WitherStormConfig.ITEM_HEAL.get()));
    }
    static void consumeMob(LivingEntity boss,LivingEntity victim){
        int h=(int)(victim.getBbHeight()*victim.getBbHeight()),w=(int)(victim.getBbWidth()*victim.getBbWidth());
        int hp=(int)victim.getMaxHealth();
        boolean early=boss instanceof CommandBlockWitherEntity;
        double amount=WitherStormConfig.BASE.get()+h*WitherStormConfig.HEIGHT.get()+w*WitherStormConfig.WIDTH.get()
                +(early?0:hp*WitherStormConfig.HEALTH.get());
        gain(boss,amount*WitherStormConfig.ENTITY.get());
        boss.heal((float)((1F+(early?victim.getMaxHealth():hp)+h+w)*WitherStormConfig.ENTITY_HEAL.get()));
    }

    public static void growFromKill(LivingEntity boss, LivingEntity victim) {
        int amount = growthFor(soulValue(victim));
        grow(boss, amount);
        if (boss != null && amount > 0) {
            boss.heal((float)(amount*WitherStormConfig.KILL_HEAL.get()));
        }
    }

    public static void tickOwnerSoulGrowth(LivingEntity boss, int tickCount, boolean hasTarget) {
        if(!WitherStormConfig.OWNER_ENABLED.get() || WitherStormConfig.TOTAL.get()==0 || WitherStormConfig.SOUL.get()==0)return;
        LivingEntity owner = boss instanceof IOwned owned ? owned.getTrueOwner() : null;
        if (!(owner instanceof Player player) || player.isSpectator()) {
            return;
        }
        int cost;
        if (hasTarget) {
            cost = tickCount % WitherStormConfig.BUSY_INTERVAL.get() == 0 ? WitherStormConfig.BUSY_COST.get() : 0;
        } else {
            cost = tickCount % WitherStormConfig.IDLE_INTERVAL.get() == 0 ? WitherStormConfig.IDLE_COST.get() : 0;
        }
        if (cost <= 0 || !SEHelper.getSoulsAmount(player, cost)) {
            return;
        }
        SEHelper.decreaseSouls(player, cost);
        CompoundTag data = boss.getPersistentData();
        long pool = (long)data.getInt(KEY_OWNER_SOUL_POOL) + cost;
        int rate=WitherStormConfig.OWNER_RATE.get();
        int growth = (int)Math.min(Integer.MAX_VALUE,pool / rate);
        if (growth > 0) {
            pool %= rate;
            grow(boss, growth);
        }
        data.putInt(KEY_OWNER_SOUL_POOL, (int)pool);
    }
}
