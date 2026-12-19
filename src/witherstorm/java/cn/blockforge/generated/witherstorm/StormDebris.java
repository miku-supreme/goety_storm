package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** 本体轨道和牵引束共用的纯绘制碎块；不创建物品、下落方块或世界碰撞体。 */
final class StormDebris {
    private StormDebris() {}
    private static final int[][] SHAPES = {
            {0,0,0}, {0,0,0, 1,0,0, 0,0,1}, {0,0,0, -1,0,0, 1,0,0, 0,-1,0, 0,0,-1},
            {0,0,0, 1,0,0, -1,0,0, 0,0,1, 1,0,1, 0,-1,0, 1,-1,0, 0,0,-1}};
    // 每个面为原点和两条边，叉积指向外侧。组合内部的相邻面只在初始化时判定一次。
    private static final int[][] FACE = {{1,0,0,0,1,0,0,0,1},{0,0,0,0,0,1,0,1,0},
            {0,1,0,0,0,1,1,0,0},{0,0,0,1,0,0,0,0,1},{0,0,1,1,0,0,0,1,0},{0,0,0,0,1,0,1,0,0}};
    private static final float[] SHADE = {.79f,.71f,1,.48f,.86f,.65f};
    private record Face(int side,Corner[] corners) {}
    private record Corner(float x,float y,float z,int u,int v) {}
    private static Face face(float x,float y,float z,int side) {
        int[] f=FACE[side];
        Corner[] corners=new Corner[4];
        for(int i=0;i<4;i++) {
            int u=i==1||i==2?1:0,v=i>=2?1:0;
            int dx=u*f[3]+v*f[6],dy=u*f[4]+v*f[7],dz=u*f[5]+v*f[8];
            corners[i]=new Corner(x+f[0]+dx,y+f[1]+dy,z+f[2]+dz,side<2?dz:dx,side==2||side==3?dz:1-dy);
        }
        return new Face(side,corners);
    }
    private static final Face[][] MESH = new Face[SHAPES.length][];
    static {
        for(int s=0;s<SHAPES.length;s++) {
            int[] shape=SHAPES[s];
            var faces=new java.util.ArrayList<Face>();
            for(int i=0;i<shape.length;i+=3) {
                sides: for(int side=0;side<6;side++) {
                    int dx=side==0?1:side==1?-1:0, dy=side==2?1:side==3?-1:0, dz=side==4?1:side==5?-1:0;
                    for(int j=0;j<shape.length;j+=3) if(shape[i]+dx==shape[j] && shape[i+1]+dy==shape[j+1]
                            && shape[i+2]+dz==shape[j+2]) continue sides;
                    faces.add(face(shape[i]-.5f,shape[i+1]-.5f,shape[i+2]-.5f,side));
                }
            }
            MESH[s]=faces.toArray(Face[]::new);
        }
    }
    private static final class Materials {
        static final RenderType TYPE=RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS,false);
    }

    // 按实际顶点而不是方块数量限流。为光束与近处本体预留独立份额。
    private static int bodyLeft,streamLeft,farLeft;
    static void beginFrame() {
        StormMatter.beginFrame();
        bodyLeft=144000; streamLeft=72000; farLeft=36000;
    }

    static float random(int n) {
        n ^= n>>>16; n*=0x7feb352d; n^=n>>>15; n*=0x846ca68b; n^=n>>>16;
        return (n>>>8)*0x1.0p-24f;
    }
    private static float cycle(double value) { return (float)(value-Math.floor(value)); }
    static float radius(float hp,boolean split) {
        return (split ? .5f : 1)*Math.max(30f, 18f+Math.min(hp,WitherStormEntity.FISSION_SIZE)*.00062f);
    }
    static double bounds(float hp,boolean split) { return radius(hp,split)*2.45+12; }
    static int budget(int limit,int size,boolean split,double distance) {
        float growth=StormSky.smooth((float)size/WitherStormEntity.THUNDER_SIZE);
        float finalStage=StormSky.smooth((float)(size-WitherStormEntity.THUNDER_SIZE)/
                (WitherStormEntity.FISSION_SIZE-WitherStormEntity.THUNDER_SIZE));
        float lod=1-.86f*StormSky.smooth((float)(distance-90)/650);
        return Math.round(1.4f*limit*(split?.25f:.25f+growth*(2f/3-.25f)+finalStage/3)*lod);
    }
    // 三段连续轨迹：外部捕获、斜向绕行、向内收紧。不同碎块的倾角和速度不共用。
    static double phase(int key,double time) { return time/(300+random(key+1)*420)+random(key+2); }
    static float orbit(Vector3f point,int key,double time,float radius) {
        float t=cycle(phase(key,time));
        float enter=StormSky.smooth(t/.32f), absorb=StormSky.smooth((t-.74f)/.26f);
        float a=random(key+3)*Mth.TWO_PI+(t+t*t*.52f)*(3.1f+random(key+4)*4.7f);
        // 近头部另有较紧的碎块带，避免巨型阶段所有碎块都聚到高空外缘。
        boolean low=random(key+17)<.45f;
        float band=low?Math.min(radius,38+random(key+18)*radius*.42f):radius;
        float r=band*(1.08f+.54f*random(key+5)+.65f*(1-enter))*(1-.92f*absorb);
        // 轨道倾角按内外带共享，团簇只在其附近浮动。烟雾用同一函数回溯。
        float y=band*((low?-.31f:.38f)+.14f*(random(key+6)-.5f)+(.34f+.14f*random(key+7))*Mth.sin(a+(low?0:Mth.PI))
                -.98f*(1-enter)-.32f*absorb);
        // 让一部分邻近碎块沿同一条轨道成团移动，组内有独立尺度、偏角和垂向偏移。
        float angle=a+.17f*random(key+24);
        point.set(r*Mth.cos(angle),y,r*Mth.sin(angle));
        return StormSky.smooth(t/.075f)*StormSky.smooth((1-t)/.1f);
    }

    static void body(WitherStormEntity storm,float partial,PoseStack pose,MultiBufferSource buffers) {
        int limit=StormVisualConfig.orbitLimit();
        if(limit==0 || StormVisualConfig.DEBRIS.get()==0) return;
        StormSky.Track track=StormSky.active(storm.getId());
        if(track==null) return;
        double distance=storm.getPosition(partial).distanceTo(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
        Matrix4f m=track.matter.shift(pose.last().pose(),partial);
        swarm(buffers.getBuffer(Materials.TYPE),m,track.seed(),storm.getSize(),storm.getMaxHealth(),
                storm.doesntContainACommandBlock(),storm.level().getGameTime()+(double)partial,distance,limit,track.fx.debris.sample(partial),false,0,track.terrain);
        track.matter.draw(buffers,m,track,storm.level().getGameTime()+(double)partial,distance,track.fx.debris.sample(partial),0,false);
    }
    static void remnant(MultiBufferSource buffers,Matrix4f pose,StormSky.Track t,Vec3 delta,float partial,long now) {
        int limit=StormVisualConfig.orbitLimit();
        if(limit==0 || StormVisualConfig.DEBRIS.get()==0 || t.view.early()) return;
        float fade=t.fx.debris.sample(partial);
        if(fade<=0) return;
        Matrix4f m=t.matter.shift(new Matrix4f(pose).translate((float)delta.x,(float)delta.y,(float)delta.z),partial);
        swarm(buffers.getBuffer(Materials.TYPE),m,t.seed(),t.view.size(),t.view.maxHealth(),t.view.split(),
                now+(double)partial,delta.length(),limit,fade,false,t.fx.lost-1+partial,t.terrain);
        t.matter.draw(buffers,m,t,now+(double)partial,delta.length(),fade,t.fx.lost-1+partial,false);
    }
    static void horizon(MultiBufferSource buffers,PoseStack pose,StormSky.Track track,Vec3 offset,float fade,double time) {
        StormHorizon.View v=track.view;
        int limit=StormVisualConfig.orbitLimit();
        if(limit==0 || StormVisualConfig.DEBRIS.get()==0) return;
        double d=offset.length();
        float scale=(float)Math.min(1,16/d);
        Matrix4f matrix=new Matrix4f(pose.last().pose()).scale(scale).translate((float)offset.x,(float)offset.y,(float)offset.z);
        matrix=track.matter.shift(matrix,(float)(time-Math.floor(time)));
        swarm(buffers.getBuffer(Materials.TYPE),matrix,v.visualId().hashCode(),v.size(),v.maxHealth(),v.split(),time,d,limit,fade,true,0,track.terrain);
        track.matter.draw(buffers,matrix,track,time,d,fade,0,true);
    }
    static void swarm(VertexConsumer out,Matrix4f base,int id,int size,float hp,boolean split,double time,
            double distance,int limit,float fade,boolean far,float drop,StormTerrain terrain) {
        if(fade<.004f) return;
        int count=budget(limit,size,split,distance);
        terrain.prepare(count);
        float r=radius(hp,split);
        Matrix4f matrix=new Matrix4f();
        Vector3f point=new Vector3f();
        Vector3f anchor=new Vector3f();
        float envelope=0;
        double localTime=time-.005*drop*drop;
        org.joml.FrustumIntersection clip=new org.joml.FrustumIntersection(
                new Matrix4f(com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix()).mul(base));
        for(int i=0;i<count;i++) {
            if((far?farLeft:bodyLeft)<24) break;
            int key=id*0x9e3779b9+i*137;
            int group=i%10<7?i-i%10:i;
            int orbitKey=id*0x9e3779b9+group*137;
            if(group==i) envelope=orbit(anchor,orbitKey,localTime,r);
            float visible=appearance(key,fade);
            if(visible<=.004f) continue;
            point.set(anchor);
            float spread=(.018f+.099f*random(key+21))*r;
            point.add((random(key+22)-.5f)*spread,(random(key+23)-.5f)*spread,(random(key+24)-.5f)*spread);
            if(drop>0) {
                point.mul(1+.002f*drop,1,1+.002f*drop);
                point.y-=drop*drop*(.003f+.005f*random(key+25));
            }
            float scale=(.38f+random(key+9)*1.36f)*(.82f+r*.008f)*envelope;
            scale*=StormSky.smooth((count-i)/8f);
            if(scale<.025f) continue;
            float detail=random(key+30);
            int shape=far || distance>320 || detail<.82f ? 0 : shape(key,distance);
            // 保守球完整包住旋转后的组合，只剔除整个视锥外的网格，不替换任何一个面。
            if(!clip.testSphere(point.x,point.y,point.z,scale*(shape==0?1:3)*(far?1.28f:1))) continue;
            StormTerrain.Material material=terrain.material(i,key,(long)Math.floor(phase(orbitKey,localTime)));
            if(material==null) continue;
            int cost=material.costs()[shape];
            if(far) { if(cost>farLeft) continue; farLeft-=cost; }
            else { if(cost>bodyLeft) continue; bodyLeft-=cost; }
            if(far) scale*=1.28f;
            block(out,matrix.set(base),point,key,scale,time,shape,material,far,visible);
        }
    }
    static int[] costs(StormTerrain.Layer[] overlays) {
        int[] costs=new int[MESH.length];
        for(int i=0;i<MESH.length;i++) for(Face face:MESH[i]) costs[i]+=overlays[face.side]==null?4:8;
        return costs;
    }
    private static int shape(int key,double distance) {
        float pick=random(key+12);
        return pick<.69f?0:pick<.87f || distance>150?1:pick<.97f?2:3;
    }

    // 稳定种子错开每组的显隐区间，反复收放时按同一条曲线返回，不重新掷骰。
    static float appearance(int key,float fade) {
        return StormSky.smooth((fade-.62f*random(key+91))/.38f);
    }

    static void beam(MultiBufferSource buffers,Matrix4f base,StormBeam.Trace trace,double time,
            double distance,float fade,float drop) {
        int density=StormVisualConfig.DEBRIS.get();
        if(density==0 || fade<.004f || streamLeft<8) return;
        int count=beamBudget(density,distance,trace.length()*trace.scale());
        if(count==0) return;
        Matrix4f inverse=new Matrix4f(trace.local()).invert();
        stream(buffers.getBuffer(StormLayers.LIGHT),base,inverse,count,trace.seed(),time,
                trace.surface(),trace.start(),trace.scale(),fade,drop);
    }

    static int beamBudget(int density,double distance,float length) {
        float lod=1-.7f*StormSky.smooth((float)(distance-75)/160);
        // 先套用原有视距与长度限制，再保留五分之二，短光束也按相同比例减少。
        return Math.round(.4f*Math.min(Math.round(16*density*lod),(int)(length*2)));
    }

    static void stream(VertexConsumer out,Matrix4f base,Matrix4f inverse,int count,
            int id,double time,StormBeamSurface surface,float start,float scale,float fade,float drop) {
        Vector3f point=new Vector3f();
        Vector3f gravity=inverse.transformDirection(new Vector3f(0,-1,0));
        for(int i=0;i<count && streamLeft>=8;i++) {
            int key=id*0x9e3779b9+i*137;
            float visible=appearance(key,fade);
            if(visible<=.004f) continue;
            float t=cycle((time-.01*drop*drop)/(86+random(key+2)*68)+random(key+3));
            float progress=t;
            float a=random(key+5)*Mth.TWO_PI+progress*(2+random(key+6)*4);
            float x=Mth.cos(a),y=Mth.sin(a);
            float radial=(.10f+.78f*random(key+7))/Math.max(Math.abs(x),Math.abs(y));
            float z=surface.depth(radial*x,radial*y)*(1-progress)*(1+.28f*progress);
            if(z<=0) continue;
            float width=(float)StormBeamSurface.visualWidth(start*scale,z*scale)/scale;
            point.set(width*radial*x,width*radial*y,-z);
            float envelope=StormSky.smooth(t/.055f)*StormSky.smooth((1-t)/.075f);
            if(drop>0) point.fma(drop*drop*(.003f+.005f*random(key+25)),gravity);
            float half=(.045f+.08f*random(key+9))*envelope;
            if(half<.001f) continue;
            base.transformPosition(point);
            boolean bright=random(key+17)>.5f;
            for(int j=0;j<4;j++) {
                out.vertex(point.x+((j==1||j==2)?half:-half),point.y+(j>=2?half:-half),point.z)
                        .color(bright?250:91,bright?222:37,bright?255:142,(int)(visible*215)).endVertex();
            }
            streamLeft-=4;
        }
    }

    private static void block(VertexConsumer out,Matrix4f m,Vector3f point,int key,float size,double time,
            int shape,StormTerrain.Material material,boolean far,float fade) {
        float angle=cycle(time/(73+random(key+13)*221)+random(key+14))*Mth.TWO_PI;
        m.translate(point).rotateY(angle).rotateX(random(key+15)*Mth.TWO_PI).rotateZ(angle).scale(size);
        Face[] mesh=MESH[shape];
        for(int faceIndex=0;faceIndex<mesh.length;faceIndex++) {
            Face face=mesh[faceIndex];
            float shade=SHADE[face.side]*.60f;
            for(int layer=0;layer<2;layer++) {
                StormTerrain.Layer tex=(layer==0?material.faces():material.overlays())[face.side];
                if(tex==null) break;
                int tint=tex.tint();
                int red=(int)(shade*(far?24:142)*((tint>>16)&255)/255f);
                int green=(int)(shade*(far?13:125)*((tint>>8)&255)/255f);
                int blue=(int)(shade*(far?34:166)*(tint&255)/255f);
                for(Corner c:face.corners) {
                    float x=m.m00()*c.x+m.m10()*c.y+m.m20()*c.z+m.m30();
                    float y=m.m01()*c.x+m.m11()*c.y+m.m21()*c.z+m.m31();
                    float z=m.m02()*c.x+m.m12()*c.y+m.m22()*c.z+m.m32();
                    out.vertex(x,y,z,red/255f,green/255f,blue/255f,fade,c.u==0?tex.u0():tex.u1(),
                            c.v==0?tex.v0():tex.v1(),OverlayTexture.NO_OVERLAY,0xf000f0,0,1,0);
                }
            }
        }
    }
}
