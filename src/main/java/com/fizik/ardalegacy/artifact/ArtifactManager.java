package com.fizik.ardalegacy.artifact;

import com.fizik.ardalegacy.config.ArdaConfig;
import com.fizik.ardalegacy.dominion.Targeting;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Runtime glue between Legendarium item stacks and the artifact definitions.
 */
public final class ArtifactManager {
    private static final Map<UUID, Set<ResourceLocation>> APPLIED = new HashMap<>();
    private static final Map<UUID, Long> LAST_USE = new HashMap<>();

    private ArtifactManager() {
    }

    public static boolean activate(ServerPlayer player, ItemStack stack,
                                   ArtifactDefinition definition) {
        if (!ArdaConfig.artifactActivesEnabled()) {
            player.displayClientMessage(
                    Component.translatable("message.ardalegacy.artifact.disabled"), true);
            return false;
        }
        if (stack.isEmpty() || !definition.item().equals(
                BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
            return false;
        }
        if (!ItemStack.isSameItem(player.getMainHandItem(), stack)) {
            return false;
        }
        RaceData data = RaceCapability.get(player);
        if (data == null || player.isUsingItem()) {
            return false;
        }
        long now = player.serverLevel().getGameTime();
        long readyAt = data.getArtifactCooldowns().getOrDefault(definition.item(), 0L);
        if (readyAt > now) {
            long seconds = Math.max(1L, (readyAt - now + 19L) / 20L);
            player.displayClientMessage(Component.translatable(
                    "message.ardalegacy.artifact.cooldown", seconds), true);
            return false;
        }
        Long last = LAST_USE.get(player.getUUID());
        if (last != null && now - last < 12L) {
            return false;
        }
        if (!ArtifactAbilities.activate(player, definition)) {
            return false;
        }

        int cooldown = cooldownTicks(player, definition);
        data.setArtifactCooldown(definition.item(), now + cooldown);
        LAST_USE.put(player.getUUID(), now);
        player.getCooldowns().addCooldown(stack.getItem(), Math.min(20, cooldown));
        player.displayClientMessage(Component.translatable(
                "message.ardalegacy.artifact.activated",
                Component.translatable(definition.abilityTranslationKey())), true);
        return true;
    }

    public static int cooldownTicks(ServerPlayer player, ArtifactDefinition definition) {
        double multiplier = ArdaConfig.artifactCooldownMultiplier();
        if (isFavored(player, definition)) {
            multiplier *= ArdaConfig.favoredRaceCooldownMultiplier();
        }
        return Math.max(1, (int) Math.ceil(definition.cooldownTicks() * multiplier));
    }

    public static boolean isFavored(ServerPlayer player, ArtifactDefinition definition) {
        if (definition.favored().isEmpty()) {
            return false;
        }
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return false;
        }
        if (data.getSpecialRole() != null
                && definition.favored().equals(data.getSpecialRole().id())) {
            return true;
        }
        return data.getRace() != null
                && definition.favored().equals(data.getRace().id());
    }

    /** Reconciles passive attribute modifiers with the items in both hands. */
    public static void refreshPassives(ServerPlayer player) {
        Set<ResourceLocation> held = ArdaConfig.artifactPassivesEnabled()
                ? heldArtifacts(player) : Set.of();
        Set<ResourceLocation> previous = APPLIED.getOrDefault(player.getUUID(), Set.of());
        if (previous.equals(held)) {
            return;
        }
        for (ResourceLocation id : previous) {
            if (!held.contains(id)) {
                ArtifactDefinition definition = ArtifactRegistry.find(id);
                if (definition != null) {
                    removeModifiers(player, definition);
                }
            }
        }
        for (ResourceLocation id : held) {
            if (!previous.contains(id)) {
                ArtifactDefinition definition = ArtifactRegistry.find(id);
                if (definition != null) {
                    addModifiers(player, definition);
                }
            }
        }
        APPLIED.put(player.getUUID(), new HashSet<>(held));
    }

    public static void applyAttributes(ServerPlayer player) {
        APPLIED.remove(player.getUUID());
        refreshPassives(player);
    }

    public static void removeAttributes(ServerPlayer player) {
        for (ArtifactDefinition definition : ArtifactRegistry.entries().values()) {
            removeModifiers(player, definition);
        }
        APPLIED.remove(player.getUUID());
    }

    public static void clear(UUID player) {
        APPLIED.remove(player);
        LAST_USE.remove(player);
    }

