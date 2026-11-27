package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.ring.ArdaRing;
import com.fizik.ardalegacy.ring.RingTier;
import com.fizik.ardalegacy.role.SpecialRole;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import java.util.List;
import java.util.Optional;

/**
 * Handles the one worn lesser Ring of Power in the Curios ring slot.
 *
 * <p>A mortal Ring worn by a Nazgûl is a permanent identity: it cannot be
 * taken off, dropped or lost on death. Only an administrator can unbind it.</p>
 */
public final class RingEquipment {
    private static final int EFFECT_DURATION = 80;
    private static final String RING_SLOT = "ring";

    private RingEquipment() {
    }

    /** Called by Curios when a ring enters the ring slot. */
    static void onCurioEquipped(ServerPlayer player, ArdaRing ring, boolean fromUse) {
        RaceData data = RaceCapability.get(player);
        if (data == null || ring == null || !canUse(data, ring)) {
            return;
        }
        if (data.getNazgulRing() != null && !ring.id().equals(data.getNazgulRing())) {
            return;
        }

        boolean wasEquipped = ring.id().equals(data.getEquippedRing());
        data.setEquippedRing(ring.id());
        if (ring.tier() == RingTier.MAN) {
            data.setNazgulRing(ring.id());
            data.setWitchKing(ring.isWitchKingRing());
            if (fromUse && !wasEquipped) {
                player.displayClientMessage(Component.translatable(
                        "message.ardalegacy.ring.identity",
                        Component.translatable(ring.translationKey())), false);
            }
        } else if (fromUse && !wasEquipped) {
            player.displayClientMessage(Component.translatable(
                    "message.ardalegacy.ring.equipped",
                    Component.translatable(ring.translationKey())), true);
        }
        apply(player, ring);
    }

    /** Called by Curios when a ring leaves the ring slot. */
    static void onCurioUnequipped(ServerPlayer player, ArdaRing ring, boolean fromUse) {
        RaceData data = RaceCapability.get(player);
        if (data == null || ring == null || !ring.id().equals(data.getEquippedRing())) {
            return;
        }
        data.setEquippedRing(null);
        if (ring.tier() == RingTier.MAN) {
            data.setNazgulRing(null);
            data.setWitchKing(false);
        }
        removeEffects(player, ring);
        if (fromUse) {
            player.displayClientMessage(Component.translatable(
                    "message.ardalegacy.ring.unequipped",
                    Component.translatable(ring.translationKey())), true);
        }
    }

    /** Curios validation: only one of our rings, and only a Nazgûl for the Nine. */
    static boolean canEquip(Player player, ArdaRing ring) {
        RaceData data = RaceCapability.get(player);
        if (data == null || ring == null || !canUse(data, ring)) {
            return false;
        }
        if (ring.id().equals(data.getEquippedRing())) {
            return true;
        }
        if (data.getNazgulRing() != null) {
            return false;
        }
        return !hasOtherRing(player, ring);
    }

