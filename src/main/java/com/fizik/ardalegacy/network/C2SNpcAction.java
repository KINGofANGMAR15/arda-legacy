package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.npc.NpcManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client choice in an NPC dialogue. */
public record C2SNpcAction(String action, String value) {
    public static void encode(C2SNpcAction message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.action() == null ? "" : message.action(), 32);
        buffer.writeUtf(message.value() == null ? "" : message.value(), 64);
    }

    public static C2SNpcAction decode(FriendlyByteBuf buffer) {
        return new C2SNpcAction(buffer.readUtf(32), buffer.readUtf(64));
    }

    public static void handle(C2SNpcAction message, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            if (ctx.getDirection().getReceptionSide().isServer()) {
                ServerPlayer player = ctx.getSender();
                if (player != null) {
                    NpcManager.handleAction(player, message.action(), message.value());
                }
            }
        });
        ctx.setPacketHandled(true);
    }
}
