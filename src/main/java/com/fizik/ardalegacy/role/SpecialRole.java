package com.fizik.ardalegacy.role;

import com.fizik.ardalegacy.race.Race;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * An admin-only role that sits on top of a player's race.
 *
 * <p>The role limits are global for the whole server: nine Nazgul, one Dark
 * Lord and three Istari. They are enforced by {@link SpecialRoleRegistry},
 * which is persisted world-wide, not per player.</p>
 */
public enum SpecialRole {
    NAZGUL("nazgul", 9, EnumSet.of(Race.HUMAN), Race.HUMAN, SpecialRoleAbility.TERROR),
    DARK_LORD("dark_lord", 1, EnumSet.of(Race.MAIA), Race.MAIA, null),
    ISTARI("istari", 3, EnumSet.of(Race.HUMAN, Race.ELF, Race.MAIA), null,
            SpecialRoleAbility.WIZARDS_COUNSEL);

    private final String id;
    private final int limit;
    private final Set<Race> compatibleRaces;
    private final Race forcedRace;
    private final SpecialRoleAbility ability;

    SpecialRole(String id, int limit, Set<Race> compatibleRaces, Race forcedRace,
                SpecialRoleAbility ability) {
        this.id = id;
        this.limit = limit;
        this.compatibleRaces = Collections.unmodifiableSet(compatibleRaces);
        this.forcedRace = forcedRace;
        this.ability = ability;
    }

    public String id() {
        return id;
    }

    public int limit() {
        return limit;
    }

    public Set<Race> compatibleRaces() {
        return compatibleRaces;
    }

    /**
     * Race that is assigned automatically with the role, or {@code null} when
     * the player's current race must already be compatible.
     */
    public Race forcedRace() {
        return forcedRace;
    }

    public SpecialRoleAbility ability() {
        return ability;
    }

    public boolean isCompatible(Race race) {
        return race != null && compatibleRaces.contains(race);
    }

    public String translationKey() {
        return "role.ardalegacy." + id;
    }

    public String descriptionKey() {
        return translationKey() + ".desc";
    }

    public static SpecialRole byId(String id) {
        if (id == null) {
            return null;
        }
        for (SpecialRole role : values()) {
            if (role.id.equals(id)) {
                return role;
            }
        }
        return null;
    }
}
