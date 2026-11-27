#!/usr/bin/env python3
"""Generate the Morgul blade icon and model (original pixel art)."""
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
TEX = ROOT / "src/main/resources/assets/ardalegacy/textures/item"
MODELS = ROOT / "src/main/resources/assets/ardalegacy/models/item"

image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
draw = ImageDraw.Draw(image)
# dark, curved blade
draw.line((4, 13, 12, 3), fill=(36, 52, 38, 255), width=3)
draw.line((5, 12, 12, 4), fill=(74, 104, 66, 255), width=1)
draw.line((3, 14, 6, 11), fill=(92, 64, 28, 255), width=2)
draw.line((2, 13, 5, 10), fill=(196, 164, 84, 255), width=1)
# sickly green edge and pommel
draw.point((11, 3), fill=(154, 255, 166, 255))
draw.point((12, 4), fill=(100, 220, 118, 255))
draw.point((3, 14), fill=(120, 24, 32, 255))
image.save(TEX / "morgul_blade.png")
(MODELS / "morgul_blade.json").write_text(
    '{"parent":"item/generated","textures":{"layer0":"ardalegacy:item/morgul_blade"}}',
    encoding="utf-8")
print("wrote morgul_blade.png and model")
