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
        return Math.min(MAX_GROWTH_PER_SETTLE, soulAmount / SOUL_PER_GROWTH);
    }

    public static void grow(LivingEntity boss, int amount) {
        if (boss == null || amount <= 0) {
            return;
        }
        if (boss instanceof CommandBlockWitherEntity commandBlockWither) {
            commandBlockWither.grow(commandBlockWither.getSize() + amount);
        } else if (boss instanceof WitherStormEntity storm) {
            storm.grow(storm.getSize() + amount);
        }
    }

    public static void growFromKill(LivingEntity boss, LivingEntity victim) {
        int amount = growthFor(soulValue(victim));
        grow(boss, amount);
        if (boss != null && amount > 0) {
            boss.heal(amount);
        }
    }

    public static void tickOwnerSoulGrowth(LivingEntity boss, int tickCount, boolean hasTarget) {
        LivingEntity owner = boss instanceof IOwned owned ? owned.getTrueOwner() : null;
        if (!(owner instanceof Player player) || player.isSpectator()) {
            return;
        }
        int cost;
        if (hasTarget) {
            cost = tickCount % 40 == 0 ? BUSY_SOUL_COST_PER_TWO_SECONDS : 0;
        } else {
            cost = tickCount % 20 == 0 ? IDLE_SOUL_COST_PER_SECOND : 0;
        }
        if (cost <= 0 || !SEHelper.getSoulsAmount(player, cost)) {
            return;
        }
        SEHelper.decreaseSouls(player, cost);
        CompoundTag data = boss.getPersistentData();
        int pool = data.getInt(KEY_OWNER_SOUL_POOL) + cost;
        int growth = pool / SOUL_PER_GROWTH;
        if (growth > 0) {
            pool -= growth * SOUL_PER_GROWTH;
            grow(boss, growth);
        }
        data.putInt(KEY_OWNER_SOUL_POOL, pool);
    }
}
