package com.fizik.ardalegacy.race;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RaceManagerTest {
    @Test void firstChoiceAlwaysAllowed() {
        RaceData data = new RaceData();
        assertTrue(RaceManager.canChangeRace(data, 1000, 6000));
    }

    @Test void cooldownBlocksThenAllows() {
        RaceData data = new RaceData();
        data.setChosen(true);
        data.setLastRaceChange(1000);
        assertFalse(RaceManager.canChangeRace(data, 2000, 6000));
        assertFalse(RaceManager.canChangeRace(data, 6999, 6000));
        assertTrue(RaceManager.canChangeRace(data, 7000, 6000));
    }
}
