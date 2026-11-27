package com.fizik.ardalegacy.effect;

import com.fizik.ardalegacy.ArdaLegacy;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ArdaEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ArdaLegacy.MOD_ID);
    public static final RegistryObject<MobEffect> MORGUL_DECAY =
            EFFECTS.register("morgul_decay", MorgulDecayEffect::new);

    private ArdaEffects() {
    }

    public static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }
}
