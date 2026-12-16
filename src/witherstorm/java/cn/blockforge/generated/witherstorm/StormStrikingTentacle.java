package cn.blockforge.generated.witherstorm;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** 两种触手共享起手和命中时序，具体伤害仍交给各自的 doHurtTarget。 */
public abstract class StormStrikingTentacle extends WitherStormPartEntity {
    private static final EntityDataAccessor<Long> START = SynchedEntityData.defineId(StormStrikingTentacle.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> VICTIM = SynchedEntityData.defineId(StormStrikingTentacle.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> OFFSET = SynchedEntityData.defineId(StormStrikingTentacle.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Vector3f> INITIAL = SynchedEntityData.defineId(StormStrikingTentacle.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Float> YAW = SynchedEntityData.defineId(StormStrikingTentacle.class, EntityDataSerializers.FLOAT);
    private LivingEntity pending;
    private Vec3 lastPoint;
    private final boolean heavy;

    protected StormStrikingTentacle(EntityType<? extends StormStrikingTentacle> type, Level level, boolean heavy) {
        super(type, level);
        this.heavy = heavy;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(START, -1L);
        entityData.define(VICTIM, -1);
        entityData.define(OFFSET, new Vector3f());
        entityData.define(INITIAL, new Vector3f());
        entityData.define(YAW, 0f);
    }

    final int impactTick() { return heavy ? 48 : 30; }
    final int endTick() { return heavy ? 90 : 60; }
    final long strikeStart() { return entityData.get(START); }
    final int strikeTarget() { return entityData.get(VICTIM); }
    final Vector3f strikeOffset() { return entityData.get(OFFSET); }
    final Vector3f initialOffset() { return entityData.get(INITIAL); }
    final float initialYaw() { return entityData.get(YAW); }

    static float armScale(boolean heavy, boolean split) {
        return (heavy ? 3.0F : 1.5F) * (split ? WitherStormEntity.SPLIT_SCALE : 1.0F);
    }

    // 分裂普通触手的十节总长小于 54 格，不能把超出物理长度的目标当作已命中。
    private boolean reachable(LivingEntity victim) {
        float scale = armScale(heavy, isSplitting());
        Vec3 root = position().add(Vec3.directionFromRotation(0, yBodyRot).scale(2 * scale))
                .add(0, 2.001 * scale, 0);
        double reach = (128+64+64+96+64+128+148+164+128+128) / 16.0 * scale;
        return root.distanceToSqr(victim.getBoundingBox().getCenter()) <= reach*reach;
    }

    private void syncPoint() {
        Vec3 delta = lastPoint.subtract(position());
        entityData.set(OFFSET, new Vector3f((float)delta.x, (float)delta.y, (float)delta.z));
    }

    private void cancelStrike() {
        pending = null;
        lastPoint = null;
        entityData.set(START, -1L);
        entityData.set(VICTIM, -1);
    }

    private boolean valid(LivingEntity target) {
        return target != null && target.isAlive() && target.level()==level() && !target.isSpectator()
                && !isAlliedTo(target) && distanceToSqr(target)<2916.0D && reachable(target) && hasLineOfSight(target);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (tickCount == 25) tickCount += 40 + random.nextInt(120);
        if (!isAlive() || isInvisible() || !hasLivingResident()) {
            if (strikeStart() >= 0) cancelStrike();
            return;
        }
        LivingEntity target = getTarget();
        if (target != null && isAlliedTo(target)) {
            setTarget(null);
            target = null;
        }
        long now = level().getGameTime();
        if (strikeStart() >= 0) {
            long age = now - strikeStart();
            if (age >= endTick() || age < 0) {
                cancelStrike();
                return;
            }
            // 丢目标只撤销伤害资格，保留原动作时钟和最后有效的世界落点。
            if (pending != null && (pending != target || !pending.isAlive() || pending.level()!=level())) {
                pending = null;
                entityData.set(VICTIM, -1);
            }
            if (pending != null) lastPoint = pending.getBoundingBox().getCenter();
            if (lastPoint != null) syncPoint();
            if (pending != null && age >= impactTick()) {
                LivingEntity victim = pending;
                pending = null;
                entityData.set(VICTIM, -1);
                if (valid(victim)) doHurtTarget(victim);
            }
            return;
        }
        // 保留原触发判定；挥击和回收时禁止重复起手。使用世界时间绕开第 25 刻的随机跳刻。
        if (valid(target) && (tickCount + getId()) % (30 + random.nextInt(10)) == 0) {
            pending = target;
            lastPoint = target.getBoundingBox().getCenter();
            syncPoint();
            entityData.set(INITIAL, new Vector3f(strikeOffset()));
            entityData.set(YAW, yBodyRot);
            entityData.set(VICTIM, target.getId());
            entityData.set(START, now);
        }
    }
}
