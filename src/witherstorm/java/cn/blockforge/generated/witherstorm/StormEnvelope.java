package cn.blockforge.generated.witherstorm;

/** 各通道独立升降，反向时从当前强度继续。仅使用客户端刻。 */
final class StormEnvelope {
    static final class Ramp {
        final int in, out;
        float previous, value;
        Ramp(int in, int out) { this.in=in; this.out=out; }
        void tick(boolean present) {
            previous=value;
            value=Math.max(0,Math.min(1,value+(present ? 1f/in : -1f/out)));
            if(value<.00001f) value=0;
            if(value>.99999f) value=1;
        }
        float sample(float partial) {
            float t=previous+(value-previous)*partial;
            return t*t*(3-2*t);
        }
    }
    final Ramp sky=new Ramp(180,240), fog=new Ramp(140,140), debris=new Ramp(100,100);
    final Ramp light=new Ramp(40,15), stream=new Ramp(60,50);
    int lost;
    void tick(boolean present) {
        lost=present ? 0 : lost+1;
        sky.tick(present); fog.tick(present); debris.tick(present); light.tick(present); stream.tick(present);
    }
    boolean finished() { return lost>0 && sky.previous==0 && fog.previous==0 && debris.previous==0
            && light.previous==0 && stream.previous==0; }
}
