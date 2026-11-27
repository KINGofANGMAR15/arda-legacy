#!/usr/bin/env python3
"""Generate vanilla-shaped recipes for the 36 playable-race gear pieces."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "src/main/resources/data/ardalegacy/recipes"
OUT.mkdir(parents=True, exist_ok=True)

SETS = {
    "human": "minecraft:iron_ingot",
    "elf": "minecraft:iron_ingot",
    "hobbit": "minecraft:leather",
    "dwarf": "minecraft:iron_ingot",
    "goblin": "minecraft:iron_ingot",
    "uruk": "minecraft:iron_ingot",
}
PATTERNS = {
    "helmet": ["XXX", "X X"],
    "chestplate": ["X X", "XXX", "XXX"],
    "leggings": ["XXX", "X X", "X X"],
    "boots": ["X X", "X X"],
}
for race, material in SETS.items():
    for kind, pattern in PATTERNS.items():
        item = f"{race}_{kind}"
        data = {
            "type": "minecraft:crafting_shaped",
            "pattern": pattern,
            "key": {"X": {"item": material}},
            "result": {"item": f"ardalegacy:{item}"},
        }
        (OUT / f"{item}.json").write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
    # sword: two material + one stick
    sword = {
        "type": "minecraft:crafting_shaped",
        "pattern": ["X", "X", "S"],
        "key": {
            "X": {"item": material},
            "S": {"item": "minecraft:stick"},
        },
        "result": {"item": f"ardalegacy:{race}_sword"},
    }
    (OUT / f"{race}_sword.json").write_text(json.dumps(sword, indent=2) + "\n", encoding="utf-8")
    # bow: three sticks and three string, vanilla bow shape
    bow = {
        "type": "minecraft:crafting_shaped",
        "pattern": [" #X", "# X", " #X"],
        "key": {
            "#": {"item": "minecraft:stick"},
            "X": {"item": "minecraft:string"},
        },
        "result": {"item": f"ardalegacy:{race}_bow"},
    }
    (OUT / f"{race}_bow.json").write_text(json.dumps(bow, indent=2) + "\n", encoding="utf-8")
print("wrote", len(list(OUT.glob("*.json"))), "gear recipes")
