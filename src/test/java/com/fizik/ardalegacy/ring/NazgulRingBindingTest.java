package com.fizik.ardalegacy.ring;

import com.fizik.ardalegacy.race.RaceData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NazgulRingBindingTest {
    @Test
    void onlyTheWitchKingRingGrantsTheTitle() {
        assertTrue(ArdaRing.MAN_WITCH_KING.isWitchKingRing());
        assertFalse(ArdaRing.MAN_KHAMUL.isWitchKingRing());
        assertFalse(ArdaRing.NENYA.isWitchKingRing());
    }

    @Test
    void boundRingSurvivesNbtRoundTrip() {
        RaceData data = new RaceData();
        data.setNazgulRing(ArdaRing.MAN_WITCH_KING.id());
        data.setEquippedRing(ArdaRing.MAN_WITCH_KING.id());
        data.setWitchKing(true);

        RaceData loaded = new RaceData();
        loaded.deserializeNBT(data.serializeNBT());

        assertEquals(ArdaRing.MAN_WITCH_KING.id(), loaded.getNazgulRing());
        assertEquals(ArdaRing.MAN_WITCH_KING.id(), loaded.getEquippedRing());
        assertTrue(loaded.isWitchKing());
    }
}
