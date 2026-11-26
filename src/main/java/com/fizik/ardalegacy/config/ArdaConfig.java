package com.fizik.ardalegacy.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

public final class ArdaConfig {
    public static final ForgeConfigSpec SERVER_SPEC;
    public static final ForgeConfigSpec CLIENT_SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_RACES;
    public static final ForgeConfigSpec.IntValue RACE_CHANGE_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue RING_POWER_MULTIPLIER;
    public static final ForgeConfigSpec.BooleanValue RING_DROP_ALLOWED;
    public static final ForgeConfigSpec.IntValue DOMINATION_MAX_SERVANTS;
    public static final ForgeConfigSpec.IntValue DOMINATION_DURATION_SECONDS;
    public static final ForgeConfigSpec.BooleanValue DOMINATION_PVP;
    public static final ForgeConfigSpec.BooleanValue PVP_ABILITIES;
    public static final ForgeConfigSpec.BooleanValue BUFF_ALL_PLAYERS;
    public static final ForgeConfigSpec.IntValue HEARING_RADIUS;
    public static final ForgeConfigSpec.BooleanValue HEARING_INCLUDE_PLAYERS;
    public static final ForgeConfigSpec.BooleanValue ARTIFACT_PASSIVES_ENABLED;
    public static final ForgeConfigSpec.BooleanValue ARTIFACT_ACTIVES_ENABLED;
    public static final ForgeConfigSpec.DoubleValue ARTIFACT_COOLDOWN_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue FAVORED_RACE_COOLDOWN_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue FAVORED_RACE_EFFECT_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue TROLL_SIZE_SCALE;
    public static final ForgeConfigSpec.IntValue BEORNING_BEAR_FORM_SECONDS;
    public static final ForgeConfigSpec.BooleanValue TROLL_SUNLIGHT_WEAKNESS;
    public static final ForgeConfigSpec.BooleanValue CITY_AUTO_BUILD;
    public static final ForgeConfigSpec.BooleanValue TERRITORY_PROTECTION;
    public static final ForgeConfigSpec.BooleanValue SIEGES_ENABLED;
    public static final ForgeConfigSpec.BooleanValue QUESTS_ENABLED;

    public static final ForgeConfigSpec.BooleanValue HUD_ENABLED;
    public static final ForgeConfigSpec.IntValue HUD_X;
    public static final ForgeConfigSpec.IntValue HUD_Y;
    public static final ForgeConfigSpec.DoubleValue HUD_SCALE;
    public static final ForgeConfigSpec.BooleanValue SHOW_RING_STATUS;
    public static final ForgeConfigSpec.BooleanValue SHOW_HEARING_HINT;

    static {
        ForgeConfigSpec.Builder server = new ForgeConfigSpec.Builder();
        server.comment("Arda Legacy gameplay settings").push("races");
        ENABLE_RACES = server.comment("Enable race passives, actives and the One Ring")
                .define("enableRaces", true);
        RACE_CHANGE_COOLDOWN_SECONDS = server.comment("Seconds between voluntary race changes; first choice is free")
                .defineInRange("raceChangeCooldownSeconds", 300, 0, 86400);
        RING_POWER_MULTIPLIER = server.comment("Multiplier for the ring attack bonus")
                .defineInRange("ringPowerMultiplier", 1.0D, 0.0D, 100.0D);
        RING_DROP_ALLOWED = server.comment("Allow players to drop the One Ring with Q")
                .define("ringDropAllowed", false);
        server.pop();

        server.comment("Domination settings").push("domination");
        DOMINATION_MAX_SERVANTS = server.comment("Maximum dominated servants per player")
                .defineInRange("dominationMaxServants", 5, 1, 32);
        DOMINATION_DURATION_SECONDS = server.comment("Servant lifetime in seconds")
                .defineInRange("dominationDurationSeconds", 300, 1, 86400);
        DOMINATION_PVP = server.comment("Allow dominated servants to target players")
                .define("dominationPvp", false);
        server.pop();

        server.comment("Target selection policy").push("targeting");
        PVP_ABILITIES = server.comment("Allow offensive race/artifact abilities to hit players")
                .define("pvpAbilities", false);
        BUFF_ALL_PLAYERS = server.comment("Treat teamless players as allies for buffs/heals")
                .define("buffAllPlayers", true);
        server.pop();

        server.comment("Enhanced hearing").push("hearing");
        HEARING_RADIUS = server.comment("Enhanced hearing radius in blocks")
                .defineInRange("hearingRadius", 24, 4, 64);
        HEARING_INCLUDE_PLAYERS = server.comment("Reveal players with enhanced hearing")
                .define("hearingIncludePlayers", false);
        server.pop();

        server.comment("Legendarium artifact settings (used by the artifact plan)").push("artifacts");
        ARTIFACT_PASSIVES_ENABLED = server.comment("Enable artifact passives")
                .define("artifactPassivesEnabled", true);
        ARTIFACT_ACTIVES_ENABLED = server.comment("Enable artifact right-click abilities")
                .define("artifactActivesEnabled", true);
        ARTIFACT_COOLDOWN_MULTIPLIER = server.comment("Global artifact cooldown multiplier")
                .defineInRange("artifactCooldownMultiplier", 1.0D, 0.1D, 10.0D);
        FAVORED_RACE_COOLDOWN_MULTIPLIER = server.comment("Cooldown multiplier for favored races")
                .defineInRange("favoredRaceCooldownMultiplier", 0.8D, 0.1D, 10.0D);
        FAVORED_RACE_EFFECT_MULTIPLIER = server.comment("Effect multiplier for favored races")
                .defineInRange("favoredRaceEffectMultiplier", 1.2D, 0.1D, 10.0D);
        server.pop();

        server.comment("Cities, territories and quests").push("world");
        CITY_AUTO_BUILD = server.comment("Build missing capitals automatically when the server starts")
                .define("cityAutoBuild", true);
        TERRITORY_PROTECTION = server.comment("Prevent non-members from breaking blocks in a kingdom capital")
                .define("territoryProtection", true);
        SIEGES_ENABLED = server.comment("Enable siege capture of enemy capitals")
                .define("siegesEnabled", true);
        QUESTS_ENABLED = server.comment("Enable NPC quests")
                .define("questsEnabled", true);
        server.pop();

        server.comment("Race visuals").push("visuals");
        TROLL_SIZE_SCALE = server.comment("Troll size multiplier")
                .defineInRange("trollSizeScale", 1.25D, 1.0D, 2.0D);
        BEORNING_BEAR_FORM_SECONDS = server.comment("Beorning Bear Form duration in seconds")
                .defineInRange("beorningBearFormSeconds", 15, 1, 120);
        TROLL_SUNLIGHT_WEAKNESS = server.comment("Trolls get Weakness and Slowness in daylight")
                .define("trollSunlightWeakness", true);
        server.pop();

        SERVER_SPEC = server.build();

        ForgeConfigSpec.Builder client = new ForgeConfigSpec.Builder();
        client.comment("Arda Legacy client settings").push("hud");
        HUD_ENABLED = client.comment("Show the race HUD")
                .define("hudEnabled", true);
        HUD_X = client.comment("HUD X offset")
                .defineInRange("hudX", 10, -1000, 1000);
        HUD_Y = client.comment("HUD Y offset from the bottom")
                .defineInRange("hudY", -40, -1000, 1000);
        HUD_SCALE = client.comment("HUD scale")
                .defineInRange("hudScale", 1.0D, 0.5D, 3.0D);
        SHOW_RING_STATUS = client.comment("Show ring status in the HUD")
                .define("showRingStatus", true);
        SHOW_HEARING_HINT = client.comment("Show the enhanced hearing hint")
                .define("showHearingHint", true);
        client.pop();
        CLIENT_SPEC = client.build();
    }

