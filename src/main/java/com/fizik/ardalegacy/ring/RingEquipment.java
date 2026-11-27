package com.fizik.ardalegacy.ring;

import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import com.fizik.ardalegacy.role.SpecialRole;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.List;

/**
 * Handles the 19 lesser Rings of Power. A player can wear one ring at a time;
 * the choice is persisted in {@link RaceData}.
 */
public final class RingEquipment {
    private static final int EFFECT_DURATION = 80;

    private RingEquipment() {
    }

    public static void toggle(ServerPlayer player, ArdaRing ring) {
        RaceData data = RaceCapability.get(player);
        if (data == null || ring == null) {
            return;
        }
        if (!canUse(data, ring)) {
            player.displayClientMessage(Component.translatable(
                    "message.ardalegacy.ring.man_only"), true);
            return;
        }
        if (ring.id().equals(data.getEquippedRing())) {
            data.setEquippedRing(null);
            player.displayClientMessage(Component.translatable(
                    "message.ardalegacy.ring.unequipped",
                    Component.translatable(ring.translationKey())), true);
            return;
        }
        data.setEquippedRing(ring.id());
        apply(player, ring);
        player.displayClientMessage(Component.translatable(
                "message.ardalegacy.ring.equipped",
                Component.translatable(ring.translationKey())), true);
    }

    public static void tick(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        ArdaRing ring = ArdaRing.byId(data.getEquippedRing());
        if (ring == null) {
            return;
        }
        if (!canUse(data, ring)) {
            data.setEquippedRing(null);
            player.displayClientMessage(Component.translatable(
                    "message.ardalegacy.ring.man_only"), true);
            return;
        }
        apply(player, ring);
    }

    public static void clear(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data != null) {
            data.setEquippedRing(null);
        }
    }

    public static void handleDeath(ServerPlayer player) {
        clear(player);
    }

    public static boolean canUse(RaceData data, ArdaRing ring) {
        return data != null && (ring.tier() != RingTier.MAN
                || data.getSpecialRole() == SpecialRole.NAZGUL);
    }

    public static List<MobEffectInstance> effects(ArdaRing ring) {
        return switch (ring) {
            case NENYA -> List.of(
                    effect(MobEffects.WATER_BREATHING, 0),
                    effect(MobEffects.DOLPHINS_GRACE, 0),
                    effect(MobEffects.DAMAGE_RESISTANCE, 0));
            case NARYA -> List.of(
                    effect(MobEffects.FIRE_RESISTANCE, 0),
                    effect(MobEffects.MOVEMENT_SPEED, 0),
                    effect(MobEffects.DIG_SPEED, 0));
            case VILYA -> List.of(
                    effect(MobEffects.REGENERATION, 0),
                    effect(MobEffects.SLOW_FALLING, 0),
                    effect(MobEffects.LUCK, 0));
            case DWARF_RUBY, DWARF_SAPPHIRE, DWARF_EMERALD, DWARF_TOPAZ,
                    DWARF_AMETHYST, DWARF_DIAMOND, DWARF_GARNET -> List.of(
                    effect(MobEffects.DIG_SPEED, 0),
                    effect(MobEffects.LUCK, 0));
            case MAN_WITCH_KING, MAN_KHAMUL, MAN_DWAR, MAN_JI_INDUR, MAN_AKHORAHIL,
                    MAN_HOARMURATH, MAN_ADUNAPHEL, MAN_REN, MAN_UVATHA -> List.of(
                    effect(MobEffects.DAMAGE_BOOST, 0),
                    effect(MobEffects.DAMAGE_RESISTANCE, 0),
                    effect(MobEffects.MOVEMENT_SPEED, 0),
                    effect(MobEffects.NIGHT_VISION, 0));
        };
    }

    private static void apply(ServerPlayer player, ArdaRing ring) {
        for (MobEffectInstance effect : effects(ring)) {
            player.addEffect(effect);
        }
    }

    private static MobEffectInstance effect(MobEffect effect, int amplifier) {
        return new MobEffectInstance(effect, EFFECT_DURATION, amplifier, true, false, true);
    }
}
