package com.fizik.ardalegacy.morgul;

import com.fizik.ardalegacy.effect.ArdaEffects;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import com.fizik.ardalegacy.role.SpecialRole;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Applies, sustains and cleanses the Witch-king's Morgul decay. */
public final class MorgulDecayManager {
    public static final String TAG_USED = "MorgulUsed";
    public static final String TAG_OWNER = "MorgulOwner";
    private static final String TAG_DESPAWN = "ardalegacy_morgul_despawn";

    private MorgulDecayManager() {
    }

    public static boolean isWitchKing(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        return data != null
                && data.getSpecialRole() == SpecialRole.NAZGUL
                && data.isWitchKing();
    }

    public static void apply(ServerPlayer attacker, LivingEntity target, ItemStack blade) {
        if (!isWitchKing(attacker)) {
            attacker.displayClientMessage(Component.translatable(
                    "message.ardalegacy.morgul.only_witchking"), true);
            return;
        }
        blade.getOrCreateTag().putBoolean(TAG_USED, true);
        blade.getOrCreateTag().putUUID(TAG_OWNER, attacker.getUUID());
        target.addEffect(new MobEffectInstance(ArdaEffects.MORGUL_DECAY.get(),
                MobEffectInstance.INFINITE_DURATION, 0, false, true, true));
        if (target instanceof ServerPlayer player) {
            RaceData data = RaceCapability.get(player);
            if (data != null) {
                data.setMorgulDecay(true);
            }
            player.displayClientMessage(Component.translatable(
                    "message.ardalegacy.morgul.decay"), false);
        }
    }

    public static void tick(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        if (data.hasMorgulDecay()) {
            if (!player.hasEffect(ArdaEffects.MORGUL_DECAY.get())) {
                player.addEffect(new MobEffectInstance(ArdaEffects.MORGUL_DECAY.get(),
                        MobEffectInstance.INFINITE_DURATION, 0, false, true, true));
            }
            if (hasSilmarilNear(player, 8.0D)) {
                cleanse(player);
            }
        }
        long despawn = player.getPersistentData().getLong(TAG_DESPAWN);
        if (despawn > 0 && player.level().getGameTime() >= despawn) {
            removeUsedBlades(player);
            player.getPersistentData().remove(TAG_DESPAWN);
        }
    }

    public static void cleanse(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null || !data.hasMorgulDecay()) {
            return;
        }
        data.setMorgulDecay(false);
        player.removeEffect(ArdaEffects.MORGUL_DECAY.get());
        player.displayClientMessage(Component.translatable(
                "message.ardalegacy.morgul.cleansed"), false);
    }

    public static void cleanseNearby(ServerPlayer source, double radius) {
        for (ServerPlayer player : source.server.getPlayerList().getPlayers()) {
            if (player.distanceToSqr(source) <= radius * radius) {
                cleanse(player);
            }
        }
    }

    public static boolean hasSilmarilNear(ServerPlayer player, double radius) {
        for (ServerPlayer other : player.server.getPlayerList().getPlayers()) {
            if (other.distanceToSqr(player) <= radius * radius && hasSilmaril(other)) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasSilmaril(Player player) {
        if (isSilmaril(player.getMainHandItem()) || isSilmaril(player.getOffhandItem())) {
            return true;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (isSilmaril(stack)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSilmaril(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return "legendarium:silmaril".equals(
                BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }

    public static void scheduleDespawn(ServerPlayer player) {
        player.getPersistentData().putLong(TAG_DESPAWN,
                player.level().getGameTime() + 60L);
        player.displayClientMessage(Component.translatable(
                "message.ardalegacy.morgul.blade_lost"), false);
    }

    public static void removeUsedBlades(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            if (isUsedBlade(stack) && !isOwner(stack, player)) {
                stack.setCount(0);
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (isUsedBlade(stack) && !isOwner(stack, player)) {
                stack.setCount(0);
            }
        }
    }

    private static boolean isUsedBlade(ItemStack stack) {
        return stack.getItem() instanceof MorgulBladeItem
                && stack.hasTag() && stack.getTag().getBoolean(TAG_USED);
    }

    private static boolean isOwner(ItemStack stack, ServerPlayer player) {
        return stack.hasTag() && stack.getTag().hasUUID(TAG_OWNER)
                && player.getUUID().equals(stack.getTag().getUUID(TAG_OWNER));
    }
}
