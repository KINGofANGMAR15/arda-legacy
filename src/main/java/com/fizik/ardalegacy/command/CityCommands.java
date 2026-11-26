package com.fizik.ardalegacy.command;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.city.Capital;
import com.fizik.ardalegacy.city.CityData;
import com.fizik.ardalegacy.city.CityManager;
import com.fizik.ardalegacy.kingdom.Kingdom;
import com.fizik.ardalegacy.kingdom.KingdomData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class CityCommands {
    private static final SuggestionProvider<CommandSourceStack> CAPITALS =
            (context, builder) -> {
                for (Capital capital : Capital.all()) {
                    builder.suggest(capital.kingdom().id());
                }
                return builder.buildFuture();
            };

    private CityCommands() {
    }

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("city")
                .then(Commands.literal("list").executes(CityCommands::list))
                .then(Commands.literal("here").executes(CityCommands::here))
                .then(Commands.literal("build")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> build(context, null))
                        .then(Commands.argument("kingdom", StringArgumentType.word())
                                .suggests(CAPITALS)
                                .executes(context -> build(context,
                                        StringArgumentType.getString(context, "kingdom")))))
                .then(Commands.literal("tp")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("kingdom", StringArgumentType.word())
                                .suggests(CAPITALS)
                                .executes(CityCommands::teleport))));
    }

    private static int list(CommandContext<CommandSourceStack> context) {
        for (Capital capital : Capital.all()) {
            CityData.CityRecord record = CityData.get(context.getSource().getServer())
                    .record(capital.kingdom());
            boolean built = record != null && record.built();
            context.getSource().sendSuccess(() -> Component.translatable("command.ardalegacy.city.line",
                    Component.translatable(capital.kingdom().translationKey()),
                    capital.x(), capital.z(), Component.translatable(built
                            ? "command.ardalegacy.city.status_built"
                            : "command.ardalegacy.city.status_unbuilt")), false);
        }
        return 1;
    }

    private static int here(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        BlockPos pos = player.blockPosition();
        Capital capital = CityManager.capitalAt(pos);
        if (capital == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.city.none"));
            return 0;
        }
        Kingdom owner = KingdomData.get(player.server).owner(capital.kingdom());
        context.getSource().sendSuccess(() -> Component.translatable("command.ardalegacy.city.here",
                Component.translatable(capital.kingdom().translationKey()),
                owner == null ? "-" : Component.translatable(owner.translationKey())), false);
        return 1;
    }

    private static int build(CommandContext<CommandSourceStack> context, String kingdomId)
            throws CommandSyntaxException {
        if (kingdomId == null) {
            int count = CityManager.buildAll(context.getSource().getServer(), true);
            context.getSource().sendSuccess(() -> Component.translatable(
                    "command.ardalegacy.city.built_all", count), true);
            return count;
        }
        Kingdom kingdom = Kingdom.byId(kingdomId);
        Capital capital = kingdom == null ? null : Capital.of(kingdom);
        if (capital == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.city.invalid"));
            return 0;
        }
        CityManager.build(context.getSource().getServer(), capital, true);
        context.getSource().sendSuccess(() -> Component.translatable(
                "command.ardalegacy.city.built", Component.translatable(kingdom.translationKey())), true);
        return 1;
    }

    private static int teleport(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Kingdom kingdom = Kingdom.byId(StringArgumentType.getString(context, "kingdom"));
        Capital capital = kingdom == null ? null : Capital.of(kingdom);
        if (capital == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.city.invalid"));
            return 0;
        }
        BlockPos pos = CityManager.arrival(player.server, capital);
        player.teleportTo(player.serverLevel(), pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 180.0F, 0.0F);
        return 1;
    }

}