    private ArdaConfig() {
    }

    public static void register(IEventBus modBus) {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SERVER_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, CLIENT_SPEC);
    }

    public static boolean enableRaces() {
        return ENABLE_RACES.get();
    }

    public static int raceChangeCooldownSeconds() {
        return RACE_CHANGE_COOLDOWN_SECONDS.get();
    }

    public static double ringPowerMultiplier() {
        return RING_POWER_MULTIPLIER.get();
    }

    public static boolean ringDropAllowed() {
        return RING_DROP_ALLOWED.get();
    }

    public static int dominationMaxServants() {
        return DOMINATION_MAX_SERVANTS.get();
    }

    public static int dominationDurationSeconds() {
        return DOMINATION_DURATION_SECONDS.get();
    }

    public static boolean dominationPvp() {
        return DOMINATION_PVP.get();
    }

    public static boolean pvpAbilities() {
        return PVP_ABILITIES.get();
    }

    public static boolean buffAllPlayers() {
        return BUFF_ALL_PLAYERS.get();
    }

    public static int hearingRadius() {
        return HEARING_RADIUS.get();
    }

    public static boolean hearingIncludePlayers() {
        return HEARING_INCLUDE_PLAYERS.get();
    }

    public static boolean artifactPassivesEnabled() {
        return ARTIFACT_PASSIVES_ENABLED.get();
    }

    public static boolean artifactActivesEnabled() {
        return ARTIFACT_ACTIVES_ENABLED.get();
    }

    public static double artifactCooldownMultiplier() {
        return ARTIFACT_COOLDOWN_MULTIPLIER.get();
    }

    public static double favoredRaceCooldownMultiplier() {
        return FAVORED_RACE_COOLDOWN_MULTIPLIER.get();
    }

    public static double favoredRaceEffectMultiplier() {
        return FAVORED_RACE_EFFECT_MULTIPLIER.get();
    }

    public static double trollSizeScale() {
        return TROLL_SIZE_SCALE.get();
    }

    public static int beorningBearFormSeconds() {
        return BEORNING_BEAR_FORM_SECONDS.get();
    }

    public static boolean trollSunlightWeakness() {
        return TROLL_SUNLIGHT_WEAKNESS.get();
    }

    public static boolean cityAutoBuild() {
        return CITY_AUTO_BUILD.get();
    }

    public static boolean territoryProtection() {
        return TERRITORY_PROTECTION.get();
    }

    public static boolean siegesEnabled() {
        return SIEGES_ENABLED.get();
    }

    public static boolean questsEnabled() {
        return QUESTS_ENABLED.get();
    }

    public static boolean hudEnabled() {
        return HUD_ENABLED.get();
    }

    public static int hudX() {
        return HUD_X.get();
    }

    public static int hudY() {
        return HUD_Y.get();
    }

    public static double hudScale() {
        return HUD_SCALE.get();
    }

    public static boolean showRingStatus() {
        return SHOW_RING_STATUS.get();
    }

    public static boolean showHearingHint() {
        return SHOW_HEARING_HINT.get();
    }
}
