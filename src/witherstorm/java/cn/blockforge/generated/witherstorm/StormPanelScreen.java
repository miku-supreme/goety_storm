package cn.blockforge.generated.witherstorm;

import com.mojang.math.Axis;
import java.util.*;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import static cn.blockforge.generated.witherstorm.StormPanel.*;

/** 无真实容器槽位：背包是只读视图，点击只登记服务端再校验的物品类型。 */
final class StormPanelScreen extends Screen {
    private static final ResourceLocation BG=ResourceLocation.fromNamespaceAndPath("goety_storm","textures/gui/storm_controller.png");
    private static final int[] STAGES={1000,3000,5000,5250,6000,8000,12000,12250,12500,50000,250000,300000};
    private record Hit(int x,int y,int w,int h,java.util.function.IntConsumer action){}
    private final List<Hit> hits=new ArrayList<>();
    private final List<CompoundTag> rows=new ArrayList<>();
    private CompoundTag state,diet,row;
    private UUID selected=NONE;
    private int tab,ticks,groupPage,allowPage,denyPage,slot=-1,mx,my;
    private int l,t;
    private boolean protections;
    private String note="";
    private int noticeUntil;
    private Component tooltip;
    private ItemStack hover;
    private ModelPart core,head,arm,body,early,matter;
    private StormTentacleMotion motion;
    private StormPanelScreen(){super(tr("title"));}
    static Component tr(String key,Object... args){return Component.translatable(PREFIX+key,args);}
    static void receive(State response){
        var mc=Minecraft.getInstance();
        if(mc.player==null || !held(mc.player) || response.tag()==null) return;
        if(response.open()) {var s=new StormPanelScreen();s.read(response.tag());mc.setScreen(s);}
        else if(mc.screen instanceof StormPanelScreen s) s.read(response.tag());
    }
    private void read(CompoundTag tag){
        state=tag;diet=tag.getCompound("diet");rows.clear();
        for(var e:tag.getList("rows",10)) rows.add((CompoundTag)e);
        selected=tag.getUUID("selected");row=rows.stream().filter(v->v.getUUID("uuid").equals(selected)).findFirst().orElse(null);
        if(!tag.getString("note").isEmpty()){note=tag.getString("note");noticeUntil=ticks+60;}
    }
    private void request(int op,int i,int v,String id){send(new Request(op,selected,i,v,id));}
    private void select(CompoundTag item){selected=item.getUUID("uuid");row=null;hits.clear();request(SYNC,0,0,"");}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void tick(){
        if(minecraft.player==null || !held(minecraft.player)){onClose();return;}
        if(++ticks%20==0) request(SYNC,0,0,"");
    }
    @Override public boolean mouseClicked(double x,double y,int key){
        for(Hit h:hits) if(x>=l+h.x && y>=t+h.y && x<l+h.x+h.w && y<t+h.y+h.h){h.action.accept(key);return true;}
        return super.mouseClicked(x,y,key);
    }
    private boolean over(int x,int y,int w,int h){return mx>=x&&my>=y&&mx<x+w&&my<y+h;}
    private void label(GuiGraphics g,int x,int y,int w,Component c,int color){
        String text=c.getString();if(font.width(text)>w){if(over(x,y,w,10)) tooltip=c;text=font.plainSubstrByWidth(text,w-5)+"…";}
        g.drawString(font,text,x,y,color,false);
    }
    private void btn(GuiGraphics g,int x,int y,int w,Component c,boolean active,boolean enabled,Runnable fn){
        boolean hot=over(x,y,w,17);
        g.fill(x,y,x+w,y+17,!enabled?0xff41374d:hot?0xffe8ccff:active?0xffc099f1:0xff70568e);
        g.fill(x+1,y+1,x+w-1,y+16,!enabled?0xff28232f:hot?0xff704499:active?0xff523274:0xff332545);
        label(g,x+4,y+5,w-8,c,enabled?0xfff4edff:0xff82758f);
        if(enabled)hits.add(new Hit(x,y,w,17,k->{if(k==0)fn.run();}));else if(hot)tooltip=tr("unavailable");
    }
    private void button(GuiGraphics g,int x,int y,int w,String k,Runnable f){btn(g,x,y,w,tr(k),false,true,f);}
    private void line(GuiGraphics g,int y,Component c){label(g,79,y,206,c,0xffded4ed);}
    private Component status(CompoundTag r){int m=r.getInt("mode");return tr(m!=0?"order"+m:r.getBoolean("feeding")?"feed":r.getBoolean("escort")?"orbit":r.getBoolean("busy")?"battle":"cruise");}
    @Override public void render(GuiGraphics g,int x,int y,float delta){
        renderBackground(g);l=(width-300)/2;t=(height-218)/2;mx=x-l;my=y-t;hits.clear();tooltip=null;hover=null;
        g.pose().pushPose();g.pose().translate(l,t,0);g.blit(BG,0,0,0,0,300,218,300,218);
        label(g,30,11,90,title,0xfff6dfff);
        int idx=rows.indexOf(row);
        if(!rows.isEmpty()){
            btn(g,128,5,16,Component.literal("<"),false,true,()->select(rows.get(Math.floorMod(idx-1,rows.size()))));
            btn(g,273,5,16,Component.literal(">"),false,true,()->select(rows.get((idx+1)%rows.size())));
            if(row!=null)label(g,148,11,123,Component.literal((idx+1)+"/"+rows.size()+"  "+row.getString("name")),0xffdfc1ff);
        }
        for(int i=0;i<5;i++){int j=i;btn(g,11,34+i*24,51,tr("tab"+i),tab==i,true,()->{tab=j;slot=-1;protections=false;});}
        label(g,12,176,49,tr("owner"),0xffa69bb8);
        label(g,12,189,49,minecraft.player.getName(),0xffb898d9);
        if(tab==2) dietPage(g);
        else if(tab==3) group(g);
        else if(row==null){line(g,73,tr("empty"));button(g,79,96,205,"manage",()->tab=2);}
        else if(tab==0) overview(g,delta);else if(tab==1) commands(g);else settings(g);
        g.pose().popPose();
        if(ticks<noticeUntil)g.drawCenteredString(font,tr(note),width/2,t+219,0xffffc18b);
        if(hover!=null)g.renderTooltip(font,hover,x,y);else if(tooltip!=null)g.renderTooltip(font,tooltip,x,y);
    }
    private void overview(GuiGraphics g,float delta){
        int kind=row.getInt("kind"),size=row.getInt("size"),next=0;
        int evolve=row.contains("evolve")?row.getInt("evolve"):12500;
        for(int n:STAGES)if(size<n && (kind==0?n<12500 && n<evolve:n>12500)){next=n;break;}
        if(kind==0 && next==0 && size<evolve)next=evolve;
        g.fill(78,35,157,108,0xff100c1b);preview(g,kind,size,delta);
        label(g,163,39,123,kind==0?tr("early",row.getInt("phase")):kind==2?tr("split"):tr("phase"+row.getInt("phase")),0xffebbdff);
        label(g,163,55,123,status(row),0xffa1ecde);
        label(g,163,70,123,tr("armor",row.getInt("armor"),row.getInt("tough")),0xffe1d6f5);
        label(g,163,85,123,tr("near",row.getInt("distance")),0xffe1d6f5);
        label(g,163,99,123,tr("minion",row.getInt("sk"),row.getInt("cap"),row.getInt("vg"),row.getInt("vgCap")),0xffe1d6f5);
        line(g,114,tr("health",Math.round(row.getFloat("hp")),Math.round(row.getFloat("max"))));
        bar(g,125,row.getFloat("hp")/Math.max(1,row.getFloat("max")),0xffc9547c);
        line(g,133,kind==2?tr("fixed",size):next==0?tr("ready",size):tr("growth",size,next,next-size));
        bar(g,144,next==0||kind==2?1:(float)size/next,0xffad70e9);
        line(g,154,Component.literal(state.getString("dim")+"  "+row.getInt("x")+", "+row.getInt("y")+", "+row.getInt("z")));
        line(g,169,tr("escortCount",state.getInt("escorts"),splits().size()));
        for(int j=0;j<3;j++){int mode=new int[]{3,0,1}[j];order(g,78+70*j,186,65,mode);}
    }
    private void bar(GuiGraphics g,int y,float f,int color){g.fill(79,y,283,y+4,0xff372946);g.fill(79,y,79+Math.round(204*Math.min(1,Math.max(0,f))),y+4,color);}
    private void order(GuiGraphics g,int x,int y,int w,int mode){
        btn(g,x,y,w,tr("order"+mode),row.getInt("mode")==mode,mode!=3||row.getInt("kind")!=0,()->request(ORDER,mode,0,""));
    }
    private void commands(GuiGraphics g){
        line(g,37,tr("status",status(row)));order(g,79,54,100,3);order(g,183,54,100,2);order(g,79,77,100,0);order(g,183,77,100,1);
        button(g,79,100,100,"clear",()->request(CLEAR,0,0,""));flag(g,183,100,100,5);
        line(g,133,tr("ride1"));line(g,148,tr("ride2"));line(g,163,tr("ride3"));button(g,79,185,204,"cancel",()->request(ORDER,0,0,""));
    }
    private void flag(GuiGraphics g,int x,int y,int w,int i){
        String k=StormOrders.FLAGS[i];boolean locked=i==4&&!state.getBoolean("terrain");boolean on=row.getBoolean(k)&&!locked;
        btn(g,x,y,w,tr("toggle",tr(k),tr(on?"on":"off")),on,row.contains(k)&&!locked,()->request(FLAG,i,on?0:1,""));
        if(locked&&over(x,y,w,17))tooltip=tr("locked");
    }
    private void settings(GuiGraphics g){
        for(int i=0;i<6;i++)flag(g,79,35+i*21,204,i);
        line(g,164,row.getInt("kind")==2?tr("noSoul"):tr("pool",row.getInt("soul")));
        button(g,79,184,100,"protect",()->{tab=2;protections=true;});button(g,183,184,100,"defaults",()->request(DEFAULTS,0,0,""));
    }
    private List<CompoundTag> splits(){return rows.stream().filter(r->r.getInt("kind")==2).toList();}
    private void group(GuiGraphics g){
        var list=splits();groupPage=Math.min(groupPage,Math.max(0,(list.size()-1)/5));
        line(g,36,tr("escortCount",state.getInt("escorts"),list.size()));
        for(int i=0;i<5 && groupPage*5+i<list.size();i++){
            int j=groupPage*5+i;var r=list.get(j);
            btn(g,79,52+i*20,204,Component.literal("#"+(j+1)+"  "+Math.round(r.getFloat("hp"))+"/"+Math.round(r.getFloat("max"))+"  "+r.getInt("distance")+"m  ").append(status(r)),selected.equals(r.getUUID("uuid")),true,()->{select(r);tab=0;});
        }
        btn(g,79,155,40,Component.literal("<"),false,groupPage>0,()->groupPage--);label(g,160,160,60,Component.literal((groupPage+1)+" / "+Math.max(1,(list.size()+4)/5)),0xffd9c8fc);
        btn(g,243,155,40,Component.literal(">"),false,(groupPage+1)*5<list.size(),()->groupPage++);
        for(int i=0;i<3;i++){int j=i;btn(g,78+70*i,184,65,tr("batch"+i),false,!list.isEmpty(),()->request(BATCH,j,0,""));}
    }
    private void toggle(GuiGraphics g,int x,int y,int w,int i){boolean on=StormDiet.enabled(diet,i);btn(g,x,y,w,Component.literal(on?"[+] ":"[-] ").append(tr(StormDiet.KEYS[i])),on,true,()->request(DIET,i,on?0:1,""));}
    private void dietPage(GuiGraphics g){
        if(protections){for(int i=5;i<10;i++)toggle(g,79,36+(i-5)*23,204,i);line(g,156,tr("priority"));button(g,79,182,100,"back",()->protections=false);button(g,183,182,100,"resetDiet",()->request(RESET,0,0,""));return;}
        toggle(g,78,32,102,0);button(g,184,32,102,"protect",()->protections=true);
        for(int i=1;i<=4;i++)toggle(g,78+(i-1)*53,51,50,i);
        ghost(g,0,72);ghost(g,1,92);
        line(g,114,tr(slot<0?"register":"place"));
        grid(g,129,3,0xff695378);
        grid(g,187,1,0xff695378);
        for(int i=0;i<36;i++){
            int j=(i+9)%36,x=99+18*(i%9),y=129+18*(i/9)+(i>=27?4:0);ItemStack stack=minecraft.player.getInventory().getItem(j);
            icon(g,x,y,stack,j==slot);hits.add(new Hit(x,y,17,17,k->slot=k==0&&!stack.isEmpty()?j:-1));
        }
    }
    private void grid(GuiGraphics g,int y,int rows,int rim){
        int x=99, bottom=y+18*rows-2, right=x+9*18-2;
        g.fill(x-2,y-2,right+2,bottom+2,rim);
        g.fill(x-1,y-1,right+1,bottom+1,0xff100d19);
        g.fill(x,y,right,bottom,0xff42394f);
        g.fill(right,y,right+1,bottom+1,0xff897798);
        g.fill(x,bottom,right,bottom+1,0xff897798);
        for(int col=x+16;col<right;col+=18){
            g.fill(col,y,col+1,bottom,0xff776786);
            g.fill(col+1,y,col+2,bottom,0xff211a2e);
        }
        for(int line=y+16;line<bottom;line+=18){
            g.fill(x,line,right,line+1,0xff776786);
            g.fill(x,line+1,right,line+2,0xff211a2e);
        }
    }
    private void icon(GuiGraphics g,int x,int y,ItemStack s,boolean selected){
        if(selected){g.fill(x-1,y-1,x+17,y+17,0xfff7d383);g.fill(x,y,x+16,y+16,0xff42394f);}
        if(!s.isEmpty()){
            g.renderItem(s,x,y);
            if(y>=129) g.renderItemDecorations(font,s,x,y);
        }
        if(over(x,y,17,17)){
            g.fill(x,y,x+16,y+16,300,0x66ffffff);
            if(!s.isEmpty())hover=s;
        }
    }
    private void ghost(GuiGraphics g,int type,int y){
        grid(g,y,1,type==0?0xff569781:0xffa45571);
        List<String> ids=diet.getCompound(type==0?StormDiet.ALLOW:StormDiet.DENY).getAllKeys().stream().sorted().toList();
        int last=ids.size()/9;int page=Math.max(0,Math.min(last,type==0?allowPage:denyPage));
        if(type==0)allowPage=page;else denyPage=page;
        label(g,76,y+4,21,Component.literal((type==0?"+":"-")+(page+1)),type==0?0xff94f7cd:0xffff9da7);
        if(over(75,y,22,17))tooltip=tr(type==0?"allow":"deny",page+1,last+1);
        for(int i=0;i<9;i++){
            int j=page*9+i,x=99+i*18;String id=j<ids.size()?ids.get(j):"";var key=ResourceLocation.tryParse(id);
            var item=key==null?null:ForgeRegistries.ITEMS.getValue(key);icon(g,x,y,item==null?ItemStack.EMPTY:new ItemStack(item),false);
            if(over(x,y,17,17)&&!id.isEmpty()){hover=null;tooltip=Component.literal((item==null?"?":item.getDescription().getString())+" · "+id).append(" ").append(tr("remove"));}
            hits.add(new Hit(x,y,17,17,k->{
                if(k==1&&!id.isEmpty()) request(REMOVE,0,type,id);
                else if(k==0 && slot>=0){var stack=minecraft.player.getInventory().getItem(slot);var name=ForgeRegistries.ITEMS.getKey(stack.getItem());if(name!=null&&!stack.isEmpty())request(ADD,slot,type,name.toString());slot=-1;}
            }));
        }
        btn(g,262,y,13,Component.literal("<"),false,page>0,()->{if(type==0)allowPage--;else denyPage--;});
        btn(g,276,y,13,Component.literal(">"),false,page<last,()->{if(type==0)allowPage++;else denyPage++;});
    }
    private void preview(GuiGraphics g,int kind,int size,float delta){
        if(core==null){var models=minecraft.getEntityModels();core=models.bakeLayer(WitherStormModel.LAYER);head=models.bakeLayer(WitherStormHeadModel.LAYER);arm=models.bakeLayer(WitherStormTentacleModel.LAYER);body=models.bakeLayer(WitherStormBodyModel.LAYER);early=models.bakeLayer(CommandBlockWitherModel.LAYER);matter=models.bakeLayer(CommandBlockWitherBodyModel.LAYER);motion=new StormTentacleMotion(arm,false);}
        var pose=g.pose();g.flush();g.enableScissor(l+78,t+35,l+157,t+108);pose.pushPose();
        try{
            float hp=row.getFloat("max");float s=kind==0?(size>=12250?3:9):Math.min(.86f,32/Math.max(30,hp*.00125f));
            pose.translate(117,kind==0?79:kind==2?61:66+Math.min(29,hp*.0002),90);pose.scale(s,s,-s);pose.mulPose(Axis.YP.rotationDegrees(20*Mth.sin((ticks+delta)*.025f)));
            if(kind==0){
                pose.scale(2,2,2);pose.translate(0,-1.501,0);paint(g,early,size>=5000?CommandBlockWitherRenderer.TEXTURE_CYCLOPTIC:CommandBlockWitherRenderer.TEXTURE);
                if(size>=1000){pose.scale(1.51f,1.51f,1.51f);if(size>=12250)pose.scale(4,4,4);paint(g,matter,CommandBlockWitherBodyLayer.TEXTURE_SMALL);}
            }else{
                core.getChild("command_block").visible=kind!=2;paint(g,core,WitherStormRenderer.TEXTURE);
                pose.pushPose();WitherStormBodyLayer.transformBody(pose,kind==2?1000:hp,size,false,ticks+delta);paint(g,body,WitherStormRenderer.TEXTURE_OUTER);pose.popPose();
                for(int i=0;i<5;i++){motion.apply(i+row.getInt("id"),ticks+delta);pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(i*72));pose.translate(0,i%2==0?7:-4,0);pose.scale(1.5f,1.5f,1.5f);paint(g,arm,WitherStormRenderer.TEXTURE_OUTER);pose.popPose();}
                // 预览框内躯体随成长缩小，但脸不能缩到不足一像素。按预览基础比例在前景单独布置三首。
                pose.popPose();pose.pushPose();
                pose.translate(117,kind==2?61:66+Math.min(29,hp*.0002),90+32);
                pose.scale(.86f,.86f,-.86f);
                for(int i=-1;i<=1;i++){pose.pushPose();pose.translate(i*20,i==0?0:-10,i==0?-7:-4);pose.scale(2,2,2);paint(g,head,ResourceLocation.fromNamespaceAndPath("goety_storm","textures/entity/wither_storm_head.png"));
                    head.render(pose,g.bufferSource().getBuffer(RenderType.eyes(ResourceLocation.fromNamespaceAndPath(
                            WitherStormMod.MOD_ID,"textures/storm/wither_storm_head.png"))),0xf000f0,OverlayTexture.NO_OVERLAY);
                    pose.popPose();}
            }
            g.flush();
        }finally{pose.popPose();g.disableScissor();}
    }
    private void paint(GuiGraphics g,ModelPart part,ResourceLocation tex){part.render(g.pose(),g.bufferSource().getBuffer(RenderType.entityCutoutNoCull(tex)),0xf000f0,OverlayTexture.NO_OVERLAY);}
}
