package com.fizik.ardalegacy.ring;

import com.fizik.ardalegacy.race.RaceData;
import com.fizik.ardalegacy.race.RingEquipment;
import com.fizik.ardalegacy.role.SpecialRole;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ArdaRingTest {
    @Test
    void hasThreeSevenAndNine() {
        assertEquals(19, ArdaRing.all().size());
        assertEquals(3, ArdaRing.ofTier(RingTier.ELVEN).size());
        assertEquals(7, ArdaRing.ofTier(RingTier.DWARF).size());
        assertEquals(9, ArdaRing.ofTier(RingTier.MAN).size());
    }

    @Test
    void idsAreUniqueAndResolvable() {
        assertEquals(19, ArdaRing.all().stream().map(ArdaRing::id).distinct().count());
        for (ArdaRing ring : ArdaRing.values()) {
            assertSame(ring, ArdaRing.byId(ring.id()));
        }
        assertNull(ArdaRing.byId("one_ring"));
    }

    @Test
    void onlyNazgulCanUseTheNine() {
        RaceData data = new RaceData();
        assertTrue(RingEquipment.canUse(data, ArdaRing.NENYA));
        assertTrue(RingEquipment.canUse(data, ArdaRing.DWARF_RUBY));
        assertFalse(RingEquipment.canUse(data, ArdaRing.MAN_KHAMUL));

        data.setSpecialRole(SpecialRole.NAZGUL);
        assertTrue(RingEquipment.canUse(data, ArdaRing.MAN_KHAMUL));

        data.setSpecialRole(SpecialRole.DARK_LORD);
        assertFalse(RingEquipment.canUse(data, ArdaRing.MAN_KHAMUL));
    }

    @Test
    void ringEffectsMatchTheirSet() {
        Set<MobEffect> debuffs = Set.of(
                MobEffects.HARM,
                MobEffects.MOVEMENT_SLOWDOWN,
                MobEffects.DIG_SLOWDOWN,
                MobEffects.WEAKNESS,
                MobEffects.CONFUSION,
                MobEffects.BLINDNESS,
                MobEffects.HUNGER,
                MobEffects.POISON,
                MobEffects.WITHER,
                MobEffects.UNLUCK);

        for (ArdaRing ring : ArdaRing.ofTier(RingTier.ELVEN)) {
            assertTrue(RingEquipment.effects(ring).stream()
                    .noneMatch(effect -> debuffs.contains(effect.getEffect())),
                    ring.id() + " must not apply debuffs");
        }
        for (ArdaRing ring : ArdaRing.ofTier(RingTier.DWARF)) {
            assertTrue(hasEffect(ring, MobEffects.DIG_SPEED));
            assertTrue(hasEffect(ring, MobEffects.LUCK));
        }
        for (ArdaRing ring : ArdaRing.ofTier(RingTier.MAN)) {
            assertTrue(hasEffect(ring, MobEffects.DAMAGE_BOOST));
            assertTrue(hasEffect(ring, MobEffects.NIGHT_VISION));
        }
    }

    private static boolean hasEffect(ArdaRing ring, MobEffect effect) {
        return RingEquipment.effects(ring).stream()
                .anyMatch(instance -> instance.getEffect() == effect);
    }
}
