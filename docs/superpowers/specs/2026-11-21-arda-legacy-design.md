# Arda Legacy — дизайн-документ

**Дата:** 2026-11-21  
**Статус:** проект, на утверждение  
**Платформа:** Minecraft Forge 1.20.1, Java 17  
**Mod ID:** `ardalegacy`  
**Рабочее название:** Arda Legacy (Наследие Арды)  
**Пакет:** `com.fizik.ardalegacy`  
**Целевая версия Legendarium:** `1.20.X-Legendary-Item-v23.12.29.jar` (mod id `legendarium`)  
**Версия мода:** 1.0.0

---

## 1. Что делаем и зачем

Полноценный мод по мотивам Средиземья для Forge 1.20.1:

- **12 играбельных рас** с постоянными пассивными бонусами и активными способностями на клавишу.
- **Все 54 предмета Legendarium** (52 оружия + Сильмарилл + Аркенстон) получают собственные пассивные и активные силы.
- **Своё Кольцо Всевластья** с двумя режимами: Майар получает огромную силу и подчинение сущностей, все остальные — невидимость, скорость и усиленный слух.
- **Свои артефакты:** Палантир, Мифрильный доспех, Лембас, Фиал Галадриэли, Кодекс рас.
- Экран выбора расы при первом входе, HUD, команды, JSON-конфиг, русская и английская локализация.
- Опциональная интеграция с Curios (если мод установлен).
- Мод работает и без Legendarium: расы, Кольцо и свои предметы доступны; силы Legendarium-предметов просто не активируются.

**Зачем:** пользователь хочет не один предмет-триггер, а большой LOTR-мод с расовой системой и массовым задействованием контента Legendarium. Кольцо — флагманский артефакт, но не единственный источник способностей.

---

## 2. Цели, не-цели, анти-цели

### Цели

1. 12 рас с ощутимо разными пассивками и активками.
2. У каждого из 54 предметов Legendarium — собственная активная способность (уникальное имя, параметры, эффекты) и пассив.
3. Кольцо Всевластья с расовым поведением, подчинением мобов и усиленным слухом.
4. Полный цикл игры: выбор расы, получение предметов, использование сил, HUD, кулдауны, команды, конфиг.
5. Серверная авторитетность: все способности и подчинение проверяются на сервере.
6. Совместимость: Forge 1.20.1, Prism Launcher, Legendarium (опционально), Curios (опционально).
7. Собственные сгенерированные текстуры и иконки; никаких ассетов из ARR-модов.

### Не-цели

- Новое измерение, биомы, структуры, генерация мира.
- Новые мобы, полноценные 3D-модели игрока (Тролль/Беорнинг используют масштабирование и баффы, а не замену модели).
- Фракции, репутация, квесты, торговля, сюжет.
- Порт на Fabric 1.21.8 в рамках этого проекта.
- Копирование кода/текстур/моделей из Middle-earth (Fabric, ARR) или Legendarium (ARR).
- Совместимость с Epic Fight, Expanded Combat и TACZ в v1: целевой инстанс — чистый профиль. Отдельные клавиши для конфликтующих сборок — возможное расширение позже.
- Античит и защита от читеров в мультиплеере сверх серверной валидации.

### Анти-цели

- Не делать все 54 предмета плоскими «+1 урон». Каждый получает собственную активку.
- Не требовать Legendarium для игры: без него мод не должен падать.
- Не сканировать весь мир каждый тик: все циклы throttled.
- Не добавлять клиентские классы в серверную логику.
- Не ломать чужие моды: события отменяются только когда способность реально сработала.

---

## 3. Ограничения

| Ограничение | Следствие |
|---|---|
| Forge 1.20.1, Java 17 | toolchain 17; Forge 47.3.19 для сборки, совместимость с 47.4.10 |
| Legendarium — Forge 1.20.1, ARR | используем только registry ID (`legendarium:*`), без ассетов и кода; мод опционален |
| Middle-earth pack — Fabric 1.21.8, ARR | несовместим; используем только идеи и названия рас (Толкин) |
| Prism Launcher | финальный jar кладётся в `mods`; целевой инстанс — **чистый профиль** (наш мод + Legendarium + Curios); существующие сборки пользователя (`lotr`, `1.20.1` и др.) не трогаем |
| Epic Fight / Expanded Combat / TACZ | в v1 не поддерживаются; ПКМ-активация артефактов и клавиша R могут конфликтовать в этих сборках |
| Диск: ~11 ГБ свободно | сборка использует кэш Gradle/ForgeGradle; без тяжёлых загрузок |
| Память: 14 ГБ, ~7 ГБ доступно | Gradle `-Xmx2G`, тестовый клиент запускать отдельно |
| Curios опционален | интеграция в отдельном guarded-классе; без Curios пассивки работают из рук/оффхенда |
| Никаких ассетов из ARR-модов | все текстуры/иконки генерируются нашим скриптом |

---

## 4. Рассмотренные подходы

### Вариант 1 — гибридный движок (выбран)

Расы — отдельная система (capability, сеть, экран, HUD, клавиша). Артефакты — JSON-реестр: у каждого из 54 предметов своя запись, а исполнение — библиотека из ~30 параметризованных механик. Иконические предметы (Нарсил, Аэглос, Гронд, Гуртанг, Ангрист, Оркрист, Сильмарилл, Аркенстон, посохи) получают рукописные уникальные эффекты, остальные — параметризованные, но с собственными именами, цифрами и комбинациями эффектов. Баланс правится JSON без пересборки.

**Почему выбран:** даёт «у каждого предмета своя способность» без 54 копий кода; проще тестировать и балансить; допускает добавление предметов без Java-кода.

### Вариант 2 — 54 отдельные реализации (отклонён)

Максимальная уникальность, но в разы больше кода, багов и времени; баланс только через пересборку. Пользователь выбрал вариант 1.

### Вариант 3 — только шаблоны (отклонён)

Быстро, но предметы ощущаются одинаково; не соответствует запросу «большой функционал».

---

## 5. Термины

- **Раса** — одно из 12 значений: `maia`, `human`, `elf`, `dwarf`, `hobbit`, `orc`, `uruk`, `goblin`, `snaga`, `beorning`, `half_elf`, `troll`.
- **Пассивка** — постоянный эффект/атрибут, пока раса выбрана (или предмет удерживается).
- **Активка** — способность по клавише `R` (расовая) или по ПКМ (артефакт), с кулдауном.
- **Артефакт** — предмет Legendarium или свой предмет с записью в JSON-реестре.
- **Кольцо** — свой предмет `ardalegacy:one_ring`.
- **Подчинение** — превращение моба в слугу игрока (follow/attack, команда, таймер).
- **Слуга** — моб, подчинённый Кольцом.
- **Favored race** — раса, для которой артефакт сильнее (кулдаун ×0.8, эффект ×1.2).

---

## 6. Игровой дизайн

### 6.1 Расы

Клавиша расовой активки — **R** (переназначаемая). Кулдаун — серверный, отображается в HUD.

