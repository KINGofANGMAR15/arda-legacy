package com.fizik.ardalegacy.gear;

import java.util.ArrayList;
import java.util.List;

public record GearPiece(GearSet set, GearKind kind) {
    public String id() {
        return set.pieceId(kind);
    }

    public String translationKey() {
        return "item.ardalegacy." + id();
    }

    public String roleTranslationKey() {
        return "tooltip.ardalegacy.gear.role."
                + (set.role() == null ? "none" : set.role().id());
    }

    public static List<GearPiece> all() {
        List<GearPiece> pieces = new ArrayList<>();
        for (GearSet set : GearSet.values()) {
            for (GearKind kind : GearKind.values()) {
                if (set.supports(kind)) {
                    pieces.add(new GearPiece(set, kind));
                }
            }
        }
        return List.copyOf(pieces);
    }
}
