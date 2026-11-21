package com.fizik.ardalegacy.client;

import net.minecraft.client.Minecraft;

public final class ClientRaceScreenOpener {
    private ClientRaceScreenOpener() {
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new RaceSelectionScreen());
    }
}
