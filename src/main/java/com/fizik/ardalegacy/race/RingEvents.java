package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.config.ArdaConfig;
import com.fizik.ardalegacy.item.ArdaItems;
import com.fizik.ardalegacy.ring.RingEquipment;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class RingEvents {
    private RingEvents() {
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RingManager.handleDeath(player);
            RingEquipment.handleDeath(player);
        }
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getNazgulRing() == null) {
            return;
        }
        event.getDrops().removeIf(drop -> RingEquipment.isBoundRing(data, drop.getItem()));
    }

    @SubscribeEvent
    public static void onToss(ItemTossEvent event) {
        ItemEntity entity = event.getEntity();
        ItemStack stack = entity.getItem();
        RaceData data = RaceCapability.get(event.getPlayer());
        boolean boundRing = RingEquipment.isBoundRing(data, stack);
        if (!boundRing) {
            if (ArdaConfig.ringDropAllowed() || !stack.is(ArdaItems.ONE_RING.get())) {
                return;
            }
        }
        event.setCanceled(true);
        if (!event.getPlayer().getInventory().add(stack.copy())) {
            event.getPlayer().drop(stack.copy(), false);
        }
        event.getPlayer().displayClientMessage(
                net.minecraft.network.chat.Component.translatable("message.ardalegacy.ring.bound_item"), true);
    }
}
