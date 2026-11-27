#!/usr/bin/env python3
"""Generate Arda Legacy's 16x16 item and race icons with Pillow.

All art is original/procedural; no assets are copied from other mods.
"""
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
TEX = ROOT / "src/main/resources/assets/ardalegacy/textures"
MODELS = ROOT / "src/main/resources/assets/ardalegacy/models/item"


def blank() -> Image.Image:
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def save(image: Image.Image, relative: str) -> None:
    target = TEX / relative
    target.parent.mkdir(parents=True, exist_ok=True)
    image.save(target)


def save_model(item_id: str) -> None:
    target = MODELS / f"{item_id}.json"
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(
        '{"parent":"item/generated","textures":{"layer0":"ardalegacy:item/'
        + item_id + '"}}\n',
        encoding="utf-8")


RING_METALS = {
    "elven": ((208, 220, 232, 255), (118, 136, 154, 255)),
    "dwarf": ((224, 176, 66, 255), (138, 92, 22, 255)),
    "man": ((128, 128, 136, 255), (58, 58, 66, 255)),
}

RINGS = [
    ("nenya", "elven", (159, 232, 255, 255)),
    ("narya", "elven", (255, 107, 74, 255)),
    ("vilya", "elven", (155, 140, 255, 255)),
    ("dwarf_ring_ruby", "dwarf", (210, 43, 43, 255)),
    ("dwarf_ring_sapphire", "dwarf", (43, 89, 210, 255)),
    ("dwarf_ring_emerald", "dwarf", (43, 179, 107, 255)),
    ("dwarf_ring_topaz", "dwarf", (224, 179, 58, 255)),
    ("dwarf_ring_amethyst", "dwarf", (139, 79, 210, 255)),
    ("dwarf_ring_diamond", "dwarf", (191, 247, 255, 255)),
    ("dwarf_ring_garnet", "dwarf", (138, 30, 45, 255)),
    ("man_ring_witch_king", "man", (184, 184, 200, 255)),
    ("man_ring_khamul", "man", (201, 162, 39, 255)),
    ("man_ring_dwar", "man", (138, 90, 43, 255)),
    ("man_ring_ji_indur", "man", (107, 142, 35, 255)),
    ("man_ring_akhorahil", "man", (60, 110, 143, 255)),
    ("man_ring_hoarmurath", "man", (106, 44, 112, 255)),
    ("man_ring_adunaphel", "man", (176, 176, 176, 255)),
    ("man_ring_ren", "man", (74, 74, 74, 255)),
    ("man_ring_uvatha", "man", (139, 58, 58, 255)),
]


def ring_of_power(item_id: str, tier: str, gem) -> None:
    image = blank()
    draw = ImageDraw.Draw(image)
    metal, dark = RING_METALS[tier]
    draw.ellipse((1, 3, 14, 14), outline=metal, width=2)
    draw.ellipse((4, 5, 11, 12), outline=dark, width=1)
    draw.arc((2, 4, 13, 13), 205, 335, fill=(255, 255, 255, 180), width=1)
    if tier == "dwarf":
        draw.polygon([(8, 1), (11, 4), (8, 6), (5, 4)], fill=gem)
        draw.line((8, 2, 8, 5), fill=(255, 255, 255, 190), width=1)
    elif tier == "elven":
        draw.ellipse((6, 1, 10, 5), fill=gem)
        draw.point((7, 2), fill=(255, 255, 255, 255))
    else:
        draw.polygon([(8, 0), (10, 3), (8, 5), (6, 3)], fill=gem)
        draw.point((8, 2), fill=(255, 90, 90, 220))
    save(image, f"item/{item_id}.png")
    save_model(item_id)


def ring() -> None:
    image = blank()
    draw = ImageDraw.Draw(image)
    draw.ellipse((2, 2, 13, 13), outline=(255, 205, 60, 255), width=2)
    draw.ellipse((4, 4, 11, 11), outline=(150, 96, 16, 255), width=1)
    draw.point((5, 5), fill=(255, 255, 220, 255))
    draw.point((6, 4), fill=(255, 255, 220, 255))
    save(image, "item/one_ring.png")


