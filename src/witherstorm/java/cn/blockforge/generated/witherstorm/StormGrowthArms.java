package cn.blockforge.generated.witherstorm;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** 来自 WitherStormBodyModel 的支柱挂点，不用成长值硬编码触手档位。两侧第一节长真实触手，后续段及后翼为视觉挂点。 */
final class StormGrowthArms {
    private StormGrowthArms() {}
    static final int REAL=2;
    // 左右各三段，后翼两支各两段，正后两段。
    static final int SLOTS=3*2+2*2+2;
    static final float CORE_HALF=23.911f;
    static final float ROOT_WIDTH=64f/16*1.5f;
    static float scale(float health){return .01f+health*.000025f;}
    static Matrix4f transform(float hp,int size,boolean dive,float time) {
        float s=scale(hp);
        Matrix4f m=new Matrix4f().scale(s).translate(0,-12-hp*.0000005f,hp*.000000625f);
        if(size>WitherStormEntity.DEVOURER_SIZE) m.translate(0,4+hp*.0000005f,.5f+hp*.00001f);
        if(size>WitherStormEntity.THUNDER_SIZE) m.translate(0,2-hp*.0000001f,1-hp*.00001f);
        m.rotateX((float)Math.toRadians(dive?-60:-20));
        if(hp>=WitherStormEntity.FISSION_SIZE) {
            float pulse=1+(float)Math.cos(time)*.01f;
            m.scale(pulse,pulse,1+(float)Math.sin(time)*.01f);
        }
        return m;
    }
    static Vector3f local(int slot) {
        int sign=(slot&1)==0?1:-1;
        Matrix4f bone=new Matrix4f();
        if(slot<6) {
            bone.translate(sign*210f/16,0,8f/16).rotateY(-sign*.087266f).rotateX(-.349066f);
            for(int k=0;k<slot/2;k++) bone.translate(0,-200f/16,0).rotateX(-.174533f);
            return bone.transformPosition(new Vector3f(sign*128f/16,0,128f/16));
        }
        if(slot<10) {
            bone.translate(sign*100f/16,-32f/16,64f/16).rotateY(sign*.174533f).rotateX(-.698132f);
            if(slot>=8) bone.translate(0,-200f/16,0).rotateX(.349066f);
            return bone.transformPosition(new Vector3f(sign*128f/16,0,128f/16));
        }
        bone.translate(0,-32f/16,148f/16).rotateX(-.698132f);
        if(slot==11) bone.translate(0,-200f/16,0).rotateX(.523599f);
        return bone.transformPosition(new Vector3f(0,0,128f/16));
    }
    private static final Vector3f[] ROOTS=new Vector3f[SLOTS];
    static {for(int i=0;i<SLOTS;i++) ROOTS[i]=local(i);}
    static float growth(int slot,float hp) {
        float clearance=Math.abs(ROOTS[0].x)*scale(hp)-CORE_HALF;
        // 每层新挂点要留出对应触手根部宽度；不随呼吸或俯冲来回生成。
        int layer=slot<6?slot/2:slot<10?(slot-6)/2+3:slot-5;
        float t=Math.max(0,Math.min(1,clearance/ROOT_WIDTH-layer));
        return t*t*(3-2*t);
    }
    static Vec3 offset(Matrix4f transform,int slot,float yaw) {
        Vector3f p=transform.transformPosition(new Vector3f(ROOTS[slot]));
        return new Vec3(p.x,1.501-p.y,-p.z).yRot((float)Math.toRadians(-yaw));
    }
    static float heading(int slot,float yaw) {
        return yaw+(slot>=10?180:(slot%2==0?-120:120));
    }
}
