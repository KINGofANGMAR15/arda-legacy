package com.fizik.ardalegacy.race;

public enum RingMode {
    MAIA_POWER("maia_power"),
    STEALTH("stealth");

    private final String id;

    RingMode(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }
}