| Раса | Пассивка | Активка (R) | Кольцо |
|---|---|---|---|
| **Майар** (`maia`) | +4 макс. HP, Slow Falling, Water Breathing | **Ainur's Presence**: 10 с, союзники в радиусе 8 — Regeneration I и Strength I, враги — Weakness I; CD 90 с | Режим Майар: огромная сила + подчинение |
| **Человек** (`human`) | +2 макс. HP, +1 урон | **Last Stand**: 10 с Strength I + Resistance I; при HP < 50% — Strength II + Resistance II; CD 90 с | Невидимость, скорость, слух |
| **Эльф** (`elf`) | Night Vision (постоянно), +5% скорость | **Elven Grace**: Speed II, Jump Boost II, Slow Falling 10 с; CD 60 с | Невидимость, скорость, слух |
| **Гном** (`dwarf`) | Haste I, +2 броня | **Stoneform**: Resistance II, Haste II, +knockback resistance 10 с; CD 70 с | Невидимость, скорость, слух |
| **Хоббит** (`hobbit`) | Speed I, +1 Luck, −50% урона от падения | **Second Breakfast**: Regeneration II + Saturation 6 с; CD 50 с | Невидимость, скорость, слух |
| **Орк** (`orc`) | +2 урон, −1 макс. HP | **Bloodlust**: Strength I, Speed I, лечение 20% нанесённого урона 8 с; CD 60 с | Невидимость, скорость, слух |
| **Урук-хай** (`uruk`) | +4 макс. HP, +1 урон, −5% скорость | **Berserk**: Strength II, Resistance I, +knockback resistance 10 с; CD 90 с | Невидимость, скорость, слух |
| **Гоблин** (`goblin`) | Speed I, +0.5 attack speed | **Cave Stalker**: Night Vision, Speed II, Haste I 10 с; CD 50 с | Невидимость, скорость, слух |
| **Снага** (`snaga`) | +10% скорость, +0.5 attack speed, −1 урон | **Scuttle**: Speed III, Jump Boost III, без урона от падения 6 с; CD 40 с | Невидимость, скорость, слух |
| **Беорнинг** (`beorning`) | +2 макс. HP, +1 урон | **Bear Form**: 15 с Strength II, Resistance II, Slowness I, размер ×1.15, усиленный отброс при ударе; CD 120 с | Невидимость, скорость, слух |
| **Полуэльф** (`half_elf`) | Night Vision, +2 макс. HP | **Twilight Grace**: Regeneration I, Speed I, Resistance I 10 с; CD 70 с | Невидимость, скорость, слух |
| **Тролль** (`troll`) | +10 макс. HP, +3 урон, −10% скорость, размер ×1.25, Weakness + Slowness днём под открытым небом | **Stonehide**: Resistance III + Slowness I 8 с; CD 120 с | Невидимость, скорость, слух |

**Реализация пассивок:** атрибутные модификаторы (макс. HP, урон, скорость, броня, Luck, attack speed, knockback resistance) + обновляемые эффекты (Night Vision, Haste, Slow Falling, Water Breathing). Все модификаторы — с уникальными UUID и префиксом `ardalegacy:race/<race>/<attr>`, чтобы не конфликтовать с другими модами. При смене расы старые модификаторы снимаются.

**Реализация активок:** серверные обработчики в `RaceAbility` (enum + switch/registry). Проверяют расу, кулдаун, жив ли игрок; применяют эффекты/урон/частицы/звук; пишут кулдаун в capability; отправляют сообщение в action bar.

### 6.2 Выбор расы

- При **первом входе** в мир (capability `chosen == false`) сервер через 60 тиков отправляет `S2COpenRaceScreen`.
- Экран: 12 карточек, 2 страницы по 6. В карточке: иконка, название, краткое описание пассивки/активки. Внизу — подробное описание выбранной расы, кнопки «Подтвердить» и «Выбрать позже».
- «Выбрать позже» закрывает экран; пассивки не работают, пока раса не выбрана. Экран можно открыть командой `/race` или предметом **Кодекс рас**.
- Смена расы: по умолчанию разрешена раз в 5 минут (`raceChangeCooldownSeconds=300`). Первый выбор — без кулдауна. Админ-команда обходит кулдаун.
- Раса хранится в capability, переживает смерть и перезаход, синхронизируется на клиент.
- После выбора/смены: снять старые модификаторы, применить новые, обновить эффекты, отправить sync, показать сообщение.

### 6.3 HUD

- Панель слева-снизу над хотбаром (позиция настраивается): иконка расы, название, индикатор клавиши `R` и полоса кулдауна расовой активки; иконка Кольца и статус (активно/нет), если Кольцо в инвентаре.
- Рисуется клиентом через `RegisterGuiOverlaysEvent` (`registerAbove(VanillaGuiOverlay.HOTBAR.id(), ...)`), `IGuiOverlay`.
- Настройки клиента: `hudEnabled`, `hudX`, `hudY`, `hudScale`, `showRingStatus`.
- Кулдаун приходит на клиент в sync-пакете как `gameTime` окончания; клиент интерполирует.

### 6.4 Кольцо Всевластья

Предмет `ardalegacy:one_ring`: max stack 1, rarity EPIC, fire resistant, без прочности.

**Использование:** ПКМ (воздух/неинтерактивный блок) — переключение активного состояния. Переключение имеет CD 1 с (антиспам). Если раса не выбрана — сообщение «Сначала выберите расу». Если Кольца нет в инвентаре — активное состояние снимается на следующем тике.

**Режим Майар (активно):**
- Strength III, Resistance II, Regeneration I, Fire Resistance, Speed II — обновляются каждые 20 тиков.
- Постоянный модификатор атаки +6 (пока активно).
- Аура страха: враги в радиусе 8 получают Weakness I (обновление каждые 20 тиков).
- **Подчинение:** Shift+ПКМ по мобу — подчинить (см. 6.5). Максимум 5 слуг, 5 минут.
- Визуал: золотые/красные частицы вокруг игрока, тихий звук.

**Режим остальных рас (активно):**
- Invisibility I, Speed II.
- **Усиленный слух:** каждые 20 тиков все LivingEntity в радиусе 24 (кроме себя), максимум 12 ближайших, получают Glowing на 60 тиков; у каждой сущности проигрывается тихий `AMETHYST_BLOCK_CHIME` (3D-звук по позиции; `SCULK_SENSOR_CLICKING` в 1.20.1 отсутствует). Это даёт «эхо-слух» через стены.
- Подчинения нет.
- Визуал: лёгкие серые/золотые частицы.

**Выключение:** повторный ПКМ; смерть; выход из игры; потеря Кольца из инвентаря. При выключении — снять эффекты/модификатор, освободить слуг.

**Совместимость:** Кольцо — свой предмет, не зависит от Legendarium.

### 6.5 Подчинение сущностей

- Доступно только Майар с активным Кольцом.
- Shift+ПКМ по `Mob` (не игрок, не босс, не чужой прирученный питомец) — подчинить.
- Лимит: 5 слуг (конфиг). Длительность: 5 минут (конфиг). Повторное подчинение обновляет таймер? Нет: если уже слуга — сообщение «уже подчинён».
- **Чёрный список:** Ender Dragon, Wither, Warden, Elder Guardian, игроки, `TamableAnimal` с чужим владельцем, `ArmorStand`, сущности без AI (`Mob.isNoAi`).
- Слуга получает:
  - командную команду владельца (scoreboard team `arda_dom_<hash>`, friendly fire off) — только чтобы слуги не били друг друга; **владелец в команду НЕ добавляется** (не выбиваем его из существующей команды);
  - `setPersistenceRequired()`;
  - каждые 10 тиков: следовать за владельцем (если дальше 24 блоков — телепорт рядом), атаковать цель владельца (`getLastHurtByMob`/`getLastHurtMob`) или ближайшего враждебного моба в радиусе 16; если цели нет — идти к владельцу;
  - защита владельца: `LivingHurtEvent` отменяет servant→owner, servant→servant и owner→own servant (с учётом стрел/снарядов через `source.getEntity()`); AI не выбирает владельца/союзников целью.
- Владелец **оффлайн, сменил измерение или умер** — все его слуги освобождаются. «Призрачных» слуг и тикающего таймера у оффлайн-игрока нет.
- PvP-подчинение по умолчанию **выключено**: слуги не выбирают целью игроков, если `dominationPvp=false`.
- Освобождение: повторный Shift+ПКМ по слуге; выключение Кольца; смерть/выход/смена измерения владельца; истечение таймера; смерть слуги.
- Визуал: фиолетовые/красные частицы при подчинении и вокруг слуги; звук `EVOKER_PREPARE_SUMMON`/`SOUL_ESCAPE`.
- Данные: `DominionData extends SavedData` в overworld data storage; запись `entity UUID -> (owner UUID, dimension, expiresAt, teamName)`. При загрузке чанка (`EntityJoinLevelEvent`) команда и persistence восстанавливаются.

### 6.6 Усиленный слух

