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
}
