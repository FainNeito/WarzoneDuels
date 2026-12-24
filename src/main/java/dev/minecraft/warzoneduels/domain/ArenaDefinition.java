package dev.minecraft.warzoneduels.domain;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public final class ArenaDefinition {
    // {x, z} from the 1v1 spawn for team one, which faces -Z. Plates are 3x3, so the 2v2 pair leaves a one-block gap.
    private static final int[][][] TEAM_LAYOUTS = {
        {{0, 0}},
        {{-2, 0}, {2, 0}},
        {{0, 0}, {-4, -2}, {4, -2}}
    };

    private final String arenaWorldName;
    private final Location firstCorner;
    private final Location secondCorner;
    private final Location firstTeamSpawn;
    private final Location secondTeamSpawn;
    private final Location spectatorLocation;
    private final Location exitLocation;

    public ArenaDefinition(
        String worldName,
        Location pos1,
        Location pos2,
        Location spawn1,
        Location spawn2,
        Location spectator,
        Location exit
    ) {
        this.arenaWorldName = worldName;
        this.firstCorner = pos1.clone();
        this.secondCorner = pos2.clone();
        this.firstTeamSpawn = spawn1.clone();
        this.secondTeamSpawn = spawn2.clone();
        this.spectatorLocation = spectator.clone();
        this.exitLocation = exit.clone();
    }

    public String worldName() {
        return arenaWorldName;
    }

    public World world() {
        return Bukkit.getWorld(arenaWorldName);
    }

    public Location pos1() {
        return firstCorner.clone();
    }

    public Location pos2() {
        return secondCorner.clone();
    }

    public Location spawn1() {
        return firstTeamSpawn.clone();
    }

    public Location spawn2() {
        return secondTeamSpawn.clone();
    }

    /** Resolves a roster slot in the layout for this match size, mirrored between the two teams. */
    public Location teamSpawn(int teamIndex, int rosterSlot, int teamSize) {
        if (teamIndex < 0 || teamIndex > 1) {
            throw new IllegalArgumentException("Team index must be 0 or 1.");
        }
        if (teamSize < 1 || teamSize > MatchTeam.MAX_SIZE) {
            throw new IllegalArgumentException("Team size must be between 1 and " + MatchTeam.MAX_SIZE + ".");
        }
        if (rosterSlot < 0 || rosterSlot >= teamSize) {
            throw new IllegalArgumentException("Roster slot must be between 0 and " + (teamSize - 1) + ".");
        }
        int[] offset = TEAM_LAYOUTS[teamSize - 1][rosterSlot];
        int mirror = teamIndex == 0 ? 1 : -1;
        Location primary = teamIndex == 0 ? spawn1() : spawn2();
        return primary.add(offset[0] * mirror, 0D, offset[1] * mirror);
    }

    public Location spectator() {
        return spectatorLocation.clone();
    }

    public Location exit() {
        return exitLocation.clone();
    }

    public boolean isReady() {
        World current = world();
        return current != null && current.equals(firstTeamSpawn.getWorld()) && current.equals(secondTeamSpawn.getWorld());
    }

    public boolean contains(Location location) {
        if (location == null || location.getWorld() == null) {
            return false;
        }
        if (!location.getWorld().getName().equalsIgnoreCase(arenaWorldName)) {
            return false;
        }
        int minX = Math.min(firstCorner.getBlockX(), secondCorner.getBlockX());
        int maxX = Math.max(firstCorner.getBlockX(), secondCorner.getBlockX());
        int minY = Math.min(firstCorner.getBlockY(), secondCorner.getBlockY());
        int maxY = Math.max(firstCorner.getBlockY(), secondCorner.getBlockY());
        int minZ = Math.min(firstCorner.getBlockZ(), secondCorner.getBlockZ());
        int maxZ = Math.max(firstCorner.getBlockZ(), secondCorner.getBlockZ());
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }
}
