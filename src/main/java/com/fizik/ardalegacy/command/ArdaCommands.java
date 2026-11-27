package com.fizik.ardalegacy.command;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.dominion.DominionEvents;
import com.fizik.ardalegacy.dominion.DominionManager;
import com.fizik.ardalegacy.item.ArdaItems;
import com.fizik.ardalegacy.race.AppearanceManager;
import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.race.RaceAbilities;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import com.fizik.ardalegacy.race.RaceManager;
import com.fizik.ardalegacy.race.RingManager;
import com.fizik.ardalegacy.ring.ArdaRing;
import com.fizik.ardalegacy.ring.RingEquipment;
import com.fizik.ardalegacy.role.SpecialRole;
import com.fizik.ardalegacy.role.SpecialRoleData;
import com.fizik.ardalegacy.role.SpecialRoleManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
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
    private static final SuggestionProvider<CommandSourceStack> ROLE_SUGGESTIONS =
            (context, builder) -> {
                for (SpecialRole role : SpecialRole.values()) {
                    builder.suggest(role.id());
                }
                return builder.buildFuture();
            };
    private static final SuggestionProvider<CommandSourceStack> RING_SUGGESTIONS =
            (context, builder) -> {
                for (ArdaRing ring : ArdaRing.values()) {
                    builder.suggest(ring.id());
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
                .then(Commands.literal("release").executes(ArdaCommands::releaseServants))
                .then(Commands.literal("role")
                        .then(Commands.literal("set")
                                .requires(source -> source.hasPermission(3))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .then(Commands.argument("role", StringArgumentType.word())
                                                .suggests(ROLE_SUGGESTIONS)
                                                .executes(ArdaCommands::setRole))))
                        .then(Commands.literal("witchking")
                                .requires(source -> source.hasPermission(3))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ArdaCommands::setWitchKing)))
                        .then(Commands.literal("clear")
                                .requires(source -> source.hasPermission(3))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ArdaCommands::clearRole)))
                        .then(Commands.literal("list")
                                .requires(source -> source.hasPermission(2))
                                .executes(ArdaCommands::listRoles)))
                .then(Commands.literal("ring")
                        .then(Commands.literal("ofpower")
                                .requires(source -> source.hasPermission(3))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .then(Commands.argument("ring", StringArgumentType.word())
                                                .suggests(RING_SUGGESTIONS)
                                                .executes(ArdaCommands::giveOfPower))))
                        .then(Commands.literal("give")
                                .requires(source -> source.hasPermission(3))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ArdaCommands::giveRing)))
                        .then(Commands.literal("restore")
                                .requires(source -> source.hasPermission(3))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ArdaCommands::restoreRing)))
                        .then(Commands.literal("cleanse")
                                .requires(source -> source.hasPermission(3))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ArdaCommands::cleanseRing)))
                        .then(Commands.literal("unbind")
                                .requires(source -> source.hasPermission(3))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ArdaCommands::unbindRing)))
                        .then(Commands.literal("call").executes(ArdaCommands::callNazgul))
                        .then(Commands.literal("terror").executes(ArdaCommands::ringTerror))
                        .then(Commands.literal("hide").executes(ArdaCommands::ringHide)))
                .then(Commands.literal("form")
                        .then(Commands.literal("fair").executes(ArdaCommands::toggleFairForm))
                        .then(Commands.literal("spirit").executes(ArdaCommands::toggleSpiritForm)))
                .then(Commands.literal("selftest")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ArdaCommands::selftest))));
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

    private static int setRole(CommandContext<CommandSourceStack> context) {
        Collection<ServerPlayer> targets;
        try {
            targets = EntityArgument.getPlayers(context, "targets");
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        SpecialRole role = SpecialRole.byId(StringArgumentType.getString(context, "role"));
        if (role == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.role.invalid"));
            return 0;
        }
        Component roleName = Component.translatable(role.translationKey());
        int assigned = 0;
        for (ServerPlayer target : targets) {
            SpecialRoleManager.AssignmentResult result = SpecialRoleManager.assign(target, role);
            switch (result) {
                case OK -> {
                    assigned++;
                    target.displayClientMessage(Component.translatable(
                            "command.ardalegacy.role.granted", roleName), false);
                }
                case SAME_ROLE -> context.getSource().sendSuccess(
                        () -> Component.translatable("command.ardalegacy.role.same",
                                target.getDisplayName(), roleName), false);
                case FULL -> context.getSource().sendFailure(Component.translatable(
                        "command.ardalegacy.role.full", roleName,
                        SpecialRoleManager.count(target, role), role.limit()));
                case NO_RACE -> context.getSource().sendFailure(Component.translatable(
                        "command.ardalegacy.role.no_race", target.getDisplayName(), roleName));
                case INCOMPATIBLE_RACE -> context.getSource().sendFailure(Component.translatable(
                        "command.ardalegacy.role.incompatible", target.getDisplayName(), roleName));
            }
        }
        if (assigned == 0) {
            return 0;
        }
        int total = assigned;
        context.getSource().sendSuccess(
                () -> Component.translatable("command.ardalegacy.role.set", roleName, total), true);
        return total;
    }

    private static int clearRole(CommandContext<CommandSourceStack> context) {
        Collection<ServerPlayer> targets;
        try {
            targets = EntityArgument.getPlayers(context, "targets");
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        int cleared = 0;
        for (ServerPlayer target : targets) {
            if (SpecialRoleManager.clear(target)) {
                cleared++;
            }
            target.displayClientMessage(Component.translatable(
                    "command.ardalegacy.role.revoked"), false);
        }
        int total = cleared;
        context.getSource().sendSuccess(
                () -> Component.translatable("command.ardalegacy.role.cleared", total), true);
        return cleared;
    }

    private static int listRoles(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(
                () -> Component.translatable("command.ardalegacy.role.list.header"), false);
        for (SpecialRole role : SpecialRole.values()) {
            int used = SpecialRoleData.get(context.getSource().getServer()).count(role);
            context.getSource().sendSuccess(() -> Component.translatable(
                    "command.ardalegacy.role.list.line",
                    Component.translatable(role.translationKey()), used, role.limit()), false);
        }
        return 1;
    }

    private static int setWitchKing(CommandContext<CommandSourceStack> context) {
        Collection<ServerPlayer> targets;
        try {
            targets = EntityArgument.getPlayers(context, "targets");
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        int changed = 0;
        for (ServerPlayer target : targets) {
            RaceData data = RaceCapability.get(target);
            if (data == null || data.getSpecialRole() != SpecialRole.NAZGUL) {
                context.getSource().sendFailure(Component.translatable(
                        "command.ardalegacy.role.witchking_nazgul", target.getDisplayName()));
                continue;
            }
            data.setWitchKing(true);
            changed++;
            target.displayClientMessage(
                    Component.translatable("command.ardalegacy.role.witchking_granted"), false);
        }
        int total = changed;
        if (total > 0) {
            context.getSource().sendSuccess(
                    () -> Component.translatable("command.ardalegacy.role.witchking_set", total), true);
        }
        return total;
    }

    private static int toggleFairForm(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        if (!AppearanceManager.toggleFairForm(player)) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.form.dark_lord_only"));
            return 0;
        }
        RaceData data = RaceCapability.get(player);
        boolean enabled = data != null && data.isFairForm();
        context.getSource().sendSuccess(() -> Component.translatable(
                enabled ? "command.ardalegacy.form.fair_on" : "command.ardalegacy.form.fair_off"), false);
        return 1;
    }

    private static int toggleSpiritForm(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        if (!AppearanceManager.toggleSpiritForm(player)) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.form.nazgul_only"));
            return 0;
        }
        RaceData data = RaceCapability.get(player);
        boolean enabled = data != null && data.isSpiritForm();
        context.getSource().sendSuccess(() -> Component.translatable(
                enabled ? "command.ardalegacy.form.spirit_on" : "command.ardalegacy.form.spirit_off"), false);
        return 1;
    }

    private static int giveOfPower(CommandContext<CommandSourceStack> context) {
        Collection<ServerPlayer> targets;
        try {
            targets = EntityArgument.getPlayers(context, "targets");
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        ArdaRing ring = ArdaRing.byId(StringArgumentType.getString(context, "ring"));
        if (ring == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.ring.invalid"));
            return 0;
        }
        for (ServerPlayer target : targets) {
            ItemStack stack = new ItemStack(ArdaItems.RINGS.get(ring).get());
            if (!target.getInventory().add(stack)) {
                target.drop(stack, false);
            }
        }
        context.getSource().sendSuccess(() -> Component.translatable(
                "command.ardalegacy.ring.ofpower", targets.size(),
                Component.translatable(ring.translationKey())), true);
        return targets.size();
    }

    private static int giveRing(CommandContext<CommandSourceStack> context) {
        Collection<ServerPlayer> targets;
        try {
            targets = EntityArgument.getPlayers(context, "targets");
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        for (ServerPlayer target : targets) {
            if (!RingManager.isRingInInventory(target)) {
                target.getInventory().add(new ItemStack(ArdaItems.ONE_RING.get()));
            }
            context.getSource().sendSuccess(() -> Component.translatable(
                    "command.ardalegacy.ring.given", target.getDisplayName()), false);
        }
        return targets.size();
    }

    private static int restoreRing(CommandContext<CommandSourceStack> context) {
        Collection<ServerPlayer> targets;
        try {
            targets = EntityArgument.getPlayers(context, "targets");
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        for (ServerPlayer target : targets) {
            if (!RingManager.isRingInInventory(target)) {
                target.getInventory().add(new ItemStack(ArdaItems.ONE_RING.get()));
            }
            RingManager.cleanse(target);
            context.getSource().sendSuccess(() -> Component.translatable(
                    "command.ardalegacy.ring.restored", target.getDisplayName()), false);
        }
        return targets.size();
    }

    private static int unbindRing(CommandContext<CommandSourceStack> context) {
        Collection<ServerPlayer> targets;
        try {
            targets = EntityArgument.getPlayers(context, "targets");
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        int count = 0;
        for (ServerPlayer target : targets) {
            if (RingEquipment.unbind(target)) {
                count++;
                target.displayClientMessage(Component.translatable(
                        "command.ardalegacy.ring.unbound"), false);
            } else {
                context.getSource().sendFailure(Component.translatable(
                        "command.ardalegacy.ring.not_bound", target.getDisplayName()));
            }
        }
        if (count == 0) {
            return 0;
        }
        int total = count;
        context.getSource().sendSuccess(
                () -> Component.translatable("command.ardalegacy.ring.unbind", total), true);
        return total;
    }

    private static int cleanseRing(CommandContext<CommandSourceStack> context) {
        Collection<ServerPlayer> targets;
        try {
            targets = EntityArgument.getPlayers(context, "targets");
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        for (ServerPlayer target : targets) {
            RingManager.cleanse(target);
            context.getSource().sendSuccess(() -> Component.translatable(
                    "command.ardalegacy.ring.cleansed", target.getDisplayName()), false);
        }
        return targets.size();
    }

    private static int callNazgul(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        if (player == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        return RingManager.callNazgul(player) ? 1 : 0;
    }

    private static int ringTerror(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        if (player == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        return RingManager.useAbility(player) ? 1 : 0;
    }

    private static int ringHide(CommandContext<CommandSourceStack> context) {
        return ringTerror(context);
    }

    private static int selftest(CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = EntityArgument.getPlayer(context, "target");
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            context.getSource().sendFailure(Component.literal("Selftest target must be online"));
            return 0;
        }
        StringBuilder report = new StringBuilder();
        boolean ok = true;

        RaceData data = RaceCapability.get(player);
        if (data == null) {
            report.append("no race capability; ");
            ok = false;
        } else {
            long now = player.serverLevel().getGameTime();
            for (Race race : Race.values()) {
                RaceManager.setRace(player, race, true);
                boolean used = RaceAbilities.use(player);
                boolean onCooldown = data.getRaceAbilityReadyAt() > now;
                ok &= used && onCooldown;
                report.append(race.id()).append('=').append(used).append(' ');
                data.setRaceAbilityReadyAt(0);
                player.removeAllEffects();
            }

            RaceManager.setRace(player, Race.MAIA, true);
            ok &= data.getRace() == Race.MAIA;
            report.append("| maia; ");

            player.getInventory().add(new ItemStack(ArdaItems.ONE_RING.get()));
            player.getCooldowns().removeCooldown(ArdaItems.ONE_RING.get());
            boolean toggled = RingManager.toggle(player);
            ok &= toggled && data.isRingActive();
            ok &= player.hasEffect(MobEffects.DAMAGE_BOOST);
            report.append("ring=").append(data.isRingActive())
                    .append(", strength=").append(player.hasEffect(MobEffects.DAMAGE_BOOST)).append("; ");

            ServerLevel level = player.serverLevel();
            Zombie zombie = EntityType.ZOMBIE.spawn(level,
                    player.blockPosition().offset(1, 0, 0), MobSpawnType.COMMAND);
            if (zombie == null) {
                report.append("zombie spawn failed; ");
                ok = false;
            } else {
                boolean dominated = DominionManager.dominate(player, zombie);
                boolean servant = DominionManager.isServantOf(zombie, player.getUUID());
                ok &= dominated && servant;
                report.append("dominated=").append(dominated)
                        .append(", servant=").append(servant).append("; ");

                RingManager.deactivate(player);
                boolean released = !DominionManager.isServantOf(zombie, player.getUUID());
                ok &= released && !data.isRingActive();
                report.append("released=").append(released)
                        .append(", ringOff=").append(!data.isRingActive()).append("; ");
                zombie.discard();
            }

            RaceManager.setRace(player, Race.HUMAN, true);
            player.getCooldowns().removeCooldown(ArdaItems.ONE_RING.get());
            boolean stealth = RingManager.toggle(player);
            boolean invisible = player.hasEffect(MobEffects.INVISIBILITY);
            boolean fast = player.hasEffect(MobEffects.MOVEMENT_SPEED);
            Zombie listener = EntityType.ZOMBIE.spawn(level,
                    player.blockPosition().offset(2, 0, 0), MobSpawnType.COMMAND);
            RingManager.tick(player);
            boolean hearing = listener != null && listener.hasEffect(MobEffects.GLOWING);
            ok &= stealth && invisible && fast && hearing;
            report.append("stealth=").append(stealth)
                    .append(", invis=").append(invisible)
                    .append(", speed=").append(fast)
                    .append(", hearing=").append(hearing).append("; ");

            RaceManager.setRace(player, Race.MAIA, true);
            ok &= !data.isRingActive();
            report.append("raceChangeRingOff=").append(!data.isRingActive()).append("; ");
            if (listener != null) {
                listener.discard();
            }

            RaceManager.resetRace(player);
            boolean wasInvulnerable = player.isInvulnerable();
            player.setInvulnerable(true);
            player.setHealth(player.getMaxHealth());
            boolean noRaceR = !RaceAbilities.use(player);
            ok &= noRaceR;
            report.append("noRaceR=").append(noRaceR).append("; ");

            RaceManager.setRace(player, Race.TROLL, true);
            player.refreshDimensions();
            float trollHeight = (float) player.getBoundingBox().getYsize();
            float trollEye = player.getEyeHeight();
            boolean trollSize = trollHeight > 2.0f && trollEye > 1.8f;
            boolean trollHealth = Math.abs(player.getHealth() - player.getMaxHealth()) < 0.01f;
            ok &= trollSize && trollHealth;
            report.append("trollSize=").append(trollSize)
                    .append(" (").append(String.format("%.2f", trollHeight)).append("/")
                    .append(String.format("%.2f", trollEye)).append("), health=")
                    .append(trollHealth).append("; ");

            RaceManager.setRace(player, Race.HUMAN, true);
            player.refreshDimensions();
            boolean normalSize = Math.abs(player.getBoundingBox().getYsize() - 1.8f) < 0.05f;
            ok &= normalSize;
            report.append("normalSize=").append(normalSize).append("; ");

            RaceManager.setRace(player, Race.BEORNING, true);
            data.setRaceAbilityReadyAt(0);
            boolean bearUsed = RaceAbilities.use(player);
            player.refreshDimensions();
            boolean bearSize = player.getBoundingBox().getYsize() > 1.9f;
            ok &= bearUsed && bearSize;
            report.append("bearForm=").append(bearUsed).append(", bearSize=").append(bearSize).append("; ");
            data.setBearFormUntil(0);
            player.refreshDimensions();
            boolean bearEnded = Math.abs(player.getBoundingBox().getYsize() - 1.8f) < 0.05f;
            ok &= bearEnded;
            report.append("bearEnded=").append(bearEnded).append("; ");

            RaceManager.setRace(player, Race.MAIA, true);
            player.getInventory().add(new ItemStack(ArdaItems.ONE_RING.get()));
            player.getCooldowns().removeCooldown(ArdaItems.ONE_RING.get());
            boolean ringLogoutOn = RingManager.toggle(player);
            DominionEvents.onLogout(new PlayerEvent.PlayerLoggedOutEvent(player));
            boolean ringLogoutOff = !data.isRingActive();
            ok &= ringLogoutOn && ringLogoutOff;
            report.append("logoutRingOff=").append(ringLogoutOff).append("; ");

            RaceManager.resetRace(player);
            player.setInvulnerable(wasInvulnerable);
        }

        boolean result = ok;
        context.getSource().sendSuccess(
                () -> Component.literal("Arda selftest: " + (result ? "PASS" : "FAIL") + " — " + report), false);
        return result ? 1 : 0;
    }

    private static int ardaInfo(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = self(context);
        if (player == null) {
            context.getSource().sendFailure(Component.translatable("command.ardalegacy.player_only"));
            return 0;
        }
        RaceData data = RaceCapability.get(player);
        String race = data == null || data.getRace() == null ? "none" : data.getRace().id();
        String role = data == null || data.getSpecialRole() == null
                ? "none" : data.getSpecialRole().id();
        boolean ring = data != null && data.isRingActive();
        String mode = data == null || data.getRingMode() == null ? "none" : data.getRingMode();
        int corruption = data == null ? 0 : data.getRingCorruption();
        long remaining = data == null ? 0
                : Math.max(0, data.getRaceAbilityReadyAt() - player.serverLevel().getGameTime());
        context.getSource().sendSuccess(
                () -> Component.translatable("command.ardalegacy.arda.info",
                        race, role, ring, mode, corruption, remaining), false);
        return 1;
    }
}
