package com.fizik.ardalegacy.command;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.dominion.DominionManager;
import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import com.fizik.ardalegacy.race.RaceManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collection;

@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class ArdaCommands {
    private static final SuggestionProvider<CommandSourceStack> RACE_SUGGESTIONS =
            (context, builder) -> {
                for (Race race : Race.values()) {
                    builder.suggest(race.id());
                }
                return builder.buildFuture();
            };

    private ArdaCommands() {
    }

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("race")
                .executes(ArdaCommands::openScreen)
                .then(Commands.literal("choose")
                        .then(Commands.argument("race", StringArgumentType.word())
                                .suggests(RACE_SUGGESTIONS)
                                .executes(context -> choose(context, StringArgumentType.getString(context, "race")))))
                .then(Commands.literal("set")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("race", StringArgumentType.word())
                                        .suggests(RACE_SUGGESTIONS)
                                        .executes(ArdaCommands::set))))
                .then(Commands.literal("reset")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ArdaCommands::reset)))
                .then(Commands.literal("info")
                        .executes(context -> info(context, self(context)))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(context -> info(context,
                                        EntityArgument.getPlayer(context, "target"))))));

        dispatcher.register(Commands.literal("arda")
                .then(Commands.literal("info").executes(ArdaCommands::ardaInfo))
                .then(Commands.literal("release").executes(ArdaCommands::releaseServants)));
    }

    private static ServerPlayer self(CommandContext<CommandSourceStack> context) {
        return context.getSource().getPlayer();
    }

    private static int openScreen(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        if (player == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        RaceManager.openScreen(player);
        return 1;
    }

    private static int choose(CommandContext<CommandSourceStack> context, String raceId) {
        ServerPlayer player = self(context);
        if (player == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        if (!RaceManager.chooseRace(player, raceId)) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.race.cooldown"));
            return 0;
        }
        context.getSource().sendSuccess(
                () -> Component.translatable("command.ardalegacy.race.chosen", raceId), false);
        return 1;
    }

    private static int set(CommandContext<CommandSourceStack> context) {
        Collection<ServerPlayer> targets;
        try {
            targets = EntityArgument.getPlayers(context, "targets");
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        Race race = Race.byId(StringArgumentType.getString(context, "race"));
        if (race == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.race.invalid"));
            return 0;
        }
        for (ServerPlayer target : targets) {
            RaceManager.setRace(target, race, true);
        }
        context.getSource().sendSuccess(
                () -> Component.translatable("command.ardalegacy.race.set", targets.size(), race.id()), true);
        return targets.size();
    }

    private static int reset(CommandContext<CommandSourceStack> context) {
        Collection<ServerPlayer> targets;
        try {
            targets = EntityArgument.getPlayers(context, "targets");
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        for (ServerPlayer target : targets) {
            RaceManager.resetRace(target);
        }
        context.getSource().sendSuccess(
                () -> Component.translatable("command.ardalegacy.race.reset", targets.size()), true);
        return targets.size();
    }

    private static int info(CommandContext<CommandSourceStack> context, ServerPlayer target) {
        if (target == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        RaceData data = RaceCapability.get(target);
        if (data == null || !data.hasRace()) {
            context.getSource().sendSuccess(
                    () -> Component.translatable("command.ardalegacy.race.none", target.getDisplayName()), false);
            return 0;
        }
        context.getSource().sendSuccess(() -> Component.translatable(
                "command.ardalegacy.race.info",
                target.getDisplayName(),
                data.getRace().id(),
                data.isChosen(),
                data.isRingActive(),
                String.valueOf(data.getRingMode())), false);
        return 1;
    }

    private static int releaseServants(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        if (player == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        DominionManager.releaseAll(player);
        context.getSource().sendSuccess(
                () -> Component.translatable("command.ardalegacy.domination.released"), false);
        return 1;
    }

    private static int ardaInfo(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        if (player == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        RaceData data = RaceCapability.get(player);
        String race = data == null || data.getRace() == null ? "none" : data.getRace().id();
        boolean ring = data != null && data.isRingActive();
        long remaining = data == null ? 0
                : Math.max(0, data.getRaceAbilityReadyAt() - player.serverLevel().getGameTime());
        context.getSource().sendSuccess(
                () -> Component.translatable("command.ardalegacy.arda.info", race, ring, remaining), false);
        return 1;
    }
}
