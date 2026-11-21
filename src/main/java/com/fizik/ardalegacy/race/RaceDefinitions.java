package com.fizik.ardalegacy.race;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class RaceDefinitions {
    private static final Map<Race, RaceDefinition> ALL = build();

    private RaceDefinitions() {
    }

    public static RaceDefinition get(Race race) {
        return ALL.get(race);
    }

    public static Map<Race, RaceDefinition> all() {
        return ALL;
    }

    private static Map<Race, RaceDefinition> build() {
        Map<Race, RaceDefinition> map = new EnumMap<>(Race.class);
        map.put(Race.MAIA, new RaceDefinition(
                Race.MAIA, 4, 0, 1.00, 0, 0, 0, 0, 0, 1.0, 1.00,
                List.of(effect(MobEffects.SLOW_FALLING), effect(MobEffects.WATER_BREATHING)),
                RaceAbility.AINURS_PRESENCE, RingMode.MAIA_POWER));
        map.put(Race.HUMAN, new RaceDefinition(
                Race.HUMAN, 2, 1, 1.00, 0, 0, 0, 0, 0, 1.0, 1.00,
                List.of(), RaceAbility.LAST_STAND, RingMode.STEALTH));
        map.put(Race.ELF, new RaceDefinition(
                Race.ELF, 0, 0, 1.05, 0, 0, 0, 0, 0, 1.0, 1.00,
                List.of(effect(MobEffects.NIGHT_VISION)), RaceAbility.ELVEN_GRACE, RingMode.STEALTH));
        map.put(Race.DWARF, new RaceDefinition(
                Race.DWARF, 0, 0, 1.00, 2, 0, 0, 0, 0, 1.0, 1.00,
                List.of(effect(MobEffects.DIG_SPEED)), RaceAbility.STONEFORM, RingMode.STEALTH));
        map.put(Race.HOBBIT, new RaceDefinition(
                Race.HOBBIT, 0, 0, 1.00, 0, 0, 0, 1, 0, 0.5, 1.00,
                List.of(effect(MobEffects.MOVEMENT_SPEED)), RaceAbility.SECOND_BREAKFAST, RingMode.STEALTH));
        map.put(Race.ORC, new RaceDefinition(
                Race.ORC, -1, 2, 1.00, 0, 0, 0, 0, 0, 1.0, 1.00,
                List.of(), RaceAbility.BLOODLUST, RingMode.STEALTH));
        map.put(Race.URUK, new RaceDefinition(
                Race.URUK, 4, 1, 0.95, 0, 0, 0, 0, 0, 1.0, 1.00,
                List.of(), RaceAbility.BERSERK, RingMode.STEALTH));
        map.put(Race.GOBLIN, new RaceDefinition(
                Race.GOBLIN, 0, 0, 1.00, 0, 0, 0.5, 0, 0, 1.0, 1.00,
                List.of(effect(MobEffects.MOVEMENT_SPEED)), RaceAbility.CAVE_STALKER, RingMode.STEALTH));
        map.put(Race.SNAGA, new RaceDefinition(
                Race.SNAGA, 0, -1, 1.10, 0, 0, 0.5, 0, 0, 1.0, 1.00,
                List.of(), RaceAbility.SCUTTLE, RingMode.STEALTH));
        map.put(Race.BEORNING, new RaceDefinition(
                Race.BEORNING, 2, 1, 1.00, 0, 0, 0, 0, 0, 1.0, 1.00,
                List.of(), RaceAbility.BEAR_FORM, RingMode.STEALTH));
        map.put(Race.HALF_ELF, new RaceDefinition(
                Race.HALF_ELF, 2, 0, 1.00, 0, 0, 0, 0, 0, 1.0, 1.00,
                List.of(effect(MobEffects.NIGHT_VISION)), RaceAbility.TWILIGHT_GRACE, RingMode.STEALTH));
        map.put(Race.TROLL, new RaceDefinition(
                Race.TROLL, 10, 3, 0.90, 0, 0, 0, 0, 0, 1.0, 1.25,
                List.of(), RaceAbility.STONEHIDE, RingMode.STEALTH));
        return Collections.unmodifiableMap(map);
    }

    private static RaceEffect effect(MobEffect effect) {
        return new RaceEffect(effect, 0, true, false);
    }
}
