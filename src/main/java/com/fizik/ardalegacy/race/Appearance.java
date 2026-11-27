package com.fizik.ardalegacy.race;

/** How a player should be rendered to other clients. */
public enum Appearance {
    NORMAL("normal"),
    FAIR_FORM("fair_form"),
    NAZGUL_INVISIBLE("nazgul_invisible"),
    NAZGUL_CLOAK("nazgul_cloak"),
    NAZGUL_SPIRIT("nazgul_spirit");

    private final String id;

    Appearance(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public boolean isGhost() {
        return this == FAIR_FORM || this == NAZGUL_SPIRIT || this == NAZGUL_CLOAK;
    }

    public static Appearance byId(String id) {
        for (Appearance appearance : values()) {
            if (appearance.id.equals(id)) {
                return appearance;
            }
        }
        return NORMAL;
    }
}
