package dev.minecraft.warzoneduels.domain;

import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class MapMenuLayoutTest {
    @Test
    void keepsTheOriginalThreeMapPositions() {
        assertEquals(List.of(20, 22, 24), MapMenuLayout.slots(3));
        assertEquals(List.of(20), MapMenuLayout.slots(1));
    }

    @Test
    void givesEveryMapItsOwnClickableSlot() {
        for (int count = 0; count <= MapMenuLayout.MAX_MAPS; count++) {
            List<Integer> slots = MapMenuLayout.slots(count);
            assertEquals(count, slots.size());
            assertEquals(count, new HashSet<>(slots).size());
            for (int index = 0; index < count; index++) {
                int slot = slots.get(index);
                assertTrue(slot > 8 && slot < 36, "slot overlaps the header or cancel row: " + slot);
                assertEquals(index, MapMenuLayout.indexAt(slot, count));
            }
            assertEquals(-1, MapMenuLayout.indexAt(4, count));
            assertEquals(-1, MapMenuLayout.indexAt(40, count));
        }
    }

    @Test
    void capsTheMenuInsteadOfOverflowing() {
        assertEquals(MapMenuLayout.MAX_MAPS, MapMenuLayout.slots(MapMenuLayout.MAX_MAPS + 5).size());
    }
}
