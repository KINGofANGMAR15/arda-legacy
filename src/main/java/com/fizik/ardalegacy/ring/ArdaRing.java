package com.fizik.ardalegacy.ring;

import java.util.Arrays;
import java.util.List;

/**
 * The Three, the Seven and the Nine. The One Ring is handled separately by
 * {@link com.fizik.ardalegacy.race.OneRingItem}.
 */
public enum ArdaRing {
    NENYA("nenya", RingTier.ELVEN, 0x9FE8FF),
    NARYA("narya", RingTier.ELVEN, 0xFF6B4A),
    VILYA("vilya", RingTier.ELVEN, 0x9B8CFF),

    DWARF_RUBY("dwarf_ring_ruby", RingTier.DWARF, 0xD22B2B),
    DWARF_SAPPHIRE("dwarf_ring_sapphire", RingTier.DWARF, 0x2B59D2),
    DWARF_EMERALD("dwarf_ring_emerald", RingTier.DWARF, 0x2BB36B),
    DWARF_TOPAZ("dwarf_ring_topaz", RingTier.DWARF, 0xE0B33A),
    DWARF_AMETHYST("dwarf_ring_amethyst", RingTier.DWARF, 0x8B4FD2),
    DWARF_DIAMOND("dwarf_ring_diamond", RingTier.DWARF, 0xBFF7FF),
    DWARF_GARNET("dwarf_ring_garnet", RingTier.DWARF, 0x8A1E2D),

    MAN_WITCH_KING("man_ring_witch_king", RingTier.MAN, 0xB8B8C8),
    MAN_KHAMUL("man_ring_khamul", RingTier.MAN, 0xC9A227),
    MAN_DWAR("man_ring_dwar", RingTier.MAN, 0x8A5A2B),
    MAN_JI_INDUR("man_ring_ji_indur", RingTier.MAN, 0x6B8E23),
    MAN_AKHORAHIL("man_ring_akhorahil", RingTier.MAN, 0x3C6E8F),
    MAN_HOARMURATH("man_ring_hoarmurath", RingTier.MAN, 0x6A2C70),
    MAN_ADUNAPHEL("man_ring_adunaphel", RingTier.MAN, 0xB0B0B0),
    MAN_REN("man_ring_ren", RingTier.MAN, 0x4A4A4A),
    MAN_UVATHA("man_ring_uvatha", RingTier.MAN, 0x8B3A3A);

    private final String id;
    private final RingTier tier;
    private final int gemColor;

    ArdaRing(String id, RingTier tier, int gemColor) {
        this.id = id;
        this.tier = tier;
        this.gemColor = gemColor;
    }

    public String id() {
        return id;
    }

    public RingTier tier() {
        return tier;
    }

    public int gemColor() {
        return gemColor;
    }

    public String translationKey() {
        return "item.ardalegacy." + id;
    }

    public String descriptionKey() {
        return "ring.ardalegacy.desc." + id;
    }

    public String effectKey() {
        return "ring.ardalegacy.effect." + id;
    }

    public boolean isWitchKingRing() {
        return id.equals("man_ring_witch_king");
    }

    public static ArdaRing byId(String id) {
        if (id == null) {
            return null;
        }
        for (ArdaRing ring : values()) {
            if (ring.id.equals(id)) {
                return ring;
            }
        }
        return null;
    }

    public static List<ArdaRing> ofTier(RingTier tier) {
        return Arrays.stream(values()).filter(ring -> ring.tier == tier).toList();
    }

    public static List<ArdaRing> all() {
        return List.of(values());
    }
}
