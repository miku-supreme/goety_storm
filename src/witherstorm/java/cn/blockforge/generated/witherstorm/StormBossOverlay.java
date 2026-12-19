package cn.blockforge.generated.witherstorm;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.BossEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static cn.blockforge.generated.witherstorm.StormBarLayout.*;

@Mod.EventBusSubscriber(modid=WitherStormMod.MOD_ID, value=Dist.CLIENT)
public final class StormBossOverlay {
    private StormBossOverlay() {}
    private static ResourceLocation texture(String file) {
        return ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID,"textures/gui/boss/"+file+".png");
    }
    private static final ResourceLocation COMMAND=texture("command_block_wither_frame");
    private static final ResourceLocation STORM=texture("wither_storm_frame");
    private static final ResourceLocation RED=texture("command_block_wither_fill");
    private static final ResourceLocation PURPLE=texture("wither_storm_fill");
    private static final ResourceLocation ARMS=texture("wither_storm_tentacles");
    private static final ResourceLocation GROWING=texture("tentacle_growth");
    private static final Map<UUID,Integer> transitions=new HashMap<>();
    private static final Map<BossEvent,Motion> motion=new WeakHashMap<>();

    static void evolve(UUID id) {
        int now=Minecraft.getInstance().gui.getGuiTicks();
        transitions.values().removeIf(t->now-t>=DURATION);
        if(form(id)==2)transitions.putIfAbsent(id,now);
    }
    @SubscribeEvent public static void unload(LevelEvent.Unload event){
        if(event.getLevel().isClientSide()){transitions.clear();motion.clear();}
    }

    private static final class Motion {
        float last,offset,previous=Float.NaN;
        int hurtUntil;
        Motion(float time){last=time;}
        void update(float now,float progress){
            offset=(offset+Math.max(0,now-last)*speed(progress))%BAR;
            if(progress<previous && now>=hurtUntil)hurtUntil=(int)now+5;
            previous=progress;last=now;
        }
    }

    private static void frame(GuiGraphics g,int x,int y,int tick){
        if(tick<=0){g.blit(COMMAND,x,y,0,0,WIDTH,HEIGHT,WIDTH,HEIGHT);return;}
        if(tick>=DURATION){
            g.blit(STORM,x,y,0,0,WIDTH,HEIGHT,WIDTH,HEIGHT);
            g.blit(ARMS,x,y+HEIGHT,0,0,WIDTH,HEIGHT,WIDTH,HEIGHT);return;
        }
        for(int row=0;row<HEIGHT;row++){
            int n=cover(tick,row);
            if(n>0){
                g.blit(STORM,x,y+row,0,row,n,1,WIDTH,HEIGHT);
                g.blit(STORM,x+WIDTH-n,y+row,WIDTH-n,row,n,1,WIDTH,HEIGHT);
            }
            if(n<WIDTH/2)g.blit(COMMAND,x+n,y+row,n,row,WIDTH-2*n,1,WIDTH,HEIGHT);
        }
        g.blit(GROWING,x,y+HEIGHT,0,tick*HEIGHT,WIDTH,HEIGHT,WIDTH,(DURATION+1)*HEIGHT);
    }

    @SubscribeEvent public static void draw(CustomizeGuiOverlayEvent.BossEventProgress event) {
        var boss=event.getBossEvent();
        int kind=form(boss.getId());
        if(kind==0)return;
        event.setCanceled(true);
        var mc=Minecraft.getInstance();
        int tick=mc.gui.getGuiTicks();
        float now=tick+event.getPartialTick();
        boolean full=kind==2;
        boolean violet=purple(full,boss.getColor()==BossEvent.BossBarColor.PURPLE);
        Integer start=full?transitions.get(boss.getId()):null;
        int elapsed=full?(start==null?DURATION:Math.max(0,tick-start)):0;
        if(start!=null && elapsed>=DURATION)transitions.remove(boss.getId());
        GuiGraphics g=event.getGuiGraphics();
        int x=g.guiWidth()/2-WIDTH/2,y=event.getY(),left=x+X,top=y+Y;
        float progress=boss.getProgress();
        int n=filled(progress);
        Motion state=motion.computeIfAbsent(boss,k->new Motion(now));
        state.update(now,progress);
        g.fill(left,top,left+BAR,top+H,0xff1b1009);
        if(n>0){
            var fill=violet?PURPLE:RED;
            // 与督军相同的循环滚动，跨纹理末尾时分两段，左端永远固定。
            int u=(int)state.offset,first=Math.min(n,BAR-u);
            g.blit(fill,left,top,u,0,first,H,BAR,H);
            if(first<n)g.blit(fill,left+first,top,0,0,n-first,H,BAR,H);
            int travel=(int)(now*2)%(BAR+GLOSS);
            int begin=Math.max(0,travel-GLOSS),end=Math.min(n,travel);
            if(end>begin)g.fill(left+begin,top,left+end,top+H,violet?0x2eeffff0:0x33ffe0b0);
            if(tick<state.hurtUntil)g.fill(left,top,left+n,top+H,full?0x4c101008:0x661a0600);
        }
        frame(g,x,y,elapsed);
        var name=full && elapsed<DURATION?net.minecraft.network.chat.Component.translatable("entity.goety_storm.command_block_wither"):boss.getName();
        // 标题随外框吞噬由红色过渡至风暴紫，暗色描边确保天空变暗后依然清晰。
        float progressTitle=Math.min(1,elapsed/(float)DURATION);
        int color=net.minecraft.util.FastColor.ARGB32.lerp(progressTitle,0xffff5555,0xffae36fc);
        int outline=net.minecraft.util.FastColor.ARGB32.lerp(progressTitle,0xff410416,0xff100d19);
        mc.font.drawInBatch8xOutline(name.getVisualOrderText(),g.guiWidth()/2f-mc.font.width(name)/2f,y-9,
                color,outline,g.pose().last().pose(),g.bufferSource(),0xf000f0);
        g.flush();
        event.setIncrement((full?2:1)*HEIGHT+12);
    }
}
