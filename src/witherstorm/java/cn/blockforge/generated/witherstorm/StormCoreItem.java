package cn.blockforge.generated.witherstorm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public final class StormCoreItem extends Item {

    public StormCoreItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (level instanceof ServerLevel serverLevel) {
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            WitherStormEntity storm = WitherStormEntities.WITHER_STORM.get().create(serverLevel);
            if (storm == null) {
                return InteractionResult.PASS;
            }
            storm.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                    player == null ? 0.0F : player.getYRot(), 0.0F);
            storm.setGriefing(true);
            serverLevel.addFreshEntity(storm);
            serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 2, 0.6D, 0.4D, 0.6D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 40, 1.6D, 1.2D, 1.6D, 0.04D);
            level.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 6.0F, 0.5F);
            if (player == null || !player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
