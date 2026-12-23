package dev.minecraft.warzoneduels.adapter.bukkit.hud;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DuelCueTest {
    @Test
    void everyCueSchedulesSixteenFramesAndASoundOnItsFirstTick() {
        for (DuelCue cue : DuelCue.values()) {
            assertEquals(DuelCue.FRAMES, cue.frameTicks().length, cue.name());
            for (int i = 0; i < DuelCue.FRAMES; i++) {
                assertEquals(i, cue.frameAt(cue.frameTicks()[i]), cue.name());
                if (i > 0) assertTrue(cue.frameTicks()[i] > cue.frameTicks()[i - 1], cue.name());
            }
            assertFalse(cue.soundsAt(0).isEmpty(), cue.name());
            assertEquals(cue.sounds().size(), java.util.stream.IntStream.rangeClosed(0, cue.lastTick())
                .map(tick -> cue.soundsAt(tick).size()).sum(), cue.name());
            assertTrue(cue.sounds().stream().allMatch(s -> s.volume() > 0 && s.volume() <= 1 && s.pitch() >= .5f && s.pitch() <= 2));
        }
    }

    @Test
    void aCountdownFitsInsideItsSecondAndRisesTowardsTheFight() {
        float previous = 0;
        for (int second = 5; second >= 1; second--) {
            DuelCue cue = DuelCue.countdown(second);
            assertEquals(second - 1, cue.row());
            assertTrue(cue.lastTick() < 20);
            float pitch = cue.soundsAt(0).getFirst().pitch();
            assertTrue(pitch > previous);
            previous = pitch;
        }
        assertNull(DuelCue.countdown(6));
    }

    @Test
    void defeatPhraseDescends() {
        var bass = DuelCue.DEFEAT.sounds().stream().filter(s -> s.key().endsWith("note_block.bass")).toList();
        assertTrue(bass.size() >= 2);
        for (int i = 1; i < bass.size(); i++) {
            assertTrue(bass.get(i).pitch() < bass.get(i - 1).pitch());
            assertTrue(bass.get(i).tick() > bass.get(i - 1).tick());
        }
    }
}
