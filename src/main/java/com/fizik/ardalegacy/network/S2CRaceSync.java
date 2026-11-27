package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.client.ClientPacketHandlers;
import com.fizik.ardalegacy.race.Appearance;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record S2CRaceSync(
        String raceId,
        String appearance,
        boolean chosen,
        boolean ringActive,
        String ringMode,
        int ringCorruption,
        long readyAt,
        long bearFormUntil,
        long serverGameTime
) {
    public static void encode(S2CRaceSync message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.raceId() != null);
        if (message.raceId() != null) {
            buffer.writeUtf(message.raceId(), 64);
        }
        buffer.writeByte(Appearance.byId(message.appearance()).ordinal());
        buffer.writeBoolean(message.chosen());
        buffer.writeBoolean(message.ringActive());
        buffer.writeBoolean(message.ringMode() != null);
        if (message.ringMode() != null) {
            buffer.writeUtf(message.ringMode(), 32);
        }
        buffer.writeVarInt(message.ringCorruption());
        buffer.writeLong(message.readyAt());
        buffer.writeLong(message.bearFormUntil());
        buffer.writeLong(message.serverGameTime());
    }

    public static S2CRaceSync decode(FriendlyByteBuf buffer) {
        String raceId = buffer.readBoolean() ? buffer.readUtf(64) : null;
        Appearance appearance = Appearance.values()[Math.floorMod(buffer.readByte(), Appearance.values().length)];
        return new S2CRaceSync(
                raceId,
                appearance.id(),
                buffer.readBoolean(),
                buffer.readBoolean(),
                buffer.readBoolean() ? buffer.readUtf(32) : null,
                buffer.readVarInt(),
                buffer.readLong(),
                buffer.readLong(),
                buffer.readLong());
    }

    public static void handle(S2CRaceSync message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection() != NetworkDirection.PLAY_TO_CLIENT) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT, () -> () -> ClientPacketHandlers.onRaceSync(message)));
        context.setPacketHandled(true);
    }
}
