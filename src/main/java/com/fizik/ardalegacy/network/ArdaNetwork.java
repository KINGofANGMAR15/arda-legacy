package com.fizik.ardalegacy.network;

import com.fizik.ardalegacy.ArdaLegacy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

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
                S2COpenRaceScreen::encode, S2COpenRaceScreen::decode, S2COpenRaceScreen::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextId++, S2CRaceSync.class,
                S2CRaceSync::encode, S2CRaceSync::decode, S2CRaceSync::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextId++, S2CPlayerRaceSync.class,
                S2CPlayerRaceSync::encode, S2CPlayerRaceSync::decode, S2CPlayerRaceSync::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextId++, S2CSpecialRoleSync.class,
                S2CSpecialRoleSync::encode, S2CSpecialRoleSync::decode, S2CSpecialRoleSync::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextId++, S2CKingdomSync.class,
                S2CKingdomSync::encode, S2CKingdomSync::decode, S2CKingdomSync::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextId++, S2COpenKingdomScreen.class,
                S2COpenKingdomScreen::encode, S2COpenKingdomScreen::decode,
                S2COpenKingdomScreen::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextId++, C2SKingdomAction.class,
                C2SKingdomAction::encode, C2SKingdomAction::decode, C2SKingdomAction::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextId++, S2CQuestSync.class,
                S2CQuestSync::encode, S2CQuestSync::decode, S2CQuestSync::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextId++, S2COpenDialogue.class,
                S2COpenDialogue::encode, S2COpenDialogue::decode, S2COpenDialogue::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextId++, C2SNpcAction.class,
                C2SNpcAction::encode, C2SNpcAction::decode, C2SNpcAction::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextId++, C2SChooseRace.class,
                C2SChooseRace::encode, C2SChooseRace::decode, C2SChooseRace::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextId++, C2SUseRaceAbility.class,
                C2SUseRaceAbility::encode, C2SUseRaceAbility::decode, C2SUseRaceAbility::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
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
