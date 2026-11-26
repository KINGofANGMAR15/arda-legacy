package com.fizik.ardalegacy.quest;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Per-player active quest and completion history. */
public final class QuestData extends SavedData {
    public static final String DATA_NAME = "ardalegacy_quests";
    private static final String TAG_PLAYERS = "Players";
    private static final String TAG_PLAYER = "Player";
    private static final String TAG_ACTIVE = "Active";
    private static final String TAG_PROGRESS = "Progress";
    private static final String TAG_COMPLETED = "Completed";

    private final Map<UUID, String> active = new HashMap<>();
    private final Map<UUID, Integer> progress = new HashMap<>();
    private final Map<UUID, Set<String>> completed = new HashMap<>();

    public static QuestData create() {
        return new QuestData();
    }

    public static QuestData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                QuestData::load, QuestData::create, DATA_NAME);
    }

    public Quest active(UUID player) {
        return Quest.byId(active.get(player));
    }

    public int progress(UUID player) {
        return progress.getOrDefault(player, 0);
    }

    public boolean isCompleted(UUID player, Quest quest) {
        Set<String> set = completed.get(player);
        return set != null && set.contains(quest.id());
    }

    public int completedCount(UUID player) {
        Set<String> set = completed.get(player);
        return set == null ? 0 : set.size();
    }

    public boolean start(UUID player, Quest quest) {
        if (player == null || quest == null || active.containsKey(player)
                || isCompleted(player, quest)) {
            return false;
        }
        active.put(player, quest.id());
        progress.put(player, 0);
        setDirty();
        return true;
    }

    public void setProgress(UUID player, Quest quest, int value) {
        if (player == null || quest == null || active(player) != quest) {
            return;
        }
        int clamped = Math.max(0, Math.min(quest.required(), value));
        if (progress.getOrDefault(player, 0) != clamped) {
            progress.put(player, clamped);
            setDirty();
        }
    }

    public void complete(UUID player, Quest quest) {
        if (player == null || quest == null) {
            return;
        }
        active.remove(player);
        progress.remove(player);
        completed.computeIfAbsent(player, ignored -> new HashSet<>()).add(quest.id());
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        Set<UUID> players = new HashSet<>(active.keySet());
        players.addAll(completed.keySet());
        for (UUID uuid : players) {
            CompoundTag entry = new CompoundTag();
            entry.putUUID(TAG_PLAYER, uuid);
            Quest current = active(uuid);
            if (current != null) {
                entry.putString(TAG_ACTIVE, current.id());
                entry.putInt(TAG_PROGRESS, progress(uuid));
            }
            ListTag done = new ListTag();
            for (String id : completed.getOrDefault(uuid, Set.of())) {
                done.add(StringTag.valueOf(id));
            }
            entry.put(TAG_COMPLETED, done);
            list.add(entry);
        }
        tag.put(TAG_PLAYERS, list);
        return tag;
    }

    public static QuestData load(CompoundTag tag) {
        QuestData data = new QuestData();
        ListTag list = tag.getList(TAG_PLAYERS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!entry.hasUUID(TAG_PLAYER)) {
                continue;
            }
            UUID uuid = entry.getUUID(TAG_PLAYER);
            Quest current = Quest.byId(entry.getString(TAG_ACTIVE));
            if (current != null) {
                data.active.put(uuid, current.id());
                data.progress.put(uuid, Math.max(0, Math.min(current.required(), entry.getInt(TAG_PROGRESS))));
            }
            Set<String> done = new HashSet<>();
            ListTag completedTag = entry.getList(TAG_COMPLETED, Tag.TAG_STRING);
            for (int j = 0; j < completedTag.size(); j++) {
                Quest quest = Quest.byId(completedTag.getString(j));
                if (quest != null) {
                    done.add(quest.id());
                }
            }
            if (!done.isEmpty()) {
                data.completed.put(uuid, done);
            }
        }
        return data;
    }
}
