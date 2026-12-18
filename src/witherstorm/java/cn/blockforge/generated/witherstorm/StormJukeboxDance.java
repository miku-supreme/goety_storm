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
        if (entity.level().isClientSide) {
            if(dancer.getJukeboxToDanceTo()==null)return;
            entity.setYBodyRot(entity.getYHeadRot());
            entity.setYRot(entity.getYHeadRot());
            if (WitherStormConfig.NOTES.get() && entity.tickCount % 10 == 0) {
                entity.level().addParticle(ParticleTypes.NOTE,
                        entity.getX(), entity.getY() + entity.getBbHeight(), entity.getZ(),
                        entity.getRandom().nextDouble(), entity.getRandom().nextDouble(),
                        entity.getRandom().nextDouble());
            }
            return;
        }

        if(!WitherStormConfig.DANCE.get() || entity instanceof CommandBlockWitherEntity && !WitherStormConfig.COMMAND_DANCE.get()
                || hasAttackTarget(entity) || entity instanceof WitherStormPartEntity part && part.getResidentWitherStorm()!=null && hasAttackTarget(part.getResidentWitherStorm())) {
            dancer.setJukeboxToDanceTo(null);return;
        }
        BlockPos jukebox = dancer.getJukeboxToDanceTo();
        if (jukebox == null) {
            if (!hasAttackTarget(entity) && entity.tickCount % 20 == 0) {
                scanForJukebox(entity, dancer);
            }
            return;
        }

        if(!entity.level().hasChunkAt(jukebox)){dancer.setJukeboxToDanceTo(null);return;}
        BlockState state = entity.level().getBlockState(jukebox);
        if (!state.is(Blocks.JUKEBOX) || !state.getValue(JukeboxBlock.HAS_RECORD)
                || entity.distanceToSqr(Vec3.atCenterOf(jukebox)) > Math.pow(WitherStormConfig.DISTANCE.get(),2) || !playing(entity,jukebox)) {
            dancer.setJukeboxToDanceTo(null);
        }
    }

    private static boolean playing(Mob mob,BlockPos pos){
        return mob.level().getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.JukeboxBlockEntity box && box.isRecordPlaying();
    }
    private static boolean hasAttackTarget(Mob entity) {
        LivingEntity target = entity.getTarget();
        return target != null && !entity.isAlliedTo(target);
    }

    private static void scanForJukebox(Mob entity, Dancer dancer) {
        int originX = Mth.floor(entity.getX());
        int originY = Mth.floor(entity.getY());
        int originZ = Mth.floor(entity.getZ());
        int horizontal = WitherStormConfig.SEARCH.get() + (int) entity.getBbWidth();
        int vertical = WitherStormConfig.SEARCH.get() + (int) entity.getBbHeight();
        // 只检查已加载区块中的方块实体，避免大半径时逐方块扫描或强制加载。
        if(!(entity.level() instanceof net.minecraft.server.level.ServerLevel level))return;
        double limit=WitherStormConfig.DISTANCE.get();
        for(int x=(originX-horizontal)>>4;x<=(originX+horizontal)>>4;x++){
            for(int z=(originZ-horizontal)>>4;z<=(originZ+horizontal)>>4;z++){
                var chunk=level.getChunkSource().getChunkNow(x,z);
                if(chunk==null)continue;
                for(var block:chunk.getBlockEntities().values()){
                    if(!(block instanceof net.minecraft.world.level.block.entity.JukeboxBlockEntity box) || !box.isRecordPlaying())continue;
                    var pos=box.getBlockPos();
                    if(Math.abs(pos.getX()-originX)<=horizontal && Math.abs(pos.getZ()-originZ)<=horizontal
                            && Math.abs(pos.getY()-originY)<=vertical && entity.distanceToSqr(Vec3.atCenterOf(pos))<=limit*limit){
                        dancer.setJukeboxToDanceTo(pos);return;
                    }
                }
            }
        }
    }
}
