package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.gear.GearSet;
import com.fizik.ardalegacy.item.ArdaArmorItem;
import com.fizik.ardalegacy.role.SpecialRole;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Computes and applies the visible form of special-role players.
 */
public final class AppearanceManager {
    private AppearanceManager() {
    }

    public static Appearance compute(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return Appearance.NORMAL;
        }
        if (data.getSpecialRole() == SpecialRole.DARK_LORD && data.isFairForm()) {
            return Appearance.FAIR_FORM;
        }
        if (data.getSpecialRole() == SpecialRole.NAZGUL) {
            if (data.isSpiritForm()) {
                return Appearance.NAZGUL_SPIRIT;
            }
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            if (chest.getItem() instanceof ArdaArmorItem armor
                    && armor.piece().set() == GearSet.NAZGUL) {
                return Appearance.NAZGUL_CLOAK;
            }
            return Appearance.NAZGUL_INVISIBLE;
        }
        return Appearance.NORMAL;
    }

    /** Called every ten ticks from RaceManager. */
    public static void tick(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        Appearance appearance = compute(player);
        data.setAppearance(appearance);
        if (data.getSpecialRole() == SpecialRole.NAZGUL) {
            if (appearance == Appearance.NAZGUL_INVISIBLE) {
                player.addEffect(new MobEffectInstance(
                        MobEffects.INVISIBILITY, 60, 0, true, false, false));
            } else {
                player.removeEffect(MobEffects.INVISIBILITY);
            }
        }
    }

    public static void refresh(ServerPlayer player) {
        tick(player);
        RaceManager.broadcastRace(player);
        RaceManager.sync(player);
    }

    public static boolean toggleFairForm(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getSpecialRole() != SpecialRole.DARK_LORD) {
            return false;
        }
        data.setFairForm(!data.isFairForm());
        refresh(player);
        return true;
    }

    public static boolean toggleSpiritForm(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getSpecialRole() != SpecialRole.NAZGUL) {
            return false;
        }
        data.setSpiritForm(!data.isSpiritForm());
        refresh(player);
        return true;
    }
}
