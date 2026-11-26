package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record S2CKingdomSync(String kingdomId, String rankId, int memberCount,
                             List<Summary> kingdoms) {
    public record Summary(String id, int members, boolean hasKing, boolean atWar) {
    }

    public static void encode(S2CKingdomSync message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.kingdomId() != null);
        if (message.kingdomId() != null) {
            buffer.writeUtf(message.kingdomId(), 32);
        }
        buffer.writeBoolean(message.rankId() != null);
        if (message.rankId() != null) {
            buffer.writeUtf(message.rankId(), 32);
        }
        buffer.writeVarInt(Math.max(0, message.memberCount()));
        List<Summary> summaries = message.kingdoms() == null ? List.of() : message.kingdoms();
        buffer.writeVarInt(summaries.size());
        for (Summary summary : summaries) {
            buffer.writeUtf(summary.id(), 32);
            buffer.writeVarInt(Math.max(0, summary.members()));
            buffer.writeBoolean(summary.hasKing());
            buffer.writeBoolean(summary.atWar());
        }
    }

    public static S2CKingdomSync decode(FriendlyByteBuf buffer) {
        String kingdomId = buffer.readBoolean() ? buffer.readUtf(32) : null;
        String rankId = buffer.readBoolean() ? buffer.readUtf(32) : null;
        int memberCount = buffer.readVarInt();
        int size = buffer.readVarInt();
        List<Summary> summaries = new ArrayList<>(Math.min(size, 32));
        for (int i = 0; i < size; i++) {
            summaries.add(new Summary(
                    buffer.readUtf(32), buffer.readVarInt(), buffer.readBoolean(), buffer.readBoolean()));
        }
        return new S2CKingdomSync(kingdomId, rankId, memberCount, summaries);
    }

    public static void handle(S2CKingdomSync message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.onKingdomSync(message)));
        context.setPacketHandled(true);
    }
}