    public static void tick(ServerPlayer player) {
        refreshPassives(player);
        if (!ArdaConfig.artifactPassivesEnabled()) {
            return;
        }
        long now = player.serverLevel().getGameTime();
        for (ResourceLocation id : heldArtifacts(player)) {
            ArtifactDefinition definition = ArtifactRegistry.find(id);
            if (definition == null) {
                continue;
            }
            ArtifactDefinition.Passive passive = definition.passive();
            if (passive.nightVision()) {
                ensureEffect(player, MobEffects.NIGHT_VISION, 300, 0);
            }
            if (passive.slowFalling()) {
                ensureEffect(player, MobEffects.SLOW_FALLING, 100, 0);
            }
            if (passive.haste()) {
                ensureEffect(player, MobEffects.DIG_SPEED, 100, 0);
            }
            if (passive.undeadAura() && player.tickCount % 20 == 0) {
                for (LivingEntity entity : Targeting.nearby(player, 4.0D)) {
                    if (entity.getMobType() == MobType.UNDEAD
                            && Targeting.isEnemy(player, entity)) {
                        entity.hurt(player.damageSources().magic(), 1.0F);
                    }
                }
            }
        }
    }

    /** True when either hand holds an artifact matching the predicate. */
    public static boolean holds(ServerPlayer player, Predicate<ArtifactDefinition> predicate) {
        for (ResourceLocation id : heldArtifacts(player)) {
            ArtifactDefinition definition = ArtifactRegistry.find(id);
            if (definition != null && predicate.test(definition)) {
                return true;
            }
        }
        return false;
    }

    public static Set<ResourceLocation> heldArtifacts(ServerPlayer player) {
        Set<ResourceLocation> result = new LinkedHashSet<>();
        addHeld(result, player.getMainHandItem());
        addHeld(result, player.getOffhandItem());
        return result;
    }

    private static void addHeld(Set<ResourceLocation> result, ItemStack stack) {
        ArtifactDefinition definition = ArtifactRegistry.find(stack);
        if (definition != null) {
            result.add(definition.item());
        }
    }

    private static void ensureEffect(ServerPlayer player, MobEffect effect, int duration,
                                     int amplifier) {
        MobEffectInstance current = player.getEffect(effect);
        if (current == null || current.getDuration() < 40) {
            player.addEffect(new MobEffectInstance(effect, duration, amplifier, true, false));
        }
    }

    private static void addModifiers(ServerPlayer player, ArtifactDefinition definition) {
        ArtifactDefinition.Passive passive = definition.passive();
        add(player, definition, "max_health", Attributes.MAX_HEALTH,
                passive.maxHealth(), AttributeModifier.Operation.ADDITION);
        add(player, definition, "attack", Attributes.ATTACK_DAMAGE,
                passive.attack(), AttributeModifier.Operation.ADDITION);
        add(player, definition, "armor", Attributes.ARMOR,
                passive.armor(), AttributeModifier.Operation.ADDITION);
        add(player, definition, "movement_speed", Attributes.MOVEMENT_SPEED,
                passive.movementSpeed(), AttributeModifier.Operation.MULTIPLY_BASE);
        add(player, definition, "attack_speed", Attributes.ATTACK_SPEED,
                passive.attackSpeed(), AttributeModifier.Operation.ADDITION);
        add(player, definition, "luck", Attributes.LUCK,
                passive.luck(), AttributeModifier.Operation.ADDITION);
    }

    private static void removeModifiers(ServerPlayer player, ArtifactDefinition definition) {
        for (String key : new String[]{
                "max_health", "attack", "armor", "movement_speed", "attack_speed", "luck"}) {
            AttributeInstance instance = player.getAttribute(attributeFor(key));
            if (instance != null) {
                instance.removeModifier(modifierId(definition, key));
            }
        }
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void add(ServerPlayer player, ArtifactDefinition definition, String key,
                            Attribute attribute, double amount,
                            AttributeModifier.Operation operation) {
        if (amount == 0.0D) {
            return;
        }
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        UUID id = modifierId(definition, key);
        instance.removeModifier(id);
        instance.addTransientModifier(new AttributeModifier(
                id, "ardalegacy.artifact." + definition.item().getPath() + "." + key,
                amount, operation));
    }

    private static Attribute attributeFor(String key) {
        return switch (key) {
            case "max_health" -> Attributes.MAX_HEALTH;
            case "attack" -> Attributes.ATTACK_DAMAGE;
            case "armor" -> Attributes.ARMOR;
            case "movement_speed" -> Attributes.MOVEMENT_SPEED;
            case "attack_speed" -> Attributes.ATTACK_SPEED;
            default -> Attributes.LUCK;
        };
    }

    private static UUID modifierId(ArtifactDefinition definition, String key) {
        return UUID.nameUUIDFromBytes(("ardalegacy:artifact/" + definition.item() + "/" + key)
                .getBytes(StandardCharsets.UTF_8));
    }
}
