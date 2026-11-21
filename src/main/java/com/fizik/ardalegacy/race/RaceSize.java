package com.fizik.ardalegacy.race;

public final class RaceSize {
    private RaceSize() {
    }

    public static float scaleFor(Race race, boolean bearForm) {
        return scaleFor(race, bearForm, 1.25D);
    }

    public static float scaleFor(Race race, boolean bearForm, double trollScale) {
        if (race == Race.TROLL) {
            return (float) trollScale;
        }
        if (race == Race.BEORNING && bearForm) {
            return 1.15f;
        }
        return 1.0f;
    }
}
