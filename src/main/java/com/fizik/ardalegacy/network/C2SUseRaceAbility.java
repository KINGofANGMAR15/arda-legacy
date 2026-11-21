package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.race.RaceAbilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record C2SUseRaceAbility() {
    public static void encode(C2SUseRaceAbility message, FriendlyByteBuf buffer) {
    }

    public static C2SUseRaceAbility decode(FriendlyByteBuf buffer) {
        return new C2SUseRaceAbility();
    }

    public static void handle(C2SUseRaceAbility message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection() != NetworkDirection.PLAY_TO_SERVER) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                RaceAbilities.use(player);
            }
        });
        context.setPacketHandled(true);
    }
}
