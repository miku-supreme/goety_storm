package cn.blockforge.generated.witherstorm;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.Polarice3.Goety.common.effects.GoetyEffects;

public class WitherStormHeadEntity extends WitherStormPartEntity implements RangedAttackMob {

    private int openMouthCounter;
    private float previousJaw, currentJaw;
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> MOUTH_OPEN=
            net.minecraft.network.syncher.SynchedEntityData.defineId(WitherStormHeadEntity.class,net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    private void openMouth(int ticks) {
        openMouthCounter = ticks;
        entityData.set(MOUTH_OPEN,true);
    }

    float jawAngle(float partial) {
        return Mth.lerp(partial,previousJaw,currentJaw);
    }

    private static final int MAX_DEATH_BURST_PER_TICK = 8;

    private static final int MAX_BLOCK_BURST_PER_TICK = 8;

    public WitherStormHeadEntity(EntityType<? extends WitherStormHeadEntity> type, Level level) {
        super(type, level);
        this.lookControl = new BeamLookControl();
        this.xpReward = 500;
    }

    private static final float TURN=2.0F;
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> FINALE=
            net.minecraft.network.syncher.SynchedEntityData.defineId(WitherStormHeadEntity.class,net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(FINALE,false);entityData.define(DOCKED,false);entityData.define(MOUTH_OPEN,false);}
    boolean inFinale(){return entityData.get(FINALE);}
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DOCKED=
            net.minecraft.network.syncher.SynchedEntityData.defineId(WitherStormHeadEntity.class,net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    boolean preparingRide(){return entityData.get(DOCKED);}

    @Override
    protected float tickHeadTurn(float yaw,float distance) {
        // 身体由本体定位，不允许原版移动时按 75 度夹角强制重写头部。
        yBodyRot=getYRot();
        return distance;
    }

    @Override
    public int getMaxHeadYRot() { return 75; }

    static float boundedYaw(float body,float desired) {
        return body+Mth.clamp(Mth.wrapDegrees(desired-body),-75f,75f);
    }

    boolean canFace(LivingEntity candidate) {
        if (!hasLivingResident() || getRider()!=null) return true;
        double dx=candidate.getX()-getX(),dz=candidate.getZ()-getZ();
        if(Math.hypot(dx,dz)<AXIS_EPSILON*.5) return true;
        float yaw=(float)Math.toDegrees(Math.atan2(-dx,dz));
        return Math.abs(Mth.wrapDegrees(yaw-getYRot()))<=getMaxHeadYRot();
    }

    /** 远程攻击目标先运行，视线控制随后运行。 */
    private final class BeamLookControl extends net.minecraft.world.entity.ai.control.LookControl {
        private boolean tracking;

        BeamLookControl() {
            super(WitherStormHeadEntity.this);
        }

        @Override
        public void tick() {
            if (getRider() != null) {
                this.lookAtCooldown = 0;
                return; // 骑乘时仍由玩家直接控制。
            }
            LivingEntity target = feeding() ? prey : mob.getTarget();
            tracking = target != null && target.isAlive() && !mob.isInvisible() && !mob.isAlliedTo(target);
            if (tracking) {
                setLookAt(target, TURN, TURN);
            }
            float yaw=mob.getYHeadRot(), pitch=mob.getXRot();
            super.tick();
            // 还要限制原版回正和导航夹角修正，骑乘分支在上面直接返回。
            mob.setYHeadRot(Mth.approachDegrees(yaw,mob.getYHeadRot(),TURN));
            mob.setXRot(Mth.approachDegrees(pitch,mob.getXRot(),TURN));
        }

        @Override
        protected boolean resetXRotOnTick() {
            return !tracking && super.resetXRotOnTick();
        }

        @Override
        protected java.util.Optional<Float> getYRotD() {
            // 目标穿过轴线时水平朝向没有稳定解，保持当前偏航，俯仰仍继续追踪。
            if (tracking && Math.abs(wantedY - mob.getEyeY()) > AXIS_EPSILON
                    && Math.hypot(wantedX - mob.getX(), wantedZ - mob.getZ()) < AXIS_EPSILON * 0.5) {
                return java.util.Optional.empty();
            }
            return super.getYRotD();
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D)
                .add(Attributes.ATTACK_DAMAGE, 50.0D)
                .add(Attributes.ARMOR, 20.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new RangedAttackGoal(this, 0.0D, 40, 128.0F));
    }

    @Override
    protected float partEyeHeight() {
        return this.isSplitting() ? HEAD_EYE_HEIGHT * WitherStormEntity.SPLIT_SCALE : HEAD_EYE_HEIGHT;
    }

    private static final float HEAD_EYE_HEIGHT = 5.0F;

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return WitherStormSounds.WITHER_STORM_ROAR.get();
    }

    private static final byte ROAR_SOUND = -102;

    @Override
    public void playAmbientSound() {
        if (!level().isClientSide && !isSilent() && !isInvisible() && hasLivingResident()) {
            openMouth(30);
            level().broadcastEntityEvent(this,ROAR_SOUND);
        }
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event==ROAR_SOUND) {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> StormVoices.roar(this));
        } else super.handleEntityEvent(event);
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return WitherStormSounds.WITHER_STORM_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return WitherStormSounds.WITHER_STORM_HURT.get();
    }

    @Override
    public void tick() {
        float beforeYaw=getYHeadRot(), beforePitch=getXRot();
        super.tick();
        if (getRider()==null && tickCount>1) {
            float desired=hasLivingResident()?boundedYaw(getYRot(),getYHeadRot()):getYHeadRot();
            setYHeadRot(Mth.approachDegrees(beforeYaw,desired,TURN));
            setXRot(Mth.approachDegrees(beforePitch,getXRot(),TURN));
            yHeadRotO=beforeYaw;
            xRotO=beforePitch;
        }
        if (this.level().isClientSide) {
            previousJaw=currentJaw;
            currentJaw=entityData.get(MOUTH_OPEN)?0.5F:0.0F;
            if (this.getHealth() <= 0.0F) {
                this.level().addParticle(net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER,
                        this.getX() + (this.random.nextFloat() - 0.5F) * 9.0F,
                        this.getY() + 2.0D + (this.random.nextFloat() - 0.5F) * 9.0F,
                        this.getZ() + (this.random.nextFloat() - 0.5F) * 9.0F,
                        0.0D, 0.0D, 0.0D);
            }
            return;
        }
        if (openMouthCounter > 0 && --openMouthCounter == 0) entityData.set(MOUTH_OPEN,false);
        if (this.tickCount == 25) {
            this.tickCount += 40 + this.random.nextInt(120);
        }
        if (this.getHealth() <= 0.0F) {
            this.setResidentWitherStorm(null);
        }
        if (this.getY() > 200.0D) {
            this.setPos(this.getX(), 200.0D, this.getZ());
        } else if (this.getY() < 0.0D) {
            this.setPos(this.getX(), 0.0D, this.getZ());
        }
        if (!this.hasLivingResident()) {
            if(getResidentWitherStorm()!=null) {entityData.set(FINALE,true);return;}
            if(isInvisible()) return;
            for (LivingEntity nearby : this.level().getEntitiesOfClass(LivingEntity.class,
                    this.getBoundingBox().inflate(4.0D))) {
                if (nearby == this || !nearby.isAlive() || this.isAlliedTo(nearby)
                        || nearby instanceof WitherStormPartEntity
                        || nearby instanceof WitherStormEntity) {
                    continue;
                }
                this.doHurtTarget(nearby);
            }
            return;
        }
        entityData.set(DOCKED,getResidentWitherStorm().boarding(this) && getRider()==null);
        if(preparingRide()) {
            setTarget(null);prey=null;previousBeam=null;
            LivingEntity owner=getStormOwner();
            if(owner!=null) getLookControl().setLookAt(owner,TURN,TURN);
            return;
        }
        this.tickEntityCollision();
        this.tickBlockCollision();

        Player rider = this.getRider();
        if (rider != null) {
            rider.resetFallDistance();
            rider.invulnerableTime = 40;
            rider.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 4, false, false, true), this);
            this.setYRot(rider.getYRot());
            this.setYHeadRot(rider.getYRot());
            this.setXRot(rider.getXRot());
            this.setYBodyRot(rider.getYRot());
            if (rider.hasEffect(MobEffects.WITHER)) {
                rider.removeEffect(MobEffects.WITHER);
            }
            this.setTarget(null);
        }

        LivingEntity target = this.getTarget();
        if (target != null && (this.isAlliedTo(target) || !canFace(target))) {
            this.setTarget(null);
            target = null;
        }
        if (this.isInvisible()) previousBeam=null;
        LivingEntity previousPrey=prey;
        prey=null;
        List<LivingEntity> beamHits = this.isInvisible()
                ? List.of() : this.findBeamTargets();

        LivingEntity primary = target != null && target.getHealth() > 0.0F ? target : null;

        if (!this.isInvisible()) {
            for (LivingEntity hit : beamHits) {
                if (hit != primary) {
                    this.attractBeamHit(hit);
                }
                // 只保留已进入光束的合法猎物，不向 AI 写入额外目标。
                if(getRider()==null && !hit.isInvulnerable() && !StormBeamDamage.isBoss(hit)
                        && !(hit instanceof EnderMan) && !hit.isInvisible() && eligible(hit,hit!=primary)
                        && (prey==null || hit==previousPrey || (prey!=previousPrey && hit==primary))) prey=hit;
            }
            if (primary != null && primary.getHealth() > 0.0F) {
                if (beamHits.contains(primary) && (!(primary instanceof Mob mob) || !mob.isInvulnerable())) {
                    if (!StormBeamDamage.isBoss(primary)) {
                        MobEffectInstance wither = new MobEffectInstance(MobEffects.WITHER,
                                -1, 1);
                        if (primary.canBeAffected(wither)) {
                            primary.addEffect(wither, this);
                        }
                    }
                    this.tickTargetSpecial(primary);
                }
                if(beamHits.contains(primary) && primary==damagedBoss
                        && level().getGameTime()-lastBossHit<StormBeamDamage.INTERVAL) prey=primary;
                if (this.distanceToSqr(primary) < 512.0D) {
                    openMouth(5);
                    if ((this.tickCount + this.getId()) % 10 == 0) {
                        this.doHurtTarget(primary);
                    }
                }
            }
        }

        if(prey!=null) lastCapture=level().getGameTime();
        if(damagedBoss!=primary || level().getGameTime()-lastBossHit>=StormBeamDamage.INTERVAL) damagedBoss=null;
        AABB mouth = this.getBoundingBox().inflate(4.0D);
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, mouth)) {
            if (victim == this || !victim.isAlive() || victim.isSpectator()
                    || this.isAlliedTo(victim)
                    || victim instanceof WitherStormPartEntity || victim instanceof WitherStormEntity) {
                continue;
            }
            this.devour(victim);
        }
    }

    private void tickEntityCollision() {
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().deflate(0.1D))) {
            if (living == this || !living.isAlive() || living.getHealth() <= 1.0F
                    || this.isAlliedTo(living) || living instanceof WitherStormPartEntity
                    || living instanceof WitherStormEntity) {
                continue;
            }
            living.setHealth(1.0F);
        }
    }

    private void tickBlockCollision() {
        WitherStormEntity storm = this.getResidentWitherStorm();
        if (storm == null || !storm.canDestroyBlocks()) {
            return; // 破坏方块总开关：默认关，头不再把撞到的方块抠掉 / 转成下落方块
        }
        AABB box = this.getBoundingBox().deflate(0.1D);
        int minX = Mth.floor(box.minX);
        int maxX = Mth.floor(box.maxX);
        int minY = Mth.floor(box.minY);
        int maxY = Mth.floor(box.maxY);
        int minZ = Mth.floor(box.minZ);
        int maxZ = Mth.floor(box.maxZ);
        int converted = 0;
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (converted >= MAX_BLOCK_BURST_PER_TICK) {
                        return;
                    }
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!this.level().hasChunkAt(pos)) {
                        continue;
                    }
                    BlockState state = this.level().getBlockState(pos);
                    if (state.isAir() || state.getDestroySpeed(this.level(), pos) == -1.0F
                            || !this.level().canSeeSkyFromBelowWater(pos)) {
                        continue;
                    }
                    if (!state.getFluidState().isEmpty()) {
                        this.level().removeBlock(pos, false);
                    } else {
                        FallingBlockEntity.fall(this.level(), pos, state);
                        converted++;
                    }
                }
            }
        }
    }

    private static final double AXIS_EPSILON = 1.5D;

    private static final int BEAM_DEBUFF_INTERVAL = 10;

    private static final int BEAM_DEBUFF_LEVEL_TICKS = 100;

    private static final int BEAM_DEBUFF_MAX_LEVEL = 5;

    private static final int BEAM_DEBUFF_RESET_TICKS = 30;

    private static final int BEAM_DEBUFF_DURATION = 30;

    private static final String KEY_BEAM_PULL_START = "goety_storm:beam_pull_start";
    private static final String KEY_BEAM_PULL_LAST = "goety_storm:beam_pull_last";

    private StormBeamVolume previousBeam;
    @Nullable private LivingEntity prey;
    @Nullable private LivingEntity damagedBoss;
    private long lastBossHit;
    private long lastCapture;

    boolean feeding() {
        if(prey==null) return false;
        long elapsed=level().getGameTime()-lastCapture;
        if(elapsed<0 || elapsed>1 || isInvisible() || !isAlive() || getRider()!=null || !hasLivingResident()
                || !prey.isAlive() || prey.isInvisible() || prey.isInvulnerable() || !eligible(prey,prey!=getTarget())) {
            prey=null;
            return false;
        }
        return true;
    }

    private List<LivingEntity> findBeamTargets() {
        StormBeamVolume volume=StormBeamVolume.of(this,false,isSplitting());
        List<LivingEntity> hits=volume.hits(this,getRider(),previousBeam);
        previousBeam=volume;
        return hits;
    }

    private void attractBeamHit(LivingEntity hit) {
        if (hit instanceof Mob mob && mob.isInvulnerable()) {
            return;
        }
        if (StormBeamDamage.isBoss(hit)) {
            if (hit instanceof Mob mob) {
                mob.setTarget(this);
            }
            StormBeamDamage.apply(this, hit);
            return;
        }
        MobEffectInstance wither = new MobEffectInstance(MobEffects.WITHER,
                -1, 1);
        if (hit.canBeAffected(wither)) {
            hit.addEffect(wither, this);
        }
        if (hit instanceof Mob mob) {
            mob.setTarget(this);
        }
        this.pullTowardMouth(hit);
    }

    private void pullTowardMouth(LivingEntity entity) {
        StormBeamVolume.pull(this,partEyeHeight(),entity);
        this.applyBeamDebuffs(entity);
    }

    private void applyBeamDebuffs(LivingEntity entity) {
        if (this.level().isClientSide || this.tickCount % BEAM_DEBUFF_INTERVAL != 0) {
            return;
        }
        CompoundTag data = entity.getPersistentData();
        long now = this.level().getGameTime();
        long last = data.getLong(KEY_BEAM_PULL_LAST);
        long start = data.getLong(KEY_BEAM_PULL_START);
        if (last == 0L || now - last > BEAM_DEBUFF_RESET_TICKS) {
            start = now;
        }
        data.putLong(KEY_BEAM_PULL_START, start);
        data.putLong(KEY_BEAM_PULL_LAST, now);
        int level = (int) Math.min(BEAM_DEBUFF_MAX_LEVEL,
                1L + (now - start) / BEAM_DEBUFF_LEVEL_TICKS);
        MobEffectInstance sapped = new MobEffectInstance(GoetyEffects.SAPPED.get(),
                BEAM_DEBUFF_DURATION, level - 1);
        MobEffectInstance wane = new MobEffectInstance(GoetyEffects.WANE.get(),
                BEAM_DEBUFF_DURATION, level - 1);
        if (entity.canBeAffected(sapped)) {
            entity.addEffect(sapped, this);
        }
        if (entity.canBeAffected(wane)) {
            entity.addEffect(wane, this);
        }
    }

    private void tickTargetSpecial(LivingEntity target) {
        if (target instanceof EnderMan enderman) {
            WitherStormEntity storm = this.getResidentWitherStorm();
            enderman.setTarget(storm != null ? storm : this);
            if (this.random.nextInt(500) == 0 && enderman.getCarriedBlock() == null) {
                this.hurt(this.damageSources().mobAttack(enderman), 2500.0F);
                enderman.setCarriedBlock(Blocks.OBSIDIAN.defaultBlockState());
            }
        } else if (target instanceof EnderDragon dragon && dragon.getHealth() <= 1.0F) {
            this.level().addParticle(net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                    dragon.getX(), dragon.getY() + dragon.getBbHeight() * 0.5D, dragon.getZ(),
                    0.0D, 0.0D, 0.0D);
        } else {
            if (target instanceof Mob mob) {
                mob.setTarget(this);
            }
            if (StormBeamDamage.isBoss(target)) {
                if(StormBeamDamage.apply(this,target)) {
                    damagedBoss=target;
                    lastBossHit=level().getGameTime();
                }
            } else {
                this.pullTowardMouth(target);
            }
        }
    }

    private void devour(LivingEntity victim) {
        WitherStormEntity storm = this.getResidentWitherStorm();
        if (storm == null || victim.distanceToSqr(this) > 100.0D) {
            return;
        }
        LivingEntity owner = storm.getTrueOwner();
        if (WitherStormConfig.ANNOUNCE.get() && owner instanceof Player player) {
            player.sendSystemMessage(Component.translatable("message.goety_storm.eaten",
                    victim.getDisplayName(), storm.getName()));
        }
        if (victim.getBbHeight() >= 5.0F || StormBeamDamage.isBoss(victim)) {
            this.playSound(WitherStormSounds.CRUSH_FLESH_HEAVY.get(), 10.0F, 1.0F);
        }
        if (StormBeamDamage.isBoss(victim)) {
            victim.setHealth(0.0F);
            victim.push(0.0D, 1.0D, 0.0D);
            victim.push(0.0D, 1.0D, 0.0D);
            victim.push(0.0D, 1.0D, 0.0D);
        } else if (victim instanceof Player player) {
            player.hurt(player.damageSources().mobAttack(this), Float.MAX_VALUE);
        } else {
            victim.discard();
        }
        StormSoulGrowth.consumeMob(storm,victim);
        openMouth(2);
    }

    @Override
    protected InteractionResult mobInteract(Player player,
            InteractionHand hand) {
        WitherStormEntity storm = this.getResidentWitherStorm();
        if (player.getItemInHand(hand).isEmpty() && this.getPassengers().isEmpty()
                && !this.isBaby() && this.hasLivingResident() && storm != null
                && storm.getCenterHead() == this
                && storm.getTrueOwner() == player) {
            if (!this.level().isClientSide) {
                player.startRiding(this);
                if(getRider()==player && storm.boarding(this)) storm.orders.endBoard();
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public double getPassengersRidingOffset() {
        return this.getBbHeight() * 0.75D;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        float rot = this.getYRot() * ((float) Math.PI / 180.0F);
        double front = 6.0D;
        moveFunction.accept(passenger,
                this.getX() - Mth.sin(rot) * front,
                this.getY() + this.getPassengersRidingOffset(),
                this.getZ() + Mth.cos(rot) * front);
    }

    @Nullable
    public Player getRider() {
        return this.getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        if (this.level().isClientSide || this.isInvisible() || this.isAlliedTo(target) || !canFace(target)) {
            return;
        }
        Vec3 look = this.getLookAngle();
        double dx = target.getX() - (this.getX() + look.x);
        double dy = target.getY() - target.getDeltaMovement().y - (this.getY() + 2.0D);
        double dz = target.getZ() - (this.getZ() + look.z);
        WitherStormSkullEntity skull = new WitherStormSkullEntity(this.level(), this, dx, dy, dz);
        skull.setPos(this.getX() + look.x * 2.0D, this.getY() + 2.0D, this.getZ() + look.z * 2.0D);
        skull.damage = (float) this.getAttribute(Attributes.ATTACK_DAMAGE).getValue();
        this.level().addFreshEntity(skull);
        openMouth(5);
        this.playSound(net.minecraft.sounds.SoundEvents.WITHER_SHOOT, 10.0F, 0.8F);
    }

    @Override
    public boolean damagedByStormSkull(Entity source) {
        return source instanceof WitherStormSkullEntity;
    }

    @Override
    protected void tickDeath() {
        if (!this.level().isClientSide && this.isDeadOrDying()) {
            this.burstBlocksOnDeath();
        }
        super.tickDeath();
    }

    private void burstBlocksOnDeath() {
        LivingEntity target = this.getTarget();
        WitherStormEntity storm = this.getResidentWitherStorm();
        if (storm == null || !storm.isAlive() || target == null || !storm.canDestroyBlocks()
                || !this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return;
        }
        int times = 1;
        if (storm.getPhase() >= 2) {
            times = 4;
        } else if (storm.getPhase() == 1) {
            times = 2;
        }
        int range = Math.max(2, 3 * times);
        int converted = 0;
        for (int i = 0; i < 1500 * times && converted < MAX_DEATH_BURST_PER_TICK; i++) {
            int x = Mth.floor(target.getX())
                    + Mth.nextInt(this.random, 2, range) * Mth.nextInt(this.random, -1, 1);
            int y = Mth.floor(target.getY())
                    + Mth.nextInt(this.random, 2, range) * Mth.nextInt(this.random, -1, 1);
            int z = Mth.floor(target.getZ())
                    + Mth.nextInt(this.random, 2, range) * Mth.nextInt(this.random, -1, 1);
            BlockPos pos = new BlockPos(x, y, z);
            if (!this.level().hasChunkAt(pos) || !this.level().canSeeSky(pos)) {
                continue;
            }
            BlockState state = this.level().getBlockState(pos);
            if (state.isAir() || state.getDestroySpeed(this.level(), pos) == -1.0F) {
                continue;
            }
            if (!state.getFluidState().isEmpty()) {
                this.level().removeBlock(pos, false);
            } else {
                FallingBlockEntity.fall(this.level(), pos, state);
                converted++;
            }
        }
    }
}
