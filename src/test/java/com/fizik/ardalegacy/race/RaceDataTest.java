package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.role.SpecialRole;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RaceDataTest {
    @Test void nbtRoundTrip() {
        RaceData data = new RaceData();
        data.setRace(Race.ELF);
        data.setChosen(true);
        data.setSpecialRole(SpecialRole.ISTARI);
        data.setRingActive(true);
        data.setRingMode("stealth");
        data.setLastRaceChange(123);
        data.setRaceAbilityReadyAt(456);
        data.setBearFormUntil(789);
        data.setLifestealUntil(111);
        data.setFallImmuneUntil(222);
        data.setArtifactCooldown(new ResourceLocation("legendarium", "weapon_aeglos"), 1000);

        CompoundTag tag = data.serializeNBT();
        RaceData copy = new RaceData();
        copy.deserializeNBT(tag);

        assertEquals(Race.ELF, copy.getRace());
        assertEquals(SpecialRole.ISTARI, copy.getSpecialRole());
        assertTrue(copy.isChosen());
        assertTrue(copy.isRingActive());
        assertEquals("stealth", copy.getRingMode());
        assertEquals(123, copy.getLastRaceChange());
        assertEquals(456, copy.getRaceAbilityReadyAt());
        assertEquals(789, copy.getBearFormUntil());
        assertEquals(111, copy.getLifestealUntil());
        assertEquals(222, copy.getFallImmuneUntil());
        assertEquals(1000, copy.getArtifactCooldowns().get(new ResourceLocation("legendarium", "weapon_aeglos")));
    }

    @Test void unknownRaceIsNull() {
        RaceData data = new RaceData();
        CompoundTag tag = new CompoundTag();
        tag.putString("Race", "saruman");
        data.deserializeNBT(tag);
        assertNull(data.getRace());
        assertFalse(data.hasRace());
    }

    @Test void copyFromResetsRingActive() {
        RaceData old = new RaceData();
        old.setRace(Race.MAIA);
        old.setChosen(true);
        old.setSpecialRole(SpecialRole.DARK_LORD);
        old.setRingActive(true);
        old.setRaceAbilityReadyAt(99);
        RaceData fresh = new RaceData();
        fresh.copyFrom(old);
        assertEquals(Race.MAIA, fresh.getRace());
        assertEquals(SpecialRole.DARK_LORD, fresh.getSpecialRole());
        assertTrue(fresh.isChosen());
        assertFalse(fresh.isRingActive());
        assertEquals(99, fresh.getRaceAbilityReadyAt());
    }
}
