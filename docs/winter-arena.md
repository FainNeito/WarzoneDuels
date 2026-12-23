# Winter Arena and pre-December 4 restore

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

## 3. Add the Winter Arena

Existing servers keep their own `config.yml`, so copy the `maps.winter_arena` block from `src/main/resources/config.yml` into it. Leave the other maps as they are.

1. Back up the arena area and `plugins/WarzoneDuels/maps/`.
2. Run `/duel reload`, then `/duel mapload flat_arena`.
3. Paste the approved Christmas build (`Duels_Arena_Christmas_draft8.litematic`, or a later approved draft) at the arena, aligned so the pit centre is -141, -320 and the floor is Y 171. Check the starting plates. Draft 8 has 263 `black_wool_slab` blocks in the trees outside the pit; they exist on Minecraft 26.3 but not 26.2, so a 26.2 server will leave them out.
4. Run `/duel mapsave winter_arena`, `/duel mapload flat_arena`, then `/duel reload` to unlock it in the menu.

Only the pit switches with the map. The recolored walls, seats and island stay up for every map until the original build is restored, so keep the pre-paste backup. The pit-edge pillars do switch: older maps bring back stone pillars unless seasonal copies are saved.

## 4. Check in game

- The map menu shows all maps, and each opens the rules for the map you clicked.
- Run Winter Arena, then each other map. The pit must return to Flat Arena after every match.
- Run 1v1, 2v2 and 3v3 on Winter Arena. Expect one plate per side, a pair with a one-block floor gap, then the first plate with two slightly in front. Players should stand still on their plates through the countdown.

## 5. Duel titles

Do these in order, or players see boxes instead of titles:

1. Install the plugin build.
2. Copy `assets/warzoneduels` from `resource-pack/` into `plugins/Nexo/pack/assets/warzoneduels`, replacing the older copy, then rebuild and publish the Nexo pack.
3. Set `settings.animated-hud-pack: true` and run `/duel reload`. It was already on for SMP TEST, so turn it off before step 1 and back on here.
