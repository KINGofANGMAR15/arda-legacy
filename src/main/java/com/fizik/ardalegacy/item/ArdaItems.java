package com.fizik.ardalegacy.item;

import com.fizik.ardalegacy.ArdaLegacy;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ArdaItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ArdaLegacy.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArdaLegacy.MOD_ID);

    public static final RegistryObject<Item> ONE_RING = ITEMS.register("one_ring",
            () -> new OneRingItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> RACE_CODEX = ITEMS.register("race_codex",
            () -> new RaceCodexItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("ardalegacy",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ardalegacy"))
                    .icon(() -> new ItemStack(ONE_RING.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ONE_RING.get());
                        output.accept(RACE_CODEX.get());
                    })
                    .build());

    private ArdaItems() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
    }
}
