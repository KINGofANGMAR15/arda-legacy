package com.fizik.ardalegacy.kingdom;

import com.fizik.ardalegacy.race.Race;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KingdomRulesTest {
    @Test void thirteenKingdomsAndTwelveJoinable() {
        assertEquals(13, Kingdom.values().length);
        assertEquals(12, Kingdom.joinable().size());
        assertFalse(Kingdom.joinable().contains(Kingdom.NEUTRAL));
    }

    @Test void racesMatchTheirRealms() {
        assertTrue(Kingdom.GONDOR.allows(Race.HUMAN));
        assertTrue(Kingdom.LOTHLORIEN.allows(Race.ELF));
        assertTrue(Kingdom.EREBOR.allows(Race.DWARF));
        assertTrue(Kingdom.SHIRE.allows(Race.HOBBIT));
        assertTrue(Kingdom.ISENGARD.allows(Race.URUK));
        assertTrue(Kingdom.MORDOR.allows(Race.GOBLIN));
        assertFalse(Kingdom.SHIRE.allows(Race.URUK));
        assertFalse(Kingdom.EREBOR.allows(Race.ELF));
    }

    @Test void ranksCarryPermissions() {
        assertFalse(KingdomRank.RECRUIT.getsBonuses());
        assertTrue(KingdomRank.MEMBER.getsBonuses());
        assertFalse(KingdomRank.MEMBER.canInvite());
        assertTrue(KingdomRank.STEWARD.canInvite());
        assertFalse(KingdomRank.STEWARD.canDeclareWar());
        assertTrue(KingdomRank.KING.canDeclareWar());
    }
}
