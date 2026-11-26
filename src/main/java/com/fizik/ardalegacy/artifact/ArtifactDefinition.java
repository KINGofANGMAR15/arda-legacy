package com.fizik.ardalegacy.artifact;

import net.minecraft.resources.ResourceLocation;

/**
 * A single Legendarium artifact, loaded from data/ardalegacy/artifacts.json.
 */
public record ArtifactDefinition(
        ResourceLocation item,
        ArtifactAbility ability,
        int cooldownTicks,
        String favored,
        Passive passive) {

    public ArtifactDefinition {
        if (item == null || ability == null) {
            throw new IllegalArgumentException("artifact item and ability are required");
        }
        cooldownTicks = Math.max(1, cooldownTicks);
        favored = favored == null ? "" : favored;
        passive = passive == null ? Passive.NONE : passive;
    }

    public int cooldownSeconds() {
        return Math.max(1, cooldownTicks / 20);
    }

    public String abilityTranslationKey() {
        return ability.translationKey();
    }

    /** Permanent bonuses applied while the artifact is held. */
    public record Passive(
            double maxHealth,
            double attack,
            double armor,
            double movementSpeed,
            double attackSpeed,
            double luck,
            double lifesteal,
            boolean nightVision,
            boolean slowFalling,
            boolean haste,
            boolean undeadAura,
            boolean animalFriend) {

        public static final Passive NONE = new Passive(0, 0, 0, 0, 0, 0, 0,
                false, false, false, false, false);

        public boolean hasAny() {
            return maxHealth != 0 || attack != 0 || armor != 0
                    || movementSpeed != 0 || attackSpeed != 0 || luck != 0
                    || lifesteal != 0 || nightVision || slowFalling || haste
                    || undeadAura || animalFriend;
        }
    }
}
