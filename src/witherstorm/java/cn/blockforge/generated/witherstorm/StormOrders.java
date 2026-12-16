package cn.blockforge.generated.witherstorm;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** 持久开关使用 ForgeData；召回、登乘只在本次放出期间存在。 */
final class StormOrders {
    static final String KEY="goety_storm:orders";
    static final int FOLLOW=0, HOLD=1, CALL=2, BOARD=3;
    static final String[] FLAGS={"soul","skeleton","wither","fission","grief","active"};
    private final Summoned mob;
    private int temporary;
    private Float dockYaw;
    StormOrders(Summoned mob){this.mob=mob;}
    static StormOrders of(Summoned mob){return mob instanceof WitherStormEntity s?s.orders:((CommandBlockWitherEntity)mob).orders;}
    boolean split(){return mob instanceof WitherStormEntity s && s.doesntContainACommandBlock();}
    boolean supports(int flag){
        return switch(flag){case 0,4 -> !split(); case 1,5 -> true;case 2,3 -> mob instanceof WitherStormEntity && !split();default -> false;};
    }
    boolean enabled(int flag){
        if(!supports(flag)) return false;
        if(flag==4 && mob instanceof WitherStormEntity s) return s.isGriefing();
        var tag=mob.getPersistentData();
        return !tag.contains(KEY) || !tag.getCompound(KEY).getBoolean(FLAGS[flag]);
    }
    void enabled(int flag,boolean value){
        if(!supports(flag)) return;
        if(flag==4 && mob instanceof WitherStormEntity s) s.setGriefing(value);
        else StormDiet.child(mob.getPersistentData(),KEY).putBoolean(FLAGS[flag],!value);
        if(flag==5 && !value) clear();
    }
    void clear(){
        mob.setTarget(null);mob.setLastHurtByMob(null);
        if(mob instanceof WitherStormEntity s) s.clearPartTargets();
        else ((CommandBlockWitherEntity)mob).clearSideTargets();
    }
    int mode(){return temporary!=0?temporary:mob.getPersistentData().contains(KEY) && mob.getPersistentData().getCompound(KEY).getBoolean("hold")?HOLD:FOLLOW;}
    void order(int next){
        if(next==BOARD && !(mob instanceof WitherStormEntity)) return;
        if(next==FOLLOW || next==HOLD) StormDiet.child(mob.getPersistentData(),KEY).putBoolean("hold",next==HOLD);
        temporary=next==CALL || next==BOARD?next:0;
        if(next==CALL) StormDiet.child(mob.getPersistentData(),KEY).putBoolean("hold",false);
        dockYaw=null;
        mob.getNavigation().stop();
        if(next==FOLLOW || next==CALL) {mob.setCommandPos(null,true);mob.setCommandTick(0);mob.setFollowing();}
        if(next==HOLD) mob.setDeltaMovement(Vec3.ZERO);
        if(mob.getMoveControl() instanceof WitherStormEntity.StormMoveControl ctrl) ctrl.resetWaypoint();
        if(next==BOARD && mob instanceof WitherStormEntity s && s.getCenterHead()!=null) s.getCenterHead().setTarget(null);
    }
    void endBoard(){temporary=0;dockYaw=null;}
    boolean manual(){return mode()!=FOLLOW && !(mob instanceof WitherStormEntity s && s.getCenterHead()!=null && s.getCenterHead().getRider()!=null);}
    boolean steer(){
        if(!manual()) return false;
        LivingEntity owner=mob.getTrueOwner();
        if(temporary!=0 && (owner==null || !owner.isAlive() || owner.level()!=mob.level())){endBoard();return false;}
        if(mode()==HOLD){mob.setDeltaMovement(Vec3.ZERO);return true;}
        Vec3 goal;
        if(mode()==BOARD){
            if(dockYaw==null) dockYaw=owner.getYRot()+180;
            float yaw=Mth.approachDegrees(mob.getYHeadRot(),dockYaw,3);
            mob.setYHeadRot(yaw);mob.setYBodyRot(yaw);mob.setYRot(yaw);
            double offset=7*(split()?WitherStormEntity.SPLIT_SCALE:1);
            var head=((WitherStormEntity)mob).getCenterHead();
            double front=(head==null?4.5:head.getBbWidth()/2)+owner.getBbWidth();
            goal=owner.position().subtract(Vec3.directionFromRotation(0,dockYaw).scale(offset+front)).add(0,owner.getEyeHeight(),0);
        }else goal=owner.position().add(0,Math.min(200-owner.getY(),split()?20:40),0);
        if(mob instanceof WitherStormEntity) goal=new Vec3(goal.x,Mth.clamp(goal.y,0,200),goal.z);
        Vec3 delta=goal.subtract(mob.position());
        if(delta.lengthSqr()<1){mob.setDeltaMovement(delta);if(temporary==CALL) endBoard();return true;}
        mob.setDeltaMovement(delta.scale(1/Math.max(1,delta.length())));
        return true;
    }
    void inherit(StormOrders from){
        for(int i=0;i<FLAGS.length;i++) if(from.supports(i)&&supports(i)) enabled(i,from.enabled(i));
        if(from.mode()==HOLD) order(HOLD);
    }
}
