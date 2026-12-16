package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.*;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** 截面采样用世界坐标；缓存只持有数值，不保留世界或实体。 */
final class StormBeamSurface {
    private static final Map<LivingEntity,StormBeamSurface> CACHE=new WeakHashMap<>();
    record Contact(double depth, Direction face, Vec3 point, AABB box) {}
    interface Sampler { Contact sample(double u,double v); }
    private final Vec3 eye,axis,x,y;
    private final long tick;
    private final double start,reach;
    private final int n;
    private final Contact[] cells;
    private final Map<Face,Contact> lit=new LinkedHashMap<>();
    private final Matrix4f inverse;
    private final Vec3 anchor;
    private net.minecraft.world.level.chunk.LevelChunk sampledChunk;
    final float scale;
    float longest;

    static StormBeamSurface get(LivingEntity head,Vec3 eye,Vec3 axis,Matrix4f local,float scale,float reach,
            float start,float partial,double distance) {
        long tick=head.level().getGameTime();
        // 玩家可能就在落点旁边，不能只按眼睛到摄像机的距离降级。
        Vec3 camera=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double along=Math.max(0,Math.min(reach,camera.subtract(eye).dot(axis)));
        distance=Math.min(distance,camera.distanceTo(eye.add(axis.scale(along))));
        boolean split=head instanceof WitherStormHeadEntity h && h.isSplitting();
        int n=grid(distance,split);
        Vec3 x=StormBeamVolume.direction(local,1,0,0),y=StormBeamVolume.direction(local,0,1,0);
        StormBeamSurface old=CACHE.get(head);
        if(old!=null && old.n==n && old.tick<=tick && old.reach==reach && Math.abs(old.scale-scale)<.001
                && (old.tick==tick || (tick-old.tick<2 && old.eye.distanceToSqr(eye)<.04
                && old.axis.distanceToSqr(axis)*old.longest*old.longest*scale*scale<.16 && old.x.dot(x)>.9999))) return old;
        StormBeamSurface result=new StormBeamSurface(eye,axis,x,y,head.getPosition(partial),local,scale,reach,start,n,tick);
        boolean stable=old!=null && old.tick<=tick && old.reach==reach && old.eye.distanceToSqr(eye)<.04
                && old.axis.distanceToSqr(axis)*reach*reach<.16 && old.x.dot(x)>.9999;
        result.fill((u,v)->{
            Contact hit=result.trace(head,u,v);
            if(stable && hit.point!=null && hit.face==null && hit.box==null && hit.depth==reach) {
                Contact prior=old.cell((float)u,(float)v);
                double edge=hit.point.subtract(eye).dot(axis);
                if(prior.point!=null && prior.depth>=edge && prior.depth<reach)
                    return new Contact(prior.depth,null,prior.point,null);
            }
            return hit;
        });
        result.refine(head);
        result.sampledChunk=null; // 缓存不得通过区块反向持有客户端世界。
        CACHE.put(head,result);
        return result;
    }

