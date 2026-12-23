# WarzoneDuels animated titles

## Installation on Minecraft Java 26.2

1. Stage the accompanying WarzoneDuels JAR in the test server's plugins directory as the single WarzoneDuels version.
2. With Nexo, copy the resource pack's `assets/warzoneduels` directory into `plugins/Nexo/pack/assets/warzoneduels`. Build and distribute the combined server pack through the existing Nexo workflow. For a standalone server-delivered pack, distribute the supplied pack ZIP through the server's normal resource-pack settings.
3. `settings.animated-hud-pack` is `true` in new configs. An existing server keeps its own value, so set it to `true` only after players receive the combined pack. If it is on while the pack lacks these files, players see boxes instead of titles. Set it to `false` for plain text titles.
4. Test 1v1 and a team match. Confirm the countdown number, FIGHT at release, victory for the winning roster, and defeat after respawn for a dead opponent. A draw should have no victory or defeat cue. Test a client declining the server pack too.

The five final countdown numbers, start, defeat and victory each have sixteen transparent frames. Countdown and start frames advance as often as every tick, results every two ticks, using the font `warzoneduels:duel_hud`. Countdowns over five begin with native numerals. The match subtitle uses the real team size and map name. The pack adds no global font overrides. The plugin only knows that a server pack loaded, not what it contains, so the administrator must include these assets.

Every cue has its own vanilla sounds on the same timeline, defined in `DuelCue`. Players using native titles hear the same sounds. A dead participant sees and hears the result after respawn.

The artwork uses the name and tag glyphs from FainNeito/EnthusiaZoneTitles (b5c67f7) and the combat, defeat and victory icons from FainNeito/Enthusia-Pack (fc3748c). Run `python tools/hud/generate.py` with Pillow to regenerate the eight atlases, and keep its frame schedule in step with `DuelCue`.
