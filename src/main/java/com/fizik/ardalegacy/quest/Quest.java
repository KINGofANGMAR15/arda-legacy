package com.fizik.ardalegacy.quest;

import com.fizik.ardalegacy.kingdom.Kingdom;

/** The twelve introductory capital quests. */
public enum Quest {
    GONDOR_PATROL(Kingdom.GONDOR, Type.KILL, "#monster", 15, 150,
            "minecraft:iron_sword", 1),
    ROHAN_RIDERS(Kingdom.ROHAN, Type.KILL, "#monster", 12, 130,
            "minecraft:iron_horse_armor", 1),
    LOTHLORIEN_LIGHT(Kingdom.LOTHLORIEN, Type.COLLECT, "minecraft:glowstone_dust", 16, 140,
            "minecraft:golden_apple", 2),
    ISENGARD_FORGE(Kingdom.ISENGARD, Type.COLLECT, "minecraft:iron_ingot", 20, 150,
            "minecraft:iron_block", 1),
    MORDOR_ASHES(Kingdom.MORDOR, Type.KILL, "#monster", 20, 180,
            "minecraft:netherite_scrap", 1),
    EREBOR_DEPTHS(Kingdom.EREBOR, Type.COLLECT, "minecraft:iron_ore", 24, 170,
            "minecraft:diamond", 2),
    SHIRE_HARVEST(Kingdom.SHIRE, Type.COLLECT, "minecraft:wheat", 32, 120,
            "minecraft:golden_carrot", 4),
    LINDON_TIDES(Kingdom.LINDON, Type.COLLECT, "minecraft:prismarine_shard", 16, 140,
            "minecraft:nautilus_shell", 1),
    ANGMAR_SHADOWS(Kingdom.ANGMAR, Type.KILL, "#monster", 15, 160,
            "minecraft:ender_pearl", 2),
    MIRKWOOD_WEB(Kingdom.MIRKWOOD, Type.KILL, "minecraft:spider", 12, 140,
            "minecraft:bow", 1),
    MORIA_ECHOES(Kingdom.MORIA, Type.KILL, "#monster", 18, 180,
            "minecraft:diamond_pickaxe", 1),
    BLUE_MOUNTAINS_ORE(Kingdom.BLUE_MOUNTAINS, Type.COLLECT, "minecraft:iron_ingot", 20, 150,
            "minecraft:iron_block", 1);

    public enum Type {
        KILL, COLLECT, VISIT
    }

    private final Kingdom kingdom;
    private final Type type;
    private final String target;
    private final int required;
    private final int rewardXp;
    private final String rewardItem;
    private final int rewardCount;

    Quest(Kingdom kingdom, Type type, String target, int required,
          int rewardXp, String rewardItem, int rewardCount) {
        this.kingdom = kingdom;
        this.type = type;
        this.target = target;
        this.required = required;
        this.rewardXp = rewardXp;
        this.rewardItem = rewardItem;
        this.rewardCount = rewardCount;
    }

    public Kingdom kingdom() {
        return kingdom;
    }

    public Type type() {
        return type;
    }

    public String target() {
        return target;
    }

    public int required() {
        return required;
    }

    public int rewardXp() {
        return rewardXp;
    }

    public String rewardItem() {
        return rewardItem;
    }

    public int rewardCount() {
        return rewardCount;
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public String translationKey() {
        return "quest.ardalegacy." + id();
    }

    public String descriptionKey() {
        return translationKey() + ".desc";
    }

    public static Quest byId(String id) {
        if (id == null) {
            return null;
        }
        for (Quest quest : values()) {
            if (quest.id().equalsIgnoreCase(id)) {
                return quest;
            }
        }
        return null;
    }

    public static Quest forKingdom(Kingdom kingdom) {
        for (Quest quest : values()) {
            if (quest.kingdom == kingdom) {
                return quest;
            }
        }
        return null;
    }
}
