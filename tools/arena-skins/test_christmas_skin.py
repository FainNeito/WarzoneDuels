"""Run: python3 -m unittest discover -s tools/arena-skins"""
import os
import tempfile
import unittest

import christmas_skin as skin

FOOTPRINT = os.path.join(os.path.dirname(__file__), "../../src/main/resources/arena-footprint.yml")


class ChristmasSkinTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.blocks = skin.read_footprint(FOOTPRINT)
        cls.base = ["minecraft:smooth_stone" if y <= 171 else "minecraft:air" for _, y, _ in cls.blocks]

    def test_reads_the_real_footprint_in_plugin_order(self):
        self.assertEqual(138934, len(self.blocks))
        self.assertEqual((-117, 140, -315), self.blocks[0])

    def test_changes_only_open_floor_and_never_a_starting_plate(self):
        base = list(self.base)
        index = {block: i for i, block in enumerate(self.blocks)}
        base[index[-141, 172, -320]] = "minecraft:stone_button[face=floor]"
        base[index[-140, 171, -320]] = "minecraft:stone_slab[type=bottom]"
        result, changed = skin.reskin(self.blocks, base, 171)
        differing = {self.blocks[i] for i in range(len(base)) if base[i] != result[i]}
        self.assertEqual({(x, 171, z) for x, z in changed}, differing)
        self.assertFalse(differing & {(x, 171, z) for x, z in skin.SPAWNS})
        self.assertFalse(differing & {(-141, 171, -320), (-140, 171, -320)})
        self.assertEqual(set(skin.PALETTE.values()), set(changed.values()))

    def test_round_trips_and_never_overwrites_a_saved_map(self):
        with tempfile.TemporaryDirectory() as folder:
            path = os.path.join(folder, "christmas.wdmap.gz")
            skin.write_snapshot(path, "christmas", "world", self.base)
            self.assertEqual(("christmas", "world", len(self.base), self.base), skin.read_snapshot(path))
            with self.assertRaises(FileExistsError):
                skin.write_snapshot(path, "christmas", "world", self.base)

    def test_rejects_a_mismatched_footprint_or_wrong_floor(self):
        with self.assertRaises(ValueError):
            skin.reskin(self.blocks[1:], self.base, 171)
        with self.assertRaises(ValueError):
            skin.reskin(self.blocks, self.base, 160)


if __name__ == "__main__":
    unittest.main()
