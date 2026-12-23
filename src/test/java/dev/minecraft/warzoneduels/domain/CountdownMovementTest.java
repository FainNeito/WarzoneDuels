package dev.minecraft.warzoneduels.domain;

import org.bukkit.Location;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CountdownMovementTest {
    private final Location spawn = new Location(null, -140.5, 172, -299.5);

    @Test
    void playersCanSettleOntoASlabButCannotLeaveTheirBlock() {
        assertTrue(CountdownMovement.allows(spawn, spawn.clone().add(0, -0.5, 0)));
        assertTrue(CountdownMovement.allows(spawn, spawn.clone().add(0.2, 0, 0.2)));
        assertFalse(CountdownMovement.allows(spawn, spawn.clone().add(1, 0, 0)));
        assertFalse(CountdownMovement.allows(spawn, spawn.clone().add(0, -0.5, 1)));
        assertFalse(CountdownMovement.allows(spawn, spawn.clone().add(0, 1, 0)));
    }
}
