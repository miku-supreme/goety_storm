package cn.blockforge.generated.witherstorm;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** 两端共用的有限四棱台。延长时保持旧 128 格末端宽度，不扩大远端吸取面积。 */
final class StormBeamVolume {
    static final float REACH=512, EARLY_REACH=32, START=4.5f/16, EARLY_START=1f/16;
    static final float SLOPE=.057f, FLARE=128;
    static double width(double start,double depth) { return start+SLOPE*Math.min(FLARE,depth); }
    final Vec3 origin, forward, right, up;
    final double length, near, far;
    final AABB bounds;

    // 与 LivingEntityRenderer 的镜像、头部偏移、眼睛 UV 中心保持一致。
    static Matrix4f pose(float body,float yaw,float pitch,float roll,float scale,float growth,boolean early,boolean crouch) {
        float rad=(float)(Math.PI/180);
        Matrix4f m=new Matrix4f().rotateY((180-body)*rad).scale(-scale,-scale,scale);
        if (early) m.translate(0,.1f+(crouch?.3f:0),-.3f);
        else m.translate(0,-.25f,2.25f).scale(growth);
        m.translate(0,-1.501f,0);
        if (early) m.translate(0,5f/16,0); else m.translate(0,0,-18f/16);
        m.rotateZYX(roll,(yaw-body)*rad,pitch*rad);
        return early?m.translate(0,-.25f,-.26f):m.translate(.5f/16,-11.5f/16,-3.76f);
    }

