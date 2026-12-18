package cn.blockforge.generated.witherstorm;

import cn.blockforge.generated.goetysupreme.api.EntityDamageCapHolder;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.OwnerBoundLoot;
import cn.blockforge.generated.goetysupreme.util.SupremeBossHurt;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.utils.ModDamageSource;
import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

public class WitherStormEntity extends Summoned
        implements RangedAttackMob, StormJukeboxDance.Dancer, EntityDamageCapHolder {

    public static final int MIN_SIZE = 12500;

    public static final int DEVOURER_SIZE = 50000;

    public static final int THUNDER_SIZE = 250000;

    public static final int FISSION_SIZE = 300000;

    /** 唱片已发放标记（持久化到 persistentData，避免存档重载后重复给）。 */
    private static final String DISC_GIVEN_TAG = "StormDiscGiven";

    private static final int STORM_SKELETON_COUNT = 8;
    private static final int STORM_SKELETON_SUMMON_INTERVAL = 20 * 60;

    private static final int PLAIN_WITHER_FIRST_SUMMON_TICKS = 20 * 60 * 2;

    private static final int PLAIN_WITHER_SUMMON_INTERVAL = 20 * 60 * 10;

    private static final float BODY_DAMAGE_CAP_FRACTION = 0.10F;

    private static final int MAX_TERRAIN_ATTEMPTS = 400;

    private static final int VACUUM_ATTRACT_INTERVAL = 2;

    public static final float SPLIT_SCALE = 0.5F;

    private static final double SPLIT_OWNER_RADIUS = 36.0D;
    private static final double SPLIT_OWNER_HEIGHT = 20.0D;
    private static final double SPLIT_OWNER_DIVE = 30.0D;

    private static final double FULL_OWNER_RADIUS = 48.0D;
    private static final double FULL_OWNER_HEIGHT = 40.0D;
    private static final double FULL_OWNER_DIVE = 60.0D;

    private static final double FULL_OWNER_TELEPORT = 220.0D;
    private static final double SPLIT_OWNER_TELEPORT = 120.0D;

    private static final double FLIGHT_ARRIVE_EPSILON = 6.0D;

    private static final double FLIGHT_MAX_THRUST = 0.2D;

    private static final int FLIGHT_STUCK_TICKS = 40;

    private static final int VACUUM_FALLING_HIT_BUDGET = 8;

    private static final int MAX_DEATH_OBSIDIAN_STACKS = 256;

    private static final int MAX_DEATH_XP = 50_000;

    private static final EntityDataAccessor<Integer> DATA_SIZE =
            SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Boolean> DATA_NO_COMMAND_BLOCK =
            SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable private WitherStormHeadEntity centerHead;
    @Nullable private WitherStormHeadEntity rightHead;
    @Nullable private WitherStormHeadEntity leftHead;
    @Nullable private WitherStormTentacleEntity tentacle1;
    @Nullable private WitherStormTentacleEntity tentacle2;
    @Nullable private WitherStormTentacleEntity tentacle3;
    @Nullable private WitherStormTentacleEntity tentacle4;
    @Nullable private WitherStormTentacleEntity tentacle5;
    @Nullable private WitherStormTentacleDevourerEntity tentacledevourer1;
    @Nullable private WitherStormTentacleDevourerEntity tentacledevourer2;


    private int plainWitherSummonTimer = -1;

    private boolean griefing = true;

    private static final EntityDataAccessor<java.util.Optional<BlockPos>> DANCE_POS=SynchedEntityData.defineId(WitherStormEntity.class,EntityDataSerializers.OPTIONAL_BLOCK_POS);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.goety_storm.wither_storm"),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);

    @Nullable StormFormation.Seat escort;
    private double orbitTime;

    void assignSeat(@Nullable StormFormation.Seat next) {
        if (java.util.Objects.equals(escort,next)) return;
        escort=next;
        if (getMoveControl() instanceof StormMoveControl control) control.resetWaypoint();
    }

    private boolean orbiting() {
        return escort!=null && escort.center().isAlive() && escort.center().level()==level()
                && getRiddenHeadRider()==null && !isCommanded() && !isStaying();
    }

    private double simulationRange() {
        return Math.max(1,((ServerLevel)level()).getServer().getPlayerList().getSimulationDistance()-1)*16.0;
    }

    private double orbitRadius(LivingEntity owner) {
        return StormFormation.radius(getMaxHealth(),simulationRange(),position().subtract(owner.position()).horizontalDistance());
    }

    private Vec3 orbitPoint(LivingEntity owner) {
        WitherStormEntity center=escort.center();
        double radius=center.orbitRadius(owner);
        Vec3 point=center.position().add(StormFormation.offset(center.orbitTime,radius,escort.index()));
        return StormFormation.constrain(new Vec3(point.x,Mth.clamp(point.y,0,200),point.z),owner.position(),simulationRange());
    }

    private static final EntityDataAccessor<Integer> DEATH_PHASE=SynchedEntityData.defineId(WitherStormEntity.class,EntityDataSerializers.INT);
    private int deathTicks;
    int deathPhase(){return entityData.get(DEATH_PHASE);}

    private boolean deathFinished;

    private static final TicketType<String> STORM_CHUNK_TICKET =
            TicketType.create("goety_storm_wither_storm", (a, b) -> 0, 0);

    private long loadedChunk = Long.MIN_VALUE;

    private int teleportCooldown;
    final StormOrders orders=new StormOrders(this);
    void clearPartTargets(){for(var part:allParts()){part.setTarget(null);part.setLastHurtByMob(null);}}
    boolean boarding(WitherStormPartEntity part){return centerHead==part && orders.mode()==StormOrders.BOARD;}
    boolean capturing(){return (centerHead!=null&&centerHead.feeding()) || (leftHead!=null&&leftHead.feeding()) || (rightHead!=null&&rightHead.feeding());}

    public WitherStormEntity(EntityType<? extends WitherStormEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setNoGravity(true);
        this.setHostile(false);
        this.moveControl = new StormMoveControl(this);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Summoned.createMobAttributes()
                .add(Attributes.MAX_HEALTH, MIN_SIZE)
                .add(Attributes.FOLLOW_RANGE, 128.0D)
                .add(Attributes.ATTACK_DAMAGE, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.8D)
                .add(Attributes.FLYING_SPEED, 0.8D)
                .add(Attributes.ARMOR, 24.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 20.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DANCE_POS,java.util.Optional.empty());
        this.entityData.define(DATA_SIZE, MIN_SIZE);
        this.entityData.define(DATA_NO_COMMAND_BLOCK, false);
        this.entityData.define(DEATH_PHASE,0);
    }

    @Nullable
    @Override
    public BlockPos getJukeboxToDanceTo() {
        return this.entityData.get(DANCE_POS).orElse(null);
    }

    @Override
    public void setJukeboxToDanceTo(@Nullable BlockPos pos) {
        if(!level().isClientSide)this.entityData.set(DANCE_POS,java.util.Optional.ofNullable(pos));
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        return super.isAlliedTo(entity) || WitherStormAllies.isAllyOf(this.getTrueOwner(), entity);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (isStormFamily(target)) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (isStormFamily(target) || (target!=null && isAllyWith(target))) {
            return;
        }
        super.setTarget(target);
    }

    @Override
    public void overrideSetTarget(@Nullable LivingEntity target) {
        if (isStormFamily(target)) {
            return;
        }
        super.overrideSetTarget(target);
    }

    @Override
    public void normalSetTarget(@Nullable LivingEntity target) {
        if (isStormFamily(target)) {
            return;
        }
        super.normalSetTarget(target);
    }

    static boolean isStormFamily(@Nullable Entity entity) {
        return entity instanceof WitherStormEntity
                || entity instanceof CommandBlockWitherEntity
                || entity instanceof WitherStormPartEntity;
    }

    public int getPhase() {
        int size = this.getSize();
        if (size <= DEVOURER_SIZE) {
            return 0; // Destroyer
        }
        return size <= THUNDER_SIZE ? 1 : 2; // Devourer / ThunderStorm
    }

    public int getSize() {
        return this.entityData.get(DATA_SIZE);
    }

    public boolean doesntContainACommandBlock() {
        return this.entityData.get(DATA_NO_COMMAND_BLOCK);
    }

    public void setNotContainingACommandBlock(boolean value) {
        this.entityData.set(DATA_NO_COMMAND_BLOCK, value);
        this.refreshDimensions();
    }

    public boolean isGriefing() {
        return this.griefing;
    }

    public void setGriefing(boolean griefing) {
        this.griefing = griefing;
    }

    public boolean canDestroyBlocks() {
        return WitherStormConfig.blockDestructionAllowed() && this.griefing;
    }

    public void grow(int size) {
        if (this.level().isClientSide) {
            return;
        }
        this.entityData.set(DATA_SIZE, this.doesntContainACommandBlock() ? MIN_SIZE : size);
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(
                this.doesntContainACommandBlock() ? 1000.0D : size);
    }

    private void tickSummons() {
        if (this.getTrueOwner() == null || this.tickCount <= 0) {
            return;
        }
        if (orders.enabled(1) && this.tickCount % STORM_SKELETON_SUMMON_INTERVAL == 0) {
            StormMinions.summonSkeletons(this, doesntContainACommandBlock() ? 6 : STORM_SKELETON_COUNT);
        }
        if (doesntContainACommandBlock() || !orders.enabled(2)) return;
        if (this.plainWitherSummonTimer < 0) {
            this.plainWitherSummonTimer = PLAIN_WITHER_FIRST_SUMMON_TICKS;
        }
        if (--this.plainWitherSummonTimer <= 0) {
            StormMinions.summonPlainWitherServant(this, StormMinions.PLAIN_WITHER_LIFE_TICKS);
            this.plainWitherSummonTimer = PLAIN_WITHER_SUMMON_INTERVAL;
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.doesntContainACommandBlock()
                ? EntityDimensions.scalable(12.0F, 12.0F)
                : EntityDimensions.scalable(9.0F, 32.0F);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return 0.5F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Growth", this.getSize());
        tag.putBoolean("NoCommandBlock", this.doesntContainACommandBlock());
        tag.putBoolean("StormGriefing", this.griefing);
        tag.putInt("DeathTicks", this.deathTicks);
        tag.putInt("PlainWitherSummonTimer", this.plainWitherSummonTimer);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setNotContainingACommandBlock(tag.getBoolean("NoCommandBlock"));
        if (tag.contains("Growth")) {
            this.grow(tag.getInt("Growth"));
        }
        if (tag.contains("Health", 99)) {
            this.setHealth(tag.getFloat("Health"));
        }
        if (tag.contains("StormGriefing")) {
            this.griefing = tag.getBoolean("StormGriefing");
        }
        int savedDeathTicks = tag.getInt("DeathTicks");
        if (savedDeathTicks > 0 && this.getHealth() <= 0.0F) {
            this.deathTicks = savedDeathTicks;
            if(!doesntContainACommandBlock()) entityData.set(DEATH_PHASE,deathTicks);
            this.deathFinished = savedDeathTicks >= 300;
        }
        if (tag.contains("PlainWitherSummonTimer")) {
            this.plainWitherSummonTimer = tag.getInt("PlainWitherSummonTimer");
        }
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanPassDoors(false);
        return navigation;
    }

    @Override
    public void targetSelectGoal() {
        // 召唤师本体只响应反击和主人相关任务，部件各自主动搜索。
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(goal -> goal.getClass().getName()
                .startsWith("com.Polarice3.Goety.common.entities.ally.Summoned$FollowOwner"));
        this.goalSelector.addGoal(2, new StormRandomFlyGoal(this));
    }

    @Override
    public void travel(Vec3 input) {
        if(!level().isClientSide && orders.steer()) {move(MoverType.SELF,getDeltaMovement());return;}
        float friction = this.getSize() > 250000 ? 0.85F
                : (this.getSize() > 250000 ? 0.88F : 0.91F);
        this.moveRelative(0.02F, input);
        this.move(MoverType.SELF, this.getDeltaMovement());
        Vec3 motion = this.getDeltaMovement().scale(friction);
        double my = motion.y > 1.0D ? 0.0D : motion.y;
        this.setDeltaMovement(
                Mth.clamp(motion.x, -1.0D, 1.0D),
                Mth.clamp(my, -1.0D, 1.0D),
                Mth.clamp(motion.z, -1.0D, 1.0D));
        this.calculateEntityAnimation(false);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isRemoved()) {
            return;
        }
        this.syncBodyYaw();
        StormJukeboxDance.tick(this, this);
        if (this.level().isClientSide) {
            this.clientTick();
            return;
        }
        this.serverTick();
    }

    private void clientTick() {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            WitherStormMusic.tick(this);
        });
        for (int i = 0; i < 15; i++) {
            this.level().addParticle(ParticleTypes.LARGE_SMOKE,
                    this.getX() + (this.random.nextDouble() - 0.5D) * this.getBbWidth() * 12.0D,
                    this.getY() + this.random.nextDouble() * this.getBbHeight() * 48.0D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * this.getBbWidth() * 12.0D,
                    0.0D, 0.0D, 0.0D);
        }
    }

    private void serverTick() {
        if (this.isRemoved()) {
            return;
        }
        this.tickBossBar();
        this.tickChunkLoading();
        if (this.getSize() < MIN_SIZE) {
            this.grow(MIN_SIZE);
        }
        if (this.deathTicks > 0) {
            return;
        }
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(
                this.doesntContainACommandBlock() ? 1000.0D : this.getSize());
        this.getAttribute(Attributes.ARMOR).setBaseValue(this.doesntContainACommandBlock() ? 20.0D : 24.0D);
        this.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(
                this.doesntContainACommandBlock() ? 10.0D : 20.0D);
        this.xpReward = this.getSize();

        // 唱片只给首次。原来和音效一起写在 tickCount == 1 里，而 tickCount 在存档重载后会从 0
        // 重新计数 → 每次加载世界都会再发一张（用户 2026-12-09）。改用持久化标志。
        if (!this.getPersistentData().getBoolean(DISC_GIVEN_TAG) && !this.doesntContainACommandBlock()) {
            LivingEntity initialOwner = this.getTrueOwner();
            if (initialOwner != null) {
                OwnerBoundLoot.deliver(this,
                        new ItemStack(WitherStormMod.MUSIC_DISC_WITHER_STORM_THEME.get()));
                this.getPersistentData().putBoolean(DISC_GIVEN_TAG, true);
            }
        }

        LivingEntity owner = this.getTrueOwner();
        if (owner != null) {
            owner.removeEffect(MobEffects.WITHER);
            if (!doesntContainACommandBlock()) {
                // 大轨道按线速度限速，否则分裂体追不上移动中的轨道点。
                orbitTime+=Math.min(1,64/Math.max(1,orbitRadius(owner)));
            }
        }
        if (this.teleportCooldown > 0) {
            this.teleportCooldown--;
        }
        double teleportLeash = this.doesntContainACommandBlock()
                ? SPLIT_OWNER_TELEPORT
                : FULL_OWNER_TELEPORT;
        if (orders.manual()) {
            // 主人明确下达的悬停与登乘指令优先于公转、随机飞行和常规传送。
        } else if (owner != null && orbiting()) {
            Vec3 point=orbitPoint(owner);
            double leash=escort.center().orbitRadius(owner)+SPLIT_OWNER_TELEPORT;
            if (teleportCooldown<=0 && distanceToSqr(escort.center())>leash*leash
                    && level().hasChunkAt(BlockPos.containing(point))) {
                teleportTo(point.x,point.y,point.z);
                setDeltaMovement(Vec3.ZERO);
                teleportCooldown=60;
            }
        } else if (owner != null && this.teleportCooldown <= 0
                && owner.level() == this.level()
                && this.distanceToSqr(owner) >= teleportLeash * teleportLeash) {
            this.teleportTo(owner.getX(), owner.getY(), owner.getZ());
            this.setDeltaMovement(Vec3.ZERO);
            this.teleportCooldown = 60;
        }

        this.tickFission();
        this.tickLookAround();
        this.tickJukeboxDanceSpread();
        this.tickParts();
        this.tickAvoidAi();
        this.tickTerrainDestruction();
        this.tickVacuum();
        this.tickOwnerExplosion();
        this.tickSummons();
        if (!doesntContainACommandBlock() && orders.enabled(0)) {
            StormSoulGrowth.tickOwnerSoulGrowth(this, this.tickCount, this.getTarget() != null);
        }

        if (this.getSize() >= THUNDER_SIZE && this.tickCount % 40 == 0) {
            ((ServerLevel) this.level()).setWeatherParameters(0, 200, true, true);
        }
        if (isAlive()) this.heal(this.doesntContainACommandBlock() ? 1.0F : 2.0F);
        if(!isSilent() && (tickCount+getId())%100==0) level().broadcastEntityEvent(this,HUM_SOUND);

    }

    /** 只在命令方块凋灵真实进化、完成加入世界后发放。 */
    void awardFullGrowthAdvancement() {
        LivingEntity owner = this.getTrueOwner();
        if (!(owner instanceof ServerPlayer player) || this.level().getServer() == null) {
            return;
        }
        net.minecraft.advancements.Advancement advancement = this.level().getServer().getAdvancements()
                .getAdvancement(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                        "goety_storm", "wither_storm_full"));
        if (advancement != null) {
            player.getAdvancements().award(advancement, "storm_full_growth");
        }
    }

    private void tickLookAround() {
        LivingEntity rider = this.getRiddenHeadRider();
        if (rider != null) {
            if(orders.mode()==StormOrders.BOARD) orders.endBoard();
            float yaw = rider.getYRot();
            this.setYRot(yaw);
            this.setYHeadRot(yaw);
            this.setYBodyRot(yaw);
            return;
        }
        if(orders.manual()) return;
        LivingEntity target = this.getTarget();
        if (target != null) {
            this.getLookControl().setLookAt(target, 3.0F, 0.0F);
            return;
        }
        // 捕食只抑制朝随机航点扭身。推进、护卫公转、追赶主人和传送完全独立。
        if (!isCommanded() && !isShiftKeyDown() && !isStaying()
                && ((centerHead!=null && centerHead.feeding()) || (leftHead!=null && leftHead.feeding())
                    || (rightHead!=null && rightHead.feeding()))) {
            Vec3 forward=Vec3.directionFromRotation(0,getYHeadRot());
            getLookControl().setLookAt(getX()+forward.x,getEyeY(),getZ()+forward.z,3.0F,0.0F);
            return;
        }
        this.getLookControl().setLookAt(this.getMoveControl().getWantedX(), this.getY(),
                this.getMoveControl().getWantedZ(), 3.0F, 0.0F);
    }

    @Nullable
    public WitherStormHeadEntity getCenterHead() {
        return this.centerHead;
    }

    @Nullable
    private LivingEntity getRiddenHeadRider() {
        WitherStormHeadEntity head = this.centerHead;
        if (head == null || !head.isAlive()) {
            return null;
        }
        return head.getRider();
    }

    private void syncBodyYaw() {
        float yaw = this.getYHeadRot();
        this.setYBodyRot(yaw);
        this.setYRot(yaw);
    }

    private void tickBossBar() {
        Component name = this.getName();
        if (!name.equals(this.bossEvent.getName())) {
            this.bossEvent.setName(name);
        }
        this.bossEvent.setProgress(this.getHealth() / Math.max(1.0F, this.getMaxHealth()));
        this.bossEvent.setDarkenScreen(true);
        this.bossEvent.setPlayBossMusic(false);
        if (this.doesntContainACommandBlock()) {
            this.bossEvent.setVisible(false);
            this.bossEvent.removeAllPlayers();
            return;
        }
        this.bossEvent.setVisible(true);
        double range = this.getAttributeValue(Attributes.FOLLOW_RANGE);
        double rangeSqr = range * range;
        for (ServerPlayer player : ((ServerLevel) this.level()).players()) {
            if (this.distanceToSqr(player) <= rangeSqr) {
                this.bossEvent.addPlayer(player);
            } else {
                this.bossEvent.removePlayer(player);
            }
        }
    }

    private void tickChunkLoading() {
        if (this.doesntContainACommandBlock() || !this.isAlive()) {
            this.releaseChunkTicket();
            return;
        }
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        long current = ChunkPos.asLong(this.blockPosition());
        if (current == this.loadedChunk) {
            return;
        }
        this.releaseChunkTicket();
        serverLevel.getChunkSource().addRegionTicket(STORM_CHUNK_TICKET, new ChunkPos(current), 0,
                this.getStringUUID());
        this.loadedChunk = current;
    }

    private void releaseChunkTicket() {
        if (this.loadedChunk == Long.MIN_VALUE) {
            return;
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.getChunkSource().removeRegionTicket(STORM_CHUNK_TICKET,
                    new ChunkPos(this.loadedChunk), 0, this.getStringUUID());
        }
        this.loadedChunk = Long.MIN_VALUE;
    }

    private void tickOwnerExplosion() {
        if(orders.mode()==StormOrders.BOARD) return;
        LivingEntity owner = this.getTrueOwner();
        if (owner == null || this.isShiftKeyDown() || this.level().isClientSide) {
            return;
        }
        if (this.getY() <= owner.getY() && this.getY() >= owner.getY() - 0.5D) {
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), 8.0F,
                    this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                            ? Level.ExplosionInteraction.MOB
                            : Level.ExplosionInteraction.NONE);
        }
    }

    private void tickFission() {
        if (!orders.enabled(3) || this.doesntContainACommandBlock() || this.getSize() < FISSION_SIZE
                || this.tickCount % 1000 != 0) {
            return;
        }
        this.spawnFission();
    }

    boolean spawnFission() {
        if (doesntContainACommandBlock() || !isAlive() || level().isClientSide) return false;
        WitherStormEntity fission = WitherStormEntities.WITHER_STORM.get().create(this.level());
        if (fission == null) {
            return false;
        }
        fission.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
        fission.setNotContainingACommandBlock(true);
        fission.setTrueOwner(this.getTrueOwner());
        fission.orders.inherit(orders);
        fission.setDeltaMovement(this.random.nextDouble() - 0.5D, fission.getDeltaMovement().y,
                this.random.nextDouble() - 0.5D);
        if(!this.level().addFreshEntity(fission)) return false;
        this.grow(Math.max(MIN_SIZE,this.getSize() - MIN_SIZE));
        StormHorizon.transition(this,fission,true,false);
        return true;
    }

    private final WitherStormTentacleEntity[] growthArms=new WitherStormTentacleEntity[StormGrowthArms.REAL];

    private List<WitherStormPartEntity> allParts() {
        List<WitherStormPartEntity> parts = new java.util.ArrayList<>(10);
        for (WitherStormPartEntity part : new WitherStormPartEntity[] {
                this.centerHead, this.rightHead, this.leftHead,
                this.tentacle1, this.tentacle2, this.tentacle3, this.tentacle4, this.tentacle5,
                this.tentacledevourer1, this.tentacledevourer2}) {
            if (part != null) {
                parts.add(part);
            }
        }
        for(var arm:growthArms) if(arm!=null) parts.add(arm);
        return parts;
    }

    private void discardPartsNow() {
        for (WitherStormPartEntity part : this.allParts()) {
            part.discard();
        }
        this.centerHead = null;
        this.rightHead = null;
        this.leftHead = null;
        this.tentacle1 = null;
        this.tentacle2 = null;
        this.tentacle3 = null;
        this.tentacle4 = null;
        this.tentacle5 = null;
        this.tentacledevourer1 = null;
        this.tentacledevourer2 = null;
        java.util.Arrays.fill(growthArms,null);
    }

    private void tickParts() {
        this.centerHead = this.ensureHead(this.centerHead, 1000.0F);
        this.rightHead = this.ensureHead(this.rightHead, 1000.0F);
        this.leftHead = this.ensureHead(this.leftHead, 1000.0F);
        this.tentacle1 = this.ensureTentacle(this.tentacle1, 100.0F);
        this.tentacle2 = this.ensureTentacle(this.tentacle2, 100.0F);
        this.tentacle3 = this.ensureTentacle(this.tentacle3, 100.0F);
        this.tentacle4 = this.ensureTentacle(this.tentacle4, 100.0F);
        this.tentacle5 = this.ensureTentacle(this.tentacle5, 100.0F);
        this.tentacledevourer1 = this.ensureDevourer(this.tentacledevourer1, 200.0F);
        this.tentacledevourer2 = this.ensureDevourer(this.tentacledevourer2, 200.0F);
        if (this.centerHead == null) {
            return;
        }

        float yaw = this.getYHeadRot();
        float rot = yaw * 0.017453292F;
        tickGrowthArms(yaw);
        float oned = Mth.sin(rot);
        float twod = Mth.cos(rot);
        double px = this.getX();
        double py = this.getY();
        double pz = this.getZ();
        double s = this.doesntContainACommandBlock() ? SPLIT_SCALE : 1.0D;
        for (WitherStormPartEntity part : this.allParts()) {
            part.setSplit(this.doesntContainACommandBlock());
        }

        placeHead(this.centerHead, px + oned * -7.0D * s, py, pz - twod * -7.0D * s, yaw);
        placeHead(this.rightHead, px + (twod * -20.0D + oned * -4.0D) * s, py + 10.0D * s,
                pz + (oned * -20.0D - twod * -4.0D) * s, yaw + 30.0F);
        placeHead(this.leftHead, px + twod * 20.0D * s - oned * 4.0D * s, py + 10.0D * s,
                pz + oned * 20.0D * s + twod * 4.0D * s, yaw - 30.0F);

        placeTentacle(this.tentacle1, px, py - 12.0D * s, pz, yaw - 60.0F);
        placeTentacle(this.tentacle2, px + twod * 2.0D * s, py - 8.0D * s, pz + oned * 2.0D * s,
                yaw + 60.0F);
        placeTentacle(this.tentacle3, px + twod * 8.0D * s, py + 8.0D * s, pz + oned * 8.0D * s,
                yaw - 120.0F);
        placeTentacle(this.tentacle4, px + twod * -5.0D * s, py + 4.0D * s, pz + oned * -5.0D * s,
                yaw + 105.0F);
        placeTentacle(this.tentacle5, px, py + 3.0D * s, pz, yaw - 180.0F);
        placeTentacle(this.tentacledevourer1, px + twod * 12.0D * s, py + 10.0D * s,
                pz + oned * 12.0D * s, yaw - 120.0F);
        placeTentacle(this.tentacledevourer2, px + twod * -12.0D * s, py + 10.0D * s,
                pz + oned * -12.0D * s, yaw + 120.0F);

        if (this.doesntContainACommandBlock()) {
            this.centerHead.setInvisible(false);
            this.rightHead.setInvisible(false);
            this.leftHead.setInvisible(false);
            this.tentacle1.setInvisible(false);
            this.tentacle2.setInvisible(false);
            this.tentacle3.setInvisible(false);
            this.tentacle4.setInvisible(false);
            this.tentacle5.setInvisible(false);
            this.tentacledevourer1.setInvisible(true);
            this.tentacledevourer2.setInvisible(true);
            return;
        }

        float health = this.getHealth();
        this.centerHead.setInvisible(false);
        this.rightHead.setInvisible(health <= 1000.0F);
        this.leftHead.setInvisible(health <= 2000.0F);
        this.tentacle1.setInvisible(health <= 9000.0F);
        this.tentacle2.setInvisible(health <= 7500.0F);
        this.tentacle3.setInvisible(health <= 5000.0F);
        this.tentacle4.setInvisible(health <= 4000.0F);
        this.tentacle5.setInvisible(health <= 3000.0F);
        this.tentacledevourer1.setInvisible(
                health <= 11500.0F || this.getSize() < DEVOURER_SIZE);
        this.tentacledevourer2.setInvisible(
                health <= 10000.0F || this.getSize() < DEVOURER_SIZE);

        if (this.getY() > 200.0D) {
            this.setPos(this.getX(), 200.0D, this.getZ());
        } else if (this.getY() < 0.0D) {
            this.setPos(this.getX(), 0.0D, this.getZ());
        }
    }

    private void tickGrowthArms(float yaw) {
        float hp=getMaxHealth();
        var transform=StormGrowthArms.transform(hp,getSize(),isShiftKeyDown(),tickCount);
        for(int i=0;i<growthArms.length;i++) {
            if(doesntContainACommandBlock() || StormGrowthArms.growth(i,hp)<1) {
                if(growthArms[i]!=null) growthArms[i].discard();
                growthArms[i]=null;
                continue;
            }
            float heading=StormGrowthArms.heading(i,yaw);
            double s=StormStrikingTentacle.armScale(false,false);
            Vec3 p=position().add(StormGrowthArms.offset(transform,i,yaw))
                    .subtract(Vec3.directionFromRotation(0,heading).scale(2*s)).add(0,-2.001*s,0);
            if(!level().hasChunkAt(BlockPos.containing(p))) {
                if(growthArms[i]!=null) growthArms[i].discard();
                growthArms[i]=null;
                continue;
            }
            if(growthArms[i]!=null && growthArms[i].isRemoved() && !growthArms[i].isDeadOrDying()) growthArms[i]=null;
            var arm=growthArms[i]=ensureTentacle(growthArms[i],100);
            if(arm==null) continue;
            arm.markOuterArm();
            placeTentacle(arm,p.x,p.y,p.z,heading);
            arm.setInvisible(getHealth()<=9000);
        }
    }

    private void tickJukeboxDanceSpread() {
        if (this.getJukeboxToDanceTo() == null) {
            return;
        }
        for (WitherStormPartEntity part : this.allParts()) {
            if(part.getTarget()==null)part.setJukeboxToDanceTo(this.getJukeboxToDanceTo());
        }
    }

    private long queryTick=Long.MIN_VALUE;
    private AABB queryBounds;
    private List<LivingEntity> queryResult;

    // 同一刻只共享宽相搜索，不共享目标、视线或亲善判断。外侧远挂点超出包围盒时独立查询。
    List<LivingEntity> nearbyCandidates(WitherStormPartEntity part,double range) {
        long now=level().getGameTime();
        if(queryTick!=now) {
            queryTick=now;
            queryBounds=getBoundingBox().inflate(256+32);
            queryResult=level().getEntitiesOfClass(LivingEntity.class,queryBounds,
                    e->!isStormFamily(e) && e.isAlive() && !e.isSpectator());
        }
        Vec3 p=part.position();
        if(queryBounds.contains(p.add(range,range,range)) && queryBounds.contains(p.add(-range,-range,-range))) return queryResult;
        return level().getEntitiesOfClass(LivingEntity.class,part.getBoundingBox().inflate(range));
    }

    private void tickAvoidAi() {
        if (Math.floorMod(this.tickCount + this.getId(), 60) != 0) {
            return;
        }
        List<PathfinderMob> creatures = this.level().getEntitiesOfClass(PathfinderMob.class,
                this.getBoundingBox().inflate(128.0D));
        for (PathfinderMob creature : creatures) {
            if (!creature.isAlive() || creature.isSpectator()) {
                continue;
            }
            if (creature instanceof EnderMan || creature instanceof Summoned
                    || creature instanceof WitherStormPartEntity) {
                continue;
            }
            if (creature instanceof WitherBoss) {
                continue;
            }
            boolean already = creature.goalSelector.getAvailableGoals().stream()
                    .anyMatch(wrapped -> wrapped.getGoal() instanceof AvoidWitherStormGoal);
            if (!already) {
                creature.goalSelector.addGoal(0,
                        new AvoidWitherStormGoal(creature, 128.0F, 1.5D, 1.5D));
            }
        }
    }

    @Nullable
    private WitherStormHeadEntity ensureHead(@Nullable WitherStormHeadEntity existing, float deathDamage) {
        if (existing != null && existing.isAlive() && existing.getResidentWitherStorm() == this) {
            return existing;
        }
        if (existing != null) {
            this.hurt(this.damageSources().generic(), deathDamage);
        }
        WitherStormHeadEntity part = WitherStormEntities.WITHER_STORM_HEAD.get().create(this.level());
        if (part == null) {
            return existing;
        }
        part.setResidentWitherStorm(this);
        part.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
        this.level().addFreshEntity(part);
        return part;
    }

    @Nullable
    private WitherStormTentacleEntity ensureTentacle(@Nullable WitherStormTentacleEntity existing,
            float deathDamage) {
        if (existing != null && existing.isAlive() && existing.getResidentWitherStorm() == this) {
            return existing;
        }
        if (existing != null) {
            this.hurt(this.damageSources().generic(), deathDamage);
        }
        WitherStormTentacleEntity part = WitherStormEntities.WITHER_STORM_TENTACLE.get().create(this.level());
        if (part == null) {
            return existing;
        }
        part.setResidentWitherStorm(this);
        part.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
        this.level().addFreshEntity(part);
        return part;
    }

    @Nullable
    private WitherStormTentacleDevourerEntity ensureDevourer(
            @Nullable WitherStormTentacleDevourerEntity existing, float deathDamage) {
        if (existing != null && existing.isAlive() && existing.getResidentWitherStorm() == this) {
            return existing;
        }
        if (existing != null) {
            this.hurt(this.damageSources().generic(), deathDamage);
        }
        WitherStormTentacleDevourerEntity part =
                WitherStormEntities.WITHER_STORM_TENTACLE_DEVOURER.get().create(this.level());
        if (part == null) {
            return existing;
        }
        part.setResidentWitherStorm(this);
        part.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
        this.level().addFreshEntity(part);
        return part;
    }

    private static void placeHead(WitherStormPartEntity part, double x, double y, double z, float yaw) {
        part.setPos(x, y, z);
        part.setYRot(yaw);
        part.setYBodyRot(yaw);
        part.setDeltaMovement(Vec3.ZERO);
    }

    private static void placeTentacle(WitherStormPartEntity part, double x, double y, double z,
            float headYaw) {
        part.setPos(x, y, z);
        part.setYRot(headYaw);
        part.setYBodyRot(headYaw);
        part.setYHeadRot(headYaw);
        part.setDeltaMovement(Vec3.ZERO);
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (this.level().isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> WitherStormMusic.release(this));
        } else if (reason.shouldDestroy()) {
            this.releaseChunkTicket();
            this.bossEvent.removeAllPlayers();
            for (WitherStormPartEntity part : this.allParts()) {
                part.discard();
            }
        }
        super.remove(reason);
    }

    private void tickTerrainDestruction() {
        if (Math.floorMod(this.tickCount + this.getId(), 20) != 0 || this.isNoAi() || !this.isAlive()
                || !this.canDestroyBlocks()
                || !this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                || this.doesntContainACommandBlock()) {
            return;
        }
        int attempts = Math.min(this.getSize() / 100, MAX_TERRAIN_ATTEMPTS);
        for (int i = 0; i < attempts; i++) {
            if (this.random.nextInt(2) != 0) {
                continue;
            }
            int x = Mth.floor(this.getX()) + Mth.nextInt(this.random, 2, 128) * Mth.nextInt(this.random, -1, 1);
            int z = Mth.floor(this.getZ()) + Mth.nextInt(this.random, 2, 128) * Mth.nextInt(this.random, -1, 1);
            BlockPos columnTop = new BlockPos(x, Mth.floor(this.getY()), z);
            if (!this.level().hasChunkAt(columnTop)) {
                continue;
            }
            BlockPos pos = this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, columnTop);
            BlockState state = this.level().getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            if (!this.level().getBlockState(pos.above()).isAir()) {
                continue;
            }
            if (state.getDestroySpeed(this.level(), pos) == -1.0F) {
                continue;
            }
            if (!state.getFluidState().isEmpty()) {
                this.level().removeBlock(pos, false);
            } else {
                FallingBlockEntity falling = FallingBlockEntity.fall(this.level(), pos, state);
                falling.setHurtsEntities(2.0F, 40);
            }
        }
    }

    private void tickVacuum() {
        if (this.doesntContainACommandBlock() || !this.isAlive()) {
            return;
        }
        boolean attract = Math.floorMod(this.tickCount + this.getId(), VACUUM_ATTRACT_INTERVAL) == 0;
        if (attract) {
            for (Entity entity : this.level().getEntitiesOfClass(Entity.class,
                    this.getBoundingBox().inflate(128.0D), e -> !(e instanceof FallingBlockEntity))) {
                if (entity.getEyeHeight() == 0.0F && entity.getBbHeight() == 0.98F
                        && entity.getBbWidth() == 0.98F) {
                    Vec3 pull = this.pullVector(entity, this.getEyeHeight(), 0.5D);
                    entity.setDeltaMovement(entity.getDeltaMovement().add(pull));
                }
            }

            int hitBudget = VACUUM_FALLING_HIT_BUDGET;
            for (FallingBlockEntity falling : this.level().getEntitiesOfClass(FallingBlockEntity.class,
                    this.getBoundingBox().inflate(128.0D))) {
                Vec3 pull = this.pullVector(falling, this.getEyeHeight(), 0.5D);
                falling.setDeltaMovement(falling.getDeltaMovement().add(pull));
                if (hitBudget > 0) {
                    hitBudget--;
                    for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class,
                            falling.getBoundingBox())) {
                        if (!this.isAlliedTo(victim)) {
                            victim.hurt(this.damageSources().inWall(), WitherStormConfig.STORM_CRUSH.get().floatValue());
                        }
                    }
                }
            }

            for (ItemEntity item : this.level().getEntitiesOfClass(ItemEntity.class,
                    this.getBoundingBox().inflate(256.0D))) {
                if(!StormDiet.accepts(this,item.getItem())) continue;
                Vec3 pull = this.pullVector(item, 2.0D, 0.6D);
                item.setDeltaMovement(item.getDeltaMovement().add(pull));
            }

            for (AbstractArrow arrow : this.level().getEntitiesOfClass(AbstractArrow.class,
                    this.getBoundingBox().inflate(256.0D))) {
                Vec3 pull = this.pullVector(arrow, 2.0D, 0.6D);
                arrow.setDeltaMovement(arrow.getDeltaMovement().add(pull));
            }
        }

        for (FallingBlockEntity falling : this.level().getEntitiesOfClass(FallingBlockEntity.class,
                this.getBoundingBox())) {
            falling.discard();
            StormSoulGrowth.consumeBlock(this);
        }

        for (ItemEntity item : this.level().getEntitiesOfClass(ItemEntity.class,
                this.getBoundingBox().inflate(4.0D))) {
            if(!StormDiet.accepts(this,item.getItem())) continue;
            int count = item.getItem().getCount();
            item.discard();
            StormSoulGrowth.consumeStack(this,count);
        }

        for (AbstractArrow arrow : this.level().getEntitiesOfClass(AbstractArrow.class,
                this.getBoundingBox().inflate(4.0D))) {
            arrow.discard();
            StormSoulGrowth.gain(this,WitherStormConfig.ARROW.get());
            this.heal(WitherStormConfig.ARROW_HEAL.get().floatValue());
        }
    }

    private Vec3 pullVector(Entity target, double eyeY, double factor) {
        double dx = this.getX() - target.getX();
        double dy = this.getY() + eyeY - target.getY();
        double dz = this.getZ() - target.getZ();
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist < 1.0E-4D) {
            return Vec3.ZERO;
        }
        Vec3 original = target.getDeltaMovement();
        Vec3 desired = new Vec3(dx / dist * factor * factor, dy / dist * factor * factor,
                dz / dist * factor * factor);
        return desired.add(original.scale(factor).subtract(original));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.deathTicks > 0) {
            return false;
        }
        if (source.is(ModDamageSource.DISMISSED)) {
            return super.hurt(source, amount);
        }
        if (WitherStormAllies.isServantOf(this.getTrueOwner(), source.getEntity())) {
            return false;
        }
        if (this.getSize() > THUNDER_SIZE && amount < 20.0F) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            amount *= 5.0F;
        }
        if (amount > 5000.0F && source.is(DamageTypeTags.IS_EXPLOSION)
                && !this.doesntContainACommandBlock() && this.getSize() >= DEVOURER_SIZE
                && !this.level().isClientSide) {
            this.spawnFission();
        }
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_PROJECTILE) || source.is(DamageTypeTags.WITCH_RESISTANT_TO)
                || source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypeTags.IS_DROWNING)
                || source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (attacker instanceof LivingEntity living) {
            this.setTarget(living);
            for (WitherStormPartEntity part : this.allParts()) {
                part.setTarget(living);
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        if (source.is(ModDamageSource.DISMISSED)) {
            super.actuallyHurt(source, amount);
            return;
        }
        SupremeBossHurt.hurt(this, source, amount, this.getMaxHealth() * WitherStormConfig.STORM_CAP.get().floatValue());
    }

    @Override
    public float entityDamageCap() {
        return this.getMaxHealth() * WitherStormConfig.STORM_CAP.get().floatValue();
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        if (this.level().isClientSide || target == null || !target.isAlive() || this.isAlliedTo(target)) {
            return;
        }
        int fired = 0;
        for (WitherStormHeadEntity head : new WitherStormHeadEntity[] {
                this.centerHead, this.rightHead, this.leftHead }) {
            if (head == null || !head.isAlive() || head.isInvisible()) {
                continue;
            }
            head.performRangedAttack(target, velocity);
            fired++;
        }
        if (fired == 0 && this.centerHead != null) {
            this.centerHead.performRangedAttack(target, velocity);
        }
    }

    @Override
    protected net.minecraft.world.InteractionResult mobInteract(Player player,
            net.minecraft.world.InteractionHand hand) {
        if (player.getItemInHand(hand).is(WitherStormMod.STORM_CORE.get())
                && this.getTrueOwner() == player) {
            if (!this.level().isClientSide) {
                this.griefing = !this.griefing;
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable(this.griefing
                        ? "message.goety_storm.griefing_on"
                        : "message.goety_storm.griefing_off"), true);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void tryKill(Player player) {
        if (level().isClientSide()) {
            return;
        }
        if (getKillChance() <= 0) {
            warnKill(player);
            return;
        }
        hurt(ModDamageSource.getDamageSource(level(), ModDamageSource.DISMISSED), Float.MAX_VALUE);
    }

    @Override
    public void die(DamageSource source) {
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 core = this.position().add(0.0D, this.getBbHeight() * 0.45D, 0.0D);
            float width = this.getBbWidth();
            float height = this.getBbHeight();
            serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, core.x, core.y, core.z,
                    6, width * 0.4D, height * 0.35D, width * 0.4D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.SOUL, core.x, core.y, core.z,
                    120, width * 0.5D, height * 0.4D, width * 0.5D, 0.05D);
        }
        super.die(source);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
    }

    @Override
    protected void tickDeath() {
        this.deathTicks++;

        if (this.level().isClientSide) {
            if(doesntContainACommandBlock()) super.tickDeath();
            return;
        }
        if(!doesntContainACommandBlock()) {
            if(deathTicks==1) {
                long start=level().getGameTime()-1;
                for(var part:allParts()) {
                    int end=part==centerHead?300:part==rightHead?200:part==tentacle1?80:
                            part==tentacle2?100:part==tentacledevourer1?110:
                            part==tentacle3 || part==tentacle4?150:180;
                    part.beginFinale(start,end);
                }
            }
            entityData.set(DEATH_PHASE,Math.min(300,deathTicks));
            if(deathTicks==180) for(var arm:growthArms) if(arm!=null) arm.setInvisible(true);
            if(deathTicks==300 && centerHead!=null) centerHead.setInvisible(true);
        }

        if (this.getSize() < DEVOURER_SIZE) {
            if (this.tentacledevourer1 != null) {
                this.tentacledevourer1.discard();
                this.tentacledevourer1 = null;
            }
            if (this.tentacledevourer2 != null) {
                this.tentacledevourer2.discard();
                this.tentacledevourer2 = null;
            }
        }

        if (this.deathTicks == 1 && !doesntContainACommandBlock() && getOwnerId() != null) {
            broadcastDeathCue();
        }

        if (this.doesntContainACommandBlock()) {
            if (this.deathTicks == 1) {
                this.discardPartsNow();
                this.dropExperience();
            }
            if (this.deathTicks > 200) {
                this.discardPartsNow();
                this.discard();
                return;
            }
            super.tickDeath();
            return;
        }

        if (this.deathFinished) {
            super.tickDeath();
            return;
        }

        if (this.getSize() > MIN_SIZE && this.level().hasChunkAt(this.blockPosition())) {
            int columns = this.getSize() > DEVOURER_SIZE ? 20 : 10;
            boolean dropBatch = this.deathTicks % 5 == 0;
            for (int j = 0; j < columns; j++) {
                BlockPos pillar = this.blockPosition().above(j);
                this.level().setBlockAndUpdate(pillar,
                        net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState());
                if (dropBatch) {
                    FallingBlockEntity falling = FallingBlockEntity.fall(this.level(), pillar,
                            net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState());
                    falling.setDeltaMovement(falling.getDeltaMovement().add(
                            this.random.nextDouble() * 4.0D - 2.0D,
                            -this.random.nextDouble(),
                            this.random.nextDouble() * 4.0D - 2.0D));
                    falling.setHurtsEntities(2.0F, 40);
                }
                this.grow(this.getSize() - 3);
            }
        }

        if (this.deathTicks % 20 == 0) {
            this.deathTime++;
        }

        this.explodePartAt(this.deathTicks == 80, this.tentacle1, 6.0F);
        this.explodePartAt(this.deathTicks == 100, this.tentacle2, 6.0F);
        this.explodePartAt(this.deathTicks == 110, this.tentacledevourer1, 15.0F);
        this.explodePartAt(this.deathTicks == 150, this.tentacle4, 6.0F);
        this.explodePartAt(this.deathTicks == 150, this.tentacle3, 6.0F);
        this.explodePartAt(this.deathTicks == 180, this.tentacle5, 6.0F);
        this.explodePartAt(this.deathTicks == 180, this.tentacledevourer2, 15.0F);
        this.explodePartAt(this.deathTicks == 180, this.leftHead, 9.0F);
        this.explodePartAt(this.deathTicks == 200, this.rightHead, 9.0F);

        if (this.deathTicks >= 300) {
            this.deathFinished = true;
            this.finishDeath();
        }
    }

    private void explodePartAt(boolean trigger, @Nullable WitherStormPartEntity part, float radius) {
        if (!trigger || part == null || part.getResidentWitherStorm() == null) {
            return;
        }
        playBreakCue(part instanceof WitherStormHeadEntity ? 4 : deathTicks == 180 ? 2 : 1);
        this.level().explode(this, part.getX(), part.getY(), part.getZ(), radius,
                this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                        ? Level.ExplosionInteraction.MOB
                        : Level.ExplosionInteraction.NONE);
        part.setDeltaMovement((this.random.nextFloat() - 0.5F) * 3.0F, 0.8D,
                (this.random.nextFloat() - 0.5F) * 3.0F);
        part.setInvisible(true);
    }

    private void playBreakCue(int layers) {
        SoundEvent cue = getHurtSound(damageSources().generic());
        for (int i = 0; i < layers; i++) playSound(cue, getSoundVolume(), 2.0F);
    }

    // 上游两个独立节点；每位听众只收一份，不随实体移除或背景音乐停止而中断。
    private void broadcastDeathCue() {
        if (isSilent() || !(level() instanceof ServerLevel server)) return;
        for (ServerPlayer listener : server.players()) {
            listener.playNotifySound(WitherStormSounds.WITHER_STORM_DEATH.get(), getSoundSource(), getSoundVolume(), 1.0F);
        }
    }

    private void finishDeath() {
        if (this.centerHead != null && this.centerHead.getResidentWitherStorm() != null) {
            playBreakCue(4);
            this.level().explode(this, this.centerHead.getX(), this.centerHead.getY(),
                    this.centerHead.getZ(), 9.0F,
                    this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                            ? Level.ExplosionInteraction.MOB
                            : Level.ExplosionInteraction.NONE);
        }
        broadcastDeathCue();
        for (WitherStormEntity other : this.level().getEntitiesOfClass(WitherStormEntity.class,
                this.getBoundingBox().inflate(256.0D))) {
            if (other != this && other.doesntContainACommandBlock()) {
                other.setHealth(0.0F);
            }
        }
        this.dropCustomDeathLoot(this.damageSources().generic(), 0, true);
        if (this.getTrueOwner() != null) {
            OwnerBoundLoot.deliver(this, new ItemStack(WitherStormMod.FAKE_COMMAND_BLOCK_ITEM.get()));
            OwnerBoundLoot.deliver(this, new ItemStack(GeneratedMod.EVIL_STAR.get()));
        }
        this.dropExperience();
        this.releaseChunkTicket();
        int obsidianStacks = Math.min(this.getSize() / 10000, MAX_DEATH_OBSIDIAN_STACKS);
        for (int i = 0; i < obsidianStacks; i++) {
            OwnerBoundLoot.deliver(this, new ItemStack(net.minecraft.world.item.Items.OBSIDIAN, 64));
        }
        super.tickDeath();
    }

    @Override
    public int getExperienceReward() {
        return Math.min(super.getExperienceReward(), MAX_DEATH_XP);
    }

    private static final byte AMBIENT_SOUND=-101,HUM_SOUND=-103;
    @Override protected SoundEvent getAmbientSound(){return WitherStormSounds.WITHER_STORM_AMBIENT.get();}
    @Override public void playAmbientSound(){
        if(!level().isClientSide && isAlive() && !isSilent()) level().broadcastEntityEvent(this,AMBIENT_SOUND);
    }
    @Override public void handleEntityEvent(byte event){
        if(event==AMBIENT_SOUND) DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->StormVoices.ambient(this));
        else if(event==HUM_SOUND) DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->StormVoices.play(this,WitherStormSounds.COMMAND_BLOCK_WITHER_HUM.get(),.25f,1));
        else super.handleEntityEvent(event);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.doesntContainACommandBlock()
                ? WitherStormSounds.WITHER_STORM_HURT.get()
                : WitherStormSounds.WITHER_STORM_HURT_COMMAND_BLOCK.get();
    }

    @Override
    @Nullable
    protected SoundEvent getDeathSound() {
        // 有主完整体由死亡时间轴统一发声，避免原版致死伤害与客户端死亡事件再播一遍。
        if (doesntContainACommandBlock()) return WitherStormSounds.WITHER_STORM_HURT.get();
        return getOwnerId() == null ? WitherStormSounds.WITHER_STORM_DEATH.get() : null;
    }

    @Override
    protected float getSoundVolume() {
        return this.isShiftKeyDown() ? 1.0F : 100.0F;
    }

    @Override
    public Component getName() {
        Component custom = this.getCustomName();
        if (custom != null) {
            return custom;
        }
        return Component.translatable(this.doesntContainACommandBlock()
                ? "entity.goety_storm.wither_storm.severed"
                : "entity.goety_storm.wither_storm.name");
    }

    @Override
    public MobType getMobType() {
        return WitherStormMobTypes.WITHER_STORM;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.getEffect() == MobEffects.WITHER) {
            return false;
        }
        return !effect.getEffect().isBeneficial() ? false : super.canBeAffected(effect);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean onClimbable() {
        return false;
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0F;
    }

    @Override
    protected void onBelowWorld() {
        if (!this.level().isClientSide) {
            this.releaseChunkTicket();
            for (WitherStormPartEntity part : this.allParts()) {
                part.discard();
            }
        }
        super.onBelowWorld();
    }

    static final class StormMoveControl extends MoveControl {
        private final WitherStormEntity storm;
        private int courseChangeCooldown;

        private double lastDistance = Double.MAX_VALUE;
        private int stallTicks;

        StormMoveControl(WitherStormEntity storm) {
            super(storm);
            this.storm = storm;
        }

        boolean isUpdating() {
            return this.operation == Operation.MOVE_TO;
        }

        void resetWaypoint() {
            operation=Operation.WAIT;
            stallTicks=courseChangeCooldown=0;
            lastDistance=Double.MAX_VALUE;
        }

        @Override
        public void tick() {
            if(storm.orders.manual()) return;
            if (storm.orbiting() && storm.getTrueOwner() instanceof ServerPlayer owner) {
                Vec3 point=storm.orbitPoint(owner);
                setWantedPosition(point.x,point.y,point.z,1);
                Vec3 delta=point.subtract(storm.position());
                Vec3 desired=delta.scale(1/Math.max(FLIGHT_ARRIVE_EPSILON,delta.length()));
                storm.setDeltaMovement(storm.getDeltaMovement().lerp(desired,FLIGHT_MAX_THRUST));
                return;
            }
            if (this.operation != Operation.MOVE_TO) {
                return;
            }
            double dx = this.wantedX - this.storm.getX();
            double dy = this.wantedY - this.storm.getY();
            double dz = this.wantedZ - this.storm.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist <= FLIGHT_ARRIVE_EPSILON) {
                this.operation = Operation.WAIT;
                this.stallTicks = 0;
                this.lastDistance = Double.MAX_VALUE;
                return;
            }
            if (dist < this.lastDistance - 0.01D) {
                this.lastDistance = dist;
                this.stallTicks = 0;
            } else if (++this.stallTicks > FLIGHT_STUCK_TICKS) {
                this.operation = Operation.WAIT;
                this.stallTicks = 0;
                this.lastDistance = Double.MAX_VALUE;
                return;
            }
            if (this.courseChangeCooldown-- > 0) {
                return;
            }
            this.courseChangeCooldown += this.storm.getRandom().nextInt(5) + 2;
            LivingEntity owner = this.storm.getTrueOwner();
            double thrust = owner != null && this.storm.distanceToSqr(owner) > 2304.0D
                    ? FLIGHT_MAX_THRUST
                    : FLIGHT_MAX_THRUST * 0.5D;
            this.storm.setDeltaMovement(this.storm.getDeltaMovement().add(
                    dx / dist * thrust, dy / dist * thrust, dz / dist * thrust));
        }
    }

    private static final class StormRandomFlyGoal extends Goal {
        private final WitherStormEntity storm;

        StormRandomFlyGoal(WitherStormEntity storm) {
            this.storm = storm;
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (storm.orders.manual() || storm.orbiting()) return false;
            MoveControl control = this.storm.getMoveControl();
            if (!(control instanceof StormMoveControl stormControl) || !stormControl.isUpdating()) {
                return true;
            }
            double dx = control.getWantedX() - this.storm.getX();
            double dy = control.getWantedY() - this.storm.getY();
            double dz = control.getWantedZ() - this.storm.getZ();
            double distSqr = dx * dx + dy * dy + dz * dz;
            double arrive = FLIGHT_ARRIVE_EPSILON * FLIGHT_ARRIVE_EPSILON;
            return distSqr < arrive || distSqr > 3600.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            LivingEntity rider = this.storm.getRiddenHeadRider();
            if (rider != null) {
                Vec3 look = rider.getLookAngle();
                this.setWaypoint(this.storm.getX() + look.x * 8.0D,
                        this.storm.getY() + look.y * 8.0D,
                        this.storm.getZ() + look.z * 8.0D);
                return;
            }
            LivingEntity owner = this.storm.getTrueOwner();
            LivingEntity target = this.storm.getTarget();
            if (owner != null && !isStormFamily(owner)) {
                boolean split = this.storm.doesntContainACommandBlock();
                double radius = split ? SPLIT_OWNER_RADIUS : FULL_OWNER_RADIUS;
                double height = split ? SPLIT_OWNER_HEIGHT : FULL_OWNER_HEIGHT;
                double dive = split ? SPLIT_OWNER_DIVE : FULL_OWNER_DIVE;
                double x = owner.getX() + (this.storm.random.nextFloat() * 2.0F - 1.0F) * radius;
                double y = owner.getY() + height + (this.storm.random.nextFloat() * 2.0F - 1.0F) * 12.0D;
                double z = owner.getZ() + (this.storm.random.nextFloat() * 2.0F - 1.0F) * radius;
                if (this.storm.isShiftKeyDown()) {
                    x = owner.getX() + (this.storm.random.nextFloat() * 2.0F - 1.0F) * 2.0F;
                    y = owner.getY() - dive - (this.storm.random.nextFloat() * 2.0F - 1.0F) * 12.0D;
                    z = owner.getZ() + (this.storm.random.nextFloat() * 2.0F - 1.0F) * 2.0F;
                }
                this.setWaypoint(x, y, z);
                return;
            }
            if (target != null && !isStormFamily(target)) {
                double x = target.getX() + (this.storm.random.nextFloat() * 2.0F - 1.0F) * 6.0F;
                double y = target.getY() + 24.0D
                        + (this.storm.random.nextFloat() * 2.0F - 1.0F) * 6.0F;
                double z = target.getZ() + (this.storm.random.nextFloat() * 2.0F - 1.0F) * 6.0F;
                this.setWaypoint(x, y, z);
                return;
            }
            double x = this.storm.getX() + (this.storm.random.nextFloat() * 2.0F - 1.0F) * 8.0F;
            double y = this.storm.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING,
                    this.storm.blockPosition()).getY() + 24.0D
                    + (this.storm.random.nextFloat() * 2.0F - 1.0F) * 8.0F;
            double z = this.storm.getZ() + (this.storm.random.nextFloat() * 2.0F - 1.0F) * 8.0F;
            Player player = this.storm.level().getNearestPlayer(this.storm, 256.0D);
            if (player != null && this.storm.distanceToSqr(player) > 2304.0D) {
                x = player.getX() + (this.storm.random.nextFloat() * 2.0F - 1.0F) * 8.0F;
                y = player.getY() + 24.0D + (this.storm.random.nextFloat() * 2.0F - 1.0F) * 8.0F;
                z = player.getZ() + (this.storm.random.nextFloat() * 2.0F - 1.0F) * 8.0F;
            } else if (y < 32.0D) {
                y = 32.0D;
            }
            this.setWaypoint(x, y, z);
        }

        private void setWaypoint(double x, double y, double z) {
            this.storm.getMoveControl().setWantedPosition(x, Mth.clamp(y, 0.0D, 200.0D), z, 1.0D);
        }
    }
}
