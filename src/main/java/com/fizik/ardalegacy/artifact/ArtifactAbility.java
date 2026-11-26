package com.fizik.ardalegacy.artifact;

import java.util.Arrays;

/**
 * Active abilities used by Legendarium artifacts.
 *
 * <p>The numeric radius is the default area of effect in blocks.  Individual
 * artifacts may override the cooldown in artifacts.json.</p>
 */
public enum ArtifactAbility {
    HOLY_NOVA("holy_nova", 8.0D),
    FIRE_NOVA("fire_nova", 6.0D),
    FROST_NOVA("frost_nova", 7.0D),
    LIGHTNING("lightning", 16.0D),
    GROUND_SLAM("ground_slam", 6.0D),
    WHIRLWIND("whirlwind", 5.0D),
    DASH("dash", 6.0D),
    SHIELD("shield", 8.0D),
    HEAL("heal", 8.0D),
    FEAR("fear", 8.0D),
    RALLY("rally", 10.0D),
    ARROW_RAIN("arrow_rain", 8.0D),
    STEALTH("stealth", 0.0D),
    LIFESTEAL("lifesteal", 0.0D),
    POISON("poison", 6.0D),
    STONE_SKIN("stone_skin", 0.0D),
    BEAST_CALL("beast_call", 6.0D),
    ARCANE("arcane", 6.0D),
    GREED("greed", 8.0D),
    LIGHT_OF_TREES("light_of_trees", 10.0D);

    private final String id;
    private final double radius;

    ArtifactAbility(String id, double radius) {
        this.id = id;
        this.radius = radius;
    }

    public String id() {
        return id;
    }

    public double radius() {
        return radius;
    }

    public String translationKey() {
        return "artifact.ardalegacy.ability." + id;
    }

    public static ArtifactAbility byId(String id) {
        return Arrays.stream(values())
                .filter(ability -> ability.id.equals(id))
                .findFirst()
                .orElse(null);
    }
}
