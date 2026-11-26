package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server to client: the player's special role plus the current global slot
 * usage. Counts are small enough for a varint and let the HUD and future role
 * screen show "Nazgul 4/9" without another request.
 */
public record S2CSpecialRoleSync(String roleId, int nazgulCount, int darkLordCount,
                                 int istariCount) {
    public static void encode(S2CSpecialRoleSync message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.roleId() != null);
        if (message.roleId() != null) {
            buffer.writeUtf(message.roleId(), 32);
        }
        buffer.writeVarInt(message.nazgulCount());
        buffer.writeVarInt(message.darkLordCount());
        buffer.writeVarInt(message.istariCount());
    }

    public static S2CSpecialRoleSync decode(FriendlyByteBuf buffer) {
        String roleId = buffer.readBoolean() ? buffer.readUtf(32) : null;
        return new S2CSpecialRoleSync(roleId, buffer.readVarInt(), buffer.readVarInt(),
                buffer.readVarInt());
    }

    public static void handle(S2CSpecialRoleSync message,
                              Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection() != NetworkDirection.PLAY_TO_CLIENT) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT, () -> () -> ClientPacketHandlers.onSpecialRoleSync(message)));
        context.setPacketHandled(true);
    }
}
