package cn.blockforge.generated.witherstorm;

import cn.blockforge.generated.goetysupreme.spell.SupremeSummonSpell;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.config.SpellConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.WandUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import net.minecraft.server.level.ServerPlayer;

public final class StormVanguardSpell extends SupremeSummonSpell {
    @Override
    public int defaultSoulCost() {
        return SpellConfig.VanguardCost.get();
    }

    @Override
    public int defaultCastDuration() {
        return SpellConfig.VanguardDuration.get();
    }

    @Override
    public int SummonDownDuration() {
        return SpellConfig.VanguardSummonDown.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return SpellConfig.VanguardCoolDown.get();
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.NETHER;
    }

    @Override
    public SoundEvent CastingSound() {
        return null;
    }

    @Override
    public SoundEvent loopSound(LivingEntity caster) {
        return ModSounds.VANGUARD_SPELL.get();
    }

    @Override
    public Predicate<LivingEntity> summonPredicate() {
        return living -> living instanceof StormVanguard || living.getPersistentData().getBoolean("StormFocusFallback");
    }

    @Override
    public int summonLimit() {
        return SpellConfig.VanguardLimit.get();
    }

    @Override
    public List<Enchantment> acceptedEnchantments() {
        List<Enchantment> enchantments = new ArrayList<>();
        enchantments.add(ModEnchantments.POTENCY.get());
        enchantments.add(ModEnchantments.DURATION.get());
        return enchantments;
    }

    @Override
    public void commonResultHit(ServerLevel level, LivingEntity caster) {
        for (int i = 0; i < level.getRandom().nextInt(35) + 10; ++i) {
            level.sendParticles(com.Polarice3.Goety.client.particles.ModParticleTypes.LICH.get(),
                    caster.getX(), caster.getEyeY(), caster.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        this.playSound(level, caster, ModSounds.VANGUARD_SUMMON.get());
    }

    @Override
    public void summon(ServerLevel level, LivingEntity caster, ItemStack wandStack, SpellStat stats) {
        int potency = stats.getPotency();
        int duration = stats.getDuration();
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getPotencyLevel(caster);
            duration += WandUtil.getLevels(ModEnchantments.DURATION.get(), caster) + 1;
        }
        var milestone=level.getServer().getAdvancements().getAdvancement(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID,"summon_command_block_wither"));
        boolean unlocked=caster instanceof ServerPlayer player && milestone!=null
                && player.getAdvancements().getOrStartProgress(milestone).isDone();
        int count=wandStack.is(ModItems.NETHER_STAFF.get()) || wandStack.is(ModItems.NECRO_STAFF.get())
                || wandStack.is(ModItems.NAMELESS_STAFF.get())?2:1;
        Direction direction = caster.getDirection();
        Vec3 base = caster.position();
        for (int i = 0; i < count; i++) {
            Summoned servant=unlocked?WitherStormEntities.STORM_VANGUARD.get().create(level)
                    :ModEntityType.VANGUARD_SERVANT.get().create(level);
            if (servant == null) {
                continue;
            }
            servant.setTrueOwner(caster);
            // 玩家召唤不写风暴直属部下标记；降级分支仅标记召回来源。
            if(!unlocked)servant.getPersistentData().putBoolean("StormFocusFallback",true);
            double spacing=1.0D;
            double offset = (i - (count - 1) / 2.0D) * spacing;
            Vec3 position = new Vec3(
                    base.x + 2.0D * direction.getStepX() + offset * direction.getStepZ(),
                    base.y,
                    base.z + 2.0D * direction.getStepZ() + offset * direction.getStepX());
            if (!level.noCollision(servant, servant.getBoundingBox().move(position))) {
                BlockPos safe = BlockFinder.SummonRadius(caster.blockPosition(), servant, level);
                position = Vec3.atCenterOf(safe);
            }
            servant.moveTo(position.x, position.y, position.z, caster.getYRot(), 0.0F);
            MobUtil.moveDownToGround(servant);
            servant.setPersistenceRequired();
            servant.setLimitedLife(MobUtil.getSummonLifespan(level) * duration);
            this.buffSummon(caster, servant, potency);
            servant.finalizeSpawn(level, level.getCurrentDifficultyAt(caster.blockPosition()),
                    MobSpawnType.MOB_SUMMONED, null, null);
            servant.setYHeadRot(caster.getYHeadRot());
            servant.setYRot(caster.getYRot());
            this.SummonSap(caster, servant);
            this.setTarget(caster, servant);
            if (level.addFreshEntity(servant)) {
                this.uponSummon(level, caster, wandStack, servant);
                this.summonAdvancement(caster, servant);
            }
        }
        this.SummonDown(caster);
        this.playSound(level, caster, ModSounds.VANGUARD_SUMMON.get());
    }
}
