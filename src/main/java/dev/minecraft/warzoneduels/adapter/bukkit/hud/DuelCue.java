package dev.minecraft.warzoneduels.adapter.bukkit.hud;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/** Frame and sound timelines of the duel titles. Rows and schedules match tools/hud/generate.py. */
enum DuelCue {
    COUNT_1(countdownTicks(), 6, 0, countdownSounds(1)),
    COUNT_2(countdownTicks(), 6, 0, countdownSounds(2)),
    COUNT_3(countdownTicks(), 6, 0, countdownSounds(3)),
    COUNT_4(countdownTicks(), 6, 0, countdownSounds(4)),
    COUNT_5(countdownTicks(), 6, 0, countdownSounds(5)),
    // The halves of the word meet on tick 3.
    FIGHT(new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 13, 15, 17, 19}, 10, 6, List.of(
        note(0, "entity.player.attack.sweep", 0.5f, 1.2f),
        note(3, "block.note_block.basedrum", 0.9f, 0.6f),
        note(3, "block.anvil.land", 0.25f, 1.5f),
        note(3, "block.note_block.bell", 0.5f, 1.414f),
        note(3, "block.note_block.pling", 0.4f, 1.414f),
        note(4, "entity.player.attack.crit", 0.5f, 0.9f),
        note(8, "block.note_block.basedrum", 0.6f, 0.8f))),
    // Letters land every other tick from tick 2; the blade cuts on tick 14.
    DEFEAT(everyOtherTick(), 24, 10, List.of(
        note(0, "block.note_block.basedrum", 0.35f, 0.9f),
        note(2, "block.note_block.basedrum", 0.35f, 0.85f),
        note(4, "block.note_block.basedrum", 0.35f, 0.8f),
        note(6, "block.note_block.basedrum", 0.35f, 0.75f),
        note(8, "block.note_block.basedrum", 0.4f, 0.7f),
        note(10, "block.note_block.basedrum", 0.4f, 0.65f),
        note(14, "entity.player.attack.sweep", 0.6f, 0.6f),
        note(14, "block.anvil.land", 0.18f, 0.6f),
        note(16, "block.note_block.bass", 0.68f, 0.841f),
        note(21, "block.note_block.bass", 0.64f, 0.707f),
        note(26, "block.note_block.bass", 0.6f, 0.561f),
        note(26, "block.fire.extinguish", 0.15f, 0.6f))),
    // A bell arpeggio climbs with the letters into the KOTH "Triumph" finish on tick 14.
    VICTORY(everyOtherTick(), 24, 10, List.of(
        note(0, "block.note_block.bell", 0.45f, 0.707f),
        note(0, "block.note_block.harp", 0.35f, 0.707f),
        note(4, "block.note_block.bell", 0.45f, 0.891f),
        note(8, "block.note_block.bell", 0.45f, 1.059f),
        note(12, "block.note_block.bell", 0.45f, 1.189f),
        note(14, "block.note_block.bell", 0.5f, 1.414f),
        note(14, "block.note_block.pling", 0.4f, 1.414f),
        note(14, "ui.toast.challenge_complete", 0.6f, 1f),
        note(14, "entity.firework_rocket.large_blast", 0.5f, 1f),
        note(19, "entity.firework_rocket.twinkle", 0.45f, 1f),
        note(24, "block.note_block.bell", 0.5f, 1.782f),
        note(24, "block.amethyst_block.chime", 0.5f, 1f)));

    static final int FRAMES = 16;

    record Note(int tick, String key, float volume, float pitch) {
    }

    private final int[] frameTicks;
    private final int hold;
    private final int fade;
    private final List<Note> sounds;

    DuelCue(int[] frameTicks, int hold, int fade, List<Note> sounds) {
        this.frameTicks = frameTicks;
        this.hold = hold;
        this.fade = fade;
        this.sounds = sounds;
    }

    /** The animated cue for a countdown second, or null above five. */
    static DuelCue countdown(int second) {
        return second >= 1 && second <= 5 ? values()[second - 1] : null;
    }

    int row() {
        return ordinal();
    }

    int[] frameTicks() {
        return frameTicks.clone();
    }

    int hold() {
        return hold;
    }

    int fade() {
        return fade;
    }

    List<Note> sounds() {
        return sounds;
    }

    /** The frame starting on this tick, or a negative number when none does. */
    int frameAt(int tick) {
        return Arrays.binarySearch(frameTicks, tick);
    }

    int lastFrameTick() {
        return frameTicks[FRAMES - 1];
    }

    int lastTick() {
        return Math.max(lastFrameTick(), sounds.getLast().tick());
    }

    List<Note> soundsAt(int tick) {
        return sounds.stream().filter(sound -> sound.tick() == tick).toList();
    }

    private static int[] countdownTicks() {
        return new int[]{0, 1, 2, 3, 4, 5, 6, 7, 9, 11, 13, 14, 15, 16, 17, 18};
    }

    private static int[] everyOtherTick() {
        return IntStream.range(0, 16).map(frame -> frame * 2).toArray();
    }

    /** A bell that climbs each second, over a heartbeat that quickens for the last two. */
    private static List<Note> countdownSounds(int second) {
        float[] pitch = {1.189f, 1.059f, 0.891f, 0.794f, 0.707f};
        List<Note> notes = new ArrayList<>();
        notes.add(note(0, "block.note_block.bell", 0.5f, pitch[second - 1]));
        notes.add(note(0, "block.note_block.basedrum", 0.6f, 0.6f));
        notes.add(note(3, "block.note_block.hat", 0.15f, 0.8f));
        int beat = second == 1 ? 5 : second == 2 ? 10 : 20;
        for (int tick = beat; tick < 20; tick += beat) {
            notes.add(note(tick, "block.note_block.basedrum", 0.4f, 0.7f));
        }
        return List.copyOf(notes);
    }

    private static Note note(int tick, String key, float volume, float pitch) {
        return new Note(tick, key, volume, pitch);
    }
}
