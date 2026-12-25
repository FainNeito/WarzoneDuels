# WarzoneDuels requirements

### REQ-035 - Match status for other plugins

THE SYSTEM SHALL register a main-thread DuelStatusApi with Bukkit's ServicesManager that tells other plugins, without permission checks or player messages, whether a player is in a match and whether a player is watching one.

THE SYSTEM SHALL count a player as in a match from the moment their one-versus-one request or party challenge is accepted by every player it needs, through a queued start, arena preparation and the start countdown, until the duel ends or that player is eliminated.

THE SYSTEM SHALL NOT count a challenge that has been sent but not yet accepted, a player who has been eliminated, or a watcher as in a match, and SHALL report a player who is watching a duel as watching only while their watch session is active.

IF DuelStatusApi is called off the main thread THEN THE SYSTEM SHALL throw IllegalStateException rather than read match state concurrently.

### REQ-034 - Personal duel blocks

WHEN a player runs /duel block, /duel unblock or /duel blocked with warzoneduels.command.block THE SYSTEM SHALL add, remove or list that player's blocked UUIDs, refuse self-blocks, and persist each change in duel-blocks.yml through a same-directory temporary file before confirming it.

IF either player in a one-versus-one challenge, any cross-team pair in a party challenge, or an invitee and any member of the inviting party blocks the other THEN THE SYSTEM SHALL refuse the challenge builder, the sent request, the acceptance of a pending request, the party challenge, the party invitation or the acceptance of a party invitation without telling the sender which player set the block.

IF the duel block file cannot be read THEN THE SYSTEM SHALL refuse new challenges and party invitations rather than treat the block list as empty, and SHALL retry reading it on /duel reload.

IF a block change cannot be saved THEN THE SYSTEM SHALL report that change as failed and keep the previous block list in effect without pausing other duels.

WHEN the system suggests player names for duel commands THE SYSTEM SHALL suggest only players the sender can see.

THE SYSTEM SHALL register a main-thread DuelBlockApi with Bukkit's ServicesManager that checks and sets the same blocks for other plugins without permission checks or player messages, and SHALL NOT affect matches already accepted or running.

### REQ-033 - Preserve eliminated party participants on reload

WHEN an active duel is saved and resumed after a plugin reload THE SYSTEM SHALL persist and restore eliminated roster UUIDs before rebuilding the participant index, exclude eliminated players from recovery teleports, and interpret legacy saves without elimination data as having no eliminated players.

### REQ-032 - Truthful SPEAR history failure reporting

IF SPEAR history append fails after a state replacement succeeds THEN THE SYSTEM SHALL report a history warning without reporting that the persisted transition failed or weakening phase gates.

### REQ-031 - Party same-IP admission

WHEN party rosters are checked before admission THE SYSTEM SHALL enforce the configured same-IP restriction across every opposing participant pair while allowing shared teammate addresses and preserving the allow-same-IP opt-out and missing-address behavior.

### REQ-030 - Compatible historical analytics

IF a stored analytics row has an unknown match type THEN THE SYSTEM SHALL read that row as NORMAL without modifying persisted data or breaking recent and player-specific queries.

Date: 2026-09-17

This is a brownfield SPEAR adoption. Requirements describing behavior that predates adoption are baseline requirements and do not claim historical red/green evidence.

### REQ-001 - Preserve existing one-versus-one behavior

WHEN two individual players complete the existing challenge flow THE SYSTEM SHALL preserve the current one-versus-one rules, safety, persistence, statistics, spoils, spectator, and recovery behavior.

### REQ-002 - Equal competitive teams

IF a proposed match has empty, duplicate, oversized, overlapping, or unequal rosters THEN THE SYSTEM SHALL reject the match before arena preparation or economic mutation.

### REQ-003 - Duel Party ownership

THE SYSTEM SHALL provide lightweight Duel Parties with one leader, one to three unique members, and no dependency on guild membership.

### REQ-004 - Controlled party membership

WHEN a Duel Party leader invites, removes, or transfers leadership THE SYSTEM SHALL enforce leader authority, membership uniqueness, the three-player limit, and explicit invite acceptance.

### REQ-005 - Roster locking

