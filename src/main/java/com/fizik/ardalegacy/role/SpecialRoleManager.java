package com.fizik.ardalegacy.role;

import com.fizik.ardalegacy.dominion.Targeting;
import com.fizik.ardalegacy.network.ArdaNetwork;
import com.fizik.ardalegacy.network.S2CSpecialRoleSync;
import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import com.fizik.ardalegacy.race.RaceManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Server-side rules and effects for admin-only special roles.
 */
public final class SpecialRoleManager {
    private static final String[] ATTRIBUTE_KEYS = {"max_health", "attack_damage"};

    private SpecialRoleManager() {
    }

    public enum AssignmentResult {
        OK,
        SAME_ROLE,
        FULL,
        INCOMPATIBLE_RACE,
        NO_RACE
    }

    public static AssignmentResult assign(ServerPlayer player, SpecialRole role) {
        RaceData data = RaceCapability.get(player);
        if (data == null || role == null) {
            return AssignmentResult.NO_RACE;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return AssignmentResult.NO_RACE;
        }
        SpecialRoleData slots = SpecialRoleData.get(server);
        if (slots.get(player.getUUID()) == role) {
            data.setSpecialRole(role);
            return AssignmentResult.SAME_ROLE;
        }
        if (role.forcedRace() == null) {
            if (data.getRace() == null) {
                return AssignmentResult.NO_RACE;
            }
            if (!role.isCompatible(data.getRace())) {
                return AssignmentResult.INCOMPATIBLE_RACE;
            }
        }
        if (!slots.assign(player.getUUID(), role)) {
            return AssignmentResult.FULL;
        }
        data.setSpecialRole(role);
        if (role == SpecialRole.DARK_LORD) {
            data.setRingCorruption(0);
            data.setRingCorruptionUpdatedAt(0);
        }
        Race forced = role.forcedRace();
        if (forced != null && data.getRace() != forced) {
            RaceManager.setRace(player, forced, true);
        } else {
            applyAttributes(player);
        }
        sync(player);
        return AssignmentResult.OK;
    }

    /**
     * Clears the global slot and the player's mirror. Safe to call for admin
     * resets; it does not touch the player's race.
     */
    public static boolean clear(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        MinecraftServer server = player.getServer();
        if (data == null) {
            return false;
        }
        SpecialRole previous = data.getSpecialRole();
        if (server != null) {
            SpecialRole stored = SpecialRoleData.get(server).clear(player.getUUID());
            if (stored != null) {
                previous = stored;
            }
        }
        data.setSpecialRole(null);
        removeAttributes(player);
        sync(player);
        return previous != null;
    }

    /**
     * Re-reads the authoritative slot from world data on login/respawn.
     */
    public static void restore(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        MinecraftServer server = player.getServer();
        if (data == null || server == null) {
            return;
        }
        data.setSpecialRole(SpecialRoleData.get(server).get(player.getUUID()));
    }

    public static SpecialRole role(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        return data == null ? null : data.getSpecialRole();
    }

