#!/usr/bin/env python3
"""
Generate placeholder textures for exthermal assets by scanning model JSONs.
- Finds all models under assets/exthermal/models/block and models/item
- Resolves texture paths that use the exthermal namespace (e.g., exthermal:block/foo)
- Creates missing PNGs under assets/exthermal/textures/(block|item)/
- Also scans Java sources for GUI textures referenced via ResourceLocation
  (e.g., ResourceLocation.fromNamespaceAndPath(ExThermal.MODID, "textures/gui/pulverizer.png")
   or "exthermal:textures/gui/sieve.png") and creates placeholders under
  assets/exthermal/textures/gui/ with a default size matching vanilla container
  backgrounds (176x166).

Usage:
  py tools/gen_placeholders.py [--force] [--size 16] [--gui-width 176] [--gui-height 166]

Requires:
  Pillow (PIL)
  Install: py -m pip install pillow
"""
import argparse
import json
import os
import re
import sys
import hashlib
from pathlib import Path
import random
import math

try:
    from PIL import Image, ImageDraw
except Exception as e:
    print("Pillow is required. Install with: py -m pip install pillow", file=sys.stderr)
    raise

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src" / "main" / "resources" / "assets" / "exthermal"
MODELS_BLOCK = ASSETS / "models" / "block"
MODELS_ITEM = ASSETS / "models" / "item"
TEXTURES_BLOCK = ASSETS / "textures" / "block"
TEXTURES_ITEM = ASSETS / "textures" / "item"
TEXTURES_GUI = ASSETS / "textures" / "gui"
JAVA_SRC = ROOT / "src" / "main" / "java"

# exthermal namespace only
EX_NS = "exthermal"
# Matches texture strings like:
#   exthermal:block/foo
#   exthermal:item/bar
#   exthermal:gui/pulverizer
TEX_RE = re.compile(r"^(?:(?P<ns>[a-z0-9_\-]+):)?(?P<kind>block|item|gui)/(?P<name>[a-z0-9_\-/.]+)$")

# GUI regexes in Java sources
RE_GUI_FROM_NS = re.compile(
    r"ResourceLocation\.fromNamespaceAndPath\(\s*ExThermal\.MODID\s*,\s*\"textures/gui/([a-z0-9_\-./]+?\.png)\"\s*\)")
# new ResourceLocation(ExThermal.MODID, "textures/gui/...png")
RE_GUI_NEW_MODID = re.compile(
    r"new\s+ResourceLocation\(\s*ExThermal\.MODID\s*,\s*\"textures/gui/([a-z0-9_\-./]+?\.png)\"\s*\)")
RE_GUI_PARSE = re.compile(r"ResourceLocation\.parse\(\s*\"exthermal:textures/gui/([a-z0-9_\-./]+?\.png)\"\s*\)")
RE_GUI_NEW = re.compile(r"new\s+ResourceLocation\(\s*\"exthermal\"\s*,\s*\"textures/gui/([a-z0-9_\-./]+?\.png)\"\s*\)")


def parse_args():
    ap = argparse.ArgumentParser()
    ap.add_argument("--force", action="store_true", help="Overwrite existing textures")
    ap.add_argument("--size", type=int, default=16, help="Texture size (square), default 16")
    ap.add_argument("--gui-width", type=int, default=176, help="GUI texture width, default 176")
    ap.add_argument("--gui-height", type=int, default=166, help="GUI texture height, default 166")
    ap.add_argument("--only", action="append", help="Only generate textures whose filename contains this substring (can repeat)")
    return ap.parse_args()


def iter_model_files():
    for d in (MODELS_BLOCK, MODELS_ITEM):
        if not d.exists():
            continue
        for p in sorted(d.glob("*.json")):
            yield p


def iter_java_files():
    if not JAVA_SRC.exists():
        return
    for p in sorted(JAVA_SRC.rglob("*.java")):
        yield p


