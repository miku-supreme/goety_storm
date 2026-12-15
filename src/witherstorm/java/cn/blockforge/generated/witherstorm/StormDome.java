package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** 相机中心的球冠投影。半径只是天空绘制单位，不对应世界中的云层高度。 */
final class StormDome {
    static final int RINGS = 24, SEGMENTS = 48;
    static final float RADIUS = 48;
    private static final double TAU = 2 * Math.PI;
    private static final float[] GRID = new float[(RINGS+1)*SEGMENTS*6];
    private static final double[] COS = new double[SEGMENTS], SIN = new double[SEGMENTS];
    static {
        for (int i=0; i<SEGMENTS; ++i) {
            double angle = i*TAU/SEGMENTS;
            COS[i] = Math.cos(angle);
            SIN[i] = Math.sin(angle);
        }
    }

    static float visibility(float distance) {
        return 1-StormSky.smooth((distance-1100)/(StormHorizon.RANGE-1100f));
    }

    static void draw(MultiBufferSource buffers, Matrix4f pose, Vec3 offset, float growth, float fade, double phase, boolean tint) {
        float opacity = fade*visibility((float)offset.horizontalDistance())*(.6f+.4f*growth);
        if (opacity<=0) return;
        if (tint) {
            emit(buffers.getBuffer(StormLayers.LIGHT),pose,offset,growth,-1,(int)(opacity*220),phase);
            return;
        }
        for (int layer=0; layer<2; ++layer) {
            int alpha = (int)(opacity*(layer==0 ? 252 : 168));
            if (alpha>0) emit(buffers.getBuffer(StormLayers.CLOUDS[layer]),pose,offset,growth,layer,alpha,phase);
        }
    }

    static void emit(VertexConsumer out, Matrix4f pose, Vec3 offset, float growth, int layer, int alpha, double phase) {
        // 只取水平方位：越靠近风暴越趋近天顶，骑乘或从正上方穿过时没有方位奇点。
        double horizontal = offset.horizontalDistance();
        double lift = 55+95*growth;
        double norm = Math.hypot(horizontal,lift);
        double nx = offset.x/norm, ny = lift/norm, nz = offset.z/norm;
        // 将正上方向最短旋转到风暴轴。直接构造切平面，避免 atan2 跨 ±π 时贴图翻面。
        double inv = 1/(1+ny);
        double xx = 1-nx*nx*inv, xz = -nx*nz*inv, zz = 1-nz*nz*inv;
        double near = StormSky.smooth(1-(float)horizontal/(320+600*growth));
        double extent = Math.atan2(110+360*growth,horizontal) + near*(.57+.48*growth);
        // 低饱和过渡带先于云层抵达蓝天。靠近时交还给原有的全景底色。
        boolean tint=layer<0;
        if (tint) {
            extent=Math.min(3.05,extent*1.7+.18);
            alpha=Math.round(alpha*(1-(float)near));
            if (alpha==0) return;
        }
        if (layer==1) extent *= .77;
        double spin = layer==0 ? 5*phase : 9*phase+1.4;
        for (int k=0; k<=RINGS; ++k) {
            double r = (double)k/RINGS, inner=1-r;
            double theta = extent*r, radial = Math.sin(theta), axial = Math.cos(theta);
            double wave = phase*(35+layer*8)+r*14;
            double twist = spin+inner*(.42*Math.sin(phase*12+layer)+.19*Math.sin(wave));
            double radius = r+.15*r*inner*Math.sin(wave);
            for (int i=0; i<SEGMENTS; ++i) {
                int j=(k*SEGMENTS+i)*6;
                double u=radial*COS[i], v=radial*SIN[i];
                double y=ny*axial-nx*u-nz*v;
                GRID[j]=(float)(RADIUS*(nx*axial+xx*u+xz*v));
                GRID[j+1]=(float)(RADIUS*y);
                GRID[j+2]=(float)(RADIUS*(nz*axial+xz*u+zz*v));
                // 翻涌和径向推进只扭动采样坐标与密度，不把球面拉回世界空间。
                double a=i*TAU/SEGMENTS;
                double roll=.6*Math.sin(a*3+wave)+.4*Math.cos(a*7+r*9-phase*23+layer);
                if (tint) {
                    float density=StormSky.smooth((float)(inner*(1+.15*r*roll)));
                    float horizon=StormSky.smooth((float)(y+.15)/.24f);
                    GRID[j+3]=density;
                    GRID[j+5]=alpha*horizon*density;
                    continue;
                }
                double angle=a+twist+.04*r*roll;
                double uv=.5*radius*(1+.12*inner*roll);
                GRID[j+3]=(float)(.5+uv*Math.cos(angle));
                GRID[j+4]=(float)(.5+uv*Math.sin(angle));
                float horizon=StormSky.smooth((float)(y+.045)/.19f);
                float edge=StormSky.smooth((float)((inner+.14*r*inner*roll*3)/(.86-.39*near)));
                GRID[j+5]=(float)(alpha*horizon*edge*(.86+.14*r*roll));
            }
        }
        for (int k=0;k<RINGS;k++) for (int i=0;i<SEGMENTS;i++) {
            int cur=k*SEGMENTS+i, next=k*SEGMENTS+(i+1)%SEGMENTS;
            vertex(out,pose,cur,tint); vertex(out,pose,next,tint);
            vertex(out,pose,next+SEGMENTS,tint); vertex(out,pose,cur+SEGMENTS,tint);
        }
    }

    private static void vertex(VertexConsumer out, Matrix4f pose, int index, boolean tint) {
        int j=index*6;
        if (tint) {
            float d=GRID[j+3];
            out.vertex(pose,GRID[j],GRID[j+1],GRID[j+2])
                    .color((int)(147-78*d),(int)(147-104*d),(int)(174-81*d),(int)GRID[j+5]).endVertex();
            return;
        }
        out.vertex(pose,GRID[j],GRID[j+1],GRID[j+2]).color(255,255,255,(int)GRID[j+5])
                .uv(GRID[j+3],GRID[j+4]).endVertex();
    }
}
