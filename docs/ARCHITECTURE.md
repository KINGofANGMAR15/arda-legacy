# Architecture note: ring and gear packages

`deslop-please` is a Rust/Cargo tool, so it cannot analyse this Forge/Java project. The
same questions were applied by hand to the packages touched by the Curios work.

## Before

```mermaid
flowchart LR
    item[item<br/>ArdaItems, RingItem, armour items]
    ring[ring<br/>ArdaRing, RingEquipment]
    race[race<br/>RaceData, RingManager]
    gear[gear<br/>GearPiece, GearRestrictions]
    client[client<br/>renderer]

    item --> ring
    ring --> item
    item --> gear
    gear --> item
    race --> item
    item --> race
    client --> item
```

Problems:

- `item` and `ring` formed a package cycle: the registry imported `RingItem`, while
  `RingEquipment` imported `ArdaItems` back.
- `item` and `gear` formed a second cycle: `ArdaItems` imported gear item classes, while
  `GearRestrictions` imported `item.ArdaArmorItem`.
- `race` imported `item.ArdaItems` just to find the One Ring, while `item` imported race
  ring items. That made the registry part of the ring lifecycle.
- `RingEquipment` exposed most helpers publicly even though only `RingItem` and tests used
  them.

## After

```mermaid
flowchart LR
    ring[ring<br/>pure metadata: ArdaRing, RingTier]
    race[race<br/>RingItem, RingEquipment,<br/>OneRingItem, RingManager]
    item[item<br/>composition root:<br/>ArdaItems registry]
    gear[gear<br/>gear items, GearPiece,<br/>GearRestrictions]
    morgul[morgul<br/>MorgulBladeItem]
    client[client<br/>RingCurioRenderer]

    item --> ring
    item --> race
    item --> gear
    item --> morgul
    race --> ring
    gear --> race
    client --> race
```

What changed and why:

1. **`ring` is now a pure metadata package.** `ArdaRing` and `RingTier` contain no
   Minecraft item or player state, so every feature can depend on them without dragging in
   registry or lifecycle code.
2. **`race` owns the worn-ring lifecycle.** `RingItem`, `RingEquipment`, `OneRingItem` and
   `RingManager` live together. This is the layer that knows about `RaceData`, Nazgûl
   identity, Curios slots, death and respawn.
3. **`item` is only the composition root.** `ArdaItems` registers items and points at
   feature-owned item classes. It no longer implements ring or gear behaviour.
4. **`RingEquipment` has a narrow public surface.** Only `tick`, `clear`, `unbind`,
   `handleDeath`, `restoreBoundRing`, `isBoundRing`, `canUse` and `effects` are public.
   Curio callbacks (`onCurioEquipped`, `onCurioUnequipped`, `canEquip`, `canUnequip`) are
   package-private because `RingItem` is in the same package.
5. **One Ring lookup is registry-based.** `RingManager` resolves
   `ardalegacy:one_ring` from `BuiltInRegistries.ITEM`; `race` no longer imports
   `ArdaItems`.
6. **Gear items live with gear rules.** `ArdaArmorItem`, `ArdaSwordItem`, `ArdaBowItem`
   and `GearRestrictions` are in `gear`; `ArdaItems` only registers them.

## Remaining tangles

The project is still a Forge mod with a central registry and cross-cutting event bus.
Some package cycles remain at the feature level, for example `race` ↔ `kingdom` and
`network` ↔ `npc`. They are not hidden with `--allow` files or mechanical moves. The next
natural split would be to extract packet-facing interfaces for `npc`/`kingdom`, so
`network` depends on contracts instead of concrete managers.
