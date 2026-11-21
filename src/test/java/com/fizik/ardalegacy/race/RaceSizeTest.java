package com.fizik.ardalegacy.race;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RaceSizeTest {
    @Test void trollScale() {
        assertEquals(1.25f, RaceSize.scaleFor(Race.TROLL, false), 0.001f);
    }

    @Test void bearScale() {
        assertEquals(1.15f, RaceSize.scaleFor(Race.BEORNING, true), 0.001f);
    }

    @Test void normalScale() {
        assertEquals(1.0f, RaceSize.scaleFor(Race.ELF, false), 0.001f);
        assertEquals(1.0f, RaceSize.scaleFor(Race.BEORNING, false), 0.001f);
    }

    @Test void configuredTrollScaleIsSharedWithTheRenderer() {
        assertEquals(1.5f, RaceSize.scaleFor(Race.TROLL, false, 1.5), 0.001f);
        assertEquals(1.15f, RaceSize.scaleFor(Race.BEORNING, true, 1.5), 0.001f);
        assertEquals(1.0f, RaceSize.scaleFor(Race.ELF, false, 1.5), 0.001f);
    }
}
