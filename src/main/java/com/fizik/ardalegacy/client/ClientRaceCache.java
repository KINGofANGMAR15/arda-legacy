package com.fizik.ardalegacy.client;

import com.fizik.ardalegacy.race.Race;

public final class ClientRaceCache {
    private static volatile Race race;
    private static volatile boolean chosen;
    private static volatile boolean ringActive;
    private static volatile int cooldownTicks;
    private static volatile int bearFormTicks;

    private ClientRaceCache() {
    }

    public static void update(String raceId, boolean chosen, boolean ringActive,
                              long readyAt, long bearFormUntil, long serverGameTime) {
        race = Race.byId(raceId);
        ClientRaceCache.chosen = chosen;
        ClientRaceCache.ringActive = ringActive;
        cooldownTicks = (int) Math.max(0, readyAt - serverGameTime);
        bearFormTicks = (int) Math.max(0, bearFormUntil - serverGameTime);
    }

    public static void tick() {
        if (cooldownTicks > 0) {
            cooldownTicks--;
        }
        if (bearFormTicks > 0) {
            bearFormTicks--;
        }
    }

    public static Race race() {
        return race;
    }

    public static boolean chosen() {
        return chosen;
    }

    public static boolean ringActive() {
        return ringActive;
    }

    public static int cooldownTicks() {
        return cooldownTicks;
    }

    public static int bearFormTicks() {
        return bearFormTicks;
    }

    public static boolean abilityReady() {
        return cooldownTicks == 0;
    }
}
