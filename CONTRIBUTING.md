# Contributing to Arda Legacy

Thanks for helping! This is a fan-made LOTR-inspired RPG layer for Minecraft Forge
1.20.1. The project is playable, but there is a lot of room for content, polish and
balancing.

## What is most useful

- **Middle-earth landmarks**: Minas Tirith, Barad-dûr, Helm's Deep, Rivendell,
  Dol Guldur, Mount Doom, Argonath, Hobbiton and other recognisable places. The map
  currently has terrain and 12 generated kingdom capitals, but no iconic movie/book
  landmarks.
- **More quests and dialogue**: additional quest chains, class/race-specific quests,
  NPC dialogue, lore books and reputation.
- **Structures and interiors**: better capitals, dungeons, camps, ruins, roads, bridges
  and siege camps. Structures can be built with WorldEdit and exported, or generated in
  code.
- **Balance**: races, artifacts, the One Ring, kingdom bonuses, sieges and NPC damage.
- **Client UI**: race/kingdom screens, quest journal, map markers, accessibility and
  controller support.
- **Localisation**: Russian and English are complete; more languages are welcome.
- **Tests and bug reports**: NBT persistence, packet codecs, commands, dedicated-server
  behaviour and multiplayer edge cases.

## Development setup

Requirements:

- JDK 17
- Minecraft Forge 1.20.1 (project uses 47.3.19)
- Gradle wrapper is included

```bash
./gradlew build --no-daemon
./gradlew test --no-daemon
```

The mod jar is written to `build/libs/ardalegacy-2.0.0.jar`.

Useful source areas:

- `src/main/java/com/fizik/ardalegacy/race` — races, ring, abilities
- `.../kingdom` — kingdoms, wars, territory, sieges
- `.../artifact` — Legendarium item registry and abilities
- `.../city` — capital definitions and programmatic builder
- `.../npc` and `.../quest` — NPC dialogue and quests
- `src/main/resources/data/ardalegacy/artifacts.json` — artifact table
- `tools/` — map/server setup and data generators

The Middle-earth world is **not** stored in this repository. See `server/MAP_CREDITS.txt`
and `tools/install_map.sh` for the download source and installation steps.

## Pull requests

- Keep changes focused and describe what you tested.
- Run `./gradlew test --no-daemon` before opening a PR.
- Keep `en_us.json` and `ru_ru.json` key-identical; `LangKeysTest` checks parity.
- Do not commit the world, server jars, logs, backups or `run/`.
- Do not add ripped textures, models, sounds or map data. Use original assets or assets
  with a compatible licence, and record the source.
- For large structures, include a schematic/world download and the exact coordinates,
  or implement deterministic generation in `CityBuilder`/a new builder.

## Licence and fan-project note

The project is a non-commercial Tolkien fan work and is not affiliated with the Tolkien
Estate, Middle-earth Enterprises, Mojang or Microsoft. Legendarium is a separate mod and
is not redistributed here. The Middle-earth world belongs to its original author; see
`server/MAP_CREDITS.txt`.

The mod code and original assets are released under the **MIT License** (Copyright
(c) 2026 Fyodor Makovka, see `LICENSE`). By contributing you agree that your contribution
is licensed under the same MIT terms and can be distributed as part of this project.
