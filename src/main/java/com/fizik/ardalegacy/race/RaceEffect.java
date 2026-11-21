package com.fizik.ardalegacy.race;

import net.minecraft.world.effect.MobEffect;

public record RaceEffect(MobEffect effect, int amplifier, boolean ambient, boolean showParticles) {
}
