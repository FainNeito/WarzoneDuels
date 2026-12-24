"""Generate the Enthusia duel title frames. Run from any directory with Python and Pillow."""
import json
import math
import random

from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2] / "resource-pack"
ASSETS = ROOT / "assets/warzoneduels"
ART = Path(__file__).resolve().parent / "art"
# Three texture pixels are one GUI pixel. The baseline sits on the bottom edge of the word.
WIDTH, HEIGHT, FRAMES, COLUMNS, FONT_HEIGHT, ASCENT = 240, 72, 16, 4, 24, 18
WORD_TOP, SCALE = 26, 4
RED, EMBER, GOLD, CREAM, BLUSH, DARK = "#C0261D", "#FF4936", "#FFCF1F", "#FFF6E0", "#FF8F82", "#26100F"
WHITE = "#FFFFFF"
# Start tick of every frame; DuelCue in the plugin uses the same schedules.
COUNT_TICKS = [0, 1, 2, 3, 4, 5, 6, 7, 9, 11, 13, 14, 15, 16, 17, 18]

icons = {name: Image.open(ART / (name + ".png")).convert("RGBA")
         for name in ("combat", "war_victory", "war_defeat")}


def load_masks(name):
    masks = {}
    for c, rows in json.loads((ART / (name + ".json")).read_text()).items():
        mask = Image.new("L", (len(rows[0]), len(rows)))
        mask.putdata([255 if bit == "#" else 0 for row in rows for bit in row])
        masks[c] = mask
    masks[" "] = Image.new("L", (2, 5))
    return masks


name_masks = load_masks("NameGlyphs")
tag_masks = load_masks("SmallGlyphs")


def rgb(color):
    return tuple(int(color[i:i + 2], 16) for i in (1, 3, 5))


def mix(a, b, amount):
    amount = max(0, min(1, amount))
    return "#%02X%02X%02X" % tuple(round(x + (y - x) * amount) for x, y in zip(rgb(a), rgb(b)))


def text_width(label, masks, scale):
    return (sum(masks[c].width + 1 for c in label) - 1) * scale


def stamp(im, mask, x, y, scale, color):
    tile = mask.resize((mask.width * scale, mask.height * scale), Image.Resampling.NEAREST)
    im.paste(color, (x, y, x + tile.width, y + tile.height), tile)


def letter(im, c, x, y, scale, top, bottom, shine=None):
    """One outlined letter with a vertical metal gradient and an optional diagonal shine."""
    mask = name_masks[c]
    for dx, dy in ((-2, 0), (2, 0), (0, -2), (-2, -2), (2, -2), (-2, 2), (2, 2), (0, 5), (-2, 5), (2, 5)):
        stamp(im, mask, x + dx, y + dy, scale, DARK)
    for row in range(mask.height):
        for column in range(mask.width):
            if mask.getpixel((column, row)):
                color = mix(top, bottom, row / (mask.height - 1))
                px, py = x + column * scale, y + row * scale
                if shine is not None and abs(px + py - WORD_TOP - shine) < 7:
                    color = WHITE
                im.paste(color, (px, py, px + scale, py + scale))


def positions(word, scale=SCALE):
    x = WIDTH // 2 - text_width(word, name_masks, scale) // 2
    for c in word:
        yield c, x
        x += (name_masks[c].width + 1) * scale


def dot(im, x, y, size, color):
    x, y = int(x) // 2 * 2, int(y) // 2 * 2
    if 0 <= x and x + size <= WIDTH and 0 <= y and y + size <= HEIGHT:
        im.paste(color, (x, y, x + size, y + size))


def burst(im, age, life, count, reach, colors, seed, cy=40):
    """Sparks flying out from the word and burning down."""
    if not 0 <= age < life:
        return
    rng = random.Random(seed)
    progress = (age + 1) / life
    for i in range(count):
        angle = math.tau * (i + rng.random() * .7) / count
        distance = reach * rng.uniform(.65, 1) * (1 - (1 - progress) ** 2)
        x, y = WIDTH / 2 + math.cos(angle) * distance, cy + math.sin(angle) * distance * .42 + 6 * progress ** 2
        dot(im, x, y, 4 if progress < .4 else 2, mix(WHITE, colors[i % len(colors)], progress * 1.8))
        if progress < .6:
            dot(im, x - math.cos(angle) * 6, y - math.sin(angle) * 3, 2, colors[i % len(colors)])


