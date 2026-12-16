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
    }

    void animate(StormStrikingTentacle arm, float partial) {
        long now = arm.level().getGameTime();
        long start = arm.strikeStart();
        float age = now-start+partial;
        if (start < 0 || arm.isInvisible() || !arm.isAlive() || age<=0 || age>=arm.endTick()) {
            apply(arm.getId(), now+(double)partial);
            return;
        }
        // 自然摆动的时间轴贯穿整个拍击，回收时不切换待机帧。
        apply(arm.getId(),now+(double)partial);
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

    /** 拍击用触手长度内的一段接触目标，不强迫整条触手绕成一圈去够近处的目标。 */
    void strike(Vector3f aim,Vector3f initial,float age,int hit,int end,int id) {
        float distance=aim.length();
        float horizontal=(float)Math.hypot(aim.x,aim.z);
        float azimuth=(float)Math.atan2(initial.x,initial.z);
        if (initial.x*initial.x+initial.z*initial.z<1e-6f) azimuth=(id&1)==0 ? 0 : Mth.PI;
        float turn=horizontal<1e-5f ? 0 : (float)Math.atan2(aim.x,aim.z)-azimuth;
        turn=(float)Math.atan2(Math.sin(turn),Math.cos(turn));
        // 模型局部负 Y 向上。先将整条触手向上抬起，再沿目标所在的竖直平面压下。
        float top=hit*.55f;
        float fall=StormSky.smooth((age-top)/(hit-top));
        float release=StormSky.smooth((age-hit-1)/(end-hit-1f));
        float weight=StormSky.smooth(age/top)*(1-release);
        float pitch=(float)Math.atan2(aim.y,horizontal);
        float raised=heavy ? -1.16f : -.93f;
        float angle=Mth.lerp(fall,Math.min(raised,pitch),pitch);
        // 从固定中性姿态求旋转，避免实时待机四元数跨半球时突然反向。
        Quaternionf first=new Quaternionf().rotationX(-base.xRot).rotateY(azimuth).rotateX(-Mth.HALF_PI-raised);
        Quaternionf follow=new Quaternionf().rotationX(-base.xRot).rotateY(turn*weight)
                .rotateX(base.xRot);
        Matrix3f rotation=new Matrix3f();
        float along=0,previousTail=0;
        for (int i=0;i<10;i++) {
            ModelPart b=chain[i];
            Quaternionf q=new Quaternionf().rotationZYX(b.zRot,b.yRot,b.xRot);
            if (i==0) {
                q.slerp(new Quaternionf(),weight).mul(new Quaternionf().slerp(first,weight))
                        .rotateX((raised-angle)*weight).premul(follow);
            } else {
                // 接触段以前保持伸直，后续骨节沿落面展开；在关节间平滑分摊转角。
                float lag=i*hit*.025f;
                float engage=StormSky.smooth((age-lag)/(hit-lag));
                float recover=StormSky.smooth((age-hit-1-lag)/(end-hit-1-lag));
                float tail=angle*StormSky.smooth((along-distance)/(lengths[i]+lengths[i-1]))*fall;
                q.slerp(new Quaternionf().rotationX(tail-previousTail),engage*(1-recover));
                previousTail=tail;
            }
            along+=lengths[i];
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
