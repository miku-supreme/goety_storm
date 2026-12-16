package cn.blockforge.generated.witherstorm;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** 主人协助与普通搜索使用不同的优先级；只有主动搜索走 Goety 中立筛选。 */
final class StormPartTarget extends Goal {
    private final WitherStormPartEntity part;
    private final boolean assist;
    private int defended, helped;
    private LivingEntity chosen;

    StormPartTarget(WitherStormPartEntity part,boolean assist) {
        this.part=part;
        this.assist=assist;
        setFlags(EnumSet.of(Flag.TARGET));
    }
    private boolean available() {
        return part.hasLivingResident() && !part.isInvisible()
                && !(part instanceof WitherStormHeadEntity h && h.getRider()!=null);
    }
    private boolean visible(LivingEntity e) {
        // 原版 hasLineOfSight 在 128 格处直接拒绝，触手跟踪属性为 256。
        Vec3 from=part.getEyePosition(), delta=e.getEyePosition().subtract(from);
        double length=delta.length();
        return length<.001 || StormBeamVolume.clip(part,from,delta.scale(1/length),length)>=length-1e-5;
    }
    private boolean select(LivingEntity e,double range) {
        if(e==null || e.isInvisible() || !inRange(part.distanceToSqr(e),range,e.isShiftKeyDown())
                || !part.eligible(e,!assist) || !visible(e)) return false;
        chosen=e;
        return true;
    }
    static boolean inRange(double distanceSq,double range,boolean sneaking) {
        if(sneaking) range*=.8;
        return distanceSq<=range*range;
    }
    @Override public boolean canUse() {
        chosen=null;
        if(!available()) return false;
        double range=part.getAttributeValue(Attributes.FOLLOW_RANGE);
        if(assist) {
            LivingEntity owner=part.getStormOwner();
            if(owner==null || owner.level()!=part.level()) return false;
            if(defended!=owner.getLastHurtByMobTimestamp()) {
                defended=owner.getLastHurtByMobTimestamp();
                if(select(owner.getLastHurtByMob(),range)) return true;
            }
            if(helped!=owner.getLastHurtMobTimestamp()) {
                helped=owner.getLastHurtMobTimestamp();
                return select(owner.getLastHurtMob(),range);
            }
            return false;
        }
        if(part.getTarget()!=null || !part.getResidentWitherStorm().orders.enabled(5)) return false;
        double best=Double.POSITIVE_INFINITY;
        for(LivingEntity e:part.getResidentWitherStorm().nearbyCandidates(part,range)) {
            double d=part.distanceToSqr(e);
            if(d<best && d<=range*range && select(e,range)) best=d;
        }
        return chosen!=null;
    }
    @Override public void start() { part.setTarget(chosen); }
    @Override public boolean canContinueToUse() {
        return chosen!=null && part.getTarget()==chosen && available() && part.eligible(chosen,!assist)
                && inRange(part.distanceToSqr(chosen),part.getAttributeValue(Attributes.FOLLOW_RANGE),false);
    }
    @Override public void stop() {
        if(part.getTarget()==chosen) part.setTarget(null);
        chosen=null;
    }
}
