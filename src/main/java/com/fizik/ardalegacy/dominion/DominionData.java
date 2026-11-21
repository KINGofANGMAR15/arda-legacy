package com.fizik.ardalegacy.dominion;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class DominionData extends SavedData {
    public record Entry(UUID owner, ResourceLocation dimension, long expiresAt, String teamName) {
    }

    private final Map<UUID, Entry> entries = new HashMap<>();

    public DominionData() {
    }

    public static DominionData load(CompoundTag tag) {
        DominionData data = new DominionData();
        data.read(tag);
        return data;
    }

    public static DominionData get(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(DominionData::load, DominionData::new, "ardalegacy_dominion");
    }

    public void add(UUID entity, Entry entry) {
        entries.put(entity, entry);
        setDirty();
    }

    public boolean remove(UUID entity) {
        boolean removed = entries.remove(entity) != null;
        if (removed) {
            setDirty();
        }
        return removed;
    }

    public Entry get(UUID entity) {
        return entries.get(entity);
    }

    public Map<UUID, Entry> entries() {
        return entries;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, Entry> mapEntry : entries.entrySet()) {
            CompoundTag entryTag = new CompoundTag();
            entryTag.putUUID("Entity", mapEntry.getKey());
            entryTag.putUUID("Owner", mapEntry.getValue().owner());
            entryTag.putString("Dimension", mapEntry.getValue().dimension().toString());
            entryTag.putLong("ExpiresAt", mapEntry.getValue().expiresAt());
            entryTag.putString("TeamName", mapEntry.getValue().teamName());
            list.add(entryTag);
        }
        tag.put("Servants", list);
        return tag;
    }

    private void read(CompoundTag tag) {
        entries.clear();
        ListTag list = tag.getList("Servants", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entryTag = list.getCompound(i);
            ResourceLocation dimension = ResourceLocation.tryParse(entryTag.getString("Dimension"));
            if (dimension == null) {
                continue;
            }
            entries.put(entryTag.getUUID("Entity"), new Entry(
                    entryTag.getUUID("Owner"),
                    dimension,
                    entryTag.getLong("ExpiresAt"),
                    entryTag.getString("TeamName")));
        }
    }
}
