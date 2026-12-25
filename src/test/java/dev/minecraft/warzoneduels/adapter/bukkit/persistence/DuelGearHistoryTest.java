package dev.minecraft.warzoneduels.adapter.bukkit.persistence;

import dev.minecraft.warzoneduels.domain.DuelEndReason;
import dev.minecraft.warzoneduels.domain.DuelMatchType;
import dev.minecraft.warzoneduels.domain.analytics.DuelGear;
import dev.minecraft.warzoneduels.domain.analytics.DuelRecord;
import dev.minecraft.warzoneduels.domain.analytics.DuelRecordParticipant;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** REQ-049: starting gear is kept with the match, and history from before it stays readable. */
class DuelGearHistoryTest {
    private static final DuelGear GEAR = new DuelGear(null,
        new DuelGear.Piece("netherite_chestplate", "silence", "redstone", null, null), null, null,
        "netherite_sword", "shield");

    @Test
    void gearIsStoredPerPlayer() throws Exception {
        try (Connection connection = database()) {
            DuelAnalyticsStore store = DuelAnalyticsTransactionTest.store(connection);
            store.insert(record("geared"));
            var stored = store.findRecent(1).getFirst().participants();
            assertEquals(GEAR, stored.get(0).gear());
            assertNull(stored.get(1).gear());
        }
    }

    @Test
    void historyFromBeforeGearIsKeptAndHasNone() throws Exception {
        try (Connection connection = database()) {
            DuelAnalyticsStore store = DuelAnalyticsTransactionTest.store(connection);
            store.insert(record("old"));
            try (var statement = connection.createStatement()) {
                statement.executeUpdate("ALTER TABLE duel_record_participants DROP COLUMN gear");
            }
            store = DuelAnalyticsTransactionTest.store(connection);
            var old = store.findRecent(1).getFirst().participants();
            assertEquals(2, old.size());
            assertTrue(old.stream().allMatch(participant -> participant.gear() == null));
            store.insert(record("new"));
            assertEquals(2, store.countAll());
        }
    }

    @Test
    void damagedGearDoesNotHideTheMatch() throws Exception {
        try (Connection connection = database()) {
            DuelAnalyticsStore store = DuelAnalyticsTransactionTest.store(connection);
            store.insert(record("damaged"));
            try (var statement = connection.createStatement()) {
                statement.executeUpdate("UPDATE duel_record_participants SET gear = 'nonsense'");
            }
            assertNull(store.findRecent(1).getFirst().participants().getFirst().gear());
        }
    }

    private static Connection database() throws Exception {
        return DriverManager.getConnection("jdbc:h2:mem:" + UUID.randomUUID());
    }

    private static DuelRecord record(String reference) {
        UUID first = UUID.randomUUID(), second = UUID.randomUUID();
        return new DuelRecord(reference, 1, 2, 1, first, "A", second, "B", first, "A", second, "B",
            "arena", "Arena", "default", "keep", DuelEndReason.KILL, true, 0, 0, DuelMatchType.NORMAL, 1,
            List.of(new DuelRecordParticipant(first, "A", 1, true, GEAR),
                new DuelRecordParticipant(second, "B", 2, false)));
    }
}
