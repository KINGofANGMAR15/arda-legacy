#!/usr/bin/env python3
"""Generate original 16x16 gear icons, 64x32 armor layers and item models."""
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/ardalegacy"
TEX = ASSETS / "textures"
MODELS = ASSETS / "models/item"

SETS = {
    "human": (0x9A7B4F, 0xD8C6A1),
    "elf": (0x8FC7A8, 0xE8F2EE),
    "hobbit": (0x9C7B3A, 0xC8A85A),
    "dwarf": (0x8A5A32, 0xC9A15E),
    "goblin": (0x5E7D3A, 0x9FB56A),
    "uruk": (0x5B2626, 0x9A5A4A),
    "nazgul": (0x1C1C22, 0x555566),
    "sauron": (0x2B2B33, 0x8A1E1E),
}
PREFIX = {"nazgul": "nazgul", "sauron": "sauron"}


def blank(size=(16, 16)):
    return Image.new("RGBA", size, (0, 0, 0, 0))


def rgb(value):
    return ((value >> 16) & 255, (value >> 8) & 255, value & 255, 255)


def darker(value, amount=0.55):
    return (int(((value >> 16) & 255) * amount),
            int(((value >> 8) & 255) * amount),
            int((value & 255) * amount), 255)


def save_model(item_id: str) -> None:
    MODELS.mkdir(parents=True, exist_ok=True)
    (MODELS / f"{item_id}.json").write_text(
        '{"parent":"item/generated","textures":{"layer0":"ardalegacy:item/'
        + item_id + '"}}\n', encoding="utf-8")


def icon(kind: str, base: int, accent: int) -> Image.Image:
    image = blank()
    d = ImageDraw.Draw(image)
    b, a = rgb(base), rgb(accent)
    dark = darker(base, 0.5)
    if kind == "helmet":
        d.ellipse((3, 3, 12, 13), fill=b, outline=dark)
        d.rectangle((4, 9, 11, 12), fill=b)
        d.rectangle((5, 9, 10, 10), fill=(20, 20, 25, 255))
        d.line((4, 6, 11, 6), fill=a)
    elif kind == "chestplate":
        d.rectangle((4, 4, 11, 13), fill=b, outline=dark)
        d.rectangle((1, 4, 4, 8), fill=b)
        d.rectangle((11, 4, 14, 8), fill=b)
        d.line((6, 5, 6, 12), fill=a)
        d.line((9, 5, 9, 12), fill=a)
    elif kind == "leggings":
        d.rectangle((4, 3, 7, 14), fill=b, outline=dark)
        d.rectangle((9, 3, 12, 14), fill=b, outline=dark)
        d.rectangle((4, 3, 12, 6), fill=b)
        d.line((4, 5, 12, 5), fill=a)
    elif kind == "boots":
        d.rectangle((3, 8, 6, 14), fill=b, outline=dark)
        d.rectangle((9, 8, 12, 14), fill=b, outline=dark)
        d.rectangle((2, 12, 7, 14), fill=b)
        d.rectangle((9, 12, 14, 14), fill=b)
        d.line((3, 9, 6, 9), fill=a)
    elif kind == "sword":
        d.line((4, 12, 12, 3), fill=b, width=2)
        d.line((11, 2, 13, 4), fill=a, width=2)
        d.line((4, 9, 8, 13), fill=a, width=2)
        d.line((3, 13, 4, 12), fill=dark, width=2)
    elif kind == "bow":
        d.arc((3, 1, 13, 15), 270, 90, fill=b, width=2)
        d.line((11, 2, 11, 14), fill=a, width=1)
        d.line((5, 7, 11, 8), fill=a, width=1)
        d.line((5, 8, 11, 9), fill=a, width=1)
    return image


def armor_layer(base: int, accent: int) -> Image.Image:
    image = Image.new("RGBA", (64, 32), rgb(base))
    d = ImageDraw.Draw(image)
    a = rgb(accent)
    dark = darker(base, 0.6)
    # Universal armour-layer trim; the vanilla model samples only its own UV
    # islands, so a coloured sheet with trim gives a clean solid-colour set.
    for y in (0, 8, 16, 24, 31):
        d.line((0, y, 63, y), fill=dark)
    for x in (0, 8, 16, 24, 32, 40, 48, 56):
        d.line((x, 0, x, 31), fill=dark)
    d.rectangle((4, 4, 12, 7), outline=a)
    d.rectangle((20, 4, 28, 7), outline=a)
    d.rectangle((36, 4, 44, 7), outline=a)
    d.rectangle((52, 4, 60, 7), outline=a)
    d.rectangle((6, 20, 14, 27), outline=a)
    d.rectangle((22, 20, 30, 27), outline=a)
    d.rectangle((38, 20, 46, 27), outline=a)
    d.rectangle((54, 20, 62, 27), outline=a)
    return image


def generated_ids() -> list[tuple[str, str, int, int]]:
    result = []
    for set_id, (base, accent) in SETS.items():
        kinds = ["helmet", "chestplate", "leggings", "boots"]
        if set_id == "nazgul":
            kinds = ["helmet", "chestplate"]
        elif set_id == "sauron":
            kinds = ["helmet", "chestplate", "leggings", "boots"]
        else:
            kinds += ["sword", "bow"]
        for kind in kinds:
            if set_id == "nazgul" and kind == "helmet":
                item_id = "nazgul_hood"
            elif set_id == "nazgul" and kind == "chestplate":
                item_id = "nazgul_cloak"
            else:
                item_id = f"{set_id}_{kind}"
            result.append((item_id, kind, base, accent))
    return result


def main() -> None:
    for item_id, kind, base, accent in generated_ids():
        image = icon(kind, base, accent)
        target = TEX / "item" / f"{item_id}.png"
        target.parent.mkdir(parents=True, exist_ok=True)
        image.save(target)
        save_model(item_id)
    armor_root = TEX / "models/armor"
    armor_root.mkdir(parents=True, exist_ok=True)
    for set_id, (base, accent) in SETS.items():
        for layer in (1, 2):
            armor_layer(base, accent).save(armor_root / f"{set_id}_layer_{layer}.png")

    entity = TEX / "entity"
    entity.mkdir(parents=True, exist_ok=True)
    Image.new("RGBA", (64, 64), (8, 8, 12, 255)).save(entity / "nazgul_black.png")
    Image.new("RGBA", (16, 16), (255, 255, 255, 255)).save(entity / "ring_band.png")
    print(f"generated {len(generated_ids())} gear icons/models, "
          f"{len(SETS) * 2} armor layers and nazgul_black.png")


if __name__ == "__main__":
    main()
