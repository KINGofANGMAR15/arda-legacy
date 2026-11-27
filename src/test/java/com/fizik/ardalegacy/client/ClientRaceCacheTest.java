package com.fizik.ardalegacy.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClientRaceCacheTest {
    @Test void cooldownIsClampedAndTicksDown() {
        ClientRaceCache.update("elf", "fair_form", true, false, "stealth", 2, 200, 0, 100);
        assertEquals(com.fizik.ardalegacy.race.RingMode.STEALTH, ClientRaceCache.ringMode());
        assertEquals(com.fizik.ardalegacy.race.Appearance.FAIR_FORM, ClientRaceCache.appearance());
        assertEquals(2, ClientRaceCache.ringCorruption());
        assertEquals(100, ClientRaceCache.cooldownTicks());
        assertFalse(ClientRaceCache.abilityReady());
        ClientRaceCache.tick();
        assertEquals(99, ClientRaceCache.cooldownTicks());
        ClientRaceCache.update("elf", "fair_form", true, false, "stealth", 2, 50, 0, 100);
        assertEquals(0, ClientRaceCache.cooldownTicks());
        assertTrue(ClientRaceCache.abilityReady());
    }

    @Test void unknownRaceIsNull() {
        ClientRaceCache.update("saruman", "normal", false, false, null, 0, 0, 0, 0);
        assertNull(ClientRaceCache.race());
    }

    @Test void specialRoleAndCountsAreCached() {
        ClientRaceCache.updateSpecialRole("nazgul", 4, 1, 2);
        assertEquals(com.fizik.ardalegacy.role.SpecialRole.NAZGUL,
                ClientRaceCache.specialRole());
        assertEquals(4, ClientRaceCache.count(com.fizik.ardalegacy.role.SpecialRole.NAZGUL));
        assertEquals(1, ClientRaceCache.count(com.fizik.ardalegacy.role.SpecialRole.DARK_LORD));
        assertEquals(2, ClientRaceCache.count(com.fizik.ardalegacy.role.SpecialRole.ISTARI));

        ClientRaceCache.updateSpecialRole(null, 0, 0, 0);
        assertNull(ClientRaceCache.specialRole());
    }

    @Test void kingdomAndSummariesAreCached() {
        ClientRaceCache.updateKingdom(new com.fizik.ardalegacy.network.S2CKingdomSync(
                "gondor", "steward", 5, java.util.List.of(
                new com.fizik.ardalegacy.network.S2CKingdomSync.Summary(
                        "gondor", 5, true, false),
                new com.fizik.ardalegacy.network.S2CKingdomSync.Summary(
                        "mordor", 3, false, true))));
        assertEquals(com.fizik.ardalegacy.kingdom.Kingdom.GONDOR, ClientRaceCache.kingdom());
        assertEquals(com.fizik.ardalegacy.kingdom.KingdomRank.STEWARD,
                ClientRaceCache.kingdomRank());
        assertEquals(5, ClientRaceCache.kingdomMemberCount());
        assertEquals(2, ClientRaceCache.kingdomSummaries().size());
        assertEquals(3, ClientRaceCache.kingdomSummary(
                com.fizik.ardalegacy.kingdom.Kingdom.MORDOR).members());

        ClientRaceCache.updateKingdom(new com.fizik.ardalegacy.network.S2CKingdomSync(
                null, null, 0, java.util.List.of()));
        assertNull(ClientRaceCache.kingdom());
        assertNull(ClientRaceCache.kingdomRank());
        assertTrue(ClientRaceCache.kingdomSummaries().isEmpty());
    }
}
