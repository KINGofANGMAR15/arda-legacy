package com.fizik.ardalegacy.network;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PacketCodecTest {
    @Test void raceSyncRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        S2CRaceSync msg = new S2CRaceSync("elf", "fair_form", true, true, "stealth", 3, 500, 0, 1000);
        S2CRaceSync.encode(msg, buf);
        S2CRaceSync decoded = S2CRaceSync.decode(buf);
        assertEquals("elf", decoded.raceId());
        assertEquals("fair_form", decoded.appearance());
        assertTrue(decoded.chosen());
        assertTrue(decoded.ringActive());
        assertEquals("stealth", decoded.ringMode());
        assertEquals(3, decoded.ringCorruption());
        assertEquals(500, decoded.readyAt());
        assertEquals(0, decoded.bearFormUntil());
        assertEquals(1000, decoded.serverGameTime());
    }

    @Test void raceSyncNullRaceRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        S2CRaceSync.encode(new S2CRaceSync(null, null, false, false, null, 0, 0, 0, 0), buf);
        S2CRaceSync decoded = S2CRaceSync.decode(buf);
        assertNull(decoded.raceId());
        assertNull(decoded.ringMode());
    }

    @Test void chooseRaceRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        C2SChooseRace.encode(new C2SChooseRace("maia"), buf);
        assertEquals("maia", C2SChooseRace.decode(buf).raceId());
    }

    @Test void playerRaceSyncRoundTrip() {
        java.util.UUID id = java.util.UUID.randomUUID();
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        S2CPlayerRaceSync.encode(new S2CPlayerRaceSync(id, "troll", "normal", 300, 100), buf);
        S2CPlayerRaceSync decoded = S2CPlayerRaceSync.decode(buf);
        assertEquals(id, decoded.playerId());
        assertEquals("troll", decoded.raceId());
        assertEquals("normal", decoded.appearance());
        assertEquals(300, decoded.bearFormUntil());
        assertEquals(100, decoded.serverGameTime());
    }

    @Test void specialRoleSyncRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        S2CSpecialRoleSync.encode(new S2CSpecialRoleSync("nazgul", 4, 1, 2), buf);
        S2CSpecialRoleSync decoded = S2CSpecialRoleSync.decode(buf);
        assertEquals("nazgul", decoded.roleId());
        assertEquals(4, decoded.nazgulCount());
        assertEquals(1, decoded.darkLordCount());
        assertEquals(2, decoded.istariCount());
    }

    @Test void specialRoleSyncNullRoleRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        S2CSpecialRoleSync.encode(new S2CSpecialRoleSync(null, 9, 1, 3), buf);
        S2CSpecialRoleSync decoded = S2CSpecialRoleSync.decode(buf);
        assertNull(decoded.roleId());
        assertEquals(9, decoded.nazgulCount());
    }

    @Test void kingdomSyncRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        S2CKingdomSync msg = new S2CKingdomSync("gondor", "king", 12, java.util.List.of(
                new S2CKingdomSync.Summary("gondor", 12, true, true),
                new S2CKingdomSync.Summary("mordor", 7, false, true)));
        S2CKingdomSync.encode(msg, buf);
        S2CKingdomSync decoded = S2CKingdomSync.decode(buf);
        assertEquals("gondor", decoded.kingdomId());
        assertEquals("king", decoded.rankId());
        assertEquals(12, decoded.memberCount());
        assertEquals(2, decoded.kingdoms().size());
        assertEquals("mordor", decoded.kingdoms().get(1).id());
        assertEquals(7, decoded.kingdoms().get(1).members());
        assertFalse(decoded.kingdoms().get(1).hasKing());
        assertTrue(decoded.kingdoms().get(1).atWar());
    }

    @Test void kingdomSyncNullRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        S2CKingdomSync.encode(new S2CKingdomSync(null, null, 0, java.util.List.of()), buf);
        S2CKingdomSync decoded = S2CKingdomSync.decode(buf);
        assertNull(decoded.kingdomId());
        assertNull(decoded.rankId());
        assertTrue(decoded.kingdoms().isEmpty());
    }

    @Test void kingdomActionRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        C2SKingdomAction.encode(new C2SKingdomAction("join", "rohan"), buf);
        C2SKingdomAction decoded = C2SKingdomAction.decode(buf);
        assertEquals("join", decoded.action());
        assertEquals("rohan", decoded.target());
    }

    @Test void questSyncRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        S2CQuestSync.encode(new S2CQuestSync("shire_harvest", 12, 32, 2), buf);
        S2CQuestSync decoded = S2CQuestSync.decode(buf);
        assertEquals("shire_harvest", decoded.questId());
        assertEquals(12, decoded.progress());
        assertEquals(32, decoded.required());
        assertEquals(2, decoded.completed());
    }

    @Test void questSyncNullRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        S2CQuestSync.encode(new S2CQuestSync(null, 0, 0, 1), buf);
        S2CQuestSync decoded = S2CQuestSync.decode(buf);
        assertNull(decoded.questId());
        assertEquals(1, decoded.completed());
    }

    @Test void dialogueRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        S2COpenDialogue msg = new S2COpenDialogue("Steward", "npc.ardalegacy.steward",
                "dialogue.ardalegacy.steward.text", java.util.List.of(
                new S2COpenDialogue.Option("dialogue.ardalegacy.option.quest_start",
                        "quest_start", "shire_harvest"),
                new S2COpenDialogue.Option("dialogue.ardalegacy.option.close", "close", "")));
        S2COpenDialogue.encode(msg, buf);
        S2COpenDialogue decoded = S2COpenDialogue.decode(buf);
        assertEquals("Steward", decoded.npcName());
        assertEquals("npc.ardalegacy.steward", decoded.roleKey());
        assertEquals(2, decoded.options().size());
        assertEquals("quest_start", decoded.options().get(0).action());
        assertEquals("shire_harvest", decoded.options().get(0).value());
    }

    @Test void npcActionRoundTrip() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        C2SNpcAction.encode(new C2SNpcAction("quest_turnin", "gondor_patrol"), buf);
        C2SNpcAction decoded = C2SNpcAction.decode(buf);
        assertEquals("quest_turnin", decoded.action());
        assertEquals("gondor_patrol", decoded.value());
    }
}