WHILE a Duel Party participates in a pending or accepted challenge THE SYSTEM SHALL prevent joins, leaves, removals, disbanding, and leadership changes until that challenge terminates.

### REQ-006 - Challenge contracts

WHEN a leader challenges another equally sized Duel Party THE SYSTEM SHALL snapshot both rosters and selected rules into a separately expiring challenge contract.

### REQ-007 - Unanimous acceptance

WHEN a Duel Party challenge is pending THE SYSTEM SHALL start no match until every snapshotted participant has accepted and all start-time safety checks still pass.

### REQ-008 - Party commands

THE SYSTEM SHALL expose create, invite, accept, inspect, leave, kick, and disband operations through the `/duel party` command hierarchy with permission-aware help and tab completion.

### REQ-009 - Team-aware match execution

WHEN a valid one-versus-one, two-versus-two, or three-versus-three challenge becomes ready THE SYSTEM SHALL prepare every participant, assign a team spawn, prevent teammate damage, and declare victory only when an opposing team is fully eliminated.

### REQ-010 - Disconnect and interruption safety

IF a participant disconnects or the server interrupts a party match THEN THE SYSTEM SHALL apply the configured forfeit or recovery policy without duplicating rewards, losing archived loadouts, or recording an invented result.

### REQ-011 - Team-aware outcomes

WHEN a party match ends THE SYSTEM SHALL restore all participants and apply wagers, spoils, statistics, analytics, announcements, and cleanup according to an explicit team policy.

### REQ-012 - Guild separation

THE SYSTEM SHALL keep guild membership, champion appointments, wars, settlements, and war resolution outside the Duel Party core until a separately approved integration requirement exists.

### REQ-013 - Architectural isolation

THE SYSTEM SHALL keep new party, challenge, and match rules independent of Bukkit and Paper while adapters translate commands, events, persistence, and server state.

### REQ-014 - SPEAR workflow

WHEN WarzoneDuels behavior changes THE SYSTEM SHALL maintain EARS requirements, linked tasks, red and green evidence for new behavior, architectural review, and clean-build verification before producing a test artifact.

### REQ-015 - Configurable duel duration

WHEN a duel is released THE SYSTEM SHALL leave its duration unlimited when configured to zero and otherwise end it as a draw after the configured number of seconds.

### REQ-016 - Explosive combat attribution

WHEN a duel participant causes crystal, respawn-anchor, or explosive-minecart damage THE SYSTEM SHALL attribute that damage to the participant, prevent damage to their teammates, and use the attributed opposing participant for spoils selection.

### REQ-017 - Simultaneous team elimination

IF both duel teams become fully eliminated during the same server tick THEN THE SYSTEM SHALL conclude the match as a draw without awarding spoils and restore every simultaneously defeated participant's archived pre-duel loadout after respawn, as amended by REQ-043.

### REQ-018 - Paper 26 platform baseline

THE SYSTEM SHALL build and run on Java 25 against stable Paper 26.2 while providing a pinned Paper 26.3 compatibility verification profile.

### REQ-019 - Party playtest regressions

WHEN a duel starts THE SYSTEM SHALL send every participant to the correct team spawn before the opening countdown and identify the entire winning party in the victory announcement.

### REQ-020 - Leader departure

WHEN an unlocked Duel Party leader leaves the party or disconnects THE SYSTEM SHALL disband that party and remove its memberships and invitations.

### REQ-021 - Vanilla explosive self-damage

WHEN a participant damages themselves with an explosive THE SYSTEM SHALL allow self-damage while continuing to prevent explosive damage to other members of their team.

### REQ-022 - Atomic analytics records

WHEN a duel result is persisted THE SYSTEM SHALL store its parent and participant records atomically, roll back failed inserts, and preserve any caller-owned transaction and connection mode.

IF analytics rollback fails THEN THE SYSTEM SHALL discard the uncertain connection without restoring auto-commit or reusing it for later writes.

### REQ-023 - Expired roster reuse

WHEN a leader creates a challenge after an earlier challenge expires THE SYSTEM SHALL release expired roster locks before checking availability without requiring an intermediate lookup.

