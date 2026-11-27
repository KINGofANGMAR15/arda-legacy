package com.fizik.ardalegacy.ring;

import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CuriosIntegrationResourcesTest {
    @Test
    void playerHasARingSlot() throws Exception {
        String json = resource("/data/ardalegacy/curios/entities/player.json");
        assertTrue(json.contains("\"player\""), json);
        assertTrue(json.contains("\"ring\""), json);
    }

    @Test
    void everyLesserRingIsInTheCuriosRingTag() throws Exception {
        String json = resource("/data/curios/tags/items/ring.json");
        for (ArdaRing ring : ArdaRing.values()) {
            assertTrue(json.contains("ardalegacy:" + ring.id()),
                    () -> "missing " + ring.id() + " from curios:ring tag");
        }
    }

    private static String resource(String path) throws Exception {
        try (InputStream stream = CuriosIntegrationResourcesTest.class.getResourceAsStream(path)) {
            assertNotNull(stream, path);
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
