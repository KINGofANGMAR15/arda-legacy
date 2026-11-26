package com.fizik.ardalegacy.kingdom;

import com.fizik.ardalegacy.ArdaLegacy;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class KingdomEvents {
    private KingdomEvents() {
    }

    @SubscribeEvent
    public static void onChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        Kingdom kingdom = KingdomData.get(player.server).kingdom(player.getUUID());
        if (kingdom == null) {
            return;
        }
        Component prefix = Component.literal("[")
                .append(Component.translatable(kingdom.translationKey())
                        .copy().withStyle(style -> style.withColor(kingdom.color())))
                .append(Component.literal("] "))
                .withStyle(ChatFormatting.GRAY);
        event.setMessage(prefix.copy().append(event.getMessage()));
    }

    @SubscribeEvent
    public static void onFriendlyFire(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer target)
                || !(event.getSource().getEntity() instanceof ServerPlayer attacker)
                || target == attacker) {
            return;
        }
        KingdomData data = KingdomData.get(attacker.server);
        Kingdom attackerKingdom = data.kingdom(attacker.getUUID());
        if (attackerKingdom != null && attackerKingdom == data.kingdom(target.getUUID())) {
            event.setCanceled(true);
        }
    }
}
