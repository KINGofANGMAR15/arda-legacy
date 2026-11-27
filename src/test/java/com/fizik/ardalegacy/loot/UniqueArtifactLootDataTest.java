package com.fizik.ardalegacy.loot;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UniqueArtifactLootDataTest {
    @Test
    void artifactCanOnlyBeClaimedOnce() {
        UniqueArtifactLootData data = UniqueArtifactLootData.create();
        assertTrue(data.claim("legendarium:weapon_saruman"));
        assertTrue(data.isClaimed("legendarium:weapon_saruman"));
        assertFalse(data.claim("legendarium:weapon_saruman"));
        assertEquals(1, data.claimedCount());
    }

    @Test
    void silmarilIsNeverClaimed() {
        UniqueArtifactLootData data = UniqueArtifactLootData.create();
        assertTrue(data.claim("legendarium:silmaril"));
        assertTrue(data.claim("legendarium:silmaril"));
        assertFalse(data.isClaimed("legendarium:silmaril"));
        assertEquals(0, data.claimedCount());
    }

    @Test
    void claimedSetSurvivesNbtRoundTrip() {
        UniqueArtifactLootData data = UniqueArtifactLootData.create();
        data.claim("legendarium:weapon_aeglos");
        data.claim("legendarium:arkenstone");
        CompoundTag tag = data.save(new CompoundTag());
        UniqueArtifactLootData loaded = UniqueArtifactLootData.load(tag);
        assertTrue(loaded.isClaimed("legendarium:weapon_aeglos"));
        assertTrue(loaded.isClaimed("legendarium:arkenstone"));
        assertEquals(2, loaded.claimedCount());
    }
}