    /** Curios validation: a bound Nazgûl ring can never leave the slot. */
    static boolean canUnequip(Player player, ArdaRing ring) {
        RaceData data = RaceCapability.get(player);
        return data != null && data.getNazgulRing() == null;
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
            if (ring == null || !canUse(data, ring)) {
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
        if (!canUse(data, ring) || !hasRing(player, ring)) {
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
        ArdaRing ring = ArdaRing.byId(data.getEquippedRing());
        data.setEquippedRing(null);
        data.setNazgulRing(null);
        data.setWitchKing(false);
        if (ring != null) {
            removeEffects(player, ring);
        }
    }

    /** Admin command: unlock the Nazgûl identity and take the ring out of the Curios slot. */
    public static boolean unbind(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getNazgulRing() == null) {
            return false;
        }
        ArdaRing ring = ArdaRing.byId(data.getNazgulRing());
        clear(player);
        ItemStack removed = takeRingFromCurios(player, ring);
        if (removed != null && !removed.isEmpty() && !player.getInventory().add(removed)) {
            player.drop(removed, false);
        }
        return true;
    }

    private static ItemStack takeRingFromCurios(ServerPlayer player, ArdaRing ring) {
        Optional<ICuriosItemHandler> optional = CuriosApi.getCuriosInventory(player).resolve();
        if (optional.isEmpty() || ring == null) {
            return ItemStack.EMPTY;
        }
        ICuriosItemHandler handler = optional.get();
        Optional<? extends top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler> stacks =
                handler.getStacksHandler(RING_SLOT);
        if (stacks.isEmpty()) {
            return ItemStack.EMPTY;
        }
        for (int i = 0; i < stacks.get().getSlots(); i++) {
            ItemStack stack = stacks.get().getStacks().getStackInSlot(i);
            if (stack.is(ringItem(ring))) {
                ItemStack copy = stack.copy();
                copy.setCount(1);
                handler.setEquippedCurio(RING_SLOT, i, ItemStack.EMPTY);
                return copy;
            }
        }
        return ItemStack.EMPTY;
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
            restoreFromCurios(player);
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

        if (!hasCurioRing(player, ring) && player.isAlive()) {
            ItemStack stack = takeRingFromInventory(player, ring);
            if (stack == null) {
                stack = new ItemStack(ringItem(ring));
            }
            if (!equipCurio(player, ring, stack) && !player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
        apply(player, ring);
    }

    /** Re-discovers a normal ring that survived in the Curios slot. */
    private static void restoreFromCurios(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getEquippedRing() != null) {
            return;
        }
        CuriosApi.getCuriosInventory(player).resolve().ifPresent(handler ->
                handler.findFirstCurio(stack -> stack.getItem() instanceof RingItem)
                        .ifPresent(found -> {
                            if (found.stack().getItem() instanceof RingItem item) {
                                data.setEquippedRing(item.ring().id());
                                apply(player, item.ring());
                            }
                        }));
    }

    public static boolean isBoundRing(RaceData data, ItemStack stack) {
        if (data == null || data.getNazgulRing() == null || stack.isEmpty()) {
            return false;
        }
        ArdaRing ring = ArdaRing.byId(data.getNazgulRing());
        return ring != null && stack.is(ringItem(ring));
    }

    static boolean isBound(RaceData data) {
        return data != null && data.getNazgulRing() != null;
    }

    public static boolean canUse(RaceData data, ArdaRing ring) {
        if (data == null || ring == null) {
            return false;
        }
        return ring.tier() != RingTier.MAN || data.getSpecialRole() == SpecialRole.NAZGUL;
    }

    /** True when another of our rings is already in a Curios ring slot. */
    static boolean hasOtherRing(Player player, ArdaRing ring) {
        Optional<ICuriosItemHandler> optional = CuriosApi.getCuriosInventory(player).resolve();
        if (optional.isEmpty()) {
            return false;
        }
        RaceData data = RaceCapability.get(player);
        String equipped = data == null ? null : data.getEquippedRing();
        return optional.get().findFirstCurio(stack ->
                stack.getItem() instanceof RingItem item
                        && (equipped == null || !item.ring().id().equals(equipped))).isPresent();
    }

    private static boolean hasRing(Player player, ArdaRing ring) {
        return hasCurioRing(player, ring) || findInventoryRing(player, ring) != null;
    }

    private static boolean hasCurioRing(Player player, ArdaRing ring) {
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.isEquipped(stack -> stack.is(ringItem(ring))))
                .orElse(false);
    }

    private static ItemStack findInventoryRing(Player player, ArdaRing ring) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ringItem(ring))) {
                return stack;
            }
        }
        return player.getOffhandItem().is(ringItem(ring)) ? player.getOffhandItem() : null;
    }

    private static ItemStack takeRingFromInventory(Player player, ArdaRing ring) {
        ItemStack stack = findInventoryRing(player, ring);
        if (stack == null) {
            return null;
        }
        ItemStack copy = stack.copy();
        copy.setCount(1);
        stack.shrink(1);
        return copy;
    }

    private static boolean equipCurio(ServerPlayer player, ArdaRing ring, ItemStack stack) {
        Optional<ICuriosItemHandler> optional = CuriosApi.getCuriosInventory(player).resolve();
        if (optional.isEmpty()) {
            return false;
        }
        ICuriosItemHandler handler = optional.get();
        Optional<? extends top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler> stacks =
                handler.getStacksHandler(RING_SLOT);
        if (stacks.isEmpty()) {
            return false;
        }
        for (int i = 0; i < stacks.get().getSlots(); i++) {
            if (stacks.get().getStacks().getStackInSlot(i).isEmpty()) {
                handler.setEquippedCurio(RING_SLOT, i, stack);
                onCurioEquipped(player, ring, false);
                return true;
            }
        }
        return false;
    }

    private static void apply(ServerPlayer player, ArdaRing ring) {
        for (MobEffectInstance effect : effects(ring)) {
            player.addEffect(effect);
        }
    }

    private static void removeEffects(ServerPlayer player, ArdaRing ring) {
        for (MobEffectInstance effect : effects(ring)) {
            player.removeEffect(effect.getEffect());
        }
    }

    private static MobEffectInstance effect(MobEffect effect, int amplifier) {
        return new MobEffectInstance(effect, EFFECT_DURATION, amplifier, true, false, true);
    }

    private static Item ringItem(ArdaRing ring) {
        return BuiltInRegistries.ITEM.get(new ResourceLocation("ardalegacy", ring.id()));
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
