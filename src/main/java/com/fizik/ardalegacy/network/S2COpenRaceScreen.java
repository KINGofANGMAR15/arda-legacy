package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record S2COpenRaceScreen() {
    public static void encode(S2COpenRaceScreen message, FriendlyByteBuf buffer) {
    }

    public static S2COpenRaceScreen decode(FriendlyByteBuf buffer) {
        return new S2COpenRaceScreen();
    }

    public static void handle(S2COpenRaceScreen message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection() != NetworkDirection.PLAY_TO_CLIENT) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT, () -> ClientPacketHandlers::openRaceScreen));
        context.setPacketHandled(true);
    }
}
