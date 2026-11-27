# Arda Legacy 2.4

**Author:** Fyodor Makovka (KINGofANGMAR15) · **License:** MIT

LOTR-inspired RPG layer for **Minecraft Forge 1.20.1**: six playable races, admin-only
Nazgûl / Dark Lord / Istari roles, 13 kingdoms, 54 Legendarium artifacts, the Three, Seven
and Nine, and an expanded One Ring with corruption and Nazgûl links.

The mod ships with a server kit and a full Middle-earth world installer. Twelve generated
kingdom capitals, persistent quest NPCs, per-kingdom quests, capturable territory and simple
sieges are included.

## Requirements

- Minecraft **1.20.1**
- Forge **47.x** (built against 47.3.19)
- Java **17**
- **Legendarium / Legendary Item** `1.20.X-Legendary-Item-v23.12.29` — required for the
  54 artifact items; without it Arda Legacy still loads and all other features work
- **Curios API** `5.14.1+1.20.1` — required; the lesser rings use its ring slot

Use a clean profile. Epic Fight, Expanded Combat and TACZ are not supported because they
compete for right-click and `R`.

## What is included

### Playable races

On first join the player chooses one of six races:

| Race | Style |
|---|---|
| Human | adaptable, balanced |
| Elf | speed, precision, forest affinity |
| Dwarf | toughness, mining, armor |
| Hobbit | luck, stealth, small size |
| Goblin | speed, dirty tricks |
| Uruk-hai | strength, aggression |

The old 12-race enum is kept for save compatibility. Maia, Orc, Snaga, Beorning, Half-elf
and Troll remain available to admins through `/race set`, but are not offered in the
selection screen.

### Special roles

Assigned only by admins, with hard server-wide limits:

| Role | Limit | Notes |
|---|---|---|
| Nazgûl | **9** | forced Human, Terror ability, ring wraith mode |
| Dark Lord | **1** | forced Maia, domination, fear aura, +6 attack, ring power |
| Istari | **3** | Human/Elf/Maia, Wizard's Counsel, ring hiding |

Limits are enforced in `SavedData`, so they survive logout, restart and hand-edited NBT.

### Kingdoms

13 factions: Gondor, Lothlórien, Rohan, Isengard, Mordor, Erebor, the Shire, Lindon,
Angmar, Mirkwood, Moria, the Blue Mountains, and Neutral.

- `/kingdom` opens the selection/info screen.
- Join is race- and role-checked; Nazgûl and the Dark Lord may only join Mordor.
- Ranks: `RECRUIT` → `MEMBER` → `STEWARD` → `KING`.
- Kings are appointed only with `/kingdom admin king`.
- Kingdom chat: `/k <text>` or `/kingdom chat <text>`.
- Wars, peace, shared home and same-kingdom friendly-fire protection are implemented.
- Members get kingdom bonuses and passive effects; recruits do not.
- Each kingdom has a walled capital. Captured capitals change owner and protect their
  territory from non-members.
- `/kingdom capital` teleports a member to their own capital; `/kingdom siege start <kingdom>`
  starts a siege if the kingdom is at war with the current owner.

### Capitals, NPCs and quests

All twelve joinable kingdoms have a programmatically generated capital at a hand-picked
Middle-earth location: walls, gate towers, a keep, houses, market stalls, roads and lamps.
The first server start builds any missing capitals and saves them into the world; admins can
rebuild or teleport with `/city`.

Every capital has three persistent NPCs — Steward, Captain and Loremaster. Right-click to
open their dialogue. The Steward offers that kingdom's quest; the Loremaster tells local
lore. Quests are simple kill/collect objectives with XP and item rewards, tracked in the HUD
and saved per player.

Capitals are also territory capture points. A siege progresses while the attacking kingdom's
players stand inside the enemy capital and is slowed by defenders. At 100% the capital and
its territory change owner. Non-members cannot break or place blocks inside a held capital.


### Legendarium artifacts

All **54** Legendarium items have a data-driven entry in
`data/ardalegacy/artifacts.json`:

- right-click activates the artifact ability (Shift+right-click does not);
- the lightning staffs (Saruman, Alatar) strike up to **32 blocks** in the direction you
  are looking, instead of only at adjacent targets;
- passive bonuses apply while held in the main hand or offhand;
- server-side cooldowns per player and per item;
- a favored race gets a shorter cooldown and a stronger effect;
- tooltips show the ability, cooldown, favored race and passive bonuses;
- missing Legendarium items are skipped safely.

Twenty ability archetypes are implemented: holy/fire/frost novas, lightning, ground slam,
whirlwind, dash, shield, heal, fear, rally, arrow rain, stealth, lifesteal, poison,
stone skin, beast call, arcane burst, greed and the Silmaril's Light of the Trees.

### The Three, the Seven and the Nine

> **The Nine are soulbound.** A Nazgûl who puts on one of the Nine permanently becomes that Nazgûl; the ring cannot be removed or dropped, survives death, and only `/arda ring unbind <player>` can release it. Wearing the Witch-king's ring grants the Witch-king status and use of the Morgul blade.

