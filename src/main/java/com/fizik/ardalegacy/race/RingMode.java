package com.fizik.ardalegacy.race;

public enum RingMode {
    DARK_LORD("dark_lord"),
    WRAITH("wraith"),
    ISTARI("istari"),
    STEALTH("stealth"),
    /** Legacy mode for a Maia without the Dark Lord special role. */
    MAIA_POWER("maia_power");

    private final String id;

    RingMode(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return "ring.ardalegacy.mode." + id;
    }

    public static RingMode byId(String id) {
        for (RingMode mode : values()) {
            if (mode.id.equals(id)) {
                return mode;
            }
        }
        return null;
    }
}
