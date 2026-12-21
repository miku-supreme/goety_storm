package cn.blockforge.generated.witherstorm;

import com.Polarice3.Goety.common.items.magic.EsotericTesseract;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import javax.annotation.Nullable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public final class WitherStormEvents {

    private WitherStormEvents() {
    }

    @Mod.EventBusSubscriber(modid = WitherStormMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Common {
        private Common() {
        }

        @SubscribeEvent
        public static void registerAttributes(EntityAttributeCreationEvent event) {
            event.put(WitherStormEntities.STORM_VANGUARD.get(),StormVanguard.createAttributes().build());
            event.put(WitherStormEntities.WITHER_STORM.get(),
                    WitherStormEntity.createAttributes().build());
            event.put(WitherStormEntities.COMMAND_BLOCK_WITHER.get(),
                    CommandBlockWitherEntity.createAttributes().build());
            event.put(WitherStormEntities.WITHER_STORM_HEAD.get(),
                    WitherStormHeadEntity.createAttributes().build());
            event.put(WitherStormEntities.WITHER_STORM_TENTACLE.get(),
                    WitherStormTentacleEntity.createAttributes().build());
            event.put(WitherStormEntities.WITHER_STORM_TENTACLE_DEVOURER.get(),
                    WitherStormTentacleDevourerEntity.createAttributes().build());
        }
    }

    @Mod.EventBusSubscriber(modid = WitherStormMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD,
            value = Dist.CLIENT)
    public static final class Client {
        private Client() {
        }

        @SubscribeEvent
        public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(StormVanguardModel.LAYER_LOCATION,StormVanguardModel::createBodyLayer);
            event.registerLayerDefinition(WitherStormModel.LAYER, WitherStormModel::createBodyLayer);
            event.registerLayerDefinition(WitherStormBodyModel.LAYER, WitherStormBodyModel::createBodyLayer);
            event.registerLayerDefinition(WitherStormHeadModel.LAYER, WitherStormHeadModel::createBodyLayer);
            event.registerLayerDefinition(WitherStormTentacleModel.LAYER,
                    WitherStormTentacleModel::createBodyLayer);
            event.registerLayerDefinition(WitherStormTentacleDevourerModel.LAYER,
                    WitherStormTentacleDevourerModel::createBodyLayer);
            event.registerLayerDefinition(WitherStormTractorBeamModel.LAYER,
                    WitherStormTractorBeamModel::createBodyLayer);
            event.registerLayerDefinition(CommandBlockWitherBodyModel.LAYER,
                    CommandBlockWitherBodyModel::createBodyLayer);
            event.registerLayerDefinition(WitherStormSkullModel.LAYER,
                    WitherStormSkullModel::createBodyLayer);
            event.registerLayerDefinition(CommandBlockWitherModel.LAYER,
                    CommandBlockWitherModel::createBodyLayer);
        }

        @SubscribeEvent
        @SuppressWarnings({"rawtypes", "unchecked"})
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(WitherStormEntities.STORM_VANGUARD.get(),StormVanguardRenderer::new);
            event.registerEntityRenderer((EntityType) WitherStormEntities.WITHER_STORM.get(),
                    WitherStormRenderer::new);
            event.registerEntityRenderer(
                    (EntityType) WitherStormEntities.COMMAND_BLOCK_WITHER.get(),
                    CommandBlockWitherRenderer::new);
            event.registerEntityRenderer((EntityType) WitherStormEntities.WITHER_STORM_HEAD.get(),
                    WitherStormPartRenderers.Head::new);
            event.registerEntityRenderer((EntityType) WitherStormEntities.WITHER_STORM_TENTACLE.get(),
                    WitherStormPartRenderers.Tentacle::new);
            event.registerEntityRenderer(
                    (EntityType) WitherStormEntities.WITHER_STORM_TENTACLE_DEVOURER.get(),
                    WitherStormPartRenderers.Devourer::new);
            event.registerEntityRenderer((EntityType) WitherStormEntities.WITHER_STORM_SKULL.get(),
                    WitherStormSkullRenderer::new);
        }

        @SubscribeEvent
        public static void registerItemProperties(FMLClientSetupEvent event) {
            event.enqueueWork(() -> ItemProperties.register(WitherStormMod.CARRIER.get(),
                    ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID, "carrying"),
                    (stack, level, entity, seed) -> CarrierItem.getState(stack)));
        }
    }

    @Mod.EventBusSubscriber(modid = WitherStormMod.MOD_ID)
    public static final class Game {
        private static final String IFRAME_KEY = "GoetyStormIndependentIframe";
        private static final int INDEPENDENT_INVULNERABLE_TICKS = 10;

        private Game() {
        }

        @SubscribeEvent
        public static void onIndependentIframe(LivingHurtEvent event) {
            LivingEntity entity = event.getEntity();
            if (entity.level().isClientSide()
                    || (!(entity instanceof WitherStormEntity)
                            && !(entity instanceof CommandBlockWitherEntity))) {
                return;
            }
            DamageSource source = event.getSource();
            if (source.is(DamageTypes.WITHER)
                    || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                return;
            }
            long now = entity.level().getGameTime();
            long last = entity.getPersistentData().getLong(IFRAME_KEY);
            if (now - last < INDEPENDENT_INVULNERABLE_TICKS) {
                event.setAmount(0.0F);
                return;
            }
            if (event.getAmount() > 0.0F) {
                entity.getPersistentData().putLong(IFRAME_KEY, now);
            }
        }

        @SubscribeEvent
        public static void onCarrierCapture(PlayerInteractEvent.EntityInteract event) {
            Player player = event.getEntity();
            if(event.getItemStack().is(WitherStormMod.CONTROLLER.get()) && event.getTarget() instanceof LivingEntity entity
                    && (entity instanceof WitherStormEntity || entity instanceof CommandBlockWitherEntity || entity instanceof WitherStormPartEntity)) {
                event.setCancellationResult(WitherStormMod.CONTROLLER.get().interactLivingEntity(event.getItemStack(),player,entity,event.getHand()));
                event.setCanceled(true);
                return;
            }
            if (player.level().isClientSide || !(event.getTarget() instanceof LivingEntity target)) {
                return;
            }
            ItemStack stack = event.getItemStack();
            if (stack.getItem() instanceof CarrierItem
                    && CarrierItem.tryCapture(stack, player, target, event.getHand()).consumesAction()) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onArcaneTesseractCapture(AttackEntityEvent event) {
            if (event.isCanceled()) {
                return;
            }
            WitherStormEntity storm;
            Entity target = event.getTarget();
            if (target instanceof WitherStormEntity direct) {
                storm = direct;
            } else if (target instanceof WitherStormPartEntity part) {
                storm = part.getResidentWitherStorm();
            } else {
                return;
            }
            if (storm == null) {
                return;
            }
            Player player = event.getEntity();
            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof EsotericTesseract tesseract)) {
                return;
            }
            if (player.level().isClientSide) {
                if (storm.getTrueOwner() == player) {
                    event.setCanceled(true);
                }
                return;
            }
            int before = EsotericTesseract.getServantsInTesseract(stack);
            tesseract.onLeftClickEntity(stack, player, storm);
            int after = EsotericTesseract.getServantsInTesseract(stack);
            if (after == before && storm.isAlive()) {
                return;
            }
            if (after == before) {
                storeStormInTesseract(stack, storm, before + 1);
            }
            event.setCanceled(true);
        }

        private static void storeStormInTesseract(ItemStack stack, WitherStormEntity storm, int startSlot) {
            ResourceLocation typeKey = ForgeRegistries.ENTITY_TYPES.getKey(storm.getType());
            if (typeKey == null) {
                typeKey = WitherStormEntities.WITHER_STORM.getId();
            }
            CompoundTag servantTag = new CompoundTag();
            servantTag.putString("ServantType", typeKey.toString());
            if (storm.isInvulnerable()) {
                servantTag.putBoolean("Invulnerable", true);
            }
            if (storm.isSilent()) {
                servantTag.putBoolean("Silent", true);
            }
            if (storm.isNoGravity()) {
                servantTag.putBoolean("NoGravity", true);
            }
            if (!storm.canUpdate()) {
                servantTag.putBoolean("CanUpdate", false);
            }
            if (!storm.getTags().isEmpty()) {
                ListTag tags = new ListTag();
                for (String tag : storm.getTags()) {
                    tags.add(StringTag.valueOf(tag));
                }
                servantTag.put("Tags", tags);
            }
            if (!storm.getPersistentData().isEmpty()) {
                servantTag.put("ForgeData", storm.getPersistentData().copy());
            }
            storm.addAdditionalSaveData(servantTag);
            if (storm.hasCustomName() && storm.getCustomName() != null) {
                servantTag.putString("CustomName", Component.Serializer.toJson(storm.getCustomName()));
            }
            if (EsotericTesseract.isLarge(storm)) {
                servantTag.putBoolean("Huge", true);
            } else if (EsotericTesseract.isMedium(storm)) {
                servantTag.putBoolean("Large", true);
            } else if (EsotericTesseract.isSmall(storm)) {
                servantTag.putBoolean("Big", true);
            }
            CompoundTag root = stack.getOrCreateTag();
            int index = Math.max(1, startSlot);
            while (root.contains("Servant_" + index)) {
                index++;
            }
            root.put("Servant_" + index, servantTag);
        }

        @SubscribeEvent
        public static void onShieldBlock(ShieldBlockEvent event) {
            if (WitherStormSkullEntity.isShieldPiercing(event.getEntity())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onChangeTarget(LivingChangeTargetEvent event) {
            LivingEntity newTarget = event.getNewTarget();
            LivingEntity attacker = event.getEntity();
            LivingEntity owner;
            if (newTarget instanceof WitherStormPartEntity part) {
                WitherStormEntity storm = part.getResidentWitherStorm();
                owner = storm == null ? null : storm.getTrueOwner();
            } else if (newTarget instanceof WitherStormEntity storm) {
                owner = storm.getTrueOwner();
            } else {
                return;
            }
            if (owner == null || attacker == null || attacker == owner) {
                return;
            }
            if (WitherStormAllies.isAllyOf(owner, attacker)) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
            Explosion explosion = event.getExplosion();
            Entity direct = explosion.getDirectSourceEntity();
            Entity source = direct != null ? direct : explosion.getExploder();
            if (!isStormSource(source)) {
                return;
            }
            if (!blockDestructionAllowed(source)) {
                event.getAffectedBlocks().clear();
            }
            LivingEntity owner = stormOwnerOf(source);
            event.getAffectedEntities().removeIf(entity -> entity == source
                    || isStormSource(entity)
                    || (owner != null && WitherStormAllies.isAllyOf(owner, entity)));
        }

        private static boolean blockDestructionAllowed(Entity source) {
            if(stormOwnerSource(source) instanceof CommandBlockWitherEntity c && !c.orders.enabled(4)) return false;
            if (!WitherStormConfig.blockDestructionAllowed()) {
                return false;
            }
            WitherStormEntity storm = stormOf(source);
            return storm == null || storm.isGriefing();
        }

        @Nullable
        private static Entity stormOwnerSource(Entity source){return source instanceof WitherStormSkullEntity skull?skull.getOwner():source;}

        @Nullable
        private static WitherStormEntity stormOf(@Nullable Entity source) {
            if (source instanceof WitherStormEntity storm) {
                return storm;
            }
            if (source instanceof WitherStormPartEntity part) {
                return part.getResidentWitherStorm();
            }
            if (source instanceof WitherStormSkullEntity skull) {
                return stormOf(skull.getOwner());
            }
            return null;
        }

        private static boolean isStormSource(@Nullable Entity entity) {
            return entity instanceof WitherStormEntity
                    || entity instanceof WitherStormPartEntity
                    || entity instanceof WitherStormSkullEntity
                    || entity instanceof CommandBlockWitherEntity;
        }

        @Nullable
        static LivingEntity stormOwnerOf(@Nullable Entity source) {
            if (source instanceof WitherStormPartEntity part) {
                return part.getStormOwner();
            }
            if (source instanceof WitherStormEntity storm) {
                return storm.getTrueOwner();
            }
            if (source instanceof CommandBlockWitherEntity commandBlockWither) {
                return commandBlockWither.getTrueOwner();
            }
            if (source instanceof WitherStormSkullEntity skull) {
                return stormOwnerOf(skull.getOwner());
            }
            return null;
        }
    }
}
