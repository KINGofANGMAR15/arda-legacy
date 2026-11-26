package com.fizik.ardalegacy.command;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.kingdom.Kingdom;
import com.fizik.ardalegacy.kingdom.KingdomData;
import com.fizik.ardalegacy.kingdom.KingdomManager;
import com.fizik.ardalegacy.kingdom.KingdomRank;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class KingdomCommands {
    private static final SuggestionProvider<CommandSourceStack> KINGDOM_SUGGESTIONS =
            (context, builder) -> {
                for (Kingdom kingdom : Kingdom.joinable()) {
                    builder.suggest(kingdom.id());
                }
                return builder.buildFuture();
            };
    private static final SuggestionProvider<CommandSourceStack> RANK_SUGGESTIONS =
            (context, builder) -> {
                for (KingdomRank rank : KingdomRank.values()) {
                    builder.suggest(rank.id());
                }
                return builder.buildFuture();
            };

    private KingdomCommands() {
    }

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("kingdom")
                .executes(KingdomCommands::open)
                .then(Commands.literal("join")
                        .then(Commands.argument("kingdom", StringArgumentType.word())
                                .suggests(KINGDOM_SUGGESTIONS)
                                .executes(context -> join(context,
                                        StringArgumentType.getString(context, "kingdom")))))
                .then(Commands.literal("leave").executes(KingdomCommands::leave))
                .then(Commands.literal("accept").executes(KingdomCommands::accept))
                .then(Commands.literal("invite")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(KingdomCommands::invite)))
                .then(Commands.literal("kick")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(KingdomCommands::kick)))
                .then(Commands.literal("promote")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(KingdomCommands::promote)))
                .then(Commands.literal("war")
                        .then(Commands.literal("declare")
                                .then(Commands.argument("kingdom", StringArgumentType.word())
                                        .suggests(KINGDOM_SUGGESTIONS)
                                        .executes(context -> war(context, true))))
                        .then(Commands.literal("peace")
                                .then(Commands.argument("kingdom", StringArgumentType.word())
                                        .suggests(KINGDOM_SUGGESTIONS)
                                        .executes(context -> war(context, false)))))
                .then(Commands.literal("sethome").executes(KingdomCommands::setHome))
                .then(Commands.literal("home").executes(KingdomCommands::home))
                .then(Commands.literal("capital").executes(KingdomCommands::capital))
                .then(Commands.literal("siege")
                        .then(Commands.literal("start")
                                .then(Commands.argument("kingdom", StringArgumentType.word())
                                        .suggests(KINGDOM_SUGGESTIONS)
                                        .executes(KingdomCommands::siegeStart))))
                .then(Commands.literal("info").executes(KingdomCommands::info))
                .then(Commands.literal("who").executes(KingdomCommands::who))
                .then(Commands.literal("chat")
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(KingdomCommands::chat)))
                .then(Commands.literal("admin")
                        .requires(source -> source.hasPermission(3))
                        .then(Commands.literal("set")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("kingdom", StringArgumentType.word())
                                                .suggests(KINGDOM_SUGGESTIONS)
                                                .executes(context -> adminSet(context, null))
                                                .then(Commands.argument("rank",
                                                                StringArgumentType.word())
                                                        .suggests(RANK_SUGGESTIONS)
                                                        .executes(context -> adminSet(context,
                                                                StringArgumentType.getString(
                                                                        context, "rank")))))))
                        .then(Commands.literal("king")
                                .then(Commands.argument("kingdom", StringArgumentType.word())
                                        .suggests(KINGDOM_SUGGESTIONS)
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .executes(KingdomCommands::adminKing))))
                        .then(Commands.literal("unking")
                                .then(Commands.argument("kingdom", StringArgumentType.word())
                                        .suggests(KINGDOM_SUGGESTIONS)
                                        .executes(KingdomCommands::adminUnking)))
                        .then(Commands.literal("info")
                                .then(Commands.argument("kingdom", StringArgumentType.word())
                                        .suggests(KINGDOM_SUGGESTIONS)
                                        .executes(KingdomCommands::adminInfo)))));

        dispatcher.register(Commands.literal("k")
                .then(Commands.argument("message", StringArgumentType.greedyString())
                        .executes(KingdomCommands::chat)));
    }

    private static ServerPlayer self(CommandContext<CommandSourceStack> context) {
        return context.getSource().getPlayer();
    }

    private static int open(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        if (player == null) {
            return playerOnly(context);
        }
        KingdomManager.openScreen(player);
        return 1;
    }

    private static int join(CommandContext<CommandSourceStack> context, String id) {
        ServerPlayer player = self(context);
        if (player == null) {
            return playerOnly(context);
        }
        Kingdom kingdom = Kingdom.byId(id);
        if (kingdom == null) {
            context.getSource().sendFailure(Component.translatable(
                    "command.ardalegacy.kingdom.invalid"));
            return 0;
        }
        return KingdomManager.join(player, kingdom) ? 1 : 0;
    }

    private static int leave(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        return player != null && KingdomManager.leave(player) ? 1 : 0;
    }

    private static int accept(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        return player != null && KingdomManager.accept(player) ? 1 : 0;
    }

    private static int invite(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        if (player == null) {
            return playerOnly(context);
        }
        try {
            ServerPlayer target = EntityArgument.getPlayer(context, "player");
            return KingdomManager.invite(player, target) ? 1 : 0;
        } catch (CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable(
                    "command.ardalegacy.kingdom.target_offline"));
            return 0;
        }
    }

    private static int kick(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        if (player == null) {
            return playerOnly(context);
        }
        try {
            ServerPlayer target = EntityArgument.getPlayer(context, "player");
            return KingdomManager.kick(player, target) ? 1 : 0;
        } catch (CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable(
                    "command.ardalegacy.kingdom.target_offline"));
            return 0;
        }
    }

    private static int promote(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        if (player == null) {
            return playerOnly(context);
        }
        try {
            ServerPlayer target = EntityArgument.getPlayer(context, "player");
            return KingdomManager.promote(player, target) ? 1 : 0;
        } catch (CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable(
                    "command.ardalegacy.kingdom.target_offline"));
            return 0;
        }
    }

    private static int war(CommandContext<CommandSourceStack> context, boolean declare) {
        ServerPlayer player = self(context);
        if (player == null) {
            return playerOnly(context);
        }
        Kingdom kingdom = Kingdom.byId(StringArgumentType.getString(context, "kingdom"));
        if (kingdom == null) {
            context.getSource().sendFailure(Component.translatable(
                    "command.ardalegacy.kingdom.invalid"));
            return 0;
        }
        boolean result = declare
                ? KingdomManager.declareWar(player, kingdom)
                : KingdomManager.makePeace(player, kingdom);
        return result ? 1 : 0;
    }

    private static int capital(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        return KingdomManager.teleportCapital(player) ? 1 : 0;
    }

    private static int siegeStart(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Kingdom target = Kingdom.byId(StringArgumentType.getString(context, "kingdom"));
        return KingdomManager.startSiege(player, target) ? 1 : 0;
    }

    private static int setHome(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        return player != null && KingdomManager.setHome(player) ? 1 : 0;
    }

    private static int home(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        return player != null && KingdomManager.teleportHome(player) ? 1 : 0;
    }

    private static int info(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        if (player == null) {
            return playerOnly(context);
        }
        KingdomData data = KingdomData.get(player.server);
        Kingdom kingdom = data.kingdom(player.getUUID());
        if (kingdom == null) {
            context.getSource().sendSuccess(
                    () -> Component.translatable("command.ardalegacy.kingdom.not_member"), false);
            return 0;
        }
        showInfo(context.getSource(), player.server, data, kingdom);
        return 1;
    }

    private static int who(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        if (player == null) {
            return playerOnly(context);
        }
        KingdomData data = KingdomData.get(player.server);
        Kingdom kingdom = data.kingdom(player.getUUID());
        if (kingdom == null) {
            context.getSource().sendSuccess(
                    () -> Component.translatable("command.ardalegacy.kingdom.not_member"), false);
            return 0;
        }
        List<UUID> members = data.membersOf(kingdom);
        StringBuilder names = new StringBuilder();
        for (UUID uuid : members) {
            ServerPlayer online = player.server.getPlayerList().getPlayer(uuid);
            if (names.length() > 0) {
                names.append(", ");
            }
            names.append(online == null ? uuid.toString().substring(0, 8)
                    : online.getGameProfile().getName());
        }
        String list = names.length() == 0 ? "-" : names.toString();
        context.getSource().sendSuccess(() -> Component.translatable(
                "command.ardalegacy.kingdom.who", Component.translatable(kingdom.translationKey()),
                members.size(), list), false);
        return 1;
    }

    private static int chat(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        if (player == null) {
            return playerOnly(context);
        }
        KingdomData data = KingdomData.get(player.server);
        Kingdom kingdom = data.kingdom(player.getUUID());
        if (kingdom == null) {
            context.getSource().sendSuccess(
                    () -> Component.translatable("command.ardalegacy.kingdom.not_member"), false);
            return 0;
        }
        String text = StringArgumentType.getString(context, "message");
        Component message = Component.translatable("chat.ardalegacy.kingdom",
                Component.translatable(kingdom.translationKey()), player.getDisplayName(),
                Component.literal(text));
        for (UUID uuid : data.membersOf(kingdom)) {
            ServerPlayer online = player.server.getPlayerList().getPlayer(uuid);
            if (online != null) {
                online.displayClientMessage(message, false);
            }
        }
        return 1;
    }

    private static int adminSet(CommandContext<CommandSourceStack> context, String rankId) {
        ServerPlayer target;
        try {
            target = EntityArgument.getPlayer(context, "target");
        } catch (CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable(
                    "command.ardalegacy.kingdom.target_offline"));
            return 0;
        }
        Kingdom kingdom = Kingdom.byId(StringArgumentType.getString(context, "kingdom"));
        if (kingdom == null) {
            context.getSource().sendFailure(Component.translatable(
                    "command.ardalegacy.kingdom.invalid"));
            return 0;
        }
        KingdomRank rank = rankId == null ? KingdomRank.MEMBER : KingdomRank.byId(rankId);
        if (rank == null) {
            context.getSource().sendFailure(Component.translatable(
                    "command.ardalegacy.kingdom.invalid_rank"));
            return 0;
        }
        boolean result = rank == KingdomRank.KING
                ? KingdomManager.setKing(target, kingdom)
                : KingdomManager.setMembership(target, kingdom, rank);
        if (result) {
            context.getSource().sendSuccess(() -> Component.translatable(
                    "command.ardalegacy.kingdom.admin_set", target.getDisplayName(),
                    Component.translatable(kingdom.translationKey()),
                    Component.translatable(rank.translationKey())), true);
        }
        return result ? 1 : 0;
    }

    private static int adminKing(CommandContext<CommandSourceStack> context) {
        ServerPlayer target;
        try {
            target = EntityArgument.getPlayer(context, "target");
        } catch (CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable(
                    "command.ardalegacy.kingdom.target_offline"));
            return 0;
        }
        Kingdom kingdom = Kingdom.byId(StringArgumentType.getString(context, "kingdom"));
        if (kingdom == null || !KingdomManager.setKing(target, kingdom)) {
            context.getSource().sendFailure(Component.translatable(
                    "command.ardalegacy.kingdom.invalid"));
            return 0;
        }
        context.getSource().sendSuccess(() -> Component.translatable(
                "command.ardalegacy.kingdom.admin_king", target.getDisplayName(),
                Component.translatable(kingdom.translationKey())), true);
        return 1;
    }

    private static int adminUnking(CommandContext<CommandSourceStack> context) {
        Kingdom kingdom = Kingdom.byId(StringArgumentType.getString(context, "kingdom"));
        boolean result = kingdom != null
                && KingdomManager.clearKing(context.getSource().getServer(), kingdom);
        if (!result) {
            context.getSource().sendFailure(Component.translatable(
                    "command.ardalegacy.kingdom.no_king"));
            return 0;
        }
        context.getSource().sendSuccess(() -> Component.translatable(
                "command.ardalegacy.kingdom.admin_unking",
                Component.translatable(kingdom.translationKey())), true);
        return 1;
    }

    private static int adminInfo(CommandContext<CommandSourceStack> context) {
        Kingdom kingdom = Kingdom.byId(StringArgumentType.getString(context, "kingdom"));
        if (kingdom == null) {
            context.getSource().sendFailure(Component.translatable(
                    "command.ardalegacy.kingdom.invalid"));
            return 0;
        }
        showInfo(context.getSource(), context.getSource().getServer(),
                KingdomData.get(context.getSource().getServer()), kingdom);
        return 1;
    }

    private static void showInfo(CommandSourceStack source, MinecraftServer server,
                                 KingdomData data, Kingdom kingdom) {
        UUID king = data.king(kingdom);
        String kingName = "-";
        if (king != null) {
            ServerPlayer online = server.getPlayerList().getPlayer(king);
            kingName = online == null ? king.toString().substring(0, 8)
                    : online.getGameProfile().getName();
        }
        StringBuilder wars = new StringBuilder();
        for (Kingdom enemy : data.warsOf(kingdom)) {
            if (wars.length() > 0) {
                wars.append(", ");
            }
            wars.append(Component.translatable(enemy.translationKey()).getString());
        }
        String warList = wars.length() == 0 ? "-" : wars.toString();
        String kingFinal = kingName;
        source.sendSuccess(() -> Component.translatable(
                "command.ardalegacy.kingdom.info",
                Component.translatable(kingdom.translationKey()),
                data.count(kingdom), kingFinal, warList), false);
    }

    private static int playerOnly(CommandContext<CommandSourceStack> context) {
        context.getSource().sendFailure(
                Component.translatable("command.ardalegacy.player_only"));
        return 0;
    }
}
