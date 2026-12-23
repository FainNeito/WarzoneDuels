package dev.minecraft.warzoneduels.adapter.bukkit.hud;

import dev.minecraft.warzoneduels.adapter.bukkit.chat.DuelChat;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

/** Plays server-timed title frames and their sounds, with native titles for clients without the pack. */
public final class DuelHud {
    private static final Key FONT = Key.key("warzoneduels", "duel_hud");
    private static final TextColor GOLD = TextColor.fromHexString(DuelChat.ACCENT);
    private static final TextColor BODY = TextColor.fromHexString(DuelChat.BODY);
    private static final TextColor SEPARATOR = TextColor.fromHexString(DuelChat.SEPARATOR);
    private static final TextColor EMBER = TextColor.color(0xFF4936);
    // Keeps a frame on screen through a short lag spike; the next frame replaces it.
    private static final int FRAME_STAY = 10;
    private final JavaPlugin plugin;
    private final Map<UUID, BukkitTask> playing = new HashMap<>();
    private record Result(boolean won, boolean team) {}
    private final Map<UUID, Result> respawnResults = new HashMap<>();

    public DuelHud(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void countdown(Player player, int seconds, String matchSize, String mapName) {
        Component caption = Component.text(matchSize, GOLD)
            .append(Component.text(" • ", SEPARATOR)).append(Component.text(mapName, BODY));
        Component number = Component.text(seconds, seconds <= 2 ? EMBER : GOLD);
        DuelCue cue = DuelCue.countdown(seconds);
        if (cue != null) {
            play(player, cue, number, caption);
            return;
        }
        stop(player.getUniqueId());
        if (player.isOnline()) {
            player.showTitle(Title.title(number, caption, times(24, 0)));
            play(player, new DuelCue.Note(0, "block.note_block.hat", 0.3f, 0.8f));
        }
    }

    public void fight(Player player) {
        play(player, DuelCue.FIGHT, Component.text("FIGHT!", EMBER), Component.empty());
    }

    public void result(Player player, boolean won, boolean team) {
        if (player.isDead()) {
            stop(player.getUniqueId());
            // Encode the complete result so it survives the match being cleaned up before respawn.
            respawnResults.put(player.getUniqueId(), new Result(won, team));
            return;
        }
        String caption = team ? (won ? "Your team won the duel" : "Your team was defeated")
            : (won ? "You won the duel" : "You were defeated");
        play(player, won ? DuelCue.VICTORY : DuelCue.DEFEAT,
            won ? Component.text("VICTORY", GOLD) : Component.text("DEFEAT", EMBER), Component.text(caption, BODY));
    }

    public void respawn(Player player) {
        var result = respawnResults.get(player.getUniqueId());
        if (result != null) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (respawnResults.remove(player.getUniqueId(), result) && player.isOnline()) {
                    result(player, result.won(), result.team());
                }
            });
        }
    }

    public void stop(UUID id) {
        var task = playing.remove(id);
        if (task != null) task.cancel();
        respawnResults.remove(id);
    }

    public void close() {
        playing.values().forEach(BukkitTask::cancel);
        playing.clear();
        respawnResults.clear();
    }

    private void play(Player player, DuelCue cue, Component nativeTitle, Component caption) {
        UUID id = player.getUniqueId();
        stop(id);
        if (!player.isOnline()) return;
        boolean animated = plugin.getConfig().getBoolean("settings.animated-hud-pack", false) && player.hasResourcePack();
        if (!animated) {
            player.showTitle(Title.title(nativeTitle, caption, times(cue.lastFrameTick() + cue.hold(), cue.fade())));
        }
        playing.put(id, new BukkitRunnable() {
            private int tick;
            @Override
            public void run() {
                if (!player.isOnline() || player.isDead()) {
                    playing.remove(id);
                    cancel();
                    return;
                }
                int frame = cue.frameAt(tick);
                if (animated && frame >= 0) {
                    boolean last = frame == DuelCue.FRAMES - 1;
                    Component glyph = Component.text(Character.toString(0xE100 + cue.row() * DuelCue.FRAMES + frame)).font(FONT);
                    player.showTitle(Title.title(glyph, caption, last ? times(cue.hold(), cue.fade()) : times(FRAME_STAY, 0)));
                }
                cue.soundsAt(tick).forEach(note -> play(player, note));
                if (tick++ >= cue.lastTick()) {
                    playing.remove(id);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 1L));
    }

    private static void play(Player player, DuelCue.Note note) {
        player.playSound(Sound.sound(Key.key(note.key()), Sound.Source.MASTER, note.volume(), note.pitch()), Sound.Emitter.self());
    }

    private static Title.Times times(int hold, int fade) {
        return Title.Times.times(Duration.ZERO, Duration.ofMillis(50L * hold), Duration.ofMillis(50L * fade));
    }
}