    public static int count(ServerPlayer player, SpecialRole role) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return 0;
        }
        return SpecialRoleData.get(server).count(role);
    }

    public static void sync(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        MinecraftServer server = player.getServer();
        SpecialRoleData slots = server == null ? null : SpecialRoleData.get(server);
        SpecialRole role = data.getSpecialRole();
        ArdaNetwork.sendToPlayer(player, new S2CSpecialRoleSync(
                role == null ? null : role.id(),
                slots == null ? 0 : slots.count(SpecialRole.NAZGUL),
                slots == null ? 0 : slots.count(SpecialRole.DARK_LORD),
                slots == null ? 0 : slots.count(SpecialRole.ISTARI)));
    }

    public static void applyAttributes(ServerPlayer player) {
        removeRoleModifiers(player);
        SpecialRole role = role(player);
        if (role == null) {
            return;
        }
        switch (role) {
            case DARK_LORD -> {
                add(player, Attributes.MAX_HEALTH, role, "max_health", 10.0,
                        AttributeModifier.Operation.ADDITION);
                add(player, Attributes.ATTACK_DAMAGE, role, "attack_damage", 4.0,
                        AttributeModifier.Operation.ADDITION);
            }
            case ISTARI -> add(player, Attributes.MAX_HEALTH, role, "max_health", 4.0,
                    AttributeModifier.Operation.ADDITION);
            default -> {
            }
        }
    }

    public static void removeAttributes(ServerPlayer player) {
        removeRoleModifiers(player);
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    public static void tick(ServerPlayer player) {
        SpecialRole role = role(player);
        if (role == null) {
            return;
        }
        long gameTime = player.serverLevel().getGameTime();
        switch (role) {
            case NAZGUL -> {
                ensure(player, MobEffects.NIGHT_VISION, 300, 0, false, false);
                ensure(player, MobEffects.WATER_BREATHING, 100, 0, true, false);
                ensure(player, MobEffects.DAMAGE_RESISTANCE, 100, 0, true, false);
                ensure(player, MobEffects.MOVEMENT_SPEED, 100, 0, true, false);
                if (player.level().isDay() && player.level().canSeeSky(player.blockPosition())) {
                    ensure(player, MobEffects.WEAKNESS, 100, 0, true, false);
                }
            }
            case DARK_LORD -> {
                ensure(player, MobEffects.DAMAGE_RESISTANCE, 100, 0, true, false);
                ensure(player, MobEffects.FIRE_RESISTANCE, 100, 0, true, false);
                if (gameTime % 20 == 0) {
                    for (LivingEntity enemy : Targeting.nearbyEnemies(player, 12)) {
                        enemy.addEffect(new MobEffectInstance(
                                MobEffects.WEAKNESS, 100, 0, true, false));
                    }
                    for (ServerPlayer other : player.server.getPlayerList().getPlayers()) {
                        if (other == player || other.distanceToSqr(player) > 64 * 64) {
                            continue;
                        }
                        if (role(other) == SpecialRole.NAZGUL) {
                            other.addEffect(new MobEffectInstance(
                                    MobEffects.GLOWING, 100, 0, true, false));
                        }
                    }
                }
            }
            case ISTARI -> {
                ensure(player, MobEffects.NIGHT_VISION, 300, 0, false, false);
                ensure(player, MobEffects.SLOW_FALLING, 100, 0, true, false);
                ensure(player, MobEffects.WATER_BREATHING, 100, 0, true, false);
                if (gameTime % 40 == 0) {
                    for (LivingEntity ally : Targeting.nearbyAllies(player, 8)) {
                        ally.addEffect(new MobEffectInstance(
                                MobEffects.REGENERATION, 60, 0, true, false));
                    }
                }
            }
        }
    }

    public static boolean useAbility(ServerPlayer player, SpecialRoleAbility ability) {
        return switch (ability) {
            case TERROR -> terror(player);
            case WIZARDS_COUNSEL -> wizardsCounsel(player);
        };
    }

    private static boolean terror(ServerPlayer player) {
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, 8)) {
            enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 0, false, true));
            enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 0, false, true));
        }
        player.serverLevel().sendParticles(ParticleTypes.SOUL,
                player.getX(), player.getY() + 1.0, player.getZ(), 30, 2.0, 1.0, 2.0, 0.02);
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WITHER_HURT, SoundSource.PLAYERS, 0.8f, 0.7f);
        return true;
    }

    private static boolean wizardsCounsel(ServerPlayer player) {
        for (LivingEntity ally : Targeting.nearbyAllies(player, 10)) {
            ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 240, 0, false, true));
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 0, false, true));
        }
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, 10)) {
            enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 240, 0, false, true));
        }
        player.serverLevel().sendParticles(ParticleTypes.END_ROD,
                player.getX(), player.getY() + 1.0, player.getZ(), 40, 2.0, 1.0, 2.0, 0.05);
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8f, 1.4f);
        return true;
    }

    private static void ensure(ServerPlayer player, MobEffect effect, int duration, int amplifier,
                               boolean ambient, boolean particles) {
        MobEffectInstance current = player.getEffect(effect);
        if (current == null || current.getDuration() < 40) {
            player.addEffect(new MobEffectInstance(
                    effect, duration, amplifier, ambient, particles));
        }
    }

    private static void removeRoleModifiers(ServerPlayer player) {
        for (SpecialRole role : SpecialRole.values()) {
            for (String key : ATTRIBUTE_KEYS) {
                AttributeInstance instance = player.getAttribute(attributeFor(key));
                if (instance != null) {
                    instance.removeModifier(modifierId(role, key));
                }
            }
        }
    }

    private static void add(ServerPlayer player, Attribute attribute, SpecialRole role, String key,
                            double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        UUID id = modifierId(role, key);
        instance.removeModifier(id);
        instance.addTransientModifier(new AttributeModifier(
                id, "ardalegacy.role." + role.id() + "." + key, amount, operation));
    }

    private static Attribute attributeFor(String key) {
        return key.equals("max_health") ? Attributes.MAX_HEALTH : Attributes.ATTACK_DAMAGE;
    }

    private static UUID modifierId(SpecialRole role, String key) {
        return UUID.nameUUIDFromBytes(("ardalegacy:role/" + role.id() + "/" + key)
                .getBytes(StandardCharsets.UTF_8));
    }
}
