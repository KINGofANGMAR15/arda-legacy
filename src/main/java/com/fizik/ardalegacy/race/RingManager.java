package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.config.ArdaConfig;
import com.fizik.ardalegacy.dominion.DominionManager;
import com.fizik.ardalegacy.dominion.Targeting;
import com.fizik.ardalegacy.item.ArdaItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class RingManager {
    private static final UUID RING_ATTACK =
            UUID.nameUUIDFromBytes("ardalegacy:ring_attack".getBytes(StandardCharsets.UTF_8));

    private RingManager() {
    }

    public static RingMode modeFor(Race race) {
        if (race == null) {
            return null;
        }
        return race == Race.MAIA ? RingMode.MAIA_POWER : RingMode.STEALTH;
    }

    public static boolean toggle(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (!ArdaConfig.enableRaces() || data == null || data.getRace() == null) {
            player.displayClientMessage(Component.translatable("message.ardalegacy.race.required"), true);
            return false;
        }
        if (player.getCooldowns().isOnCooldown(ArdaItems.ONE_RING.get())) {
            return false;
        }
        if (!isRingInInventory(player)) {
            player.displayClientMessage(Component.translatable("message.ardalegacy.ring.not_held"), true);
            return false;
        }
        if (data.isRingActive()) {
            deactivate(player);
            player.displayClientMessage(Component.translatable("message.ardalegacy.ring.off"), true);
        } else {
            data.setRingActive(true);
            activate(player);
            player.displayClientMessage(Component.translatable("message.ardalegacy.ring.on"), true);
        }
        player.getCooldowns().addCooldown(ArdaItems.ONE_RING.get(), 20);
        RaceManager.sync(player);
        return true;
    }

    public static void activate(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getRace() == null) {
            return;
        }
        RingMode mode = modeFor(data.getRace());
        if (mode == null) {
            return;
        }
        data.setRingActive(true);
        data.setRingMode(mode.id());
        applyEffects(player, mode);
        if (mode == RingMode.MAIA_POWER) {
            addAttackModifier(player);
        }
    }

    public static void deactivate(ServerPlayer player) {
        removeEffects(player);
        removeAttackModifier(player);
        DominionManager.releaseAll(player);
        RaceData data = RaceCapability.get(player);
        if (data != null) {
            data.setRingActive(false);
            data.setRingMode(null);
        }
    }

    public static void tick(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null || !data.isRingActive()) {
            return;
        }
        if (data.getRace() == null || !isRingInInventory(player)) {
            deactivate(player);
            RaceManager.sync(player);
            return;
        }
        RingMode mode = modeFor(data.getRace());
        if (mode == null) {
            deactivate(player);
            return;
        }
        if (!mode.id().equals(data.getRingMode())) {
            deactivate(player);
            data.setRingActive(true);
            activate(player);
            RaceManager.sync(player);
        }
        applyEffects(player, mode);
        if (mode == RingMode.MAIA_POWER) {
            addAttackModifier(player);
            for (LivingEntity enemy : Targeting.nearbyEnemies(player, 8.0)) {
                enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
            }
        } else {
            HearingManager.tick(player);
        }
    }

    public static boolean isRingInInventory(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ArdaItems.ONE_RING.get())) {
                return true;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.is(ArdaItems.ONE_RING.get())) {
                return true;
            }
        }
        return false;
    }

    private static void applyEffects(ServerPlayer player, RingMode mode) {
        if (mode == RingMode.MAIA_POWER) {
            add(player, MobEffects.DAMAGE_BOOST, 2);
            add(player, MobEffects.DAMAGE_RESISTANCE, 1);
            add(player, MobEffects.REGENERATION, 0);
            add(player, MobEffects.FIRE_RESISTANCE, 0);
            add(player, MobEffects.MOVEMENT_SPEED, 1);
        } else {
            add(player, MobEffects.INVISIBILITY, 0);
            add(player, MobEffects.MOVEMENT_SPEED, 1);
        }
    }

    private static void add(ServerPlayer player, MobEffect effect, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, 60, amplifier, true, false));
    }

    private static void removeEffects(ServerPlayer player) {
        player.removeEffect(MobEffects.INVISIBILITY);
        player.removeEffect(MobEffects.MOVEMENT_SPEED);
        player.removeEffect(MobEffects.DAMAGE_BOOST);
        player.removeEffect(MobEffects.DAMAGE_RESISTANCE);
        player.removeEffect(MobEffects.REGENERATION);
        player.removeEffect(MobEffects.FIRE_RESISTANCE);
    }

    private static void addAttackModifier(ServerPlayer player) {
        AttributeInstance attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack == null) {
            return;
        }
        attack.removeModifier(RING_ATTACK);
        attack.addTransientModifier(new AttributeModifier(
                RING_ATTACK,
                "ardalegacy.ring_attack",
                6.0 * ArdaConfig.ringPowerMultiplier(),
                AttributeModifier.Operation.ADDITION));
    }

    private static void removeAttackModifier(ServerPlayer player) {
        AttributeInstance attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) {
            attack.removeModifier(RING_ATTACK);
        }
    }
}
