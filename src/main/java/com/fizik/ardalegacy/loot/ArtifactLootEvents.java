package com.fizik.ardalegacy.loot;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.artifact.ArtifactRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/**
 * Adds one rare, globally-unique Legendarium artifact to chest loot.
 *
 * <p>The unique flag lives in {@link UniqueArtifactLootData}; a second copy of
 * the same artifact can never be generated. The three Silmarils are exempt.</p>
 */
@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class ArtifactLootEvents {
    private static final float UNIQUE_CHANCE = 0.10F;

    private ArtifactLootEvents() {
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (!ModList.get().isLoaded("legendarium")) {
            return;
        }
        ResourceLocation name = event.getName();
        if (!name.getPath().startsWith("chests/")) {
            return;
        }

        LootPool.Builder pool = LootPool.lootPool()
                .name("ardalegacy_unique_artifacts")
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance(UNIQUE_CHANCE));

        int entries = 0;
        for (ResourceLocation itemId : ArtifactRegistry.entries().keySet()) {
            Item item = BuiltInRegistries.ITEM.get(itemId);
            if (item == Items.AIR) {
                continue;
            }
            pool.add(LootItem.lootTableItem(item)
                    .apply(UniqueArtifactLootFunction.builder(itemId.toString())));
            entries++;
        }
        if (entries > 0) {
            event.getTable().addPool(pool.build());
        }
    }
}
