package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.dominion.Targeting;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RaceAbilityTest {
    @Test void canUseRequiresRaceAndReadyTime() {
        RaceData data = new RaceData();
        assertFalse(RaceAbilities.canUse(data, 100));
        data.setRace(Race.ELF);
        data.setRaceAbilityReadyAt(200);
        assertFalse(RaceAbilities.canUse(data, 199));
        assertTrue(RaceAbilities.canUse(data, 200));
    }

    @Test void teamAllyRule() {
        assertTrue(Targeting.teamsAllied(null, null, true));
        assertFalse(Targeting.teamsAllied(null, null, false));
        assertTrue(Targeting.teamsAllied("red", "red", false));
        assertFalse(Targeting.teamsAllied("red", "blue", true));
    }
}