- Только при активном Кольце и расе не Майар.
- Радиус 24, максимум 12 сущностей, каждые 20 тиков.
- Эффект `GLOWING` 60 тиков (ambient, без частиц) на мобов/игроков? Игроков — да, это PvP-преимущество; конфиг `hearingIncludePlayers=false` по умолчанию, чтобы не ломать PvP.
- Звук: `AMETHYST_BLOCK_CHIME` в позиции сущности, громкость по расстоянию; не чаще 1 звука на сущность в 2 секунды.
- HUD: при активном слухе — маленькая иконка уха/глаза и текст «Вы слышите существ рядом» (опционально).

### 6.7 Артефакты Legendarium — общий движок

#### 6.7.1 Реестр

- JSON-файлы: `data/ardalegacy/artifacts/<slug>.json`.
- Загружаются `SimpleJsonResourceReloadListener` на сервере через `AddReloadListenerEvent`; `/reload` перечитывает.
- Валидация: предмет существует в `ForgeRegistries.ITEMS`; если Legendarium не установлен — запись пропускается с логом.
- Сервер синхронизирует клиенту компактную карту определений (`S2CArtifactSync`) при логине и после reload; клиент использует её для тултипов.
- `/arda artifacts` показывает: сколько загружено, сколько пропущено, каких предметов не хватает.

#### 6.7.2 Схема JSON

```json
{
  "item": "legendarium:weapon_narcil",
  "display": "artifact.ardalegacy.narcil",
  "passive": {
    "scope": "held",
    "attributes": [
      {"attribute": "minecraft:generic.attack_damage", "amount": 2.0, "operation": "addition"}
    ],
    "effects": [
      {"effect": "minecraft:glowing", "amplifier": 0, "duration": 40, "ambient": true}
    ],
    "conditional": {
      "undead_damage_bonus": 2.0,
      "orc_damage_bonus": 0.0
    }
  },
  "active": {
    "ability": "holy_nova",
    "cooldown": 1200,
    "params": {
      "radius": 6.0,
      "damage": 12.0,
      "undead_bonus": 8.0,
      "burn_seconds": 5
    }
  },
  "favored_races": ["human", "maia"],
  "lore": "artifact.ardalegacy.narcil.desc"
}
```

- `scope`: `held` (главная/оффхенд/Curios) или `inventory` (при наличии в инвентаре). По умолчанию `held`.
- `attributes`: атрибутные модификаторы, пока предмет в scope. UUID — `nameUUIDFromBytes("ardalegacy:artifact/<item>/<attribute>")`.
- `effects`: обновляемые эффекты (duration 30–60 тиков) каждые 10 тиков.
- `conditional`: бонусы урона по категориям (undead/orc/goblin/spider и т.п.), обрабатываются в `LivingHurtEvent`.
- `active.ability`: id одной из ~30 механик (см. 6.7.4).
- `active.cooldown`: тики; модифицируется расой (favored ×0.8) и конфигом.
- `favored_races`: список рас; при совпадении — кулдаун ×0.8, сила эффекта ×1.2 (конфиг).
- `lore`: ключ локализации для описания.

#### 6.7.3 Активация и пассивки

- **Пассивки** применяются на сервере каждые 10 тиков: проверяются main hand, offhand, Curios-слоты (если есть) и инвентарь для `scope=inventory`. Атрибутные модификаторы добавляются/снимаются по диффу; эффекты обновляются.
- Артефакты работают и без выбранной расы: favored-бонус просто не применяется, кулдаун обычный.
- **Активка** — ПКМ:
  - по воздуху: `PlayerInteractEvent.RightClickItem`;
  - по блоку: `RightClickBlock`, только если у блока нет собственного `use` (сундук/дверь и т.п. не трогаем) и игрок не крадётся; иначе vanilla interaction;
  - по сущности: `EntityInteract` — только для Кольца (подчинение) и способностей с `targeted=true` (в текущем наборе только Кольцо);
  - для своих предметов — `Item#use` напрямую.
- Если способность сработала — событие отменяется, чтобы предмет не делал своё действие. Если нет (кулдаун/нет цели) — событие не отменяется.
- Кулдаун хранится в capability (`Map<ResourceLocation, Long>`), проверяется по `level.getGameTime()`, синхронизируется с клиентом для тултипа/action bar.
- В тултип добавляются строки: пассивка, активка, кулдаун, favored-раса. Через `ItemTooltipEvent`.
- **Важно:** мы не меняем классы Legendarium; всё через события и registry ID.

#### 6.7.4 Механики активок (~30 архетипов)

| ID | Что делает | Параметры |
|---|---|---|
| `cleave` | конус/радиус, урон + отброс | radius, damage, knockback, angle |
| `shockwave` | радиальный урон + отброс + Slowness | radius, damage, slow_ticks |
| `piercing_strike` | одиночный удар, игнорирует броню | damage, range |
| `frost_lance` | линия, урон + Slowness/заморозка | length, damage, slow_ticks |
| `fire_burst` | радиус, урон + поджог | radius, damage, ignite_seconds |
| `lightning` | молния в цель/точку | damage, count |
| `chain_lightning` | цепная молния | targets, damage, falloff |
| `bleed` | урон + Wither/Poison | damage, wither_ticks, poison_ticks |
| `lifesteal` | урон + лечение | damage, heal, radius |
| `fear` | враги слабеют/разбегаются | radius, weakness_ticks, slow_ticks |
| `rally` | бафф союзников | radius, effects[] |
| `heal_burst` | лечение союзников | radius, heal, regen_ticks |
| `shield` | Absorption/Resistance | absorption, resistance_ticks |
| `invisibility` | невидимость + скорость | duration, speed_amplifier |
| `speed_burst` | Speed/Jump | duration, speed, jump |
| `blink` | телепорт вперёд | distance |
| `summon_wolves` | 2 волка-союзника | count, duration |
| `summon_goblins` | 2 «гоблина» (zombie-слуги) | count, duration |
| `arrow_volley` | веер стрел | count, spread, damage |
| `arrow_rain` | дождь стрел в область | radius, count, damage |
| `meteor` | падающий огненный шар/взрыв | radius, damage, fire_seconds |
| `explosion` | взрыв без разрушения блоков | radius, damage |
| `earthquake` | радиальный урон + Slowness + подброс | radius, damage |
| `scry` | Glowing сущностей | radius, glowing_ticks |
| `fortune_aura` | Luck + Haste | duration, luck, haste |
| `mining_burst` | Haste + Luck | duration, haste_amplifier |
| `water_grace` | Water Breathing + Dolphins Grace | duration |
| `light_aura` | свет, лечение союзников, ожог нежити | radius, damage, heal |
| `darkness` | Blindness + Wither врагам | radius, blindness_ticks, wither_ticks |
| `berserk` | Strength + Resistance + Speed | duration, amplifiers |
| `stone_skin` | Resistance + knockback resistance | duration, amplifier |
| `wraith_step` | Invisibility + Speed + Night Vision | duration |
| `holy_nova` | радиальный светлый урон, бонус нежити, поджог | radius, damage, undead_bonus |
| `soul_drain` | урон + лечение | damage, heal |
| `song_of_power` | союзникам бафф, врагам дебафф | radius, effects[] |
| `domination` | подчинение (только Кольцо) | max, duration |

Параметры каждой способности задаются JSON; механика — общий код. Для иконических предметов допускаются небольшие рукописные ветки внутри механики (например, `holy_nova` у Нарсила сильнее по нежити, `meteor` у Гронда оставляет огонь).

#### 6.7.5 Полная карта 54 предметов

Колонки: предмет; пассивка; активка (уникальное имя, эффект, кулдаун); favored-раса.

