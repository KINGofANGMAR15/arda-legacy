package com.fizik.ardalegacy.race;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppearanceDataTest {
    @Test
    void appearanceFlagsSurviveNbt() {
        RaceData data = new RaceData();
        data.setFairForm(true);
        data.setSpiritForm(true);
        data.setWitchKing(true);
        data.setMorgulDecay(true);
        CompoundTag tag = data.serializeNBT();
        RaceData loaded = new RaceData();
        loaded.deserializeNBT(tag);
        assertTrue(loaded.isFairForm());
        assertTrue(loaded.isSpiritForm());
        assertTrue(loaded.isWitchKing());
        assertTrue(loaded.hasMorgulDecay());
    }

    @Test
    void appearanceIsTransientAndDefaultsToNormal() {
        RaceData data = new RaceData();
        data.setAppearance(Appearance.NAZGUL_SPIRIT);
        CompoundTag tag = data.serializeNBT();
        RaceData loaded = new RaceData();
        loaded.deserializeNBT(tag);
        assertEquals(Appearance.NORMAL, loaded.getAppearance());
    }

    @Test
    void copyFromCopiesAppearanceFlags() {
        RaceData source = new RaceData();
        source.setFairForm(true);
        source.setWitchKing(true);
        source.setAppearance(Appearance.FAIR_FORM);
        RaceData copy = new RaceData();
        copy.copyFrom(source);
        assertTrue(copy.isFairForm());
        assertTrue(copy.isWitchKing());
        assertFalse(copy.hasMorgulDecay());
        assertEquals(Appearance.FAIR_FORM, copy.getAppearance());
    }
}
