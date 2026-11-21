package com.fizik.ardalegacy.race;

import java.util.List;

public record RaceDefinition(
        Race race,
        double maxHealthBonus,
        double attackDamageBonus,
        double movementSpeedMultiplier,
        double armorBonus,
        double armorToughnessBonus,
        double attackSpeedBonus,
        double luckBonus,
        double knockbackResistanceBonus,
        double fallDamageMultiplier,
        double scale,
        List<RaceEffect> passiveEffects,
        RaceAbility activeAbility,
        RingMode ringMode
) {
}
