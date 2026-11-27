package com.fizik.ardalegacy.city;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.config.ArdaConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Owns capital generation and simple capital lookup. */
@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class CityManager {
    private CityManager() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ArdaConfig.cityAutoBuild()) {
            return;
        }
        int built = buildMissing(event.getServer());
        ServerLevel level = event.getServer().getLevel(Level.OVERWORLD);
        if (level != null) {
            for (Capital capital : Capital.all()) {
                CityLoot.ensureChests(level, capital, baseY(event.getServer(), capital));
            }
        }
        if (built > 0) {
            ArdaLegacy.LOGGER.info("Built {} Middle-earth capitals", built);
        }
    }

    public static int buildMissing(MinecraftServer server) {
        int count = 0;
        for (Capital capital : Capital.all()) {
            if (build(server, capital, false)) {
                count++;
            }
        }
        return count;
    }

    public static int buildAll(MinecraftServer server, boolean force) {
        int count = 0;
        for (Capital capital : Capital.all()) {
            if (build(server, capital, force)) {
                count++;
            }
        }
        return count;
    }

    public static boolean build(MinecraftServer server, Capital capital, boolean force) {
        CityData data = CityData.get(server);
        CityData.CityRecord existing = data.record(capital.kingdom());
        if (existing != null && existing.built() && !force) {
            return false;
        }
        ServerLevel level = server.getLevel(Level.OVERWORLD);
        if (level == null) {
            return false;
        }
        int baseY = CityBuilder.build(level, capital);
        data.markBuilt(capital.kingdom(), baseY, level.getGameTime());
        com.fizik.ardalegacy.npc.NpcManager.spawnForCity(level, capital, baseY);
        CityLoot.ensureChests(level, capital, baseY);
        ArdaLegacy.LOGGER.info("Built {} at {},{} (base y={})",
                capital.kingdom().id(), capital.x(), capital.z(), baseY);
        return true;
    }

    public static int baseY(MinecraftServer server, Capital capital) {
        CityData.CityRecord record = CityData.get(server).record(capital.kingdom());
        if (record != null && record.built()) {
            return record.baseY();
        }
        ServerLevel level = server.getLevel(Level.OVERWORLD);
        return level == null ? 64 : CityBuilder.surfaceY(level, capital.x(), capital.z());
    }

    public static BlockPos center(MinecraftServer server, Capital capital) {
        return new BlockPos(capital.x(), baseY(server, capital) + 1, capital.z());
    }

    public static BlockPos arrival(MinecraftServer server, Capital capital) {
        ServerLevel level = server.getLevel(Level.OVERWORLD);
        int z = capital.z() + capital.radius() + 4;
        int y = level == null ? baseY(server, capital) + 1 : CityBuilder.surfaceY(level, capital.x(), z) + 1;
        return new BlockPos(capital.x(), y, z);
    }

    public static Capital capitalAt(int x, int z) {
        for (Capital capital : Capital.all()) {
            int dx = Math.abs(x - capital.x());
            int dz = Math.abs(z - capital.z());
            if (dx <= capital.radius() && dz <= capital.radius()) {
                return capital;
            }
        }
        return null;
    }

    public static Capital capitalAt(BlockPos pos) {
        return pos == null ? null : capitalAt(pos.getX(), pos.getZ());
    }
}
