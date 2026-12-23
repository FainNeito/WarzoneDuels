#!/usr/bin/env python3
"""Derive a Christmas map from a saved arena snapshot (.wdmap.gz).

Only exposed full-cube floor blocks change, one for one, so the fight layout, walls and heights stay the same.
Starting plates are never touched. The source snapshot is only read.

  python3 christmas_skin.py flat_arena.wdmap.gz arena-footprint.yml christmas.wdmap.gz [--floor-y 171] [--preview out.png]

Standard library only. Edit PALETTE to match spawn.
"""
import argparse
import gzip
import math
import os
import re
import struct
import sys
import zlib

PALETTE = {
    "stripe_a": "minecraft:red_concrete",
    "stripe_b": "minecraft:white_concrete",
    "candy_rim": "minecraft:green_concrete",
    "snow": "minecraft:snow_block",
    "snow_blend": "minecraft:calcite",      # softens snow edges, as in the spawn build notes
    "trim": "minecraft:stripped_spruce_wood",
}
PREVIEW = {"red_concrete": (142, 32, 32), "white_concrete": (207, 213, 214), "green_concrete": (73, 91, 36),
           "snow_block": (249, 254, 254), "calcite": (223, 224, 220), "stripped_spruce_wood": (115, 89, 52)}
CANDY_RADIUS, CANDY_ARMS, CANDY_TWIST = 8.5, 6, 0.28
# Match configuration: spawn blocks for each side, all three roster slots.
SPAWNS = [(x, z) for z in (-300, -340) for x in (-143, -141, -139)]
PARTIAL = re.compile(r"slab|stairs|carpet|pressure_plate|fence|wall|_pane|trapdoor|door|button|torch|lantern|chain|bars|rail"
                     r"|sign|banner|head|skull|candle|ladder|water|lava|snow$|sapling|grass$|fern|flower|vine|pot|light$|bed$")


def read_utf(data, pos):
    size, = struct.unpack_from(">H", data, pos)
    pos += 2
    return data[pos:pos + size].decode("utf-8"), pos + size


def read_snapshot(path):
    with gzip.open(path, "rb") as stream:
        data = stream.read()
    version, = struct.unpack_from(">i", data, 0)
    if version != 1:
        raise ValueError(f"unsupported snapshot version {version}")
    map_id, pos = read_utf(data, 4)
    world, pos = read_utf(data, pos)
    footprint_count, entry_count = struct.unpack_from(">ii", data, pos)
    pos += 8
    entries = []
    for _ in range(entry_count):
        entry, pos = read_utf(data, pos)
        entries.append(entry)
    if pos != len(data):
        raise ValueError("snapshot has trailing data")
    return map_id, world, footprint_count, entries


def write_snapshot(path, map_id, world, entries):
    out = bytearray(struct.pack(">i", 1))
    for text in (map_id, world):
        raw = text.encode("utf-8")
        out += struct.pack(">H", len(raw)) + raw
    out += struct.pack(">ii", len(entries), len(entries))
    for text in entries:
        raw = text.encode("utf-8")
        out += struct.pack(">H", len(raw)) + raw
    with open(path, "xb") as stream:        # never overwrite a saved map
        stream.write(gzip.compress(bytes(out), mtime=0))


def read_footprint(path):
    """Read absolute_blocks only, in the order the plugin uses."""
    blocks, inside = [], False
    with open(path, encoding="utf-8") as stream:
        for line in stream:
            if not line.startswith(("-", " ")):
                inside = line.startswith("absolute_blocks:")
            elif inside:
                blocks.append(tuple(int(part) for part in re.findall(r"-?\d+", line.lstrip()[1:])))
    return blocks


def is_air(entry):
    return re.fullmatch(r"minecraft:(cave_|void_)?air", entry) is not None


def is_cube(entry):
    name = entry.split("[")[0].removeprefix("minecraft:")
    return not is_air(entry) and PARTIAL.search(name) is None


