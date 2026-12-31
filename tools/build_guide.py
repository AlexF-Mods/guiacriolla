#!/usr/bin/env python3
"""Genera los capítulos, los idiomas y las texturas de la guía a partir de content.py. Sin dependencias.

    python3 tools/build_guide.py
"""
import json
import random
import re
import struct
import zlib
from pathlib import Path

from content import CHAPTERS, REGIONAL, UI

ROOT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/guiacriolla"
NS = "guiacriolla"


def dump(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


# --- Textos ---------------------------------------------------------------------------------------------------------

def regional(text, changes):
    """Cambia cada palabra o expresión completa; las más largas primero."""
    for old in sorted(changes, key=len, reverse=True):
        end = r"(?!\w)" if old[-1].isalnum() else ""
        text = re.sub(rf"(?<!\w){re.escape(old)}{end}", changes[old], text)
    return text


def build_text():
    es, en = {}, {}

    def put(key, pair):
        # El juego toma % como inicio de un parámetro
        es[key], en[key] = (value.replace("%", "%%") for value in pair)

    for key, pair in UI.items():
        put(key, pair)
    for old in (ROOT / "guia").glob("*.json"):
        old.unlink()
    for chapter in CHAPTERS:
        base = f"guia.{NS}.{chapter['id']}"
        put(base, chapter["title"])
        entries = []
        for entry in chapter["entries"]:
            key = f"{base}.{entry['key']}"
            put(key, entry["title"])
            put(key + ".text", entry["text"])
            data = {"title": key, "text": key + ".text"}
            for field in ("icons", "entity", "zoom", "requires"):
                if entry[field]:
                    data[field] = entry[field]
            entries.append(data)
        data = {"order": chapter["order"], "icon": chapter["icon"], "title": base}
        if chapter["requires"]:
            data["requires"] = chapter["requires"]
        dump(ROOT / "guia" / f"{chapter['id']}.json", {**data, "entries": entries})
    dump(ROOT / "lang/en_us.json", en)
    for lang, changes in REGIONAL.items():
        dump(ROOT / f"lang/{lang}.json", {key: regional(value, changes) for key, value in es.items()})


# --- Texturas -------------------------------------------------------------------------------------------------------

CLEAR = (0, 0, 0, 0)
FLAG = [(0xF2, 0xC2, 0x2E), (0xF2, 0xC2, 0x2E), (0x2B, 0x4F, 0x9E), (0xB8, 0x2A, 0x2A)]


def rgb(color):
    return tuple(color) + (255,)


def write_png(path, pixels):
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    raw = b"".join(b"\0" + bytes(v for p in row for v in p) for row in pixels)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", len(pixels[0]), len(pixels), 8, 6, 0, 0, 0))
                     + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


def shade(color, amount):
    return tuple(max(0, min(255, c + amount)) for c in color)


def build_book():
    """Libro abierto de 304 x 190 en un lienzo de 512: tapa de cuero, dos páginas y cinta tricolor."""
    rnd = random.Random(7)
    size, w, h = 512, 304, 190
    px = [[CLEAR] * size for _ in range(size)]
    leather, paper, edge = (0x6E, 0x3B, 0x1E), (0xF0, 0xE3, 0xC4), (0xC9, 0xB0, 0x83)

    def rect(x0, y0, x1, y1, color):
        for y in range(y0, y1):
            for x in range(x0, x1):
                px[y][x] = rgb(color)

    rect(1, 0, w - 1, h, shade(leather, -45))
    rect(0, 1, w, h - 1, shade(leather, -45))
    rect(2, 1, w - 2, h - 2, leather)
    rect(2, 1, w - 2, 3, shade(leather, 28))
    rect(1, 2, 3, h - 2, shade(leather, 28))
    for corner_x in (3, w - 13):
        for corner_y in (3, h - 13):  # cantoneras doradas
            rect(corner_x, corner_y, corner_x + 10, corner_y + 10, (0xC8, 0x96, 0x35))
            rect(corner_x + 1, corner_y + 1, corner_x + 9, corner_y + 2, (0xEE, 0xC9, 0x6B))
    middle = w // 2
    for side in range(2):
        x0, x1 = (7, middle) if side == 0 else (middle, w - 7)
        for step in range(3):  # canto de las hojas
            rect(x0 + (step if side == 0 else 0), 6 + step, x1 - (step if side == 1 else 0), h - 5 - step, edge if step % 2 == 0 else shade(edge, 22))
        x0, x1 = (x0 + 3, x1) if side == 0 else (x0, x1 - 3)
        for y in range(8, h - 9):
            for x in range(x0, x1):
                gutter = min(26, abs(x - middle))
                tone = -int((26 - gutter) ** 2 / 11)
                border = min(x - x0 if side == 0 else x1 - 1 - x, y - 8, h - 10 - y)
                tone -= 10 if border == 0 else 4 if border == 1 else 0
                tone += rnd.choice((0, 0, 0, 0, -3, 2))
                px[y][x] = rgb(shade(paper, tone))
    for y in range(8, h - 9):
        px[y][middle - 1] = px[y][middle] = rgb(shade(paper, -90))
    for i, color in enumerate(FLAG):  # cinta que sale por debajo
        rect(middle - 4 + i * 2, h - 9, middle - 2 + i * 2, h, color)
    write_png(ROOT / "textures/gui/guia.png", px)


ITEM = """
................
...oooooooooo...
..olllllllllco..
..olyyyyyyyyco..
..olyyyyyyyyco..
..olyyyyyyyyco..
..olyyyyyyyyco..
..olbbbbbbbbco..
..olbbbbbbbbco..
..olrrrrrrrrco..
..olrrrrrrrrco..
..olccccccccco..
..owppppppppwo..
..owqqqqqqqqwo..
...oooooooooo...
................
""".split()


def build_icons():
    palette = {".": CLEAR, "o": rgb((0x35, 0x1A, 0x0C)), "l": rgb((0xA0, 0x5E, 0x33)), "c": rgb((0x6E, 0x3B, 0x1E)),
               "y": rgb((0xF2, 0xC2, 0x2E)), "b": rgb((0x2B, 0x4F, 0x9E)), "r": rgb((0xB8, 0x2A, 0x2A)),
               "p": rgb((0xF4, 0xE9, 0xCE)), "q": rgb((0xD2, 0xBE, 0x94)), "w": rgb((0x8A, 0x4C, 0x28))}
    item = [[palette[c] for c in row] for row in ITEM]
    for x, y in ((4, 3), (5, 3), (4, 4)):  # brillo arriba a la izquierda
        item[y][x] = rgb((0xFF, 0xE0, 0x7A))
    item[7][4] = item[7][5] = rgb((0x4C, 0x73, 0xC8))
    item[9][4] = item[9][5] = rgb((0xDA, 0x4C, 0x44))
    write_png(ROOT / "textures/item/guia.png", item)
    back, frame = rgb((0x2F, 0x5D, 0x3A)), rgb((0x1D, 0x3B, 0x25))
    icon = [[(item[y // 8][x // 8] if item[y // 8][x // 8][3] else (frame if min(x, y, 127 - x, 127 - y) < 6 else back))
             for x in range(128)] for y in range(128)]
    write_png(ROOT / "icon.png", icon)
    dump(ROOT / "models/item/guia.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/guia"}})
    dump(ROOT / "items/guia.json", {"model": {"type": "minecraft:model", "model": f"{NS}:item/guia"}})


if __name__ == "__main__":
    build_text()
    build_book()
    build_icons()
