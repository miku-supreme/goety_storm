package cn.blockforge.generated.witherstorm;

import net.minecraft.client.model.geom.ModelPart;

/** 以世界时间采样，骨节之间只有传播延迟，不依赖上一帧或渲染顺序。 */
final class StormTentacleMotion {
    private final ModelPart[] chain = new ModelPart[10];
    private final ModelPart base;
    private final boolean heavy;
    private static final float[] BEND = {.5f,.3f,.2f,.2f,.2f,.2f,.2f,.1f,.1f,.2f};
    private static final float[] SWEEP = {.5f,.2f,.2f,.2f,.15f,.15f,.15f,.1f,.1f,.2f};

    StormTentacleMotion(ModelPart root, boolean heavy) {
        this.heavy = heavy;
        ModelPart bone = base = root.getChild("tentecle_block");
        for (int i=0; i<chain.length; i++) {
            String name = i<4 ? "base_"+(i+1) : i<7 ? "middle_"+(i-3) : "tip_"+(i-6);
            chain[i] = bone = bone.getChild("tentecle_"+name);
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
