package cn.blockforge.generated.goetysupreme.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class HeartlessBulwarkGuardServant extends AbstractBulwarkGuard {
    public HeartlessBulwarkGuardServant(EntityType<? extends HeartlessBulwarkGuardServant> type, Level level) {
        super(type, level);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (player == this.getTrueOwner() && !this.hasShield() && this.getTarget() == null
                && this.hurtTime <= 0 && this.isShieldRepair(stack)) {
            return this.repairShield(player, stack);
        }
        return super.mobInteract(player, hand);
    }
}