| # | Предмет | Пассивка | Активка | Favored |
|---|---|---|---|---|
| 1 | `weapon_acharn` | +1 урон | **Vengeance Arc** — конус 4 бл., 8 урона, отброс; 20 с | Elf |
| 2 | `weapon_aeglos` | +1 урон | **Spear of the Star** — линия 10 бл., 9 урона + Slowness II 5 с; 25 с | Elf |
| 3 | `weapon_alatar` | Fire Resistance | **Blue Flame** — огненный шар; 20 с | Maia |
| 4 | `weapon_angrist` | +0.5 attack speed | **Angrist's Bite** — 12 урона, игнорирует броню; 25 с | Dwarf |
| 5 | `weapon_anguirel` | +1 урон | **Thorn of Eöl** — 6 урона + Wither II 5 с; 20 с | Elf |
| 6 | `weapon_aranruth` | +1 урон | **King's Dread** — страх, радиус 8, 8 с; 25 с | Elf |
| 7 | `weapon_azog` | +1 урон | **Azog's Wrath** — ударная волна 6 бл., 7 урона; 20 с | Orc |
| 8 | `weapon_balin` | +2 броня | **Balin's Bulwark** — Resistance II 8 с; 35 с | Dwarf |
| 9 | `weapon_barazanthual` | Haste I | **Deep-delver** — Haste III + Luck 10 с; 45 с | Dwarf |
| 10 | `weapon_bolg` | +1 урон | **Bolg's Trample** — прыжок + AoE 10 урона; 25 с | Orc |
| 11 | `weapon_boromir` | +1 урон | **Horn of Gondor** — союзникам Strength I + Resistance I 10 с; 40 с | Human |
| 12 | `weapon_celeborn` | +5% скорость | **Celeborn's Grace** — Speed II + Jump II 8 с; 30 с | Elf |
| 13 | `weapon_dagmor` | +1 урон | **Bane of Shadow** — 14 урона нежити + Glowing; 25 с | Human |
| 14 | `weapon_dain` | +1 урон | **Dain's Earthquake** — радиус 7, 9 урона + Slowness; 30 с | Dwarf |
| 15 | `weapon_denethor` | +1 урон | **Denethor's Despair** — Blindness + Weakness 8 с, радиус 6; 30 с | Human |
| 16 | `weapon_dori` | +1 броня | **Dori's Aegis** — Absorption II 10 с; 30 с | Dwarf |
| 17 | `weapon_dramborleg` | +1 урон | **Tuor's Sweep** — радиус 5, 10 урона; 25 с | Human |
| 18 | `weapon_durin` | +2 armor toughness | **Durin's Endurance** — Resistance II + Haste II 10 с; 40 с | Dwarf |
| 19 | `weapon_dwalin` | +1 урон | **Dwalin's Fury** — Strength II 8 с; 30 с | Dwarf |
| 20 | `weapon_eothain` | +5% скорость | **Rider's Charge** — Speed III + Strength I 8 с; 35 с | Human |
| 21 | `weapon_eowyn` | +1 урон | **No Man's Bane** — Strength II + Resistance I 8 с; 35 с | Human |
| 22 | `weapon_faramir` | +1 урон | **Faramir's Aim** — 3 стрелы, попавшие получают Glowing 5 с; 20 с | Human |
| 23 | `weapon_gamling` | +1 урон | **Gamling's Call** — союзникам Speed I + Regen I 8 с; 30 с | Human |
| 24 | `weapon_gimli` | +1 урон | **Axe of Aglarond** — радиус 4, 9 урона; 20 с | Dwarf |
| 25 | `weapon_girion` | +1 урон | **Girion's Rain** — 8 стрел в область; 35 с | Human |
| 26 | `weapon_goblinking` | +1 урон | **Goblin King's Court** — 2 гоблина-слуги 30 с; 45 с | Goblin/Orc |
| 27 | `weapon_gorbag` | +1 урон | **Gorbag's Cruelty** — 5 урона + Poison II 5 с + Slowness II 3 с; 20 с | Orc |
| 28 | `weapon_gothmog` | +1 урон | **Gothmog's Ruin** — взрыв радиус 4, 10 урона; 30 с | Orc |
| 29 | `weapon_grima` | +5% скорость | **Grima's Whisper** — Confusion + Weakness 8 с, радиус 5; 30 с | Human |
| 30 | `weapon_gurthang` | +1 урон | **Iron of Death** — 10 урона + лечение 5; 25 с | Elf |
| 31 | `weapon_guthwine` | +1 урон | **Horse-lord's Charge** — Speed II + Strength I 8 с; 30 с | Human |
| 32 | `weapon_hadhafang` | +5% скорость | **Elven Step** — телепорт на 8 бл.; 20 с | Elf |
| 33 | `weapon_herugrim` | +1 броня | **Herugrim's Oath** — Resistance II + Regen I 8 с; 35 с | Human |
| 34 | `weapon_khamul` | +1 урон | **Khamul's Terror** — страх, радиус 8 + Weakness; 30 с | Orc |
| 35 | `weapon_kili` | +0.5 attack speed | **Kili's Throw** — 8 урона + Slowness 4 с; 20 с | Dwarf |
| 36 | `weapon_legolas` | +5% скорость | **Legolas's Volley** — 5 стрел; 20 с | Elf |
| 37 | `weapon_melkor` | +2 урон | **Grond's Cataclysm** — метеор, радиус 8, 16 урона + огонь; 90 с | Orc/Maia |
| 38 | `weapon_mouthofsauron` | +1 урон | **Mouth of Sauron's Lies** — страх + Blindness 8 с, радиус 6; 35 с | Orc |
| 39 | `weapon_narcil` | +2 урон | **Flame of the West** — holy nova, радиус 6, 12 урона, нежить горит; 60 с | Human/Maia |
| 40 | `weapon_nazgul` | +1 урон | **Nazgul's Withering** — 8 урона + Wither II 8 с; 25 с | Orc |
| 41 | `weapon_orcrist` | +1 урон, +2 по оркам/гоблинам | **Goblin-cleaver** — радиус 5, 10 урона, бонус по оркам; 30 с | Elf/Dwarf |
| 42 | `weapon_pallando` | +5% скорость | **Pallando's Veil** — Invisibility + Speed II 8 с; 35 с | Maia |
| 43 | `weapon_radagast` | +1 броня | **Radagast's Call** — 2 волка 30 с; 45 с | Maia |
| 44 | `weapon_saruman` | +1 урон | **Voice of Saruman** — врагам Weakness + Slowness, союзникам Strength, радиус 8; 50 с | Maia |
| 45 | `weapon_shagrat` | +1 урон | **Shagrat's Cut** — 5 урона + Poison II 5 с + лечение 2; 20 с | Orc |
| 46 | `weapon_thorin` | +1 броня | **Thorin's Oath** — Strength I + Resistance I 10 с; 40 с | Dwarf |
| 47 | `weapon_thorondun` | +1 урон | **Eagle's Talon** — прыжок + радиус 4, 8 урона; 25 с | Human/Elf |
| 48 | `weapon_thrain` | +1 броня | **Thrain's Endurance** — Resistance II + Haste I 10 с; 35 с | Dwarf |
| 49 | `weapon_thranduil` | +5% скорость | **Thranduil's Grace** — Speed II + Night Vision 10 с; 30 с | Elf |
| 50 | `weapon_thror` | Haste I | **Thror's Deep-delving** — Haste III + Resistance I 10 с; 45 с | Dwarf |
| 51 | `weapon_urfael` | +1 урон | **Fire of the North** — радиус 5, 8 урона + поджог 5 с; 30 с | Human/Elf |
| 52 | `weapon_witchking` | +1 урон | **Witch-king's Terror** — Blindness + Wither 8 с, радиус 8; 35 с | Orc |
| 53 | `arkenstone` | Luck I + Haste I | **Heart of the Mountain** — Glowing радиус 10, союзникам Regen + Luck 15 с; 60 с | Dwarf |
| 54 | `silmaril` | Regeneration I; нежить в радиусе 6 получает Weakness I | **Light of the Two Trees** — радиус 10, нежить горит (8 урона), союзникам Regen, врагам Blindness; 80 с | Maia/Elf |

**Уникальность:** у каждого предмета своё имя активки, свои параметры, свой набор эффектов и favored-раса. Точных дублей нет: даже при общей механике отличаются имя, радиус/урон/длительность, побочный эффект или favored-раса. Механики переиспользуются, но комбинации различаются. Иконические предметы получают дополнительные рукописные эффекты (Нарсил, Гронд, Сильмарилл, Аркенстон, посохи).

### 6.8 Свои предметы

