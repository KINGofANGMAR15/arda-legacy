package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.role.SpecialRole;

public final class RaceSize {
    private static final float PLAYER_HEIGHT = 1.8f;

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

    public static float widthScale(RaceData data, boolean bearForm, double trollScale) {
        return specialHeight(data) > 0 ? specialHeight(data) : scaleFor(data.getRace(), bearForm, trollScale);
    }

    public static float heightScale(RaceData data, boolean bearForm, double trollScale) {
        return specialHeight(data) > 0 ? specialHeight(data) : scaleFor(data.getRace(), bearForm, trollScale);
    }

    private static float specialHeight(RaceData data) {
        if (data == null) {
            return 0.0f;
        }
        if (data.getSpecialRole() == SpecialRole.DARK_LORD) {
            return 3.0f / PLAYER_HEIGHT;
        }
        if (data.getSpecialRole() == SpecialRole.NAZGUL) {
            return 2.5f / PLAYER_HEIGHT;
        }
        return 0.0f;
    }
}
