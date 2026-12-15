package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** 每份视觉身份只保存自身的速度历史和地面起点。烟带复用碎块团簇的相位。 */
final class StormMatter {
    private static int smokeLeft=144000;
    static void beginFrame(){smokeLeft=144000;}
    private Vec3 last, lag=Vec3.ZERO, old=Vec3.ZERO;
    private final StormTerrain.Ground[] launch=new StormTerrain.Ground[16];
    private final long[] cycle=new long[16];
    void reset(){ last=null; lag=old=Vec3.ZERO;java.util.Arrays.fill(launch,null); }
    void tick(StormSky.Track track,Vec3 center,boolean gone,long now) {
        if(gone){old=lag;return;}
        if(last!=null && last.distanceToSqr(center)>64*64) reset();
        old=lag;
        if(last!=null) lag=lag.add(last.subtract(center)).scale(.85);
        last=center;
        for(int i=0;i<launch.length;i++) {
            long c=(long)Math.floor(phase(i,now));
            if(launch[i]==null || c!=cycle[i]) {cycle[i]=c;launch[i]=track.terrain.groundPoints[i];}
        }
    }
    private double phase(int i,double time){return time/100.0+StormDebris.random(i*137);}
    Matrix4f shift(Matrix4f m,float partial) {
        Vec3 d=old.lerp(lag,partial);
        return new Matrix4f(m).translate((float)d.x,(float)d.y,(float)d.z);
    }
    // 面向视点的渐隐云片，中心与外圈分别插值，避免矩形边缘。
    static void puff(VertexConsumer out,Matrix4f m,Vector3f p,float radius,int rgb,float alpha) {
        if(alpha<1 || radius<=0 || smokeLeft<32) return;
        Vector3f c=m.transformPosition(new Vector3f(p));
        float r=radius*m.getScale(new Vector3f()).x;
        if(c.z>=0 || -c.z<r*.5f) return;
        smokeLeft-=32;
        int red=rgb>>16&255,green=rgb>>8&255,blue=rgb&255;
        for(int j=0;j<8;j++) {
            float a=j*Mth.TWO_PI/8,b=(j+1)*Mth.TWO_PI/8;
            out.vertex(c.x,c.y,c.z).color(red,green,blue,(int)alpha).endVertex();
            out.vertex(c.x+Mth.cos(a)*r,c.y+Mth.sin(a)*r,c.z).color(red,green,blue,0).endVertex();
            out.vertex(c.x+Mth.cos(b)*r,c.y+Mth.sin(b)*r,c.z).color(red,green,blue,0).endVertex();
            out.vertex(c.x,c.y,c.z).color(red,green,blue,(int)alpha).endVertex();
        }
    }
    void draw(MultiBufferSource buffers,Matrix4f m,StormSky.Track t,double time,double distance,float fade,float drop,boolean far) {
        if(fade<=0) return;
        VertexConsumer out=buffers.getBuffer(StormLayers.LIGHT);
        boolean split=t.view.split();
        float radius=StormDebris.radius(t.view.maxHealth(),split);
        int count=StormDebris.budget(StormVisualConfig.orbitLimit(),t.view.size(),split,distance);
        Vector3f p=new Vector3f();
        double clock=time-.005*drop*drop;
        for(int i=0;i<count && smokeLeft>=32;i+=far?40:10) {
            int key=t.seed()*0x9e3779b9+i*137;
            float size=radius*(.018f+.099f*StormDebris.random(key+21));
            for(int j=0;j<(far?1:3);j++) {
                float weight=StormDebris.orbit(p,key,clock-j*2,radius);
                p.y-=drop*drop*(.003f+.005f*StormDebris.random(key+25));
                p.add((float)lag.x*j*.25f,(float)lag.y*j*.25f,(float)lag.z*j*.25f);
                puff(out,m,p,size*(1+j*.25f),0x090711,fade*weight*115/(1+j));
                if(!far && j==0) {
                    p.add(size*(StormDebris.random(key+22)-.5f),size*(StormDebris.random(key+23)-.5f),0);
                    puff(out,m,p,Math.min(size*.1f,1),0x181123,weight*fade*215);
                }
            }
        }
        if(far || last==null || drop>0) return;
        for(int i=0;i<(split?launch.length/2:launch.length);i++) {
            StormTerrain.Ground g=launch[i];
            if(g==null) continue;
            Vec3 src=Vec3.atBottomCenterOf(g.pos().above()).subtract(last.add(lag));
            if(src.horizontalDistanceSqr()>64*64+radius*radius*4) continue;
            int key=t.seed()*0x9e3779b9+i*1370;
            int color=g.water()?0xc5e5ff:g.lava()?0xff7733:g.color();
            if(color==0) color=0x51495b;
            for(int j=0;j<10;j++) {
                double f=phase(i,time)-j*.01;
                float u=(float)(f-Math.floor(f)),a=u*Mth.TWO_PI+i;
                StormDebris.orbit(p,key,time,radius);
                float blend=StormSky.smooth(u),w=4*Mth.sin(u*Mth.PI);
                p.mul(blend).add((float)src.x*(1-blend)+w*Mth.cos(a),(float)src.y*(1-blend),(float)src.z*(1-blend)+w*Mth.sin(a));
                puff(out,m,p,(1-u)*.5f+.25f,color,fade*155*Mth.sin(u*Mth.PI));
            }
        }
    }
}
