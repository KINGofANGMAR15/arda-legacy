package com.fizik.ardalegacy.morgul;

import com.fizik.ardalegacy.ArdaLegacy;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class MorgulBladeEvents {
    private MorgulBladeEvents() {
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof MorgulBladeItem)) {
            return;
        }
        if (!MorgulDecayManager.isWitchKing(player)) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable(
                    "message.ardalegacy.morgul.only_witchking"), true);
            return;
        }
        if (event.getTarget() instanceof LivingEntity target) {
            MorgulDecayManager.apply(player, target, player.getMainHandItem());
        }
    }

    @SubscribeEvent
    public static void onUseItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getLevel().isClientSide()
                || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (MorgulDecayManager.isSilmaril(event.getItemStack())) {
            MorgulDecayManager.cleanseNearby(player, 8.0D);
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && player.tickCount % 10 == 0) {
            MorgulDecayManager.tick(player);
        }
    }

    @SubscribeEvent
    public static void onPickup(EntityItemPickupEvent event) {
        ItemEntity entity = event.getItem();
        ItemStack stack = entity.getItem();
        if (!(stack.getItem() instanceof MorgulBladeItem)
                || !stack.hasTag()
                || !stack.getTag().getBoolean(MorgulDecayManager.TAG_USED)) {
            return;
        }
        ServerPlayer player = (ServerPlayer) event.getEntity();
        if (stack.getTag().hasUUID(MorgulDecayManager.TAG_OWNER)
                && player.getUUID().equals(stack.getTag().getUUID(MorgulDecayManager.TAG_OWNER))) {
            return;
        }
        MorgulDecayManager.scheduleDespawn(player);
    }
}
