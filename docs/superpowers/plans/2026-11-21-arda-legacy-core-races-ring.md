# Arda Legacy — Core, Races, Ring Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Собрать рабочую Forge 1.20.1-версию Arda Legacy: 12 рас с пассивками и активками, выбор расы, HUD, Кольцо Всевластья (Майар/остальные), подчинение сущностей и усиленный слух.

**Architecture:** Один Forge-мод без Mixin. Capability `RaceData` на игроке, `SimpleChannel` для синхронизации, серверные тики для пассивок/Кольца/слуг. Клиент рисует экран выбора расы и HUD, отправляет только намерения. Это **план 1 из 2**: артефакты Legendarium, свои предметы, Curios и полный лут — отдельный план 2, который опирается на интерфейсы этого плана.

**Tech Stack:** Java 17, Forge 1.20.1-47.3.19, ForgeGradle 6, official mappings, JUnit 5, Gson (из Minecraft), HeadlessMc/Prism для интеграционных проверок.

**Spec:** `/home/fizik/arda-legacy/docs/superpowers/specs/2026-11-21-arda-legacy-design.md` (читать вместе с этим планом; план не дублирует таблицы рас/способностей).

---

## Global Constraints

- Minecraft **Forge 1.20.1**, Java **17**, Forge **47.3.19**, mappings **official 1.20.1**, **без Mixin/MixinGradle**.
- Mod id **`ardalegacy`**, пакет **`com.fizik.ardalegacy`**, версия **1.0.0**, автор `fizik`.
- Legendarium **опционален** в этом плане: никакого кода/ассетов из Legendarium; только будущие registry ID в плане 2.
- Никаких ассетов/кода из Middle-earth (Fabric, ARR); все текстуры — наши, генерируются `tools/generate_textures.py`.
- Curios в этом плане не используется; интеграция — план 2.
- Все способности, эффекты, подчинение и кулдауны проверяются **на сервере**; клиент только рисует и отправляет намерения.
- Сканы — throttled: пассивки раз в 10 тиков, Кольцо/слух раз в 20, Dominion раз в 10. Никаких `getEntities` каждый тик.
- Целевой инстанс — **чистый** Prism/HeadlessMc-профиль (наш мод + Legendarium + Curios в тестах). Существующие сборки пользователя не изменять.
- Epic Fight/Expanded Combat/TACZ в v1 не поддерживаются.
- Сборка: `./gradlew build --no-daemon`; JUnit 5 через `useJUnitPlatform()`.
- Каждый таск заканчивается зелёным тестом/сборкой и коммитом. Ветка `feat/arda-legacy` (не коммитить в default branch).

## Review Focus

1. **Игрок без выбранной расы** жмёт R/ПКМ Кольцом → сообщение, никаких эффектов, нет краша. Тест: `RingManagerTest.modeForNull` + интеграционный сценарий Task 13.
2. **Выход/смерть/смена измерения владельца со слугами** → слуги освобождены, нет «призрачных» слуг и ошибок в логе. Тест: `DominionDataTest` + Task 13.
3. **Смена расы при активном Кольце** → режим не смешивается (Mайар-баффы не остаются у смертного). Тест: `RingManagerTest.modeFor` + Task 13.
4. **Тролль/Bear Form** → хитбокс, eye height и клиентский рендер согласованы; камера не проваливается. Тест: `RaceSizeTest` + Task 13.
5. **Мир без Legendarium/Curios** → мод грузится, расы и Кольцо работают, лог без ERROR. Task 13.

---

## File Structure (Plan 1)

```
arda-legacy/
├── build.gradle, settings.gradle, gradle.properties
├── gradlew, gradlew.bat, gradle/wrapper/*
├── .gitignore
├── tools/generate_textures.py
├── docs/superpowers/{specs,plans}/...
└── src/
    ├── main/java/com/fizik/ardalegacy/
    │   ├── ArdaLegacy.java
    │   ├── config/ArdaConfig.java
    │   ├── race/
    │   │   ├── Race.java
    │   │   ├── RaceDefinition.java
    │   │   ├── RaceDefinitions.java
    │   │   ├── RaceEffect.java
    │   │   ├── RaceAbility.java
    │   │   ├── RingMode.java
    │   │   ├── RaceData.java
    │   │   ├── RaceCapability.java
    │   │   ├── RaceProvider.java
    │   │   ├── RaceCapabilityEvents.java
    │   │   ├── RaceManager.java
    │   │   ├── RaceEvents.java
    │   │   ├── RaceAbilities.java
    │   │   ├── RaceAbilityEvents.java
    │   │   ├── TimedAttributes.java
    │   │   ├── RaceSize.java
    │   │   └── RaceSizeEvents.java
    │   ├── network/
    │   │   ├── ArdaNetwork.java
    │   │   ├── S2COpenRaceScreen.java
    │   │   ├── S2CRaceSync.java
    │   │   ├── S2CPlayerRaceSync.java
    │   │   ├── C2SChooseRace.java
    │   │   └── C2SUseRaceAbility.java
    │   ├── client/
    │   │   ├── ClientRaceCache.java
    │   │   ├── ClientRaceScreenOpener.java
    │   │   ├── RaceSelectionScreen.java
    │   │   ├── RaceHudOverlay.java
    │   │   ├── KeyBindings.java
    │   │   ├── ArdaClient.java
    │   │   └── RaceRenderEvents.java
    │   ├── item/
    │   │   ├── ArdaItems.java
    │   │   ├── OneRingItem.java
    │   │   └── RaceCodexItem.java
    │   └── dominion/
    │       ├── DominionData.java
    │       ├── DominionManager.java
    │       ├── DominionEvents.java
    │       └── Targeting.java
    └── main/resources/
        ├── META-INF/mods.toml
        ├── pack.mcmeta
        └── assets/ardalegacy/{lang,models,textures}/...
```

---

## Task 1: Project scaffold and first build

**Files:**
- Create: `build.gradle`, `settings.gradle`, `gradle.properties`, `.gitignore`
- Copy: `gradlew`, `gradlew.bat`, `gradle/` from `/home/fizik/piercing/`
- Create: `src/main/java/com/fizik/ardalegacy/ArdaLegacy.java`
- Create: `src/main/resources/META-INF/mods.toml`
- Create: `src/main/resources/pack.mcmeta`

**Interfaces:**
- Produces: `ArdaLegacy.MOD_ID = "ardalegacy"`, `ArdaLegacy.LOGGER`, собранный jar.

- [ ] **Step 1: Copy the Gradle wrapper from the working project**

Run:
```bash
cp /home/fizik/piercing/gradlew /home/fizik/piercing/gradlew.bat /home/fizik/arda-legacy/
cp -r /home/fizik/piercing/gradle /home/fizik/arda-legacy/
```
Expected: `arda-legacy/gradlew` exists and is executable.

- [ ] **Step 2: Write `build.gradle`**

```groovy
plugins {
    id 'eclipse'
    id 'idea'
    id 'maven-publish'
    id 'net.minecraftforge.gradle' version '[6.0,6.2)'
}

version = mod_version
group = mod_group_id

base { archivesName = mod_id }

java.toolchain.languageVersion = JavaLanguageVersion.of(17)

minecraft {
    mappings channel: mapping_channel, version: mapping_version
    copyIdeResources = true
    runs {
        configureEach {
            workingDirectory project.file('run')
            property 'forge.logging.markers', ''
            property 'forge.logging.console.level', 'debug'
            mods { "${mod_id}" { source sourceSets.main } }
        }
        client { property 'forge.enabledGameTestNamespaces', mod_id }
        server {
            property 'forge.enabledGameTestNamespaces', mod_id
            args '--nogui'
        }
    }
}

repositories { mavenCentral() }

dependencies {
    minecraft "net.minecraftforge:forge:${minecraft_version}-${forge_version}"
    testImplementation 'org.junit.jupiter:junit-jupiter:5.10.2'
}

tasks.named('test', Test).configure { useJUnitPlatform() }
tasks.named('compileJava').configure { options.encoding = 'UTF-8' }
```

- [ ] **Step 3: Write `settings.gradle` and `gradle.properties`**

`settings.gradle`:
```groovy
pluginManagement {
    repositories {
        gradlePluginPortal()
        maven { url = 'https://maven.minecraftforge.net/' }
    }
}
plugins { id 'org.gradle.toolchains.foojay-resolver-convention' version '0.8.0' }
rootProject.name = 'ardalegacy'
```

`gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx3G
org.gradle.daemon=false

minecraft_version=1.20.1
forge_version=47.3.19
mapping_channel=official
mapping_version=1.20.1

mod_id=ardalegacy
mod_name=Arda Legacy
mod_version=1.0.0
mod_group_id=com.fizik.ardalegacy
mod_authors=fizik
```

- [ ] **Step 4: Write `mods.toml` and `pack.mcmeta`**

`src/main/resources/META-INF/mods.toml`:
```toml
modLoader="javafml"
loaderVersion="[47,)"
license="All Rights Reserved"

[[mods]]
modId="ardalegacy"
version="1.0.0"
displayName="Arda Legacy"
authors="fizik"
description='''
LOTR-inspired races, the One Ring, domination, and Middle-earth artifact powers.
'''

[[dependencies.ardalegacy]]
modId="forge"
mandatory=true
versionRange="[47,)"
ordering="NONE"
side="BOTH"

[[dependencies.ardalegacy]]
modId="minecraft"
mandatory=true
versionRange="[1.20.1,1.21)"
ordering="NONE"
side="BOTH"

[[dependencies.ardalegacy]]
modId="legendarium"
mandatory=false
versionRange="[23.12.29,)"
ordering="AFTER"
side="BOTH"

[[dependencies.ardalegacy]]
modId="curios"
mandatory=false
versionRange="[5.14.1,)"
ordering="AFTER"
side="BOTH"
```

`src/main/resources/pack.mcmeta`:
```json
{"pack":{"description":"Arda Legacy resources","pack_format":15}}
```

- [ ] **Step 5: Write the main class**

`src/main/java/com/fizik/ardalegacy/ArdaLegacy.java`:
```java
package com.fizik.ardalegacy;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(ArdaLegacy.MOD_ID)
public final class ArdaLegacy {
    public static final String MOD_ID = "ardalegacy";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ArdaLegacy() {
        // Registrations are added by later tasks.
    }
}
```

- [ ] **Step 6: Add `.gitignore`, initialize git and the feature branch**

