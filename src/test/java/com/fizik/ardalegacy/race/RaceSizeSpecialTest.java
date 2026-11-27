package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.role.SpecialRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RaceSizeSpecialTest {
    @Test
    void darkLordIsThreeBlocksTallWithProportionalWidth() {
        RaceData data = new RaceData();
        data.setRace(Race.MAIA);
        data.setSpecialRole(SpecialRole.DARK_LORD);
        assertEquals(3.0f / 1.8f, RaceSize.heightScale(data, false, 1.25D), 0.0001f);
        assertEquals(3.0f / 1.8f, RaceSize.widthScale(data, false, 1.25D), 0.0001f);
    }

    @Test
    void nazgulIsTwoAndAHalfBlocksTallWithProportionalWidth() {
        RaceData data = new RaceData();
        data.setRace(Race.HUMAN);
        data.setSpecialRole(SpecialRole.NAZGUL);
        assertEquals(2.5f / 1.8f, RaceSize.heightScale(data, false, 1.25D), 0.0001f);
        assertEquals(2.5f / 1.8f, RaceSize.widthScale(data, false, 1.25D), 0.0001f);
    }

    @Test
    void normalRaceKeepsLegacySize() {
        RaceData data = new RaceData();
        data.setRace(Race.HUMAN);
        assertEquals(1.0f, RaceSize.heightScale(data, false, 1.25D));
        assertEquals(1.0f, RaceSize.widthScale(data, false, 1.25D));
    }
}
