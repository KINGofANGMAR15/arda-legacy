package com.fizik.ardalegacy.kingdom;

public enum KingdomRank {
    RECRUIT("recruit", 0),
    MEMBER("member", 1),
    STEWARD("steward", 2),
    KING("king", 3);

    private final String id;
    private final int weight;

    KingdomRank(String id, int weight) {
        this.id = id;
        this.weight = weight;
    }

    public String id() {
        return id;
    }

    public int weight() {
        return weight;
    }

    public boolean atLeast(KingdomRank other) {
        return weight >= other.weight;
    }

    public boolean canInvite() {
        return atLeast(STEWARD);
    }

    public boolean canKick() {
        return atLeast(STEWARD);
    }

    public boolean canDeclareWar() {
        return this == KING;
    }

    public boolean getsBonuses() {
        return atLeast(MEMBER);
    }

    public String translationKey() {
        return "kingdom.ardalegacy.rank." + id;
    }

    public static KingdomRank byId(String id) {
        if (id == null) {
            return null;
        }
        for (KingdomRank rank : values()) {
            if (rank.id.equals(id)) {
                return rank;
            }
        }
        return null;
    }
}
