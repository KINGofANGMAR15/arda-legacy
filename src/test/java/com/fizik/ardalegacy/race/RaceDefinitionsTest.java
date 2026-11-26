package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.ArdaTestBootstrap;
import net.minecraft.world.effect.MobEffects;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class RaceDefinitionsTest extends ArdaTestBootstrap {
    @Test void hasTwelveRaces() {
        assertEquals(12, Race.values().length);
        assertEquals(12, RaceDefinitions.all().size());
    }

    @Test void onlySixPlayerRacesAreSelectable() {
        assertEquals(6, Race.selectableRaces().size());
        for (Race race : Race.values()) {
            boolean expected = race == Race.HUMAN || race == Race.ELF || race == Race.DWARF
                    || race == Race.HOBBIT || race == Race.GOBLIN || race == Race.URUK;
            assertEquals(expected, race.selectable(), "selectable flag for " + race.id());
        }
    }

    @Test void idsAreUniqueAndResolvable() {
        Set<String> ids = new HashSet<>();
        for (Race race : Race.values()) {
            assertTrue(ids.add(race.id()), "duplicate id " + race.id());
            assertEquals(race, Race.byId(race.id()));
        }
        assertNull(Race.byId("saruman"));
    }

    @Test void maiaOwnsTheRingMode() {
        assertEquals(RingMode.MAIA_POWER, RaceDefinitions.get(Race.MAIA).ringMode());
        for (Race race : Race.values())
            if (race != Race.MAIA) assertEquals(RingMode.STEALTH, RaceDefinitions.get(race).ringMode());
    }

    @Test void hobbitHasSpeedAndLuck() {
        RaceDefinition hobbit = RaceDefinitions.get(Race.HOBBIT);
        assertTrue(hobbit.passiveEffects().stream()
            .anyMatch(e -> e.effect() == MobEffects.MOVEMENT_SPEED && e.amplifier() == 0));
        assertEquals(1.0, hobbit.luckBonus(), 0.001);
        assertEquals(0.5, hobbit.fallDamageMultiplier(), 0.001);
    }

    @Test void trollIsBigAndSlow() {
        RaceDefinition troll = RaceDefinitions.get(Race.TROLL);
        assertEquals(10.0, troll.maxHealthBonus(), 0.001);
        assertEquals(3.0, troll.attackDamageBonus(), 0.001);
        assertEquals(0.90, troll.movementSpeedMultiplier(), 0.001);
        assertEquals(1.25, troll.scale(), 0.001);
    }

    @Test void abilityCooldownsMatchSpec() {
        assertEquals(90 * 20, RaceAbility.AINURS_PRESENCE.cooldownTicks());
        assertEquals(50 * 20, RaceAbility.SECOND_BREAKFAST.cooldownTicks());
        assertEquals(120 * 20, RaceAbility.BEAR_FORM.cooldownTicks());
    }
}
