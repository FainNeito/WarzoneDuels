package dev.minecraft.warzoneduels.domain;

import org.bukkit.Location;

/** Holds players on their starting block while letting them settle onto a slab or stair surface. */
public final class CountdownMovement {
    private CountdownMovement() {
    }

    /** Compares with the assigned start, not the previous position, so small steps cannot add up to leaving it. */
    public static boolean isOnStart(Location start, Location current) {
        return start.getBlockX() == current.getBlockX()
            && start.getBlockZ() == current.getBlockZ()
            && current.getBlockY() <= start.getBlockY();
    }

    /** Where to put a player who left their start, keeping their view direction, or null if they are still on it. */
    public static Location returnPoint(Location start, Location current) {
        if (isOnStart(start, current)) {
            return null;
        }
        Location back = start.clone();
        back.setYaw(current.getYaw());
        back.setPitch(current.getPitch());
        return back;
    }
}
