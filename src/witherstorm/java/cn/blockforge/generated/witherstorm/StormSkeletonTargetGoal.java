package cn.blockforge.generated.witherstorm;

import com.Polarice3.Goety.common.entities.ai.SummonTargetGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

public final class StormSkeletonTargetGoal extends SummonTargetGoal {

    public static final double TARGET_RANGE = 64.0D;

    private static final double TARGET_VERTICAL_RANGE = 16.0D;

    private StormSkeletonTargetGoal(Mob mob) {
        super(mob);
    }

    public static void attach(Mob minion, LivingEntity summoner) {
        if (!(summoner instanceof WitherStormEntity)) {
            return;
        }
        boolean already = minion.targetSelector.getAvailableGoals().stream()
                .anyMatch(wrapped -> wrapped.getGoal() instanceof StormSkeletonTargetGoal);
        if (already) {
            return;
        }
        minion.targetSelector.removeAllGoals(goal -> goal instanceof SummonTargetGoal);
        minion.targetSelector.addGoal(1, new StormSkeletonTargetGoal(minion));
    }

    @Override
    protected double getFollowDistance() {
        return TARGET_RANGE;
    }

    @Override
    protected AABB getTargetSearchArea(double range) {
        return this.mob.getBoundingBox()
                .inflate(TARGET_RANGE, TARGET_VERTICAL_RANGE, TARGET_RANGE);
    }
}
