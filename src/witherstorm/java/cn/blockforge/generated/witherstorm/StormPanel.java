package cn.blockforge.generated.witherstorm;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;

/** 客户端只提交意图；实体、手持物、物品栏和所有权都在服务端重新读取。 */
final class StormPanel {
    static final String PREFIX="panel.goety_storm.";
    static final UUID NONE=new UUID(0,0);
    static final int SYNC=0,ORDER=1,CLEAR=2,FLAG=3,DIET=4,ADD=5,REMOVE=6,RESET=7,BATCH=8,DEFAULTS=9;
    private static final SimpleChannel NET=NetworkRegistry.newSimpleChannel(ResourceLocation.fromNamespaceAndPath("goety_storm","control"),()->"1","1"::equals,"1"::equals);
    private static final Map<ServerPlayer,Long> refresh=new WeakHashMap<>();
    record Request(int op,UUID target,int index,int value,String id){
        void write(FriendlyByteBuf b){b.writeByte(op);b.writeUUID(target);b.writeVarInt(index);b.writeVarInt(value);b.writeUtf(id,256);}
        static Request read(FriendlyByteBuf b){return new Request(b.readUnsignedByte(),b.readUUID(),b.readVarInt(),b.readVarInt(),b.readUtf(256));}
    }
    record State(boolean open,CompoundTag tag){
        void write(FriendlyByteBuf b){b.writeBoolean(open);b.writeNbt(tag);}
        static State read(FriendlyByteBuf b){return new State(b.readBoolean(),b.readNbt());}
    }
    static void register(){
        NET.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER).encoder(Request::write).decoder(Request::read)
                .consumerMainThread((p,c)->handle(c.get().getSender(),p)).add();
        NET.messageBuilder(State.class,1,NetworkDirection.PLAY_TO_CLIENT).encoder(State::write).decoder(State::read)
                .consumerMainThread((p,c)->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->StormPanelScreen.receive(p))).add();
    }
    static void send(Request r){NET.sendToServer(r);}
    static boolean held(net.minecraft.world.entity.player.Player p){return p.isAlive() && !p.isSpectator() && p.isHolding(WitherStormMod.CONTROLLER.get());}
    private static boolean owned(ServerPlayer p,LivingEntity e){return (e instanceof CommandBlockWitherEntity || e instanceof WitherStormEntity) && e.isAlive() && e.level()==p.level() && ((Summoned)e).getTrueOwner()==p;}
    private static List<Summoned> list(ServerPlayer p){
        return StormHorizon.loaded(p.serverLevel()).stream().filter(e->owned(p,e)).map(e->(Summoned)e)
                .sorted(Comparator.comparingInt((Summoned s)->StormOrders.of(s).split()?2:s instanceof WitherStormEntity?0:1).thenComparingInt(Summoned::getId)).toList();
    }
    static void open(ServerPlayer p,LivingEntity selected,boolean mount){
        if(!held(p)) return;
        if(selected!=null && !owned(p,selected)){p.displayClientMessage(Component.translatable(PREFIX+"denied"),true);return;}
        List<Summoned> all=list(p);
        if(mount){
            var best=all.stream().filter(s->s instanceof WitherStormEntity w && w.getCenterHead()!=null && w.getCenterHead().getRider()==null)
                    .min(Comparator.comparingDouble(s->s.distanceToSqr(p))).orElse(null);
            if(best!=null) StormOrders.of(best).order(StormOrders.BOARD);
            p.displayClientMessage(Component.translatable(PREFIX+(best==null?"noneRide":"approach")),true);return;
        }
        reply(p,all,selected==null?NONE:selected.getUUID(),true,"");
    }
    private static void handle(ServerPlayer p,Request r){
        if(p==null || !held(p)) return;
        long now=p.level().getGameTime();
        if(r.op==SYNC && now==refresh.getOrDefault(p,Long.MIN_VALUE)) return;
        refresh.put(p,now);
        List<Summoned> all=list(p);
        var s=all.stream().filter(e->e.getUUID().equals(r.target)).findFirst().orElse(null);
        int i=r.index,v=r.value;
        CompoundTag diet=StormDiet.of(p);
        String note="";
        if(r.op==DIET && i>=0 && i<StormDiet.KEYS.length) diet.putBoolean(StormDiet.KEYS[i],v!=0);
        else if(r.op==RESET) diet.getAllKeys().stream().toList().forEach(diet::remove);
        else if((r.op==ADD || r.op==REMOVE) && (v==0 || v==1)) {
            String key=v==0?StormDiet.ALLOW:StormDiet.DENY;
            CompoundTag entries=StormDiet.child(diet,key);
            if(r.op==REMOVE) entries.remove(r.id);
            else if(i>=0 && i<36){
                var stack=p.getInventory().getItem(i);
                var id=ForgeRegistries.ITEMS.getKey(stack.getItem());
                if(id==null || !id.toString().equals(r.id) || StormDiet.protectedItem(stack)) note="protected";
                else if(entries.size()>=StormDiet.LIMIT && !entries.contains(r.id)) note="full";
                else {
                    entries.putBoolean(r.id,true);
                    StormDiet.child(diet,v==0?StormDiet.DENY:StormDiet.ALLOW).remove(r.id);
                }
            }
        } else if(r.op==BATCH && i>=0 && i<=2){
            for(var mob:all) if(mob instanceof WitherStormEntity w && w.doesntContainACommandBlock()) {
                if(i==2){w.assignSeat(null);w.orders.order(StormOrders.FOLLOW);}
                else w.orders.order(i==0?StormOrders.CALL:StormOrders.HOLD);
            }
            if(i==2) StormFormation.assign(all.stream().filter(WitherStormEntity.class::isInstance).map(WitherStormEntity.class::cast).collect(java.util.stream.Collectors.toCollection(ArrayList::new)));
        } else if(r.op!=SYNC){
            if(s==null) note="gone";
            else {
                StormOrders o=StormOrders.of(s);
                switch(r.op){
                    case ORDER -> {
                        if(i<0 || i>StormOrders.BOARD) return;
                        if(i==StormOrders.BOARD && (!(s instanceof WitherStormEntity w) || w.getCenterHead()==null || w.getCenterHead().getRider()!=null)) note="noneRide";
                        else o.order(i);
                    }
                    case CLEAR -> o.clear();
                    case FLAG -> {if(i==4&&!terrain(p)) note="locked";else o.enabled(i,v!=0);}
                    case DEFAULTS -> {for(int j=0;j<StormOrders.FLAGS.length;j++) if(j!=4 || terrain(p)) o.enabled(j,true);o.order(StormOrders.FOLLOW);}
                    default -> {return;}
                }
            }
        }
        reply(p,all,r.target,false,note);
    }
    private static boolean terrain(ServerPlayer p){return WitherStormConfig.blockDestructionAllowed() && p.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);}
    private static void reply(ServerPlayer p,List<Summoned> all,UUID selected,boolean open,String note){
        CompoundTag result=new CompoundTag();ListTag rows=new ListTag();
        if(!all.isEmpty()) {
            boolean present=false;
            for(var mob:all) if(mob.getUUID().equals(selected)){present=true;break;}
            if(!present) selected=all.get(0).getUUID();
        }
        result.putUUID("selected",selected);result.put("diet",StormDiet.of(p).copy());result.putBoolean("terrain",terrain(p));result.putString("note",note);
        result.putString("dim",p.level().dimension().location().toString());
        int escorts=0;
        for(Summoned mob:all){
            var row=new CompoundTag();StormOrders o=StormOrders.of(mob);
            WitherStormEntity w=mob instanceof WitherStormEntity storm?storm:null;
            int kind=w==null?0:o.split()?2:1;
            row.putUUID("uuid",mob.getUUID());row.putInt("id",mob.getId());row.putInt("kind",kind);
            row.putString("name",mob.getName().getString());row.putFloat("hp",mob.getHealth());row.putFloat("max",mob.getMaxHealth());
            row.putInt("evolve",WitherStormConfig.EVOLVE.get());
            row.putInt("size",w==null?((CommandBlockWitherEntity)mob).getSize():w.getSize());
            row.putInt("phase",w==null?((CommandBlockWitherEntity)mob).getFormStage():w.getPhase());
            row.putInt("mode",o.mode());row.putBoolean("busy",mob.getTarget()!=null);
            if(w!=null){row.putBoolean("feeding",w.capturing());row.putBoolean("escort",w.escort!=null);if(w.escort!=null)escorts++;}
            row.putInt("distance",Math.round(mob.distanceTo(p)));
            if(selected.equals(mob.getUUID())){
                row.putInt("x",mob.getBlockX());row.putInt("y",mob.getBlockY());row.putInt("z",mob.getBlockZ());
                row.putInt("armor",mob.getArmorValue());row.putInt("tough",(int)mob.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
                int sk=StormMinions.skeletonCount(p.serverLevel(),mob),vg=StormMinions.vanguardCount(p.serverLevel(),mob);
                int limit=kind==2?StormMinions.SKELETON_LIMIT_SPLIT:kind==1?StormMinions.SKELETON_LIMIT_WITHER_STORM:StormMinions.SKELETON_LIMIT_COMMAND_BLOCK_WITHER;
                var quota=StormFormationQuota.plan(row.getInt("phase"),limit,kind!=0,kind==2,sk,vg);
                row.putInt("sk",sk);row.putInt("cap",quota.skeletonCap());
                row.putInt("vg",vg);row.putInt("vgCap",quota.vanguardCap());
                row.putInt("soul",mob.getPersistentData().getInt("StormOwnerSoulPool"));
                for(int i=0;i<StormOrders.FLAGS.length;i++) if(o.supports(i)) row.putBoolean(StormOrders.FLAGS[i],o.enabled(i));
            }
            rows.add(row);
        }
        result.put("rows",rows);result.putInt("escorts",escorts);
        NET.send(PacketDistributor.PLAYER.with(()->p),new State(open,result));
    }
}