    static int grid(double distance,boolean split) {
        return distance<96?(split?10:16):distance<224?(split?6:10):6;
    }
    StormBeamSurface(Vec3 eye,Vec3 axis,Vec3 x,Vec3 y,Vec3 anchor,Matrix4f local,float scale,float reach,float start,int n,long tick) {
        this.eye=eye; this.axis=axis; this.x=x; this.y=y; this.anchor=anchor;
        this.inverse=new Matrix4f(local).invert(); this.scale=scale; this.reach=reach;
        this.start=start*scale; this.n=n; this.tick=tick; cells=new Contact[n*n];
    }
    void fill(Sampler sampler) {
        lit.clear();
        longest=0;
        for(int j=0;j<n;j++) for(int i=0;i<n;i++) {
            Contact hit=sampler.sample((2.0*i+1)/n-1,(2.0*j+1)/n-1);
            cells[j*n+i]=hit;
            if(hit.face!=null) lit.putIfAbsent(new Face(hit.box,hit.face),hit);
            longest=Math.max(longest,(float)hit.depth/scale);
        }
    }
    // 相邻落点跨过多个方块时，沿中间光路补采样。没有命中真实碰撞面的区域不铺色。
    private void refine(LivingEntity head) {
        int remaining=n*n/4;
        for(int j=0;j<n && remaining>0;j++) for(int i=0;i<n && remaining>0;i++) {
            Contact a=cells[j*n+i];
            if(a.face==null) continue;
            for(int k=0;k<3 && remaining>0;k++) {
                int dx=k==1?0:1,dy=k==0?0:1;
                if(i+dx==n || j+dy==n) continue;
                Contact b=cells[(j+dy)*n+i+dx];
                if(b.face==null || a.point.distanceToSqr(b.point)<2.01) continue;
                Vec3 mid=a.point.lerp(b.point,.5);
                if(a.face==b.face && (a.box.inflate(.0001).contains(mid)||b.box.inflate(.0001).contains(mid))) continue;
                Contact extra=trace(head,(2.0*i+1+dx)/n-1,(2.0*j+1+dy)/n-1);
                remaining--;
                if(extra.face!=null) lit.putIfAbsent(new Face(extra.box,extra.face),extra);
            }
        }
    }
    float depth(float u,float v) {
        return (float)cell(u,v).depth/scale;
    }
    private Contact cell(float u,float v) {
        int i=Math.min(n-1,Math.max(0,(int)((u+1)*n*.5f)));
        int j=Math.min(n-1,Math.max(0,(int)((v+1)*n*.5f)));
        return cells[j*n+i];
    }
    private Vec3 at(double u,double v,double d) {
        double w=StormBeamVolume.width(start,d);
        return eye.add(axis.scale(d)).add(x.scale(u*w)).add(y.scale(v*w));
    }
    private Contact trace(LivingEntity head,double u,double v) {
        double bend=Math.min(reach,StormBeamVolume.FLARE);
        Vec3 a=at(u,v,0),b=at(u,v,bend);
        Contact hit=segment(head,a,b);
        if(hit==null && reach>bend) hit=segment(head,b,at(u,v,reach));
        return hit!=null?hit:new Contact(reach,null,null,null);
    }
    private Contact segment(LivingEntity head,Vec3 a,Vec3 b) {
        var level=head.level();
        var context=new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,head);
        return BlockGetter.traverseBlocks(a,b,context,(ctx,pos)->{
            int cx=pos.getX()>>4,cz=pos.getZ()>>4;
            if(sampledChunk==null || sampledChunk.getPos().x!=cx || sampledChunk.getPos().z!=cz)
                sampledChunk=level.getChunkSource().getChunkNow(cx,cz);
            if(sampledChunk==null) {
                // 未收到地形不是命中：只延伸可见光，不画虚假受光面，也不加载区块。
                return new Contact(reach,null,Vec3.atCenterOf(pos),null);
            }
            var state=sampledChunk.getBlockState(pos);
            if(state.isAir()) return null;
            var shape=ctx.getBlockShape(state,level,pos);
            var hit=shape.clip(a,b,pos);
            if(hit==null) return null;
            Vec3 p=hit.getLocation();
            double d=Math.max(0,p.subtract(eye).dot(axis));
            for(AABB box:shape.toAabbs()) {
                AABB worldBox=box.move(pos);
                if(worldBox.inflate(.0001).contains(p)) return new Contact(d,hit.getDirection(),p,worldBox);
            }
            return new Contact(d,null,null,null);
        },ctx->null);
    }

    // 每个边段单独截止，不把前景树顶和远处地面连接成一块斜切面。
    void emit(VertexConsumer out,Matrix4f matrix,float power) {
        for(int layer=0;layer<2;layer++) {
            float w=layer==0?1:.85f;
            for(int side=0;side<4;side++) for(int i=0;i<n;i++) {
                float a=(2f*i/n-1)*w,b=(2f*(i+1)/n-1)*w;
                float u=side<2?a:side==2?-w:w, v=side<2?(side==0?-w:w):a;
                float du=side<2?b:u,dv=side<2?v:b;
                float end=depth((u+du)*.5f,(v+dv)*.5f)*scale;
                float cut=Math.min(StormBeamVolume.FLARE,end);
                strip(out,matrix,u,v,du,dv,0,cut,layer,power);
                if(end>cut) strip(out,matrix,u,v,du,dv,cut,end,layer,power);
            }
        }
        // 将首次受光的实际碰撞面投回头部空间，每个面只绘一次。
        for(Contact c:lit.values()) project(out,matrix,c,power);
    }
    private record Face(AABB box,Direction face) {}
    private void strip(VertexConsumer out,Matrix4f m,float u,float v,float a,float b,float from,float to,int layer,float power) {
        if(to<=from) return;
        point(out,m,u,v,from,layer,power);point(out,m,a,b,from,layer,power);
        point(out,m,a,b,to,layer,power);point(out,m,u,v,to,layer,power);
    }
    private void point(VertexConsumer out,Matrix4f m,float u,float v,float d,int layer,float power) {
        float r=(float)StormBeamVolume.width(start,d)/scale;
        int alpha=(int)((layer==0?155:115)*(1.04-.12*d/reach)*power);
        out.vertex(m,u*r,v*r,-d/scale).color(237+layer*18,159+layer*70,255,alpha).endVertex();
    }
    private void project(VertexConsumer out,Matrix4f m,Contact c,float power) {
        Direction f=c.face; AABB box=c.box;
        Vec3 normal=Vec3.atLowerCornerOf(f.getNormal());
        double facing=-normal.dot(axis);
        if(facing<=0) return;
        Vec3 center=box.getCenter().add(normal.multiply(box.getXsize(),box.getYsize(),box.getZsize()).scale(.5));
        Vec3 first=f.getAxis()==Direction.Axis.X?new Vec3(0,0,1):new Vec3(1,0,0);
        Vec3 second=normal.cross(first);
        Vec3 span=new Vec3(box.getXsize(),box.getYsize(),box.getZsize());
        Vec3 a=first.multiply(span).scale(.5), b=second.multiply(span).scale(.5);
        for(int k=0;k<4;k++) {
            Vec3 p=center.add(a.scale(k==0||k==3?-1:1)).add(b.scale(k<2?-1:1));
            Vec3 delta=p.subtract(eye);
            double r=StormBeamVolume.width(start,Math.max(0,delta.dot(axis)));
            double edge=Math.max(Math.abs(delta.dot(x)),Math.abs(delta.dot(y)))/r;
            float alpha=power*(float)(.35+.65*facing)*StormSky.smooth((float)((1-edge)*3));
            Vec3 rel=p.add(normal.scale(.004)).subtract(anchor);
            Vector3f local=inverse.transformPosition(new Vector3f((float)rel.x,(float)rel.y,(float)rel.z));
            out.vertex(m,local.x,local.y,local.z).color(232,146,255,(int)(alpha*120)).endVertex();
        }
    }
}
