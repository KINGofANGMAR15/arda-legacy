package com.fizik.ardalegacy.loot;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;

/** Global record of unique Legendarium artifacts already generated in chests. */
public final class UniqueArtifactLootData extends SavedData {
    public static final String DATA_NAME = "ardalegacy_unique_artifacts";
    private static final String TAG_CLAIMED = "Claimed";
    private static final String SILMARIL = "legendarium:silmaril";

    private final Set<String> claimed = new HashSet<>();

    public static UniqueArtifactLootData create() {
        return new UniqueArtifactLootData();
    }

    public static UniqueArtifactLootData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                UniqueArtifactLootData::load, UniqueArtifactLootData::create, DATA_NAME);
    }

    public boolean isClaimed(String itemId) {
        return claimed.contains(itemId);
    }

    /** @return true if this artifact may be generated now. */
    public boolean claim(String itemId) {
        if (SILMARIL.equals(itemId)) {
            return true;
        }
        if (!claimed.add(itemId)) {
            return false;
        }
        setDirty();
        return true;
    }

    public int claimedCount() {
        return claimed.size();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (String id : claimed) {
            list.add(StringTag.valueOf(id));
        }
        tag.put(TAG_CLAIMED, list);
        return tag;
    }

    public static UniqueArtifactLootData load(CompoundTag tag) {
        UniqueArtifactLootData data = new UniqueArtifactLootData();
        ListTag list = tag.getList(TAG_CLAIMED, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            data.claimed.add(list.getString(i));
        }
        return data;
    }
}
