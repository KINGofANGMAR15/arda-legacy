package com.fizik.ardalegacy;

import com.fizik.ardalegacy.config.ArdaConfig;
import com.fizik.ardalegacy.effect.ArdaEffects;
import com.fizik.ardalegacy.item.ArdaItems;
import com.fizik.ardalegacy.network.ArdaNetwork;
import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(ArdaLegacy.MOD_ID)
public final class ArdaLegacy {
    public static final String MOD_ID = "ardalegacy";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ArdaLegacy() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ArdaConfig.register(modBus);
        ArdaItems.register(modBus);
        ArdaEffects.register(modBus);
        ArdaNetwork.register();
    }
}
