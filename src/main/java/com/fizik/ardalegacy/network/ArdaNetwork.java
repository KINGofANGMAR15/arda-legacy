package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.ArdaLegacy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ArdaNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ArdaLegacy.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals);

    private static int nextId;

    private ArdaNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(nextId++, S2COpenRaceScreen.class,
                S2COpenRaceScreen::encode, S2COpenRaceScreen::decode, S2COpenRaceScreen::handle);
        CHANNEL.registerMessage(nextId++, S2CRaceSync.class,
                S2CRaceSync::encode, S2CRaceSync::decode, S2CRaceSync::handle);
        CHANNEL.registerMessage(nextId++, S2CPlayerRaceSync.class,
                S2CPlayerRaceSync::encode, S2CPlayerRaceSync::decode, S2CPlayerRaceSync::handle);
        CHANNEL.registerMessage(nextId++, C2SChooseRace.class,
                C2SChooseRace::encode, C2SChooseRace::decode, C2SChooseRace::handle);
        CHANNEL.registerMessage(nextId++, C2SUseRaceAbility.class,
                C2SUseRaceAbility::encode, C2SUseRaceAbility::decode, C2SUseRaceAbility::handle);
    }

    public static <MSG> void sendToPlayer(ServerPlayer player, MSG message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static <MSG> void sendToAll(MSG message) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), message);
    }

    public static <MSG> void sendToServer(MSG message) {
        CHANNEL.sendToServer(message);
    }
}
