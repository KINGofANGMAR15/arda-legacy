package com.fizik.ardalegacy.ring;

import com.fizik.ardalegacy.item.ArdaItems;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import com.fizik.ardalegacy.role.SpecialRole;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Handles the one worn lesser Ring of Power.
 *
 * <p>A mortal Ring worn by a Nazgûl is a permanent identity: it cannot be
 * taken off, dropped or lost on death. Only an administrator can unbind it.</p>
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
            player.displayClientMessage(
                    Component.translatable("message.ardalegacy.ring.man_only"), true);
            return;
        }
        if (ring.tier() == RingTier.MAN && data.getNazgulRing() != null) {
            if (!ring.id().equals(data.getNazgulRing())) {
                player.displayClientMessage(Component.translatable(
                        "message.ardalegacy.ring.other_bound",
                        Component.translatable("item.ardalegacy." + data.getNazgulRing())), true);
            } else {
                player.displayClientMessage(Component.translatable(
                        "message.ardalegacy.ring.bound",
                        Component.translatable(ring.translationKey())), true);
            }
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
        if (ring.tier() == RingTier.MAN) {
            data.setNazgulRing(ring.id());
            data.setWitchKing(ring.isWitchKingRing());
            player.displayClientMessage(Component.translatable(
                    "message.ardalegacy.ring.identity",
                    Component.translatable(ring.translationKey())), false);
        } else {
            player.displayClientMessage(Component.translatable(
                    "message.ardalegacy.ring.equipped",
                    Component.translatable(ring.translationKey())), true);
        }
        apply(player, ring);
    }

    /** Called every ten ticks from RaceManager. */
    public static void tick(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        String bound = data.getNazgulRing();
        if (bound != null) {
            ArdaRing ring = ArdaRing.byId(bound);
            if (ring == null) {
                data.setNazgulRing(null);
                data.setEquippedRing(null);
                data.setWitchKing(false);
                return;
            }
            if (!canUse(data, ring)) {
                data.setNazgulRing(null);
                data.setEquippedRing(null);
                data.setWitchKing(false);
                return;
            }
            if (!ring.id().equals(data.getEquippedRing())) {
                data.setEquippedRing(ring.id());
            }
            data.setWitchKing(ring.isWitchKingRing());
            apply(player, ring);
            return;
        }
        ArdaRing ring = ArdaRing.byId(data.getEquippedRing());
        if (ring == null) {
            return;
        }
        if (!canUse(data, ring)) {
            clear(player);
            return;
        }
        apply(player, ring);
    }

    /** Fully unbinds and removes the worn ring; administrator action. */
    public static void clear(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        data.setEquippedRing(null);
        data.setNazgulRing(null);
        data.setWitchKing(false);
    }

    /** Admin command: unlock the Nazgûl identity without deleting the ring item. */
    public static boolean unbind(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getNazgulRing() == null) {
            return false;
        }
        clear(player);
        return true;
    }

    /** Death must not free a Nazgûl from the Ring. */
    public static void handleDeath(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        if (data.getNazgulRing() == null) {
            clear(player);
        }
    }

    /** Restores the physical ring after death or a lost inventory. */
    public static void restoreBoundRing(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getNazgulRing() == null) {
            return;
        }
        ArdaRing ring = ArdaRing.byId(data.getNazgulRing());
        if (ring == null) {
            clear(player);
            return;
        }
        if (data.getEquippedRing() == null) {
            data.setEquippedRing(ring.id());
        }
        data.setWitchKing(ring.isWitchKingRing());
        if (!hasRing(player, ring) && player.isAlive()) {
            ItemStack stack = new ItemStack(ArdaItems.RINGS.get(ring).get());
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
        apply(player, ring);
    }

    public static boolean isBoundRing(RaceData data, ItemStack stack) {
        if (data == null || data.getNazgulRing() == null || stack.isEmpty()) {
            return false;
        }
        ArdaRing ring = ArdaRing.byId(data.getNazgulRing());
        return ring != null && stack.is(ArdaItems.RINGS.get(ring).get());
    }

    public static boolean isBound(RaceData data) {
        return data != null && data.getNazgulRing() != null;
    }

    public static boolean canUse(RaceData data, ArdaRing ring) {
        if (data == null || ring == null) {
            return false;
        }
        return ring.tier() != RingTier.MAN || data.getSpecialRole() == SpecialRole.NAZGUL;
    }

    private static boolean hasRing(ServerPlayer player, ArdaRing ring) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ArdaItems.RINGS.get(ring).get())) {
                return true;
            }
        }
        return player.getOffhandItem().is(ArdaItems.RINGS.get(ring).get());
    }

    private static void apply(ServerPlayer player, ArdaRing ring) {
        for (MobEffectInstance effect : effects(ring)) {
            player.addEffect(effect);
        }
    }

    private static MobEffectInstance effect(MobEffect effect, int amplifier) {
        return new MobEffectInstance(effect, EFFECT_DURATION, amplifier, true, false, true);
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
            case DWARF_RUBY, DWARF_SAPPHIRE, DWARF_EMERALD,
                    DWARF_TOPAZ, DWARF_AMETHYST, DWARF_DIAMOND, DWARF_GARNET -> List.of(
                    effect(MobEffects.DIG_SPEED, 0),
                    effect(MobEffects.LUCK, 0));
            case MAN_WITCH_KING, MAN_KHAMUL, MAN_DWAR,
                    MAN_JI_INDUR, MAN_AKHORAHIL, MAN_HOARMURATH,
                    MAN_ADUNAPHEL, MAN_REN, MAN_UVATHA -> List.of(
                    effect(MobEffects.DAMAGE_BOOST, 0),
                    effect(MobEffects.DAMAGE_RESISTANCE, 0),
                    effect(MobEffects.MOVEMENT_SPEED, 0),
                    effect(MobEffects.NIGHT_VISION, 0));
        };
    }
}
