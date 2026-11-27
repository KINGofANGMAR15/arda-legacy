#!/usr/bin/env python3
"""Generate data/ardalegacy/artifacts.json for the Legendarium integration.

The table mirrors docs/PLAN_2.0.md section 6.3.  Run from the project root:
    python3 tools/gen_artifacts.py
"""

from __future__ import annotations

import json
from pathlib import Path

ABILITY_COOLDOWNS = {
    "holy_nova": 30,
    "fire_nova": 30,
    "frost_nova": 30,
    "lightning": 25,
    "ground_slam": 25,
    "whirlwind": 25,
    "dash": 20,
    "shield": 35,
    "heal": 40,
    "fear": 35,
    "rally": 40,
    "arrow_rain": 30,
    "stealth": 45,
    "lifesteal": 45,
    "poison": 30,
    "stone_skin": 45,
    "beast_call": 60,
    "arcane": 25,
    "greed": 60,
    "light_of_trees": 300,
}

# (id, ability, favoured, passive dict)
ARTIFACTS = [
    ("weapon_acharn", "ground_slam", "dwarf", {"attack": 1}),
    ("weapon_aeglos", "frost_nova", "elf", {"attack": 1, "slow_falling": True}),
    ("weapon_alatar", "arcane", "istari", {"max_health": 2}),
    ("weapon_angrist", "dash", "dwarf", {"attack_speed": 0.5}),
    ("weapon_anguirel", "lifesteal", "human", {"attack": 1, "lifesteal": 0.1}),
    ("weapon_aranruth", "holy_nova", "elf", {"attack": 1}),
    ("weapon_azog", "ground_slam", "uruk", {"attack": 2}),
    ("weapon_balin", "whirlwind", "dwarf", {"armor": 1}),
    ("weapon_barazanthual", "ground_slam", "dwarf", {"armor": 2}),
    ("weapon_bolg", "ground_slam", "goblin", {"attack": 1, "max_health": 2}),
    ("weapon_boromir", "rally", "human", {"attack": 1}),
    ("weapon_celeborn", "frost_nova", "elf", {"attack": 1}),
    ("weapon_dagmor", "poison", "human", {"attack": 1}),
    ("weapon_dain", "ground_slam", "dwarf", {"armor": 2}),
    ("weapon_denethor", "shield", "human", {"max_health": 2}),
    ("weapon_dori", "whirlwind", "dwarf", {"armor": 1}),
    ("weapon_dramborleg", "whirlwind", "human", {"attack": 1}),
    ("weapon_durin", "ground_slam", "dwarf", {"haste": True}),
    ("weapon_dwalin", "whirlwind", "dwarf", {"attack": 1}),
    ("weapon_eothain", "rally", "human", {"movement_speed": 0.05}),
    ("weapon_eowyn", "rally", "human", {"attack": 1}),
    ("weapon_faramir", "shield", "human", {"attack": 1}),
    ("weapon_gamling", "rally", "human", {"movement_speed": 0.05}),
    ("weapon_gimli", "whirlwind", "dwarf", {"armor": 2}),
    ("weapon_girion", "arrow_rain", "human", {"attack": 1}),
    ("weapon_goblinking", "arcane", "goblin", {"attack": 1}),
    ("weapon_gorbag", "poison", "goblin", {"attack_speed": 0.5}),
    ("weapon_gothmog", "fear", "uruk", {"attack": 2}),
    ("weapon_grima", "stealth", "human", {"luck": 1}),
    ("weapon_gurthang", "lifesteal", "human", {"attack": 1}),
    ("weapon_guthwine", "holy_nova", "human", {"attack": 1}),
    ("weapon_hadhafang", "dash", "elf", {"movement_speed": 0.05}),
    ("weapon_herugrim", "rally", "human", {"attack": 1}),
    ("weapon_khamul", "fear", "nazgul", {"attack": 1, "night_vision": True}),
    ("weapon_kili", "dash", "dwarf", {"attack": 1}),
    ("weapon_legolas", "arrow_rain", "elf", {"movement_speed": 0.05}),
    ("weapon_melkor", "fire_nova", "dark_lord", {"attack": 3, "movement_speed": -0.05}),
    ("weapon_mouthofsauron", "fear", "human", {"attack": 2}),
    ("weapon_narcil", "holy_nova", "human", {"attack": 2, "armor": 1}),
    ("weapon_nazgul", "fear", "nazgul", {"attack": 1, "lifesteal": 0.1}),
    ("weapon_orcrist", "dash", "elf", {"attack": 1}),
    ("weapon_pallando", "arcane", "istari", {"max_health": 2}),
    ("weapon_radagast", "beast_call", "istari", {"max_health": 1, "animal_friend": True}),
    ("weapon_saruman", "lightning", "istari", {"attack": 2}),
    ("weapon_shagrat", "poison", "goblin", {"attack": 1}),
    ("weapon_thorin", "whirlwind", "dwarf", {"armor": 2}),
    ("weapon_thorondun", "holy_nova", "human", {"attack": 1}),
    ("weapon_thrain", "whirlwind", "dwarf", {"armor": 1}),
    ("weapon_thranduil", "frost_nova", "elf", {"attack": 1}),
    ("weapon_thror", "whirlwind", "dwarf", {"armor": 1}),
    ("weapon_urfael", "dash", "elf", {"attack_speed": 0.5}),
    ("weapon_witchking", "fear", "nazgul", {"attack": 2, "night_vision": True}),
    ("arkenstone", "greed", "dwarf", {"luck": 2, "haste": True}),
    ("silmaril", "light_of_trees", "elf", {
        "max_health": 4,
        "night_vision": True,
        "undead_aura": True,
    }),
]


def main() -> None:
    entries = []
    for item_id, ability, favoured, passive in ARTIFACTS:
        entries.append({
            "item": f"legendarium:{item_id}",
            "ability": ability,
            "cooldown": ABILITY_COOLDOWNS[ability],
            "favored": favoured,
            "passive": passive,
        })
    target = Path("src/main/resources/data/ardalegacy/artifacts.json")
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps({"artifacts": entries}, indent=2) + "\n", encoding="utf-8")
    print(f"wrote {len(entries)} artifacts to {target}")


if __name__ == "__main__":
    main()
