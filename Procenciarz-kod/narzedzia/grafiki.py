"""Rysuje grafiki moda w src/main/resources/assets/procenciarz:
ui_<skala>.png i .txt - ksztalty, ikony i litery okna, litery.gz - duze litery, z ktorych mod sklada napis na ekranie.

Uzycie: python narzedzia/grafiki.py   (potrzebny Pillow)
"""
import gzip
import math
import struct
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter, ImageFont

HERE = Path(__file__).resolve().parent
OUT = HERE.parent / "src/main/resources/assets/procenciarz"
SS = 8  # nadprobkowanie
CHARS = [chr(c) for c in range(32, 127)] + list("ąćęłńóśźżĄĆĘŁŃÓŚŹŻ·…–")
# styl: (rozmiar w jednostkach okna, pogrubienie w em, odstep miedzy literami w em)
STYLES = {
    "TITLE": (14, 0.030, 0.000),
    "TEXT": (8.5, 0.009, 0.014),
    "STRONG": (8.5, 0.023, 0.010),
    "SMALL": (7, 0.010, 0.018),
}
RADII = [1.5, 2, 3.5, 4, 5, 6, 6.5, 8]
RINGS = [4, 5, 6, 8]
KNOBS = [11, 13]
SHADOW, SHADOW_CORE = 20, 24
ICONS = {"close": 6, "list": 11, "look": 11, "target": 11, "move": 11, "check": 11, "cross": 11}

# Litery napisu: wielkosc w pikselach, pogrubienie zwyklych i mocnych w em
BIG, BIG_BOLD, BIG_TRACK = 96, (0.023, 0.040), 0.010
BIG_CHARS = CHARS + list("»«•●○★☆❤♥→←↑↓▪■✓×÷±°½¼‘’“”„—€▶◆◇∞≥≤§©®™¿¡äöüÄÖÜßéèêáàâíóôúůýčďěňřšťžČĎĚŇŘŠŤŽ")


def shrink(mask, w, h):
    return mask.resize((w, h), Image.BOX)


def white(mask):
    im = Image.new("RGBA", mask.size, (255, 255, 255, 0))
    im.putalpha(mask)
    return im


def disc(d):
    m = Image.new("L", (d * SS, d * SS), 0)
    ImageDraw.Draw(m).ellipse((0, 0, d * SS - 1, d * SS - 1), fill=255)
    return shrink(m, d, d)


def ring(d, t):
    m = Image.new("L", (d * SS, d * SS), 0)
    p = ImageDraw.Draw(m)
    p.ellipse((0, 0, d * SS - 1, d * SS - 1), fill=255)
    p.ellipse((t * SS, t * SS, (d - t) * SS - 1, (d - t) * SS - 1), fill=0)
    return shrink(m, d, d)


def shadow(s):
    size = 2 * (SHADOW + SHADOW_CORE) * s
    m = Image.new("L", (size, size), 0)
    e = SHADOW * s
    ImageDraw.Draw(m).rounded_rectangle((e, e, size - e - 1, size - e - 1), 12 * s, fill=255)
    return m.filter(ImageFilter.GaussianBlur(SHADOW * s / 2.7))


def knob(d, s):
    """Biala galka z miekkim cieniem."""
    size, px, edge = (d + 6) * s, d * s, 3 * s
    dark = Image.new("L", (size, size), 0)
    dark.paste(disc(px).point(lambda v: v * 0.55), (edge, edge + max(1, round(s * 0.7))))
    dark = dark.filter(ImageFilter.GaussianBlur(0.9 * s))
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    im.putalpha(dark)
    face = Image.new("RGBA", (px, px))
    for y in range(px):
        v = round(255 - 20 * y / px)
        face.paste((v, v, min(255, v + 2), 255), (0, y, px, y + 1))
    face.putalpha(disc(px))
    im.alpha_composite(face, (edge, edge))
    return im


