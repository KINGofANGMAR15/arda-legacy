package com.fizik.ardalegacy.race;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RingManagerTest {
    @Test void ringModesFollowRace() {
        assertEquals(RingMode.MAIA_POWER, RingManager.modeFor(Race.MAIA));
        assertEquals(RingMode.STEALTH, RingManager.modeFor(Race.HUMAN));
        assertEquals(RingMode.STEALTH, RingManager.modeFor(Race.TROLL));
    }

    @Test void noRaceMeansNoRingMode() {
        assertNull(RingManager.modeFor(null));
    }
}