`.gitignore`:
```gitignore
.gradle/
build/
run/
logs/
*.iml
.idea/
.vscode/
libs/*.jar
```

Run:
```bash
cd /home/fizik/arda-legacy
git init
git branch -m main
git checkout -b feat/arda-legacy
```

- [ ] **Step 7: Build and verify the jar**

Run:
```bash
cd /home/fizik/arda-legacy
./gradlew build --no-daemon
```
Expected: `BUILD SUCCESSFUL`; `build/libs/ardalegacy-1.0.0.jar` exists.
Run:
```bash
unzip -l build/libs/ardalegacy-1.0.0.jar | grep -E 'mods.toml|ArdaLegacy.class|pack.mcmeta'
```
Expected: all three entries present.

- [ ] **Step 8: Commit**

```bash
git add .gitignore build.gradle settings.gradle gradle.properties gradlew gradlew.bat gradle src docs
git commit -m "chore: scaffold Arda Legacy Forge 1.20.1 project"
```

---

## Task 2: Config

**Files:**
- Create: `src/main/java/com/fizik/ardalegacy/config/ArdaConfig.java`
- Modify: `ArdaLegacy.java` (constructor)
- Test: `src/test/java/com/fizik/ardalegacy/config/ArdaConfigTest.java`

**Interfaces:**
- Consumes: `ArdaLegacy.MOD_ID`.
- Produces: `ArdaConfig.register(IEventBus)`, static `ForgeConfigSpec.IntValue/BooleanValue/DoubleValue` fields and getters used by later tasks.

- [ ] **Step 1: Write the failing test**

`ArdaConfigTest.java`:
```java
package com.fizik.ardalegacy.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ArdaConfigTest {
    @Test void dominationDefaults() {
        assertEquals(5, ArdaConfig.DOMINATION_MAX_SERVANTS.getDefault());
        assertEquals(300, ArdaConfig.DOMINATION_DURATION_SECONDS.getDefault());
        assertEquals(false, ArdaConfig.DOMINATION_PVP.getDefault());
        assertEquals(false, ArdaConfig.PVP_ABILITIES.getDefault());
        assertEquals(true, ArdaConfig.BUFF_ALL_PLAYERS.getDefault());
    }

    @Test void raceAndHudDefaults() {
        assertEquals(300, ArdaConfig.RACE_CHANGE_COOLDOWN_SECONDS.getDefault());
        assertEquals(24, ArdaConfig.HEARING_RADIUS.getDefault());
        assertEquals(false, ArdaConfig.HEARING_INCLUDE_PLAYERS.getDefault());
        assertEquals(true, ArdaConfig.HUD_ENABLED.getDefault());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests '*ArdaConfigTest'`
Expected: FAIL (ArdaConfig does not exist).

- [ ] **Step 3: Implement `ArdaConfig`**

Create `ArdaConfig.java` with two `ForgeConfigSpec`s. Use `public static final ForgeConfigSpec.IntValue` / `BooleanValue` / `DoubleValue` fields named exactly as the test expects, and getters:

```java
public static boolean enableRaces();
public static int raceChangeCooldownSeconds();
public static double ringPowerMultiplier();
public static int dominationMaxServants();
public static int dominationDurationSeconds();
public static boolean dominationPvp();
public static boolean pvpAbilities();
public static boolean buffAllPlayers();
public static int hearingRadius();
public static boolean hearingIncludePlayers();
public static boolean artifactPassivesEnabled();
public static boolean artifactActivesEnabled();
public static double artifactCooldownMultiplier();
public static double favoredRaceCooldownMultiplier();
public static double favoredRaceEffectMultiplier();
public static double trollSizeScale();
public static int beorningBearFormSeconds();
public static boolean trollSunlightWeakness();
public static boolean hudEnabled();
public static int hudX();
public static int hudY();
public static double hudScale();
public static boolean showRingStatus();
public static boolean showHearingHint();
```

Server defaults: `enableRaces=true`, `raceChangeCooldownSeconds=300`, `ringPowerMultiplier=1.0`, `dominationMaxServants=5`, `dominationDurationSeconds=300`, `dominationPvp=false`, `pvpAbilities=false`, `buffAllPlayers=true`, `hearingRadius=24`, `hearingIncludePlayers=false`, `artifactPassivesEnabled=true`, `artifactActivesEnabled=true`, `artifactCooldownMultiplier=1.0`, `favoredRaceCooldownMultiplier=0.8`, `favoredRaceEffectMultiplier=1.2`, `trollSizeScale=1.25`, `beorningBearFormSeconds=15`, `trollSunlightWeakness=true`.

Client defaults: `hudEnabled=true`, `hudX=10`, `hudY=-40`, `hudScale=1.0`, `showRingStatus=true`, `showHearingHint=true`.

`register(IEventBus)` calls `ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SERVER_SPEC)` and `CLIENT`.

Add to `ArdaLegacy` constructor: `ArdaConfig.register(modBus);` with `IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();`.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests '*ArdaConfigTest'`
Expected: PASS.

- [ ] **Step 5: Build and commit**

Run: `./gradlew build --no-daemon`
Expected: `BUILD SUCCESSFUL`.
```bash
git add src/main/java/com/fizik/ardalegacy/config/ArdaConfig.java src/main/java/com/fizik/ardalegacy/ArdaLegacy.java src/test/java/com/fizik/ardalegacy/config/ArdaConfigTest.java
git commit -m "feat: add server and client config"
```

---

## Task 3: Race model

**Files:**
- Create: `race/Race.java`, `race/RingMode.java`, `race/RaceAbility.java`, `race/RaceEffect.java`, `race/RaceDefinition.java`, `race/RaceDefinitions.java`
- Test: `src/test/java/com/fizik/ardalegacy/race/RaceDefinitionsTest.java`

**Interfaces:**
- Produces:
  - `enum Race { MAIA, HUMAN, ELF, DWARF, HOBBIT, ORC, URUK, GOBLIN, SNAGA, BEORNING, HALF_ELF, TROLL }` with `String id()`, `String translationKey()`, `String descriptionKey()`, `boolean isMaia()`, static `Race byId(String)` (null when unknown).
  - `enum RingMode { MAIA_POWER, STEALTH }` with `String id()`.
  - `enum RaceAbility` with `String id()`, `int cooldownTicks()`, `String translationKey()`.
  - `record RaceEffect(MobEffect effect, int amplifier, boolean ambient, boolean showParticles)`.
  - `record RaceDefinition(Race race, double maxHealthBonus, double attackDamageBonus, double movementSpeedMultiplier, double armorBonus, double armorToughnessBonus, double attackSpeedBonus, double luckBonus, double knockbackResistanceBonus, double fallDamageMultiplier, double scale, List<RaceEffect> passiveEffects, RaceAbility activeAbility, RingMode ringMode)`.
  - `final class RaceDefinitions { static RaceDefinition get(Race race); static Map<Race, RaceDefinition> all(); }`.

- [ ] **Step 1: Write the failing test**

`RaceDefinitionsTest.java`:
```java
package com.fizik.ardalegacy.race;

