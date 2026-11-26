package com.fizik.ardalegacy.city;

import com.fizik.ardalegacy.kingdom.Kingdom;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.EnumMap;
import java.util.Map;

/** Persisted state for generated capitals. */
public final class CityData extends SavedData {
    public static final String DATA_NAME = "ardalegacy_cities";

    private static final String TAG_CITIES = "Cities";
    private static final String TAG_KINGDOM = "Kingdom";
    private static final String TAG_BASE_Y = "BaseY";
    private static final String TAG_BUILT = "Built";
    private static final String TAG_BUILT_AT = "BuiltAt";

    public record CityRecord(int baseY, boolean built, long builtAt) {
    }

    private final Map<Kingdom, CityRecord> cities = new EnumMap<>(Kingdom.class);

    public static CityData create() {
        return new CityData();
    }

    public static CityData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                CityData::load, CityData::create, DATA_NAME);
    }

    public CityRecord record(Kingdom kingdom) {
        return cities.get(kingdom);
    }

    public Map<Kingdom, CityRecord> cities() {
        return Map.copyOf(cities);
    }

    public void markBuilt(Kingdom kingdom, int baseY, long builtAt) {
        cities.put(kingdom, new CityRecord(baseY, true, builtAt));
        setDirty();
    }

    public void clear(Kingdom kingdom) {
        if (cities.remove(kingdom) != null) {
            setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<Kingdom, CityRecord> entry : cities.entrySet()) {
            CompoundTag city = new CompoundTag();
            city.putString(TAG_KINGDOM, entry.getKey().id());
            city.putInt(TAG_BASE_Y, entry.getValue().baseY());
            city.putBoolean(TAG_BUILT, entry.getValue().built());
            city.putLong(TAG_BUILT_AT, entry.getValue().builtAt());
            list.add(city);
        }
        tag.put(TAG_CITIES, list);
        return tag;
    }

    public static CityData load(CompoundTag tag) {
        CityData data = new CityData();
        ListTag list = tag.getList(TAG_CITIES, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag city = list.getCompound(i);
            Kingdom kingdom = Kingdom.byId(city.getString(TAG_KINGDOM));
            if (kingdom == null) {
                continue;
            }
            data.cities.put(kingdom, new CityRecord(
                    city.getInt(TAG_BASE_Y),
                    city.getBoolean(TAG_BUILT),
                    city.getLong(TAG_BUILT_AT)));
        }
        return data;
    }
}
