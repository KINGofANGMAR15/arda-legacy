package com.fizik.ardalegacy.kingdom;

import com.fizik.ardalegacy.city.Capital;
import com.fizik.ardalegacy.config.ArdaConfig;
import com.fizik.ardalegacy.network.ArdaNetwork;
import com.fizik.ardalegacy.network.S2CKingdomSync;
import com.fizik.ardalegacy.network.S2COpenKingdomScreen;
import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import com.fizik.ardalegacy.role.SpecialRole;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class KingdomManager {
    private static final long LEAVE_COOLDOWN_TICKS = 10L * 60L * 20L;
    private static final long HOME_COOLDOWN_TICKS = 5L * 60L * 20L;
    private static final long INVITE_LIFETIME_TICKS = 5L * 60L * 20L;
    private static final Map<UUID, Long> HOME_READY = new HashMap<>();
    private static final Map<String, Long> WAR_READY = new HashMap<>();
    private static long lastSiegeTick = -1L;
    private static final String[] ATTRIBUTE_KEYS = {
            "attack_damage", "movement_speed", "armor", "luck"
    };

    private KingdomManager() {
    }

    /** Handles actions sent by the kingdom selection screen. */
    public static void handleAction(ServerPlayer player, String action, String target) {
        if (action == null) {
            return;
        }
        Kingdom kingdom = Kingdom.byId(target);
        switch (action) {
            case "join" -> {
                if (kingdom != null) {
                    join(player, kingdom);
                }
            }
            case "leave" -> leave(player);
            case "accept" -> accept(player);
            case "home" -> teleportHome(player);
            case "capital" -> teleportCapital(player);
            case "siege_start" -> {
                if (kingdom != null) {
                    startSiege(player, kingdom);
                }
            }
            case "sethome" -> setHome(player);
            case "war_declare" -> {
                if (kingdom != null) {
                    declareWar(player, kingdom);
                }
            }
            case "war_peace" -> {
                if (kingdom != null) {
                    makePeace(player, kingdom);
                }
            }
            default -> {
            }
        }
    }

    public static boolean join(ServerPlayer player, Kingdom kingdom) {
        KingdomData data = KingdomData.get(player.server);
        if (kingdom == null || kingdom == Kingdom.NEUTRAL) {
            fail(player, "command.ardalegacy.kingdom.invalid");
            return false;
        }
        if (!kingdom.open()) {
            fail(player, "command.ardalegacy.kingdom.closed", name(kingdom));
            return false;
        }
        if (data.isMember(player.getUUID(), kingdom)) {
            fail(player, "command.ardalegacy.kingdom.already_member", name(kingdom));
            return false;
        }
        if (data.kingdom(player.getUUID()) != null) {
            fail(player, "command.ardalegacy.kingdom.leave_first");
            return false;
        }
        long now = player.serverLevel().getGameTime();
        long last = data.lastLeave(player.getUUID());
        if (last > 0 && now - last < LEAVE_COOLDOWN_TICKS) {
            long seconds = (LEAVE_COOLDOWN_TICKS - (now - last)) / 20L;
            fail(player, "command.ardalegacy.kingdom.cooldown", seconds);
            return false;
        }
        Race race = raceOf(player);
        SpecialRole role = roleOf(player);
        if (!roleAllowsKingdom(role, kingdom)) {
            fail(player, "command.ardalegacy.kingdom.role_restricted");
            return false;
        }
        if (!raceAllowsKingdom(race, role, kingdom)) {
            fail(player, "command.ardalegacy.kingdom.race_restricted", name(kingdom));
            return false;
        }
        data.setMembership(player.getUUID(), kingdom, KingdomRank.RECRUIT);
        applyAttributes(player);
        syncAll(player.server);
        player.displayClientMessage(Component.translatable(
                "command.ardalegacy.kingdom.joined", name(kingdom)), false);
        return true;
    }

    public static boolean leave(ServerPlayer player) {
        KingdomData data = KingdomData.get(player.server);
        Kingdom kingdom = data.kingdom(player.getUUID());
        if (kingdom == null) {
            fail(player, "command.ardalegacy.kingdom.not_member");
            return false;
        }
        if (data.rank(player.getUUID()) == KingdomRank.KING) {
            fail(player, "command.ardalegacy.kingdom.king_cannot_leave");
            return false;
        }
        data.removeMembership(player.getUUID());
        data.setLastLeave(player.getUUID(), player.serverLevel().getGameTime());
        removeAttributes(player);
        syncAll(player.server);
        player.displayClientMessage(Component.translatable(
                "command.ardalegacy.kingdom.left", name(kingdom)), false);
        return true;
    }

    public static boolean invite(ServerPlayer actor, ServerPlayer target) {
        KingdomData data = KingdomData.get(actor.server);
        Kingdom kingdom = data.kingdom(actor.getUUID());
        KingdomRank rank = data.rank(actor.getUUID());
        if (kingdom == null || rank == null || !rank.canInvite()) {
            fail(actor, "command.ardalegacy.kingdom.no_permission");
            return false;
        }
        if (data.kingdom(target.getUUID()) != null) {
            fail(actor, "command.ardalegacy.kingdom.target_member", target.getDisplayName());
            return false;
        }
        long expires = actor.serverLevel().getGameTime() + INVITE_LIFETIME_TICKS;
        data.invite(target.getUUID(), kingdom, expires);
        target.displayClientMessage(Component.translatable(
                "command.ardalegacy.kingdom.invited", name(kingdom), actor.getDisplayName()), false);
        actor.displayClientMessage(Component.translatable(
                "command.ardalegacy.kingdom.invite_sent", target.getDisplayName()), false);
        return true;
    }

    public static boolean accept(ServerPlayer player) {
        KingdomData data = KingdomData.get(player.server);
        Kingdom kingdom = data.kingdom(player.getUUID());
        if (kingdom != null) {
            fail(player, "command.ardalegacy.kingdom.already_in_kingdom", name(kingdom));
            return false;
        }
        KingdomData.Invite invite = data.invite(player.getUUID());
        if (invite == null) {
            fail(player, "command.ardalegacy.kingdom.no_invite");
            return false;
        }
        if (!data.hasValidInvite(player.getUUID(), invite.kingdom(),
                player.serverLevel().getGameTime())) {
            fail(player, "command.ardalegacy.kingdom.no_invite");
            return false;
        }
        if (!roleAllowsKingdom(roleOf(player), invite.kingdom())
                || !raceAllowsKingdom(raceOf(player), roleOf(player), invite.kingdom())) {
            fail(player, "command.ardalegacy.kingdom.not_allowed", name(invite.kingdom()));
            return false;
        }
        data.setMembership(player.getUUID(), invite.kingdom(), KingdomRank.RECRUIT);
        applyAttributes(player);
        syncAll(player.server);
        player.displayClientMessage(Component.translatable(
                "command.ardalegacy.kingdom.joined", name(invite.kingdom())), false);
        return true;
    }

    public static boolean kick(ServerPlayer actor, ServerPlayer target) {
        KingdomData data = KingdomData.get(actor.server);
        Kingdom kingdom = data.kingdom(actor.getUUID());
        KingdomRank rank = data.rank(actor.getUUID());
        if (kingdom == null || rank == null || !rank.canKick()) {
            fail(actor, "command.ardalegacy.kingdom.no_permission");
            return false;
        }
        if (!data.isMember(target.getUUID(), kingdom)) {
            fail(actor, "command.ardalegacy.kingdom.target_not_member", target.getDisplayName());
            return false;
        }
        KingdomRank targetRank = data.rank(target.getUUID());
        if (targetRank == KingdomRank.KING || targetRank.weight() >= rank.weight()
                && !target.getUUID().equals(actor.getUUID())) {
            fail(actor, "command.ardalegacy.kingdom.target_too_high");
            return false;
        }
        data.removeMembership(target.getUUID());
        data.setLastLeave(target.getUUID(), actor.serverLevel().getGameTime());
        removeAttributes(target);
        syncAll(actor.server);
        target.displayClientMessage(Component.translatable(
                "command.ardalegacy.kingdom.kicked", name(kingdom)), false);
        actor.displayClientMessage(Component.translatable(
                "command.ardalegacy.kingdom.kick_done", target.getDisplayName()), false);
        return true;
    }

    public static boolean promote(ServerPlayer actor, ServerPlayer target) {
        KingdomData data = KingdomData.get(actor.server);
        Kingdom kingdom = data.kingdom(actor.getUUID());
        KingdomRank rank = data.rank(actor.getUUID());
        if (kingdom == null || rank == null || !rank.canInvite()) {
            fail(actor, "command.ardalegacy.kingdom.no_permission");
            return false;
        }
        if (!data.isMember(target.getUUID(), kingdom)) {
            fail(actor, "command.ardalegacy.kingdom.target_not_member", target.getDisplayName());
            return false;
        }
        KingdomRank current = data.rank(target.getUUID());
        if (current == null || current == KingdomRank.KING) {
            fail(actor, "command.ardalegacy.kingdom.target_too_high");
            return false;
        }
        if (current.weight() >= rank.weight()) {
            fail(actor, "command.ardalegacy.kingdom.target_too_high");
            return false;
        }
        KingdomRank next = current == KingdomRank.RECRUIT ? KingdomRank.MEMBER
                : current == KingdomRank.MEMBER ? KingdomRank.STEWARD : KingdomRank.STEWARD;
        data.setMembership(target.getUUID(), kingdom, next);
        applyAttributes(target);
        syncAll(actor.server);
        target.displayClientMessage(Component.translatable(
                "command.ardalegacy.kingdom.promoted", Component.translatable(next.translationKey())), false);
        actor.displayClientMessage(Component.translatable(
                "command.ardalegacy.kingdom.promote_done", target.getDisplayName(),
                Component.translatable(next.translationKey())), false);
        return true;
    }

    public static boolean declareWar(ServerPlayer player, Kingdom target) {
        KingdomData data = KingdomData.get(player.server);
        Kingdom own = data.kingdom(player.getUUID());
        KingdomRank rank = data.rank(player.getUUID());
        if (own == null || rank == null || !rank.canDeclareWar()) {
            fail(player, "command.ardalegacy.kingdom.king_only");
            return false;
        }
        if (target == null || target == Kingdom.NEUTRAL || target == own) {
            fail(player, "command.ardalegacy.kingdom.invalid_target");
            return false;
        }
        if (data.atWar(own, target)) {
            fail(player, "command.ardalegacy.kingdom.already_at_war", name(target));
            return false;
        }
        String warKey = own.id().compareTo(target.id()) <= 0
                ? own.id() + "|" + target.id() : target.id() + "|" + own.id();
        long now = player.serverLevel().getGameTime();
        Long ready = WAR_READY.get(warKey);
        if (ready != null && now < ready) {
            fail(player, "command.ardalegacy.kingdom.war_cooldown", (ready - now) / 20L);
            return false;
        }
        data.declareWar(own, target);
        WAR_READY.put(warKey, now + 24L * 60L * 60L * 20L);
        syncAll(player.server);
        broadcast(player.server, Component.translatable(
                "command.ardalegacy.kingdom.war_declared", name(own), name(target))
                .withStyle(ChatFormatting.RED));
        return true;
    }

    public static boolean makePeace(ServerPlayer player, Kingdom target) {
        KingdomData data = KingdomData.get(player.server);
        Kingdom own = data.kingdom(player.getUUID());
        KingdomRank rank = data.rank(player.getUUID());
        if (own == null || rank == null || !rank.canDeclareWar()) {
            fail(player, "command.ardalegacy.kingdom.king_only");
            return false;
        }
        if (target == null || !data.atWar(own, target)) {
            fail(player, "command.ardalegacy.kingdom.not_at_war", name(target));
            return false;
        }
        data.makePeace(own, target);
        syncAll(player.server);
        broadcast(player.server, Component.translatable(
                "command.ardalegacy.kingdom.peace_made", name(own), name(target))
                .withStyle(ChatFormatting.GREEN));
        return true;
    }

    public static boolean setHome(ServerPlayer player) {
        KingdomData data = KingdomData.get(player.server);
        Kingdom kingdom = data.kingdom(player.getUUID());
        KingdomRank rank = data.rank(player.getUUID());
        if (kingdom == null || rank == null) {
            fail(player, "command.ardalegacy.kingdom.not_member");
            return false;
        }
        if (!rank.canInvite()) {
            fail(player, "command.ardalegacy.kingdom.no_permission");
            return false;
        }
        data.setHome(kingdom, player.level().dimension().location(), player.blockPosition());
        player.displayClientMessage(Component.translatable(
                "command.ardalegacy.kingdom.home_set", name(kingdom)), false);
        return true;
    }

    public static boolean teleportHome(ServerPlayer player) {
        KingdomData data = KingdomData.get(player.server);
        Kingdom kingdom = data.kingdom(player.getUUID());
        KingdomRank rank = data.rank(player.getUUID());
        if (kingdom == null || rank == null || !rank.getsBonuses()) {
            fail(player, "command.ardalegacy.kingdom.member_only");
            return false;
        }
        KingdomData.Home home = data.home(kingdom);
        if (home == null) {
            fail(player, "command.ardalegacy.kingdom.no_home", name(kingdom));
            return false;
        }
        long now = player.serverLevel().getGameTime();
        long ready = HOME_READY.getOrDefault(player.getUUID(), 0L);
        if (now < ready) {
            fail(player, "command.ardalegacy.kingdom.home_cooldown", (ready - now) / 20L);
            return false;
        }
        ServerLevel level = player.server.getLevel(
                ResourceKey.create(Registries.DIMENSION, home.dimension()));
        if (level == null) {
            fail(player, "command.ardalegacy.kingdom.home_missing");
            return false;
        }
        BlockPos pos = home.pos();
        player.teleportTo(level, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                player.getYRot(), player.getXRot());
        HOME_READY.put(player.getUUID(), now + HOME_COOLDOWN_TICKS);
        player.displayClientMessage(Component.translatable(
                "command.ardalegacy.kingdom.home_teleport", name(kingdom)), false);
        return true;
    }

    /** Admin: sets exactly one king, demoting the previous one. */
    public static boolean setKing(ServerPlayer target, Kingdom kingdom) {
        if (kingdom == null || kingdom == Kingdom.NEUTRAL) {
            return false;
        }
        KingdomData data = KingdomData.get(target.server);
        data.setMembership(target.getUUID(), kingdom, KingdomRank.KING);
        applyAttributes(target);
        syncAll(target.server);
        target.displayClientMessage(Component.translatable(
                "command.ardalegacy.kingdom.became_king", name(kingdom)), false);
        return true;
    }

    public static boolean clearKing(MinecraftServer server, Kingdom kingdom) {
        if (kingdom == null) {
            return false;
        }
        KingdomData data = KingdomData.get(server);
        UUID king = data.king(kingdom);
        if (king == null) {
            return false;
        }
        data.setMembership(king, kingdom, KingdomRank.MEMBER);
        ServerPlayer online = server.getPlayerList().getPlayer(king);
        if (online != null) {
            applyAttributes(online);
            online.displayClientMessage(Component.translatable(
                    "command.ardalegacy.kingdom.king_cleared", name(kingdom)), false);
        }
        syncAll(server);
        return true;
    }

    public static boolean setMembership(ServerPlayer target, Kingdom kingdom, KingdomRank rank) {
        if (kingdom == null || kingdom == Kingdom.NEUTRAL) {
            KingdomData.get(target.server).removeMembership(target.getUUID());
            removeAttributes(target);
            syncAll(target.server);
            return true;
        }
        KingdomData.get(target.server).setMembership(target.getUUID(), kingdom,
                rank == null ? KingdomRank.MEMBER : rank);
        applyAttributes(target);
        syncAll(target.server);
        target.displayClientMessage(Component.translatable(
                "command.ardalegacy.kingdom.assigned", name(kingdom),
                Component.translatable((rank == null ? KingdomRank.MEMBER : rank).translationKey())), false);
        return true;
    }

    public static void onLogin(ServerPlayer player) {
        sync(player);
    }

    public static void sync(ServerPlayer player) {
        KingdomData data = KingdomData.get(player.server);
        Kingdom kingdom = data.kingdom(player.getUUID());
        KingdomRank rank = data.rank(player.getUUID());
        List<S2CKingdomSync.Summary> summaries = new ArrayList<>();
        for (Kingdom candidate : Kingdom.joinable()) {
            summaries.add(new S2CKingdomSync.Summary(candidate.id(), data.count(candidate),
                    data.king(candidate) != null, !data.warsOf(candidate).isEmpty()));
        }
        ArdaNetwork.sendToPlayer(player, new S2CKingdomSync(
                kingdom == null ? null : kingdom.id(),
                rank == null ? null : rank.id(),
                kingdom == null ? 0 : data.count(kingdom),
                summaries));
    }

    public static void syncAll(MinecraftServer server) {
        if (server == null) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            sync(player);
        }
    }

    public static void openScreen(ServerPlayer player) {
        sync(player);
        ArdaNetwork.sendToPlayer(player, new S2COpenKingdomScreen());
    }

    public static void tick(ServerPlayer player) {
        tickSieges(player.server);
        KingdomData data = KingdomData.get(player.server);
        Kingdom kingdom = data.kingdom(player.getUUID());
        KingdomRank rank = data.rank(player.getUUID());
        if (kingdom == null || rank == null || !rank.getsBonuses()) {
            return;
        }
        switch (kingdom) {
            case LOTHLORIEN, MIRKWOOD -> effect(player, MobEffects.NIGHT_VISION);
            case LINDON -> effect(player, MobEffects.WATER_BREATHING);
            case ISENGARD, EREBOR, MORIA, BLUE_MOUNTAINS -> effect(player, MobEffects.DIG_SPEED);
            case MORDOR -> effect(player, MobEffects.DAMAGE_RESISTANCE);
            default -> {
            }
        }
    }

    public static boolean teleportCapital(ServerPlayer player) {
        KingdomData data = KingdomData.get(player.server);
        Kingdom kingdom = data.kingdom(player.getUUID());
        if (kingdom == null) {
            fail(player, "command.ardalegacy.kingdom.no_kingdom");
            return false;
        }
        Capital capital = Capital.of(kingdom);
        BlockPos pos = com.fizik.ardalegacy.city.CityManager.arrival(player.server, capital);
        ServerLevel overworld = player.server.getLevel(net.minecraft.world.level.Level.OVERWORLD);
        if (overworld == null) {
            return false;
        }
        player.teleportTo(overworld, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                180.0F, 0.0F);
        player.sendSystemMessage(Component.translatable("command.ardalegacy.kingdom.capital",
                Component.translatable(kingdom.translationKey())));
        return true;
    }

    public static boolean startSiege(ServerPlayer player, Kingdom capitalKingdom) {
        if (!ArdaConfig.siegesEnabled()) {
            fail(player, "command.ardalegacy.kingdom.siege_disabled");
            return false;
        }
        KingdomData data = KingdomData.get(player.server);
        Kingdom own = data.kingdom(player.getUUID());
        if (own == null || data.rank(player.getUUID()) != KingdomRank.KING) {
            fail(player, "command.ardalegacy.kingdom.king_only");
            return false;
        }
        if (capitalKingdom == null || capitalKingdom == Kingdom.NEUTRAL || capitalKingdom == own) {
            fail(player, "command.ardalegacy.kingdom.invalid");
            return false;
        }
        Kingdom owner = data.owner(capitalKingdom);
        if (owner == own) {
            fail(player, "command.ardalegacy.kingdom.siege_own");
            return false;
        }
        if (!data.atWar(own, owner)) {
            fail(player, "command.ardalegacy.kingdom.siege_war");
            return false;
        }
        if (data.siege(capitalKingdom) != null) {
            fail(player, "command.ardalegacy.kingdom.siege_active");
            return false;
        }
        data.startSiege(capitalKingdom, own, player.serverLevel().getGameTime());
        broadcast(player.server, Component.translatable("kingdom.ardalegacy.siege.started",
                Component.translatable(capitalKingdom.translationKey()),
                Component.translatable(own.translationKey())));
        return true;
    }

    private static void tickSieges(MinecraftServer server) {
        if (!ArdaConfig.siegesEnabled() || server.getTickCount() % 20 != 0
                || lastSiegeTick == server.getTickCount()) {
            return;
        }
        lastSiegeTick = server.getTickCount();
        KingdomData data = KingdomData.get(server);
        if (data.sieges().isEmpty()) {
            return;
        }
        for (Capital capital : Capital.all()) {
            KingdomData.Siege siege = data.siege(capital.kingdom());
            if (siege == null) {
                continue;
            }
            Kingdom owner = data.owner(capital.kingdom());
            int attackers = 0;
            int defenders = 0;
            for (ServerPlayer online : server.getPlayerList().getPlayers()) {
                if (Math.abs(online.getBlockX() - capital.x()) > capital.radius()
                        || Math.abs(online.getBlockZ() - capital.z()) > capital.radius()) {
                    continue;
                }
                Kingdom member = data.kingdom(online.getUUID());
                if (member == siege.attacker()) {
                    attackers++;
                } else if (member == owner) {
                    defenders++;
                }
            }
            int delta = attackers - defenders * 2;
            int progress = siege.progress() + delta;
            if (progress >= 100) {
                data.setOwner(capital.kingdom(), siege.attacker());
                data.clearSiege(capital.kingdom());
                broadcast(server, Component.translatable("kingdom.ardalegacy.siege.captured",
                        Component.translatable(capital.kingdom().translationKey()),
                        Component.translatable(siege.attacker().translationKey())));
                syncAll(server);
            } else if (delta != 0) {
                data.updateSiege(capital.kingdom(), progress, server.getTickCount());
            }
        }
    }

    public static void applyAttributes(ServerPlayer player) {
        removeAttributes(player);
        KingdomData data = KingdomData.get(player.server);
        Kingdom kingdom = data.kingdom(player.getUUID());
        KingdomRank rank = data.rank(player.getUUID());
        if (kingdom == null || rank == null || !rank.getsBonuses()) {
            return;
        }
        switch (kingdom) {
            case GONDOR -> {
                add(player, Attributes.ARMOR, kingdom, "armor", 1.0D,
                        AttributeModifier.Operation.ADDITION);
                add(player, Attributes.ATTACK_DAMAGE, kingdom, "attack_damage", 1.0D,
                        AttributeModifier.Operation.ADDITION);
            }
            case LOTHLORIEN, ROHAN, LINDON, MIRKWOOD ->
                    add(player, Attributes.MOVEMENT_SPEED, kingdom, "movement_speed", 0.05D,
                            AttributeModifier.Operation.MULTIPLY_BASE);
            case ISENGARD -> add(player, Attributes.ATTACK_DAMAGE, kingdom, "attack_damage", 2.0D,
                    AttributeModifier.Operation.ADDITION);
            case MORDOR, BLUE_MOUNTAINS -> add(player, Attributes.ATTACK_DAMAGE, kingdom,
                    "attack_damage", 1.0D, AttributeModifier.Operation.ADDITION);
            case EREBOR, MORIA -> add(player, Attributes.ARMOR, kingdom, "armor", 2.0D,
                    AttributeModifier.Operation.ADDITION);
            case SHIRE -> add(player, Attributes.LUCK, kingdom, "luck", 2.0D,
                    AttributeModifier.Operation.ADDITION);
            case ANGMAR -> add(player, Attributes.ATTACK_DAMAGE, kingdom, "attack_damage", 2.0D,
                    AttributeModifier.Operation.ADDITION);
            default -> {
            }
        }
    }

    public static void removeAttributes(ServerPlayer player) {
        for (Kingdom kingdom : Kingdom.values()) {
            for (String key : ATTRIBUTE_KEYS) {
                AttributeInstance instance = player.getAttribute(attributeFor(key));
                if (instance != null) {
                    instance.removeModifier(modifierId(kingdom, key));
                }
            }
        }
    }

    private static void add(ServerPlayer player, Attribute attribute, Kingdom kingdom, String key,
                            double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null || amount == 0.0D) {
            return;
        }
        UUID id = modifierId(kingdom, key);
        instance.removeModifier(id);
        instance.addTransientModifier(new AttributeModifier(
                id, "ardalegacy.kingdom." + kingdom.id() + "." + key, amount, operation));
    }

    private static Attribute attributeFor(String key) {
        return switch (key) {
            case "attack_damage" -> Attributes.ATTACK_DAMAGE;
            case "movement_speed" -> Attributes.MOVEMENT_SPEED;
            case "armor" -> Attributes.ARMOR;
            default -> Attributes.LUCK;
        };
    }

    private static UUID modifierId(Kingdom kingdom, String key) {
        return UUID.nameUUIDFromBytes(("ardalegacy:kingdom/" + kingdom.id() + "/" + key)
                .getBytes(StandardCharsets.UTF_8));
    }

    private static void effect(ServerPlayer player, net.minecraft.world.effect.MobEffect effect) {
        MobEffectInstance current = player.getEffect(effect);
        if (current == null || current.getDuration() < 20) {
            player.addEffect(new MobEffectInstance(effect, 60, 0, true, false));
        }
    }

    private static Race raceOf(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        return data == null ? null : data.getRace();
    }

    private static SpecialRole roleOf(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        return data == null ? null : data.getSpecialRole();
    }

    private static boolean roleAllowsKingdom(SpecialRole role, Kingdom kingdom) {
        if (role == SpecialRole.NAZGUL || role == SpecialRole.DARK_LORD) {
            return kingdom == Kingdom.MORDOR;
        }
        return true;
    }

    private static boolean raceAllowsKingdom(Race race, SpecialRole role, Kingdom kingdom) {
        if (role == SpecialRole.ISTARI || (role != null
                && (role == SpecialRole.NAZGUL || role == SpecialRole.DARK_LORD))) {
            return true;
        }
        return race != null && kingdom.allows(race);
    }

    private static Component name(Kingdom kingdom) {
        return Component.translatable(kingdom.translationKey());
    }

    private static void fail(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(key, args), false);
    }

    private static void broadcast(MinecraftServer server, Component message) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.displayClientMessage(message, false);
        }
    }
}
