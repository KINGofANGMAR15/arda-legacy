package com.fizik.ardalegacy.race;

public final class RaceSize {
    private RaceSize() {
    }

    public static float scaleFor(Race race, boolean bearForm) {
        if (race == Race.TROLL) {
            return 1.25f;
        }
        if (race == Race.BEORNING && bearForm) {
            return 1.15f;
        }
        return 1.0f;
    }
}
