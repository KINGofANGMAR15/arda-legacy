package com.fizik.ardalegacy.role;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Pure, NBT-serializable storage for the global special-role slots.
 *
 * <p>Keeping the limit logic free of Minecraft server classes makes it easy to
 * unit test and prevents the command layer from bypassing the hard limits.</p>
 */
public final class SpecialRoleRegistry {
    private static final String TAG_ROLES = "Roles";
    private static final String TAG_PLAYER = "Player";
    private static final String TAG_ROLE = "Role";

    private final Map<UUID, SpecialRole> roles = new HashMap<>();

    public SpecialRole get(UUID playerId) {
        return playerId == null ? null : roles.get(playerId);
    }

    public int count(SpecialRole role) {
        if (role == null) {
            return 0;
        }
        int count = 0;
        for (SpecialRole assigned : roles.values()) {
            if (assigned == role) {
                count++;
            }
        }
        return count;
    }

    public boolean isFull(SpecialRole role) {
        return role != null && count(role) >= role.limit();
    }

    public Map<SpecialRole, Integer> counts() {
        Map<SpecialRole, Integer> counts = new EnumMap<>(SpecialRole.class);
        for (SpecialRole role : SpecialRole.values()) {
            counts.put(role, count(role));
        }
        return Collections.unmodifiableMap(counts);
    }

    /**
     * Assigns a role. The player's previous role, if any, is replaced.
     *
     * @return false only when the requested role has no free slot left
     */
    public boolean assign(UUID playerId, SpecialRole role) {
        if (playerId == null || role == null) {
            return false;
        }
        SpecialRole current = roles.get(playerId);
        if (current == role) {
            return true;
        }
        if (isFull(role)) {
            return false;
        }
        roles.put(playerId, role);
        return true;
    }

    public SpecialRole clear(UUID playerId) {
        return playerId == null ? null : roles.remove(playerId);
    }

    public Map<UUID, SpecialRole> snapshot() {
        return Collections.unmodifiableMap(new HashMap<>(roles));
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (Map.Entry<UUID, SpecialRole> entry : roles.entrySet()) {
            CompoundTag entryTag = new CompoundTag();
            entryTag.putUUID(TAG_PLAYER, entry.getKey());
            entryTag.putString(TAG_ROLE, entry.getValue().id());
            list.add(entryTag);
        }
        tag.put(TAG_ROLES, list);
        return tag;
    }

    public static SpecialRoleRegistry load(CompoundTag tag) {
        SpecialRoleRegistry registry = new SpecialRoleRegistry();
        ListTag list = tag.getList(TAG_ROLES, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!entry.hasUUID(TAG_PLAYER)) {
                continue;
            }
            SpecialRole role = SpecialRole.byId(entry.getString(TAG_ROLE));
            if (role != null) {
                // Use assign() so even a hand-edited save cannot exceed a limit.
                registry.assign(entry.getUUID(TAG_PLAYER), role);
            }
        }
        return registry;
    }
}
