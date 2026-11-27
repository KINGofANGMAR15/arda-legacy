package com.fizik.ardalegacy.item;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.gear.ArdaArmorItem;
import com.fizik.ardalegacy.gear.ArdaBowItem;
import com.fizik.ardalegacy.gear.ArdaSwordItem;
import com.fizik.ardalegacy.gear.GearKind;
import com.fizik.ardalegacy.gear.GearPiece;
import com.fizik.ardalegacy.gear.GearSet;
import com.fizik.ardalegacy.ring.ArdaRing;
import com.fizik.ardalegacy.race.OneRingItem;
import com.fizik.ardalegacy.race.RingItem;
import com.fizik.ardalegacy.ring.RingTier;
import com.fizik.ardalegacy.morgul.MorgulBladeItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ArdaItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ArdaLegacy.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArdaLegacy.MOD_ID);

    public static final RegistryObject<Item> ONE_RING = ITEMS.register("one_ring",
            () -> new OneRingItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> RACE_CODEX = ITEMS.register("race_codex",
            () -> new RaceCodexItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> MORGUL_BLADE = ITEMS.register("morgul_blade",
            () -> new MorgulBladeItem(new Item.Properties().stacksTo(1)
                    .rarity(Rarity.EPIC).fireResistant()));

    public static final Map<ArdaRing, RegistryObject<Item>> RINGS =
            new EnumMap<>(ArdaRing.class);
    public static final Map<GearPiece, RegistryObject<Item>> GEAR = new LinkedHashMap<>();

    static {
        for (ArdaRing ring : ArdaRing.values()) {
            Rarity rarity = ring.tier() == RingTier.DWARF ? Rarity.RARE : Rarity.EPIC;
            RINGS.put(ring, ITEMS.register(ring.id(),
                    () -> new RingItem(ring,
                            new Item.Properties().stacksTo(1).rarity(rarity).fireResistant())));
        }
        for (GearPiece piece : GearPiece.all()) {
            Rarity rarity = piece.set().isRoleSet() ? Rarity.EPIC : Rarity.COMMON;
            RegistryObject<Item> item = switch (piece.kind()) {
                case HELMET, CHESTPLATE, LEGGINGS, BOOTS -> ITEMS.register(piece.id(),
                        () -> new ArdaArmorItem(piece, materialFor(piece.set()),
                                new Item.Properties().stacksTo(1).rarity(rarity)));
                case SWORD -> ITEMS.register(piece.id(),
                        () -> new ArdaSwordItem(piece,
                                new Item.Properties().stacksTo(1).rarity(rarity)));
                case BOW -> ITEMS.register(piece.id(),
                        () -> new ArdaBowItem(piece,
                                new Item.Properties().stacksTo(1).durability(384).rarity(rarity)));
            };
            GEAR.put(piece, item);
        }
    }

    private static ArmorMaterial materialFor(GearSet set) {
        if (set == GearSet.NAZGUL) {
            return ArmorMaterials.LEATHER;
        }
        if (set == GearSet.SAURON) {
            return ArmorMaterials.NETHERITE;
        }
        return ArmorMaterials.IRON;
    }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("ardalegacy",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ardalegacy"))
                    .icon(() -> new ItemStack(ONE_RING.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ONE_RING.get());
                        output.accept(RACE_CODEX.get());
                        output.accept(MORGUL_BLADE.get());
                        for (RegistryObject<Item> ring : RINGS.values()) {
                            output.accept(ring.get());
                        }
                        for (RegistryObject<Item> gear : GEAR.values()) {
                            output.accept(gear.get());
                        }
                    })
                    .build());

    private ArdaItems() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
    }
}
