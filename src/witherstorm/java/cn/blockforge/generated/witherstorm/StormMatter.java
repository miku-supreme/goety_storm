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
    private int epoch;
    void reset(){ last=null; lag=old=Vec3.ZERO;epoch++; }
    void tick(StormSky.Track track,Vec3 center,boolean gone,long now) {
        if(gone){old=lag;epoch++;return;}
        if(last!=null && last.distanceToSqr(center)>64*64) reset();
        old=lag;
        if(last!=null) lag=lag.add(last.subtract(center)).scale(.85);
        last=center;
        var mc=net.minecraft.client.Minecraft.getInstance();
        if(mc==null || mc.level==null || mc.options.particles().get()==net.minecraft.client.ParticleStatus.MINIMAL) return;
        if(track.view.early() && track.view.size()<=12250) return;
        int channels=track.view.split()?4:16;
        for(int i=0;i<channels;i++) {
            // 原有每条物质流一百刻十个微粒，按刻分摊，绝不随帧率增加。
            if(Math.floorMod(now+i*137,10)!=0) continue;
            var g=track.terrain.groundPoints[i];
            if(g==null || !mc.level.hasChunkAt(g.pos())) continue;
            Vec3 src=Vec3.atBottomCenterOf(g.pos().above());
            if(mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(src)>256*256) continue;
            if(g.water() || g.lava()) mc.level.addParticle(g.lava()?net.minecraft.core.particles.ParticleTypes.LAVA:
                    ((now/10)%2==0?net.minecraft.core.particles.ParticleTypes.SPLASH:net.minecraft.core.particles.ParticleTypes.BUBBLE),
                    src.x,src.y,src.z,0,.25,0);
            mc.particleEngine.add(new Chip(mc.level,src,g,track,i,now));
        }
    }
    private final class Chip extends net.minecraft.client.particle.TerrainParticle {
        private final Vec3 start;
        private final int generation=epoch, key, channel;
        private final long birth;
        private final float band;
        Chip(net.minecraft.client.multiplayer.ClientLevel level,Vec3 src,StormTerrain.Ground g,StormSky.Track track,int i,long now){
            super(level,src.x,src.y,src.z,0,0,0,g.state(),g.floor());
            updateSprite(g.state(),g.floor());
            start=src;channel=i;birth=now;key=track.seed()*0x9e3779b9+i*1370;
            band=StormDebris.radius(track.view.maxHealth(),track.view.split());
            setLifetime(100);setParticleSpeed(0,0,0);
        }
        @Override public void tick(){
            if(generation!=epoch || last==null || ++age>=lifetime || level.getGameTime()-birth>lifetime){remove();return;}
            xo=x;yo=y;zo=z;
            float u=(float)age/lifetime,a=u*Mth.TWO_PI+channel;
            Vector3f p=new Vector3f();StormDebris.orbit(p,key,birth+age,band);
            Vec3 at=start.lerp(last.add(lag).add(p.x,p.y,p.z),StormSky.smooth(u));
            float w=4*Mth.sin(u*Mth.PI);
            setPos(at.x+w*Mth.cos(a),at.y,at.z+w*Mth.sin(a));
        }
    }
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
        org.joml.FrustumIntersection clip=new org.joml.FrustumIntersection(
                new Matrix4f(com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix()).mul(m));
        for(int i=0;i<count && smokeLeft>=32;i+=far?40:10) {
            int key=t.seed()*0x9e3779b9+i*137;
            float size=radius*(.018f+.099f*StormDebris.random(key+21));
            for(int j=0;j<(far?1:3);j++) {
                float weight=StormDebris.orbit(p,key,clock-j*2,radius);
                p.y-=drop*drop*(.003f+.005f*StormDebris.random(key+25));
                p.add((float)lag.x*j*.25f,(float)lag.y*j*.25f,(float)lag.z*j*.25f);
                if(!clip.testSphere(p.x,p.y,p.z,size*(1+j*.25f))) continue;
                puff(out,m,p,size*(1+j*.25f),0x090711,fade*weight*115/(1+j));
                if(!far && j==0) {
                    p.add(size*(StormDebris.random(key+22)-.5f),size*(StormDebris.random(key+23)-.5f),0);
                    puff(out,m,p,Math.min(size*.1f,1),0x181123,weight*fade*215);
                }
            }
        }
    }
}