    static StormBeamVolume of(LivingEntity entity,boolean early,boolean split) {
        float scale=split?1:2;
        float pitch=entity.getXRot(),roll=0;
        if (entity instanceof StormJukeboxDance.Dancer dancer && dancer.getJukeboxToDanceTo()!=null) {
            pitch+=net.minecraft.util.Mth.cos(entity.tickCount*(early?1f:.5f))*.5f*net.minecraft.util.Mth.RAD_TO_DEG;
            roll=net.minecraft.util.Mth.cos(entity.tickCount*(early?.5f:.25f))*.5f;
        }
        Matrix4f m=pose(entity.yBodyRot,entity.getYHeadRot(),pitch,roll,scale,1,early,entity.isShiftKeyDown());
        Vec3 eye=entity.position().add(m.m30(),m.m31(),m.m32());
        Vec3 axis=direction(m,0,0,-1);
        // 中心遇到凸起不能截断整个截面；只在候选生物处按自身光路检查地形。
        double len=early?EARLY_REACH:REACH;
        return new StormBeamVolume(eye,axis,direction(m,1,0,0),direction(m,0,1,0),len,(early?EARLY_START:START)*scale);
    }
    static Vec3 direction(Matrix4f m,float x,float y,float z) {
        Vector3f v=m.transformDirection(new Vector3f(x,y,z));
        return new Vec3(v.x,v.y,v.z).normalize();
    }
    static double clip(LivingEntity source,Vec3 start,Vec3 dir,double limit) {
        Level level=source.level();
        Vec3 end=start.add(dir.scale(limit));
        ClipContext context=new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,source);
        return BlockGetter.traverseBlocks(start,end,context,(ctx,pos)->{
            if (!level.hasChunkAt(pos)) {
                return new AABB(pos).clip(start,end).map(start::distanceTo).orElse(0.0);
            }
            var state=level.getBlockState(pos);
            if (state.isAir()) return null;
            var hit=ctx.getBlockShape(state,level,pos).clip(start,end,pos);
            return hit==null?null:start.distanceTo(hit.getLocation());
        },ctx->limit);
    }
    StormBeamVolume(Vec3 eye,Vec3 axis,Vec3 x,Vec3 y,double len,double start) {
        origin=eye; forward=axis; right=x; up=y; length=len; near=start; far=width(start,len);
        bounds=new AABB(eye,eye.add(axis.scale(len))).inflate(Math.sqrt(2)*far);
    }
    boolean unobstructed(LivingEntity head,LivingEntity victim) {
        AABB box=victim.getBoundingBox();
        Vec3 center=box.getCenter();
        if (clearPath(head,box,center)) return true;
        // 矮墙挡住身体中心时再检查上部，避免按中心线误判整个碰撞箱。
        return clearPath(head,box,new Vec3(center.x,box.maxY-1e-4,center.z));
    }
    private boolean clearPath(LivingEntity head,AABB box,Vec3 sample) {
        Vec3 delta=sample.subtract(origin);
        double depth=Math.max(0,Math.min(length,delta.dot(forward)));
        double w=width(near,depth);
        double x=Math.max(-1,Math.min(1,delta.dot(right)/w));
        double y=Math.max(-1,Math.min(1,delta.dot(up)/w));
        Vec3 lateral=right.scale(x).add(up.scale(y));
        Vec3 start=origin.add(lateral.scale(near));
        Vec3 bend=start.add(forward.add(lateral.scale(SLOPE)).scale(Math.min(FLARE,depth)));
        Vec3 end=depth>FLARE?bend.add(forward.scale(depth-FLARE)):bend;
        if (box.contains(start)) return true;
        var entry=box.clip(start,bend);
        if (entry.isPresent()) return clearSegment(head,start,entry.get());
        if (!clearSegment(head,start,bend)) return false;
        if (box.contains(bend)) return true;
        var second=box.clip(bend,end);
        if(second.isPresent()) return clearSegment(head,bend,second.get());
        // 投影点被夹到边缘时不能把一条未抵达生物的空射线当成无遮挡。
        return box.inflate(1e-5).contains(end) && clearSegment(head,bend,end);
    }
    private static boolean clearSegment(LivingEntity head,Vec3 a,Vec3 b) {
        Vec3 d=b.subtract(a);
        double len=d.length();
        return len<.001 || clip(head,a,d.scale(1/len),len)>=len-1e-5;
    }

    StormBeamVolume[] sweepFrom(StormBeamVolume last) {
        if(last==null || last.origin.distanceToSqr(origin)>16*16 || forward.dot(last.forward)<.95 || near!=last.near)
            return new StormBeamVolume[]{this};
        double travel=origin.distanceTo(last.origin)+forward.distanceTo(last.forward)*length;
        int steps=Math.min(16,Math.max(1,(int)Math.ceil(Math.max(travel/far,origin.distanceTo(last.origin)/(near*2)))));
        StormBeamVolume[] slices=new StormBeamVolume[steps];
        slices[0]=this;
        for(int i=1;i<steps;i++) {
            double t=(double)i/steps;
            Vec3 axis=forward.lerp(last.forward,t).normalize();
            Vec3 x=right.lerp(last.right,t);
            x=x.subtract(axis.scale(x.dot(axis))).normalize();
            if(x.lengthSqr()<.5) x=right;
            slices[i]=new StormBeamVolume(origin.lerp(last.origin,t),axis,x,x.cross(axis).normalize(),length,near);
        }
        return slices;
    }
    private static final Vec3[] WORLD={new Vec3(1,0,0),new Vec3(0,1,0),new Vec3(0,0,1)};
    // 分离轴测试：盒面、棱台面以及双方各棱的叉积。只要碰撞箱相交就算进入光束。
    boolean intersects(AABB box) {
        if (length<.001 || !bounds.intersects(box)) return false;
        Vec3 delta=box.getCenter().subtract(origin);
        if (length>FLARE) {
            if (section(box,delta,FLARE,near,far)) return true;
            return section(box,delta.subtract(forward.scale(FLARE)),length-FLARE,far,far);
        }
        return section(box,delta,length,near,far);
    }
    private boolean section(AABB box,Vec3 delta,double length,double near,double far) {
        if (apart(forward,delta,box,length,near,far)) return false;
        double s=(far-near)/length;
        for(int sign=-1;sign<=1;sign+=2) {
            Vec3 dx=right.scale(sign*s), dy=up.scale(sign*s);
            if (apart(right.subtract(forward.scale(sign*s)),delta,box,length,near,far)
                    || apart(up.subtract(forward.scale(sign*s)),delta,box,length,near,far)) return false;
            for(Vec3 w:WORLD) {
                if(apart(forward.add(dx).add(dy).cross(w),delta,box,length,near,far)
                        || apart(forward.add(dx).subtract(dy).cross(w),delta,box,length,near,far)) return false;
            }
        }
        for(Vec3 w:WORLD) if(apart(w,delta,box,length,near,far)||apart(right.cross(w),delta,box,length,near,far)||apart(up.cross(w),delta,box,length,near,far)) return false;
        return true;
    }
    private boolean apart(Vec3 n,Vec3 d,AABB box,double length,double near,double far) {
        double c=n.dot(d), r=.5*(Math.abs(n.x)*box.getXsize()+Math.abs(n.y)*box.getYsize()+Math.abs(n.z)*box.getZsize());
        double side=Math.abs(n.dot(right))+Math.abs(n.dot(up)), end=length*n.dot(forward);
        return c-r>Math.max(near*side,end+far*side)+1e-7 || c+r<Math.min(-near*side,end-far*side)-1e-7;
    }
}
