package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.role.SpecialRole;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RingManagerTest {
    @Test void ringModesFollowRace() {
        assertEquals(RingMode.MAIA_POWER, RingManager.modeFor(Race.MAIA));
        assertEquals(RingMode.STEALTH, RingManager.modeFor(Race.HUMAN));
        assertEquals(RingMode.STEALTH, RingManager.modeFor(Race.TROLL));
    }

    @Test void noRaceMeansNoRingMode() {
        assertNull(RingManager.modeFor((Race) null));
        assertNull(RingManager.modeFor((RaceData) null));
    }

    @Test void specialRolesOverrideTheRingMode() {
        RaceData data = new RaceData();
        data.setRace(Race.MAIA);
        data.setSpecialRole(SpecialRole.DARK_LORD);
        assertEquals(RingMode.DARK_LORD, RingManager.modeFor(data));

        data.setSpecialRole(SpecialRole.NAZGUL);
        assertEquals(RingMode.WRAITH, RingManager.modeFor(data));

        data.setSpecialRole(SpecialRole.ISTARI);
        assertEquals(RingMode.ISTARI, RingManager.modeFor(data));

        data.setSpecialRole(null);
        assertEquals(RingMode.MAIA_POWER, RingManager.modeFor(data));

        data.setRace(Race.HUMAN);
        assertEquals(RingMode.STEALTH, RingManager.modeFor(data));
    }
}
