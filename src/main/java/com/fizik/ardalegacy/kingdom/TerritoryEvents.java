package com.fizik.ardalegacy.kingdom;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.city.Capital;
import com.fizik.ardalegacy.city.CityManager;
import com.fizik.ardalegacy.config.ArdaConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Keeps foreign players from editing capital blocks. */
@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class TerritoryEvents {
    private TerritoryEvents() {
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || player.hasPermissions(2)) {
            return;
        }
        if (denied(player, event.getPos())) {
            event.setCanceled(true);
            player.sendSystemMessage(Component.translatable("territory.ardalegacy.protected"));
        }
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.hasPermissions(2)) {
            return;
        }
        if (denied(player, event.getPos())) {
            event.setCanceled(true);
            player.sendSystemMessage(Component.translatable("territory.ardalegacy.protected"));
        }
    }

    private static boolean denied(ServerPlayer player, net.minecraft.core.BlockPos pos) {
        if (!ArdaConfig.territoryProtection()) {
            return false;
        }
        Capital capital = CityManager.capitalAt(pos);
        if (capital == null) {
            return false;
        }
        Kingdom owner = KingdomData.get(player.server).owner(capital.kingdom());
        return owner != null && !KingdomData.get(player.server).isMember(player.getUUID(), owner);
    }
}
