package com.fizik.ardalegacy.client;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.network.ArdaNetwork;
import com.fizik.ardalegacy.network.C2SUseRaceAbility;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID, value = Dist.CLIENT)
public final class ArdaClient {
    private ArdaClient() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            ClientRaceCache.tick();
            while (KeyBindings.RACE_ABILITY.consumeClick()) {
                ArdaNetwork.sendToServer(new C2SUseRaceAbility());
            }
        }
    }

    @Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBus {
        private ModBus() {
        }

        @SubscribeEvent
        public static void registerOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "race_hud", new RaceHudOverlay());
        }

        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(KeyBindings.RACE_ABILITY);
        }
    }
}
