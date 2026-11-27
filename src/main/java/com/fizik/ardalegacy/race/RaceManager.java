package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.artifact.ArtifactManager;
import com.fizik.ardalegacy.config.ArdaConfig;
import com.fizik.ardalegacy.dominion.DominionManager;
import com.fizik.ardalegacy.kingdom.KingdomManager;
import com.fizik.ardalegacy.network.ArdaNetwork;
import com.fizik.ardalegacy.network.S2COpenRaceScreen;
import com.fizik.ardalegacy.network.S2CPlayerRaceSync;
import com.fizik.ardalegacy.network.S2CRaceSync;
import com.fizik.ardalegacy.quest.QuestManager;
import com.fizik.ardalegacy.ring.RingEquipment;
import com.fizik.ardalegacy.role.SpecialRoleManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class RaceManager {
    private static final String[] ATTRIBUTE_KEYS = {
            "max_health", "attack_damage", "movement_speed", "armor",
            "armor_toughness", "attack_speed", "luck", "knockback_resistance"
    };
    private static final Map<UUID, Integer> OPEN_DELAY = new HashMap<>();

    private RaceManager() {
    }

    public static boolean canChangeRace(RaceData data, long gameTime, long cooldownTicks) {
        if (!data.isChosen()) {
            return true;
        }
        return gameTime - data.getLastRaceChange() >= cooldownTicks;
    }

    public static boolean chooseRace(ServerPlayer player, String raceId) {
        if (!ArdaConfig.enableRaces()) {
            return false;
        }
        Race race = Race.byId(raceId);
        RaceData data = RaceCapability.get(player);
        if (race == null || !race.selectable() || data == null) {
            return false;
        }
        long gameTime = player.serverLevel().getGameTime();
        if (!canChangeRace(data, gameTime, ArdaConfig.raceChangeCooldownSeconds() * 20L)) {
            return false;
        }
        setRace(player, race, false);
        return true;
    }

    public static void setRace(ServerPlayer player, Race race, boolean bypassCooldown) {
        RaceData data = RaceCapability.get(player);
        if (data == null || race == null) {
            return;
        }
        if (data.isRingActive()) {
            RingManager.deactivate(player);
        }
        Race old = data.getRace();
        if (old != null) {
            removeModifiersFor(player, old);
        }
        TimedAttributes.clear(player);
        data.setRace(race);
        data.setChosen(true);
        data.setLastRaceChange(player.serverLevel().getGameTime());
        data.setBearFormUntil(0);
        data.setLifestealUntil(0);
        data.setFallImmuneUntil(0);
        applyAttributes(player);
        tick(player);
        player.refreshDimensions();
        sync(player);
        broadcastRace(player);
    }

    public static void resetRace(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        if (data.isRingActive()) {
            RingManager.deactivate(player);
        }
        SpecialRoleManager.clear(player);
        RingEquipment.clear(player);
        data.setFairForm(false);
        data.setSpiritForm(false);
        data.setWitchKing(false);
        data.setMorgulDecay(false);
        data.setAppearance(Appearance.NORMAL);
        TimedAttributes.clear(player);
        removeAttributes(player);
        data.setRace(null);
        data.setChosen(false);
        data.setRingActive(false);
        data.setRingMode(null);
        data.setRingCorruption(0);
        data.setRingCorruptionUpdatedAt(0);
        data.setRingWrathReadyAt(0);
        data.setRingCallReadyAt(0);
        data.setRingAbilityReadyAt(0);
        data.setRaceAbilityReadyAt(0);
        data.setBearFormUntil(0);
        data.setLifestealUntil(0);
        data.setFallImmuneUntil(0);
        DominionManager.releaseAll(player);
        player.refreshDimensions();
        sync(player);
        broadcastRace(player);
    }

    public static void onLogin(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        SpecialRoleManager.restore(player);
        RingEquipment.restoreBoundRing(player);
        if (data.getRace() != null) {            applyAttributes(player);
            tick(player);
            player.refreshDimensions();
        }
        if (data.isRingActive()
                && (data.getRace() == null || !RingManager.isRingInInventory(player))) {
            RingManager.deactivate(player);
        }
        sync(player);
        broadcastRace(player);
        sendAllRacesTo(player);
        if (!data.isChosen()) {
            OPEN_DELAY.put(player.getUUID(), 4);
        }
    }

    public static void onRespawn(ServerPlayer player) {
        onLogin(player);
    }

    public static void sync(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        String raceId = data.getRace() == null ? null : data.getRace().id();
        ArdaNetwork.sendToPlayer(player, new S2CRaceSync(
                raceId,
                data.getAppearance().id(),
                data.isChosen(),
                data.isRingActive(),
                data.getRingMode(),
                data.getRingCorruption(),
                data.getRaceAbilityReadyAt(),
                data.getBearFormUntil(),
                player.serverLevel().getGameTime()));
        SpecialRoleManager.sync(player);
        KingdomManager.sync(player);
        QuestManager.sync(player);
    }

    public static void openScreen(ServerPlayer player) {
        ArdaNetwork.sendToPlayer(player, new S2COpenRaceScreen());
    }

    public static void broadcastRace(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        String raceId = data.getRace() == null ? null : data.getRace().id();
        ArdaNetwork.sendToAll(new S2CPlayerRaceSync(
                player.getUUID(), raceId, data.getAppearance().id(),
                data.getBearFormUntil(), player.serverLevel().getGameTime()));
    }

    public static void sendAllRacesTo(ServerPlayer newcomer) {
        MinecraftServer server = newcomer.getServer();
        if (server == null) {
            return;
        }
        long gameTime = newcomer.serverLevel().getGameTime();
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            RaceData data = RaceCapability.get(other);
            if (data == null) {
                continue;
            }
            String raceId = data.getRace() == null ? null : data.getRace().id();
            ArdaNetwork.sendToPlayer(newcomer, new S2CPlayerRaceSync(
                    other.getUUID(), raceId, data.getAppearance().id(),
                    data.getBearFormUntil(), gameTime));
        }
    }

    public static void tick(ServerPlayer player) {
        if (!ArdaConfig.enableRaces() || player.tickCount % 10 != 0) {
            return;
        }
        Integer delay = OPEN_DELAY.get(player.getUUID());
        if (delay != null) {
            if (delay <= 1) {
                OPEN_DELAY.remove(player.getUUID());
                openScreen(player);
            } else {
                OPEN_DELAY.put(player.getUUID(), delay - 1);
            }
        }
        QuestManager.tick(player);
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getRace() == null) {
            return;
        }
        if (data.getRace() == Race.BEORNING && data.getBearFormUntil() > 0
                && data.getBearFormUntil() <= player.serverLevel().getGameTime()) {
            data.setBearFormUntil(0);
            player.refreshDimensions();
        }
        for (RaceEffect effect : RaceDefinitions.get(data.getRace()).passiveEffects()) {
            MobEffectInstance current = player.getEffect(effect.effect());
            if (current == null || current.getDuration() < 20) {
                player.addEffect(new MobEffectInstance(
                        effect.effect(), 60, effect.amplifier(), effect.ambient(), effect.showParticles()));
            }
        }
        if (data.getRace() == Race.TROLL && ArdaConfig.trollSunlightWeakness()
                && player.level().isDay() && player.level().canSeeSky(player.blockPosition())) {
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));
        }
        TimedAttributes.tick(player);
        SpecialRoleManager.tick(player);
        KingdomManager.tick(player);
        ArtifactManager.tick(player);
        RingEquipment.tick(player);
        AppearanceManager.tick(player);
        com.fizik.ardalegacy.morgul.MorgulDecayManager.tick(player);
        if (player.tickCount % 20 == 0) {
            RingManager.tick(player);
        }
    }

    public static void applyAttributes(ServerPlayer player) {
        ArtifactManager.applyAttributes(player);
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getRace() == null) {
            return;
        }
        Race race = data.getRace();
        RaceDefinition definition = RaceDefinitions.get(race);
        removeModifiersFor(player, race);
        add(player, Attributes.MAX_HEALTH, race, "max_health",
                definition.maxHealthBonus(), AttributeModifier.Operation.ADDITION);
        add(player, Attributes.ATTACK_DAMAGE, race, "attack_damage",
                definition.attackDamageBonus(), AttributeModifier.Operation.ADDITION);
        add(player, Attributes.MOVEMENT_SPEED, race, "movement_speed",
                definition.movementSpeedMultiplier() - 1.0D, AttributeModifier.Operation.MULTIPLY_BASE);
        add(player, Attributes.ARMOR, race, "armor",
                definition.armorBonus(), AttributeModifier.Operation.ADDITION);
        add(player, Attributes.ARMOR_TOUGHNESS, race, "armor_toughness",
                definition.armorToughnessBonus(), AttributeModifier.Operation.ADDITION);
        add(player, Attributes.ATTACK_SPEED, race, "attack_speed",
                definition.attackSpeedBonus(), AttributeModifier.Operation.ADDITION);
        add(player, Attributes.LUCK, race, "luck",
                definition.luckBonus(), AttributeModifier.Operation.ADDITION);
        add(player, Attributes.KNOCKBACK_RESISTANCE, race, "knockback_resistance",
                definition.knockbackResistanceBonus(), AttributeModifier.Operation.ADDITION);
        SpecialRoleManager.applyAttributes(player);
        KingdomManager.applyAttributes(player);
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        } else if (shouldTopUpHealth(player.getHealth(), player.getMaxHealth(),
                definition.maxHealthBonus())) {
            player.setHealth(player.getMaxHealth());
        }
    }

    public static boolean shouldTopUpHealth(float current, float max, double bonus) {
        return bonus > 0.0D && current < max
                && Math.abs(current - (max - (float) bonus)) < 0.01f;
    }

    public static void removeAttributes(ServerPlayer player) {
        for (Race race : Race.values()) {
            removeModifiersFor(player, race);
        }
        SpecialRoleManager.removeAttributes(player);
        KingdomManager.removeAttributes(player);
        ArtifactManager.removeAttributes(player);
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void removeModifiersFor(ServerPlayer player, Race race) {
        for (String key : ATTRIBUTE_KEYS) {
            AttributeInstance instance = player.getAttribute(attributeFor(key));
            if (instance != null) {
                instance.removeModifier(modifierId(race, key));
            }
        }
    }

    private static void add(ServerPlayer player, Attribute attribute, Race race, String key,
                            double amount, AttributeModifier.Operation operation) {
        if (amount == 0.0D) {
            return;
        }
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        UUID id = modifierId(race, key);
        instance.removeModifier(id);
        instance.addTransientModifier(new AttributeModifier(
                id, "ardalegacy.race." + race.id() + "." + key, amount, operation));
    }

    private static Attribute attributeFor(String key) {
        return switch (key) {
            case "max_health" -> Attributes.MAX_HEALTH;
            case "attack_damage" -> Attributes.ATTACK_DAMAGE;
            case "movement_speed" -> Attributes.MOVEMENT_SPEED;
            case "armor" -> Attributes.ARMOR;
            case "armor_toughness" -> Attributes.ARMOR_TOUGHNESS;
            case "attack_speed" -> Attributes.ATTACK_SPEED;
            case "luck" -> Attributes.LUCK;
            default -> Attributes.KNOCKBACK_RESISTANCE;
        };
    }

    private static UUID modifierId(Race race, String key) {
        return UUID.nameUUIDFromBytes(("ardalegacy:race/" + race.id() + "/" + key)
                .getBytes(StandardCharsets.UTF_8));
    }
}
