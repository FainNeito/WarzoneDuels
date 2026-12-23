package dev.minecraft.warzoneduels.adapter.bukkit.chat;

import java.util.Map;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;

/** Renders the plugin's color codes in the Enthusia production message palette. */
public final class DuelChat {
    public static final String ACCENT = "#ffcf1f";
    public static final String BODY = "#fff6e0";
    public static final String SEPARATOR = "#bfae98";
    private static final Map<Character, String> PALETTE = Map.ofEntries(
        Map.entry('4', "#c0261d"), Map.entry('6', ACCENT), Map.entry('b', ACCENT), Map.entry('e', BODY),
        Map.entry('f', BODY), Map.entry('r', BODY), Map.entry('7', SEPARATOR), Map.entry('8', SEPARATOR),
        Map.entry('a', "#b6d7a8"), Map.entry('c', "#ff8f82"));
    private static final Pattern CODE = Pattern.compile("§([4678abcefr])");
    private static final Pattern TAG = Pattern.compile("^§6(\\[[^]]+])(?:§r)? (?=(§c)?)");
    private static final Pattern REPEATED_TAG = Pattern.compile("^(§6\\[[^]]+](?:§r)? )\\1");
    private static final LegacyComponentSerializer SERIALIZER =
        LegacyComponentSerializer.builder().character('§').hexColors().build();

    private DuelChat() {
    }

    /** Formats configured text, which may use ampersand codes. */
    public static Component themed(String message) {
        return themedSection(ChatColor.translateAlternateColorCodes('&', message == null ? "" : message));
    }

    /** Formats text whose ampersand codes were already translated. */
    public static Component themedSection(String message) {
        String single = message;
        while (REPEATED_TAG.matcher(single).find()) {
            single = REPEATED_TAG.matcher(single).replaceFirst("$1");
        }
        String text = TAG.matcher(single).replaceFirst(match -> (match.group(2) == null ? "§6" : "§4") + match.group(1) + " ");
        if (!text.startsWith("§")) {
            text = "§f" + text;
        }
        return SERIALIZER.deserialize(CODE.matcher(text).replaceAll(match -> "§" + PALETTE.get(match.group(1).charAt(0))));
    }

    public static void send(CommandSender recipient, String message) {
        recipient.sendMessage(themedSection(message));
    }

    /** Moves messages that still equal an old default to the current default, leaving edited ones alone. */
    public static void upgradeMessages(ConfigurationSection config, ConfigurationSection oldMessages) {
        ConfigurationSection defaults = config.getRoot() == null ? null : config.getRoot().getDefaults();
        if (defaults == null) {
            return;
        }
        for (String key : oldMessages.getKeys(false)) {
            String path = "messages." + key;
            String current = defaults.getString(path);
            if (current != null && oldMessages.getString(key, "").equals(config.getString(path))) {
                config.set(path, current);
            }
        }
    }
}
