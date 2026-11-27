package com.fizik.ardalegacy.client;

import com.fizik.ardalegacy.network.S2CKingdomSync;
import com.fizik.ardalegacy.network.S2COpenDialogue;
import com.fizik.ardalegacy.network.S2CPlayerRaceSync;
import com.fizik.ardalegacy.network.S2CRaceSync;
import com.fizik.ardalegacy.network.S2CSpecialRoleSync;
import com.fizik.ardalegacy.race.Appearance;
import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class ClientPacketHandlers {
    private ClientPacketHandlers() {
    }

    public static void openRaceScreen() {
        ClientRaceScreenOpener.open();
    }

    public static void openKingdomScreen() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(new KingdomSelectionScreen());
    }

    public static void onRaceSync(S2CRaceSync message) {
        ClientRaceCache.update(message.raceId(), message.appearance(), message.chosen(), message.ringActive(),
                message.ringMode(), message.ringCorruption(),
                message.readyAt(), message.bearFormUntil(), message.serverGameTime());
        Level level = Minecraft.getInstance().level;
        Player player = Minecraft.getInstance().player;
        if (level == null || player == null) {
            return;
        }
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        data.setRace(Race.byId(message.raceId()));
        data.setAppearance(Appearance.byId(message.appearance()));
        data.setChosen(message.chosen());
        data.setRingActive(message.ringActive());
        data.setRingMode(message.ringMode());
        data.setRingCorruption(message.ringCorruption());
        long remaining = Math.max(0, message.bearFormUntil() - message.serverGameTime());
        data.setBearFormUntil(level.getGameTime() + remaining);
        data.setRaceAbilityReadyAt(level.getGameTime()
                + Math.max(0, message.readyAt() - message.serverGameTime()));
        player.refreshDimensions();
    }

    public static void onPlayerRaceSync(S2CPlayerRaceSync message) {        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        Player remote = level.getPlayerByUUID(message.playerId());
        if (remote == null) {
            return;
        }
        RaceData data = RaceCapability.get(remote);
        if (data == null) {
            return;
        }
        data.setRace(Race.byId(message.raceId()));
        data.setAppearance(Appearance.byId(message.appearance()));
        data.setChosen(message.raceId() != null);
        long remaining = Math.max(0, message.bearFormUntil() - message.serverGameTime());
        data.setBearFormUntil(remote.level().getGameTime() + remaining);
        remote.refreshDimensions();
    }

    public static void onSpecialRoleSync(S2CSpecialRoleSync message) {
        ClientRaceCache.updateSpecialRole(message.roleId(), message.nazgulCount(),
                message.darkLordCount(), message.istariCount());
    }

    public static void onKingdomSync(S2CKingdomSync message) {
        ClientRaceCache.updateKingdom(message);
    }

    public static void onQuestSync(com.fizik.ardalegacy.network.S2CQuestSync message) {
        ClientRaceCache.updateQuest(message.questId(), message.progress(),
                message.required(), message.completed());
    }

    public static void openDialogue(S2COpenDialogue message) {
        Minecraft.getInstance().setScreen(new DialogueScreen(message));
    }
}
