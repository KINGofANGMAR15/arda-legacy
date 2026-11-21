package com.fizik.ardalegacy.race;

public enum RaceAbility {
    AINURS_PRESENCE("ainurs_presence", 90),
    LAST_STAND("last_stand", 90),
    ELVEN_GRACE("elven_grace", 60),
    STONEFORM("stoneform", 70),
    SECOND_BREAKFAST("second_breakfast", 50),
    BLOODLUST("bloodlust", 60),
    BERSERK("berserk", 90),
    CAVE_STALKER("cave_stalker", 50),
    SCUTTLE("scuttle", 40),
    BEAR_FORM("bear_form", 120),
    TWILIGHT_GRACE("twilight_grace", 70),
    STONEHIDE("stonehide", 120);

    private final String id;
    private final int cooldownSeconds;

    RaceAbility(String id, int cooldownSeconds) {
        this.id = id;
        this.cooldownSeconds = cooldownSeconds;
    }

    public String id() {
        return id;
    }

    public int cooldownTicks() {
        return cooldownSeconds * 20;
    }

    public String translationKey() {
        return "ability.ardalegacy." + id;
    }
}
