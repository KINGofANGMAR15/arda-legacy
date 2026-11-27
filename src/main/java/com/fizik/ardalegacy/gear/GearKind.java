package com.fizik.ardalegacy.gear;

import net.minecraft.world.item.ArmorItem;

public enum GearKind {
    HELMET("helmet"),
    CHESTPLATE("chestplate"),
    LEGGINGS("leggings"),
    BOOTS("boots"),
    SWORD("sword"),
    BOW("bow");

    private final String id;

    GearKind(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public boolean isArmor() {
        return this == HELMET || this == CHESTPLATE || this == LEGGINGS || this == BOOTS;
    }

    public ArmorItem.Type armorType() {
        return switch (this) {
            case HELMET -> ArmorItem.Type.HELMET;
            case CHESTPLATE -> ArmorItem.Type.CHESTPLATE;
            case LEGGINGS -> ArmorItem.Type.LEGGINGS;
            case BOOTS -> ArmorItem.Type.BOOTS;
            default -> throw new IllegalStateException(name() + " is not armour");
        };
    }
}
