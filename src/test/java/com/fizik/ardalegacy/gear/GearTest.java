package com.fizik.ardalegacy.gear;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GearTest {
    @Test
    void gearHasExactlyFortyTwoPieces() {
        assertEquals(42, GearPiece.all().size());
        assertEquals(36, GearPiece.all().stream()
                .filter(piece -> !piece.set().isRoleSet()).count());
        assertEquals(2, GearPiece.all().stream()
                .filter(piece -> piece.set() == GearSet.NAZGUL).count());
        assertEquals(4, GearPiece.all().stream()
                .filter(piece -> piece.set() == GearSet.SAURON).count());
    }

    @Test
    void gearIdsAreUnique() {
        Set<String> ids = new HashSet<>();
        for (GearPiece piece : GearPiece.all()) {
            assertTrue(ids.add(piece.id()), piece.id());
        }
    }

    @Test
    void roleSetsOnlySupportLoreAppropriatePieces() {
        for (GearKind kind : GearKind.values()) {
            assertFalse(GearSet.NAZGUL.supports(kind) && !kind.isArmor());
        }
        assertTrue(GearSet.NAZGUL.supports(GearKind.HELMET));
        assertTrue(GearSet.NAZGUL.supports(GearKind.CHESTPLATE));
        assertFalse(GearSet.NAZGUL.supports(GearKind.LEGGINGS));
        assertTrue(GearSet.SAURON.supports(GearKind.BOOTS));
        assertFalse(GearSet.SAURON.supports(GearKind.SWORD));
        for (GearSet set : new GearSet[]{GearSet.HUMAN, GearSet.ELF, GearSet.HOBBIT,
                GearSet.DWARF, GearSet.GOBLIN, GearSet.URUK}) {
            for (GearKind kind : GearKind.values()) {
                assertTrue(set.supports(kind));
            }
        }
    }

    @Test
    void specialNazgulNamesAreUsed() {
        assertEquals("nazgul_hood", GearSet.NAZGUL.pieceId(GearKind.HELMET));
        assertEquals("nazgul_cloak", GearSet.NAZGUL.pieceId(GearKind.CHESTPLATE));
        assertEquals("human_helmet", GearSet.HUMAN.pieceId(GearKind.HELMET));
        assertEquals("sauron_helmet", GearSet.SAURON.pieceId(GearKind.HELMET));
    }
}
