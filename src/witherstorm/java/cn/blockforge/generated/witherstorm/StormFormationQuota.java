package cn.blockforge.generated.witherstorm;

/** 独立兵种名额，不用另一兵种填补空缺。超编旧部等待自然离场。 */
record StormFormationQuota(int skeletons,int vanguards,int skeletonCap,int vanguardCap) {
    static StormFormationQuota plan(int count,int limit,boolean full,boolean split,int sk,int vg){
        int per=full?(split?1:2):(count>=4?1:0);
        int vc=per*2,sc=limit-vc;
        int room=Math.max(0,limit-sk-vg);
        int guards=Math.min(room,Math.max(0,Math.min(per,vc-vg)));
        int skeletons=Math.min(room-guards,Math.max(0,Math.min(count-per,sc-sk)));
        return new StormFormationQuota(skeletons,guards,sc,vc);
    }
}