def logo(s):
    """Srebrna plytka z onyksem."""
    d = 24 * s
    big, h, pts = d * 4, d * 2, []
    for i in range(720):
        a = math.tau * i / 720
        c, v = math.cos(a), math.sin(a)
        pts.append((h + math.copysign(abs(c) ** 0.4, c) * (h - 1), h + math.copysign(abs(v) ** 0.4, v) * (h - 1)))
    mask = Image.new("L", (big, big), 0)
    ImageDraw.Draw(mask).polygon(pts, fill=255)
    im = Image.new("RGBA", (d, d))
    for y in range(d):
        k = y / (d - 1)
        im.paste(tuple(round(a + (b - a) * k) for a, b in zip((252, 252, 254, 255), (176, 179, 190, 255))), (0, y, d, y + 1))
    g = round(d * 0.78)
    gem = Image.open(OUT / "icon.png").convert("RGBA").resize((g, g), Image.LANCZOS)
    im.alpha_composite(gem, ((d - g) // 2, (d - g) // 2))
    im.putalpha(mask.resize((d, d), Image.LANCZOS))
    return im


def icon(name, px):
    """Ikony na siatce 24 x 24."""
    k = px * SS / 24
    m = Image.new("L", (px * SS, px * SS), 0)
    p = ImageDraw.Draw(m)

    def circle(x, y, r, fill=255):
        p.ellipse(((x - r) * k, (y - r) * k, (x + r) * k, (y + r) * k), fill=fill)

    def line(points, w):
        p.line([(x * k, y * k) for x, y in points], fill=255, width=round(w * k), joint="curve")
        for x, y in points:
            circle(x, y, w / 2)

    if name == "close":
        line([(7, 7), (17, 17)], 3.4), line([(17, 7), (7, 17)], 3.4)
    elif name == "cross":
        line([(7.5, 7.5), (16.5, 16.5)], 3), line([(16.5, 7.5), (7.5, 16.5)], 3)
    elif name == "check":
        line([(6, 12.5), (10.4, 17), (18.2, 7.6)], 3)
    elif name == "list":
        for y, end in ((6, 19), (12, 19), (18, 13)):
            line([(5, y), (end, y)], 2.6)
    elif name == "look":
        circle(12, 12, 9), circle(12, 12, 6.8, 0)
        p.pieslice((3 * k, 3 * k, 21 * k, 21 * k), -90, 90, fill=255)
    elif name == "target":
        circle(12, 12, 7.6), circle(12, 12, 5.4, 0)
        for x, y in ((0, -1), (0, 1), (-1, 0), (1, 0)):
            line([(12 + x * 5.6, 12 + y * 5.6), (12 + x * 9.6, 12 + y * 9.6)], 2.2)
        circle(12, 12, 1.9)
    elif name == "move":
        line([(12, 5), (12, 19)], 2.2), line([(5, 12), (19, 12)], 2.2)
        for x, y in ((0, -1), (0, 1), (-1, 0), (1, 0)):
            tip, base = (12 + x * 10, 12 + y * 10), (12 + x * 5.6, 12 + y * 5.6)
            p.polygon([(u * k, v * k) for u, v in (tip, (base[0] + y * 3.6, base[1] + x * 3.6), (base[0] - y * 3.6, base[1] - x * 3.6))], fill=255)
    return shrink(m, px, px)


def glyphs(style, s):
    size, bold, track = STYLES[style]
    px = size * s * SS
    font = ImageFont.truetype(str(HERE / "InterTight-Light.ttf"), px, layout_engine=ImageFont.Layout.BASIC)
    stroke = bold * px
    pad = 2 * SS
    cap = -font.getbbox("H", anchor="ls")[1] / SS + bold * size * s
    for ch in CHARS:
        advance = (font.getlength(ch) + (2 * bold + track) * px) / SS
        x0, y0, x1, y1 = font.getbbox(ch, anchor="ls", stroke_width=stroke)
        if ch == " " or x1 <= x0:
            yield ch, None, 0, 0, advance, cap
            continue
        # poczatek litery przesuniety o pogrubienie, obraz wyrownany do pelnych pikseli
        left = math.floor((x0 + stroke) / SS) - 1
        up = math.floor(y0 / SS) - 1
        w = math.ceil((x1 + stroke) / SS) + 1 - left
        h = math.ceil(y1 / SS) + 1 - up
        m = Image.new("L", (w * SS, h * SS), 0)
        ImageDraw.Draw(m).text((stroke - left * SS, -up * SS), ch, fill=255, font=font, anchor="ls", stroke_width=stroke, stroke_fill=255)
        yield ch, shrink(m, w, h), left, up, advance, cap


def big_letters():
    """Naglowek: wielkosc, wysokosc H, liczba liter. Litera: mocna?, znak, szerokosc, wysokosc, przesuniecie, odstep i krycie pikseli."""
    font = ImageFont.truetype(str(HERE / "InterTight-Light.ttf"), BIG, layout_engine=ImageFont.Layout.BASIC)
    rows = []
    for strong, bold in enumerate(BIG_BOLD):
        stroke = bold * BIG
        for ch in dict.fromkeys(BIG_CHARS):
            advance = font.getlength(ch) + (2 * bold + BIG_TRACK) * BIG
            x0, y0, x1, y1 = (0, 0, 0, 0) if ch == " " else font.getbbox(ch, anchor="ls", stroke_width=stroke)
            left, up = math.floor(x0 + stroke) - 1, math.floor(y0) - 1
            w, h = (math.ceil(x1 + stroke) + 1 - left, math.ceil(y1) + 1 - up) if x1 > x0 else (0, 0)
            m = Image.new("L", (w, h), 0)
            if w:
                ImageDraw.Draw(m).text((stroke - left, -up), ch, fill=255, font=font, anchor="ls", stroke_width=stroke, stroke_fill=255)
            rows.append(struct.pack(">BHHHhhf", strong, ord(ch), w, h, left, up, advance) + m.tobytes())
    cap = -font.getbbox("H", anchor="ls")[1] + BIG_BOLD[0] * BIG
    data = struct.pack(">Hfi", BIG, cap, len(rows)) + b"".join(rows)
    (OUT / "litery.gz").write_bytes(gzip.compress(data, 9, mtime=0))
    print("litery", len(rows), (OUT / "litery.gz").stat().st_size)


def build(s):
    parts, lines = [], []
    for r in RADII:
        parts.append((f"disc{r:g}", white(disc(round(2 * r * s)))))
    for r in RINGS:
        parts.append((f"ring{r:g}", white(ring(2 * r * s, max(1, round(s / 3))))))
    for d in KNOBS:
        parts.append((f"knob{d}", knob(d, s)))
    parts.append(("logo", logo(s)))
    parts.append(("shadow", white(shadow(s))))
    for name, size in ICONS.items():
        parts.append((name, white(icon(name, size * s))))
    letters = []
    for style in STYLES:
        for ch, mask, dx, dy, advance, cap in glyphs(style, s):
            if ch == " ":
                lines.append(f"style {style} {round(cap)}")
                lines.append(f"glyph {style} 32 0 0 0 0 0 0 {advance:.3f}")
            else:
                letters.append((style, ch, mask, dx, dy, advance))
    todo = [(im, ("sprite", n)) for n, im in parts] + [(white(m), ("glyph", st, ch, dx, dy, a)) for st, ch, m, dx, dy, a in letters]
    todo.sort(key=lambda t: (-t[0].height, -t[0].width))
    width = max(256, 2 ** math.ceil(math.log2(math.sqrt(sum((i.width + 1) * (i.height + 1) for i, _ in todo)))))
    x = y = row = 0
    placed = []
    for im, info in todo:
        if x + im.width > width:
            x, y, row = 0, y + row + 1, 0
        placed.append((im, info, x, y))
        x += im.width + 1
        row = max(row, im.height)
    sheet = Image.new("RGBA", (width, y + row), (255, 255, 255, 0))
    for im, info, x, y in placed:
        sheet.paste(im, (x, y))
        if info[0] == "sprite":
            lines.append(f"sprite {info[1]} {x} {y} {im.width} {im.height}")
        else:
            _, style, ch, dx, dy, advance = info
            lines.append(f"glyph {style} {ord(ch)} {x} {y} {im.width} {im.height} {dx} {dy} {advance:.3f}")
    sheet.save(OUT / f"ui_{s}.png", optimize=True)
    (OUT / f"ui_{s}.txt").write_text("\n".join(lines) + "\n", encoding="utf-8", newline="\n")
    print(s, sheet.size, (OUT / f"ui_{s}.png").stat().st_size)


if __name__ == "__main__":
    big_letters()
    for scale in range(1, 8):
        build(scale)
