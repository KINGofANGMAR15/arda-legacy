package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.network.ArdaNetwork;
import com.fizik.ardalegacy.network.S2CPlayerRaceSync;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class RaceEvents {
    private RaceEvents() {
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RaceManager.onLogin(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RaceManager.onRespawn(player);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof ServerPlayer fresh)) {
            return;
        }
        Player original = event.getOriginal();
        original.reviveCaps();
        try {
            RaceData oldData = RaceCapability.getOptional(original).orElse(null);
            RaceData newData = RaceCapability.get(fresh);
            if (oldData != null && newData != null) {
                newData.copyFrom(oldData);
            }
        } finally {
            original.invalidateCaps();
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer tracker)
                || !(event.getTarget() instanceof ServerPlayer tracked)) {
            return;
        }
        RaceData data = RaceCapability.get(tracked);
        if (data == null) {
            return;
        }
        String raceId = data.getRace() == null ? null : data.getRace().id();
        ArdaNetwork.sendToPlayer(tracker, new S2CPlayerRaceSync(
                tracked.getUUID(), raceId, data.getAppearance().id(),
                data.getBearFormUntil(), tracked.serverLevel().getGameTime()));
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RaceManager.sync(player);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
            RaceManager.tick(player);
        }
    }
}
