package com.fizik.ardalegacy.kingdom;

import com.fizik.ardalegacy.race.Race;

import java.util.List;
import java.util.Set;

public enum Kingdom {
    GONDOR("gondor", 0x4A90D9, Set.of(Race.HUMAN, Race.HALF_ELF), true),
    LOTHLORIEN("lothlorien", 0xE7C65A, Set.of(Race.ELF, Race.HALF_ELF), true),
    ROHAN("rohan", 0x6FA84A, Set.of(Race.HUMAN), true),
    ISENGARD("isengard", 0x3C3C3C, Set.of(Race.URUK, Race.ORC, Race.GOBLIN), true),
    MORDOR("mordor", 0x8B1A1A, Set.of(Race.URUK, Race.ORC, Race.GOBLIN, Race.TROLL), true),
    EREBOR("erebor", 0xB8860B, Set.of(Race.DWARF), true),
    SHIRE("shire", 0x7CCD5A, Set.of(Race.HOBBIT), true),
    LINDON("lindon", 0x6FC7D8, Set.of(Race.ELF, Race.HALF_ELF), true),
    ANGMAR("angmar", 0x6B4C8A, Set.of(Race.HUMAN, Race.URUK, Race.ORC, Race.GOBLIN), true),
    MIRKWOOD("mirkwood", 0x2E6B4F, Set.of(Race.ELF, Race.GOBLIN), true),
    MORIA("moria", 0x777777, Set.of(Race.DWARF, Race.GOBLIN, Race.TROLL), true),
    BLUE_MOUNTAINS("blue_mountains", 0x7FA7C9, Set.of(Race.DWARF), true),
    NEUTRAL("neutral", 0xAAAAAA, Set.of(Race.values()), true);

    private final String id;
    private final int color;
    private final Set<Race> allowedRaces;
    private final boolean open;

    Kingdom(String id, int color, Set<Race> allowedRaces, boolean open) {
        this.id = id;
        this.color = color;
        this.allowedRaces = allowedRaces;
        this.open = open;
    }

    public String id() {
        return id;
    }

    public int color() {
        return color;
    }

    public Set<Race> allowedRaces() {
        return allowedRaces;
    }

    public boolean open() {
        return open;
    }

    public boolean allows(Race race) {
        return race != null && allowedRaces.contains(race);
    }

    public String translationKey() {
        return "kingdom.ardalegacy." + id;
    }

    public static List<Kingdom> joinable() {
        return List.of(values()).stream().filter(kingdom -> kingdom != NEUTRAL).toList();
    }

    public static Kingdom byId(String id) {
        if (id == null) {
            return null;
        }
        for (Kingdom kingdom : values()) {
            if (kingdom.id.equals(id)) {
                return kingdom;
            }
        }
        return null;
    }
}
