package cn.blockforge.generated.witherstorm;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** 以世界时间采样，骨节之间只有传播延迟，不依赖上一帧或渲染顺序。 */
final class StormTentacleMotion {
    private final ModelPart[] chain = new ModelPart[10];
    private final ModelPart base;
    private final boolean heavy;
    private final float[] lengths = new float[10];
    private final float[] arcs = new float[10];
    private float totalLength;
    private static final float[] BEND = {.5f,.3f,.2f,.2f,.2f,.2f,.2f,.1f,.1f,.2f};
    private static final float[] SWEEP = {.5f,.2f,.2f,.2f,.15f,.15f,.15f,.1f,.1f,.2f};

    StormTentacleMotion(ModelPart root, boolean heavy) {
        this.heavy = heavy;
        ModelPart bone = base = root.getChild("tentecle_block");
        for (int i=0; i<chain.length; i++) {
            String name = i<4 ? "base_"+(i+1) : i<7 ? "middle_"+(i-3) : "tip_"+(i-6);
            chain[i] = bone = bone.getChild("tentecle_"+name);
            if (i>0) lengths[i-1] = -bone.y / 16f;
        }
        lengths[9] = 128f/16f; // 两种末节均长 128 模型像素。
        for (float length : lengths) totalLength += length;
    }

    void animate(StormStrikingTentacle arm, float partial) {
        long now = arm.level().getGameTime();
        long start = arm.strikeStart();
        float age = now-start+partial;
        if (start < 0 || arm.isInvisible() || !arm.isAlive() || age<=0 || age>=arm.endTick()) {
            apply(arm.getId(), now+(double)partial);
            return;
        }
        // 保持本次起手姿态作为插值起点，回收末刻和自然摆动重新对齐。
        apply(arm.getId(), age<=arm.impactTick() ? start : start+arm.endTick());
        var target = arm.level().getEntity(arm.strikeTarget());
        Vector3f offset = new Vector3f(arm.strikeOffset());
        if (target != null && target.isAlive()) {
            Vec3 delta = target.getPosition(partial).add(target.getBoundingBox().getCenter().subtract(target.position()))
                    .subtract(arm.getPosition(partial));
            offset.set((float)delta.x, (float)delta.y, (float)delta.z);
        }
        float growth = WitherStormPartRenderers.growth(arm.tickCount, partial);
        if (growth<=0) return;
        float scale = StormStrikingTentacle.armScale(heavy, arm.isSplitting());
        float yaw = Mth.rotLerp(partial, arm.yBodyRotO, arm.yBodyRot);
        Vector3f initial=toLocal(new Vector3f(arm.initialOffset()),arm.initialYaw(),scale,1);
        strike(toLocal(offset,yaw,scale,growth),initial,age,arm.impactTick(),arm.endTick(),arm.getId());
    }

    // 逆转原版生物渲染器的朝向、镜像和本工程触手的缩放、偏移。
    static Vector3f toLocal(Vector3f delta,float yaw,float scale,float growth) {
        return delta.rotateY((yaw-180)*Mth.DEG_TO_RAD).mul(-1,-1,1).div(scale)
                .add(0,.5f,2).div(growth).add(0,1.501f,0);
    }

