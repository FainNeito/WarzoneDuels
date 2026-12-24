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

## 4. Add the pit region

Do this on every server whose spawn region denies building, production included. Without it, players who are not operators cannot place blocks, light fires or use anchors in a duel. Operators bypass WorldGuard, so an operator test does not show the problem.

The spawn region must cover the whole coliseum and deny building and explosions there. If it does not, protect the coliseum first. Then add one region over the pit only:

```yaml
duels_pit:
  type: poly2d
  min-y: 173
  max-y: 254
  priority: 20
  flags:
    build: allow
    block-break: allow
    block-place: allow
    pvp: allow
    use: allow
    interact: allow
    lighter: allow
    tnt: allow
    other-explosion: allow
    respawn-anchors: allow
    lava-flow: allow
    water-flow: allow
    vehicle-place: allow
    vehicle-destroy: allow
  owners: {}
  members: {}
  points:
    - {x: -2490, z: -1471}
    - {x: -2488, z: -1477}
    - {x: -2484, z: -1483}
    - {x: -2483, z: -1484}
    - {x: -2477, z: -1488}
    - {x: -2471, z: -1490}
    - {x: -2461, z: -1490}
    - {x: -2455, z: -1488}
    - {x: -2449, z: -1484}
    - {x: -2448, z: -1483}
    - {x: -2444, z: -1477}
    - {x: -2442, z: -1471}
    - {x: -2442, z: -1461}
    - {x: -2444, z: -1455}
    - {x: -2448, z: -1449}
    - {x: -2449, z: -1448}
    - {x: -2455, z: -1444}
    - {x: -2461, z: -1442}
    - {x: -2471, z: -1442}
    - {x: -2477, z: -1444}
    - {x: -2483, z: -1448}
    - {x: -2484, z: -1449}
    - {x: -2488, z: -1455}
    - {x: -2490, z: -1461}
```

These numbers are for a pit centered at X -2466, Z -1466 with its floor at Y 204. If the arena is somewhere else, move every point by the same X and Z distance as the center. Use the floor Y minus 31 for `min-y` and plus 50 for `max-y`. For the default arena (-141, -320, floor Y 171), add 2325 to each X and 1146 to each Z, and use Y 140 to 221.

1. Back up `regions.yml` for the arena's world. The folder in `plugins/WorldGuard/worlds/` has the world's exact name, capitals included.
2. List the regions that overlap the pit. `priority` must be higher than all of them. Check their denied flags too: add an `allow` for any other flag that duels need.
3. Run `/rg save`, then add `duels_pit` under `regions:` in that file. Leave every other region alone.
4. Run `/rg reload`. No restart is needed. Check it with `/rg info -w <world> duels_pit`.
5. Keep WarzoneDuels running while the region is in place, because it is what limits building in the pit to duelists. If you remove or disable the plugin, remove this region first.
6. Test with accounts that are not operators. In a duel: place blocks, light a fire, use an anchor and crystal, and hit each other at the pit edge. Outside a duel: building must fail in the pit, on the walls and in the stands.

## 5. Check in game

- The map menu shows all maps, and each opens the rules for the map you clicked.
- Run Winter Arena, then each other map. The pit must return to Flat Arena after every match.
- Run 1v1, 2v2 and 3v3 on Winter Arena. Expect one plate per side, a pair with a one-block floor gap, then the first plate with two slightly in front. Players should stand still on their plates through the countdown.

## 6. Duel titles

Do these in order, or players see boxes instead of titles:

1. Install the plugin build.
2. Copy `assets/warzoneduels` from `resource-pack/` into `plugins/Nexo/pack/assets/warzoneduels`, replacing the older copy, then rebuild and publish the Nexo pack.
3. Set `settings.animated-hud-pack: true` and run `/duel reload`. It was already on for SMP TEST, so turn it off before step 1 and back on here.
