package dev.minecraft.warzoneduels.domain;

import org.bukkit.Location;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ArenaTeamSpawnTest {
    private final ArenaDefinition arena = new ArenaDefinition("world", at(-193, -370), at(-83, -263),
        at(-140.5, -299.5), at(-140.5, -339.5), at(0, 0), at(1, 1));

    @Test
    void eachMatchSizeUsesItsOwnLayoutMirroredBetweenTeams() {
        assertEquals(List.of("-141,-300"), blocks(0, 1));
        assertEquals(List.of("-141,-340"), blocks(1, 1));
        assertEquals(List.of("-143,-300", "-140,-300"), blocks(0, 2));
        assertEquals(List.of("-139,-340", "-142,-340"), blocks(1, 2));
        assertEquals(List.of("-141,-300", "-145,-302", "-137,-302"), blocks(0, 3));
        assertEquals(List.of("-141,-340", "-137,-338", "-145,-338"), blocks(1, 3));
    }

    @Test
    void rejectsUnknownTeamsSlotsAndSizes() {
        assertThrows(IllegalArgumentException.class, () -> arena.teamSpawn(2, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> arena.teamSpawn(0, 2, 2));
        assertThrows(IllegalArgumentException.class, () -> arena.teamSpawn(0, 0, 4));
    }

    @Test
    void returnedLocationsCannotMutateArenaConfiguration() {
        arena.teamSpawn(0, 0, 1).setX(999D);
        assertEquals(-140.5D, arena.teamSpawn(0, 0, 1).getX());
    }

    private List<String> blocks(int team, int size) {
        var result = new ArrayList<String>();
        for (int slot = 0; slot < size; slot++) {
            Location spawn = arena.teamSpawn(team, slot, size);
            assertEquals(172D, spawn.getY());
            result.add(spawn.getBlockX() + "," + spawn.getBlockZ());
        }
        return result;
    }

    private static Location at(double x, double z) {
        return new Location(null, x, 172D, z);
    }
}
