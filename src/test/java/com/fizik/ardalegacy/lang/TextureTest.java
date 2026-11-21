package com.fizik.ardalegacy.lang;

import com.fizik.ardalegacy.race.Race;
import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import static org.junit.jupiter.api.Assertions.*;

class TextureTest {
    private BufferedImage image(String path) throws Exception {
        var stream = getClass().getResourceAsStream(path);
        assertNotNull(stream, path);
        return ImageIO.read(stream);
    }

    @Test void itemTexturesAre16x16() throws Exception {
        for (String name : new String[]{"one_ring", "race_codex"}) {
            BufferedImage img = image("/assets/ardalegacy/textures/item/" + name + ".png");
            assertEquals(16, img.getWidth());
            assertEquals(16, img.getHeight());
        }
    }

    @Test void twelveRaceIconsAre16x16() throws Exception {
        for (Race race : Race.values()) {
            BufferedImage img = image("/assets/ardalegacy/textures/gui/races/" + race.id() + ".png");
            assertEquals(16, img.getWidth());
            assertEquals(16, img.getHeight());
        }
    }
}
