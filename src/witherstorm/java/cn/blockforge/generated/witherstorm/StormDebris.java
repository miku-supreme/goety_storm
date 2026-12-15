package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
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
    private record Face(float x,float y,float z,int side) {}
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
                    faces.add(new Face(shape[i]-.5f,shape[i+1]-.5f,shape[i+2]-.5f,side));
                }
            }
            MESH[s]=faces.toArray(Face[]::new);
        }
    }
    private static final float[][] UV=new float[7][4];
    private static final class Materials {
        static final RenderType TYPE=RenderType.entitySolid(InventoryMenu.BLOCK_ATLAS);
        static final BlockState[] BLOCKS={Blocks.DIRT.defaultBlockState(),Blocks.STONE.defaultBlockState(),
                Blocks.COBBLESTONE.defaultBlockState(),Blocks.DEEPSLATE.defaultBlockState(),
                Blocks.GRAVEL.defaultBlockState(),Blocks.TUFF.defaultBlockState(),Blocks.COARSE_DIRT.defaultBlockState()};
        static void refresh() {
            var models=Minecraft.getInstance().getBlockRenderer().getBlockModelShaper();
            for(int i=0;i<BLOCKS.length;i++) {
                TextureAtlasSprite sprite=models.getParticleIcon(BLOCKS[i]);
                UV[i][0]=sprite.getU0(); UV[i][1]=sprite.getU1();
                UV[i][2]=sprite.getV0(); UV[i][3]=sprite.getV1();
            }
        }
    }

    private static float random(int n) {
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
        float lod=1-.78f*StormSky.smooth((float)(distance-90)/550);
        return Math.round(limit*(split?.34f:.4f+.6f*growth)*lod);
    }
    // 三段连续轨迹：外部捕获、斜向绕行、向内收紧。不同碎块的倾角和速度不共用。
    static float orbit(Vector3f point,int key,double time,float radius) {
        float t=cycle(time/(300+random(key+1)*420)+random(key+2));
        float enter=StormSky.smooth(t/.32f), absorb=StormSky.smooth((t-.74f)/.26f);
        float a=random(key+3)*Mth.TWO_PI+(t+t*t*.52f)*(3.1f+random(key+4)*4.7f);
        // 近头部另有较紧的碎块带，避免巨型阶段所有碎块都聚到高空外缘。
        boolean low=random(key+17)<.45f;
        float band=low?Math.min(radius,38+random(key+18)*radius*.42f):radius;
        float r=band*(1.08f+.54f*random(key+5)+.65f*(1-enter))*(1-.92f*absorb);
        float y=band*((low?-.31f:.38f)+.88f*random(key+6)+(.14f+.34f*random(key+7))*Mth.sin(a+random(key+8)*Mth.TWO_PI)
                -.98f*(1-enter)-.32f*absorb);
        point.set(r*Mth.cos(a),y,r*Mth.sin(a));
        return StormSky.smooth(t/.075f)*StormSky.smooth((1-t)/.1f);
    }

    static void body(WitherStormEntity storm,float partial,PoseStack pose,MultiBufferSource buffers) {
        int limit=StormVisualConfig.ORBIT.get();
        if(limit==0 || StormVisualConfig.DEBRIS.get()==0) return;
        double distance=storm.getPosition(partial).distanceTo(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
        Materials.refresh();
        swarm(buffers.getBuffer(Materials.TYPE),pose.last().pose(),storm.getId(),storm.getSize(),storm.getMaxHealth(),
                storm.doesntContainACommandBlock(),storm.level().getGameTime()+(double)partial,distance,limit,1,false);
    }
    static void horizon(MultiBufferSource buffers,PoseStack pose,StormHorizon.View v,Vec3 offset,float fade,double time) {
        int limit=StormVisualConfig.ORBIT.get();
        if(limit==0 || StormVisualConfig.DEBRIS.get()==0) return;
        double d=offset.length();
        float scale=(float)Math.min(1,16/d);
        Matrix4f matrix=new Matrix4f(pose.last().pose()).scale(scale).translate((float)offset.x,(float)offset.y,(float)offset.z);
        swarm(buffers.getBuffer(StormLayers.OUTLINE),matrix,v.id(),v.size(),v.maxHealth(),v.split(),time,d,limit,fade,true);
    }
    static void swarm(VertexConsumer out,Matrix4f base,int id,int size,float hp,boolean split,double time,
            double distance,int limit,float fade,boolean far) {
        int count=budget(limit,size,split,distance);
        float r=radius(hp,split);
        Matrix4f matrix=new Matrix4f();
        Vector3f point=new Vector3f();
        for(int i=0;i<count;i++) {
            int key=id*0x9e3779b9+i*137;
            float envelope=orbit(point,key,time,r);
            float scale=(.38f+random(key+9)*1.36f)*(.82f+r*.008f)*envelope;
            scale*=StormSky.smooth((count-i)/8f);
            if(scale<.025f) continue;
            int shape=far || distance>320 ? 0 : shape(key,distance);
            if(far) scale*=1.28f;
            block(out,matrix.set(base),point,key,scale,time,shape,0,far,fade);
        }
    }
    private static int shape(int key,double distance) {
        float pick=random(key+12);
        return pick<.69f?0:pick<.87f || distance>150?1:pick<.97f?2:3;
    }

    static void beam(MultiBufferSource buffers,Matrix4f base,Matrix4f local,LivingEntity head,float partial,
            float length,float start,float scale,double distance) {
        int density=StormVisualConfig.DEBRIS.get();
        if(density==0) return;
        float lod=1-.7f*StormSky.smooth((float)(distance-75)/160);
        int count=Math.min(Math.round(5*density*lod),(int)(length*scale/1.45f));
        if(count==0) return;
        double time=head.level().getGameTime()+(double)partial;
        WitherStormEntity storm=head instanceof WitherStormHeadEntity h && StormVisualConfig.ORBIT.get()>0
                ? StormSky.bodyFor(h,partial) : null;
        Matrix4f inverse=storm==null?null:new Matrix4f(local).invert();
        Vec3 center=storm==null?Vec3.ZERO:storm.getPosition(partial).subtract(head.getPosition(partial));
        float r=storm==null?0:radius(storm.getMaxHealth(),storm.doesntContainACommandBlock());
        Materials.refresh();
        VertexConsumer out=buffers.getBuffer(Materials.TYPE);
        stream(out,base,inverse,center,r,count,head.getId(),time,length,start,scale,distance);
    }

    static void stream(VertexConsumer out,Matrix4f base,Matrix4f inverse,Vec3 center,float r,int count,
            int id,double time,float length,float start,float scale,double distance) {
        Matrix4f matrix=new Matrix4f();
        Vector3f point=new Vector3f(),dest=new Vector3f();
        for(int i=0;i<count;i++) {
            int key=id*0x9e3779b9+i*137;
            float t=cycle(time/(86+random(key+2)*68)+random(key+3));
            float progress=inverse==null?t:Math.min(t/.84f,1);
            float z=length*(1-progress)* (1+.28f*progress);
            float width=start+z*StormBeam.SLOPE;
            float a=random(key+5)*Mth.TWO_PI+progress*(2+random(key+6)*4);
            float radial=width*(.12f+.58f*random(key+7));
            point.set(radial*Mth.cos(a),radial*Mth.sin(a),-z);
            float join=0;
            if(inverse!=null && t>.76f) {
                join=StormSky.smooth((t-.76f)/.24f);
                // 沿当前碎块自己的生命周期入轨，不使用另一条会独立回绕的时间线。
                float arc=random(key+11)*Mth.TWO_PI+join*2.4f;
                float band=Math.min(r,38)*(1.08f+.54f*random(key+5));
                dest.set(band*Mth.cos(arc),band*(.15f+random(key+7)*.65f*join),band*Mth.sin(arc));
                dest.add((float)center.x,(float)center.y,(float)center.z);
                inverse.transformPosition(dest);
                point.lerp(dest,join);
            }
            float envelope=StormSky.smooth(t/.055f)*StormSky.smooth((1-t)/.075f);
            int shape=shape(key,distance);
            float s=Math.min((.46f+random(key+9)*1.68f)/scale,width*(shape==0?.9f:.54f)+join)*envelope;
            if(s<.02f) continue;
            block(out,matrix.set(base),point,key,s,time,shape,1-join,false,1);
        }
    }

    private static void block(VertexConsumer out,Matrix4f m,Vector3f point,int key,float size,double time,
            int shape,float violet,boolean far,float fade) {
        float angle=cycle(time/(73+random(key+13)*221)+random(key+14))*Mth.TWO_PI;
        m.translate(point).rotateY(angle).rotateX(random(key+15)*Mth.TWO_PI).rotateZ(angle).scale(size);
        float[] uv=UV[Math.floorMod(key,UV.length)];
        for(Face face:MESH[shape]) {
            int[] f=FACE[face.side];
            float x=face.x+f[0],y=face.y+f[1],z=face.z+f[2];
            float shade=SHADE[face.side];
            int red=(int)(shade*(far?24:142+34*violet)),green=(int)(shade*(far?13:125-26*violet)),blue=(int)(shade*(far?34:166+89*violet));
            for(int i=0;i<4;i++) {
                int u=(i==1||i==2)?1:0,v=i>=2?1:0;
                out.vertex(m,x+u*f[3]+v*f[6],y+u*f[4]+v*f[7],z+u*f[5]+v*f[8])
                        .color(red,green,blue,(int)(255*fade)).uv(far?u:uv[u],far?v:uv[2+v])
                        .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xf000f0).normal(0,1,0).endVertex();
            }
        }
    }
}
