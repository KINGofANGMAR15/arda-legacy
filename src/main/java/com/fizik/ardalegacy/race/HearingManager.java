package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.config.ArdaConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class HearingManager {
    private static final Map<UUID, Long> LAST_SOUND = new HashMap<>();

    private HearingManager() {
    }

    public static void tick(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null || !data.isRingActive() || data.getRace() == null || data.getRace() == Race.MAIA) {
            return;
        }
        int radius = ArdaConfig.hearingRadius();
        List<LivingEntity> nearby = player.serverLevel().getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(radius),
                entity -> entity != player
                        && (ArdaConfig.hearingIncludePlayers() || !(entity instanceof Player)));
        nearby.sort(Comparator.comparingDouble(player::distanceToSqr));

        long now = player.serverLevel().getGameTime();
        int count = 0;
        for (LivingEntity entity : nearby) {
            if (count >= 12) {
                break;
            }
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, true, false));
            Long last = LAST_SOUND.get(entity.getUUID());
            if (last == null || now - last >= 40) {
                player.serverLevel().playSound(null,
                        entity.getX(), entity.getY(), entity.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.35f, 1.4f);
                LAST_SOUND.put(entity.getUUID(), now);
            }
            count++;
        }
    }
}
