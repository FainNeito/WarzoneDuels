# Christmas arena and pre-December 4 restore

## What the plugin does and does not restore

- The plugin saves and restores only the pit: a cylinder about 24 blocks in radius around -141, -320, from Y 140 to 221.
- The stands and outer colosseum are ordinary world blocks. They come back from a world backup or schematic.
- Snapshots store block states only. Custom head textures, banner patterns, sign text and container contents are lost on restore. Put peppermint heads and patterned banners outside the pit.

## 1. Collect from a production backup taken before December 4, 2026

| File | Holds |
|---|---|
| `plugins/WarzoneDuels/config.yml` | Arena bounds, spawns, spectator area, map list |
| `plugins/WarzoneDuels/arena-footprint.yml` | The exact pit blocks |
| `plugins/WarzoneDuels/maps/*.wdmap.gz` | Every saved arena map |
| `plugins/WorldGuard/worlds/world/regions.yml` | Arena region, priority and flags |
| `world/region/r.-1.-1.mca` | The arena build at the default coordinates |

Work on copies. A footprint and its maps must come from the same backup: the plugin rejects a different block count, but cannot detect the same count in a different order or place.

If the arena moved with the new spawn, stop here. The footprint, spawns, spectator point and region all need new coordinates, and old snapshots only fit a footprint with the same block order.

## 2. Restore on TEST

1. Back up the current TEST versions of the files above.
2. Restore the outer build, then the plugin files. Copy only the arena region and its flags out of the old `regions.yml`; replacing the whole file would undo the new spawn's regions.
3. Compare the old arena region's flags, priority, owners and parent with the current one.
4. Check protection as a normal player, not an operator: break, place, explosions, fire, entry, and teleports into an active duel.

## 3. Add the Christmas map

Existing servers keep their own `config.yml`, so copy the `maps.christmas` block from `src/main/resources/config.yml` into it. Leave the other maps as they are.

```text
python3 tools/arena-skins/christmas_skin.py flat_arena.wdmap.gz arena-footprint.yml christmas.wdmap.gz --preview preview.png
```

`--floor-y` defaults to 171, one below the configured spawn height. The tool stops if most of that level is not open floor. Edit `PALETTE` to match spawn.

Copy the result into `plugins/WarzoneDuels/maps/`, then run `/duel reload`. To decorate by hand: `/duel mapload christmas`, build inside the pit, `/duel mapsave christmas`, `/duel mapload flat_arena`.

## 4. Check in game

- The map menu shows all maps, and each opens the rules for the map you clicked.
- Run Christmas, then each other map. The pit must return to Flat Arena after every match.
- Run a 2v2 on Christmas and confirm four separate starting plates.
