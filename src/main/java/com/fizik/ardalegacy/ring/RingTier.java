package com.fizik.ardalegacy.ring;

/**
 * The three families of Rings of Power.
 */
public enum RingTier {
    ELVEN("elven"),
    DWARF("dwarf"),
    MAN("man");

    private final String id;

    RingTier(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public String typeKey() {
        return "ring.ardalegacy.type." + id;
    }

    public String effectKey() {
        return "ring.ardalegacy.effect." + id;
    }
}