def design(dx, dz, edge):
    """Block for an offset from the arena centre; edge is the footprint radius."""
    radius = math.hypot(dx, dz)
    if radius <= CANDY_RADIUS - 1:
        turn = (math.atan2(dz, dx) + radius * CANDY_TWIST) / (2 * math.pi) * CANDY_ARMS * 2
        return PALETTE["stripe_a" if math.floor(turn) % 2 == 0 else "stripe_b"]
    if radius <= CANDY_RADIUS:
        return PALETTE["candy_rim"]
    if radius >= edge - 1.5:
        return PALETTE["trim"]
    # Stable speckle: calcite thickens towards both borders so the snow fades out.
    noise = zlib.crc32(f"{dx},{dz}".encode()) / 2 ** 32
    border = min(radius - CANDY_RADIUS, edge - 1.5 - radius)
    return PALETTE["snow_blend" if noise < max(0.08, 0.7 - border * 0.2) else "snow"]


def reskin(blocks, entries, floor_y, spawns=SPAWNS):
    if len(blocks) != len(entries):
        raise ValueError(f"footprint has {len(blocks)} blocks but the snapshot has {len(entries)}")
    index = {block: i for i, block in enumerate(blocks)}
    floor = [block for block in blocks if block[1] == floor_y]
    if not floor:
        raise ValueError(f"no footprint blocks at floor y {floor_y}")
    missing = [spawn for spawn in spawns if (spawn[0], floor_y, spawn[1]) not in index]
    if missing:
        raise ValueError(f"spawn plates outside the footprint: {missing}")
    xs, zs = [b[0] for b in floor], [b[2] for b in floor]
    cx, cz = (min(xs) + max(xs)) / 2, (min(zs) + max(zs)) / 2
    edge = (max(xs) - min(xs)) / 2 + 0.5
    result, changed = list(entries), {}
    for x, y, z in floor:
        above = index.get((x, y + 1, z))
        if (x, z) in spawns or above is None or not is_air(entries[above]) or not is_cube(entries[index[x, y, z]]):
            continue
        result[index[x, y, z]] = changed[x, z] = design(int(x - cx), int(z - cz), edge)
    if len(changed) < len(floor) / 2:
        raise ValueError(f"only {len(changed)} of {len(floor)} blocks at y {floor_y} are open floor; check --floor-y")
    return result, changed


def write_preview(path, floor, changed, scale=12):
    xs, zs = [b[0] for b in floor], [b[2] for b in floor]
    cells = {(b[0], b[2]) for b in floor}
    rows = bytearray()
    for z in range(min(zs), max(zs) + 1):
        row = bytearray()
        for x in range(min(xs), max(xs) + 1):
            name = changed.get((x, z), "").removeprefix("minecraft:")
            colour = PREVIEW.get(name, (255, 200, 40) if name == "" else (255, 0, 255)) if (x, z) in cells else (30, 34, 40)
            row += bytes(colour) * scale
        rows += (b"\0" + row) * scale
    width, height = (max(xs) - min(xs) + 1) * scale, (max(zs) - min(zs) + 1) * scale

    def chunk(kind, body):
        return struct.pack(">I", len(body)) + kind + body + struct.pack(">I", zlib.crc32(kind + body))
    with open(path, "wb") as stream:
        stream.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 2, 0, 0, 0))
                     + chunk(b"IDAT", zlib.compress(bytes(rows))) + chunk(b"IEND", b""))


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("source")
    parser.add_argument("footprint")
    parser.add_argument("output")
    parser.add_argument("--floor-y", type=int, default=171, help="Y of the floor blocks players stand on")
    parser.add_argument("--preview")
    args = parser.parse_args()
    try:
        _, world, count, entries = read_snapshot(args.source)
        blocks = read_footprint(args.footprint)
        if count != len(entries):
            raise ValueError("source snapshot is inconsistent")
        result, changed = reskin(blocks, entries, args.floor_y)
        write_snapshot(args.output, os.path.basename(args.output).split(".")[0], world, result)
    except (ValueError, OSError, struct.error) as error:
        sys.exit(f"christmas_skin: {error}")
    if args.preview:
        write_preview(args.preview, [b for b in blocks if b[1] == args.floor_y], changed)
    print(f"Wrote {args.output}: {len(changed)} floor blocks changed, {len(entries) - len(changed)} kept.")


if __name__ == "__main__":
    main()
