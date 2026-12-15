package cn.blockforge.generated.witherstorm;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** 只在服务端分配移动席位；不改变直接主人、索敌或寿命。 */
final class StormFormation {
    private StormFormation() {}
    record Seat(WitherStormEntity center, int index) {}

    static void update(ServerLevel level, Set<LivingEntity> loaded) {
        if (loaded==null || loaded.isEmpty()) return;
        Map<UUID,List<WitherStormEntity>> groups = new HashMap<>();
        for (LivingEntity e : loaded) {
            if (!(e instanceof WitherStormEntity storm) || storm.level()!=level) continue;
            if (!storm.isAlive() || !(storm.getTrueOwner() instanceof ServerPlayer player)
                    || player.level()!=level || !player.isAlive() || player.isSpectator()) {
                storm.assignSeat(null);
                continue;
            }
            groups.computeIfAbsent(player.getUUID(), k -> new ArrayList<>()).add(storm);
        }
        for (List<WitherStormEntity> group : groups.values()) assign(group);
    }

    static void assign(List<WitherStormEntity> group) {
        group.sort(Comparator.comparingInt(WitherStormEntity::getId));
        Map<WitherStormEntity,boolean[]> seats = new LinkedHashMap<>();
        for (WitherStormEntity s : group) if (!s.doesntContainACommandBlock()) {
            s.assignSeat(null);
            seats.put(s,new boolean[2]);
        }
        List<WitherStormEntity> free = new ArrayList<>();
        for (WitherStormEntity s : group) if (s.doesntContainACommandBlock()) {
            Seat old=s.escort;
            boolean[] pair=old==null ? null : seats.get(old.center());
            if (pair!=null && !pair[old.index()]) pair[old.index()]=true;
            else { s.assignSeat(null); free.add(s); }
        }
        // 先保留有效席位，再按距离补缺；同距按实体编号稳定排序。
        for (var entry : seats.entrySet()) {
            WitherStormEntity center=entry.getKey();
            for (int slot=0;slot<2 && !free.isEmpty();slot++) {
                if (entry.getValue()[slot]) continue;
                WitherStormEntity nearest=Collections.min(free,Comparator.comparingDouble(s -> s.distanceToSqr(center)));
                nearest.assignSeat(new Seat(center,slot));
                free.remove(nearest);
            }
        }
    }

    // 外层模型最宽处水平半径约为最大生命值的 0.00122 倍；预留分裂体半径和径向摆动空间。
    static double radius(double hp,double simulationRange,double ownerOffset) {
        double desired=Math.max(64,hp*.00123+12.122+16);
        // 小模拟距离时优先维持一个非零轨道，单独将越界的目标点往玩家方向压回。
        return Math.min(desired,Math.max(36,simulationRange-ownerOffset-16));
    }

    static Vec3 constrain(Vec3 point,Vec3 player,double range) {
        Vec3 d=point.subtract(player);
        double horizontal=d.horizontalDistance();
        if (horizontal<=range) return point;
        return new Vec3(player.x+d.x*range/horizontal,point.y,player.z+d.z*range/horizontal);
    }

    static Vec3 offset(double time, double radius, int slot) {
        double phase=time*(2*Math.PI/(75*20));
        double a=phase+slot*Math.PI+Math.toRadians(20)*Math.sin(phase*.59+slot*2.1);
        double r=radius+Math.min(16,radius*.25)*(.65*Math.sin(phase*1.37+slot*2.8)+.35*Math.sin(phase*2.13));
        double y=12*(.68*Math.sin(phase*.83+slot*2.3)+.32*Math.cos(phase*1.61+slot));
        return new Vec3(r*Math.cos(a),y,r*Math.sin(a));
    }

    // 根据原模型烘焙顶点，取第一象限水平凸包在世界轴上的最大投影。
    static double halfExtent(double cos,double sin) {
        return Math.max(11.9553*cos+2*sin,Math.max(5.9822*cos+5.8349*sin,2.5181*cos+7.1205*sin));
    }
}
