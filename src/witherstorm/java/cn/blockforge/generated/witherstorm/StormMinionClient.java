package cn.blockforge.generated.witherstorm;

import cn.blockforge.generated.goetysupreme.entity.WitherServant;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.WitherSkeletonServant;
import net.minecraft.client.Minecraft;

final class StormMinionClient {
    private StormMinionClient() {}
    static void accept(StormHorizon.MinionView view){
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        var entity=level.getEntity(view.id());
        if(entity==null || !entity.getUUID().equals(view.uuid()))return;
        if(entity instanceof StormVanguard){
            entity.getPersistentData().putString(StormMinions.KEY_MINION,StormMinions.VANGUARD);
            return;
        }
        if(view.skeleton()?!(entity instanceof WitherSkeletonServant):!(entity instanceof WitherServant))return;
        var tag=entity.getPersistentData();
        tag.putString(StormMinions.KEY_MINION,view.skeleton()?StormMinions.SKELETON:StormMinions.PLAIN_WITHER);
        if(view.skeleton() && tag.getBoolean(StormMinions.LARGE)!=view.large()){
            tag.putBoolean(StormMinions.LARGE,view.large());
            entity.refreshDimensions();
        }
    }
}
