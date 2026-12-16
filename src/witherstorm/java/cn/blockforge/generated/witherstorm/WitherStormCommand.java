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
                        .then(Commands.literal("preview").then(Commands.literal("evolve").executes(c->transition(c,false,true))))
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
        if(entity==null) {src.sendFailure(Component.literal(split?"128 格内没有完整凋灵风暴。":"128 格内没有命令方块凋灵。"));return 0;}
        if(preview) StormHorizon.transition(entity,entity,split,true);
        else if(!(split?((WitherStormEntity)entity).spawnFission():((CommandBlockWitherEntity)entity).evolveIntoStorm())) {
            src.sendFailure(Component.literal("新实体未能加入世界。"));return 0;
        }
        src.sendSuccess(()->Component.literal((preview?"仅预览：":"已触发：")+(split?"凋灵风暴分裂":"命令方块凋灵进化")),!preview);
        return 1;
    }

    private static int stormGrow(CommandContext<CommandSourceStack> context, boolean add) {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        List<WitherStormEntity> storms = level.getEntitiesOfClass(WitherStormEntity.class, searchArea(source),
                storm -> storm.isAlive() && !storm.doesntContainACommandBlock());
        if (storms.isEmpty()) {
            source.sendFailure(Component.literal("128 格内没有可以成长的完整凋灵风暴。"));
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
        String verb = add ? "提高 " + value : "设为 " + value;
        source.sendSuccess(() -> Component.literal("已把 " + storms.size() + " 头凋灵风暴的成长" + verb + "。"), true);
        return storms.size();
    }

    private static int stormInfo(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        List<WitherStormEntity> storms =
                source.getLevel().getEntitiesOfClass(WitherStormEntity.class, searchArea(source));
        if (storms.isEmpty()) {
            source.sendFailure(Component.literal("128 格内没有凋灵风暴。"));
            return 0;
        }
        for (WitherStormEntity storm : storms) {
            String line = "凋灵风暴（" + storm.getStringUUID() + "）：成长 " + storm.getSize()
                    + "，阶段 " + phaseName(storm.getPhase())
                    + "，生命 " + Math.round(storm.getHealth()) + "/" + Math.round(storm.getMaxHealth())
                    + "，命令方块核心 " + (storm.doesntContainACommandBlock() ? "已剥离" : "完好");
            source.sendSuccess(() -> Component.literal(line), false);
        }
        return storms.size();
    }

    private static String phaseName(int phase) {
        return switch (phase) {
            case 1 -> "Devourer（吞噬者）";
            case 2 -> "ThunderStorm（雷暴）";
            default -> "Destroyer（毁灭者）";
        };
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
            source.sendSuccess(() -> Component.literal("128 格内没有需要清理的凋灵风暴残留。"), false);
            return 0;
        }
        source.sendSuccess(() -> Component.literal("已清理 " + cleanedStorms + " 个风暴本体、"
                + cleanedParts + " 个孤儿部件。"), true);
        return cleanedStorms + cleanedParts;
    }

    private static int commandBlockWitherGrow(CommandContext<CommandSourceStack> context, boolean add) {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        List<CommandBlockWitherEntity> withers =
                level.getEntitiesOfClass(CommandBlockWitherEntity.class, searchArea(source));
        if (withers.isEmpty()) {
            source.sendFailure(Component.literal("128 格内没有可以成长的命令方块凋灵。"));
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
        String verb = add ? "提高 " + value : "设为 " + value;
        int count = changed;
        source.sendSuccess(() -> Component.literal("已把 " + count + " 只命令方块凋灵的成长" + verb + "。"), true);
        return count;
    }

    private static int commandBlockWitherInfo(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        List<CommandBlockWitherEntity> withers =
                source.getLevel().getEntitiesOfClass(CommandBlockWitherEntity.class, searchArea(source));
        if (withers.isEmpty()) {
            source.sendFailure(Component.literal("128 格内没有命令方块凋灵。"));
            return 0;
        }
        for (CommandBlockWitherEntity wither : withers) {
            String line = "命令方块凋灵（" + wither.getStringUUID() + "）：成长 " + wither.getSize()
                    + "，形态档位 " + wither.getFormStage() + "/7"
                    + "，生命 " + Math.round(wither.getHealth()) + "/" + Math.round(wither.getMaxHealth());
            source.sendSuccess(() -> Component.literal(line), false);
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
