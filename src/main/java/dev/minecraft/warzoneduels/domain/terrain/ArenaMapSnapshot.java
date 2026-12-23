package dev.minecraft.warzoneduels.domain.terrain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public record ArenaMapSnapshot(
    String mapId,
    String worldName,
    int footprintBlockCount,
    List<String> blockDataEntries
) {
    private static final int PLATE_RADIUS = 1;

    /** Copies each side's saved 3x3 starting plate, floor and surface, to every occupied position. */
    public ArenaMapSnapshot withTeamPlates(List<FootprintBlock> footprint, List<FootprintBlock> primaries,
                                           List<List<FootprintBlock>> teams) {
        if (teams.stream().allMatch(team -> team.size() <= 1)) {
            return this;
        }
        var indices = new HashMap<FootprintBlock, Integer>();
        for (int i = 0; i < footprint.size(); i++) {
            indices.put(footprint.get(i), i);
        }
        var occupied = new HashSet<FootprintBlock>();
        var prepared = new ArrayList<>(blockDataEntries);
        for (int side = 0; side < teams.size(); side++) {
            var source = plate(primaries.get(side));
            for (var feet : teams.get(side)) {
                var destination = plate(feet);
                for (int cell = 0; cell < destination.size(); cell++) {
                    var block = destination.get(cell);
                    if (!occupied.add(block)) {
                        throw new IllegalArgumentException("Starting plates overlap at " + block);
                    }
                    // Read the saved entries, not the edited copy: a pair partly covers its own source.
                    prepared.set(savedIndex(indices, block), blockDataEntries.get(savedIndex(indices, source.get(cell))));
                }
            }
        }
        for (int side = 0; side < teams.size(); side++) {
            var primary = primaries.get(side);
            // The floor column beside the saved plate, on opposite sides so both teams match under rotation.
            int floorX = primary.x() + (side == 0 ? PLATE_RADIUS + 1 : -PLATE_RADIUS - 1);
            for (var block : plate(primary)) {
                if (!occupied.contains(block)) {
                    var floor = new FootprintBlock(floorX, block.y(), block.z());
                    prepared.set(savedIndex(indices, block), blockDataEntries.get(savedIndex(indices, floor)));
                }
            }
        }
        return new ArenaMapSnapshot(mapId, worldName, footprintBlockCount, List.copyOf(prepared));
    }

    private static int savedIndex(HashMap<FootprintBlock, Integer> indices, FootprintBlock block) {
        Integer index = indices.get(block);
        if (index == null) {
            throw new IllegalArgumentException("Starting plate outside the saved footprint at " + block);
        }
        return index;
    }

    private static List<FootprintBlock> plate(FootprintBlock feet) {
        var cells = new ArrayList<FootprintBlock>();
        for (int y = feet.y() - 1; y <= feet.y(); y++) {
            for (int x = -PLATE_RADIUS; x <= PLATE_RADIUS; x++) {
                for (int z = -PLATE_RADIUS; z <= PLATE_RADIUS; z++) {
                    cells.add(new FootprintBlock(feet.x() + x, y, feet.z() + z));
                }
            }
        }
        return cells;
    }
}
