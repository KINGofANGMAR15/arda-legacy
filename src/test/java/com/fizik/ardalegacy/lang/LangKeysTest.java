package com.fizik.ardalegacy.lang;

import com.fizik.ardalegacy.artifact.ArtifactAbility;
import com.fizik.ardalegacy.city.Capital;
import com.fizik.ardalegacy.quest.Quest;
import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.race.RaceAbility;
import com.fizik.ardalegacy.ring.ArdaRing;
import com.fizik.ardalegacy.ring.RingTier;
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
        for (ArtifactAbility ability : ArtifactAbility.values())
            assertTrue(en.contains(ability.translationKey()), ability.translationKey());
        for (com.fizik.ardalegacy.race.RingMode mode : com.fizik.ardalegacy.race.RingMode.values())
            assertTrue(en.contains(mode.translationKey()), mode.translationKey());
        assertTrue(en.contains("ring.ardalegacy.ability.terror"));
        assertTrue(en.contains("ring.ardalegacy.ability.hide"));
        assertTrue(en.contains("message.ardalegacy.ring.bound"));
        assertTrue(en.contains("message.ardalegacy.ring.call"));
        assertTrue(en.contains("artifact.ardalegacy.header"));
        assertTrue(en.contains("artifact.ardalegacy.type.active"));
        assertTrue(en.contains("artifact.ardalegacy.passive.header"));
        assertTrue(en.contains("message.ardalegacy.artifact.activated"));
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
        for (ArdaRing ring : ArdaRing.values()) {
            assertTrue(en.contains(ring.translationKey()), ring.translationKey());
            assertTrue(en.contains(ring.descriptionKey()), ring.descriptionKey());
            assertTrue(en.contains(ring.effectKey()), ring.effectKey());
        }
        for (RingTier tier : RingTier.values())
            assertTrue(en.contains(tier.typeKey()), tier.typeKey());
        for (Quest quest : Quest.values()) {
            assertTrue(en.contains(quest.translationKey()), quest.translationKey());
            assertTrue(en.contains(quest.descriptionKey()), quest.descriptionKey());
        }
        for (Capital capital : Capital.all()) {
            assertTrue(en.contains(capital.translationKey()), capital.translationKey());
            assertTrue(en.contains("npc.ardalegacy.lore." + capital.kingdom().id()));
        }
        for (String role : new String[]{"steward", "captain", "loremaster"}) {
            assertTrue(en.contains("npc.ardalegacy." + role));
            assertTrue(en.contains("dialogue.ardalegacy." + role + ".text"));
        }
        for (String key : new String[]{
                "dialogue.ardalegacy.option.quest_start",
                "dialogue.ardalegacy.option.turnin",
                "dialogue.ardalegacy.option.lore",
                "dialogue.ardalegacy.option.close",
                "quest.ardalegacy.started",
                "quest.ardalegacy.completed",
                "territory.ardalegacy.protected",
                "kingdom.ardalegacy.siege.started",
                "kingdom.ardalegacy.siege.captured",
                "hud.ardalegacy.ring.active",
                "hud.ardalegacy.quest",
                "ring.ardalegacy.man_only",
                "ring.ardalegacy.equip_hint",
                "message.ardalegacy.ring.equipped",
                "message.ardalegacy.ring.unequipped",
                "message.ardalegacy.ring.man_only",
                "command.ardalegacy.ring.ofpower",
                "command.ardalegacy.ring.invalid",
                "command.ardalegacy.city.line"}) {
            assertTrue(en.contains(key), key);
        }
    }
}
