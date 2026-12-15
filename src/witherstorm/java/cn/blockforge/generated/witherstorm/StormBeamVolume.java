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
    static final float SLOPE=.086f;
    static float slope(float length) { return SLOPE*Math.min(1,128f/Math.max(1,length)); }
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
        double len=clip(entity,eye,axis,early?EARLY_REACH:REACH);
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
        origin=eye; forward=axis; right=x; up=y; length=len; near=start; far=start+len*slope((float)len);
        bounds=new AABB(eye,eye.add(axis.scale(len))).inflate(Math.sqrt(2)*far);
    }
    boolean unobstructed(LivingEntity head,LivingEntity victim) {
        Vec3 center=victim.getBoundingBox().getCenter();
        Vec3 delta=center.subtract(origin);
        double distance=delta.length();
        if (distance<.001) return true;
        double front=victim.getBoundingBox().clip(origin,center).map(origin::distanceTo).orElse(distance);
        return clip(head,origin,delta.scale(1/distance),front)>=front-1e-5;
    }
    private static final Vec3[] WORLD={new Vec3(1,0,0),new Vec3(0,1,0),new Vec3(0,0,1)};
    // 分离轴测试：盒面、棱台面以及双方各棱的叉积。只要碰撞箱相交就算进入光束。
    boolean intersects(AABB box) {
        if (length<.001 || !bounds.intersects(box)) return false;
        Vec3 delta=box.getCenter().subtract(origin);
        if (apart(forward,delta,box)) return false;
        double s=(far-near)/length;
        for(int sign=-1;sign<=1;sign+=2) {
            Vec3 dx=right.scale(sign*s), dy=up.scale(sign*s);
            if (apart(right.subtract(forward.scale(sign*s)),delta,box)
                    || apart(up.subtract(forward.scale(sign*s)),delta,box)) return false;
            for(Vec3 w:WORLD) {
                if(apart(forward.add(dx).add(dy).cross(w),delta,box)
                        || apart(forward.add(dx).subtract(dy).cross(w),delta,box)) return false;
            }
        }
        for(Vec3 w:WORLD) if(apart(w,delta,box)||apart(right.cross(w),delta,box)||apart(up.cross(w),delta,box)) return false;
        return true;
    }
    private boolean apart(Vec3 n,Vec3 d,AABB box) {
        double c=n.dot(d), r=.5*(Math.abs(n.x)*box.getXsize()+Math.abs(n.y)*box.getYsize()+Math.abs(n.z)*box.getZsize());
        double side=Math.abs(n.dot(right))+Math.abs(n.dot(up)), end=length*n.dot(forward);
        return c-r>Math.max(near*side,end+far*side)+1e-7 || c+r<Math.min(-near*side,end-far*side)-1e-7;
    }
}
