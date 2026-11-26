package com.fizik.ardalegacy.lang;

import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.race.RaceAbility;
import com.fizik.ardalegacy.kingdom.Kingdom;
import com.fizik.ardalegacy.kingdom.KingdomRank;
import com.fizik.ardalegacy.role.SpecialRole;
import com.fizik.ardalegacy.role.SpecialRoleAbility;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class LangKeysTest {
    private Set<String> keys(String lang) throws Exception {
        var stream = getClass().getResourceAsStream("/assets/ardalegacy/lang/" + lang + ".json");
        assertNotNull(stream, lang);
        JsonObject json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        return new HashSet<>(json.keySet());
    }

    @Test void enAndRuHaveSameKeys() throws Exception {
        assertEquals(keys("en_us"), keys("ru_ru"));
    }

    @Test void requiredKeysExist() throws Exception {
        Set<String> en = keys("en_us");
        for (Race race : Race.values()) {
            assertTrue(en.contains(race.translationKey()), race.translationKey());
            assertTrue(en.contains(race.descriptionKey()), race.descriptionKey());
        }
        for (RaceAbility ability : RaceAbility.values())
            assertTrue(en.contains(ability.translationKey()), ability.translationKey());
        for (SpecialRole role : SpecialRole.values()) {
            assertTrue(en.contains(role.translationKey()), role.translationKey());
            assertTrue(en.contains(role.descriptionKey()), role.descriptionKey());
        }
        for (SpecialRoleAbility ability : SpecialRoleAbility.values())
            assertTrue(en.contains(ability.translationKey()), ability.translationKey());
        for (Kingdom kingdom : Kingdom.values()) {
            assertTrue(en.contains(kingdom.translationKey()), kingdom.translationKey());
            assertTrue(en.contains(kingdom.translationKey() + ".desc"));
        }
        for (KingdomRank rank : KingdomRank.values())
            assertTrue(en.contains(rank.translationKey()), rank.translationKey());
        assertTrue(en.contains("screen.ardalegacy.kingdom.title"));
        assertTrue(en.contains("screen.ardalegacy.kingdom.join"));
        assertTrue(en.contains("chat.ardalegacy.kingdom"));
        assertTrue(en.contains("item.ardalegacy.one_ring"));
        assertTrue(en.contains("item.ardalegacy.race_codex"));
        assertTrue(en.contains("itemGroup.ardalegacy"));
        assertTrue(en.contains("key.ardalegacy.race_ability"));
        assertTrue(en.contains("key.categories.ardalegacy"));
        assertTrue(en.contains("screen.ardalegacy.race.title"));
        assertTrue(en.contains("hud.ardalegacy.race"));
    }
}