def codex() -> None:
    image = blank()
    draw = ImageDraw.Draw(image)
    draw.rectangle((3, 2, 12, 14), fill=(104, 63, 28, 255))
    draw.rectangle((4, 3, 11, 13), fill=(228, 212, 176, 255))
    draw.rectangle((3, 2, 4, 14), fill=(70, 40, 16, 255))
    draw.rectangle((10, 5, 12, 11), fill=(255, 204, 60, 255))
    draw.rectangle((10, 7, 13, 9), fill=(255, 226, 120, 255))
    save(image, "item/race_codex.png")


def star(draw: ImageDraw.ImageDraw, color) -> None:
    points = [(8, 1), (10, 6), (15, 6), (11, 9), (13, 14),
              (8, 11), (3, 14), (5, 9), (1, 6), (6, 6)]
    draw.polygon(points, fill=color)


def leaf(draw: ImageDraw.ImageDraw, color) -> None:
    draw.ellipse((3, 2, 12, 13), fill=color)
    draw.line((5, 12, 11, 4), fill=(20, 60, 30, 255), width=1)


def anvil(draw: ImageDraw.ImageDraw, color) -> None:
    draw.polygon([(2, 4), (14, 4), (11, 7), (9, 7), (9, 12),
                  (7, 12), (7, 7), (5, 7)], fill=color)


def pipe(draw: ImageDraw.ImageDraw, color) -> None:
    draw.line((3, 12, 11, 4), fill=color, width=2)
    draw.ellipse((1, 10, 5, 14), fill=color)
    draw.point((12, 3), fill=(220, 220, 220, 255))
    draw.point((13, 2), fill=(220, 220, 220, 255))


def sword(draw: ImageDraw.ImageDraw, color) -> None:
    draw.line((3, 13, 12, 4), fill=color, width=2)
    draw.line((8, 3, 12, 7), fill=color, width=2)
    draw.line((3, 10, 6, 13), fill=color, width=2)


def eye(draw: ImageDraw.ImageDraw, color) -> None:
    draw.ellipse((2, 5, 13, 11), outline=color, width=1)
    draw.ellipse((6, 6, 10, 10), fill=color)


def dagger(draw: ImageDraw.ImageDraw, color) -> None:
    draw.line((4, 12, 11, 5), fill=color, width=2)
    draw.line((9, 4, 12, 7), fill=color, width=1)


def paw(draw: ImageDraw.ImageDraw, color) -> None:
    draw.ellipse((5, 7, 11, 13), fill=color)
    draw.ellipse((2, 4, 6, 8), fill=color)
    draw.ellipse((6, 2, 10, 6), fill=color)
    draw.ellipse((10, 4, 14, 8), fill=color)


def mountain(draw: ImageDraw.ImageDraw, color) -> None:
    draw.polygon([(1, 14), (5, 4), (8, 9), (11, 5), (15, 14)], fill=color)
    draw.polygon([(5, 4), (7, 8), (3, 8)], fill=(240, 240, 240, 255))


def half_elf(draw: ImageDraw.ImageDraw, color) -> None:
    leaf(draw, color)
    star(draw, (230, 240, 255, 255))


RACES = {
    "maia": ((34, 48, 110, 255), (255, 214, 90, 255), star),
    "human": ((70, 70, 80, 255), (230, 230, 240, 255), sword),
    "elf": ((20, 74, 42, 255), (120, 230, 150, 255), leaf),
    "dwarf": ((80, 50, 30, 255), (190, 180, 170, 255), anvil),
    "hobbit": ((78, 58, 24, 255), (210, 170, 90, 255), pipe),
    "orc": ((64, 18, 18, 255), (230, 60, 60, 255), eye),
    "uruk": ((48, 12, 12, 255), (160, 30, 30, 255), sword),
    "goblin": ((30, 60, 20, 255), (120, 220, 90, 255), dagger),
    "snaga": ((76, 66, 20, 255), (230, 210, 90, 255), dagger),
    "beorning": ((74, 48, 20, 255), (200, 150, 90, 255), paw),
    "half_elf": ((20, 66, 60, 255), (120, 220, 210, 255), half_elf),
    "troll": ((60, 60, 60, 255), (170, 170, 170, 255), mountain),
}


def main() -> None:
    ring()
    codex()
    for item_id, tier, gem in RINGS:
        ring_of_power(item_id, tier, gem)
    for race, (bg, fg, symbol) in RACES.items():
        image = blank()
        draw = ImageDraw.Draw(image)
        draw.ellipse((0, 0, 15, 15), fill=bg)
        symbol(draw, fg)
        save(image, f"gui/races/{race}.png")


if __name__ == "__main__":
    main()
