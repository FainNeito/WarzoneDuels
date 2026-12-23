package dev.minecraft.warzoneduels.domain.terrain;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class TeamStartPlatesTest {
    private final List<FootprintBlock> blocks = new ArrayList<>();
    private final List<String> data = new ArrayList<>();
    private final ArenaMapSnapshot map;
    private final List<FootprintBlock> primaries = List.of(feet(0, 0), feet(0, -40));

    TeamStartPlatesTest() {
        for (int x = -8; x <= 8; x++) {
            for (int z = -44; z <= 4; z++) {
                for (int y = 63; y <= 64; y++) {
                    blocks.add(new FootprintBlock(x, y, z));
                    int side = Math.abs(z) <= 1 ? 0 : 1;
                    boolean plate = Math.abs(x) <= 1 && (side == 0 || Math.abs(z + 40) <= 1);
                    data.add(plate ? cell(side, x, y, z + side * 40) : "bare " + y);
                }
            }
        }
        map = new ArenaMapSnapshot("winter_arena", "world", data.size(), List.copyOf(data));
    }

    @Test
    void touchingPairReplacesTheSinglePlateWithTwoWholePlates() {
        var teams = List.of(List.of(feet(-2, 0), feet(1, 0)), List.of(feet(2, -40), feet(-1, -40)));
        var prepared = map.withTeamPlates(blocks, primaries, teams);
        assertPlates(prepared, teams);
        assertEquals(data, map.blockDataEntries());
    }

    @Test
    void trioKeepsTheOriginalPlateAndAddsTwoInFront() {
        var teams = List.of(List.of(feet(0, 0), feet(-4, -2), feet(4, -2)),
            List.of(feet(0, -40), feet(4, -38), feet(-4, -38)));
        assertPlates(map.withTeamPlates(blocks, primaries, teams), teams);
    }

    @Test
    void singlesLeaveTheSavedMapUnchanged() {
        assertSame(map, map.withTeamPlates(blocks, primaries, List.of()));
    }

    @Test
    void rejectsOverlappingOrUnmappedPlates() {
        for (var invalid : List.of(feet(2, 0), feet(8, 0))) {
            assertThrows(IllegalArgumentException.class, () -> map.withTeamPlates(blocks, primaries,
                List.of(List.of(feet(0, 0), invalid), List.of(feet(0, -40), feet(4, -40)))));
        }
    }

    private void assertPlates(ArenaMapSnapshot prepared, List<List<FootprintBlock>> teams) {
        for (int i = 0; i < blocks.size(); i++) {
            var block = blocks.get(i);
            String expected = data.get(i);
            for (int side = 0; side < 2; side++) {
                for (var plate : teams.get(side)) {
                    int dx = block.x() - plate.x();
                    int dz = block.z() - plate.z();
                    if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                        expected = cell(side, dx, block.y(), dz);
                    }
                }
            }
            assertEquals(expected, prepared.blockDataEntries().get(i), block.toString());
        }
    }

    private static String cell(int side, int dx, int y, int dz) {
        return "team" + side + " " + dx + "," + y + "," + dz;
    }

    private static FootprintBlock feet(int x, int z) {
        return new FootprintBlock(x, 64, z);
    }
}
