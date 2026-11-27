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
        data.setRingCorruption(4);
        data.setRingCorruptionUpdatedAt(321);
        data.setRingWrathReadyAt(654);
        data.setRingCallReadyAt(987);
        data.setRingAbilityReadyAt(135);
        data.setLastRaceChange(123);
        data.setRaceAbilityReadyAt(456);
        data.setBearFormUntil(789);
        data.setLifestealUntil(111);
        data.setFallImmuneUntil(222);
        data.setArtifactCooldown(new ResourceLocation("legendarium", "weapon_aeglos"), 1000);
        data.setEquippedRing("nenya");

        CompoundTag tag = data.serializeNBT();
        RaceData copy = new RaceData();
        copy.deserializeNBT(tag);

        assertEquals(Race.ELF, copy.getRace());
        assertEquals(SpecialRole.ISTARI, copy.getSpecialRole());
        assertTrue(copy.isChosen());
        assertTrue(copy.isRingActive());
        assertEquals("stealth", copy.getRingMode());
        assertEquals(4, copy.getRingCorruption());
        assertEquals(321, copy.getRingCorruptionUpdatedAt());
        assertEquals(654, copy.getRingWrathReadyAt());
        assertEquals(987, copy.getRingCallReadyAt());
        assertEquals(135, copy.getRingAbilityReadyAt());
        assertEquals(123, copy.getLastRaceChange());
        assertEquals(456, copy.getRaceAbilityReadyAt());
        assertEquals(789, copy.getBearFormUntil());
        assertEquals(111, copy.getLifestealUntil());
        assertEquals(222, copy.getFallImmuneUntil());
        assertEquals(1000, copy.getArtifactCooldowns().get(new ResourceLocation("legendarium", "weapon_aeglos")));
        assertEquals("nenya", copy.getEquippedRing());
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
        old.setEquippedRing("narya");
        RaceData fresh = new RaceData();
        fresh.copyFrom(old);
        assertEquals(Race.MAIA, fresh.getRace());
        assertEquals(SpecialRole.DARK_LORD, fresh.getSpecialRole());
        assertTrue(fresh.isChosen());
        assertFalse(fresh.isRingActive());
        assertEquals(99, fresh.getRaceAbilityReadyAt());
        assertEquals("narya", fresh.getEquippedRing());
    }
}
