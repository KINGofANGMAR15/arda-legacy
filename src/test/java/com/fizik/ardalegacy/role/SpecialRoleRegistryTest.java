package com.fizik.ardalegacy.role;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SpecialRoleRegistryTest {
    @Test void hardLimitsAreEnforced() {
        SpecialRoleRegistry registry = new SpecialRoleRegistry();
        for (int i = 0; i < 9; i++) {
            assertTrue(registry.assign(UUID.randomUUID(), SpecialRole.NAZGUL));
        }
        assertEquals(9, registry.count(SpecialRole.NAZGUL));
        assertTrue(registry.isFull(SpecialRole.NAZGUL));
        assertFalse(registry.assign(UUID.randomUUID(), SpecialRole.NAZGUL));

        assertTrue(registry.assign(UUID.randomUUID(), SpecialRole.DARK_LORD));
        assertFalse(registry.assign(UUID.randomUUID(), SpecialRole.DARK_LORD));

        for (int i = 0; i < 3; i++) {
            assertTrue(registry.assign(UUID.randomUUID(), SpecialRole.ISTARI));
        }
        assertFalse(registry.assign(UUID.randomUUID(), SpecialRole.ISTARI));
    }

    @Test void reassigningMovesTheSlot() {
        SpecialRoleRegistry registry = new SpecialRoleRegistry();
        UUID player = UUID.randomUUID();
        assertTrue(registry.assign(player, SpecialRole.NAZGUL));
        assertEquals(1, registry.count(SpecialRole.NAZGUL));

        assertTrue(registry.assign(player, SpecialRole.DARK_LORD));
        assertEquals(0, registry.count(SpecialRole.NAZGUL));
        assertEquals(1, registry.count(SpecialRole.DARK_LORD));
        assertEquals(SpecialRole.DARK_LORD, registry.get(player));

        assertTrue(registry.assign(player, SpecialRole.DARK_LORD));
        assertEquals(1, registry.count(SpecialRole.DARK_LORD));
    }

    @Test void clearingFreesTheSlot() {
        SpecialRoleRegistry registry = new SpecialRoleRegistry();
        UUID player = UUID.randomUUID();
        registry.assign(player, SpecialRole.ISTARI);
        assertEquals(SpecialRole.ISTARI, registry.clear(player));
        assertNull(registry.get(player));
        assertEquals(0, registry.count(SpecialRole.ISTARI));
        assertNull(registry.clear(player));
    }

    @Test void nbtRoundTrip() {
        SpecialRoleRegistry registry = new SpecialRoleRegistry();
        UUID nazgul = UUID.randomUUID();
        UUID darkLord = UUID.randomUUID();
        UUID istari = UUID.randomUUID();
        registry.assign(nazgul, SpecialRole.NAZGUL);
        registry.assign(darkLord, SpecialRole.DARK_LORD);
        registry.assign(istari, SpecialRole.ISTARI);

        CompoundTag tag = registry.save();
        SpecialRoleRegistry copy = SpecialRoleRegistry.load(tag);

        assertEquals(SpecialRole.NAZGUL, copy.get(nazgul));
        assertEquals(SpecialRole.DARK_LORD, copy.get(darkLord));
        assertEquals(SpecialRole.ISTARI, copy.get(istari));
        assertEquals(1, copy.count(SpecialRole.NAZGUL));
        assertEquals(1, copy.count(SpecialRole.DARK_LORD));
        assertEquals(1, copy.count(SpecialRole.ISTARI));
    }

    @Test void loadCannotExceedLimits() {
        CompoundTag tag = new CompoundTag();
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < 2; i++) {
            CompoundTag extra = new CompoundTag();
            extra.putUUID("Player", UUID.randomUUID());
            extra.putString("Role", "dark_lord");
            list.add(extra);
        }
        tag.put("Roles", list);
        SpecialRoleRegistry copy = SpecialRoleRegistry.load(tag);
        assertEquals(SpecialRole.DARK_LORD.limit(), copy.count(SpecialRole.DARK_LORD));
    }
}
