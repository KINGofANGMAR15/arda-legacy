package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.client.ClientPacketHandlers;
import com.fizik.ardalegacy.race.Appearance;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record S2CPlayerRaceSync(UUID playerId, String raceId, String appearance, long bearFormUntil, long serverGameTime) {
    public static void encode(S2CPlayerRaceSync message, FriendlyByteBuf buffer) {
        buffer.writeUUID(message.playerId());
        buffer.writeBoolean(message.raceId() != null);
        if (message.raceId() != null) {
            buffer.writeUtf(message.raceId(), 64);
        }
        buffer.writeByte(Appearance.byId(message.appearance()).ordinal());
        buffer.writeLong(message.bearFormUntil());
        buffer.writeLong(message.serverGameTime());
    }

    public static S2CPlayerRaceSync decode(FriendlyByteBuf buffer) {
        UUID playerId = buffer.readUUID();
        String raceId = buffer.readBoolean() ? buffer.readUtf(64) : null;
        Appearance appearance = Appearance.values()[Math.floorMod(buffer.readByte(), Appearance.values().length)];
        return new S2CPlayerRaceSync(playerId, raceId, appearance.id(), buffer.readLong(), buffer.readLong());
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
