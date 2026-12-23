package dev.minecraft.warzoneduels.domain;

import java.util.List;
import java.util.stream.Stream;

/** Positions of the arena maps in the 45-slot map menu, shared by rendering and click handling. */
public final class MapMenuLayout {
    private static final List<Integer> TOP_ROW = List.of(10, 11, 12, 13, 14, 15, 16);
    private static final List<Integer> MIDDLE_ROW = List.of(19, 20, 21, 22, 23, 24, 25);
    private static final List<Integer> BOTTOM_ROW = List.of(28, 29, 30, 31, 32, 33, 34);
    private static final List<Integer> ALL_ROWS = Stream.of(TOP_ROW, MIDDLE_ROW, BOTTOM_ROW)
        .flatMap(List::stream)
        .toList();

    public static final int MAX_MAPS = ALL_ROWS.size();

    private MapMenuLayout() {
    }

    public static List<Integer> slots(int mapCount) {
        int count = Math.clamp(mapCount, 0, MAX_MAPS);
        List<Integer> layout;
        if (count <= 3) {
            layout = List.of(20, 22, 24);
        } else if (count == 4) {
            layout = List.of(19, 21, 23, 25);
        } else if (count <= MIDDLE_ROW.size()) {
            layout = MIDDLE_ROW;
        } else {
            layout = ALL_ROWS;
        }
        return layout.subList(0, count);
    }

    /** Returns the map index at the clicked slot, or -1. */
    public static int indexAt(int slot, int mapCount) {
        return slots(mapCount).indexOf(slot);
    }
}
