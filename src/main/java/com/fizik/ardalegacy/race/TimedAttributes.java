package com.fizik.ardalegacy.race;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TimedAttributes {
    private static final Map<UUID, List<Entry>> ACTIVE = new HashMap<>();

    private TimedAttributes() {
    }

    public static void apply(ServerPlayer player, Attribute attribute, String name,
                             double amount, AttributeModifier.Operation operation, int durationTicks) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        UUID id = UUID.nameUUIDFromBytes(("ardalegacy:temp/" + player.getUUID() + "/" + name)
                .getBytes(StandardCharsets.UTF_8));
        remove(player, id);
        instance.removeModifier(id);
        instance.addTransientModifier(new AttributeModifier(
                id, "ardalegacy.temp." + name, amount, operation));
        long until = player.serverLevel().getGameTime() + durationTicks;
        ACTIVE.computeIfAbsent(player.getUUID(), key -> new ArrayList<>())
                .add(new Entry(id, attribute, until));
    }

    public static void tick(ServerPlayer player) {
        List<Entry> entries = ACTIVE.get(player.getUUID());
        if (entries == null) {
            return;
        }
        long now = player.serverLevel().getGameTime();
        Iterator<Entry> iterator = entries.iterator();
        while (iterator.hasNext()) {
            Entry entry = iterator.next();
            if (entry.until() <= now) {
                AttributeInstance instance = player.getAttribute(entry.attribute());
                if (instance != null) {
                    instance.removeModifier(entry.id());
                }
                iterator.remove();
            }
        }
        if (entries.isEmpty()) {
            ACTIVE.remove(player.getUUID());
        }
    }

    public static void clear(ServerPlayer player) {
        List<Entry> entries = ACTIVE.remove(player.getUUID());
        if (entries == null) {
            return;
        }
        for (Entry entry : entries) {
            AttributeInstance instance = player.getAttribute(entry.attribute());
            if (instance != null) {
                instance.removeModifier(entry.id());
            }
        }
    }

    private static void remove(ServerPlayer player, UUID id) {
        List<Entry> entries = ACTIVE.get(player.getUUID());
        if (entries == null) {
            return;
        }
        entries.removeIf(entry -> entry.id().equals(id));
    }

    private record Entry(UUID id, Attribute attribute, long until) {
    }
}
