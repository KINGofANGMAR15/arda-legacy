package com.fizik.ardalegacy.dominion;

import com.fizik.ardalegacy.config.ArdaConfig;
import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import com.fizik.ardalegacy.role.SpecialRole;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class DominionManager {
    private static final ResourceLocation ENDER_DRAGON = new ResourceLocation("minecraft", "ender_dragon");
    private static final ResourceLocation WITHER = new ResourceLocation("minecraft", "wither");
    private static final ResourceLocation WARDEN = new ResourceLocation("minecraft", "warden");
    private static final ResourceLocation ELDER_GUARDIAN = new ResourceLocation("minecraft", "elder_guardian");

    private DominionManager() {
    }

    public static boolean isBossId(ResourceLocation id) {
        return ENDER_DRAGON.equals(id) || WITHER.equals(id)
                || WARDEN.equals(id) || ELDER_GUARDIAN.equals(id);
    }

    public static boolean isBoss(EntityType<?> type) {
        return isBossId(EntityType.getKey(type));
    }

    public static String teamName(UUID owner) {
        return "arda" + owner.toString().replace("-", "").substring(0, 8);
    }

    public static boolean canDominate(ServerPlayer player) {
        RaceData raceData = RaceCapability.get(player);
        return raceData != null && raceData.isRingActive()
                && (raceData.getRace() == Race.MAIA
                || raceData.getSpecialRole() == SpecialRole.DARK_LORD);
    }

    public static boolean dominate(ServerPlayer owner, Mob mob) {
        if (!canDominate(owner)) {
            return false;
        }
        if (mob.level().isClientSide || !mob.isAlive() || mob.isRemoved() || mob.isNoAi()) {
            return false;
        }
        if (isBoss(mob.getType())) {
            return false;
        }
        if (mob instanceof TamableAnimal pet && pet.getOwner() != null && pet.getOwner() != owner) {
            return false;
        }
        MinecraftServer server = owner.getServer();
        if (server == null) {
            return false;
        }
        DominionData dominion = DominionData.get(server);
        DominionData.Entry existing = dominion.get(mob.getUUID());
        if (existing != null) {
            owner.displayClientMessage(Component.translatable("message.ardalegacy.domination.already"), true);
            return false;
        }
        long owned = dominion.entries().values().stream()
                .filter(entry -> entry.owner().equals(owner.getUUID()))
                .count();
        if (owned >= ArdaConfig.dominationMaxServants()) {
            owner.displayClientMessage(Component.translatable("message.ardalegacy.domination.limit"), true);
            return false;
        }

        ServerLevel level = (ServerLevel) mob.level();
        String teamName = teamName(owner.getUUID());
        Scoreboard scoreboard = level.getScoreboard();
        PlayerTeam team = scoreboard.getPlayerTeam(teamName);
        if (team == null) {
            team = scoreboard.addPlayerTeam(teamName);
            team.setAllowFriendlyFire(false);
            team.setColor(ChatFormatting.DARK_RED);
        }
        scoreboard.addPlayerToTeam(mob.getStringUUID(), team);
        mob.setPersistenceRequired();

        long expiresAt = level.getGameTime() + ArdaConfig.dominationDurationSeconds() * 20L;
        dominion.add(mob.getUUID(), new DominionData.Entry(
                owner.getUUID(), level.dimension().location(), expiresAt, teamName));

        level.sendParticles(ParticleTypes.SOUL, mob.getX(), mob.getY() + 1.0, mob.getZ(),
                24, 0.5, 0.8, 0.5, 0.02);
        level.playSound(null, mob.getX(), mob.getY(), mob.getZ(),
                SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 0.8f, 0.8f);
        owner.displayClientMessage(
                Component.translatable("message.ardalegacy.domination.success", mob.getDisplayName()), true);
        return true;
    }

    public static void release(ServerLevel level, UUID entityId) {
        MinecraftServer server = level.getServer();
        DominionData data = DominionData.get(server);
        DominionData.Entry entry = data.get(entityId);
        if (entry == null) {
            return;
        }
        Entity entity = level.getEntity(entityId);
        Scoreboard scoreboard = level.getScoreboard();
        String scoreboardName = entity == null ? entityId.toString() : entity.getStringUUID();
        PlayerTeam team = scoreboard.getPlayerTeam(entry.teamName());
        if (team != null && team.getPlayers().contains(scoreboardName)) {
            scoreboard.removePlayerFromTeam(scoreboardName, team);
            if (team.getPlayers().isEmpty()) {
                scoreboard.removePlayerTeam(team);
            }
        } else {
            scoreboard.removePlayerFromTeam(scoreboardName);
        }
        if (entity != null) {
            if (entity instanceof Mob mob) {
                mob.setTarget(null);
                mob.getNavigation().stop();
            }
            level.sendParticles(ParticleTypes.SMOKE, entity.getX(), entity.getY() + 1.0, entity.getZ(),
                    12, 0.4, 0.6, 0.4, 0.02);
        }
        data.remove(entityId);
    }

    public static void releaseAll(ServerPlayer owner) {
        MinecraftServer server = owner.getServer();
        if (server == null) {
            return;
        }
        DominionData data = DominionData.get(server);
        for (UUID entityId : new ArrayList<>(data.entries().keySet())) {
            DominionData.Entry entry = data.get(entityId);
            if (entry == null || !entry.owner().equals(owner.getUUID())) {
                continue;
            }
            ServerLevel level = server.getLevel(
                    ResourceKey.create(Registries.DIMENSION, entry.dimension()));
            if (level != null) {
                release(level, entityId);
            } else {
                data.remove(entityId);
            }
        }
    }

    public static void tick(MinecraftServer server) {
        DominionData data = DominionData.get(server);
        long now = server.overworld().getGameTime();
        for (Map.Entry<UUID, DominionData.Entry> mapEntry
                : new ArrayList<>(data.entries().entrySet())) {
            UUID entityId = mapEntry.getKey();
            DominionData.Entry entry = mapEntry.getValue();
            ServerPlayer owner = server.getPlayerList().getPlayer(entry.owner());
            ServerLevel level = server.getLevel(
                    ResourceKey.create(Registries.DIMENSION, entry.dimension()));

            if (owner == null || level == null || now >= entry.expiresAt()
                    || !owner.level().dimension().location().equals(entry.dimension())) {
                if (level != null) {
                    release(level, entityId);
                } else {
                    data.remove(entityId);
                }
                continue;
            }

            Entity entity = level.getEntity(entityId);
            if (entity == null) {
                continue; // chunk unloaded; keep the servant data
            }
            if (!(entity instanceof Mob mob) || !mob.isAlive() || mob.isNoAi()) {
                release(level, entityId);
                continue;
            }
            if (mob instanceof TamableAnimal pet && pet.getOwner() != null && pet.getOwner() != owner) {
                release(level, entityId);
                continue;
            }

            if (mob.distanceToSqr(owner) > 24.0 * 24.0) {
                mob.teleportTo(owner.getX(), owner.getY(), owner.getZ());
            }

            LivingEntity target = owner.getLastHurtByMob();
            if (target == null || !isValidTarget(owner, target)) {
                target = owner.getLastHurtMob();
            }
            if (target == null || !isValidTarget(owner, target)) {
                List<Monster> monsters = level.getEntitiesOfClass(
                        Monster.class,
                        owner.getBoundingBox().inflate(16.0),
                        monster -> isValidTarget(owner, monster));
                target = monsters.stream()
                        .min(Comparator.comparingDouble(monster -> owner.distanceToSqr(monster)))
                        .orElse(null);
            }
            if (target != null) {
                mob.setTarget(target);
            } else if (level.getGameTime() % 40 == 0) {
                mob.getNavigation().moveTo(owner, 1.1);
            }
        }
    }

    public static boolean isServantOf(LivingEntity entity, UUID owner) {
        MinecraftServer server = entity.getServer();
        if (server == null) {
            return false;
        }
        DominionData.Entry entry = DominionData.get(server).get(entity.getUUID());
        return entry != null && entry.owner().equals(owner);
    }

    public static Optional<UUID> ownerOf(LivingEntity entity) {
        MinecraftServer server = entity.getServer();
        if (server == null) {
            return Optional.empty();
        }
        DominionData.Entry entry = DominionData.get(server).get(entity.getUUID());
        return entry == null ? Optional.empty() : Optional.of(entry.owner());
    }

    private static boolean isValidTarget(ServerPlayer owner, LivingEntity target) {
        return Targeting.isServantTarget(owner, target);
    }
}
