package cn.blockforge.generated.witherstorm;

import java.util.ArrayList;
import java.util.List;
import com.Polarice3.Goety.client.particles.CircleExplodeParticleOption;
import com.Polarice3.Goety.client.particles.SphereExplodeParticleOption;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.WitherSkeletonServant;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import cn.blockforge.generated.goetysupreme.util.MinionGroundPlacement;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.util.ServantArmorTrims;
import cn.blockforge.generated.goetysupreme.entity.WitherServant;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.registries.ForgeRegistries;

public final class StormMinions {

    public static final String KEY_MINION = "goety_storm:minion";

    public static final String KEY_AGE = "goety_storm:minion_age";

    public static final String KEY_LIFE = "goety_storm:minion_life";

    public static final String KEY_SOUL = "goety_storm:minion_soul";

    public static final String KEY_NO_BOON = "goety_storm:no_boon";

    public static final String SKELETON = "skeleton";
    static final String VANGUARD="storm_vanguard";
    public static final String PLAIN_WITHER = "plain_wither";
    static final String LARGE="goety_storm:large";
    private static final String STAGE="goety_storm:stage46";
    private static final String UPDATED="goety_storm:boons47";

    public static final int PLAIN_WITHER_LIFE_TICKS = 20 * 60 * 8;

    public static final int SKELETON_LIMIT_COMMAND_BLOCK_WITHER = 8;

    public static final int SKELETON_LIMIT_WITHER_STORM = 16;
    static final int SKELETON_LIMIT_SPLIT = 12;

    private static final double SKELETON_COUNT_RANGE = 256.0D;

    public static final int SKELETON_MAX_LEVEL = 7;

    public static final int STORM_SKELETON_LEVEL = SKELETON_MAX_LEVEL;

    private static final double KNOCKBACK_RESISTANCE_LEVEL_5 = 0.2D;

