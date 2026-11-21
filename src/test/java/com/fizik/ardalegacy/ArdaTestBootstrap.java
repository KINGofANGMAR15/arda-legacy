package com.fizik.ardalegacy;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;

/**
 * Minecraft registries (MobEffects, Attributes) need the vanilla bootstrap
 * before JUnit touches them. Every test class that reads those classes
 * extends this base.
 */
public abstract class ArdaTestBootstrap {
    @BeforeAll
    static void bootstrapMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
}
