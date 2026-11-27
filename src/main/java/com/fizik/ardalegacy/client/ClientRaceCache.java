package com.fizik.ardalegacy.client;

import com.fizik.ardalegacy.kingdom.Kingdom;
import com.fizik.ardalegacy.kingdom.KingdomRank;
import com.fizik.ardalegacy.network.S2CKingdomSync;
import com.fizik.ardalegacy.race.Appearance;
import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.race.RingMode;
import com.fizik.ardalegacy.role.SpecialRole;

import java.util.List;

public final class ClientRaceCache {
    private static volatile Race race;
    private static volatile Appearance appearance = Appearance.NORMAL;
    private static volatile SpecialRole specialRole;
    private static volatile int nazgulCount;
    private static volatile int darkLordCount;
    private static volatile int istariCount;
    private static volatile Kingdom kingdom;
    private static volatile KingdomRank kingdomRank;
    private static volatile int kingdomMemberCount;
    private static volatile List<S2CKingdomSync.Summary> kingdomSummaries = List.of();
    private static volatile boolean chosen;
    private static volatile boolean ringActive;
    private static volatile RingMode ringMode;
    private static volatile int ringCorruption;
    private static volatile int cooldownTicks;
    private static volatile int bearFormTicks;
    private static volatile String questId;
    private static volatile int questProgress;
    private static volatile int questRequired;
    private static volatile int questCompleted;

    private ClientRaceCache() {
    }

    public static void update(String raceId, String appearanceId, boolean chosen, boolean ringActive,
                              String ringModeId, int ringCorruption,
                              long readyAt, long bearFormUntil, long serverGameTime) {
        race = Race.byId(raceId);
        appearance = Appearance.byId(appearanceId);
        ClientRaceCache.chosen = chosen;
        ClientRaceCache.ringActive = ringActive;
        ringMode = RingMode.byId(ringModeId);
        ClientRaceCache.ringCorruption = Math.max(0, Math.min(10, ringCorruption));
        cooldownTicks = (int) Math.max(0, readyAt - serverGameTime);
        bearFormTicks = (int) Math.max(0, bearFormUntil - serverGameTime);
    }

    public static void updateSpecialRole(String roleId, int nazgul, int darkLord, int istari) {
        specialRole = SpecialRole.byId(roleId);
        nazgulCount = Math.max(0, nazgul);
        darkLordCount = Math.max(0, darkLord);
        istariCount = Math.max(0, istari);
    }

    public static void updateKingdom(S2CKingdomSync message) {
        kingdom = Kingdom.byId(message.kingdomId());
        kingdomRank = KingdomRank.byId(message.rankId());
        kingdomMemberCount = Math.max(0, message.memberCount());
        kingdomSummaries = message.kingdoms() == null ? List.of() : List.copyOf(message.kingdoms());
    }

    public static void updateQuest(String id, int progress, int required, int completed) {
        questId = id;
        questProgress = Math.max(0, progress);
        questRequired = Math.max(0, required);
        questCompleted = Math.max(0, completed);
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

    public static Appearance appearance() {
        return appearance;
    }

    public static boolean chosen() {
        return chosen;
    }

    public static boolean ringActive() {
        return ringActive;
    }

    public static RingMode ringMode() {
        return ringMode;
    }

    public static int ringCorruption() {
        return ringCorruption;
    }

    public static int cooldownTicks() {
        return cooldownTicks;
    }

    public static int bearFormTicks() {
        return bearFormTicks;
    }

    public static SpecialRole specialRole() {
        return specialRole;
    }

    public static int nazgulCount() {
        return nazgulCount;
    }

    public static int darkLordCount() {
        return darkLordCount;
    }

    public static int istariCount() {
        return istariCount;
    }

    public static int count(SpecialRole role) {
        return switch (role) {
            case NAZGUL -> nazgulCount;
            case DARK_LORD -> darkLordCount;
            case ISTARI -> istariCount;
        };
    }

    public static Kingdom kingdom() {
        return kingdom;
    }

    public static KingdomRank kingdomRank() {
        return kingdomRank;
    }

    public static int kingdomMemberCount() {
        return kingdomMemberCount;
    }

    public static List<S2CKingdomSync.Summary> kingdomSummaries() {
        return kingdomSummaries;
    }

    public static S2CKingdomSync.Summary kingdomSummary(Kingdom candidate) {
        if (candidate == null) {
            return null;
        }
        for (S2CKingdomSync.Summary summary : kingdomSummaries) {
            if (candidate.id().equals(summary.id())) {
                return summary;
            }
        }
        return null;
    }

    public static boolean abilityReady() {
        return cooldownTicks == 0;
    }

    public static String questId() {
        return questId;
    }

    public static int questProgress() {
        return questProgress;
    }

    public static int questRequired() {
        return questRequired;
    }

    public static int questCompleted() {
        return questCompleted;
    }
}
