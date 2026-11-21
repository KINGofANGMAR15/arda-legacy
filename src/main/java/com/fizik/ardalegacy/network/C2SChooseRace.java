package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.race.RaceManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record C2SChooseRace(String raceId) {
    public static void encode(C2SChooseRace message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.raceId(), 64);
    }

    public static C2SChooseRace decode(FriendlyByteBuf buffer) {
        return new C2SChooseRace(buffer.readUtf(64));
    }

    public static void handle(C2SChooseRace message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection() != NetworkDirection.PLAY_TO_SERVER) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                RaceManager.chooseRace(player, message.raceId());
            }
        });
        context.setPacketHandled(true);
    }
}
