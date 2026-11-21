package com.fizik.ardalegacy.race;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.util.LazyOptional;

public final class RaceCapability {
    public static final Capability<RaceData> RACE_DATA =
            CapabilityManager.get(new CapabilityToken<>() {
            });

    private RaceCapability() {
    }

    public static LazyOptional<RaceData> getOptional(LivingEntity entity) {
        return entity.getCapability(RACE_DATA);
    }

    public static RaceData get(Player player) {
        return player.getCapability(RACE_DATA).orElse(null);
    }
}
