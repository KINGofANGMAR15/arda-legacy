package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record S2CPlayerRaceSync(UUID playerId, String raceId, long bearFormUntil, long serverGameTime) {
    public static void encode(S2CPlayerRaceSync message, FriendlyByteBuf buffer) {
        buffer.writeUUID(message.playerId());
        buffer.writeBoolean(message.raceId() != null);
        if (message.raceId() != null) {
            buffer.writeUtf(message.raceId(), 64);
        }
        buffer.writeLong(message.bearFormUntil());
        buffer.writeLong(message.serverGameTime());
    }

    public static S2CPlayerRaceSync decode(FriendlyByteBuf buffer) {
        UUID playerId = buffer.readUUID();
        String raceId = buffer.readBoolean() ? buffer.readUtf(64) : null;
        return new S2CPlayerRaceSync(playerId, raceId, buffer.readLong(), buffer.readLong());
    }

    public static void handle(S2CPlayerRaceSync message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection() != NetworkDirection.PLAY_TO_CLIENT) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT, () -> () -> ClientPacketHandlers.onPlayerRaceSync(message)));
        context.setPacketHandled(true);
    }
}
