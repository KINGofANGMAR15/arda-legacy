package com.fizik.ardalegacy.artifact;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArtifactRegistryTest {
    private static ResourceLocation id(String value) {
        return new ResourceLocation(value);
    }

    @Test
    void loadsAllLegendariumArtifacts() {
        assertEquals(54, ArtifactRegistry.entries().size());
    }

    @Test
    void silmarilAndArkenstoneHaveSpecialDefinitions() {
        ArtifactDefinition silmaril = ArtifactRegistry.find(id("legendarium:silmaril"));
        assertNotNull(silmaril);
        assertEquals(ArtifactAbility.LIGHT_OF_TREES, silmaril.ability());
        assertEquals(300, silmaril.cooldownSeconds());
        assertEquals("elf", silmaril.favored());
        assertEquals(4.0D, silmaril.passive().maxHealth());
        assertTrue(silmaril.passive().nightVision());
        assertTrue(silmaril.passive().undeadAura());

        ArtifactDefinition arkenstone = ArtifactRegistry.find(id("legendarium:arkenstone"));
        assertNotNull(arkenstone);
        assertEquals(ArtifactAbility.GREED, arkenstone.ability());
        assertEquals(2.0D, arkenstone.passive().luck());
        assertTrue(arkenstone.passive().haste());
    }

    @Test
    void everyArtifactHasAnAbilityAndPositiveCooldown() {
        for (ArtifactDefinition definition : ArtifactRegistry.entries().values()) {
            assertNotNull(definition.ability(), definition.item().toString());
            assertTrue(definition.cooldownTicks() > 0);
            assertFalse(definition.favored().isBlank());
            assertTrue(definition.passive().hasAny(), definition.item().toString());
        }
    }

    @Test
    void lightningHasLongStaffRange() {
        assertTrue(ArtifactAbility.LIGHTNING.radius() >= 32.0D);
    }

    @Test
    void allAbilityArchetypesAreNamed() {
        for (ArtifactAbility ability : ArtifactAbility.values()) {
            assertNotNull(ability.id());
            assertTrue(ability.translationKey().startsWith("artifact.ardalegacy.ability."));
        }
    }
}
