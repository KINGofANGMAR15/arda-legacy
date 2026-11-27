package com.fizik.ardalegacy.gear;

import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.role.SpecialRole;

/**
 * The ordinary, craftable-looking equipment families of Middle-earth.
 *
 * <p>The six playable peoples get a full armour set, sword and bow. The
 * Nazgûl and Sauron only get the armour pieces that exist in the lore.</p>
 */
public enum GearSet {
    HUMAN("human", Race.HUMAN, null, 0x9A7B4F),
    ELF("elf", Race.ELF, null, 0x8FC7A8),
    HOBBIT("hobbit", Race.HOBBIT, null, 0x9C7B3A),
    DWARF("dwarf", Race.DWARF, null, 0x8A5A32),
    GOBLIN("goblin", Race.GOBLIN, null, 0x5E7D3A),
    URUK("uruk", Race.URUK, null, 0x5B2626),
    NAZGUL("nazgul", null, SpecialRole.NAZGUL, 0x1C1C22),
    SAURON("sauron", null, SpecialRole.DARK_LORD, 0x2B2B33);

    private final String id;
    private final Race race;
    private final SpecialRole role;
    private final int color;

    GearSet(String id, Race race, SpecialRole role, int color) {
        this.id = id;
        this.race = race;
        this.role = role;
        this.color = color;
    }

    public String id() {
        return id;
    }

    public Race race() {
        return race;
    }

    public SpecialRole role() {
        return role;
    }

    public int color() {
        return color;
    }

    public boolean isRoleSet() {
        return role != null;
    }

    public boolean supports(GearKind kind) {
        if (this == NAZGUL) {
            return kind == GearKind.HELMET || kind == GearKind.CHESTPLATE;
        }
        if (this == SAURON) {
            return kind.isArmor();
        }
        return true;
    }

    public String pieceId(GearKind kind) {
        if (this == NAZGUL) {
            return switch (kind) {
                case HELMET -> "nazgul_hood";
                case CHESTPLATE -> "nazgul_cloak";
                default -> id + "_" + kind.id();
            };
        }
        return id + "_" + kind.id();
    }

    public String translationKey() {
        return "gear.ardalegacy.set." + id;
    }
}
