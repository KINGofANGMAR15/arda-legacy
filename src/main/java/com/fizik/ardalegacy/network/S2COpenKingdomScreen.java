package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record S2COpenKingdomScreen() {
    public static void encode(S2COpenKingdomScreen message, FriendlyByteBuf buffer) {
    }

    public static S2COpenKingdomScreen decode(FriendlyByteBuf buffer) {
        return new S2COpenKingdomScreen();
    }

    public static void handle(S2COpenKingdomScreen message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> ClientPacketHandlers::openKingdomScreen));
        context.setPacketHandled(true);
    }
}
