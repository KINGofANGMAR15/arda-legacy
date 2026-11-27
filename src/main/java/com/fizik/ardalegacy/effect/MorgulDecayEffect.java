package com.fizik.ardalegacy.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** The Witch-king's eternal withering. Only a Silmaril can end it. */
public final class MorgulDecayEffect extends MobEffect {
    public MorgulDecayEffect() {
        super(MobEffectCategory.HARMFUL, 0x203020);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.tickCount % 40 == 0) {
            entity.hurt(entity.damageSources().magic(), 1.0F + amplifier * 0.5F);
        }
    }
}
