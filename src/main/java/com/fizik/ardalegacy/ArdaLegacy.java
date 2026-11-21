package com.fizik.ardalegacy;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(ArdaLegacy.MOD_ID)
public final class ArdaLegacy {
    public static final String MOD_ID = "ardalegacy";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ArdaLegacy() {
        // Registrations are added by later tasks.
    }
}
