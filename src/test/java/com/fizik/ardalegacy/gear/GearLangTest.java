package com.fizik.ardalegacy.gear;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GearLangTest {
    @Test
    void allGearKeysExistInBothLanguages() throws Exception {
        JsonObject en = load("en_us");
        JsonObject ru = load("ru_ru");
        for (GearPiece piece : GearPiece.all()) {
            assertKey(en, piece.translationKey());
            assertKey(ru, piece.translationKey());
        }
        for (GearSet set : GearSet.values()) {
            assertKey(en, set.translationKey());
            assertKey(ru, set.translationKey());
        }
        for (String key : new String[]{
                "item.ardalegacy.morgul_blade",
                "tooltip.ardalegacy.gear.role",
                "message.ardalegacy.gear.restricted",
                "tooltip.ardalegacy.morgul.restricted",
                "tooltip.ardalegacy.morgul.decay",
                "tooltip.ardalegacy.morgul.used",
                "effect.ardalegacy.morgul_decay",
                "command.ardalegacy.role.witchking_nazgul",
                "command.ardalegacy.role.witchking_granted",
                "command.ardalegacy.role.witchking_set",
                "command.ardalegacy.form.dark_lord_only",
                "command.ardalegacy.form.fair_on",
                "command.ardalegacy.form.fair_off",
                "command.ardalegacy.form.nazgul_only",
                "command.ardalegacy.form.spirit_on",
                "command.ardalegacy.form.spirit_off"
        }) {
            assertKey(en, key);
            assertKey(ru, key);
        }
    }

    private static JsonObject load(String locale) throws Exception {
        InputStream stream = GearLangTest.class.getResourceAsStream(
                "/assets/ardalegacy/lang/" + locale + ".json");
        assertNotNull(stream);
        return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8))
                .getAsJsonObject();
    }

    private static void assertKey(JsonObject json, String key) {
        assertTrue(json.has(key), key);
    }
}