import net.minecraft.world.effect.MobEffects;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class RaceDefinitionsTest {
    @Test void hasTwelveRaces() {
        assertEquals(12, Race.values().length);
        assertEquals(12, RaceDefinitions.all().size());
    }

    @Test void idsAreUniqueAndResolvable() {
        Set<String> ids = new HashSet<>();
        for (Race race : Race.values()) {
            assertTrue(ids.add(race.id()), "duplicate id " + race.id());
            assertEquals(race, Race.byId(race.id()));
        }
        assertNull(Race.byId("saruman"));
    }

    @Test void maiaOwnsTheRingMode() {
        assertEquals(RingMode.MAIA_POWER, RaceDefinitions.get(Race.MAIA).ringMode());
        for (Race race : Race.values())
            if (race != Race.MAIA) assertEquals(RingMode.STEALTH, RaceDefinitions.get(race).ringMode());
    }

    @Test void hobbitHasSpeedAndLuck() {
        RaceDefinition hobbit = RaceDefinitions.get(Race.HOBBIT);
        assertTrue(hobbit.passiveEffects().stream()
            .anyMatch(e -> e.effect() == MobEffects.MOVEMENT_SPEED && e.amplifier() == 0));
        assertEquals(1.0, hobbit.luckBonus(), 0.001);
        assertEquals(0.5, hobbit.fallDamageMultiplier(), 0.001);
    }

    @Test void trollIsBigAndSlow() {
        RaceDefinition troll = RaceDefinitions.get(Race.TROLL);
        assertEquals(10.0, troll.maxHealthBonus(), 0.001);
        assertEquals(3.0, troll.attackDamageBonus(), 0.001);
        assertEquals(0.90, troll.movementSpeedMultiplier(), 0.001);
        assertEquals(1.25, troll.scale(), 0.001);
    }

    @Test void abilityCooldownsMatchSpec() {
        assertEquals(90 * 20, RaceAbility.AINURS_PRESENCE.cooldownTicks());
        assertEquals(50 * 20, RaceAbility.SECOND_BREAKFAST.cooldownTicks());
        assertEquals(120 * 20, RaceAbility.BEAR_FORM.cooldownTicks());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests '*RaceDefinitionsTest'`
Expected: FAIL (classes do not exist).

- [ ] **Step 3: Implement the model**

Use the stats from spec §6.1. Key mapping:

| Race | maxHealth | attackDamage | speedMult | armor | toughness | attackSpeed | luck | fallMult | scale | passive effects | active | ring |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| MAIA | 4 | 0 | 1.00 | 0 | 0 | 0 | 0 | 1 | 1.00 | Slow Falling, Water Breathing | AINURS_PRESENCE | MAIA_POWER |
| HUMAN | 2 | 1 | 1.00 | 0 | 0 | 0 | 0 | 1 | 1.00 | — | LAST_STAND | STEALTH |
| ELF | 0 | 0 | 1.05 | 0 | 0 | 0 | 0 | 1 | 1.00 | Night Vision | ELVEN_GRACE | STEALTH |
| DWARF | 0 | 0 | 1.00 | 2 | 0 | 0 | 0 | 1 | 1.00 | Haste I | STONEFORM | STEALTH |
| HOBBIT | 0 | 0 | 1.00 | 0 | 0 | 0 | 1 | 0.5 | 1.00 | Speed I | SECOND_BREAKFAST | STEALTH |
| ORC | -1 | 2 | 1.00 | 0 | 0 | 0 | 0 | 1 | 1.00 | — | BLOODLUST | STEALTH |
| URUK | 4 | 1 | 0.95 | 0 | 0 | 0 | 0 | 1 | 1.00 | — | BERSERK | STEALTH |
| GOBLIN | 0 | 0 | 1.00 | 0 | 0 | 0.5 | 0 | 1 | 1.00 | Speed I | CAVE_STALKER | STEALTH |
| SNAGA | 0 | -1 | 1.10 | 0 | 0 | 0.5 | 0 | 1 | 1.00 | — | SCUTTLE | STEALTH |
| BEORNING | 2 | 1 | 1.00 | 0 | 0 | 0 | 0 | 1 | 1.00 | — | BEAR_FORM | STEALTH |
| HALF_ELF | 2 | 0 | 1.00 | 0 | 0 | 0 | 0 | 1 | 1.00 | Night Vision | TWILIGHT_GRACE | STEALTH |
| TROLL | 10 | 3 | 0.90 | 0 | 0 | 0 | 0 | 1 | 1.25 | — | STONEHIDE | STEALTH |

`RaceAbility` cooldowns (seconds): AINURS_PRESENCE 90, LAST_STAND 90, ELVEN_GRACE 60, STONEFORM 70, SECOND_BREAKFAST 50, BLOODLUST 60, BERSERK 90, CAVE_STALKER 50, SCUTTLE 40, BEAR_FORM 120, TWILIGHT_GRACE 70, STONEHIDE 120. `cooldownTicks() = seconds * 20`.

`translationKey()` = `"race.ardalegacy." + id`; `descriptionKey()` = `translationKey() + ".desc"`; `RaceAbility.translationKey()` = `"ability.ardalegacy." + id`.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests '*RaceDefinitionsTest'`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/fizik/ardalegacy/race src/test/java/com/fizik/ardalegacy/race/RaceDefinitionsTest.java
git commit -m "feat: add 12-race model and definitions"
```

---

## Task 4: Player race capability

**Files:**
- Create: `race/RaceData.java`, `race/RaceCapability.java`, `race/RaceProvider.java`, `race/RaceCapabilityEvents.java`
- Test: `src/test/java/com/fizik/ardalegacy/race/RaceDataTest.java`

**Interfaces:**
- Consumes: `Race`.
- Produces:
  - `RaceData` with `Race getRace()`, `void setRace(Race)`, `boolean isChosen()`, `void setChosen(boolean)`, `boolean isRingActive()`, `void setRingActive(boolean)`, `long getLastRaceChange()`, `void setLastRaceChange(long)`, `long getRaceAbilityReadyAt()`, `void setRaceAbilityReadyAt(long)`, `long getBearFormUntil()`, `void setBearFormUntil(long)`, `long getLifestealUntil()`, `void setLifestealUntil(long)`, `long getFallImmuneUntil()`, `void setFallImmuneUntil(long)`, `String getRingMode()`, `void setRingMode(String)`, `Map<ResourceLocation, Long> getArtifactCooldowns()`, `void setArtifactCooldown(ResourceLocation, long)`, `void copyFrom(RaceData)`, `boolean hasRace()`, `boolean isMaia()`.
  - `RaceCapability.get(Player)` returns `RaceData` or `null`; `RaceCapability.getOptional(LivingEntity)` returns `LazyOptional<RaceData>`.
  - `RaceProvider` implements `ICapabilitySerializable<CompoundTag>`.

- [ ] **Step 1: Write the failing test**

`RaceDataTest.java`:
```java
package com.fizik.ardalegacy.race;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RaceDataTest {
    @Test void nbtRoundTrip() {
        RaceData data = new RaceData();
        data.setRace(Race.ELF);
        data.setChosen(true);
        data.setRingActive(true);
        data.setRingMode("stealth");
        data.setLastRaceChange(123);
        data.setRaceAbilityReadyAt(456);
        data.setBearFormUntil(789);
        data.setLifestealUntil(111);
        data.setFallImmuneUntil(222);
        data.setArtifactCooldown(new ResourceLocation("legendarium", "weapon_aeglos"), 1000);

        CompoundTag tag = data.serializeNBT();
        RaceData copy = new RaceData();
        copy.deserializeNBT(tag);

        assertEquals(Race.ELF, copy.getRace());
        assertTrue(copy.isChosen());
        assertTrue(copy.isRingActive());
        assertEquals("stealth", copy.getRingMode());
        assertEquals(123, copy.getLastRaceChange());
        assertEquals(456, copy.getRaceAbilityReadyAt());
        assertEquals(789, copy.getBearFormUntil());
        assertEquals(111, copy.getLifestealUntil());
        assertEquals(222, copy.getFallImmuneUntil());
        assertEquals(1000, copy.getArtifactCooldowns().get(new ResourceLocation("legendarium", "weapon_aeglos")));
    }

    @Test void unknownRaceIsNull() {
        RaceData data = new RaceData();
        CompoundTag tag = new CompoundTag();
        tag.putString("Race", "saruman");
        data.deserializeNBT(tag);
        assertNull(data.getRace());
        assertFalse(data.hasRace());
    }

    @Test void copyFromResetsRingActive() {
        RaceData old = new RaceData();
        old.setRace(Race.MAIA);
        old.setChosen(true);
        old.setRingActive(true);
        old.setRaceAbilityReadyAt(99);
        RaceData fresh = new RaceData();
        fresh.copyFrom(old);
        assertEquals(Race.MAIA, fresh.getRace());
        assertTrue(fresh.isChosen());
        assertFalse(fresh.isRingActive());
        assertEquals(99, fresh.getRaceAbilityReadyAt());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests '*RaceDataTest'`
Expected: FAIL.

- [ ] **Step 3: Implement the capability**

`RaceData` NBT keys: `Race` (string, optional), `Chosen`, `RingActive`, `RingMode`, `LastRaceChange`, `RaceAbilityReadyAt`, `BearFormUntil`, `LifestealUntil`, `FallImmuneUntil`, `ArtifactCooldowns` (compound of `resourceLocation -> long`). `copyFrom` copies all fields except `ringActive` (sets false).

`RaceCapability`:
```java
public static final Capability<RaceData> RACE_DATA =
    CapabilityManager.get(new CapabilityToken<>() {});
```
`getOptional(LivingEntity)` returns `entity.getCapability(RACE_DATA)`; `get(Player)` returns `.orElse(null)`.

`RaceProvider`:
```java
public final class RaceProvider implements ICapabilitySerializable<CompoundTag> {
    private final RaceData data = new RaceData();
    private final LazyOptional<RaceData> optional = LazyOptional.of(() -> data);
    // getCapability, serializeNBT, deserializeNBT, invalidate
}
```

`RaceCapabilityEvents` with two nested subscribers:
- MOD bus: `event.register(RaceData.class);`
- Forge bus: if `event.getObject() instanceof Player`, `event.addCapability(new ResourceLocation(ArdaLegacy.MOD_ID, "race"), new RaceProvider());`

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests '*RaceDataTest'`
Expected: PASS.

- [ ] **Step 5: Build and commit**

Run: `./gradlew build --no-daemon`
Expected: `BUILD SUCCESSFUL`.
```bash
git add src/main/java/com/fizik/ardalegacy/race/RaceData.java src/main/java/com/fizik/ardalegacy/race/RaceCapability.java src/main/java/com/fizik/ardalegacy/race/RaceProvider.java src/main/java/com/fizik/ardalegacy/race/RaceCapabilityEvents.java src/test/java/com/fizik/ardalegacy/race/RaceDataTest.java
git commit -m "feat: add player race capability"
```

---

## Task 5: Race manager, attributes, passives, lifecycle events

**Files:**
- Create: `race/RaceManager.java`, `race/RaceEvents.java`
- Test: `src/test/java/com/fizik/ardalegacy/race/RaceManagerTest.java`

**Interfaces:**
- Consumes: `RaceData`, `RaceDefinitions`, `RaceCapability`, `ArdaConfig`.
- Produces:
  - `RaceManager.canChangeRace(RaceData data, long gameTime, long cooldownTicks)` — pure.
  - `RaceManager.chooseRace(ServerPlayer player, String raceId)`.
  - `RaceManager.setRace(ServerPlayer player, Race race, boolean bypassCooldown)`.
  - `RaceManager.resetRace(ServerPlayer player)`.
  - `RaceManager.applyAttributes(ServerPlayer player)`, `removeAttributes(ServerPlayer player)`.
  - `RaceManager.onLogin(ServerPlayer player)`, `onRespawn(ServerPlayer player)`, `tick(ServerPlayer player)`.
  - `RaceManager.sync(ServerPlayer player)` — added in Task 6.
  - `RaceManager.openScreen(ServerPlayer player)` — added in Task 6.

- [ ] **Step 1: Write the failing test**

`RaceManagerTest.java`:
```java
package com.fizik.ardalegacy.race;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RaceManagerTest {
    @Test void firstChoiceAlwaysAllowed() {
        RaceData data = new RaceData();
        assertTrue(RaceManager.canChangeRace(data, 1000, 6000));
    }

    @Test void cooldownBlocksThenAllows() {
        RaceData data = new RaceData();
        data.setChosen(true);
        data.setLastRaceChange(1000);
        assertFalse(RaceManager.canChangeRace(data, 2000, 6000));
        assertFalse(RaceManager.canChangeRace(data, 6999, 6000));
        assertTrue(RaceManager.canChangeRace(data, 7000, 6000));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests '*RaceManagerTest'`
Expected: FAIL.

- [ ] **Step 3: Implement `RaceManager`**

Attribute modifier UUIDs: `UUID.nameUUIDFromBytes(("ardalegacy:race/" + race.id() + "/" + key).getBytes(StandardCharsets.UTF_8))`, where `key` is one of `max_health`, `attack_damage`, `movement_speed`, `armor`, `armor_toughness`, `attack_speed`, `luck`, `knockback_resistance`.

`applyAttributes`:
- Remove all race modifier UUIDs for the current race first (`removeModifier(uuid)`), then add transient modifiers:
  - `MAX_HEALTH` ADDITION `maxHealthBonus`
  - `ATTACK_DAMAGE` ADDITION `attackDamageBonus`
  - `MOVEMENT_SPEED` MULTIPLY_BASE `movementSpeedMultiplier - 1.0` (skip if 0)
  - `ARMOR` ADDITION `armorBonus`
  - `ARMOR_TOUGHNESS` ADDITION `armorToughnessBonus`
  - `ATTACK_SPEED` ADDITION `attackSpeedBonus`
  - `LUCK` ADDITION `luckBonus`
  - `KNOCKBACK_RESISTANCE` ADDITION `knockbackResistanceBonus`
- Clamp health to new max after max-health changes.

`removeAttributes`: iterate all `Race.values()` and all keys, `removeModifier(uuid)`.

`tick(ServerPlayer)`:
- return if `!ArdaConfig.enableRaces()` or `player.tickCount % 10 != 0`.
- if no race: return.
- apply passive effects: for each `RaceEffect`, if `player.getEffect(effect) == null` or `duration < 20`, add `new MobEffectInstance(effect, 60, amplifier, ambient, showParticles)`.
- Task 11 adds troll sunlight here; Task 9 adds `RingManager.tick` every 20 ticks; Task 7A adds `TimedAttributes.tick`.

`onLogin`/`onRespawn`: if race != null, `applyAttributes`; `tick` once; Task 6 adds sync/screen scheduling.

`chooseRace`: if `!ArdaConfig.enableRaces()` return false; `Race.byId(raceId)`; if null return false; read data; if `!canChangeRace(data, gameTime, ArdaConfig.raceChangeCooldownSeconds() * 20L)` return false; call `setRace(player, race, false)`; return true.

`setRace`: remember old race; if old != null `removeAttributes`; set data race/chosen/lastRaceChange; `applyAttributes`; `tick`; if ring active -> Task 9 adds `RingManager.deactivate(player)`; Task 6 adds `sync(player)`.

`resetRace`: remove attributes; clear race/chosen/ring state; Task 6 sync; Task 10 release servants.

`RaceEvents`:
- `@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)`.
- `onLogin`, `onRespawn`, `onClone` (copy capability), `onTick` (phase END, server player -> `RaceManager.tick`).

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests '*RaceManagerTest'`
Expected: PASS.

- [ ] **Step 5: Build and commit**

Run: `./gradlew build --no-daemon`
```bash
git add src/main/java/com/fizik/ardalegacy/race/RaceManager.java src/main/java/com/fizik/ardalegacy/race/RaceEvents.java src/test/java/com/fizik/ardalegacy/race/RaceManagerTest.java
git commit -m "feat: apply race attributes and passives"
```

---

## Task 6: Network sync + race selection UI + HUD

**Files:**
- Create: `network/ArdaNetwork.java`, `network/S2COpenRaceScreen.java`, `network/S2CRaceSync.java`, `network/S2CPlayerRaceSync.java`, `network/C2SChooseRace.java`
- Create: `client/ClientRaceCache.java`, `client/ClientRaceScreenOpener.java`, `client/RaceSelectionScreen.java`, `client/RaceHudOverlay.java`, `client/ArdaClient.java`
- Modify: `ArdaLegacy.java` (register channel), `RaceManager.java` (sync, open screen, login scheduling)
- Test: `src/test/java/com/fizik/ardalegacy/network/PacketCodecTest.java`, `src/test/java/com/fizik/ardalegacy/client/ClientRaceCacheTest.java`

**Interfaces:**
- Consumes: `Race`, `RaceData`, `RaceCapability`, `RaceManager`.
- Produces:
  - `ArdaNetwork.CHANNEL`, `register()`, `<MSG> sendToPlayer(ServerPlayer, MSG)`, `<MSG> sendToAll(MSG)`, `<MSG> sendToServer(MSG)`.
  - `S2COpenRaceScreen()`, `S2CRaceSync(String raceId, boolean chosen, boolean ringActive, long readyAt, long bearFormUntil, long serverGameTime)`, `S2CPlayerRaceSync(UUID playerId, String raceId, long bearFormUntil, long serverGameTime)`, `C2SChooseRace(String raceId)`.
  - `RaceManager.broadcastRace(ServerPlayer)`, `RaceManager.sendAllRacesTo(ServerPlayer)`.
  - `ClientRaceCache.update(...)`, `tick()`, `race()`, `ringActive()`, `abilityReady()`, `cooldownTicks()`, `bearFormTicks()`.
  - `RaceSelectionScreen`, `ClientRaceScreenOpener.open()`, `RaceHudOverlay`.

- [ ] **Step 1: Write the failing tests**

`PacketCodecTest.java`:
```java
package com.fizik.ardalegacy.network;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PacketCodecTest {
    @Test void raceSyncRoundTrip() {
        FriendlyByteBuf buf = Unpooled.buffer();
        S2CRaceSync msg = new S2CRaceSync("elf", true, true, 500, 0, 1000);
        S2CRaceSync.encode(msg, buf);
        S2CRaceSync decoded = S2CRaceSync.decode(buf);
        assertEquals("elf", decoded.raceId());
        assertTrue(decoded.chosen());
        assertTrue(decoded.ringActive());
        assertEquals(500, decoded.readyAt());
        assertEquals(0, decoded.bearFormUntil());
        assertEquals(1000, decoded.serverGameTime());
    }

    @Test void raceSyncNullRaceRoundTrip() {
        FriendlyByteBuf buf = Unpooled.buffer();
        S2CRaceSync.encode(new S2CRaceSync(null, false, false, 0, 0, 0), buf);
        assertNull(S2CRaceSync.decode(buf).raceId());
    }

    @Test void chooseRaceRoundTrip() {
        FriendlyByteBuf buf = Unpooled.buffer();
        C2SChooseRace.encode(new C2SChooseRace("maia"), buf);
        assertEquals("maia", C2SChooseRace.decode(buf).raceId());
    }

    @Test void playerRaceSyncRoundTrip() {
        java.util.UUID id = java.util.UUID.randomUUID();
        FriendlyByteBuf buf = Unpooled.buffer();
        S2CPlayerRaceSync.encode(new S2CPlayerRaceSync(id, "troll", 300, 100), buf);
        S2CPlayerRaceSync decoded = S2CPlayerRaceSync.decode(buf);
        assertEquals(id, decoded.playerId());
        assertEquals("troll", decoded.raceId());
        assertEquals(300, decoded.bearFormUntil());
        assertEquals(100, decoded.serverGameTime());
    }
}
```

`ClientRaceCacheTest.java`:
```java
package com.fizik.ardalegacy.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClientRaceCacheTest {
    @Test void cooldownIsClampedAndTicksDown() {
        ClientRaceCache.update("elf", true, false, 200, 0, 100);
        assertEquals(100, ClientRaceCache.cooldownTicks());
        assertFalse(ClientRaceCache.abilityReady());
        ClientRaceCache.tick();
        assertEquals(99, ClientRaceCache.cooldownTicks());
        ClientRaceCache.update("elf", true, false, 50, 0, 100);
        assertEquals(0, ClientRaceCache.cooldownTicks());
        assertTrue(ClientRaceCache.abilityReady());
    }

    @Test void unknownRaceIsNull() {
        ClientRaceCache.update("saruman", false, false, 0, 0, 0);
        assertNull(ClientRaceCache.race());
    }
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `./gradlew test --tests '*PacketCodecTest' --tests '*ClientRaceCacheTest'`
Expected: FAIL.

- [ ] **Step 3: Implement network and client state**

`ArdaNetwork`:
- `SimpleChannel` from `NetworkRegistry.newSimpleChannel(new ResourceLocation(MOD_ID, "main"), () -> "1", "1"::equals, "1"::equals)`.
- `register()` registers 4 messages with incrementing ids.
- `S2COpenRaceScreen` empty; handler: `context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientRaceScreenOpener::open)); context.setPacketHandled(true);`
- `S2CRaceSync` fields as above; encode nullable race with `writeBoolean`/`writeUtf(..., 64)`; write longs; handler updates `ClientRaceCache` **and the local player's `RaceData` capability** (race/chosen/ringActive; `bearFormUntil` converted to client game time: `localLevel.getGameTime() + Math.max(0, bearFormUntil - serverGameTime)`) so `EntityEvent.Size`/render see the self race.
- `S2CPlayerRaceSync` fields `(UUID playerId, String raceId, long bearFormUntil, long serverGameTime)`; encode UUID via `writeUUID`, nullable race via boolean+UTF, longs. Client handler:
  ```java
  Level level = Minecraft.getInstance().level;
  if (level == null) return;
  Player remote = level.getPlayerByUUID(playerId);
  if (remote == null) return;
  RaceData data = RaceCapability.get(remote);
  if (data == null) return;
  data.setRace(Race.byId(raceId));
  data.setChosen(raceId != null);
  long remaining = Math.max(0, bearFormUntil - serverGameTime);
  data.setBearFormUntil(remote.level().getGameTime() + remaining);
  ```
  This makes Troll/Bear form size and render correct on every client.
- `C2SChooseRace` encode `writeUtf(raceId, 64)`; handler `RaceManager.chooseRace(context.getSender(), raceId)`.

`ClientRaceCache`: static volatile fields; `update` sets `cooldownTicks = (int) Math.max(0, readyAt - serverGameTime)`, `bearFormTicks` similarly; `tick()` decrements both; `abilityReady()` returns `cooldownTicks == 0`.

`ClientRaceScreenOpener.open()`: `Minecraft.getInstance().setScreen(new RaceSelectionScreen())`.

`RaceSelectionScreen`:
- 12 races, two pages of 6; page buttons; confirm/later.
- On confirm: `ArdaNetwork.sendToServer(new C2SChooseRace(selected.id()))`; close.
- `render` draws title, page, selected race name/description.
- `isPauseScreen()` returns true.

`RaceHudOverlay`:
- `render(ForgeGui, GuiGraphics, float, int, int)`.
- Return if `!ArdaConfig.hudEnabled()` or `ClientRaceCache.race() == null`.
- Draw a 120×32 panel at `ArdaConfig.hudX()`, `height - 40 + ArdaConfig.hudY()`; apply `ArdaConfig.hudScale()` via `guiGraphics.pose().pushPose()/scale()/popPose()`; race name; `R` label; cooldown bar (width 60, fill by `1 - cooldownTicks/denominator` — use remaining ticks capped at ability cooldown from `RaceDefinitions.get(race).activeAbility().cooldownTicks()`); ring status text/icon only if `ArdaConfig.showRingStatus()`.
- `ArdaClient` registers overlay `registerAbove(VanillaGuiOverlay.HOTBAR.id(), "race_hud", new RaceHudOverlay())` and ticks `ClientRaceCache.tick()` on `ClientTickEvent` phase END.

Modify `RaceManager`:
- `sync(ServerPlayer)` sends `S2CRaceSync` with values + `player.serverLevel().getGameTime()`.
- `openScreen(ServerPlayer)` sends `S2COpenRaceScreen`.
- `broadcastRace(ServerPlayer)` sends `S2CPlayerRaceSync` to all players (including self) via `ArdaNetwork.sendToAll`.
- `sendAllRacesTo(ServerPlayer newcomer)` loops `server.getPlayerList().getPlayers()` and sends each `S2CPlayerRaceSync` to the newcomer, so the newcomer sees existing Troll/Bear players.
- `onLogin`: `sync(player)`, `broadcastRace(player)`, `sendAllRacesTo(player)`; schedule first-join screen: static `Map<UUID, Integer> OPEN_DELAY`; if `!data.isChosen()`, put 4; in `tick`, decrement and send `openScreen` at 0.
- `setRace`/`resetRace` call `sync` + `broadcastRace`.
- `ArdaLegacy` constructor: create `modBus` and `ArdaNetwork.register();` (network registration happens on both dists; no client classes loaded on server).

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew test --tests '*PacketCodecTest' --tests '*ClientRaceCacheTest'`
Expected: PASS.

- [ ] **Step 5: Build and commit**

Run: `./gradlew build --no-daemon`
Expected: `BUILD SUCCESSFUL`.
```bash
git add src/main/java/com/fizik/ardalegacy/network src/main/java/com/fizik/ardalegacy/client src/main/java/com/fizik/ardalegacy/race/RaceManager.java src/main/java/com/fizik/ardalegacy/ArdaLegacy.java src/test/java/com/fizik/ardalegacy/network src/test/java/com/fizik/ardalegacy/client
git commit -m "feat: add race sync, selection screen, and HUD"
```

---

## Task 7A: Ability infrastructure + six abilities

**Files:**
- Create: `race/RaceAbilities.java`, `race/RaceAbilityEvents.java`, `race/TimedAttributes.java`, `dominion/Targeting.java`
- Create: `network/C2SUseRaceAbility.java`, `client/KeyBindings.java`
- Modify: `network/ArdaNetwork.java` (register packet), `client/ArdaClient.java` (keybind + client tick), `race/RaceData.java` (add `lifestealUntil`, `fallImmuneUntil` if not already), `RaceManager.tick` (call `TimedAttributes.tick`)
- Test: `src/test/java/com/fizik/ardalegacy/race/RaceAbilityTest.java`

**Interfaces:**
- Consumes: `RaceData`, `RaceDefinitions`, `RaceAbility`, `RaceCapability`, `Targeting`.
- Produces:
  - `RaceAbilities.use(ServerPlayer)` returns boolean; `RaceAbilities.canUse(RaceData, long)` pure.
  - `TimedAttributes.apply(ServerPlayer, Attribute, String, double, AttributeModifier.Operation, int)`, `tick(ServerPlayer)`.
  - `Targeting.isAlly(Player, LivingEntity)`, `isEnemy(Player, LivingEntity)`, `teamsAllied(String, String, boolean)`.
  - `C2SUseRaceAbility`, `KeyBindings.RACE_ABILITY`.

- [ ] **Step 1: Write the failing test**

`RaceAbilityTest.java`:
```java
package com.fizik.ardalegacy.race;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RaceAbilityTest {
    @Test void canUseRequiresRaceAndReadyTime() {
        RaceData data = new RaceData();
        assertFalse(RaceAbilities.canUse(data, 100));
        data.setRace(Race.ELF);
        data.setRaceAbilityReadyAt(200);
        assertFalse(RaceAbilities.canUse(data, 199));
        assertTrue(RaceAbilities.canUse(data, 200));
    }

    @Test void teamAllyRule() {
        assertTrue(Targeting.teamsAllied(null, null, true));
        assertFalse(Targeting.teamsAllied(null, null, false));
        assertTrue(Targeting.teamsAllied("red", "red", false));
        assertFalse(Targeting.teamsAllied("red", "blue", true));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests '*RaceAbilityTest'`
Expected: FAIL.

- [ ] **Step 3: Implement actives, targeting, timed attributes, keybind**

`RaceAbilities.use`:
```java
if (!ArdaConfig.enableRaces()) return false;
ServerLevel level = player.serverLevel();
long now = level.getGameTime();
RaceData data = RaceCapability.get(player);
if (data == null || !canUse(data, now)) return false;
RaceAbility ability = RaceDefinitions.get(data.getRace()).activeAbility();
boolean applied = switch (ability) {
    case AINURS_PRESENCE -> ainursPresence(player);
    case LAST_STAND -> lastStand(player);
    case ELVEN_GRACE -> elvenGrace(player);
    case STONEFORM -> stoneform(player);
    case SECOND_BREAKFAST -> secondBreakfast(player);
    case BLOODLUST -> bloodlust(player);
    case BERSERK, CAVE_STALKER, SCUTTLE, BEAR_FORM, TWILIGHT_GRACE, STONEHIDE -> false; // Task 7B
};
if (!applied) return false;
data.setRaceAbilityReadyAt(now + ability.cooldownTicks());
RaceManager.sync(player);
return true;
```
Each ability applies the effects from spec §6.1 with duration 160–300 ticks, particles/sound, and returns true. Use `player.addEffect(new MobEffectInstance(effect, duration, amplifier, false, true))`.

- `AINURS_PRESENCE`: radius 8; allies `Targeting.isAlly` get Regeneration I + Strength I 200 ticks; enemies get Weakness I 200; particles `END_ROD`; sound `BEACON_ACTIVATE`.
- `LAST_STAND`: if `player.getHealth() < player.getMaxHealth() * 0.5f` → Strength II + Resistance II 200 ticks, else I; sound `SHIELD_BLOCK`.
- `ELVEN_GRACE`: Speed II + Jump Boost II + Slow Falling 200 ticks.
- `STONEFORM`: Resistance II + Haste II 200 ticks; `TimedAttributes.apply` knockback resistance +0.5 for 200 ticks.
- `SECOND_BREAKFAST`: Regeneration II + Saturation 120 ticks; sound `PLAYER_BURP`.
- `BLOODLUST`: Strength I + Speed I 160 ticks; set `lifestealUntil = now + 160`.

`TimedAttributes`:
- `record Entry(UUID id, Attribute attribute, long until)`.
- `Map<UUID, List<Entry>>` keyed by player UUID.
- `apply`: if old modifier with same UUID exists, remove; add transient modifier; store expiry.
- `tick`: remove expired modifiers; called from `RaceManager.tick` every 10 ticks.

`Targeting`:
```java
public static boolean teamsAllied(@Nullable String a, @Nullable String b, boolean buffAllPlayers) {
    if (a == null && b == null) return buffAllPlayers;
    return a != null && a.equals(b);
}
public static boolean isAlly(Player source, LivingEntity target) {
    if (target == source) return true;
    if (target instanceof Player other) return teamsAllied(
        source.getTeam() == null ? null : source.getTeam().getName(),
        other.getTeam() == null ? null : other.getTeam().getName(),
        ArdaConfig.buffAllPlayers());
    if (target instanceof TamableAnimal pet) return pet.getOwner() == source;
    return false; // servants added in Task 10
}
public static boolean isEnemy(Player source, LivingEntity target) {
    if (isAlly(source, target)) return false;
    if (target instanceof Player) return ArdaConfig.pvpAbilities();
    return target instanceof Enemy;
}
```
- `nearbyEnemies`/`nearbyAllies` helpers scan `level.getEntitiesOfClass(LivingEntity.class, source.getBoundingBox().inflate(radius))` and filter.

`RaceAbilityEvents`:
- `LivingHurtEvent`: if `event.getSource().getEntity() instanceof ServerPlayer p` and target != p:
  - lifesteal: data.lifestealUntil > now -> heal `event.getAmount() * 0.2f`.
  - bear form: data.bearFormUntil > now -> `target.knockback(0.8, p.getX() - target.getX(), p.getZ() - target.getZ())` (guard target non-null).
- `LivingFallEvent`: if entity is ServerPlayer:
  - `fallImmuneUntil > now` -> `event.setDamageMultiplier(0)`;
  - race `HOBBIT` -> `event.setDamageMultiplier(event.getDamageMultiplier() * (float) RaceDefinitions.get(Race.HOBBIT).fallDamageMultiplier())` (0.5).

`KeyBindings`:
```java
public static final KeyMapping RACE_ABILITY = new KeyMapping(
    "key.ardalegacy.race_ability", KeyConflictContext.IN_GAME,
    InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.ardalegacy");
```
- `ArdaClient` registers it in `RegisterKeyMappingsEvent` (MOD bus nested class) and on client tick `while (KeyBindings.RACE_ABILITY.consumeClick()) ArdaNetwork.sendToServer(new C2SUseRaceAbility());`.
- `C2SUseRaceAbility` empty record; handler calls `RaceAbilities.use(context.getSender())`.

Run `./gradlew test --tests '*RaceAbilityTest'`; expected PASS.
Build and commit:
```bash
git add src/main/java/com/fizik/ardalegacy/race/RaceAbilities.java src/main/java/com/fizik/ardalegacy/race/RaceAbilityEvents.java src/main/java/com/fizik/ardalegacy/race/TimedAttributes.java src/main/java/com/fizik/ardalegacy/dominion/Targeting.java src/main/java/com/fizik/ardalegacy/network/C2SUseRaceAbility.java src/main/java/com/fizik/ardalegacy/network/ArdaNetwork.java src/main/java/com/fizik/ardalegacy/client/KeyBindings.java src/main/java/com/fizik/ardalegacy/client/ArdaClient.java src/main/java/com/fizik/ardalegacy/race/RaceData.java src/main/java/com/fizik/ardalegacy/race/RaceManager.java src/test/java/com/fizik/ardalegacy/race/RaceAbilityTest.java
git commit -m "feat: add race ability infrastructure and first six abilities"
```

---

## Task 7B: Remaining six race abilities

**Files:**
- Modify: `race/RaceAbilities.java`
- Test: `src/test/java/com/fizik/ardalegacy/race/RaceAbilityTest.java` (build + integration; no new pure test required)

**Interfaces:**
- Consumes: everything from Task 7A.
- Produces: full implementation of all 12 `RaceAbility` values.

- [ ] **Step 1: Implement the six stubbed abilities**

Replace the `case BERSERK, CAVE_STALKER, SCUTTLE, BEAR_FORM, TWILIGHT_GRACE, STONEHIDE -> false;` line with calls to `berserk`, `caveStalker`, `scuttle`, `bearForm`, `twilightGrace`, `stonehide` and implement them:

- `BERSERK`: Strength II + Resistance I 200 ticks; `TimedAttributes.apply` knockback resistance +0.5 for 200 ticks.
- `CAVE_STALKER`: Night Vision + Speed II + Haste I 200 ticks.
- `SCUTTLE`: Speed III + Jump Boost III 120 ticks; set `fallImmuneUntil = now + 160`.
- `BEAR_FORM`: Strength II + Resistance II + Slowness I for `ArdaConfig.beorningBearFormSeconds() * 20` ticks; set `bearFormUntil` to the same end time; call `RaceManager.broadcastRace(player)` so other clients see the size change; brown `LARGE_SMOKE` particles; sound `POLAR_BEAR_GROWL`.
- `TWILIGHT_GRACE`: Regeneration I + Speed I + Resistance I 200 ticks.
- `STONEHIDE`: Resistance III + Slowness I 160 ticks.

- [ ] **Step 2: Run tests and build**

Run: `./gradlew test --tests '*RaceAbilityTest' && ./gradlew build --no-daemon`
Expected: PASS + `BUILD SUCCESSFUL`.

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/fizik/ardalegacy/race/RaceAbilities.java
git commit -m "feat: complete remaining six race abilities"
```

---

## Task 8: Commands

**Files:**
- Create: `command/ArdaCommands.java`
- Test: integration via `runServer` / headless (no JUnit).

**Interfaces:**
- Consumes: `RaceManager`, `Race`, `RaceCapability`, `ArdaConfig`.
- Produces: `/race`, `/race choose <race>`, `/race set <targets> <race>`, `/race reset <targets>`, `/race info [target]`, `/arda info`.

- [ ] **Step 1: Implement the command tree**

Use `@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)` and `@SubscribeEvent RegisterCommandsEvent`.
- `race` literal:
  - no args: if source entity is `ServerPlayer`, `RaceManager.openScreen(player)`; else `sendFailure(Component.translatable("command.ardalegacy.player_only"))`.
  - `choose <race>`: `StringArgumentType.word()` with suggestions from `Race.values()`; player only; `RaceManager.chooseRace`; on false `sendFailure(Component.translatable("command.ardalegacy.race.cooldown"))`.
  - `set <targets> <race>`: `EntityArgument.players()`, word; `.requires(src -> src.hasPermission(2))`; loop targets `RaceManager.setRace(target, Race.byId(id), true)`.
  - `reset <targets>`: op 2; `RaceManager.resetRace`.
  - `info [target]`: optional `EntityArgument.player()`; print race id, chosen, ring mode.
- `arda info`: print player race, ring active, ability remaining ticks (compute `readyAt - gameTime`).
- `/arda release` is added in Task 10.

- [ ] **Step 2: Build**

Run: `./gradlew build --no-daemon`
Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 3: Verify commands on a dev server**

Run:
```bash
cd /home/fizik/arda-legacy
./gradlew runServer --no-daemon
```
In the server console, accept EULA if prompted, then run:
```text
race info
arda info
```
Expected: commands execute without `Unknown command`; console gets "player only" or info (no player). Stop the server.

- [ ] **Step 4: Commit**

```bash
git add src/main/java/com/fizik/ardalegacy/command/ArdaCommands.java
git commit -m "feat: add race and admin commands"
```

---

## Task 9: One Ring item + hearing

**Files:**
- Create: `item/ArdaItems.java`, `item/OneRingItem.java`, `item/RaceCodexItem.java`, `race/RingManager.java`, `race/HearingManager.java`
- Modify: `ArdaLegacy.java` (register items), `RaceManager.java` (ring tick + deactivate on race change)
- Test: `src/test/java/com/fizik/ardalegacy/race/RingManagerTest.java`

**Interfaces:**
- Consumes: `ArdaConfig`, `RaceData`, `RaceDefinitions`, `Targeting`, `ArdaNetwork`.
- Produces:
  - `ArdaItems.ONE_RING` (`RegistryObject<Item>`), `ArdaItems.RACE_CODEX`, `ArdaItems.register(IEventBus)`.
  - `OneRingItem extends Item`, `RaceCodexItem extends Item`.
  - `RingManager.toggle(ServerPlayer)`, `activate`, `deactivate`, `tick(ServerPlayer)`, `isRingInInventory(ServerPlayer)`, `modeFor(Race)`.
  - `HearingManager.tick(ServerPlayer)`.

- [ ] **Step 1: Write the failing test**

`RingManagerTest.java`:
```java
package com.fizik.ardalegacy.race;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RingManagerTest {
    @Test void ringModesFollowRace() {
        assertEquals(RingMode.MAIA_POWER, RingManager.modeFor(Race.MAIA));
        assertEquals(RingMode.STEALTH, RingManager.modeFor(Race.HUMAN));
        assertEquals(RingMode.STEALTH, RingManager.modeFor(Race.TROLL));
    }

    @Test void noRaceMeansNoRingMode() {
        assertNull(RingManager.modeFor(null));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests '*RingManagerTest'`
Expected: FAIL.

- [ ] **Step 3: Implement items and ring logic**

`ArdaItems`:
```java
public static final DeferredRegister<Item> ITEMS =
    DeferredRegister.create(ForgeRegistries.ITEMS, ArdaLegacy.MOD_ID);
public static final DeferredRegister<CreativeModeTab> TABS =
    DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArdaLegacy.MOD_ID);
public static final RegistryObject<Item> ONE_RING = ITEMS.register("one_ring",
    () -> new OneRingItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
public static final RegistryObject<Item> RACE_CODEX = ITEMS.register("race_codex",
    () -> new RaceCodexItem(new Item.Properties().stacksTo(1)));
public static void register(IEventBus modBus) { ITEMS.register(modBus); TABS.register(modBus); }
```
Creative tab `"ardalegacy"`, title `itemGroup.ardalegacy`, icon `ONE_RING`, display items both.

`OneRingItem.use`:
```java
InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    if (!level.isClientSide && player instanceof ServerPlayer sp)
        RingManager.toggle(sp);
    return InteractionResultHolder.success(player.getItemInHand(hand));
}
```
`interactLivingEntity` domination is added in Task 10.

`RaceCodexItem.use`: server -> `ArdaNetwork.sendToPlayer(sp, new S2COpenRaceScreen())`; return success.

`RingManager`:
- `modeFor(Race race)`: null -> null; MAIA -> MAIA_POWER; else STEALTH.
- `toggle`: `ArdaConfig.enableRaces()`; race != null; ring in inventory; `player.getCooldowns().isOnCooldown(ArdaItems.ONE_RING.get())` -> false; flip `ringActive`; add item cooldown 20 ticks; activate/deactivate; sync; message; return true.
- `activate`:
  - MAIA: effects Strength III, Resistance II, Regeneration I, Fire Resistance, Speed II for 60 ticks (refresh in tick); add transient attack modifier `+6 * ringPowerMultiplier` with UUID `RING_ATTACK`; set `ringMode="maia_power"`.
  - else: Invisibility I + Speed II 60 ticks; set `ringMode="stealth"`.
  - data.setRingActive(true); data.setRingMode(mode.id()).
- `deactivate`: remove ring effects (Invisibility, Speed, Strength, Resistance, Regeneration, Fire Resistance), remove attack modifier; data.setRingActive(false); Task 10 releases servants.
- `tick`: if active and (race null or ring not in inventory) -> deactivate; if race mode changed -> deactivate + activate; refresh effects every 20 ticks; if MAIA fear aura: enemies within 8 get Weakness I 60 ticks; else `HearingManager.tick(player)`.
- `isRingInInventory`: loop `player.getInventory().items` and `offhand`; check `stack.is(ArdaItems.ONE_RING.get())`.
- `RaceManager.tick` every 20 ticks calls `RingManager.tick`; `setRace` if ringActive -> `RingManager.deactivate` (Task 9 modification).

`HearingManager`:
- only if `ringActive` and race != MAIA.
- radius `ArdaConfig.hearingRadius()`; list LivingEntity excluding self; exclude players unless `hearingIncludePlayers`; sort by distance; limit 12; apply Glowing 60 ticks (ambient true, particles false); play `SoundEvents.AMETHYST_BLOCK_CHIME` at entity position, volume 0.35, pitch 1.4; per-entity sound cooldown map `Map<UUID, Long>` with 40-tick interval.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests '*RingManagerTest'`
Expected: PASS.

- [ ] **Step 5: Build and commit**

Run: `./gradlew build --no-daemon`
```bash
git add src/main/java/com/fizik/ardalegacy/item src/main/java/com/fizik/ardalegacy/race/RingManager.java src/main/java/com/fizik/ardalegacy/race/HearingManager.java src/main/java/com/fizik/ardalegacy/ArdaLegacy.java src/main/java/com/fizik/ardalegacy/race/RaceManager.java src/test/java/com/fizik/ardalegacy/race/RingManagerTest.java
git commit -m "feat: add One Ring and enhanced hearing"
```

---

## Task 10: Domination

**Files:**
- Create: `dominion/DominionData.java`, `dominion/DominionManager.java`, `dominion/DominionEvents.java`
- Modify: `dominion/Targeting.java` (servants are allies), `item/OneRingItem.java` (shift+right-click dominates), `command/ArdaCommands.java` (`/arda release`), `RaceManager.resetRace` (release all)
- Test: `src/test/java/com/fizik/ardalegacy/dominion/DominionDataTest.java`, `src/test/java/com/fizik/ardalegacy/dominion/TargetingTest.java`

**Interfaces:**
- Consumes: `RaceData`, `RaceCapability`, `Targeting`, `ArdaConfig`, `RingManager`.
- Produces:
  - `DominionData extends SavedData` with `record Entry(UUID owner, ResourceLocation dimension, long expiresAt, String teamName)`, `add`, `remove`, `get`, `entries`, `save/load`, static `get(MinecraftServer)`.
  - `DominionManager.dominate(ServerPlayer, Mob)`, `release(ServerLevel, UUID)`, `releaseAll(ServerPlayer)`, `tick(MinecraftServer)`, `isServantOf(LivingEntity, UUID)`, `ownerOf(LivingEntity)`, `teamName(UUID)`, `isBoss(EntityType<?>)`.
  - `DominionEvents` subscribers.

- [ ] **Step 1: Write the failing tests**

`DominionDataTest.java`:
```java
package com.fizik.ardalegacy.dominion;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class DominionDataTest {
    @Test void nbtRoundTrip() {
        UUID entity = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        DominionData data = new DominionData();
        data.add(entity, new DominionData.Entry(owner, new ResourceLocation("minecraft", "overworld"), 1234, "arda12345678"));
        CompoundTag tag = data.save(new CompoundTag());
        DominionData copy = DominionData.load(tag);
        assertEquals(owner, copy.get(entity).owner());
        assertEquals(1234, copy.get(entity).expiresAt());
        assertEquals("arda12345678", copy.get(entity).teamName());
    }

    @Test void teamNameIsStableAndShort() {
        UUID owner = UUID.randomUUID();
        String a = DominionManager.teamName(owner);
        String b = DominionManager.teamName(owner);
        assertEquals(a, b);
        assertTrue(a.startsWith("arda"));
        assertTrue(a.length() <= 16);
    }

    @Test void bossIds() {
        assertTrue(DominionManager.isBossId(new ResourceLocation("minecraft", "ender_dragon")));
        assertTrue(DominionManager.isBossId(new ResourceLocation("minecraft", "wither")));
        assertFalse(DominionManager.isBossId(new ResourceLocation("minecraft", "zombie")));
    }
}
```

`TargetingTest.java`:
```java
package com.fizik.ardalegacy.dominion;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TargetingTest {
    @Test void teamAllianceMatrix() {
        assertTrue(Targeting.teamsAllied(null, null, true));
        assertFalse(Targeting.teamsAllied(null, null, false));
        assertTrue(Targeting.teamsAllied("red", "red", false));
        assertFalse(Targeting.teamsAllied("red", "blue", true));
    }
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `./gradlew test --tests '*DominionDataTest' --tests '*TargetingTest'`
Expected: FAIL.

- [ ] **Step 3: Implement domination**

`DominionData`:
- `Map<UUID, Entry> entries`.
- `save(CompoundTag)` writes a list `Servants` of compounds with `Entity`, `Owner`, `Dimension`, `ExpiresAt`, `TeamName`; `load(CompoundTag)` static.
- `get(MinecraftServer)` via `server.overworld().getDataStorage().computeIfAbsent(DominionData::load, DominionData::new, "ardalegacy_dominion")`.

`DominionManager`:
- `isBossId(ResourceLocation id)` returns true for `minecraft:ender_dragon`, `minecraft:wither`, `minecraft:warden`, `minecraft:elder_guardian`.
- `isBoss(EntityType<?> type)` uses `EntityType.getKey(type)` -> `isBossId`.
- `teamName(UUID owner)`: `"arda" + owner.toString().replace("-", "").substring(0, 8)` (12 chars).
- `dominate(owner, mob)`:
  - server level; data = RaceCapability.get(owner); require race MAIA + ringActive.
  - reject dead/removed, boss, player-owned pet (`TamableAnimal` owner != null && != owner), existing servant of another owner, count >= `dominationMaxServants`.
  - create/get scoreboard team; `setAllowFriendlyFire(false)`, `setColor(ChatFormatting.DARK_RED)`; add `mob.getStringUUID()`.
  - `mob.setPersistenceRequired()`.
  - `DominionData data = DominionData.get(server); data.add(mob.getUUID(), new Entry(owner.getUUID(), level.dimension().location(), now + durationTicks, teamName)); data.setDirty();`
  - particles `PORTAL`/`SOUL`, sound `EVOKER_PREPARE_SUMMON`; action bar message.
- `release(level, entityId)`: get entry, entity by UUID (if loaded); remove from team; setTarget(null); navigation.stop(); remove data entry; particles/sound.
- `releaseAll(owner)`: iterate entries with owner UUID; release.
- `tick(server)`: every 10 ticks; for each entry:
  - owner = `server.getPlayerList().getPlayer(entry.owner())`; if null -> release; if expired -> release; if owner level dimension != entry.dimension -> release;
  - `ServerLevel level = server.getLevel(ResourceKey.create(Registries.DIMENSION, entry.dimension()))`; if null -> release;
  - `Entity entity = level.getEntity(uuid)`; if null skip;
  - if not `Mob`, release; if `mob.isNoAi()` release;
  - if player-owned pet -> release;
  - if distance to owner > 24 -> teleport near owner (`mob.moveTo(owner.getX()+..., owner.getY(), owner.getZ()+..., ...)`);
  - target: owner.getLastHurtByMob(), owner.getLastHurtMob(); else nearest `Monster` within 16 of owner, not ally, not servant; set target; if none, navigate to owner every 40 ticks.
- `isServantOf(entity, owner)`: data entry owner matches; server from entity.
- `ownerOf(entity)`: optional owner UUID.

Extend `Targeting.isAlly`: if `DominionManager.isServantOf(target, source.getUUID())` true. For `isEnemy`, servants of other players are enemies (unless PvP off? Servants are mobs, so they are `Mob`; if they are `Monster`, they are enemies; if `Animal`, not. Fine).

`DominionEvents`:
- `LivingHurtEvent`: cancel damage if attacker is a servant of target's owner or target is a servant of attacker's owner or both are servants of the same owner; check `source.getEntity()`. (Use `DominionManager.ownerOf`.)
- `LivingChangeTargetEvent`: if entity is servant and new target is owner/ally -> `setNewTarget(null)`.
- `LivingDeathEvent`: if entity is player -> `RingManager.deactivate(player)` + releaseAll; if entity is servant -> release.
- `PlayerLoggedOutEvent`, `PlayerChangedDimensionEvent` -> releaseAll.
- `EntityJoinLevelEvent`: if entry exists -> set persistence, add team.
- `ServerTickEvent` phase END: `if (server.getTickCount() % 10 == 0) DominionManager.tick(server);`

`OneRingItem.interactLivingEntity`: if `player.isShiftKeyDown()` and target `Mob` and Maia + ringActive -> `DominionManager.dominate(sp, mob)`; return success; else pass.

`ArdaCommands`: add `/arda release` -> `DominionManager.releaseAll(player)`.
`RaceManager.resetRace`: if ring active -> deactivate; `DominionManager.releaseAll(player)`.

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew test --tests '*DominionDataTest' --tests '*TargetingTest'`
Expected: PASS.

- [ ] **Step 5: Build and commit**

Run: `./gradlew build --no-daemon`
```bash
git add src/main/java/com/fizik/ardalegacy/dominion src/main/java/com/fizik/ardalegacy/item/OneRingItem.java src/main/java/com/fizik/ardalegacy/command/ArdaCommands.java src/main/java/com/fizik/ardalegacy/race/RaceManager.java src/test/java/com/fizik/ardalegacy/dominion
git commit -m "feat: add One Ring domination and servant AI"
```

---

## Task 11: Troll/Bear size + sunlight weakness

**Files:**
- Create: `race/RaceSize.java`, `race/RaceSizeEvents.java`, `client/RaceRenderEvents.java`
- Modify: `RaceManager.tick` (troll sunlight)
- Test: `src/test/java/com/fizik/ardalegacy/race/RaceSizeTest.java`

**Interfaces:**
- Consumes: `Race`, `RaceData`, `RaceCapability`, `ArdaConfig`.
- Produces:
  - `RaceSize.scaleFor(Race race, boolean bearForm)` — pure.
  - `RaceSizeEvents` for `EntityEvent.Size`.
  - `RaceRenderEvents` for `RenderPlayerEvent.Pre`.

- [ ] **Step 1: Write the failing test**

`RaceSizeTest.java`:
```java
package com.fizik.ardalegacy.race;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RaceSizeTest {
    @Test void trollScale() {
        assertEquals(1.25f, RaceSize.scaleFor(Race.TROLL, false), 0.001f);
    }

    @Test void bearScale() {
        assertEquals(1.15f, RaceSize.scaleFor(Race.BEORNING, true), 0.001f);
    }

    @Test void normalScale() {
        assertEquals(1.0f, RaceSize.scaleFor(Race.ELF, false), 0.001f);
        assertEquals(1.0f, RaceSize.scaleFor(Race.BEORNING, false), 0.001f);
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests '*RaceSizeTest'`
Expected: FAIL.

- [ ] **Step 3: Implement size events**

`RaceSize.scaleFor`: Troll 1.25, Bear 1.15 (if bearForm and race == BEORNING), else 1.0.

`RaceSizeEvents`:
```java
@SubscribeEvent
public static void onSize(EntityEvent.Size event) {
    if (!(event.getEntity() instanceof Player player)) return;
    RaceData data = RaceCapability.get(player);
    if (data == null || data.getRace() == null) return;
    boolean bear = data.getRace() == Race.BEORNING && data.getBearFormUntil() > player.level().getGameTime();
    float scale = RaceSize.scaleFor(data.getRace(), bear);
    if (data.getRace() == Race.TROLL)
        scale *= (float) (ArdaConfig.trollSizeScale() / 1.25);
    if (scale == 1.0f) return;
    event.setNewSize(event.getNewSize().scale(scale));
    event.setNewEyeHeight(event.getNewEyeHeight() * scale);
}
```

`RaceRenderEvents` (client):
```java
@SubscribeEvent
public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
    if (!(event.getEntity() instanceof Player player)) return;
    RaceData data = RaceCapability.get(player);
    if (data == null || data.getRace() == null) return;
    boolean bear = data.getRace() == Race.BEORNING && data.getBearFormUntil() > player.level().getGameTime();
    float scale = RaceSize.scaleFor(data.getRace(), bear);
    if (scale != 1.0f) event.getPoseStack().scale(scale, scale, scale);
}
```

`RaceManager.tick` add:
```java
if (data.getRace() == Race.TROLL && ArdaConfig.trollSunlightWeakness()
    && player.level().isDay() && player.level().canSeeSky(player.blockPosition())) {
    player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests '*RaceSizeTest'`
Expected: PASS.

- [ ] **Step 5: Build and commit**

Run: `./gradlew build --no-daemon`
```bash
git add src/main/java/com/fizik/ardalegacy/race/RaceSize.java src/main/java/com/fizik/ardalegacy/race/RaceSizeEvents.java src/main/java/com/fizik/ardalegacy/client/RaceRenderEvents.java src/main/java/com/fizik/ardalegacy/race/RaceManager.java src/test/java/com/fizik/ardalegacy/race/RaceSizeTest.java
git commit -m "feat: add Troll and Bear Form size handling"
```

---

## Task 12: Textures, models, language

**Files:**
- Create: `tools/generate_textures.py`
- Create: `assets/ardalegacy/textures/item/one_ring.png`, `race_codex.png`
- Create: `assets/ardalegacy/textures/gui/races/<race>.png` for all 12 races
- Create: `assets/ardalegacy/models/item/one_ring.json`, `race_codex.json`
- Create: `assets/ardalegacy/lang/en_us.json`, `ru_ru.json`
- Modify: `RaceHudOverlay` (draw race icon if available)
- Test: `src/test/java/com/fizik/ardalegacy/lang/LangKeysTest.java`, `src/test/java/com/fizik/ardalegacy/lang/TextureTest.java`

**Interfaces:**
- Produces: все ключи локализации и текстуры, на которые ссылаются предыдущие таски.

- [ ] **Step 1: Write the failing tests**

`LangKeysTest.java`:
```java
package com.fizik.ardalegacy.lang;

import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.race.RaceAbility;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class LangKeysTest {
    private Set<String> keys(String lang) throws Exception {
        var stream = getClass().getResourceAsStream("/assets/ardalegacy/lang/" + lang + ".json");
        assertNotNull(stream, lang);
        JsonObject json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        return new HashSet<>(json.keySet());
    }

    @Test void enAndRuHaveSameKeys() throws Exception {
        assertEquals(keys("en_us"), keys("ru_ru"));
    }

    @Test void requiredKeysExist() throws Exception {
        Set<String> en = keys("en_us");
        for (Race race : Race.values()) {
            assertTrue(en.contains(race.translationKey()), race.translationKey());
            assertTrue(en.contains(race.descriptionKey()), race.descriptionKey());
        }
        for (RaceAbility ability : RaceAbility.values())
            assertTrue(en.contains(ability.translationKey()), ability.translationKey());
        assertTrue(en.contains("item.ardalegacy.one_ring"));
        assertTrue(en.contains("item.ardalegacy.race_codex"));
        assertTrue(en.contains("itemGroup.ardalegacy"));
        assertTrue(en.contains("key.ardalegacy.race_ability"));
        assertTrue(en.contains("key.categories.ardalegacy"));
        assertTrue(en.contains("screen.ardalegacy.race.title"));
        assertTrue(en.contains("hud.ardalegacy.race"));
    }
}
```

`TextureTest.java`:
```java
package com.fizik.ardalegacy.lang;

import com.fizik.ardalegacy.race.Race;
import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import static org.junit.jupiter.api.Assertions.*;

class TextureTest {
    private BufferedImage image(String path) throws Exception {
        var stream = getClass().getResourceAsStream(path);
        assertNotNull(stream, path);
        return ImageIO.read(stream);
    }

    @Test void itemTexturesAre16x16() throws Exception {
        for (String name : new String[]{"one_ring", "race_codex"}) {
            BufferedImage img = image("/assets/ardalegacy/textures/item/" + name + ".png");
            assertEquals(16, img.getWidth());
            assertEquals(16, img.getHeight());
        }
    }

    @Test void twelveRaceIconsAre16x16() throws Exception {
        for (Race race : Race.values()) {
            BufferedImage img = image("/assets/ardalegacy/textures/gui/races/" + race.id() + ".png");
            assertEquals(16, img.getWidth());
            assertEquals(16, img.getHeight());
        }
    }
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `./gradlew test --tests '*LangKeysTest' --tests '*TextureTest'`
Expected: FAIL (missing resources).

- [ ] **Step 3: Generate textures and write lang/models**

`tools/generate_textures.py`: use Pillow (`from PIL import Image, ImageDraw`); create 16×16 RGBA images with transparent background:
- `one_ring.png`: gold circle (ellipse outline), darker inner edge, small highlight.
- `race_codex.png`: brown book with gold clasp.
- 12 race icons: simple symbolic 16×16 (star for Maia, leaf for Elf, anvil for Dwarf, pipe for Hobbit, sword for Human/Orc/Uruk, etc.), distinct colors.
- Output to `src/main/resources/assets/ardalegacy/textures/{item,gui/races}/`.
- Run `python3 tools/generate_textures.py`; expected files.

Models:
```json
{"parent":"item/generated","textures":{"layer0":"ardalegacy:item/one_ring"}}
```
same for `race_codex`.

Lang:
- `en_us.json` and `ru_ru.json` with the keys from test.
- Race names/descriptions (use spec §6.1), ability names (spec §6.7.5 / RaceAbility), item names, HUD/screen/commands/messages.
- Ensure both files have identical key sets.

Modify `RaceHudOverlay`: if race != null, draw `ResourceLocation("ardalegacy", "textures/gui/races/" + race.id() + ".png")` at panel left via `guiGraphics.blit`; fallback is no icon if missing (but test ensures it exists).

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew test --tests '*LangKeysTest' --tests '*TextureTest'`
Expected: PASS.

- [ ] **Step 5: Build and commit**

Run: `./gradlew build --no-daemon`
```bash
git add tools src/main/resources src/main/java/com/fizik/ardalegacy/client/RaceHudOverlay.java src/test/java/com/fizik/ardalegacy/lang
git commit -m "feat: add textures, models, and RU/EN language files"
```

---

## Task 13: End-to-end verification in a clean instance

**Files:**
- Modify: any files needed for fixes
- Create: `README.md` (install/run instructions)
- Test: integration checklist

**Interfaces:**
- Consumes: the whole mod.
- Produces: verified jar and README.

- [ ] **Step 1: Build the release jar**

Run:
```bash
cd /home/fizik/arda-legacy
./gradlew build --no-daemon
```
Expected: `BUILD SUCCESSFUL`; `build/libs/ardalegacy-1.0.0.jar`.

- [ ] **Step 2: Prepare a clean test instance**

Do **not** modify the user's existing Prism instances. Use HeadlessMc MCP if available (`list_profiles`, `create_profile`, `launch_client`); otherwise create/copy a clean Prism instance named `arda-test` with Forge 1.20.1.
Add to its `mods/`:
- `build/libs/ardalegacy-1.0.0.jar`
- `/home/fizik/Загрузки/1.20.X-Legendary-Item-v23.12.29.jar`
- `curios-forge-5.14.1+1.20.1.jar` (optional; for later plan; can be omitted now)

- [ ] **Step 3: Run the integration checklist**

In a fresh world (creative, cheats on):
1. First join → race selection screen appears. Choose `human`; `/race info` shows `human`.
2. `/race set @s elf`, `/race set @s dwarf`, `/race set @s hobbit`, `/race set @s orc`, `/race set @s uruk`, `/race set @s goblin`, `/race set @s snaga`, `/race set @s beorning`, `/race set @s half_elf`, `/race set @s troll`, `/race set @s maia` — no errors; `/race info` matches.
3. For each race, press `R` and verify: cooldown starts, effect/particles appear, HUD bar drops; press again during cooldown → no effect.
4. `/give @s ardalegacy:one_ring`; `/give @s ardalegacy:race_codex`.
5. Human + ring: right-click; `/data get entity @s ActiveEffects` contains invisibility and speed; nearby zombie glows and pings.
6. `/race set @s maia`; ring active; `/data get entity @s ActiveEffects` contains strength/resistance/regeneration/fire resistance/speed.
7. `/summon minecraft:zombie`; Shift+right-click it → it follows you and attacks hostile mobs; `/arda info` shows 1 servant. Repeat to 5; 6th rejected. Wait for expiry or `/arda release`; servants released.
8. Logout/rejoin with servants → servants gone, no errors in server log.
9. Maia + ring active → `/race set @s human`; ring must deactivate (HUD shows off), Maia effects gone; right-click ring again → stealth mode (invisibility/speed).
10. `/race reset @s`; right-click ring → message, no effects; press R → message, no effect.
11. Hobbit: `/race set @s hobbit`; take a known fall (e.g., 5 blocks) and compare with `/race set @s human` — Hobbit takes about half damage.
12. Troll: `/race set @s troll`; verify hitbox/eye height and model scale (screenshot); daylight weakness appears. If a second client is available, verify the Troll looks big there too (broadcast sync).
13. Beorning: `/race set @s beorning`, press R; model slightly larger on both clients, buffs applied, ends after 15s.
14. `grep -i error logs/latest.log` in the test instance — no Arda Legacy errors.

- [ ] **Step 3B: Verify without optional mods**

Temporarily move Legendarium and Curios jars out of the test instance's `mods/`, launch the client, create/join a world, choose a race, use the ring. Expected: no ERROR, races and ring work (artifact features are plan 2; nothing should reference Legendarium yet). Move the jars back.

- [ ] **Step 4: Fix any failures and re-run the checklist**

For each failure: reproduce, read `latest.log`, fix, run `./gradlew build --no-daemon`, repeat. Commit each fix.

- [ ] **Step 5: Write README and final commit**

`README.md`: what the mod does, requirements (Forge 1.20.1, optional Legendarium/Curios), install (drop jar in `mods`), controls (R, right-click ring, shift+right-click dominate), commands, config path, tested environment.
```bash
git add README.md
git commit -m "docs: add install and usage instructions"
```

- [ ] **Step 6: Report the final jar**

Path: `/home/fizik/arda-legacy/build/libs/ardalegacy-1.0.0.jar`.
Report to the user: how to install into a clean Prism instance, that Legendarium is optional, and that artifacts (plan 2) are next.

---

## Coverage map (spec → tasks)

| Spec section | Task |
|---|---|
| 6.1 races/passives/actives | 3, 5, 7A, 7B, 11 |
| 6.2 race selection | 6 |
| 6.3 HUD | 6, 12 |
| 6.4 One Ring | 9 |
| 6.5 domination | 10 |
| 6.6 enhanced hearing | 9 |
| 6.12 ally/enemy | 7, 10 |
| 7.1-7.6 build/stack/config/network/capability/events | 1, 2, 4, 6 |
| 7.8 domination data/AI | 10 |
| 7.9 Troll/Bear | 11 |
| 7.10 RU/EN and textures | 12 |
| 7.11-7.12 performance/errors | 5, 7, 9, 10 |
| 9 testing | 13 |
| 6.7-6.8 artifacts/own items | **Plan 2** |
| 6.9 Curios | **Plan 2** |
| 6.10 artifact config keys | partly 2; race/ring keys in 2 |
| 6.11 `/arda artifacts` | **Plan 2** |
| 7.7 artifact loading | **Plan 2** |
| 10 risks | 13 |