def heading(im, tag, accent, grow, icon=None, icon_y=8, icon_gap=0):
    """The small caption with rules that slide outwards; grow runs from 0 to 1."""
    if grow <= 0:
        return
    width = text_width(tag, tag_masks, 1)
    x = WIDTH // 2 - width // 2
    draw = ImageDraw.Draw(im)
    for c in tag:
        for dx, dy in ((0, 1), (1, 0), (1, 1), (-1, 0), (0, -1)):
            stamp(im, tag_masks[c], x + dx, 14 + dy, 1, DARK)
        x += tag_masks[c].width + 1
    x = WIDTH // 2 - width // 2
    for c in tag:
        stamp(im, tag_masks[c], x, 14, 1, accent)
        x += tag_masks[c].width + 1
    length = round(20 * min(1, grow))
    for sign in (-1, 1):
        start = WIDTH // 2 + sign * (width // 2 + 5)
        draw.line((start, 17, start + sign * length, 17), fill=DARK)
        draw.line((start, 16, start + sign * length, 16), fill=accent)
        dot(im, start + sign * length, 16, 2, CREAM)
    if icon is not None:
        offset = width // 2 + 30 + icon_gap
        im.alpha_composite(icon, (WIDTH // 2 - offset - 16, icon_y))
        im.alpha_composite(icon.transpose(Image.Transpose.FLIP_LEFT_RIGHT), (WIDTH // 2 + offset, icon_y))


def countdown(number, frame):
    """The number slams down, throws sparks, then a fuse burns towards it until the next second."""
    tick = COUNT_TICKS[frame]
    im = Image.new("RGBA", (WIDTH, HEIGHT))
    heat = {5: 0, 4: .15, 3: .35, 2: .7, 1: 1}[number]
    bottom, accent = mix(GOLD, RED, heat), mix(GOLD, EMBER, heat)
    burst(im, tick - 2, 8, 12 + 4 * (5 - number), 58 + 7 * (5 - number), (accent, GOLD, CREAM), number)
    left = max(0, 1 - tick / 19)
    reach = round(52 * left)
    for sign in (-1, 1):
        for step in range(0, reach, 2):
            dot(im, WIDTH // 2 + sign * (step + 2) - (sign < 0) * 2, 64, 2, mix(accent, RED, step / 60))
        if tick >= 2:
            dot(im, WIDTH // 2 + sign * (reach + 2), 62 + tick % 2 * 2, 4, WHITE if tick % 2 else GOLD)
    heading(im, "DUEL BEGINS", accent, (tick - 1) / 4)
    scale = {0: 8, 1: 7, 2: 6, 3: 4}.get(tick, 5)
    mask = name_masks[str(number)]
    y = WORD_TOP + 14 - mask.height * scale // 2
    flash = max(0, 1 - tick / 5)
    letter(im, str(number), WIDTH // 2 - mask.width * scale // 2, y, scale,
           mix(CREAM, WHITE, flash), mix(bottom, WHITE, flash))
    return im


def fight(frame):
    """Both halves of the word charge in, clash on the third tick and throw sparks."""
    im = Image.new("RGBA", (WIDTH, HEIGHT))
    gap = {0: 44, 1: 28, 2: 12}.get(frame, 0)
    shake = {3: (0, 2), 4: (-2, -2), 5: (2, 0), 6: (0, 2)}.get(frame, (0, 0))
    burst(im, frame - 3, 10, 30, 112, (EMBER, GOLD, RED), 7)
    heading(im, "FIGHT FOR GLORY", EMBER, (frame - 2) / 4, icons["combat"] if frame >= 3 else None,
            {3: 4, 4: 6, 5: 10}.get(frame, 8))
    if frame >= 8:
        # Fewer embers every frame, and none in the last one because it is held on screen.
        rng = random.Random(frame)
        for i in range(round(12 * (FRAMES - 1 - frame) / 7)):
            dot(im, rng.uniform(46, 194), rng.uniform(22, 66), 2, (EMBER, GOLD, RED)[i % 3])
    flash = {3: 1, 4: .7, 5: .35}.get(frame, 0)
    middle = WIDTH // 2
    for c, x in positions("FIGHT"):
        side = -1 if x + 12 < middle - 4 else 1
        for trail in (2, 1) if gap else ():
            stamp(im, name_masks[c], x + side * (gap + trail * 5), WORD_TOP, SCALE, mix(RED, DARK, trail * .3))
        letter(im, c, x + side * gap + shake[0], WORD_TOP + shake[1], SCALE, mix(CREAM, WHITE, flash),
               mix(EMBER, WHITE, flash), (frame - 7) * 26 + 40 if frame >= 7 else None)
    return im


def victory(frame):
    """Letters stamp in one by one, the word flashes, then confetti falls, shrinks and burns out before the hold."""
    word = "VICTORY"
    im = Image.new("RGBA", (WIDTH, HEIGHT))
    done = frame - len(word)
    if done >= 0:
        rng, lives = random.Random(11), random.Random(12)
        last = FRAMES - 1 - len(word)
        for i in range(56):
            x, speed, start = rng.uniform(14, 226), rng.uniform(3, 6), rng.uniform(-34, 26)
            y = start + speed * (done + 1)
            # Every piece is gone by the last frame, so nothing hangs still while the word is held.
            remaining = lives.uniform(last - 3.5, last) - done
            if y >= 2 and remaining > 0:
                color = (GOLD, RED, CREAM, EMBER)[i % 4]
                dot(im, x + 3 * math.sin(done * .8 + i), y, 4 if i % 3 == 0 and remaining > 1.5 else 2,
                    mix(color, RED, .7 - remaining * .35))
    burst(im, done, 6, 26, 116, (GOLD, CREAM, EMBER), 5)
    heading(im, "DUEL WON", GOLD, (frame - 1) / 4, icons["war_victory"] if frame >= 2 else None,
            {2: 2, 3: 10}.get(frame, 8 - (frame % 4 == 0 and done > 0) * 2), 22)
    flash = {0: 1, 1: .5}.get(done, 0)
    for i, (c, x) in enumerate(positions(word)):
        age = frame - i
        if age < 0:
            continue
        lift, bright = {0: (-6, 1), 1: (2, .4)}.get(age, (0, 0))
        if done > 0 and (done - 1) * 1.2 <= i < (done - 1) * 1.2 + 1.2:
            lift = -2
        letter(im, c, x, WORD_TOP + lift, SCALE, mix(CREAM, WHITE, max(flash, bright)),
               mix(GOLD, WHITE, max(flash, bright)), (done - 1) * 30 + 24 if done > 0 else None)
    return im


def defeat(frame):
    """Letters drop like stones, a blade cuts the word in half and its colour burns out into ash."""
    word = "DEFEAT"
    im = Image.new("RGBA", (WIDTH, HEIGHT))
    cut = frame - len(word) - 1
    fade = max(0, min(1, (cut - 1) / 6))
    top, bottom = mix(CREAM, BLUSH, fade), mix(BLUSH, RED, .35 + .65 * fade)
    text = Image.new("RGBA", im.size)
    for i, (c, x) in enumerate(positions(word)):
        age = frame - i
        if age >= 0:
            drop, bright = {0: (-14, .8), 1: (2, .3)}.get(age, (0, 0))
            letter(text, c, x, WORD_TOP + drop, SCALE, mix(top, WHITE, bright), mix(bottom, WHITE, bright))
    if cut < 1:
        im.alpha_composite(text)
    else:
        # Separate the two halves along a shallow diagonal.
        slip = min(2, cut)
        upper = Image.new("L", im.size)
        ImageDraw.Draw(upper).polygon([(0, 0), (WIDTH, 0), (WIDTH, 34), (0, 46)], fill=255)
        for mask, dx, dy in ((upper, slip, -1), (upper.point(lambda v: 255 - v), -slip, 1)):
            half = Image.new("RGBA", im.size)
            half.paste(text, (0, 0), mask)
            im.alpha_composite(half.transform(im.size, Image.Transform.AFFINE, (1, 0, -dx, 0, 1, -dy)))
    if 0 <= cut < 3:
        end = {0: 130, 1: 226, 2: 226}[cut]
        for x in range({0: 14, 1: 14, 2: 120}[cut], end, 2):
            y = 46 - x / 20
            dot(im, x, y, 2, WHITE)
            if cut < 2:
                dot(im, x, y + 2, 2, EMBER)
    if cut >= 1:
        rng = random.Random(3)
        for i in range(26):
            x, y = rng.uniform(40, 200), rng.uniform(36, 60)
            rise = rng.uniform(1.5, 4) * (cut - 1)
            if y - rise > 4 and cut < rng.uniform(3, FRAMES - 2 - len(word)):
                dot(im, x + 4 * math.sin(cut * .7 + i), y - rise, 2, (EMBER, RED, BLUSH, "#6B5750")[i % 4])
    heading(im, "DUEL LOST", BLUSH, (frame - 1) / 4, icons["war_defeat"] if frame >= 2 else None,
            {2: 2, 3: 10, 8: 10}.get(frame, 8), 14)
    return im


CUES = [(f"countdown_{n}", lambda f, n=n: countdown(n, f)) for n in range(1, 6)] + [
    ("fight", fight), ("defeat", defeat), ("victory", victory)]


def main():
    textures = ASSETS / "textures/font"
    textures.mkdir(parents=True, exist_ok=True)
    (ASSETS / "font").mkdir(parents=True, exist_ok=True)
    providers = []
    for row, (name, render) in enumerate(CUES):
        atlas = Image.new("RGBA", (WIDTH * COLUMNS, HEIGHT * FRAMES // COLUMNS))
        for f in range(FRAMES):
            cell = render(f)
            # The bitmap provider trims trailing transparent columns when measuring advance.
            cell.putpixel((WIDTH - 1, HEIGHT - 1), (255, 255, 255, 1))
            atlas.paste(cell, (f % COLUMNS * WIDTH, f // COLUMNS * HEIGHT))
        atlas.save(textures / (name + ".png"), optimize=True)
        chars = ["".join(chr(0xE100 + row * FRAMES + start + c) for c in range(COLUMNS))
                 for start in range(0, FRAMES, COLUMNS)]
        providers.append(dict(type="bitmap", file="warzoneduels:font/" + name + ".png",
                              height=FONT_HEIGHT, ascent=ASCENT, chars=chars))
    (ASSETS / "font/duel_hud.json").write_text(
        json.dumps({"providers": providers}, indent=2, ensure_ascii=False) + "\n", encoding="utf8")
    (ROOT / "pack.mcmeta").write_text(json.dumps({"pack": {"description": "WarzoneDuels animated arena titles",
                                      "min_format": [88, 0], "max_format": [88, 0]}}, indent=2) + "\n")


if __name__ == "__main__":
    main()