| Предмет | Тип | Механика |
|---|---|---|
| `one_ring` | Item, max 1 | Кольцо Всевластья (6.4) |
| `palantir` | Item, max 1 | ПКМ: **Scrying** — Glowing сущностей в радиусе 32 + Night Vision 15 с; CD 60 с. Пассивка: +1 макс. HP |
| `mithril_corslet` | ArmorItem (Chestplate) | Броня 8, toughness 4, knockback resistance 0.1, прочность 1200; чинится незеритом. Пассивка: +1 макс. HP |
| `lembas` | Food | Nutrition 8, saturation 1.2, быстрое поедание; Regeneration I 5 с + Saturation 10 с; стак 16 |
| `phial_of_galadriel` | Item, max 1 | ПКМ: **Light of Eärendil** — радиус 8, нежить горит 4 урона + Glowing, союзникам Regen I, врагам Blindness 5 с; CD 90 с |
| `race_codex` | Item, max 1 | ПКМ: открыть экран выбора расы; не расходуется |

**Рецепты:**
- `palantir`: 4 стекла, 1 Ender Eye, 4 обсидиана (shaped).
- `mithril_corslet`: незеритовый нагрудник в центре, 4 алмаза по углам, 4 золотых слитка по краям (shaped).
- `lembas`: 3 пшеницы + 1 бутылка мёда + 1 сахар → 3 лембаса (shapeless).
- `phial_of_galadriel`: стеклянная бутылка + светопыль + эндер-перл (shapeless).
- `race_codex`: книга + золотой слиток + лазурит (shapeless).
- `one_ring`: без рецепта; лут-инъекция в `minecraft:chests/ancient_city` и `minecraft:chests/stronghold_library` с шансом 3% (GLM JSON), плюс креативная вкладка.

**Креативная вкладка** `Arda Legacy` со всеми своими предметами. Предметы Legendarium остаются в своей вкладке.

### 6.9 Curios (опционально)

- Если `curios` загружен: Кольцо можно носить в слоте `ring`; Палантир, Сильмарилл и Аркенстон — в `charm`.
- Теги: `data/curios/tags/items/ring.json`, `.../charm.json`.
- Пассивки учитывают Curios-слоты наравне с main/offhand.
- Интеграция — в отдельном классе `CuriosCompat`, компилируется против Curios 5.14.1 (compileOnly), загружается только при `ModList.get().isLoaded("curios")`.
- Jar для compileOnly: скопировать `curios-forge-5.14.1+1.20.1.jar` из инстанса `~/.../PrismLauncher/instances/lotr/minecraft/mods/` в `libs/` проекта. В готовый jar Curios не входит.
- Без Curios мод полностью работоспособен (кольцо/предметы в руках/инвентаре).

### 6.10 Конфиг

**Server (`config/ardalegacy-server.toml`):**

| Ключ | По умолчанию | Смысл |
|---|---|---|
| `enableRaces` | true | включить расовые пассивки/активки |
| `raceChangeCooldownSeconds` | 300 | кулдаун смены расы |
| `ringPowerMultiplier` | 1.0 | множитель силы Кольца (Майар) |
| `dominationMaxServants` | 5 | лимит слуг |
| `dominationDurationSeconds` | 300 | срок подчинения |
| `dominationPvp` | false | слуги могут атаковать игроков |
| `pvpAbilities` | false | оффенсивные способности вообще бьют игроков |
| `buffAllPlayers` | true | баффы/лечение помогают всем игрокам (если false — только team/allies) |
| `hearingRadius` | 24 | радиус усиленного слуха |
| `hearingIncludePlayers` | false | подсвечивать игроков |
| `artifactPassivesEnabled` | true | пассивки Legendarium-предметов |
| `artifactActivesEnabled` | true | активки Legendarium-предметов |
| `artifactCooldownMultiplier` | 1.0 | глобальный множитель КД |
| `favoredRaceCooldownMultiplier` | 0.8 | КД для favored-расы |
| `favoredRaceEffectMultiplier` | 1.2 | сила эффекта для favored-расы |
| `trollSizeScale` | 1.25 | размер Тролля |
| `beorningBearFormSeconds` | 15 | длительность Bear Form |
| `trollSunlightWeakness` | true | слабость Тролля днём |

**Client (`config/ardalegacy-client.toml`):**

| Ключ | По умолчанию | Смысл |
|---|---|---|
| `hudEnabled` | true | показывать HUD |
| `hudX` | 10 | смещение X |
| `hudY` | -40 | смещение Y (от низа) |
| `hudScale` | 1.0 | масштаб |
| `showRingStatus` | true | иконка Кольца |
| `showHearingHint` | true | подсказка про слух |

### 6.11 Команды

| Команда | Права | Действие |
|---|---|---|
| `/race` | игрок | открыть экран выбора расы |
| `/race choose <race>` | игрок | выбрать/сменить расу с учётом кулдауна |
| `/race set <targets> <race>` | op 2 | установить расу без кулдауна |
| `/race reset <targets>` | op 2 | сбросить расу |
| `/race info [target]` | все | показать расу, Кольцо, слуг |
| `/arda artifacts` | все | список загруженных/пропущенных артефактов |
| `/arda release` | игрок | освободить всех слуг |

`/arda reload` не нужен: используйте ванильный `/reload` (наш reload listener перечитает JSON).

### 6.12 Политика «союзник/враг»

Все способности, аура Кольца и выбор целей слугами используют единый helper `Targeting`:

- **Ally:** сам игрок; игроки в той же scoreboard team (или оба без команды, если `buffAllPlayers=true`); прирученные животные игрока; его слуги.
- **Enemy:** мобы, реализующие `Enemy` (Monster, Slime и т.п.), если они не ally; игроки — только при `pvpAbilities=true` и если они не ally.
- **Neutral:** коровы, жители, прочие не-`Enemy` мобы — не попадают в AoE и ауры, если не выбраны целью явно (например, подчинение).
- Баффы/лечение действуют только на ally; урон/дебаффы — только на enemy. Это исключает лечение врагов и урон союзникам.
- Кольцо Майар: аура страха бьёт только enemy; подчинение игроков-целей не существует, а слуги атакуют игроков только при `dominationPvp=true`.
- В singleplayer политика сводится к «игрок + питомцы = ally, Monster = enemy».

---

## 7. Технический дизайн

### 7.1 Стек и сборка

- ForgeGradle 6 (`[6.0,6.2)`), Forge 1.20.1-47.3.19, official mappings 1.20.1.
- Java toolchain 17.
- Без Mixin и без MixinGradle: всех целей достигаем событиями/capability.
- `build.gradle` — на основе `~/piercing` (проверенный каркас), без TaCZ/Mixin.
- `gradle.properties`: версии MC/Forge, `mod_id=ardalegacy`, `mod_version=1.0.0`, `mod_group_id=com.fizik.ardalegacy`.
- `runClient`/`runServer` для отладки; `copyIdeResources = true`.
- UTF-8 для `compileJava`.

### 7.2 Зависимости

| Зависимость | Обязательность | Как |
|---|---|---|
| Forge 47.x | обязательна | `minecraft "net.minecraftforge:forge:1.20.1-47.3.19"` |
| Legendarium 23.12.29+ | опциональна | только registry ID; `ModList.get().isLoaded("legendarium")`; в `mods.toml` `mandatory=false` |
| Curios 5.14.1+ | опциональна | compileOnly jar в `libs/`; guarded `CuriosCompat`; `mandatory=false` |

### 7.3 Структура проекта