### REQ-024 - Match type consistency

IF a match contains multiple participants per team and its type is not PARTY THEN THE SYSTEM SHALL reject it while preserving valid singleton matches.

### REQ-025 - Reliable SPEAR validation and state

WHEN SPEAR tooling validates requirements or changes phase THE SYSTEM SHALL reject missing requirement clauses and malformed state, replace state through a same-directory temporary file, and preserve the prior state if replacement fails.

### REQ-026 - Advancement evidence counters

WHEN a valid duel challenge is sent, captured spoils are withdrawn, all surviving participants agree to a draw, or a duel winner satisfies an approved ruleset or low-health condition THE SYSTEM SHALL persist the corresponding per-player advancement evidence counter in stats.yml without changing ordinary match statistics.

### REQ-027 - Advancement evidence semantics

WHEN a one-versus-one challenger wins with a non-default ruleset THE SYSTEM SHALL record challenger-custom-rules evidence, WHEN a player wins with Ender Pearls and Wind Charges both disabled THE SYSTEM SHALL record restricted-mobility evidence, and WHEN a one-versus-one kill winner has less than four health points before post-duel healing THE SYSTEM SHALL record low-health evidence.

### REQ-028 - Advancement integration boundary

THE SYSTEM SHALL expose only durable WarzoneDuels evidence needed by the advancement consumer and SHALL NOT implement guild-war achievements, spectator-betting achievements, or reward payouts as part of this slice.

### REQ-029 - Persistent duel cooldowns and repeat-opponent prevention

WHEN a duel concludes normally THE SYSTEM SHALL persist the completion time of every participant and every cross-team UUID pair before recording advancement-bearing match statistics.

WHILE any participant has a remaining duel cooldown or any cross-team pair has a remaining repeat-opponent cooldown THE SYSTEM SHALL reject challenges, acceptance, and queued or immediate match starts with the affected players and remaining wait.

THE SYSTEM SHALL default settings.duel-cooldown-seconds to 300 and settings.repeat-opponent-cooldown-seconds to 86400, allow either setting to be disabled independently with zero, and apply configuration reloads without clearing history or interrupting active duels.

IF cooldown history cannot be read or written safely THEN THE SYSTEM SHALL refuse new duels and withhold new match-result and challenge-sent advancement evidence rather than reset protection.

WHEN a valid challenge is sent THE SYSTEM SHALL credit challenge-sent advancement evidence at most once per unordered cross-team UUID pair within the configured repeat-opponent window, including challenges that expire or are declined.

THE SYSTEM SHALL preserve existing statistics and earned advancements, exclude cancelled requests and interrupted server-shutdown matches from completed-duel cooldowns, and prevent relogging, party recreation, leader changes, or swapped challenger roles from clearing recent history.

### REQ-036 - Individual team starting plates

WHEN a 2v2 or 3v3 map loads THE SYSTEM SHALL give each occupied roster slot its own starting plate matching the original 1v1 spawn on that side before teleporting the players.

WHEN a 2v2 map loads THE SYSTEM SHALL replace the 1v1 plate on each side with two 3x3 plates centred on it, one block apart, and fill the gap with the surrounding floor.

WHEN a 3v3 map loads THE SYSTEM SHALL keep the 1v1 plate and add one 3x3 plate slightly forward on its left and right.

WHILE the countdown is active THE SYSTEM SHALL let a player settle onto their plate, and SHALL return them to it if any movement, however small, takes them off their assigned block.

THE SYSTEM SHALL preserve the saved map and the original 1v1 layout.

IF occupied team starting plates overlap or fall outside the usable map THEN THE SYSTEM SHALL cancel preparation before teleporting combatants and identify the invalid layout.

### REQ-037 - Animated duel titles

WHEN the opening countdown ticks or combat opens THE SYSTEM SHALL present the current cue without changing movement locks or fight timing.

WHEN a duel has a winning team THE SYSTEM SHALL present victory to connected winners and defeat to connected opponents, deferring the result for a dead player until respawn.

THE SYSTEM SHALL offer a namespaced bitmap animation pack and readable native titles for clients without the configured server pack.