All nineteen lesser Rings of Power are separate `ardalegacy` items and use the **Curios ring
slot**. Right-click a ring, or move it into the ring slot, to wear it. Only one lesser ring
can be worn at a time; the choice survives logout. While worn, a small band in the ring's
colour is drawn around the character's right wrist.

| Set | Items | Effect while worn |
|---|---|---|
| Three (Elves) | Nenya, Narya, Vilya | Nenya: Water Breathing, Dolphin's Grace, Resistance I. Narya: Fire Resistance, Speed I, Haste I. Vilya: Regeneration I, Slow Falling, Luck I. No debuffs. |
| Seven (Dwarves) | Ruby, Sapphire, Emerald, Topaz, Amethyst, Diamond, Garnet | Haste I and Luck I. |
| Nine (Men) | Witch-king, Khamûl, Dwar, Ji Indur, Akhorahil, Hoarmurath, Adûnaphel, Ren, Uvatha | Strength I, Resistance I, Speed I, Night Vision. **Only a Nazgûl can wear these.** |

The Nine refuse non-Nazgûl wearers with an action-bar message. The Dark Lord is not a Nazgûl
for this check. Rings are admin-given with `/arda ring ofpower`; they are not craftable.

### Racial equipment, forms and the Morgul blade

Version 2.2 adds ordinary craftable equipment for each of the six playable peoples: helmet, chestplate, leggings, boots, sword and bow. The recipes use iron, leather, sticks and string and are generated into the mod data pack. Nazgûl receive a black hood and cloak; only Nazgûl may wear them. Sauron receives a unique four-piece dark-armour set for the Dark Lord role. Wrong-role armour is automatically removed from the wearer.

The Nazgûl default form is full invisibility. Putting on the Nazgûl cloak replaces it with a fully black silhouette. Dark Lord players can toggle the **Fair Form** — a translucent white-grey elven ghost — and Nazgûl can toggle a bright white-blue **spirit form**:

```text
/arda form fair
/arda form spirit
```

Dark Lord and Nazgûl hitboxes are taller (3.0 and 2.5 blocks), with width scaled proportionally.

The **Morgul blade** is a Netherite-tier sword usable only by the Witch-king. Wear the **Ring of the Witch-king** as a Nazgûl (or assign the status with `/arda role witchking <player>` after the Nazgûl role). Hits inflict eternal Morgul decay, which milk cannot remove. Only a Silmaril — held nearby or used with right-click — cleanses it. After the Witch-king uses the blade, another player who picks it up loses it after three seconds.

## Unique Legendarium loot

Chest loot tables receive a small chance (10%) of one Legendarium artifact. Each artifact can be claimed only once per world; Silmarils are exempt and may repeat. Capital keeps contain loot chests, and the same pool is injected into chest tables from future structures.

## The One Ring

`ardalegacy:one_ring`, not craftable, given by an admin. It is separate from the nineteen
lesser rings and can be worn at the same time as one of them.

| Wearer | Mode | Highlights |
|---|---|---|
| Dark Lord | `DARK_LORD` | Strength III, Resistance II, Regeneration, Fire Resistance, Speed II, +6 attack, fear aura, domination, Nazgûl link, wrath |
| Nazgûl | `WRAITH` | invisibility, Speed II, Resistance I, Night Vision, Water Breathing, daytime Weakness, Terror |
| Istari | `ISTARI` | invisibility, Speed I, Regeneration I, +2 attack, ally regeneration, Hide |
| Everyone else | `STEALTH` | invisibility, Speed II, enhanced hearing |

Corruption rises while the Ring is active and fades while it is inactive. At 10 stacks the
Ring cannot be removed normally; only death or an admin cleanse frees the bearer. The Dark
Lord is immune to corruption and instead gains a low-health wrath burst.

Normal right-click toggles the Ring. Shift+right-click uses the role ability; a Dark Lord
shift-right-clicks a mob to dominate it.

### Middle-earth map

The server kit installs **Middle Earth** by Cullingtron (CurseForge `modded-middle-earth`,
file `5987609`): a 1.19.2 WorldPainter world of **8192 × 7680** blocks, spawn
**2150 / 54 / 2452**. On first start Forge 1.20.1 upgrades it automatically.

The archive is not committed to git. Credits and the exact source are in
`server/MAP_CREDITS.txt`. The unrelated 9Minecraft "Middle Earth Map" contains only Rohan
and must not be used as the server world.

## Client install

1. Create a Forge 1.20.1 profile.
2. Put `ardalegacy-2.4.0.jar`, Curios API and the Legendarium jar into `mods/`.
3. Curios is required, not optional.
4. Launch and create/join a world.

Controls:

