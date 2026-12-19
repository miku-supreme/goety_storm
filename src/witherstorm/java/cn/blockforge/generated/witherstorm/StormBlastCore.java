package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;

/** 两层独立的经纬网格：亮核先收缩，色壳沿经线错开裂解。仅借图集白点，不使用球形粒子。 */
final class StormBlastCore {
    private StormBlastCore() {}
    private static final Vec3[][] FINE=mesh(16), COARSE=mesh(8);
    static Vec3[][] mesh(int sides) {
        Vec3[][] grid=new Vec3[sides/2+1][sides+1];
        for(int j=0;j<grid.length;j++) {
            double a=Math.PI*(2.0*j/sides-0.5);
            for(int i=0;i<sides;i++) {
                double b=(i+(j%2)*0.5)*Math.PI*2/sides;
                grid[j][i]=new Vec3(Math.cos(a)*Math.sin(b),Math.sin(a),Math.cos(a)*Math.cos(b));
            }
            grid[j][sides]=grid[j][0];
        }
        return grid;
    }
    static void render(PoseStack.Pose m,VertexConsumer out,Vec3 center,double radius,float t,int style) {
        render(m,out,center,radius,t,style,radius*0.35);
    }
    static void render(PoseStack.Pose m,VertexConsumer out,Vec3 center,double radius,float t,int style,double initial) {
        boolean large=style==7;
        float fade=1-t;
        double rise=1-fade*fade*fade;
        double extent=initial+(radius-initial)*rise;
        Vec3[][] grid=large || center.lengthSqr()<32*32?FINE:COARSE;
        int color=large?0:0xCFD3DE;
        // 镜头进入球体后减弱覆盖，不关闭世界深度测试。
        float visibility=(float)Math.min(1,center.length()/Math.max(extent,0.01));
        for(int layer=0;layer<2;layer++) {
            double r=layer==0?extent*0.85*(1-t*t):extent;
            float alpha=visibility*fade*(layer==0?0.9F:large?0.65F:0.5F);
            if(alpha<=0)continue;
            for(int y=0;y<grid.length-1;y++)for(int i=0;i<grid[y].length-1;i++) {
                double phase=(Math.sin(i*2.4+y*1.6+t*6)+1)*0.5;
                if(layer==1 && t>0.35 && phase<(t-0.35)/0.65)continue;
                double face=r*(layer==0?1:1-0.12*t*phase);
                emit(m,out,center,grid[y][i],face,color,alpha);
                emit(m,out,center,grid[y+1][i],face,color,alpha);
                emit(m,out,center,grid[y+1][i+1],face,color,alpha);
                emit(m,out,center,grid[y][i+1],face,color,alpha);
            }
        }
    }
    private static void emit(PoseStack.Pose m,VertexConsumer out,Vec3 p,Vec3 unit,double r,int color,float alpha){
        LegacyStormShots.vertex(m,out,p.add(unit.scale(r)),0.75F,0.5F,color,alpha);
    }
}
