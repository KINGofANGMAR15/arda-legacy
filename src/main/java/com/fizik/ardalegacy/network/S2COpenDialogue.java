package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Opens the NPC dialogue screen on the client. */
public record S2COpenDialogue(String npcName, String roleKey, String textKey, List<Option> options) {
    public record Option(String labelKey, String action, String value) {
    }

    public static void encode(S2COpenDialogue message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.npcName() == null ? "" : message.npcName(), 64);
        buffer.writeUtf(message.roleKey() == null ? "" : message.roleKey(), 64);
        buffer.writeUtf(message.textKey() == null ? "" : message.textKey(), 128);
        List<Option> options = message.options() == null ? List.of() : message.options();
        buffer.writeVarInt(options.size());
        for (Option option : options) {
            buffer.writeUtf(option.labelKey(), 128);
            buffer.writeUtf(option.action(), 32);
            buffer.writeUtf(option.value() == null ? "" : option.value(), 64);
        }
    }

    public static S2COpenDialogue decode(FriendlyByteBuf buffer) {
        String name = buffer.readUtf(64);
        String role = buffer.readUtf(64);
        String text = buffer.readUtf(128);
        int size = buffer.readVarInt();
        List<Option> options = new ArrayList<>(Math.min(size, 8));
        for (int i = 0; i < size; i++) {
            options.add(new Option(buffer.readUtf(128), buffer.readUtf(32), buffer.readUtf(64)));
        }
        return new S2COpenDialogue(name, role, text, options);
    }

    public static void handle(S2COpenDialogue message, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> ClientPacketHandlers.openDialogue(message));
            }
        });
        ctx.setPacketHandled(true);
    }

    public static void send(ServerPlayer player, S2COpenDialogue packet) {
        ArdaNetwork.sendToPlayer(player, packet);
    }
}
