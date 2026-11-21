package com.fizik.ardalegacy.dominion;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class DominionDataTest {
    @Test void nbtRoundTrip() {
        UUID entity = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        DominionData data = new DominionData();
        data.add(entity, new DominionData.Entry(owner, new ResourceLocation("minecraft", "overworld"), 1234, "arda12345678"));
        CompoundTag tag = data.save(new CompoundTag());
        DominionData copy = DominionData.load(tag);
        assertEquals(owner, copy.get(entity).owner());
        assertEquals(1234, copy.get(entity).expiresAt());
        assertEquals("arda12345678", copy.get(entity).teamName());
    }

    @Test void teamNameIsStableAndShort() {
        UUID owner = UUID.randomUUID();
        String a = DominionManager.teamName(owner);
        String b = DominionManager.teamName(owner);
        assertEquals(a, b);
        assertTrue(a.startsWith("arda"));
        assertTrue(a.length() <= 16);
    }

    @Test void bossIds() {
        assertTrue(DominionManager.isBossId(new ResourceLocation("minecraft", "ender_dragon")));
        assertTrue(DominionManager.isBossId(new ResourceLocation("minecraft", "wither")));
        assertFalse(DominionManager.isBossId(new ResourceLocation("minecraft", "zombie")));
    }
}
