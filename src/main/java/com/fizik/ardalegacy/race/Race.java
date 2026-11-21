package com.fizik.ardalegacy.race;

public enum Race {
    MAIA("maia"),
    HUMAN("human"),
    ELF("elf"),
    DWARF("dwarf"),
    HOBBIT("hobbit"),
    ORC("orc"),
    URUK("uruk"),
    GOBLIN("goblin"),
    SNAGA("snaga"),
    BEORNING("beorning"),
    HALF_ELF("half_elf"),
    TROLL("troll");

    private final String id;

    Race(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return "race.ardalegacy." + id;
    }

    public String descriptionKey() {
        return translationKey() + ".desc";
    }

    public boolean isMaia() {
        return this == MAIA;
    }

    public static Race byId(String id) {
        if (id == null) {
            return null;
        }
        for (Race race : values()) {
            if (race.id.equals(id)) {
                return race;
            }
        }
        return null;
    }
}
