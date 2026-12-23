package dev.minecraft.warzoneduels.domain;

import org.bukkit.Location;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CountdownMovementTest {
    private final Location spawn = new Location(null, -140.5, 172, -299.5, 180F, 0F);

    @Test
    void playersCanSettleOntoASlabButCannotLeaveTheirBlock() {
        assertTrue(CountdownMovement.isOnStart(spawn, at(0, -0.5, 0)));
        assertTrue(CountdownMovement.isOnStart(spawn, at(0.2, 0, 0.2)));
        assertFalse(CountdownMovement.isOnStart(spawn, at(1, 0, 0)));
        assertFalse(CountdownMovement.isOnStart(spawn, at(0, -0.5, 1)));
        assertFalse(CountdownMovement.isOnStart(spawn, at(0, 1, 0)));
    }

    @Test
    void smallStepsCannotAddUpToLeavingTheStartingBlock() {
        for (int step = 1; step <= 150; step++) {
            double drift = step * 0.03;
            assertEquals(drift < 0.5, CountdownMovement.isOnStart(spawn, at(0, -0.5, -drift)), "drift " + drift);
        }
    }

    @Test
    void driftedPlayersReturnToTheirStartFacingTheSameWay() {
        Location drifted = at(0, -0.5, -0.6);
        drifted.setYaw(35F);
        drifted.setPitch(12F);
        Location back = CountdownMovement.returnPoint(spawn, drifted);
        assertEquals(new Location(null, -140.5, 172, -299.5, 35F, 12F), back);
        assertNull(CountdownMovement.returnPoint(spawn, at(0, -0.5, 0)));
        assertEquals(180F, spawn.getYaw());
    }

    private Location at(double x, double y, double z) {
        return spawn.clone().add(x, y, z);
    }
}