def textures_from_model(p: Path):
    try:
        data = json.loads(p.read_text(encoding="utf-8"))
    except Exception:
        return []

    tex_values = []
    if isinstance(data, dict):
        textures = data.get("textures") or {}
        if isinstance(textures, dict):
            for v in textures.values():
                if isinstance(v, str):
                    tex_values.append(v)
    return tex_values


def target_png_for(tex_path: str) -> Path | None:
    m = TEX_RE.match(tex_path)
    if not m:
        return None
    ns = m.group("ns") or "minecraft"
    if ns != EX_NS:
        return None
    kind = m.group("kind")
    name = m.group("name").split("/")[-1]
    if kind == "block":
        return TEXTURES_BLOCK / f"{name}.png"
    if kind == "item":
        return TEXTURES_ITEM / f"{name}.png"
    if kind == "gui":
        # Allow model-time discovery (rare), typically unused; prefer Java scan.
        return TEXTURES_GUI / f"{name}.png"
    return None


def hashed_color(name: str) -> tuple[int, int, int]:
    h = hashlib.sha256(name.encode("utf-8")).digest()
    # Favor brighter colors
    r, g, b = h[0], h[1], h[2]
    r = 128 + (r // 2)
    g = 128 + (g // 2)
    b = 128 + (b // 2)
    return (r, g, b)


def generate_png(png_path: Path, size: int):
    """Fallback generic square texture (kept for non-exthermal or unknown use)."""
    base = png_path.stem
    color = hashed_color(base)
    img = Image.new("RGBA", (size, size), color + (255,))
    drw = ImageDraw.Draw(img)

    stripe_col = (255, 255, 255, 80)
    for x in range(-size, size * 2, max(4, size // 4)):
        drw.line([(x, 0), (x + size // 2, size)], fill=stripe_col, width=1)

    drw.rectangle([0, 0, size - 1, size - 1], outline=(0, 0, 0, 180))

    png_path.parent.mkdir(parents=True, exist_ok=True)
    img.save(png_path)


def _adjust(c: tuple[int, int, int], df: int) -> tuple[int, int, int]:
    r, g, b = c
    return (max(0, min(255, r + df)), max(0, min(255, g + df)), max(0, min(255, b + df)))


def generate_item_png(png_path: Path, size: int):
    base = png_path.stem
    bg = (0, 0, 0, 0)  # transparent background so items aren't square blocks
    img = Image.new("RGBA", (size, size), bg)
    drw = ImageDraw.Draw(img)

    color = hashed_color(base)
    dark = _adjust(color, -40)
    light = _adjust(color, +40)

    def mat_accent(name: str) -> tuple[int, int, int]:
        name = name.lower()
        if "copper" in name:
            return (198, 125, 80)
        if "tin" in name:
            return (170, 190, 205)
        if "invar" in name:
            return (150, 160, 165)
        if "signalum" in name:
            return (235, 105, 60)
        if "enderium" in name:
            return (70, 180, 170)
        return _adjust(color, +20)

    if base.startswith("hammer_"):
        # Improved hammer: diagonal wood handle + metallic head with accent cap
        wood_dark = (110, 70, 35)
        wood_light = (160, 110, 60)
        metal = (180, 185, 190)
        accent = mat_accent(base)

        # Handle (thicker, slight highlight)
        path = [(3, size - 3), (size - 10, 7)]
        drw.line(path, fill=wood_dark + (255,), width=4)
        drw.line([(p[0], p[1] - 1) for p in path], fill=wood_light + (220,), width=1)

        # Head (T shape)
        hx, hy = size - 10, 6
        # main block
        drw.rectangle([hx - 1, hy - 3, hx + 5, hy + 2], fill=metal + (255,), outline=(50, 50, 50, 255))
        # peen/claw hint
        drw.rectangle([hx + 4, hy - 2, hx + 6, hy + 1], fill=_adjust(metal, -10) + (255,), outline=(40, 40, 40, 255))
        # accent cap
        drw.rectangle([hx - 2, hy - 2, hx - 1, hy + 1], fill=accent + (255,), outline=(30, 30, 30, 255))
    elif "mesh" in base:
        # Frame
        drw.rectangle([1, 1, size - 2, size - 2], outline=color + (255,), width=2)
        # Grid
        step = max(2, size // 6)
        grid_col = light + (180,)
        for x in range(3, size - 2, step):
            drw.line([(x, 2), (x, size - 3)], fill=grid_col, width=1)
        for y in range(3, size - 2, step):
            drw.line([(2, y), (size - 3, y)], fill=grid_col, width=1)
    elif base == "crook":
        # Wooden hook tool
        wood_dark = (115, 80, 45, 255)
        wood_light = (180, 130, 75, 255)
        # shaft
        drw.line([(4, size - 3), (size - 6, 7)], fill=wood_dark, width=3)
        drw.line([(4, size - 4), (size - 6, 6)], fill=wood_light, width=1)
        # hook curve
        cx, cy, r = size - 7, 7, 5
        drw.arc([cx - r, cy - r, cx + r, cy + r], start=200, end=350, fill=wood_dark, width=3)
        drw.arc([cx - r + 1, cy - r + 1, cx + r - 1, cy + r - 1], start=205, end=345, fill=wood_light, width=1)
    elif base == "ceramic_filter":
        # Round ceramic disc with perforations
        base_col = (225, 225, 230, 255)
        edge_col = (140, 140, 150, 255)
        drw.ellipse([2, 2, size - 3, size - 3], fill=base_col, outline=edge_col)
        holes = [(size//2, size//2), (size//2 - 3, size//2 - 2), (size//2 + 3, size//2 - 2),
                 (size//2 - 2, size//2 + 3), (size//2 + 2, size//2 + 3)]
        for (hx, hy) in holes:
            drw.ellipse([hx - 1, hy - 1, hx + 1, hy + 1], fill=(120, 120, 130, 255))
        # subtle highlight
        drw.arc([3, 3, size - 4, size - 4], start=220, end=320, fill=(255, 255, 255, 80), width=1)
    elif base == "plant_fiber":
        # Tuft of fibers
        straw = (185, 160, 85, 255)
        shadow = (120, 100, 55, 180)
        for i in range(6):
            x0 = 4 + i * 2
            x1 = x0 + 6 + (i % 2)
            y0 = size - 3
            y1 = 4 + (i % 3)
            drw.line([(x0, y0), (x1, y1)], fill=shadow, width=2)
            drw.line([(x0, y0 - 1), (x1, y1 - 1)], fill=straw, width=1)
    else:
        # Generic shaped token: rounded-rect badge
        drw.rounded_rectangle([2, 2, size - 3, size - 3], radius=3, fill=color + (220,), outline=(0, 0, 0, 200))
        drw.line([(3, size - 5), (size - 4, 4)], fill=(255, 255, 255, 70), width=1)

    png_path.parent.mkdir(parents=True, exist_ok=True)
    # Items should keep transparency for their silhouettes.
    img.save(png_path)


def generate_block_png(png_path: Path, size: int):
    """Generate more professional-looking block textures for ExThermal."""
    base = png_path.stem.lower()
    seed = int.from_bytes(hashlib.sha256(base.encode("utf-8")).digest()[:8], "big")
    random.seed(seed)

    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    drw = ImageDraw.Draw(img)

    def draw_bolts(corners=True):
        s = size
        bolt_col = (210, 210, 210, 255)
        if not corners:
            return
        for (bx, by) in [(2, 2), (s - 5, 2), (2, s - 5), (s - 5, s - 5)]:
            drw.rectangle([bx, by, bx + 2, by + 2], fill=bolt_col, outline=(40, 40, 40, 255))

    def draw_frame(inset: int = 1, outline=(25, 25, 28, 255)):
        drw.rectangle([0, 0, size - 1, size - 1], outline=outline)
        if inset > 0:
            drw.rectangle([inset, inset, size - 1 - inset, size - 1 - inset], outline=(40, 40, 45, 255))

    def draw_bevel_rect(x0, y0, x1, y1, base_col, depth=1):
        # Only fill if we have visible alpha; allows using (..,0) to draw edges only
        if len(base_col) == 4 and base_col[3] > 0:
            drw.rectangle([x0, y0, x1, y1], fill=base_col)
        # bevel highlights
        line_alpha = base_col[3] if (len(base_col) == 4 and base_col[3] > 0) else 200
        hl = (min(255, base_col[0] + 25), min(255, base_col[1] + 25), min(255, base_col[2] + 25), line_alpha)
        sh = (max(0, base_col[0] - 25), max(0, base_col[1] - 25), max(0, base_col[2] - 25), line_alpha)
        for i in range(depth):
            drw.line([(x0 + i, y0 + i), (x1 - i, y0 + i)], fill=hl)
            drw.line([(x0 + i, y0 + i), (x0 + i, y1 - i)], fill=hl)
            drw.line([(x0 + i, y1 - i), (x1 - i, y1 - i)], fill=sh)
            drw.line([(x1 - i, y0 + i), (x1 - i, y1 - i)], fill=sh)

    def draw_vents(rows=4, top=4, bottom=4):
        gap = max(1, (size - top - bottom) // (rows * 2))
        y = top
        for _ in range(rows):
            drw.rectangle([3, y, size - 4, y + gap], fill=(50, 50, 55, 255))
            y += gap * 2

    def brushed_metal(base_col=(82, 86, 94, 255)):
        # soft vertical gradient with subtle noise
        for y in range(size):
            t = y / max(1, size - 1)
            c = (
                int(base_col[0] * (0.9 + 0.2 * t)),
                int(base_col[1] * (0.9 + 0.2 * t)),
                int(base_col[2] * (0.9 + 0.2 * t)),
                base_col[3],
            )
            drw.line([(0, y), (size - 1, y)], fill=c)
        # brushed stripes
        stripe_col = (255, 255, 255, 20)
        for x in range(0, size, max(3, size // 8)):
            drw.line([(x, 0), (x, size - 1)], fill=stripe_col)
        # noise speckles
        for _ in range(size * 2):
            x, y = random.randrange(size), random.randrange(size)
            alpha = random.choice([15, 0])
            drw.point((x, y), fill=(255, 255, 255, alpha))

    def wood_planks(base_hue=(166, 124, 72, 255), plank_count=2):
        # horizontal planks with grain and knots
        plank_h = size // plank_count
        for i in range(plank_count):
            y0 = i * plank_h
            y1 = size - 1 if i == plank_count - 1 else (i + 1) * plank_h - 1
            # base gradient for plank
            for y in range(y0, y1 + 1):
                t = (y - y0) / max(1, (y1 - y0))
                col = (
                    int(base_hue[0] * (0.88 + 0.25 * (1 - abs(2 * t - 1)))),
                    int(base_hue[1] * (0.88 + 0.25 * (1 - abs(2 * t - 1)))),
                    int(base_hue[2] * (0.88 + 0.25 * (1 - abs(2 * t - 1)))),
                    base_hue[3],
                )
                drw.line([(0, y), (size - 1, y)], fill=col)
            # grain lines
            for y in range(y0 + 1, y1, 2):
                shift = int(2 * math.sin((y - y0) * 0.8 + i))
                drw.line([(1 + shift, y), (size - 2 + shift, y)], fill=(70, 50, 30, 90))
            # knots
            for _ in range(random.randint(0, 1)):
                kx = random.randint(size // 4, (3 * size) // 4)
                ky = random.randint(y0 + 1, y1 - 1)
                r = random.randint(1, 2)
                drw.ellipse([kx - r, ky - r, kx + r, ky + r], fill=(90, 60, 40, 80))
        # plank separators
        for i in range(1, plank_count):
            y = i * plank_h
            drw.line([(0, y), (size - 1, y)], fill=(60, 40, 25, 120))
        # edge bevel
        draw_bevel_rect(0, 0, size - 1, size - 1, (0, 0, 0, 0), depth=1)
        # vertical highlight to suggest sheen
        if size >= 16:
            hx = size // 2
            drw.line([(hx, 2), (hx, size - 3)], fill=(255, 255, 255, 25))

    def mesh_surface():
        # framed mesh (works for cube_all sieve texture)
        drw.rectangle([0, 0, size - 1, size - 1], fill=(160, 160, 165, 255), outline=(20, 20, 20, 255))
        drw.rectangle([2, 2, size - 3, size - 3], outline=(30, 30, 30, 255))
        step = max(2, size // 6)
        grid = (230, 230, 230, 200)
        for x in range(3, size - 3, step):
            drw.line([(x, 3), (x, size - 4)], fill=grid, width=1)
        for y in range(3, size - 3, step):
            drw.line([(3, y), (size - 4, y)], fill=grid, width=1)

    def wood_staves_and_bands():
        # Vertical staves with metal hoops top/bottom
        # background wood
        for x in range(size):
            t = x / max(1, size - 1)
            col = (int(150 + 35 * t), int(110 + 25 * t), int(70 + 15 * t), 255)
            drw.line([(x, 0), (x, size - 1)], fill=col)
        # stave seams
        for x in range(2, size - 2, 3):
            drw.line([(x, 1), (x, size - 2)], fill=(60, 45, 30, 120))
        # metal bands
        for y in (3, size - 4):
            drw.rectangle([1, y, size - 2, y + 1], fill=(80, 85, 92, 255))
            drw.line([(1, y), (size - 2, y)], fill=(210, 210, 215, 120))
            drw.line([(1, y + 1), (size - 2, y + 1)], fill=(40, 40, 40, 180))

    def wood_plank_disc():
        # Circular bottom with radial grain
        drw.rectangle([0, 0, size - 1, size - 1], fill=(150, 110, 70, 255))
        cx, cy = size // 2, size // 2
        r = size // 2 - 2
        drw.ellipse([cx - r, cy - r, cx + r, cy + r], outline=(40, 30, 20, 255), fill=(160, 120, 80, 255))
        for i in range(8):
            ang = (i * 360) // 8
            x = cx + int(r * math.cos(math.radians(ang)))
            y = cy + int(r * math.sin(math.radians(ang)))
            drw.line([(cx, cy), (x, y)], fill=(90, 65, 40, 120))
        # outer rim highlight
        drw.arc([cx - r, cy - r, cx + r, cy + r], start=220, end=320, fill=(255, 255, 255, 60))

    # Branch by name
    if base == "hand_crank_base":
        # Wooden base with subtle grain and beveled frame
        wood_planks()
        draw_frame(1)
    elif base == "hand_crank_handle":
        # Brushed metal look to suggest a post/axle material shared across faces
        brushed_metal((120, 124, 130, 255))
        draw_frame(1, outline=(35, 35, 38, 255))
    elif base == "dust":
        # Fine powdery surface
        bg = (205, 198, 180, 255)
        for y in range(size):
            t = y / max(1, size - 1)
            col = (
                int(bg[0] * (0.95 + 0.1 * (1 - t))),
                int(bg[1] * (0.95 + 0.1 * (1 - t))),
                int(bg[2] * (0.95 + 0.1 * (1 - t))),
                255,
            )
            drw.line([(0, y), (size - 1, y)], fill=col)
        for _ in range(size * 2):
            x, y = random.randrange(size), random.randrange(size)
            drw.point((x, y), fill=(170, 160, 140, random.choice([50, 0, 80])))
        draw_bevel_rect(0, 0, size - 1, size - 1, (0, 0, 0, 0), depth=1)
    elif base == "sieve":
        mesh_surface()
        draw_bolts()
    elif base == "wooden_barrel_side":
        wood_staves_and_bands()
        draw_bevel_rect(0, 0, size - 1, size - 1, (0, 0, 0, 0), depth=1)
    elif base == "wooden_barrel_bottom":
        wood_plank_disc()
        draw_bevel_rect(0, 0, size - 1, size - 1, (0, 0, 0, 0), depth=1)
    elif base == "pulverizer_top":
        brushed_metal()
        draw_frame(1)
        drw.ellipse([4, 4, size - 5, size - 5], outline=(40, 40, 40, 255), fill=(96, 100, 110, 255))
        drw.ellipse([size // 2 - 3, size // 2 - 3, size // 2 + 3, size // 2 + 3], fill=(70, 70, 75, 255))
        draw_bolts()
    elif base == "pulverizer_front":
        brushed_metal()
        draw_frame(1)
        # control panel
        w, h = size // 3, size // 4
        x0 = size // 2 - w // 2
        y0 = size // 2 - h // 2
        draw_bevel_rect(x0, y0, x0 + w, y0 + h, (40, 52, 64, 255), depth=1)
        drw.rectangle([x0 + 2, y0 + h - 4, x0 + w - 2, y0 + h - 2], fill=(70, 200, 120, 255))
        # grinder ring
        cx, cy, r = size // 3, size // 2, size // 5
        drw.ellipse([cx - r, cy - r, cx + r, cy + r], outline=(15, 15, 15, 255), fill=(70, 70, 75, 255))
        drw.ellipse([cx - r + 2, cy - r + 2, cx + r - 2, cy + r - 2], outline=(100, 100, 110, 255))
        draw_bolts()
    elif base == "pulverizer_side":
        brushed_metal()
        draw_frame(1)
        draw_vents()
        draw_bolts()
    elif base == "atmospheric_extractor_top":
        brushed_metal()
        draw_frame(1)
        # intake ring
        r = size // 3
        drw.ellipse([size//2 - r, size//2 - r, size//2 + r, size//2 + r], outline=(30, 30, 35, 255), fill=(85, 90, 98, 255))
        drw.ellipse([size//2 - r + 3, size//2 - r + 3, size//2 + r - 3, size//2 + r - 3], outline=(120, 125, 135, 255))
        draw_bolts()
    elif base == "atmospheric_extractor_front":
        brushed_metal()
        draw_frame(1)
        # grille
        for y in range(4, size - 4, 3):
            drw.line([(3, y), (size - 4, y)], fill=(40, 40, 45, 255))
        # indicator
        drw.rectangle([size - 6, 3, size - 4, 5], fill=(80, 200, 120, 255))
        draw_bolts()
    elif base == "atmospheric_extractor_side":
        brushed_metal()
        draw_frame(1)
        draw_vents(rows=4, top=4, bottom=4)
        # side pipe accent
        drw.rectangle([2, 2, 3, size - 3], fill=(120, 124, 130, 255))
        draw_bolts()
    elif base == "debug_generator":
        brushed_metal()
        draw_frame(1)
        bolt = [(size // 2 - 1, 3), (size // 2 + 2, 3), (size // 2 - 1, size // 2), (size // 2 + 3, size // 2),
                (size // 2 - 2, size - 4), (size // 2 - 4, size - 4), (size // 2, size // 2), (size // 2 - 3, size // 2)]
        drw.polygon(bolt, fill=(255, 230, 90, 255), outline=(80, 60, 10, 255))
        draw_bolts()
    else:
        # Generic industrial casing
        brushed_metal()
        draw_frame(1)
        draw_vents(rows=3, top=5, bottom=5)
        draw_bolts()

    png_path.parent.mkdir(parents=True, exist_ok=True)
    # Ensure block textures are fully opaque to avoid in-game transparency sorting glitches
    if img.mode != "RGBA":
        img = img.convert("RGBA")
    r, g, b, a = img.split()
    opaque_a = Image.new("L", img.size, 255)
    img = Image.merge("RGBA", (r, g, b, opaque_a))
    img.save(png_path)


def generate_gui_png(png_path: Path, width: int, height: int):
    base = png_path.stem
    color = hashed_color(base)
    img = Image.new("RGBA", (width, height), color + (220,))
    drw = ImageDraw.Draw(img)

    # Subtle panel effect: border + inner lighter rect + very light diagonal lines
    drw.rectangle([0, 0, width - 1, height - 1], outline=(0, 0, 0, 200))
    drw.rectangle([1, 1, width - 2, height - 2], outline=None, fill=(255, 255, 255, 20))

    stripe_col = (255, 255, 255, 25)
    step = max(6, width // 20)
    for x in range(-width, width * 2, step):
        drw.line([(x, 0), (x + height // 2, height)], fill=stripe_col, width=1)

    # Slot placeholders (18x18) for better visual guidance
    def slot(ax, ay):
        drw.rectangle([ax, ay, ax + 18, ay + 18], outline=(0, 0, 0, 180), fill=(255, 255, 255, 12))

    if base == "pulverizer":
        # Actual layout: 1 input (56,35) and 2x2 outputs at (116/134 x 35/53)
        slot(56, 35)  # input
        # 2x2 outputs
        for (ox, oy) in [(116, 35), (134, 35), (116, 53), (134, 53)]:
            slot(ox, oy)
        # Progress arrow placeholder roughly between input and outputs
        drw.polygon([(90, 44), (90, 50), (108, 50), (108, 54), (116, 47), (108, 40), (108, 44)], fill=(0, 0, 0, 60))
    elif base == "sieve":
        # Actual layout: mesh (56,17), input (56,35), 2x2 outputs at (116/134 x 35/53)
        slot(56, 17)  # mesh
        slot(56, 35)  # input
        for (ox, oy) in [(116, 35), (134, 35), (116, 53), (134, 53)]:
            slot(ox, oy)

    png_path.parent.mkdir(parents=True, exist_ok=True)
    img.save(png_path)


def main():
    args = parse_args()
    if not ASSETS.exists():
        print(f"Assets directory not found: {ASSETS}", file=sys.stderr)
        sys.exit(1)

    to_create: list[Path] = []

    filters = args.only or []
    def want(p: Path) -> bool:
        if not filters:
            return True
        name = p.stem.lower()
        full = str(p).lower()
        return any(f.lower() in name or f.lower() in full for f in filters)

    for model in iter_model_files():
        for tex in textures_from_model(model):
            out = target_png_for(tex)
            if out is None:
                continue
            if out.exists() and not args.force:
                continue
            if want(out):
                to_create.append(out)

    # GUI textures discovered in Java sources
    for j in iter_java_files():
        try:
            src = j.read_text(encoding="utf-8")
        except Exception:
            continue
        matches = []
        matches += RE_GUI_FROM_NS.findall(src)
        matches += RE_GUI_PARSE.findall(src)
        matches += RE_GUI_NEW.findall(src)
        matches += RE_GUI_NEW_MODID.findall(src)
        for m in matches:
            name = Path(m).name  # e.g., "pulverizer.png"
            out = TEXTURES_GUI / name
            if out.exists() and not args.force:
                continue
            if want(out):
                to_create.append(out)

    # Deduplicate while preserving order
    seen = set()
    unique = []
    for p in to_create:
        if p not in seen:
            unique.append(p)
            seen.add(p)

    if not unique:
        print("No missing exthermal textures to create.")
        return

    for p in unique:
        is_gui = False
        try:
            p.relative_to(TEXTURES_GUI)
            is_gui = True
        except ValueError:
            is_gui = False
        if is_gui:
            generate_gui_png(p, args.gui_width, args.gui_height)
        else:
            # Decide block vs item and use improved generators
            is_item = False
            try:
                p.relative_to(TEXTURES_ITEM)
                is_item = True
            except ValueError:
                is_item = False
            if is_item:
                generate_item_png(p, args.size)
            else:
                generate_block_png(p, args.size)
        print(f"Created: {p.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