WHEN a losing participant receives their defeat title THE SYSTEM SHALL play a descending bass phrase, including after respawn and with the native title fallback.

WHILE the last frame of a fight, victory or defeat title is held THE SYSTEM SHALL show it without loose sparks or confetti.

WHEN a duel title is presented THE SYSTEM SHALL play that cue's sounds on the same timeline as its frames, and SHALL stop both when another cue replaces it or the player leaves.

### REQ-038 - Seasonal arena maps

WHEN the map menu opens THE SYSTEM SHALL give every configured map, up to 21, its own slot and select that same map when its slot is clicked.

WHILE one to three maps are configured THE SYSTEM SHALL keep the original menu positions.

WHILE the Winter Arena has no saved snapshot THE SYSTEM SHALL show it as unavailable and keep every other map selectable.

WHEN a permitted player completes a map command THE SYSTEM SHALL suggest every configured map id.

### REQ-042 - Enthusia chat theme

THE SYSTEM SHALL present its chat messages in the Enthusia production palette, with a gold plugin tag, or a red tag on errors.

WHEN the configuration loads with a message still equal to the version 1.0.5 default THE SYSTEM SHALL use the current default wording, and SHALL keep every message an administrator changed.

### REQ-043 - Match state integrity

WHEN a duel starts, ends, is drawn, is canceled or is interrupted THE SYSTEM SHALL keep each participant's items, wager and movement state consistent.

IF a stored data file cannot be parsed THEN THE SYSTEM SHALL keep a copy of the unreadable file before writing a new one and log its name.

WHEN an administrator sets a spawn, spectator or exit location THE SYSTEM SHALL store the centre of the block.

THE SYSTEM SHALL show its chat tag once per message.

### REQ-044 - Evidence for harder duel milestones

WHEN a duel ends by a kill THE SYSTEM SHALL record for each member of the winning team the distinct opponents they have beaten, up to 100, and the distinct maps they have won on.

WHEN a 2v2 or 3v3 duel ends by a kill THE SYSTEM SHALL credit each winner with a win of that team size.

WHEN the last living member of a team wins by a kill after standing alone against two or more living opponents THE SYSTEM SHALL credit that player with an outnumbered win.

WHEN a 1v1 duel ends by a kill within 30 seconds of combat opening THE SYSTEM SHALL credit the winner with a quick win.

WHEN a 1v1 duel ends by a kill and the winner took no damage since combat opened THE SYSTEM SHALL credit the winner with a flawless win.

IF the server restarted during a match THEN THE SYSTEM SHALL withhold quick, flawless and outnumbered credit for that match.

THE SYSTEM SHALL keep these records across restarts and SHALL leave existing statistics unchanged.

### REQ-045 - Safe arena map saves

IF saving an arena map fails or is interrupted THEN THE SYSTEM SHALL keep the previously saved version of that map usable.

### REQ-046 - Paired same-IP exemption

WHEN two opposing players share an IP and same-IP protection is enabled THE SYSTEM SHALL block the pair unless both players have the duel IP exemption.

### REQ-047 - Arena world that loads late

WHILE the configured arena world is not loaded THE SYSTEM SHALL refuse new duels and SHALL NOT substitute another world for it.

WHEN the configured arena world loads THE SYSTEM SHALL use that world for the arena without a manual reload.

### REQ-048 - Match lifecycle for other plugins

WHEN every participant has been placed in the prepared arena THE SYSTEM SHALL announce the match to other plugins with a unique match ID, its arena bounds and its participants.

WHEN an announced match stops using the arena for any reason THE SYSTEM SHALL announce its release exactly once, before participants are moved out or the arena is reset.

### REQ-049 - Gear worn into a duel

WHEN a duel starts THE SYSTEM SHALL note the armor, trims, dyes, offhand item and main weapon each participant brought into it.

WHEN a duel is recorded THE SYSTEM SHALL store that starting gear with each participant, and SHALL NOT store item names, lore, enchantments, container contents or the rest of the inventory.

IF a duel resumes after a restart THEN THE SYSTEM SHALL take the starting gear from the saved pre-duel loadout.

IF the starting gear is missing or unreadable THEN THE SYSTEM SHALL record the duel without it.
