package cn.blockforge.generated.witherstorm;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class StormJukeboxDance {

    private StormJukeboxDance() {
    }

    public interface Dancer {
        @Nullable
        BlockPos getJukeboxToDanceTo();

        void setJukeboxToDanceTo(@Nullable BlockPos pos);
    }

    public static void tick(Mob entity, Dancer dancer) {
        BlockPos jukebox = dancer.getJukeboxToDanceTo();
        if (jukebox == null) {
            if (!hasAttackTarget(entity) && entity.tickCount % 20 == 0) {
                scanForJukebox(entity, dancer);
            }
            return;
        }

        if (entity.level().isClientSide) {
            entity.setYBodyRot(entity.getYHeadRot());
            entity.setYRot(entity.getYHeadRot());
            if (entity.tickCount % 10 == 0) {
                entity.level().addParticle(ParticleTypes.NOTE,
                        entity.getX(), entity.getY() + entity.getBbHeight(), entity.getZ(),
                        entity.getRandom().nextDouble(), entity.getRandom().nextDouble(),
                        entity.getRandom().nextDouble());
            }
        }

        BlockState state = entity.level().getBlockState(jukebox);
        if (!state.is(Blocks.JUKEBOX) || !state.getValue(JukeboxBlock.HAS_RECORD)
                || entity.distanceToSqr(Vec3.atCenterOf(jukebox)) > 10000.0D) {
            dancer.setJukeboxToDanceTo(null);
        }
    }

    private static boolean hasAttackTarget(Mob entity) {
        LivingEntity target = entity.getTarget();
        return target != null && !entity.isAlliedTo(target);
    }

    private static void scanForJukebox(Mob entity, Dancer dancer) {
        int originX = Mth.floor(entity.getX());
        int originY = Mth.floor(entity.getY());
        int originZ = Mth.floor(entity.getZ());
        int horizontal = 8 + (int) entity.getBbWidth();
        int vertical = 8 + (int) entity.getBbHeight();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -horizontal; dx <= horizontal; dx++) {
            for (int dz = -horizontal; dz <= horizontal; dz++) {
                for (int dy = -vertical; dy <= vertical; dy++) {
                    cursor.set(originX + dx, originY + dy, originZ + dz);
                    if (!entity.level().hasChunkAt(cursor)) {
                        continue;
                    }
                    BlockState state = entity.level().getBlockState(cursor);
                    if (state.is(Blocks.JUKEBOX) && state.getValue(JukeboxBlock.HAS_RECORD)) {
                        dancer.setJukeboxToDanceTo(cursor.immutable());
                    }
                }
            }
        }
    }
}
