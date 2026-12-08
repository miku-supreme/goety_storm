package cn.blockforge.generated.witherstorm;

import com.Polarice3.Goety.api.entities.IOwned;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;

public final class WitherStormAllies {

    private WitherStormAllies() {
    }

    public static boolean isServantOf(@Nullable LivingEntity owner, @Nullable Entity other) {
        if (owner == null || other == null || other == owner) {
            return false;
        }
        if (other instanceof IOwned owned) {
            return owned.getTrueOwner() == owner;
        }
        if (other instanceof OwnableEntity pet) {
            return pet.getOwner() == owner;
        }
        return false;
    }

    public static boolean isAllyOf(@Nullable LivingEntity owner, @Nullable Entity other) {
        if (owner == null || other == null) {
            return false;
        }
        if (other == owner || isServantOf(owner, other)) {
            return true;
        }
        return other.isAlliedTo(owner);
    }
}
