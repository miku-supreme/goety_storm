package cn.blockforge.generated.witherstorm;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.items.magic.EsotericTesseract;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PowerableMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CarrierItem extends Item {

    public static final String TAG_ENTITY = "Entity";

    public static final String TAG_NAME = "EntityName";

    public static final String TAG_BOSS = "IsBoss";

    public static final String TAG_WITHER_STORM = "WitherStorm";

    public static final String TAG_HERO = "IsHero";

    public static final String TAG_HEALTH = "CarrierHealth";

    public CarrierItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
    }

    public static float getState(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG_ENTITY)) {
            return 0.0F;
        }
        if (tag.getBoolean(TAG_WITHER_STORM)) {
            return 1.0F;
        }
        CompoundTag entity = tag.getCompound(TAG_ENTITY);
        boolean commandBlockWither = "goety_storm:command_block_wither"
                .equals(entity.getString("id"));
        if (tag.getBoolean(TAG_BOSS) || commandBlockWither) {
            return 0.3F;
        }
        if (tag.getBoolean(TAG_HERO)) {
            return 0.4F;
        }
        return 0.1F;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
            InteractionHand hand) {
        return tryCapture(stack, player, target, hand);
    }

    public static InteractionResult tryCapture(ItemStack stack, Player player, LivingEntity target,
            InteractionHand hand) {
        if (target instanceof WitherStormPartEntity part) {
            WitherStormEntity storm = part.getResidentWitherStorm();
            if (storm == null) {
                return InteractionResult.PASS;
            }
            target = storm;
        }
        if (!(target instanceof Summoned mob) || !mob.isAlive()) {
            return InteractionResult.PASS;
        }
        CompoundTag data = stack.getOrCreateTag();
        if (data.contains(TAG_ENTITY)) {
            return InteractionResult.PASS;
        }
        if (!mob.getPassengers().isEmpty() || mob.isPassenger()) {
            return InteractionResult.PASS;
        }
        if (mob instanceof WitherStormEntity storm) {
            WitherStormHeadEntity head = storm.getCenterHead();
            Player rider = head == null ? null : head.getRider();
            if (rider != null) {
                rider.stopRiding();
            }
        }
        if (mob.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        mob.setWandering(false);
        mob.setStaying(false);

        CompoundTag saved = new CompoundTag();
        mob.save(saved);
        data.put(TAG_ENTITY, saved);
        data.putFloat(TAG_HEALTH, mob.getHealth());
        data.putString(TAG_NAME, mob.getName().getString());
        if (mob instanceof WitherStormEntity) {
            data.putBoolean(TAG_WITHER_STORM, true);
        } else if (mob instanceof CommandBlockWitherEntity || mob instanceof PowerableMob) {
            data.putBoolean(TAG_BOSS, true);
        }
        if (EsotericTesseract.isMedium(mob)) {
            data.putBoolean(TAG_HERO, true);
        }

        player.swing(hand, true);
        SoundSource source = SoundSource.PLAYERS;
        mob.level().playSound(null, mob.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, source, 1.0F, 2.0F);
        mob.level().playSound(null, mob.blockPosition(), SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, source, 1.0F, 2.0F);
        net.minecraft.world.phys.AABB cleanupBox =
                mob.getBoundingBox().inflate(48.0D);
        if (mob instanceof WitherStormEntity storm) {
            for (WitherStormPartEntity part : mob.level().getEntitiesOfClass(WitherStormPartEntity.class,
                    cleanupBox)) {
                if (part.getResidentWitherStorm() == storm) {
                    part.discard();
                }
            }
        }
        mob.discard();
        return InteractionResult.sidedSuccess(false);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        CompoundTag data = stack.getTag();
        if (data == null || !data.contains(TAG_ENTITY)) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        CompoundTag saved = data.getCompound(TAG_ENTITY);
        EntityType<?> type = EntityType.byString(saved.getString("id")).orElse(null);
        if (type == null) {
            return InteractionResult.PASS;
        }
        float savedHealth = data.contains(TAG_HEALTH) ? data.getFloat(TAG_HEALTH)
                : saved.getFloat("Health");
        Entity entity = type.create(level);
        if (!(entity instanceof Summoned mob)) {
            return InteractionResult.PASS;
        }
        mob.load(saved);
        mob.setUUID(java.util.UUID.randomUUID());
        mob.setDeltaMovement(Vec3.ZERO);

        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        Player player = context.getPlayer();
        float yaw = player == null ? 0.0F : player.getYRot();
        mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        mob.setYHeadRot(yaw);

        SoundSource source = SoundSource.PLAYERS;
        level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE, source, 1.0F, 2.0F);
        level.playSound(null, pos, SoundEvents.GLASS_BREAK, source, 1.0F, 2.0F);
        level.playSound(null, pos, SoundEvents.ILLUSIONER_MIRROR_MOVE, source, 1.0F, 1.0F);
        if (!level.addFreshEntity(mob)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel) {
            int count = 2 * (int) (mob.getBbWidth() + mob.getBbHeight()) + 5;
            for (int i = 0; i < count; i++) {
                double dx = serverLevel.random.nextGaussian() * (mob.getBbWidth() / 2.0D);
                double dy = serverLevel.random.nextDouble() * mob.getBbHeight();
                double dz = serverLevel.random.nextGaussian() * (mob.getBbWidth() / 2.0D);
                double x = mob.getX() + dx;
                double y = mob.getY() + dy;
                double z = mob.getZ() + dz;
                serverLevel.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                serverLevel.sendParticles(ParticleTypes.WITCH, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.02D);
                serverLevel.sendParticles(ParticleTypes.ENTITY_EFFECT, x, y, z, 1,
                        serverLevel.random.nextFloat(), serverLevel.random.nextFloat(),
                        serverLevel.random.nextFloat(), 0.0D);
            }
        }
        if (savedHealth > 0.0F) {
            mob.setHealth(Mth.clamp(savedHealth, 0.0F, mob.getMaxHealth()));
        }

        data.remove(TAG_ENTITY);
        data.remove(TAG_HEALTH);
        data.remove(TAG_NAME);
        data.remove(TAG_BOSS);
        data.remove(TAG_HERO);
        data.remove(TAG_WITHER_STORM);
        return InteractionResult.sidedSuccess(false);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
            TooltipFlag flag) {
        tooltip.add(Component.translatable("item.goety_storm.carrier.desc").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.goety_storm.carrier.howto").withStyle(ChatFormatting.GOLD));
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(TAG_NAME)) {
            tooltip.add(Component.translatable("item.goety_storm.carrier.holding", tag.getString(TAG_NAME))
                    .withStyle(ChatFormatting.BLUE));
        } else {
            tooltip.add(Component.translatable("item.goety_storm.carrier.holding",
                    Component.translatable("item.goety_storm.carrier.nothing")).withStyle(ChatFormatting.BLUE));
        }
    }
}
