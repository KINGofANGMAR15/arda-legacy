package com.fizik.ardalegacy.role;

public enum SpecialRoleAbility {
    TERROR("terror", 80),
    WIZARDS_COUNSEL("wizards_counsel", 100);

    private final String id;
    private final int cooldownSeconds;

    SpecialRoleAbility(String id, int cooldownSeconds) {
        this.id = id;
        this.cooldownSeconds = cooldownSeconds;
    }

    public String id() {
        return id;
    }

    public int cooldownTicks() {
        return cooldownSeconds * 20;
    }

    public String translationKey() {
        return "ability.ardalegacy." + id;
    }
}
