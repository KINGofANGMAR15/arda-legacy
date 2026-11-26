package com.fizik.ardalegacy.role;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * World-wide special-role slots.
 *
 * <p>The player capability stores a mirror for fast reads and client sync, but
 * this SavedData is authoritative. That is what makes the "exactly nine
 * Nazgul" rule survive players logging out.</p>
 */
public final class SpecialRoleData extends SavedData {
    public static final String DATA_NAME = "ardalegacy_special_roles";

    private final SpecialRoleRegistry registry;

    private SpecialRoleData(SpecialRoleRegistry registry) {
        this.registry = registry;
    }

    public static SpecialRoleData create() {
        return new SpecialRoleData(new SpecialRoleRegistry());
    }

    public static SpecialRoleData load(CompoundTag tag) {
        return new SpecialRoleData(SpecialRoleRegistry.load(tag));
    }

    public static SpecialRoleData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                SpecialRoleData::load, SpecialRoleData::create, DATA_NAME);
    }

    public SpecialRoleRegistry registry() {
        return registry;
    }

    public int count(SpecialRole role) {
        return registry.count(role);
    }

    public SpecialRole get(java.util.UUID playerId) {
        return registry.get(playerId);
    }

    public boolean assign(java.util.UUID playerId, SpecialRole role) {
        boolean assigned = registry.assign(playerId, role);
        if (assigned) {
            setDirty();
        }
        return assigned;
    }

    public SpecialRole clear(java.util.UUID playerId) {
        SpecialRole previous = registry.clear(playerId);
        if (previous != null) {
            setDirty();
        }
        return previous;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return registry.save();
    }
}
