package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Active quest progress shown in the HUD. */
public record S2CQuestSync(String questId, int progress, int required, int completed) {
    public static void encode(S2CQuestSync message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.questId() != null);
        if (message.questId() != null) {
            buffer.writeUtf(message.questId(), 32);
        }
        buffer.writeVarInt(Math.max(0, message.progress()));
        buffer.writeVarInt(Math.max(0, message.required()));
        buffer.writeVarInt(Math.max(0, message.completed()));
    }

    public static S2CQuestSync decode(FriendlyByteBuf buffer) {
        String quest = buffer.readBoolean() ? buffer.readUtf(32) : null;
        return new S2CQuestSync(quest, buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt());
    }

    public static void handle(S2CQuestSync message, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> ClientPacketHandlers.onQuestSync(message));
            }
        });
        ctx.setPacketHandled(true);
    }

    public static void send(ServerPlayer player, S2CQuestSync packet) {
        ArdaNetwork.sendToPlayer(player, packet);
    }
}
