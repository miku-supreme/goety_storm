package cn.blockforge.generated.witherstorm;

import java.util.UUID;

final class StormBarLayout {
    private StormBarLayout() {}
    // 自定义 UUID v8，标识占用前 32 位和版本字段，其余位沿用原版事件的随机值。
    private static final long MASK = 0xffffffff0000f000L;
    private static final long EARLY = 0x4753434200008000L, FULL = 0x4753575300008000L;
    static UUID tag(UUID original, boolean full) {
        return new UUID((original.getMostSignificantBits() & ~MASK) | (full ? FULL : EARLY), original.getLeastSignificantBits());
    }
    static int form(UUID id) {
        long marker = id.getMostSignificantBits() & MASK;
        return marker == EARLY ? 1 : marker == FULL ? 2 : 0;
    }
    static final int WIDTH=200, HEIGHT=16, X=5, Y=6, BAR=190, H=5;
    static final int DURATION=40, GLOSS=34;
    private static final int[] TEETH={0,-1,2,0,3,-2,1,-1};
    static int filled(float value) { return Math.round(BAR*Math.max(0,Math.min(1,value))); }
    static int speed(float value) { return value<=0.25F?4:value<=0.5F?2:1; }
    static int cover(float ticks,int y) {
        if(ticks<=0)return 0;
        if(ticks>=DURATION)return WIDTH/2;
        float jitter=Math.min(1,Math.min(ticks,DURATION-ticks));
        return Math.max(0,Math.min(WIDTH/2,Math.round(ticks*(WIDTH/2F)/DURATION+TEETH[y%TEETH.length]*jitter)));
    }
    static boolean purple(boolean full,boolean purpleSignal){return full || purpleSignal;}
}
