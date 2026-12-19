package cn.blockforge.generated.witherstorm;

import net.minecraft.world.phys.Vec3;

/** 世界坐标定长环形历史。客户端一刻采样一次，帧间只插值，不随帧率拉长。 */
final class StormMissilePath {
    // 觉醒无名束保留 16 个控制点；沿用其 4 格断点保护和现有星屑约 8 刻的余辉。
    static final int LIMIT = 16, FADE = 8;
    static final int ENHANCED_LIMIT = 24;
    private final Vec3[] points;
    StormMissilePath() { this(LIMIT); }
    StormMissilePath(int capacity) { points=new Vec3[capacity]; }
    private int newest, count;
    private long stopped = -1;
    private Vec3 at(int i) { return points[Math.floorMod(newest-i,points.length)]; }
    void sample(Vec3 position) {
        if (count > 0 && at(0).distanceToSqr(position) >= 16) count = 0;
        newest = (newest + 1) % points.length;
        points[newest] = position;
        count = Math.min(count + 1, points.length);
    }
    void stop(long tick) { if (stopped < 0) stopped = tick; }
    float fade(long now, float partial) {
        return stopped < 0 ? 1 : Math.max(0, 1 - (now - stopped + partial) / FADE);
    }
    int size() { return count; }
    Vec3 head() { return at(0); }
    static Vec3 side(Vec3 tangent, Vec3 view, Vec3 previous) {
        Vec3 axis = tangent.cross(view);
        if (axis.lengthSqr() < 1.0E-8) {
            if (previous != null) return previous;
            axis = tangent.cross(Math.abs(tangent.y) < 0.9 ? new Vec3(0,1,0) : new Vec3(1,0,0));
        }
        axis = axis.normalize();
        return previous != null && axis.dot(previous) < 0 ? axis.reverse() : axis;
    }
    // Catmull-Rom，零长度段和两端不外推。
    static Vec3 curve(Vec3 a, Vec3 b, Vec3 c, Vec3 d, double t) {
        if (t == 0 || b.equals(c)) return b;
        if (t == 1) return c;
        double t2 = t*t, t3 = t*t2;
        return b.scale(1 - 3*t2 + 2*t3).add(c.scale(3*t2 - 2*t3))
                .add(c.subtract(a).scale(0.5*(t3-2*t2+t)))
                .add(d.subtract(b).scale(0.5*(t3-t2)));
    }
    int interpolate(Vec3[] out, Vec3 origin, float partial, int steps, float fade) {
        if (count < 2 || fade <= 0) return 0;
        int n=0;
        double start=stopped<0 ? 1-partial : 0;
        double end=(count-1-start)*fade;
        for (int i=0; i<=Math.ceil(end*steps); i++) {
            double pos=Math.min(end,(double)i/steps)+start;
            int k=(int)pos;
            Vec3 p=i==0 && stopped<0 ? at(1).lerp(at(0),partial)
                    : curve(at(Math.max(0,k-1)),at(k),at(Math.min(count-1,k+1)),at(Math.min(count-1,k+2)),pos-k);
            Vec3 local=p.subtract(origin);
            if (n==0 || local.distanceToSqr(out[n-1])>1.0E-8) out[n++]=local;
        }
        return n;
    }
}
