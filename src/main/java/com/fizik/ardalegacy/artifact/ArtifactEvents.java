package com.fizik.ardalegacy.artifact;

import com.fizik.ardalegacy.ArdaLegacy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class ArtifactEvents {
    private ArtifactEvents() {
    }

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || player.isSpectator() || player.isShiftKeyDown()
                || event.isCanceled()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        ArtifactDefinition definition = ArtifactRegistry.find(stack);
        if (definition != null && ArtifactManager.activate(player, stack, definition)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (target == player || event.getAmount() <= 0.0F) {
            return;
        }
        double lifesteal = 0.0D;
        for (var id : ArtifactManager.heldArtifacts(player)) {
            ArtifactDefinition definition = ArtifactRegistry.find(id);
            if (definition != null) {
                lifesteal += definition.passive().lifesteal();
            }
        }
        if (lifesteal > 0.0D) {
            player.heal(event.getAmount() * (float) Math.min(1.0D, lifesteal));
        }
    }

    @SubscribeEvent
    public static void onAnimalTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Animal)) {
            return;
        }
        if (!(event.getNewTarget() instanceof ServerPlayer player)) {
            return;
        }
        if (ArtifactManager.holds(player,
                definition -> definition.passive().animalFriend())) {
            event.setNewTarget(null);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ArtifactManager.clear(event.getEntity().getUUID());
    }
}
