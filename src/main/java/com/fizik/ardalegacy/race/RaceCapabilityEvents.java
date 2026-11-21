package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.ArdaLegacy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class RaceCapabilityEvents {
    private static final ResourceLocation CAP_ID = new ResourceLocation(ArdaLegacy.MOD_ID, "race");

    private RaceCapabilityEvents() {
    }

    @Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        private ModBus() {
        }

        @SubscribeEvent
        public static void register(RegisterCapabilitiesEvent event) {
            event.register(RaceData.class);
        }
    }

    @Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
    public static final class ForgeBus {
        private ForgeBus() {
        }

        @SubscribeEvent
        public static void attach(AttachCapabilitiesEvent<Entity> event) {
            if (event.getObject() instanceof Player) {
                event.addCapability(CAP_ID, new RaceProvider());
            }
        }
    }
}
