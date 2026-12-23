package dev.minecraft.warzoneduels.domain;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchFeatsTest {
    private final UUID a = UUID.randomUUID();
    private final UUID b = UUID.randomUUID();
    private final UUID c = UUID.randomUUID();
    private final UUID d = UUID.randomUUID();
    private final UUID e = UUID.randomUUID();
    private final UUID f = UUID.randomUUID();

    @Test void soloWinIsQuickUpToThirtySecondsAndFlawlessOnlyUnhurt() {
        var duel = duel(List.of(a), List.of(b));
        var feats = begun();
        assertEquals(Map.of(a, Set.of(DuelFeat.QUICK_WIN, DuelFeat.FLAWLESS_WIN)), feats.earned(duel, a, DuelEndReason.KILL, 31_000));
        assertEquals(Map.of(a, Set.of(DuelFeat.FLAWLESS_WIN)), feats.earned(duel, a, DuelEndReason.KILL, 31_001));
        feats.hurt(b);
        assertTrue(feats.earned(duel, a, DuelEndReason.KILL, 90_000).get(a).contains(DuelFeat.FLAWLESS_WIN));
        feats.hurt(a);
        assertEquals(Map.of(a, Set.of()), feats.earned(duel, a, DuelEndReason.KILL, 90_000));
    }

    @Test void onlyKillsCountAndAnInterruptedMatchKeepsNoTimedCredit() {
        var duel = duel(List.of(a), List.of(b));
        assertTrue(begun().earned(duel, a, DuelEndReason.DISCONNECT_TIMEOUT, 2_000).isEmpty());
        assertTrue(begun().earned(duel, null, DuelEndReason.DRAW, 2_000).isEmpty());
        assertEquals(Map.of(a, Set.of()), new MatchFeats().earned(duel, a, DuelEndReason.KILL, 2_000));
    }

    @Test void teamWinsCreditEveryMemberButNeverSoloFeats() {
        assertEquals(Map.of(a, Set.of(DuelFeat.DUO_WIN), b, Set.of(DuelFeat.DUO_WIN)),
            begun().earned(duel(List.of(a, b), List.of(c, d)), b, DuelEndReason.KILL, 2_000));
        assertEquals(Set.of(DuelFeat.TRIO_WIN),
            begun().earned(duel(List.of(a, b, c), List.of(d, e, f)), a, DuelEndReason.KILL, 2_000).get(c));
    }

    @Test void outnumberedNeedsTwoLivingOpponentsWhenTheLastTeammateFalls() {
        var duel = duel(List.of(a, b), List.of(c, d));
        var clutch = begun();
        clutch.eliminated(duel, Set.of(b));
        clutch.eliminated(duel, Set.of(b, c));
        var earned = clutch.earned(duel, a, DuelEndReason.KILL, 60_000);
        assertTrue(earned.get(a).contains(DuelFeat.OUTNUMBERED_WIN));
        assertEquals(Set.of(DuelFeat.DUO_WIN), earned.get(b));

        var even = begun();
        even.eliminated(duel, Set.of(c));
        even.eliminated(duel, Set.of(b, c));
        assertEquals(Set.of(DuelFeat.DUO_WIN), even.earned(duel, a, DuelEndReason.KILL, 60_000).get(a));

        var restarted = new MatchFeats();
        restarted.eliminated(duel, Set.of(b));
        assertEquals(Set.of(DuelFeat.DUO_WIN), restarted.earned(duel, a, DuelEndReason.KILL, 60_000).get(a));
    }

    private static MatchFeats begun() {
        var feats = new MatchFeats();
        feats.begin(1_000);
        return feats;
    }

    private static ActiveDuel duel(List<UUID> one, List<UUID> two) {
        return new ActiveDuel(one.size() == 1 ? DuelMatchType.NORMAL : DuelMatchType.PARTY, team(one), team(two), new DuelSettings(), 0L);
    }

    private static MatchTeam team(List<UUID> players) {
        return new MatchTeam(UUID.randomUUID(), players.stream()
            .map(id -> new MatchParticipant(id, id.toString().substring(0, 8))).toList());
    }
}
