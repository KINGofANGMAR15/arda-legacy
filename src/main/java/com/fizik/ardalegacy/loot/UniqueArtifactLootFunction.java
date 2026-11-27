package com.fizik.ardalegacy.loot;

import com.fizik.ardalegacy.ArdaLegacy;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

/**
 * Claims a Legendarium artifact for the current world.
 *
 * <p>The function is added directly to a runtime loot pool, so its type is
 * never serialized. Returning null from {@link #getType()} is therefore safe.</p>
 */
public final class UniqueArtifactLootFunction implements LootItemFunction {
    private final String itemId;

    public UniqueArtifactLootFunction(String itemId) {
        this.itemId = itemId;
    }

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        if (stack.isEmpty() || "legendarium:silmaril".equals(itemId)) {
            return stack;
        }
        MinecraftServer server = context.getLevel().getServer();
        if (server == null) {
            return stack;
        }
        return UniqueArtifactLootData.get(server).claim(itemId) ? stack : ItemStack.EMPTY;
    }

    @Override
    public LootItemFunctionType getType() {
        return null;
    }

    public static LootItemFunction.Builder builder(String itemId) {
        return new LootItemFunction.Builder() {
            @Override
            public LootItemFunction build() {
                return new UniqueArtifactLootFunction(itemId);
            }
        };
    }

    public static void logMissingType() {
        ArdaLegacy.LOGGER.debug("Runtime-only unique artifact loot function has no serialized type");
    }
}