- **R** — racial or special-role active ability (rebindable).
- **Right-click one of the Three, Seven or Nine, or move it into the Curios ring slot** — wear that lesser ring. Bound Nazgûl rings cannot be removed.
- **Right-click with the One Ring** — toggle ring mode.
- **Shift + right-click with the One Ring** — role ability; on a mob as Dark Lord — dominate.
- `/race` — race selection.
- `/kingdom` — kingdom screen.
- `/kingdom capital` — travel to your capital.
- `/kingdom siege start <kingdom>` — begin a siege as a king at war.
- `/city list` / `/city here` — list capitals or identify the current one.
- Right-click a capital NPC — dialogue, quests and lore.

## Server quick start

```bash
# 1. Download Middle Earth.zip from the CurseForge link in server/MAP_CREDITS.txt
#    and place it at the default path, or set MAP_ZIP.
export MAP_ZIP=/path/to/Middle\ Earth.zip

# 2. Install Forge, build the mod, copy mods and the map.
./tools/setup_server.sh

# 3. Read https://aka.ms/MinecraftEULA and set eula=true in server/eula.txt.
#    start.sh refuses to launch until you do.

# 4. Start.
cd server
./start.sh
```

`setup_server.sh` writes Aikar/G1GC JVM flags into `server/user_jvm_args.txt`, installs
Forge 1.20.1-47.3.19, builds the mod, copies the jar, copies Curios from `~/Загрузки`
(required), looks for Legendarium in `~/Загрузки`, and calls `install_map.sh` when
`server/world` is absent.

Backups:

```bash
./tools/backup.sh
```

For a fully consistent world snapshot, stop the server first (or run `save-off` / `save-all`
in the console). The first server start may take several minutes while the 1.19.2 world is
upgraded.

`server/start.sh` requires Java 17. If `java -version` is not 17, point `JAVA_HOME` at a
Java 17 JDK (or put its `bin` directory first in `PATH`) before starting the server.

## Admin commands

```
/arda role set <targets> <nazgul|dark_lord|istari>
/arda role clear <targets>
/arda role list

/kingdom admin set <player> <kingdom> [rank]
/kingdom admin king <kingdom> <player>
/kingdom admin unking <kingdom>
/kingdom admin info <kingdom>

/arda ring give <targets>
/arda ring ofpower <targets> <nenya|narya|vilya|dwarf_ring_ruby|...|man_ring_uvatha>
/arda ring unbind <targets>   # release a soulbound Nazgûl ring
/arda ring restore <targets>
/arda ring cleanse <targets>
/arda ring call          # Dark Lord only
/arda selftest <player>

/city build [kingdom]    # rebuild all or one capital
/city tp <kingdom>       # admin teleport to a capital
```

Artifacts are normal Legendarium items; give them with vanilla:

```
/give <player> legendarium:silmaril
/give <player> legendarium:narcil
```

The full item/ability table is in `docs/PLAN_2.0.md`.

## Configuration

- Client: `config/ardalegacy-client.toml` — HUD position/scale, ring status.
- Server: `config/ardalegacy-server.toml` or `<world>/serverconfig/ardalegacy-server.toml` —
  race cooldown, ring multiplier, domination limits, PvP, hearing radius, artifact
  multipliers, Troll/Bear size, sunlight weakness, ring drop permission, city auto-build,
  territory protection, sieges and quests.

## Build and test

```bash
./gradlew build --no-daemon
./gradlew test --no-daemon
```

The jar is written to `build/libs/ardalegacy-2.4.0.jar`. Tests cover race definitions,
NBT persistence, role/kingdom limits, city and quest data, packet codecs, artifact JSON
completeness, One Ring modes, all 19 lesser rings and RU/EN language-key parity.

## Known limitations

- Capitals are compact generated layouts (walls, keep, houses, market); interiors are
  intentionally simple and can be decorated by hand.
- Quests are one introductory kill/collect task per kingdom, with one Steward turn-in.
- Territory protection covers the capital square only, not the whole kingdom region.
- Sieges need online attackers/defenders and an active war; there are no siege camps or NPC
  armies yet.
- No built-in `/arda map` commands; use `/city tp`, `/tp` and `/setworldspawn`.
- The map has terrain but no structures, and some original modpack decoration is absent.
- The map references two Terralith biomes. Without Terralith 1.20.1 those sections load
  with the default biome and log a recoverable warning; terrain itself is unaffected.
- Artifact uniqueness (one Silmaril, one Arkenstone) is an admin rule, not code-enforced.
- The One Ring cannot be dropped with Q, but container storage is not blocked.
- The 19 lesser rings are admin-given only; no survival recipes or loot tables yet.
- Client screens and HUD were compiled and unit-tested, but not visually automated.

## Contributing

Issues and pull requests are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md) for the
development setup and the content areas that need help: iconic landmarks, quests,
structures, balance, UI and translations.

## Licensing

- Mod code and original assets: **MIT**, Copyright (c) 2026 Fyodor Makovka. See [LICENSE](LICENSE).
- Legendarium is a separate mod, is not redistributed here, and keeps its own licence.
- The map belongs to Cullingtron; see `server/MAP_CREDITS.txt` before public use.
- Tolkien names and lore belong to their respective rights holders. This is a non-commercial
  fan project with no official affiliation.