    private static final double KNOCKBACK_RESISTANCE_LEVEL_6 = 0.4D;

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET};

    private static final ColorUtil SUMMON_COLOR = new ColorUtil(9430751);
    private static final int SUMMON_SMOKE_FROM = 1552608;
    private static final int SUMMON_SMOKE_TO = 0xFFFFFF;

    private StormMinions() {
    }

    public static void summonSkeletons(LivingEntity boss, int count) {
        if (boss.level().isClientSide || !(boss.level() instanceof ServerLevel level)) {
            return;
        }
        boolean stormTier = boss instanceof WitherStormEntity;
        int commandStage = boss instanceof CommandBlockWitherEntity commandBlockWither
                ? commandBlockWither.getFormStage() : 0;
        int gearLevel = stormTier ? STORM_SKELETON_LEVEL : commandStage;
        List<WitherSkeletonServant> owned = ownedServants(level, boss);
        if (!stormTier) {
            for (WitherSkeletonServant servant : owned) {
                applySkeletonBoons(servant, boss, gearLevel, false);
                applySkeletonGear(servant, boss, gearLevel, false);
            }
        }
        if (count <= 0) {
            return;
        }
        int limit = stormTier ? SKELETON_LIMIT_WITHER_STORM : SKELETON_LIMIT_COMMAND_BLOCK_WITHER;
        if (boss instanceof WitherStormEntity storm && storm.doesntContainACommandBlock()) {
            limit = SKELETON_LIMIT_SPLIT;
        }
        var plan=StormFormationQuota.plan(count,limit,stormTier,limit==SKELETON_LIMIT_SPLIT,owned.size(),vanguardCount(level,boss));
        int allowed=plan.skeletons()+plan.vanguards();
        if (allowed <= 0) {
            return;
        }
        for (int index = 0; index < allowed; ++index) {
            boolean guard=index<plan.vanguards();
            com.Polarice3.Goety.common.entities.ally.Summoned minion = guard ? WitherStormEntities.STORM_VANGUARD.get().create(level)
                    : new WitherSkeletonServant(ModEntityType.WITHER_SKELETON_SERVANT.get(),level);
            if(minion==null)continue;
            double angle = index * Mth.TWO_PI / allowed + level.random.nextDouble() * 0.8D;
            double spawnX = boss.getX() + Mth.cos((float) angle) * 3.0D;
            double spawnZ = boss.getZ() + Mth.sin((float) angle) * 3.0D;
            minion.moveTo(spawnX, MinionGroundPlacement.groundFeetY(level, spawnX, spawnZ,
                    boss.getY(), MinionGroundPlacement.SKELETON_CLEARANCE), spawnZ, 0.0F, 0.0F);
            minion.setTrueOwner(boss);
            minion.setLimitedLife(cn.blockforge.generated.goetysupreme.util.ServantLimits.SUMMONED_LIFESPAN_TICKS);
            minion.setPersistenceRequired();
            mark(minion, guard?VANGUARD:SKELETON, 0);
            minion.finalizeSpawn(level, level.getCurrentDifficultyAt(minion.blockPosition()),
                    MobSpawnType.TRIGGERED, null, null);
            if(minion instanceof WitherSkeletonServant skeleton){
                applySkeletonBoons(skeleton, boss, gearLevel, stormTier);
                applySkeletonGear(skeleton, boss, gearLevel, stormTier);
            }else if(minion instanceof StormVanguard vanguard)refreshVanguard(vanguard);
            minion.setFollowing();
            setFollowRange(minion, boss);
            StormSkeletonFollowGoal.attach(minion, boss);
            StormSkeletonTargetGoal.attach(minion, boss);
            level.addFreshEntity(minion);
            playSummonAura(level, minion, stormTier ? 2.2F : 1.5F);
        }
        playSummonFlash(level, boss, stormTier ? 6.0F : 3.5F);
        boss.playSound(SoundEvents.WITHER_SHOOT, 2.0F, 0.7F);
    }

    static int skeletonCount(ServerLevel level,LivingEntity boss){return ownedServants(level,boss).size();}
    static int vanguardCount(ServerLevel level,LivingEntity boss){
        List<StormVanguard> guards=new ArrayList<>();
        level.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(StormVanguard.class),
                v->v.isAlive() && boss.getUUID().equals(v.getOwnerId()) && VANGUARD.equals(v.getPersistentData().getString(KEY_MINION)),guards);
        return guards.size();
    }
    static int vanguardStage(StormVanguard mob){
        var data=mob.getPersistentData();
        return VANGUARD.equals(data.getString(KEY_MINION))?data.getInt(STAGE):0;
    }
    static void refreshVanguard(StormVanguard mob){
        var data=mob.getPersistentData();if(!VANGUARD.equals(data.getString(KEY_MINION)))return;
        var boss=mob.getTrueOwner();boolean full=boss instanceof WitherStormEntity;
        int level=full?STORM_SKELETON_LEVEL:boss instanceof CommandBlockWitherEntity early?early.getFormStage():-1;
        if(level<0)return;
        int stage=full?SKELETON_MAX_LEVEL+1:level;
        if(data.contains(STAGE) && data.getInt(STAGE)==stage)return;
        float before=mob.getMaxHealth();
        StormSkeletonGrowth.apply(level,mob.getAttribute(Attributes.ATTACK_DAMAGE),mob.getAttribute(Attributes.MOVEMENT_SPEED),null);
        StormSkeletonGrowth.vanguardHealth(mob.getAttribute(Attributes.MAX_HEALTH),level);
        StormSkeletonGrowth.armor(mob.getAttribute(Attributes.ARMOR),level>=SKELETON_MAX_LEVEL);
        if(mob.getMaxHealth()!=before)mob.setHealth(Math.min(mob.getMaxHealth(),mob.getHealth()+Math.max(0,mob.getMaxHealth()-before)));
        if(level>=5)addInfinite(mob,GoetyEffects.NECROSIS.get(),0,boss);
        data.putInt(STAGE,stage);
        if(full){addInfinite(mob,MobEffects.DAMAGE_BOOST,0,boss);addInfinite(mob,GoetyEffects.CHARGED.get(),0,boss);syncSpeed(mob);}
    }
    private static List<WitherSkeletonServant> ownedServants(ServerLevel level, LivingEntity boss) {
        if (boss instanceof WitherStormEntity storm && storm.doesntContainACommandBlock()) {
            // 护卫可能远离留在战场的骷髅。每轮按直属召唤者统计本维度已加载个体，不按玩家合并。
            List<WitherSkeletonServant> splits = new ArrayList<>();
            level.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(WitherSkeletonServant.class),
                    skeleton -> skeleton.isAlive() && boss.getUUID().equals(skeleton.getOwnerId()), splits, SKELETON_LIMIT_SPLIT);
            return splits;
        }
        List<WitherSkeletonServant> owned = new ArrayList<>();
        for (WitherSkeletonServant servant : level.getEntitiesOfClass(WitherSkeletonServant.class,
                boss.getBoundingBox().inflate(SKELETON_COUNT_RANGE))) {
            if (servant.isAlive() && servant.getTrueOwner() == boss) {
                owned.add(servant);
            }
        }
        return owned;
    }

    private static void applySkeletonBoons(WitherSkeletonServant minion, LivingEntity boss,
            int level, boolean stormTier) {
        var tag=minion.getPersistentData();
        if(!SKELETON.equals(tag.getString(KEY_MINION)))return;
        if(!tag.contains(STAGE) && minion.isAddedToWorld()){
            // 旧档不记录效果来源，仅迁移风暴旧档位对应的永久效果，不清除临时或更高等级增益。
            if(level>=2) retire(minion,GoetyEffects.BUFF.get(),level/2-1);
            if(level>=3) retire(minion,MobEffects.MOVEMENT_SPEED,0);
            if(level>=4) retire(minion,MobEffects.DAMAGE_RESISTANCE,0);
        }
        if(!tag.getBoolean(UPDATED) && minion.isAddedToWorld() && (level>=SKELETON_MAX_LEVEL || tag.getInt(STAGE)>=SKELETON_MAX_LEVEL))
            retire(minion,GoetyEffects.IRON_HIDE.get(),0);
        tag.putBoolean(UPDATED,true);
        tag.putInt(STAGE,stormTier?SKELETON_MAX_LEVEL+1:level);
        boolean large=level>=4;
        float before=minion.getMaxHealth();
        StormSkeletonGrowth.apply(level,minion.getAttribute(Attributes.ATTACK_DAMAGE),
                minion.getAttribute(Attributes.MOVEMENT_SPEED),minion.getAttribute(Attributes.MAX_HEALTH));
        if(before!=minion.getMaxHealth()){
            float extra=Math.max(0,minion.getMaxHealth()-before);
            minion.setHealth(Math.min(minion.getMaxHealth(),minion.getHealth()+extra));
        }
        if(tag.getBoolean(LARGE)!=large){
            tag.putBoolean(LARGE,large);
            minion.refreshDimensions();
            StormHorizon.refreshMinion(minion);
        }
        if(level>=5)addInfinite(minion,GoetyEffects.NECROSIS.get(),0,boss);
        StormSkeletonGrowth.armor(minion.getAttribute(Attributes.ARMOR),level>=SKELETON_MAX_LEVEL);
        if(stormTier){
            addInfinite(minion,MobEffects.DAMAGE_BOOST,0,boss);
            addInfinite(minion,GoetyEffects.CHARGED.get(),0,boss);
            syncSpeed(minion);
        }
    }

    static void syncSpeed(com.Polarice3.Goety.common.entities.ally.Summoned mob){
        var data=mob.getPersistentData();
        if(!(SKELETON.equals(data.getString(KEY_MINION)) || VANGUARD.equals(data.getString(KEY_MINION))) || data.getInt(STAGE)<=SKELETON_MAX_LEVEL)return;
        var charged=mob.getEffect(GoetyEffects.CHARGED.get());
        if(charged==null && mob.getTrueOwner() instanceof WitherStormEntity owner){
            addInfinite(mob,GoetyEffects.CHARGED.get(),0,owner);
            charged=mob.getEffect(GoetyEffects.CHARGED.get());
        }
        StormSkeletonGrowth.speed(mob.getAttribute(Attributes.MOVEMENT_SPEED),true,charged==null || charged.getAmplifier()==0);
    }

    private static void retire(WitherSkeletonServant mob,MobEffect effect,int highest){
        var active=mob.getEffect(effect);
        if(active!=null && active.isInfiniteDuration() && active.getAmplifier()<=highest
                && active.isVisible() && !active.isAmbient())mob.removeEffect(effect);
    }

    static void refreshGrowth(WitherSkeletonServant mob){
        var data=mob.getPersistentData();
        if(!SKELETON.equals(data.getString(KEY_MINION)))return;
        var owner=mob.getTrueOwner();
        boolean full=owner instanceof WitherStormEntity;
        int level=full?STORM_SKELETON_LEVEL:owner instanceof CommandBlockWitherEntity early?early.getFormStage():-1;
        if(level<0)return;
        if(!data.getBoolean(UPDATED) || !data.contains(STAGE) || data.getInt(STAGE)!=(full?SKELETON_MAX_LEVEL+1:level))
            applySkeletonBoons(mob,owner,level,full);
    }

    private static void addInfinite(LivingEntity minion, MobEffect effect, int amplifier,
            LivingEntity source) {
        if (effect == null) {
            return;
        }
        MobEffectInstance instance = new MobEffectInstance(effect, -1, amplifier, false, false, true);
        if (minion.canBeAffected(instance)) {
            minion.addEffect(instance, source);
        }
    }

    private static void equipSkeleton(WitherSkeletonServant minion, int level) {
        if (level >= 7) {
            equipArmor(minion,
                    ModItems.BLACK_IRON_HELMET.get(), ModItems.BLACK_IRON_CHESTPLATE.get(),
                    ModItems.BLACK_IRON_LEGGINGS.get(), ModItems.BLACK_IRON_BOOTS.get());
            minion.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.DARK_AXE.get()));
            return;
        }
        if (level >= 6) {
            if ((minion.getUUID().getLeastSignificantBits() & 1L) == 0L) {
                equipArmor(minion, Items.IRON_HELMET, Items.IRON_CHESTPLATE,
                        Items.IRON_LEGGINGS, Items.IRON_BOOTS);
                minion.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
            } else {
                equipArmor(minion,
                        ModItems.BLACK_IRON_HELMET.get(), ModItems.BLACK_IRON_CHESTPLATE.get(),
                        ModItems.BLACK_IRON_LEGGINGS.get(), ModItems.BLACK_IRON_BOOTS.get());
                minion.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.DARK_AXE.get()));
            }
            return;
        }
        if (level >= 5) {
            equipArmor(minion, Items.IRON_HELMET, Items.IRON_CHESTPLATE,
                    Items.IRON_LEGGINGS, Items.IRON_BOOTS);
            minion.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
            return;
        }
        if (level >= 3) {
            equipArmor(minion, Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE,
                    Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS);
        } else if (level >= 1) {
            equipArmor(minion, Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE,
                    Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS);
            dyePureBlack(minion);
        }
        if (level >= 4) {
            minion.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
        } else if (level >= 2) {
            minion.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        }
    }

    private static void equipArmor(WitherSkeletonServant minion, Item helmet, Item chest,
            Item legs, Item boots) {
        minion.setItemSlot(EquipmentSlot.HEAD, new ItemStack(helmet));
        minion.setItemSlot(EquipmentSlot.CHEST, new ItemStack(chest));
        minion.setItemSlot(EquipmentSlot.LEGS, new ItemStack(legs));
        minion.setItemSlot(EquipmentSlot.FEET, new ItemStack(boots));
    }

    private static void applySkeletonGear(WitherSkeletonServant minion, LivingEntity boss,
            int level, boolean stormTier) {
        equipSkeleton(minion, level);
        enchantSkeletonGear(minion, level, stormTier);
        applyKnockbackResistance(minion, level);
        ServantArmorTrims.applyWitherSkeletonTrim(minion);
    }

    private static void enchantSkeletonGear(WitherSkeletonServant minion, int level,
            boolean stormTier) {
        if (level >= 3) {
            for (EquipmentSlot slot : ARMOR_SLOTS) {
                enchantArmorPiece(minion, slot, true);
            }
        } else if (level >= 1) {
            for (EquipmentSlot slot : ARMOR_SLOTS) {
                enchantArmorPiece(minion, slot, false);
            }
        }
        int sharpness = stormTier ? 3 : 2;
        if (level >= 4) {
            enchantWeapon(minion, sharpness, true);
        } else if (level >= 2) {
            enchantWeapon(minion, sharpness, false);
        }
    }

    private static void enchantArmorPiece(WitherSkeletonServant minion, EquipmentSlot slot,
            boolean protection) {
        ItemStack stack = minion.getItemBySlot(slot);
        if (stack.isEmpty()) {
            return;
        }
        if (protection) {
            stack.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 1);
        }
        stack.enchant(Enchantments.UNBREAKING, 1);
    }

    private static void enchantWeapon(WitherSkeletonServant minion, int sharpness,
            boolean unbreaking) {
        ItemStack stack = minion.getMainHandItem();
        if (stack.isEmpty()) {
            return;
        }
        stack.enchant(Enchantments.SHARPNESS, sharpness);
        if (unbreaking) {
            stack.enchant(Enchantments.UNBREAKING, 1);
        }
    }

    private static void applyKnockbackResistance(WitherSkeletonServant minion, int level) {
        double resistance = level >= 6 ? KNOCKBACK_RESISTANCE_LEVEL_6
                : level >= 5 ? KNOCKBACK_RESISTANCE_LEVEL_5 : 0.0D;
        if (resistance <= 0.0D) {
            return;
        }
        AttributeInstance attribute = minion.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (attribute != null) {
            attribute.setBaseValue(resistance);
        }
    }

    private static void dyePureBlack(WitherSkeletonServant minion) {
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = minion.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                stack.getOrCreateTagElement("display").putInt("color", 0x000000);
            }
        }
    }

    public static void summonPlainWitherServant(LivingEntity boss, int lifeTicks) {
        if (boss.level().isClientSide || !(boss.level() instanceof ServerLevel level)) {
            return;
        }
        WitherServant servant = new WitherServant(ModEntityTypes.WITHER_SERVANT.get(), level);
        double angle = level.random.nextDouble() * Mth.TWO_PI;
        double spawnX = boss.getX() + Mth.cos((float) angle) * 4.0D;
        double spawnZ = boss.getZ() + Mth.sin((float) angle) * 4.0D;
        servant.moveTo(spawnX, MinionGroundPlacement.groundFeetY(level, spawnX, spawnZ, boss.getY(),
                MinionGroundPlacement.WITHER_CLEARANCE), spawnZ, level.random.nextFloat() * 360.0F, 0.0F);
        servant.setTrueOwner(boss);
        servant.setPersistenceRequired();
        mark(servant, PLAIN_WITHER, lifeTicks);
        servant.getPersistentData().putBoolean(KEY_NO_BOON, true);
        servant.setLimitedLife(lifeTicks);
        level.addFreshEntity(servant);
        playSummonAura(level, servant, 3.2F);
        playSummonFlash(level, boss, 7.0F);
        boss.playSound(SoundEvents.WITHER_SPAWN, 1.0F, 1.4F);
    }

    private static void setFollowRange(LivingEntity minion, LivingEntity boss) {
        AttributeInstance followRange = minion.getAttribute(Attributes.FOLLOW_RANGE);
        if (followRange != null) {
            followRange.setBaseValue(StormSkeletonFollowGoal.followRangeFor(boss));
        }
    }

    private static void playSummonAura(ServerLevel level, LivingEntity minion, float radius) {
        ParticleOptions summonParticle = goetyParticle("summon", ParticleTypes.SOUL);
        for (int i = 0; i < 12 + level.random.nextInt(9); ++i) {
            level.sendParticles(summonParticle, minion.getRandomX(1.2D), minion.getY() + 0.05D,
                    minion.getRandomZ(1.2D), 0, 0.0D, 0.06D, 0.0D, 1.0D);
        }
        level.sendParticles(goetyParticle("soul_explode", ParticleTypes.SOUL_FIRE_FLAME),
                minion.getX(), minion.getY() + 0.1D, minion.getZ(), 0, 0.0D, 2.0D, 0.0D, 1.0D);
        ServerParticleUtil.summonUndeadParticles(level, minion, SUMMON_COLOR, SUMMON_SMOKE_FROM,
                SUMMON_SMOKE_TO);
        level.sendParticles(new CircleExplodeParticleOption(SUMMON_COLOR.red, SUMMON_COLOR.green,
                SUMMON_COLOR.blue, radius, 1), minion.getX(), minion.getY() + 0.05D,
                minion.getZ(), 0, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    private static void playSummonFlash(ServerLevel level, LivingEntity boss, float radius) {
        level.sendParticles(new SphereExplodeParticleOption(SUMMON_COLOR.red, SUMMON_COLOR.green,
                SUMMON_COLOR.blue, radius, 1), boss.getX(),
                boss.getY() + boss.getBbHeight() * 0.5D, boss.getZ(), 0, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    private static ParticleOptions goetyParticle(String path, ParticleOptions fallback) {
        Object type = ForgeRegistries.PARTICLE_TYPES.getValue(
                ResourceLocation.fromNamespaceAndPath("goety", path));
        return type instanceof SimpleParticleType simple ? simple : fallback;
    }

    private static MobEffect goetyEffect(String path, MobEffect fallback) {
        MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(
                ResourceLocation.fromNamespaceAndPath("goety", path));
        return effect != null ? effect : fallback;
    }

    private static void mark(LivingEntity minion, String kind, int lifeTicks) {
        CompoundTag data = minion.getPersistentData();
        data.putString(KEY_MINION, kind);
        data.putInt(KEY_AGE, 0);
        data.putInt(KEY_LIFE, lifeTicks);
        data.putInt(KEY_SOUL, 0);
    }

    public static boolean isStormMinion(LivingEntity entity) {
        return entity.getPersistentData().contains(KEY_MINION);
    }

    public static boolean isPlainWitherServant(LivingEntity entity) {
        return PLAIN_WITHER.equals(entity.getPersistentData().getString(KEY_MINION));
    }

    public static void enforcePlainWitherLifespan(WitherServant servant) {
        CompoundTag data = servant.getPersistentData();
        if (!isPlainWitherServant(servant)) {
            mark(servant, PLAIN_WITHER, PLAIN_WITHER_LIFE_TICKS);
            data.putBoolean(KEY_NO_BOON, true);
            servant.setLimitedLife(PLAIN_WITHER_LIFE_TICKS);
            StormHorizon.refreshMinion(servant);
            return;
        }
        int life = data.getInt(KEY_LIFE);
        int age = data.getInt(KEY_AGE);
        if (life <= 0) {
            life = PLAIN_WITHER_LIFE_TICKS;
            data.putInt(KEY_LIFE, life);
        }
        if (!servant.hasLifespan() || servant.getLifespan() <= 0) {
            servant.setLimitedLife(Math.max(1, life - age));
        }
    }
}