```
arda-legacy/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew, gradlew.bat, gradle/wrapper/
├── docs/superpowers/specs/2026-11-21-arda-legacy-design.md
├── libs/curios-forge-5.14.1+1.20.1.jar        (compileOnly, не в jar)
├── tools/generate_textures.py                  (наши текстуры)
└── src/main/
    ├── java/com/fizik/ardalegacy/
    │   ├── ArdaLegacy.java
    │   ├── config/ArdaConfig.java
    │   ├── race/
    │   │   ├── Race.java
    │   │   ├── RaceData.java
    │   │   ├── RaceProvider.java
    │   │   ├── RaceManager.java
    │   │   ├── RaceAbility.java
    │   │   └── RacePassives.java
    │   ├── artifact/
    │   │   ├── ArtifactDefinition.java
    │   │   ├── ArtifactRegistry.java
    │   │   ├── ArtifactReloadListener.java
    │   │   ├── ArtifactPassives.java
    │   │   ├── ArtifactActivation.java
    │   │   └── ability/ (30 классов-механик)
    │   ├── dominion/
    │   │   ├── DominionData.java
    │   │   ├── DominionManager.java
    │   │   └── DominionEvents.java
    │   ├── item/
    │   │   ├── ArdaItems.java
    │   │   ├── OneRingItem.java
    │   │   ├── PalantirItem.java
    │   │   ├── MithrilArmorMaterial.java
    │   │   ├── PhialItem.java
    │   │   └── RaceCodexItem.java
    │   ├── network/
    │   │   ├── ArdaNetwork.java
    │   │   ├── S2COpenRaceScreen.java
    │   │   ├── S2CRaceSync.java
    │   │   ├── S2CPlayerRaceSync.java
    │   │   ├── S2CArtifactSync.java
    │   │   ├── C2SChooseRace.java
    │   │   └── C2SUseRaceAbility.java
    │   ├── command/ArdaCommands.java
    │   ├── event/ArdaEvents.java
    │   ├── client/
    │   │   ├── ArdaClient.java
    │   │   ├── RaceSelectionScreen.java
    │   │   ├── RaceHudOverlay.java
    │   │   ├── KeyBindings.java
    │   │   └── ClientRaceCache.java
    │   └── compat/CuriosCompat.java
    └── resources/
        ├── META-INF/mods.toml
        ├── pack.mcmeta
        ├── assets/ardalegacy/
        │   ├── lang/en_us.json, ru_ru.json
        │   ├── models/item/*.json
        │   └── textures/item/*.png, textures/models/armor/*.png,
        │       textures/gui/races/*.png
        └── data/
            ├── ardalegacy/artifacts/*.json      (54)
            ├── ardalegacy/recipes/*.json
            ├── ardalegacy/loot_modifiers/*.json
            ├── ardalegacy/damage_type/*.json    (bypasses_armor)
            ├── ardalegacy/tags/damage_type/bypasses_armor.json
            └── curios/tags/items/{ring,charm}.json
```

### 7.4 Capability и данные игрока

`RaceData` (implements `INBTSerializable<CompoundTag>`):

| Поле | Тип | Смысл |
|---|---|---|
| `race` | String/ResourceLocation | выбранная раса (nullable) |
| `chosen` | boolean | раса когда-либо выбрана |
| `ringActive` | boolean | Кольцо активно |
| `lastRaceChange` | long | gameTime последней смены |
| `raceAbilityReadyAt` | long | gameTime окончания КД расовой активки |
| `bearFormUntil` | long | gameTime окончания Bear Form |
| `artifactCooldowns` | Map<ResourceLocation, Long> | КД активок артефактов |

- Регистрация: `RegisterCapabilitiesEvent`, `AttachCapabilitiesEvent<Entity>` (только `Player`), provider с `ICapabilitySerializable`.
- Копирование: `PlayerEvent.Clone` (revive) — копировать race/chosen/cooldowns; `ringActive` сбросить, слуг освободить.
- Sync: `S2CRaceSync` при логине, респавне, смене расы, переключении Кольца, изменении КД; клиент пишет в клиентскую capability/кэш.
- Удаление/смена расы: снять все `ardalegacy:race/*` модификаторы, применить новые.

`DominionData extends SavedData` (overworld data storage):
- `Map<UUID, ServantEntry>`; `ServantEntry {owner, dimension, expiresAt, teamName}`.
- `save(CompoundTag)`, `load(CompoundTag)`, `setDirty()`.
- `DominionManager` тикает каждые 10 тиков серверного overworld.

### 7.5 Сеть (`SimpleChannel`)

| Пакет | Направление | Когда | Содержимое |
|---|---|---|---|
| `S2COpenRaceScreen` | S→C | первый вход, `/race`, Кодекс | пусто |
| `S2CRaceSync` | S→C | логин/респавн/смена/Кольцо/КД | race, chosen, ringActive, readyAt, bearFormUntil, serverGameTime |
| `S2CPlayerRaceSync` | S→C | логин/смена расы/Bear Form — всем клиентам | player UUID, race, bearFormUntil, serverGameTime; клиент пишет в `RaceData` удалённого игрока, чтобы Тролль/Bear корректно рисовались у всех |
| `S2CArtifactSync` | S→C | логин, `/reload` | map item→definition (compact) |
| `C2SChooseRace` | C→S | экран | race id |
| `C2SUseRaceAbility` | C→S | клавиша R | пусто |

- `SimpleChannel` registerMessage с версией `"1"`, `NetworkDirection`.
- Все обработчики — `ctx.enqueueWork` + `ctx.get().setPacketHandled(true)`; серверная валидация.
- Клиент не доверяет своим данным: race/cooldowns проверяются на сервере.

### 7.6 События и тики

| Событие | Назначение |
|---|---|
| `RegisterCapabilitiesEvent` | токен RaceData |
| `AttachCapabilitiesEvent<Entity>` | provider для Player |
| `PlayerEvent.Clone` | копирование cap, сброс Кольца |
| `PlayerEvent.PlayerLoggedInEvent` | sync, первый вход, применить пассивки |
| `PlayerEvent.PlayerRespawnEvent` | sync, применить пассивки |
| `PlayerEvent.PlayerLoggedOutEvent` | освободить слуг |
| `PlayerEvent.PlayerChangedDimensionEvent` | освободить слуг |
| `TickEvent.PlayerTickEvent` | пассивки (каждые 10 тиков), Кольцо (каждые 20), слух (каждые 20), расовые эффекты (каждые 20) |
| `EntityEvent.Size` | размер Тролля/Bear Form |
| `LivingHurtEvent` | условные бонусы урона артефактов; защита owner↔servant и servant↔servant |
| `LivingDeathEvent` | освободить слуг, сброс Кольца |
| `PlayerInteractEvent.RightClickItem/RightClickBlock/EntityInteract` | активки чужих предметов, подчинение |
| `ItemTooltipEvent` | тултипы артефактов |
| `AddReloadListenerEvent` | ArtifactReloadListener |
| `RegisterCommandsEvent` | /race, /arda |
| `ServerTickEvent` | DominionManager |
| `EntityJoinLevelEvent` | восстановление команды/persistence слуг |
| `RegisterGuiOverlaysEvent` (client) | HUD |
| `RegisterKeyMappingsEvent` (client) | клавиша R |
| `RenderPlayerEvent.Pre` (client) | визуальный масштаб Тролля/Bear |
| `ClientTickEvent` | опрос клавиши R |

### 7.7 Артефакты: загрузка и применение

1. Сервер стартует → `AddReloadListenerEvent` добавляет `ArtifactReloadListener`.
2. `/reload` или старт → listener читает `data/ardalegacy/artifacts/*.json`, валидирует, складывает в `ArtifactRegistry` (immutable map), логирует пропуски.
3. После reload — `S2CArtifactSync` всем игрокам; при логине — тоже.
4. `ArtifactPassives.tick(ServerPlayer)` каждые 10 тиков:
   - собрать `Set<ResourceLocation>` предметов в scope (main/offhand/Curios/inventory);
   - для каждого определения применить/обновить:
     - attribute modifiers — diff add/remove (UUID = nameUUIDFromBytes);
     - effects — `addEffect(new MobEffectInstance(..., 40, amp, true, false))` только если текущий слабее/скоро истекает (избегать спама);
     - `conditional` — сохранить в per-player set для `LivingHurtEvent`.
5. `ArtifactActivation.onRightClick(...)`:
   - найти определение для held item;
   - проверить `artifactActivesEnabled`, кулдаун (gameTime), расу;
   - вычислить `effectMultiplier` (favored), `cooldownMultiplier` (favored + config);
   - вызвать `AbilityRegistry.get(id).execute(ctx)`;
   - записать КД, action bar, звук/частицы;
   - вернуть `true` → событие отменить.
6. `LivingHurtEvent`: если attacker — игрок, добавить `conditional` бонусы к `event.setAmount(...)`. Не трогать, если урон 0/отменён.
7. Тултипы: `ItemTooltipEvent` — если есть определение, добавить строки (пассив/актив/CD/favored); для своих предметов — то же + статус Кольца.

