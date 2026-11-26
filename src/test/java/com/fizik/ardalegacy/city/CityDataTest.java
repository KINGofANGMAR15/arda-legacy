package com.fizik.ardalegacy.city;

import com.fizik.ardalegacy.kingdom.Kingdom;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CityDataTest {
    @Test void capitalCoordinatesAreUniqueAndInTheWorld() {
        Set<String> centers = new HashSet<>();
        for (Capital capital : Capital.all()) {
            assertTrue(capital.x() > -512 && capital.x() < 7680, capital.name());
            assertTrue(capital.z() > 512 && capital.z() < 8192, capital.name());
            assertTrue(capital.radius() >= 20, capital.name());
            assertTrue(centers.add(capital.x() + ":" + capital.z()), capital.name());
        }
        assertEquals(12, Capital.all().size());
        assertEquals(Capital.GONDOR, Capital.of(Kingdom.GONDOR));
    }

    @Test void recordsRoundTrip() {
        CityData data = CityData.create();
        data.markBuilt(Kingdom.GONDOR, 77, 1234L);
        data.markBuilt(Kingdom.MORDOR, 64, 9999L);

        CityData copy = CityData.load(data.save(new CompoundTag()));
        assertEquals(2, copy.cities().size());
        assertTrue(copy.record(Kingdom.GONDOR).built());
        assertEquals(77, copy.record(Kingdom.GONDOR).baseY());
        assertEquals(9999L, copy.record(Kingdom.MORDOR).builtAt());
        assertNull(copy.record(Kingdom.SHIRE));
    }

    @Test void clearingRemovesRecord() {
        CityData data = CityData.create();
        data.markBuilt(Kingdom.ROHAN, 70, 1L);
        data.clear(Kingdom.ROHAN);
        assertNull(data.record(Kingdom.ROHAN));
    }
}
