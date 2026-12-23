package dev.minecraft.warzoneduels.domain;

import org.bukkit.Location;

/** Holds players on their starting block while letting them settle onto a slab or stair surface. */
public final class CountdownMovement {
    private CountdownMovement() {
    }

    public static boolean allows(Location from, Location to) {
        return from.getBlockX() == to.getBlockX()
            && from.getBlockZ() == to.getBlockZ()
            && to.getBlockY() <= from.getBlockY();
    }
}
