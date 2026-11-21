package com.fizik.ardalegacy.dominion;

import com.fizik.ardalegacy.config.ArdaConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

public final class Targeting {
    private Targeting() {
    }

    public static boolean teamsAllied(@Nullable String first, @Nullable String second, boolean buffAllPlayers) {
        if (first == null && second == null) {
            return buffAllPlayers;
        }
        return first != null && first.equals(second);
    }

    public static boolean isAlly(Player source, LivingEntity target) {
        if (target == source) {
            return true;
        }
        if (target instanceof Player other) {
            return teamsAllied(
                    source.getTeam() == null ? null : source.getTeam().getName(),
                    other.getTeam() == null ? null : other.getTeam().getName(),
                    ArdaConfig.buffAllPlayers());
        }
        if (target instanceof TamableAnimal pet) {
            return pet.getOwner() == source;
        }
        return DominionManager.isServantOf(target, source.getUUID());
    }

    public static boolean isEnemy(Player source, LivingEntity target) {
        if (isAlly(source, target)) {
            return false;
        }
        if (target instanceof Player) {
            return ArdaConfig.pvpAbilities();
        }
        return target instanceof Enemy;
    }

    public static boolean isOffensiveTeamTarget(@Nullable String ownerTeam,
                                                @Nullable String targetTeam,
                                                boolean pvpEnabled) {
        if (!pvpEnabled) {
            return false;
        }
        return ownerTeam == null || !ownerTeam.equals(targetTeam);
    }

    public static boolean isServantTarget(Player owner, LivingEntity target) {
        if (target == owner || !target.isAlive()) {
            return false;
        }
        if (target instanceof Player other) {
            return isOffensiveTeamTarget(
                    owner.getTeam() == null ? null : owner.getTeam().getName(),
                    other.getTeam() == null ? null : other.getTeam().getName(),
                    ArdaConfig.dominationPvp());
        }
        if (DominionManager.isServantOf(target, owner.getUUID())) {
            return false;
        }
        if (target instanceof TamableAnimal pet) {
            return pet.getOwner() == null;
        }
        return true;
    }

    public static List<LivingEntity> nearby(ServerPlayer source, double radius) {
        return source.serverLevel().getEntitiesOfClass(LivingEntity.class,
                source.getBoundingBox().inflate(radius), entity -> entity != source);
    }

    public static List<LivingEntity> nearbyEnemies(ServerPlayer source, double radius) {
        return nearby(source, radius).stream()
                .filter(entity -> isEnemy(source, entity))
                .sorted(Comparator.comparingDouble(source::distanceToSqr))
                .toList();
    }

    public static List<LivingEntity> nearbyAllies(ServerPlayer source, double radius) {
        return nearby(source, radius).stream()
                .filter(entity -> isAlly(source, entity))
                .sorted(Comparator.comparingDouble(source::distanceToSqr))
                .toList();
    }
}