    /** 十段固定长度的弦共用一个弯曲平面。二分曲率，使首尾弦恰好抵达目标。 */
    void strike(Vector3f aim,Vector3f initial,float age,int hit,int end,int id) {
        float distance=aim.length();
        if (distance<1e-5f) aim.set(0,-1,0); else aim.div(distance);
        float rise=StormSky.smooth(age/(hit*.55f));
        float snap=StormSky.smooth((age-hit*.55f)/(hit*.45f));
        float release=StormSky.smooth((age-hit-1)/(end-hit-1f));
        float side=(id&1)==0 ? 1 : -1;
        float wind=rise*(1-snap);
        distance=Math.min(totalLength,distance);
        float lo=0, hi=1f/10.25f; // 最长一节为 164/16 格，曲率参数为直径的倒数。
        for (int step=0;step<23;step++) {
            float c=(lo+hi)*.5f;
            double half=0;
            for (float length : lengths) half+=Math.asin(length*c);
            if (half>=Math.PI || Math.sin(half)/c<distance) hi=c; else lo=c;
        }
        float sum=0;
        for (int i=0;i<10;i++) {
            arcs[i]=(float)Math.asin(lengths[i]*lo);
            sum+=arcs[i];
        }
        // 起手确定弯曲平面，目标移动时旋转整个解，避免跨越选轴边界时触手突然翻面。
        if (initial.lengthSquared()<1e-8f) initial.set(aim); else initial.normalize();
        Quaternionf follow=new Quaternionf().rotationTo(initial,aim);
        Vector3f up=new Vector3f(heavy ? side*.24f : side,-1,.31f);
        Vector3f axis=up.cross(initial);
        if (axis.lengthSquared()<1e-5f) axis.set(0,0,1).cross(initial);
        axis.normalize();
        Vector3f y=new Vector3f(initial).negate();
        Quaternionf first=new Quaternionf().rotationX(-base.xRot).mul(new Quaternionf().setFromNormalized(
                new Matrix3f(axis,y,new Vector3f(axis).cross(y))));
        Matrix3f rotation=new Matrix3f();
        for (int i=0;i<10;i++) {
            ModelPart b=chain[i];
            float delay=i*hit*.025f;
            float weight=StormSky.smooth((age-delay)/(hit-delay))*(1-release);
            Quaternionf q=new Quaternionf().rotationZYX(b.zRot,b.yRot,b.xRot);
            q.slerp(i==0 ? first : new Quaternionf().rotationX(arcs[i-1]+arcs[i]),weight);
            if (i==0) {
                q.rotateX((arcs[0]-sum)*weight);
                q.premul(new Quaternionf().rotationX(-base.xRot).mul(new Quaternionf().slerp(follow,weight))
                        .rotateX(base.xRot));
            }
            // 先完成目标解的插值，再局部卷起。蓄力不扰动求解平面，避免绕背时翻转。
            float curl=wind*(1-i*.08f);
            q.rotateX(curl*(heavy ? .18f : .09f)).rotateZ(curl*side*(heavy ? .045f : .16f));
            q.normalize().get(rotation);
            // 与 ModelPart.translateAndRotate 的 ZYX 顺序严格互逆。
            b.setRotation((float)Math.atan2(rotation.m12,rotation.m22),
                    (float)Math.atan2(-rotation.m02,Math.hypot(rotation.m00,rotation.m01)),
                    (float)Math.atan2(rotation.m01,rotation.m00));
        }
    }

    private static double sample(int key) {
        key ^= key >>> 16;
        key *= 0x7feb352d;
        key ^= key >>> 15;
        key *= 0x846ca68b;
        key ^= key >>> 16;
        return key / 2147483648.0;
    }

    private static double drift(double t, int seed) {
        int i = (int)Math.floor(t);
        double f = t-i;
        double a = sample(seed+i);
        return a+(sample(seed+i+1)-a)*f*f*f*(f*(6*f-15)+10);
    }

    void apply(int id, double ticks) {
        int key = id * 0x9e3779b9;
        double time = ticks*(heavy ? .72 : 1)*(1+.19*sample(key)) + sample(key+19)*900;
        base.xRot = 1.575f;
        chain[0].yRot = (float)((heavy ? .4 : .45)*drift(time*.014, key+700));
        for (int i=0;i<chain.length;i++) {
            if (i>0) chain[i].yRot=0;
            double t = time - i*(3.8+.9*sample(key+42));
            double tension = .55+.45*drift(t*.011,key+81);
            double wave = t + 14*drift(t*.016,key+213);
            double curl = drift(t*.046,key+311)*i/9.0;
            double x = .72*drift(wave*.027,key+153)+.28*Math.sin(wave*.075-i*.31);
            double z = .68*drift(wave*.019,key+289)+.32*Math.sin(wave*.04-i*.38);
            float rest = heavy && i>0 ? (i==1 ? .4f : -.1f) : 0;
            float swing = heavy && i==1 ? .5f : heavy && i==2 ? .25f : SWEEP[i];
            chain[i].xRot = rest + (float)(BEND[i]*(heavy ? .6 : 1)*(x*(.5+.5*tension)+.44*curl));
            chain[i].zRot = (float)(swing*(z*(.5+.5*tension)-.38*curl));
        }
    }
}
