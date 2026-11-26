package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.kingdom.KingdomManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record C2SKingdomAction(String action, String target) {
    public static void encode(C2SKingdomAction message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.action() == null ? "" : message.action(), 32);
        buffer.writeUtf(message.target() == null ? "" : message.target(), 64);
    }

    public static C2SKingdomAction decode(FriendlyByteBuf buffer) {
        return new C2SKingdomAction(buffer.readUtf(32), buffer.readUtf(64));
    }

    public static void handle(C2SKingdomAction message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection() != NetworkDirection.PLAY_TO_SERVER) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                KingdomManager.handleAction(player, message.action(), message.target());
            }
        });
        context.setPacketHandled(true);
    }
}