### 7.8 Подчинение: данные и AI

- `DominionData` хранится в `server.overworld().getDataStorage().computeIfAbsent(...)`.
- `DominationManager.tick(ServerLevel overworld)` каждые 10 тиков:
  - пройти по записям; удалить истёкшие/мёртвые/оффлайн (оффлайн-владелец → освободить);
  - для каждого слуги в загруженном чанке и том же измерении (владелец онлайн):
    - если далеко (>24) — телепорт рядом с владельцем (безопасная позиция);
    - цель: `owner.getLastHurtByMob()`, `owner.getLastHurtMob()`, иначе ближайший `Monster` в радиусе 16 (не из команды, не игрок при `pvp=false`);
    - `mob.setTarget(target)`, `mob.getNavigation().moveTo(...)`.
- Команда: `Scoreboard.addPlayerTeam(teamName)`, `setAllowFriendlyFire(false)`, `setColor(DARK_RED)`, `addPlayerToTeam(mob.getStringUUID(), team)`. **Владелец в команду не добавляется** — иначе его выбьет из существующей команды.
- Защита владельца и слуг: `LivingHurtEvent` отменяет урон servant→owner, servant→servant и owner→own servant; источник снаряда проверяется через `source.getEntity()`. AI дополнительно не выбирает владельца/союзников целью.
- `EntityJoinLevelEvent`: если UUID в DominionData — восстановить команду/persistence.
- Освобождение: убрать из команды, `setTarget(null)`, `getNavigation().stop()`, убрать запись; если команда пуста — удалить.
- Владелец оффлайн/сменил измерение/умер → все его слуги освобождаются; оффлайн-записи удаляются при ближайшем тике.
- Ограничения: только `Mob`, не боссы, не чужие питомцы, max 5; конфиг.

### 7.9 Тролль и Беорнинг (визуал)

- `EntityEvent.Size`: если раса `troll` — `event.setNewSize(event.getNewSize().scale(trollSizeScale))`, `event.setNewEyeHeight(event.getNewEyeHeight() * trollSizeScale)`. Для Bear Form — scale 1.15 на время.
- Раса и Bear Form удалённых игроков синхронизируются широковещательным `S2CPlayerRaceSync`; клиент пишет их в `RaceData` соответствующего игрока, поэтому размер/рендер работают у всех, а не только у владельца.
- `RenderPlayerEvent.Pre` (client): если Тролль/Bear — `poseStack.scale(scale, scale, scale)`. Проверить визуально; при проблемах — оставить только хитбокс/камеру и баффы (non-goal полная модель).
- Тролль: днём под небом — Weakness I + Slowness I (обновление каждые 40 тиков, конфиг).
- Bear Form: Strength II, Resistance II, Slowness I; при ударе — дополнительный отброс (`LivingHurtEvent`/`AttackEntityEvent`); коричневые частицы, звук рёва; размер ×1.15.

### 7.10 Ассеты и локализация

- `tools/generate_textures.py` — наш скрипт: генерирует 16×16 PNG для предметов (ring, palantir, mithril, lembas, phial, codex), 12 иконок рас (16×16), слой брони 64×32 (mithril_layer_1/2). Использовать Pillow, если есть; иначе raw PNG через zlib.
- Модели: `item/generated`, для брони — `item/generated` + `ArmorItem` (1.20.1 сам берёт слой).
- Звуки/частицы — ванильные.
- Локализация: `en_us.json`, `ru_ru.json` — все предметы, расы, способности, тултипы, HUD, экран, команды, конфиг. Ключи вида `race.ardalegacy.maia`, `race.ardalegacy.maia.desc`, `artifact.ardalegacy.narcil`, `ability.ardalegacy.holy_nova`, `hud.ardalegacy.*`.
- Никаких ассетов из Legendarium/Middle-earth; только наши сгенерированные.

### 7.11 Производительность и безопасность

- Пассивки — раз в 10 тиков; слух — раз в 20; инвентарь — раз в 20; Dominion — раз в 10. Никаких `getEntities` каждый тик.
- Лимиты: 12 сущностей для слуха, 5 слуг, 8 целей для AoE.
- Все операции — на сервере; клиент только рисует HUD/экран и отправляет намерения.
- Проверка расстояния/видимости для способностей; никаких чанковых загрузок.
- Не отменять события, если способность не сработала.
- Обработка отсутствия Legendarium/Curios: `ModList`, `ForgeRegistries.ITEMS.getValue` → null → skip.
- Логи: INFO при загрузке (сколько артефактов), WARN при пропусках, ERROR при битом JSON.

### 7.12 Обработка ошибок

| Ситуация | Поведение |
|---|---|
| Legendarium не установлен | артефакты пропускаются; `/arda artifacts` сообщает; расы/Кольцо работают |
| Предмет из JSON отсутствует | WARN, запись пропускается |
| Битый JSON | ERROR, запись пропускается, остальные грузятся |
| Curios не установлен | `CuriosCompat` не загружается, слоты не сканируются |
| Игрок без расы жмёт R/Кольцо | сообщение, способность не тратится |
| Сервер без клиента мода | стандартный Forge displayTest (клиент обязателен) |

---

## 8. Баланс и значения по умолчанию

- Расовые пассивки: см. 6.1. Значения умеренные, чтобы не ломать vanilla early game; Кольцо — сильный late-game артефакт.
- Favored-раса: КД ×0.8, эффект ×1.2 — заметно, но не обязательно.
- Кольцо Майар: Strength III + +6 урона + Resistance II — очень сильно; компенсируется тем, что Кольцо одно и его надо найти/получить.
- Подчинение: 5 мобов × 5 минут, PvP off по умолчанию; боссы иммунны.
- Слух: 24 блока, 12 целей, только мобы по умолчанию.
- Все множители — в конфиге, чтобы пользователь мог подкрутить.

---

## 9. Тестирование и верификация

### 9.1 Сборка

- `./gradlew build --no-daemon` (JDK 17) — чистая сборка.
- Проверить jar: `mods.toml`, `pack.mcmeta`, все JSON, текстуры, lang.
- `./gradlew runServer` (с EULA) — сервер стартует без Legendarium и с ним.

### 9.2 HeadlessMc / тестовый инстанс

- Создать отдельный тестовый профиль/инстанс Forge 1.20.1 (не трогать сборки пользователя).
- Установить: наш jar, Legendarium 23.12.29, Curios 5.14.1 (для проверки интеграции).
- Сценарии:
  1. Первый вход → экран расы; выбрать каждую из 12; проверить пассивки (HP, скорость, Haste, Night Vision) и активку R.
  2. Кольцо: выдать, включить; Майар — баффы, аура, подчинение; Человек — невидимость/скорость/слух.
  3. Подчинение: заспавнить зомби/скелета, Shift+ПКМ, проверить follow/attack, лимит 5, таймер, освобождение, босс-иммунитет.
  4. Артефакты: `/arda artifacts` = 54; выдать 10 разных, проверить пассив/актив/тултип/КД; favored-раса.
  5. Свои предметы: рецепты, броня, лембас, фиал, палантир, кодекс.
  6. Без Legendarium: мод грузится, артефакты пропущены, расы/Кольцо работают.
  7. Без Curios: мод грузится, пассивки из рук работают.
  8. `/reload` — артефакты перечитываются, клиент получает sync.
- Фиксировать: лог сервера/клиента, отсутствие ERROR, скриншоты HUD/экрана (если HeadlessMc позволяет).

### 9.3 Ручная проверка (Prism)

- Отдельный **чистый** Prism-инстанс Forge 1.20.1 (наш мод + Legendarium + Curios). Существующие сборки пользователя не изменяем и не тестируем в них в рамках v1.
- Чек-лист: экран расы, HUD, Кольцо, подчинение, 54 артефакта, Curios, ru/en.

### 9.4 Критерии готовности

- Сборка без ошибок; jar запускается на Forge 1.20.1.
- Все 12 рас работают: пассивка + активка + HUD.
- Все 54 артефакта загружены и имеют уникальную активку; выборочно проверены 15+.
- Кольцо: оба режима, подчинение, слух, освобождение.
- Свои предметы: 6 штук, рецепты, креативная вкладка.
- Нет ERROR в логах в тестовых сценариях.
- RU/EN локализация без пропущенных ключей.
- Работает без Legendarium и без Curios.

