package cn.blockforge.generated.goetysupreme.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import cn.blockforge.generated.goetysupreme.GeneratedMod;

public class HeartlessBulwarkGuard extends AbstractBulwarkGuard implements Enemy {

    /** 无心盾卫的盾牌血量比普通盾卫多 2 点（用户 2026-12-08）。 */
    @Override
    public int getMaxShieldHealth() {
        return super.getMaxShieldHealth() + 2;
    }
    public HeartlessBulwarkGuard(EntityType<? extends HeartlessBulwarkGuard> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (source.getEntity() instanceof Creeper creeper && creeper.canDropMobsSkull()) {
            creeper.increaseDroppedSkulls();
            this.spawnAtLocation(Items.WITHER_SKELETON_SKULL);
        }
        // 用户口径：必定掉落 1 个无心令牌；每级抢夺增加 1 个上限和独立的 20% 额外掉落，
        // 即抢夺 I 为 1~2 个、抢夺 II 为 1~3 个，第二/第三个各自独立 20%。
        int count = 1;
        for (int i = 0; i < Math.max(0, looting); i++) {
            if (this.random.nextFloat() < 0.2F) {
                count++;
            }
        }
        for (int i = 0; i < count; i++) {
            this.spawnAtLocation(new ItemStack(GeneratedMod.HEARTLESS_TOKEN.get()));
        }
        int scrap = random.nextInt(2) + cn.blockforge.generated.goetysupreme.util.BossLootBonus.roll(random,looting,0);
        if (scrap>0) spawnAtLocation(new ItemStack(Items.NETHERITE_SCRAP,scrap));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType spawnType, SpawnGroupData spawnGroupData, CompoundTag tag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData, tag);
        this.setShield(true);
        this.setShieldHealth(getMaxShieldHealth());
        return data;
    }
}
