package com.fizik.ardalegacy.race;

import java.util.Arrays;
import java.util.List;

public enum Race {
    MAIA("maia", false),
    HUMAN("human", true),
    ELF("elf", true),
    DWARF("dwarf", true),
    HOBBIT("hobbit", true),
    ORC("orc", false),
    URUK("uruk", true),
    GOBLIN("goblin", true),
    SNAGA("snaga", false),
    BEORNING("beorning", false),
    HALF_ELF("half_elf", false),
    TROLL("troll", false);

    private final String id;
    private final boolean selectable;

    Race(String id, boolean selectable) {
        this.id = id;
        this.selectable = selectable;
    }

    public String id() {
        return id;
    }

    public boolean selectable() {
        return selectable;
    }

    public static List<Race> selectableRaces() {
        return Arrays.stream(values()).filter(Race::selectable).toList();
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
