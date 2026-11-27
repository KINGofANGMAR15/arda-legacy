package com.fizik.ardalegacy.gear;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.item.ArdaArmorItem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Keeps role-restricted armour off players who are not allowed to wear it. */
@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class GearRestrictions {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private GearRestrictions() {
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) {
            return;
        }
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.getItem() instanceof ArdaArmorItem armor && !armor.allowedBy(player)) {
                player.setItemSlot(slot, ItemStack.EMPTY);
                if (!player.getInventory().add(stack)) {
                    player.drop(stack, false);
                }
                player.displayClientMessage(
                        Component.translatable("message.ardalegacy.gear.restricted"), true);
            }
        }
    }
}
