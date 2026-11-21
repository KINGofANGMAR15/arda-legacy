package com.fizik.ardalegacy.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ArdaConfigTest {
    @Test void dominationDefaults() {
        assertEquals(5, ArdaConfig.DOMINATION_MAX_SERVANTS.getDefault());
        assertEquals(300, ArdaConfig.DOMINATION_DURATION_SECONDS.getDefault());
        assertEquals(false, ArdaConfig.DOMINATION_PVP.getDefault());
        assertEquals(false, ArdaConfig.PVP_ABILITIES.getDefault());
        assertEquals(true, ArdaConfig.BUFF_ALL_PLAYERS.getDefault());
    }

    @Test void raceAndHudDefaults() {
        assertEquals(300, ArdaConfig.RACE_CHANGE_COOLDOWN_SECONDS.getDefault());
        assertEquals(24, ArdaConfig.HEARING_RADIUS.getDefault());
        assertEquals(false, ArdaConfig.HEARING_INCLUDE_PLAYERS.getDefault());
        assertEquals(true, ArdaConfig.HUD_ENABLED.getDefault());
    }
}
