package cn.blockforge.generated.witherstorm;

import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 只平滑绘制位置。按客户端刻采样，不依赖帧率、可见性或同一帧的绘制次数。 */
@Mod.EventBusSubscriber(modid=WitherStormMod.MOD_ID,value=Dist.CLIENT)
public final class StormFlightView {
    private static final WeakHashMap<Entity,Path> PATHS=new WeakHashMap<>();
    private StormFlightView(){}
    static final class Path {
        Vec3 a,b,c,d;
        int count;
        void sample(Vec3 v){
            if(d==null || d.distanceToSqr(v)>64*64){a=b=c=d=v;count=1;return;}
            a=b;b=c;c=d;d=v;
            if(count<4)count++;
        }
        Vec3 at(float t){
            if(count==1)return d;
            if(count<4)return a.add(b).add(c).scale(1.0/3).lerp(b.add(c).add(d).scale(1.0/3),t);
            // 与三刻同步周期相配，滑动均值的前后端切线由相邻速度共同决定。
            Vec3 start=a.add(b).add(c).scale(1.0/3),end=b.add(c).add(d).scale(1.0/3);
            return curve(start,end,c.subtract(a).scale(.5),d.subtract(b).scale(.5),t);
        }
    }
    static Vec3 curve(Vec3 a,Vec3 b,Vec3 v,Vec3 w,double t){
        return new Vec3(axis(a.x,b.x,v.x,w.x,t),axis(a.y,b.y,v.y,w.y,t),axis(a.z,b.z,v.z,w.z,t));
    }
    private static double axis(double a,double b,double v,double w,double t){
        double delta=b-a;
        if(delta==0)return a;
        double m=Math.max(0,Math.min(3,v/delta)),n=Math.max(0,Math.min(3,w/delta));
        return a+delta*t*(m+t*(3-2*m-n+t*(m+n-2)));
    }
    @SubscribeEvent public static void enter(EntityJoinLevelEvent e){
        if(e.getLevel().isClientSide() && (e.getEntity() instanceof WitherStormEntity || e.getEntity() instanceof WitherStormPartEntity))
            PATHS.put(e.getEntity(),new Path());
    }
    @SubscribeEvent public static void leave(EntityLeaveLevelEvent e){if(e.getLevel().isClientSide())PATHS.remove(e.getEntity());}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END || net.minecraft.client.Minecraft.getInstance().isPaused())return;
        PATHS.forEach((entity,path)->path.sample(entity.position()));
    }
    static Vec3 pos(Entity entity,float partial){
        var p=PATHS.get(entity);
        if(p==null || p.d==null || !entity.isAlive() || entity.isVehicle() || entity.isPassenger()
                || !p.d.equals(entity.position()))return entity.getPosition(partial);
        return p.at(partial);
    }
    static Vec3 offset(Entity e,float partial){return pos(e,partial).subtract(e.getPosition(partial));}
}
