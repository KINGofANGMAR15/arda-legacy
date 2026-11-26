package com.fizik.ardalegacy.artifact;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Classpath-backed registry of Legendarium artifacts.  It works on both the
 * client (tooltips) and the dedicated server (abilities) and never hard-links
 * against Legendarium classes, so the mod still loads when Legendarium is
 * absent.
 */
public final class ArtifactRegistry {
    public static final String RESOURCE = "/data/ardalegacy/artifacts.json";
    private static final Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    private static volatile Map<ResourceLocation, ArtifactDefinition> cache;

    private ArtifactRegistry() {
    }

    public static Map<ResourceLocation, ArtifactDefinition> entries() {
        Map<ResourceLocation, ArtifactDefinition> local = cache;
        if (local == null) {
            synchronized (ArtifactRegistry.class) {
                local = cache;
                if (local == null) {
                    local = loadBuiltin();
                    cache = local;
                }
            }
        }
        return local;
    }

    public static ArtifactDefinition find(ResourceLocation item) {
        if (item == null) {
            return null;
        }
        return entries().get(item);
    }

    public static ArtifactDefinition find(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return find(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    private static Map<ResourceLocation, ArtifactDefinition> loadBuiltin() {
        try (InputStream stream = ArtifactRegistry.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                LOGGER.error("Missing artifact data {}", RESOURCE);
                return Collections.emptyMap();
            }
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return parse(reader);
            }
        } catch (Exception exception) {
            LOGGER.error("Could not load artifact data {}", RESOURCE, exception);
            return Collections.emptyMap();
        }
    }

    /** Visible for unit tests. */
    public static Map<ResourceLocation, ArtifactDefinition> parse(Reader reader) {
        JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
        JsonArray array = root.has("artifacts") ? root.getAsJsonArray("artifacts") : new JsonArray();
        Map<ResourceLocation, ArtifactDefinition> result = new LinkedHashMap<>();
        for (JsonElement element : array) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject object = element.getAsJsonObject();
            String itemId = getString(object, "item", "");
            String abilityId = getString(object, "ability", "");
            ResourceLocation item = ResourceLocation.tryParse(itemId);
            ArtifactAbility ability = ArtifactAbility.byId(abilityId);
            if (item == null || ability == null) {
                LOGGER.warn("Skipping artifact with invalid item/ability: {} / {}", itemId, abilityId);
                continue;
            }
            int cooldown = object.has("cooldown")
                    ? Math.max(1, object.get("cooldown").getAsInt()) * 20
                    : 600;
            ArtifactDefinition.Passive passive = parsePassive(object);
            ArtifactDefinition definition = new ArtifactDefinition(
                    item, ability, cooldown, getString(object, "favored", ""), passive);
            if (result.putIfAbsent(item, definition) != null) {
                LOGGER.warn("Duplicate artifact entry for {}", item);
            }
        }
        return Collections.unmodifiableMap(result);
    }

    private static ArtifactDefinition.Passive parsePassive(JsonObject object) {
        if (!object.has("passive") || !object.get("passive").isJsonObject()) {
            return ArtifactDefinition.Passive.NONE;
        }
        JsonObject passive = object.getAsJsonObject("passive");
        return new ArtifactDefinition.Passive(
                number(passive, "max_health"),
                number(passive, "attack"),
                number(passive, "armor"),
                number(passive, "movement_speed"),
                number(passive, "attack_speed"),
                number(passive, "luck"),
                number(passive, "lifesteal"),
                bool(passive, "night_vision"),
                bool(passive, "slow_falling"),
                bool(passive, "haste"),
                bool(passive, "undead_aura"),
                bool(passive, "animal_friend"));
    }

    private static String getString(JsonObject object, String key, String fallback) {
        return object.has(key) && object.get(key).isJsonPrimitive()
                ? object.get(key).getAsString() : fallback;
    }

    private static double number(JsonObject object, String key) {
        return object.has(key) ? object.get(key).getAsDouble() : 0.0D;
    }

    private static boolean bool(JsonObject object, String key) {
        return object.has(key) && object.get(key).getAsBoolean();
    }
}