---

## 10. Риски и митигация

| Риск | Вероятность | Митигация |
|---|---|---|
| 54 JSON с опечатками/пропусками | средняя | валидация при загрузке, `/arda artifacts`, список пропусков, автотест на 54 записи |
| Чужие предметы конфликтуют с ПКМ | средняя | отменять событие только при срабатывании; не трогать интерактивные блоки; конфиг |
| Тролль/Bear визуал выглядит криво | средняя | сначала масштаб хитбокса/камеры; при проблемах — только баффы (non-goal модель) |
| Подчинение ломает AI/лаг | средняя | лимит 5, тик 10, blacklist, PvP off, освобождение при выходе |
| Конфликт атрибутных модификаторов | низкая | уникальные UUID, снятие при смене расы/предмета |
| Curios API сломает сборку | средняя | compileOnly + guarded-класс; fallback без Curios |
| Legendarium обновится и переименует предметы | низкая | JSON по ID + WARN; легко поправить |
| Нет места на диске (11 ГБ) | средняя | использовать кэш Gradle; не качать тяжёлое; чистить `build` при необходимости |
| HeadlessMc не заведётся | средняя | fallback: `runServer` + Prism-инстанс/ручной тест |
| Дисбаланс Кольца | низкая | конфиг-множители, тесты |
| ARR/IP | высокая важность | никаких ассетов/кода из ARR; только ID и свои текстуры; Legendarium пользователь ставит сам |

---

## 11. Вехи

1. **Каркас:** проект, Gradle, `mods.toml`, registries, config, network, capability, команды-заглушки, сборка.  
   *Готово, когда `./gradlew build` проходит и сервер стартует.*
2. **Расы:** 12 рас, пассивки, активки (R), экран выбора, HUD, `/race`, Кольцо (оба режима), Тролль/Bear.  
   *Готово, когда все 12 рас играбельны.*
3. **Артефакты Legendarium:** движок, 30 механик, 54 JSON, тултипы, пассивки/активки, favored-расы.  
   *Готово, когда `/arda artifacts` = 54 и выборочные тесты проходят.*
4. **Подчинение + свои предметы:** Dominion, слух, 6 своих предметов, рецепты, лут, Curios.  
   *Готово, когда Кольцо и свои предметы полностью работают.*
5. **Полировка:** текстуры, иконки, броня, lang ru/en, конфиг, README.  
   *Готово, когда нет пропущенных ключей и ассеты на месте.*
6. **Верификация:** headless/ручные тесты, фиксы, финальный jar + инструкция установки.  
   *Готово, когда критерии 9.4 выполнены.*

---

## 12. Решения, принятые строителем (можно проверить)

1. Название **Arda Legacy**, id `ardalegacy`, пакет `com.fizik.ardalegacy`.
2. Forge 1.20.1-47.3.19, Java 17, official mappings, без Mixin.
3. Ростер 12 рас и их наборы способностей (6.1).
4. Кольцо: Майар vs остальные (6.4).
5. Полная карта 54 предметов и 30 механик (6.7).
6. Свои предметы: Кольцо, Палантир, Мифрильный доспех, Лембас, Фиал, Кодекс (6.8).
7. JSON-датапак + sync клиенту; `/reload` перечитывает.
8. Экран расы при первом входе + `/race` + Кодекс; смена раз в 5 минут.
9. Подчинение: 5 слуг, 5 минут, PvP off, боссы иммунны.
10. Тролль/Bear — масштаб + баффы, без замены модели.
11. RU/EN, свои сгенерированные текстуры, никаких ARR-ассетов.
12. Curios — опционален, compileOnly + guarded.
13. Тестирование через HeadlessMc + отдельный **чистый** тестовый инстанс.
14. Политика ally/enemy — единый `Targeting`: team/питомцы/слуги = ally, `Enemy`-мобы = enemy, игроки бьются только при `pvpAbilities=true`; нейтральные мобы не задеты AoE (6.12).
15. Владелец оффлайн / сменил измерение / умер → слуги освобождаются; «призрачных» слуг нет.
16. Владелец не добавляется в команду слуг; защита owner↔servant и servant↔servant — через `LivingHurtEvent` + фильтр целей AI.
17. Целевой инстанс — чистый профиль; Epic Fight/Expanded Combat/TACZ в v1 не поддерживаются. ПКМ для артефактов, R для расовой активки остаются как в дизайне; клавиши переназначаются стандартными средствами Minecraft.

---

## 13. Что осталось на усмотрение строителя

- Точные имена/иконки рас и способностей (в рамках таблиц).
- Формат экрана расы (2×6, скролл, карточки) — лишь бы 12 рас и описания.
- Точные звуки/частицы для способностей.
- Внутренняя структура классов и названия пакетов (в рамках 7.3).
- Добавление дополнительных своих предметов, если останется время (не в ущерб 54 артефактам).
- JSON-схема может расширяться (новые механики), если сохраняется совместимость.

---

## 14. IP и лицензирование

- **Legendarium** — ARR. Мы не копируем его код, текстуры, модели, звуки. Используем только registry ID предметов и добавляем свои тултипы/эффекты через события. Пользователь устанавливает Legendarium сам.
- **Middle-earth (Fabric 1.21.8)** — ARR. Не копируем ничего; используем только названия рас (принадлежат Толкину) и идею онбординга.
- Все текстуры/иконки/модели — генерируются нашим скриптом.
- Названия предметов/рас/способностей — номинативное использование терминов Толкина; мод некоммерческий, для личного использования.
- Лицензия кода мода — на усмотрение пользователя (по умолчанию All Rights Reserved до решения).

---

## Приложение A. Пример JSON артефакта

```json
{
  "item": "legendarium:weapon_aeglos",
  "display": "artifact.ardalegacy.aeglos",
  "passive": {
    "scope": "held",
    "attributes": [
      {"attribute": "minecraft:generic.attack_damage", "amount": 1.0, "operation": "addition"}
    ],
    "effects": [],
    "conditional": {}
  },
  "active": {
    "ability": "frost_lance",
    "cooldown": 500,
    "params": {"length": 10.0, "damage": 9.0, "slow_ticks": 100}
  },
  "favored_races": ["elf"],
  "lore": "artifact.ardalegacy.aeglos.desc"
}
```

## Приложение B. Формат имён

- `race.ardalegacy.<race>` — название расы.
- `race.ardalegacy.<race>.desc` — описание.
- `race.ardalegacy.<race>.active` — название активки.
- `ability.ardalegacy.<ability>` — название механики.
- `artifact.ardalegacy.<slug>` — название артефакта (если нужен override).
- `artifact.ardalegacy.<slug>.desc` — лор.
- `hud.ardalegacy.race`, `hud.ardalegacy.ready`, `hud.ardalegacy.cooldown`, `hud.ardalegacy.ring.on`, `hud.ardalegacy.ring.off`.
- `screen.ardalegacy.race.title`, `screen.ardalegacy.race.confirm`, `screen.ardalegacy.race.later`, `screen.ardalegacy.race.page`.
- `command.ardalegacy.*`.

## Приложение C. Что проверить в 1.20.1 при реализации

- `EntityEvent.Size` — работает на сервере и клиенте, меняет hitbox и eye height.
- `RenderPlayerEvent.Pre` — масштаб модели не ломает first-person hand.
- `SimpleJsonResourceReloadListener` — читает `data/ardalegacy/artifacts`; проверить на dedicated server.
- `PlayerInteractEvent.RightClickBlock` — не ломать сундуки/двери; проверять `BlockState.use`.
- `Mob.getNavigation().moveTo(Entity, speed)` — следование за владельцем.
- `Scoreboard.addPlayerToTeam(UUID string, team)` — работает для мобов.
- `AttributeModifier` UUID — не конфликтует с другими модами.
- `ItemTooltipEvent` — тултипы для чужих предметов.
- `RegisterGuiOverlaysEvent` — HUD поверх hotbar.
- `SimpleChannel` — sync на логине/респавне.
