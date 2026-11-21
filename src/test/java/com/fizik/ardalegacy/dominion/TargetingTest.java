package com.fizik.ardalegacy.dominion;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TargetingTest {
    @Test void teamAllianceMatrix() {
        assertTrue(Targeting.teamsAllied(null, null, true));
        assertFalse(Targeting.teamsAllied(null, null, false));
        assertTrue(Targeting.teamsAllied("red", "red", false));
        assertFalse(Targeting.teamsAllied("red", "blue", true));
    }

    @Test void offensiveTeamTargetsIgnoreTheBuffFlag() {
        assertTrue(Targeting.isOffensiveTeamTarget(null, null, true));
        assertTrue(Targeting.isOffensiveTeamTarget("red", null, true));
        assertFalse(Targeting.isOffensiveTeamTarget("red", "red", true));
        assertFalse(Targeting.isOffensiveTeamTarget(null, null, false));
        assertFalse(Targeting.isOffensiveTeamTarget("red", "blue", false));
    }
}
