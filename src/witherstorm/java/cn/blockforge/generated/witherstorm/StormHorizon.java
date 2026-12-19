package cn.blockforge.generated.witherstorm;

import java.util.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** 仅同步已加载风暴的远景快照，不增加区块票、不扩大实体追踪范围。 */
@Mod.EventBusSubscriber(modid = WitherStormMod.MOD_ID)
public final class StormHorizon {
    static final int RANGE = 1536, INTERVAL = 10, LIMIT = 8;
    private static final Map<ServerLevel, Set<LivingEntity>> ACTIVE = new WeakHashMap<>();
    static Set<LivingEntity> loaded(ServerLevel level){return ACTIVE.getOrDefault(level,Collections.emptySet());}
    private static final Set<ServerPlayer> WATCHING = Collections.newSetFromMap(new WeakHashMap<>());
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID, "horizon"), () -> "7",
            "7"::equals, "7"::equals);
    private static final String VISUAL_ID="goety_storm:visual_id";
    private static final Set<ServerLevel> DIRTY=Collections.newSetFromMap(new WeakHashMap<>());

    record View(int id, Vec3 pos, float yaw, int size, float maxHealth, boolean split, boolean early, boolean shifting, UUID visualId) {
        View(LivingEntity e) {
            this(e.getId(), e.position(), e.yBodyRot, e instanceof WitherStormEntity s ? s.getSize()
                    : ((CommandBlockWitherEntity)e).getSize(), e.getMaxHealth(),
                    e instanceof WitherStormEntity s && s.doesntContainACommandBlock(), e instanceof CommandBlockWitherEntity, e.isShiftKeyDown(),
                    e.getPersistentData().getUUID(VISUAL_ID));
        }

        void write(FriendlyByteBuf b) {
            b.writeVarInt(id); b.writeDouble(pos.x); b.writeDouble(pos.y); b.writeDouble(pos.z);
            b.writeFloat(yaw); b.writeVarInt(size); b.writeFloat(maxHealth); b.writeBoolean(split); b.writeBoolean(early); b.writeBoolean(shifting);
            b.writeUUID(visualId);
        }

        static View read(FriendlyByteBuf b) {
            return new View(b.readVarInt(), new Vec3(b.readDouble(), b.readDouble(), b.readDouble()),
                    b.readFloat(), b.readVarInt(), b.readFloat(), b.readBoolean(), b.readBoolean(), b.readBoolean(), b.readUUID());
        }
    }

    record Snapshot(ResourceLocation dimension, List<View> views) {
        void write(FriendlyByteBuf b) {
            b.writeResourceLocation(dimension); b.writeVarInt(views.size());
            for (View v : views) v.write(b);
        }
        static Snapshot read(FriendlyByteBuf b) {
            ResourceLocation dim = b.readResourceLocation();
            int n = b.readVarInt();
            if (n < 0 || n > LIMIT) throw new IllegalArgumentException("Invalid Wither Storm snapshot count: " + n + " (expected 0 to " + LIMIT + ")");
            List<View> list = new ArrayList<>(n);
            for (int i=0; i<n; ++i) list.add(View.read(b));
            return new Snapshot(dim, list);
        }
    }

    record Transition(ResourceLocation dimension,int source,int result,Vec3 pos,float yaw,boolean split,boolean preview,UUID barId) {
        void write(FriendlyByteBuf b) {
            b.writeResourceLocation(dimension);b.writeVarInt(source);b.writeVarInt(result);
            b.writeDouble(pos.x);b.writeDouble(pos.y);b.writeDouble(pos.z);b.writeFloat(yaw);b.writeBoolean(split);b.writeBoolean(preview);
            if(barId!=null)b.writeUUID(barId);
        }
        static Transition read(FriendlyByteBuf b) {
            return new Transition(b.readResourceLocation(),b.readVarInt(),b.readVarInt(),new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),b.readFloat(),b.readBoolean(),b.readBoolean(),b.readableBytes()>=16?b.readUUID():null);
        }
    }
    static void transition(LivingEntity source,LivingEntity result,boolean split,boolean preview) {
        UUID bar=!split && !preview && source instanceof CommandBlockWitherEntity && result instanceof WitherStormEntity storm
                ?storm.stormBarId():null;
        Transition packet=new Transition(source.level().dimension().location(),source.getId(),result.getId(),source.position(),source.yBodyRot,split,preview,bar);
        for(ServerPlayer p:((ServerLevel)source.level()).players()) if(p.distanceToSqr(source)<RANGE*RANGE)
            CHANNEL.send(PacketDistributor.PLAYER.with(()->p),packet);
    }
    static void register() {
        CHANNEL.messageBuilder(SkullView.class,3,NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SkullView::write).decoder(SkullView::read)
                .consumerMainThread((packet,context)->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        ()->()->LegacyStormShots.receive(packet))).add();
        CHANNEL.messageBuilder(MinionView.class,2,NetworkDirection.PLAY_TO_CLIENT)
                .encoder(MinionView::write).decoder(MinionView::read)
                .consumerMainThread((packet,context)->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        ()->()->StormMinionClient.accept(packet))).add();
        CHANNEL.messageBuilder(Transition.class,1,NetworkDirection.PLAY_TO_CLIENT)
                .encoder(Transition::write).decoder(Transition::read)
                .consumerMainThread((packet,context)->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->StormTransition.accept(packet))).add();
        CHANNEL.messageBuilder(Snapshot.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(Snapshot::write).decoder(Snapshot::read)
                .consumerMainThread((packet, context) -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> StormSky.accept(packet))).add();
    }

    // 旧本体没有风暴弹体外观包。只在开始追踪和实际爆炸时发送，绝不重放爆炸伤害。
    record SkullView(ResourceLocation dimension,int id,UUID uuid,int style,Vec3 position,Vec3 velocity,Vec3 power,float radius){
        SkullView(net.minecraft.world.entity.projectile.AbstractHurtingProjectile shot,int style,float radius){
            this(shot.level().dimension().location(),shot.getId(),shot.getUUID(),style,shot.position(),shot.getDeltaMovement(),
                    new Vec3(shot.xPower,shot.yPower,shot.zPower),radius);
        }
        void write(FriendlyByteBuf b){
            b.writeResourceLocation(dimension);b.writeVarInt(id);b.writeUUID(uuid);b.writeByte(style);
            b.writeDouble(position.x);b.writeDouble(position.y);b.writeDouble(position.z);
            b.writeDouble(velocity.x);b.writeDouble(velocity.y);b.writeDouble(velocity.z);
            b.writeDouble(power.x);b.writeDouble(power.y);b.writeDouble(power.z);b.writeFloat(radius);
        }
        static SkullView read(FriendlyByteBuf b){
            return new SkullView(b.readResourceLocation(),b.readVarInt(),b.readUUID(),b.readUnsignedByte(),new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),
                    new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),b.readFloat());
        }
    }
    private static int skullStyle(net.minecraft.world.entity.Entity e){
        if(e instanceof WitherStormSkullEntity)return 7;
        return e instanceof cn.blockforge.generated.goetysupreme.entity.EnhancedWitherSkull
                && e.getPersistentData().getBoolean("goety_storm:side_skull")?8:0;
    }
    @SubscribeEvent public static void skullStart(net.minecraftforge.event.entity.player.PlayerEvent.StartTracking event){
        if(!(event.getTarget() instanceof net.minecraft.world.entity.projectile.AbstractHurtingProjectile shot)
                || !(event.getEntity() instanceof ServerPlayer player) || SupremeFeatures.SKULL_FX)return;
        int style=skullStyle(shot);
        if(style!=0)CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new SkullView(shot,style,0));
    }
    @SubscribeEvent public static void skullImpact(net.minecraftforge.event.level.ExplosionEvent.Detonate event){
        if(!(event.getLevel() instanceof ServerLevel) || SupremeFeatures.SKULL_FX
                || !(event.getExplosion().getDirectSourceEntity() instanceof net.minecraft.world.entity.projectile.AbstractHurtingProjectile shot))return;
        int style=skullStyle(shot);
        if(style==0)return;
        float radius=shot instanceof WitherStormSkullEntity storm?storm.impactRadius():
                ((cn.blockforge.generated.goetysupreme.entity.EnhancedWitherSkull)shot).explosionPower();
        if(radius>0)CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(()->shot),new SkullView(shot,style,radius));
    }

    record MinionView(int id,UUID uuid,boolean skeleton,boolean large){
        MinionView(LivingEntity entity){this(entity.getId(),entity.getUUID(),
                StormMinions.SKELETON.equals(entity.getPersistentData().getString(StormMinions.KEY_MINION)),
                entity.getPersistentData().getBoolean(StormMinions.LARGE));}
        void write(FriendlyByteBuf b){b.writeVarInt(id);b.writeUUID(uuid);b.writeBoolean(skeleton);b.writeBoolean(large);}
        static MinionView read(FriendlyByteBuf b){return new MinionView(b.readVarInt(),b.readUUID(),b.readBoolean(),b.readBoolean());}
    }
    static void refreshMinion(LivingEntity mob){
        if(mob.isAddedToWorld() && !mob.level().isClientSide)
            CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(()->mob),new MinionView(mob));
    }
    @SubscribeEvent public static void trackMinion(net.minecraftforge.event.entity.player.PlayerEvent.StartTracking event){
        if(event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof LivingEntity mob && StormMinions.isStormMinion(mob))
            CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new MinionView(mob));
    }

    @SubscribeEvent
    public static void enter(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof LivingEntity e
                && (e instanceof WitherStormEntity || e instanceof CommandBlockWitherEntity)) {
            Set<LivingEntity> set=ACTIVE.computeIfAbsent(level, k -> Collections.newSetFromMap(new WeakHashMap<>()));
            // 收纳器会重新分配实体 UUID，Forge 持久数据随原实体保存。复制物品同时放出时另分身份。
            var tag=e.getPersistentData();
            if (!tag.hasUUID(VISUAL_ID) || set.stream().anyMatch(other -> other!=e && other.isAlive()
                    && other.getPersistentData().hasUUID(VISUAL_ID)
                    && other.getPersistentData().getUUID(VISUAL_ID).equals(tag.getUUID(VISUAL_ID)))) {
                tag.putUUID(VISUAL_ID,UUID.randomUUID());
            }
            set.add(e);
            DIRTY.add(level);
        }
    }

    @SubscribeEvent
    public static void leave(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof LivingEntity e
                && (e instanceof WitherStormEntity || e instanceof CommandBlockWitherEntity)) {
            Set<LivingEntity> set = ACTIVE.get(level);
            if (set != null) set.remove(e);
            DIRTY.add(level);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (!(event.level instanceof ServerLevel level)) return;
        if (event.phase == TickEvent.Phase.START) {
            // 使用全部已加载风暴，不能受每位玩家的八条远景快照限制。
            StormFormation.update(level,ACTIVE.get(level));
            return;
        }
        if (!DIRTY.remove(level) && level.getGameTime() % INTERVAL != 0) return;
        Set<LivingEntity> set = ACTIVE.get(level);
        if ((set == null || set.isEmpty()) && WATCHING.isEmpty()) return;
        for (ServerPlayer player : level.players()) {
            List<View> views = set == null ? List.of() : set.stream().filter(e -> e.level() == level && e.isAlive()
                    && !e.isInvisible() && e.position().subtract(player.position()).horizontalDistanceSqr() < RANGE * RANGE
                    && (!(e instanceof CommandBlockWitherEntity c) || c.getSize() >= 6000))
                    .sorted(Comparator.comparingInt((LivingEntity e)->e instanceof WitherStormEntity s && !s.doesntContainACommandBlock()?0:1)
                            .thenComparingDouble(e -> e.position().subtract(player.position()).horizontalDistanceSqr()))
                    .limit(LIMIT).map(View::new).toList();
            if (views.isEmpty() && !WATCHING.remove(player)) continue;
            if (!views.isEmpty()) WATCHING.add(player);
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Snapshot(level.dimension().location(), views));
        }
    }

}
