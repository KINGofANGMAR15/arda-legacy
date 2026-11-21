package com.fizik.ardalegacy.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClientRaceCacheTest {
    @Test void cooldownIsClampedAndTicksDown() {
        ClientRaceCache.update("elf", true, false, 200, 0, 100);
        assertEquals(100, ClientRaceCache.cooldownTicks());
        assertFalse(ClientRaceCache.abilityReady());
        ClientRaceCache.tick();
        assertEquals(99, ClientRaceCache.cooldownTicks());
        ClientRaceCache.update("elf", true, false, 50, 0, 100);
        assertEquals(0, ClientRaceCache.cooldownTicks());
        assertTrue(ClientRaceCache.abilityReady());
    }

    @Test void unknownRaceIsNull() {
        ClientRaceCache.update("saruman", false, false, 0, 0, 0);
        assertNull(ClientRaceCache.race());
    }
}
