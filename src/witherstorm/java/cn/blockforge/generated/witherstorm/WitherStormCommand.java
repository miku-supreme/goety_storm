package cn.blockforge.generated.witherstorm;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = WitherStormMod.MOD_ID)
public final class WitherStormCommand {

    private static final double SEARCH_RADIUS = 128.0D;

    private WitherStormCommand() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("goety_storm")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("witherstorm")
                        .then(Commands.literal("split").executes(c->transition(c,true,false)))
                        .then(Commands.literal("preview").then(Commands.literal("split").executes(c->transition(c,true,true))))
                        .then(Commands.literal("info")
                                .executes(WitherStormCommand::stormInfo))
                        .then(Commands.literal("add")
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                        .executes(context -> stormGrow(context, true))))
                        .then(Commands.literal("set")
                                .then(Commands.argument("size", IntegerArgumentType.integer(0))
                                        .executes(context -> stormGrow(context, false))))
                        .then(Commands.literal("clean")
                                .executes(context -> stormClean(context, false))
                                .then(Commands.literal("split")
                                        .executes(context -> stormClean(context, true)))))
                .then(Commands.literal("commandblockwither")
                        .then(Commands.literal("evolve").executes(c->transition(c,false,false)))
                        .then(Commands.literal("info")
                                .executes(WitherStormCommand::commandBlockWitherInfo))
                        .then(Commands.literal("add")
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                        .executes(context -> commandBlockWitherGrow(context, true))))
                        .then(Commands.literal("set")
                                .then(Commands.argument("size", IntegerArgumentType.integer(0))
                                        .executes(context -> commandBlockWitherGrow(context, false))))));
    }

    private static int transition(CommandContext<CommandSourceStack> context,boolean split,boolean preview) {
        CommandSourceStack src=context.getSource();
        Vec3 p=src.getPosition();
        var entity=src.getLevel().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,searchArea(src),
                e->e.isAlive() && e.distanceToSqr(p)<=SEARCH_RADIUS*SEARCH_RADIUS && (split?
                    e instanceof WitherStormEntity storm && !storm.doesntContainACommandBlock():e instanceof CommandBlockWitherEntity))
                .stream().min(java.util.Comparator.comparingDouble(e->e.distanceToSqr(p))).orElse(null);
        if(entity==null) {src.sendFailure(message(split?"no_intact":"no_early",(int)SEARCH_RADIUS));return 0;}
        if(preview) StormHorizon.transition(entity,entity,split,true);
        else if(!(split?((WitherStormEntity)entity).spawnFission():((CommandBlockWitherEntity)entity).evolveIntoStorm())) {
            src.sendFailure(message("spawn_failed"));return 0;
        }
        src.sendSuccess(()->message(preview?"preview":"triggered",message(split?"split":"evolve")),!preview);
        return 1;
    }

    private static int stormGrow(CommandContext<CommandSourceStack> context, boolean add) {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        List<WitherStormEntity> storms = level.getEntitiesOfClass(WitherStormEntity.class, searchArea(source),
                storm -> storm.isAlive() && !storm.doesntContainACommandBlock());
        if (storms.isEmpty()) {
            source.sendFailure(message("no_storm_growth", (int) SEARCH_RADIUS));
            return 0;
        }
        int value = add
                ? IntegerArgumentType.getInteger(context, "amount")
                : IntegerArgumentType.getInteger(context, "size");
        for (WitherStormEntity storm : storms) {
            int before = storm.getSize();
            int target = add ? sumClamped(before, value) : value;
            storm.grow(target);
            settleHealth(storm, before, storm.getSize());
        }
        source.sendSuccess(() -> message(add ? "storm_add" : "storm_set", storms.size(), value), true);
        return storms.size();
    }

    private static int stormInfo(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        List<WitherStormEntity> storms =
                source.getLevel().getEntitiesOfClass(WitherStormEntity.class, searchArea(source));
        if (storms.isEmpty()) {
            source.sendFailure(message("no_storm", (int) SEARCH_RADIUS));
            return 0;
        }
        for (WitherStormEntity storm : storms) {
            Component line = message("storm_info", storm.getStringUUID(), storm.getSize(), phaseName(storm.getPhase()),
                    Math.round(storm.getHealth()), Math.round(storm.getMaxHealth()),
                    message(storm.doesntContainACommandBlock() ? "detached" : "intact"));
            source.sendSuccess(() -> line, false);
        }
        return storms.size();
    }

    private static Component message(String key, Object... args) {
        return Component.translatable("commands.goety_storm." + key, args);
    }

    private static Component phaseName(int phase) {
        return message(switch (phase) {
            case 1 -> "devourer";
            case 2 -> "thunderstorm";
            default -> "destroyer";
        });
    }

    private static int stormClean(CommandContext<CommandSourceStack> context, boolean includeFissions) {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        AABB area = searchArea(source);

        int parts = 0;
        for (WitherStormPartEntity part : level.getEntitiesOfClass(WitherStormPartEntity.class, area)) {
            WitherStormEntity resident = part.getResidentWitherStorm();
            if (resident == null || !resident.isAlive()) {
                part.discard();
                parts++;
            }
        }

        int storms = 0;
        for (WitherStormEntity storm : level.getEntitiesOfClass(WitherStormEntity.class, area)) {
            boolean dead = storm.isDeadOrDying() || storm.getHealth() <= 0.0F;
            if (dead || (includeFissions && storm.doesntContainACommandBlock())) {
                storm.discard();
                storms++;
            }
        }

        int cleanedParts = parts;
        int cleanedStorms = storms;
        if (cleanedParts == 0 && cleanedStorms == 0) {
            source.sendSuccess(() -> message("clean_none", (int) SEARCH_RADIUS), false);
            return 0;
        }
        source.sendSuccess(() -> message("clean", cleanedStorms, cleanedParts), true);
        return cleanedStorms + cleanedParts;
    }

    private static int commandBlockWitherGrow(CommandContext<CommandSourceStack> context, boolean add) {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        List<CommandBlockWitherEntity> withers =
                level.getEntitiesOfClass(CommandBlockWitherEntity.class, searchArea(source));
        if (withers.isEmpty()) {
            source.sendFailure(message("no_early_growth", (int) SEARCH_RADIUS));
            return 0;
        }
        int value = add
                ? IntegerArgumentType.getInteger(context, "amount")
                : IntegerArgumentType.getInteger(context, "size");
        int changed = 0;
        for (CommandBlockWitherEntity wither : withers) {
            int before = wither.getSize();
            int target = add ? sumClamped(before, value) : value;
            wither.grow(target);
            settleHealth(wither, before, wither.getSize());
            changed++;
        }
        int count = changed;
        source.sendSuccess(() -> message(add ? "early_add" : "early_set", count, value), true);
        return count;
    }

    private static int commandBlockWitherInfo(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        List<CommandBlockWitherEntity> withers =
                source.getLevel().getEntitiesOfClass(CommandBlockWitherEntity.class, searchArea(source));
        if (withers.isEmpty()) {
            source.sendFailure(message("no_early", (int) SEARCH_RADIUS));
            return 0;
        }
        for (CommandBlockWitherEntity wither : withers) {
            Component line = message("early_info", wither.getStringUUID(), wither.getSize(), wither.getFormStage(),
                    Math.round(wither.getHealth()), Math.round(wither.getMaxHealth()));
            source.sendSuccess(() -> line, false);
        }
        return withers.size();
    }

    private static AABB searchArea(CommandSourceStack source) {
        Vec3 pos = source.getPosition();
        return new AABB(pos, pos).inflate(SEARCH_RADIUS);
    }

    private static int sumClamped(int current, int amount) {
        long sum = (long) current + amount;
        return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, sum));
    }

    private static void settleHealth(net.minecraft.world.entity.LivingEntity entity, int before, int after) {
        if (after > before) {
            entity.heal(after - before);
        } else if (entity.getHealth() > entity.getMaxHealth()) {
            entity.setHealth(entity.getMaxHealth());
        }
    }
}
