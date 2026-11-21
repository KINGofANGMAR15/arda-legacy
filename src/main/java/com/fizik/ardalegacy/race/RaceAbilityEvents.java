package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.ArdaLegacy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class RaceAbilityEvents {
    private RaceAbilityEvents() {
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (target == player) {
            return;
        }
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        long now = player.serverLevel().getGameTime();
        if (data.getLifestealUntil() > now) {
            player.heal(event.getAmount() * 0.2f);
        }
        if (data.getBearFormUntil() > now) {
            target.knockback(0.8, player.getX() - target.getX(), player.getZ() - target.getZ());
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        long now = player.serverLevel().getGameTime();
        if (data.getFallImmuneUntil() > now) {
            event.setDamageMultiplier(0.0f);
            return;
        }
        if (data.getRace() == Race.HOBBIT) {
            event.setDamageMultiplier(event.getDamageMultiplier()
                    * (float) RaceDefinitions.get(Race.HOBBIT).fallDamageMultiplier());
        }
    }
}
