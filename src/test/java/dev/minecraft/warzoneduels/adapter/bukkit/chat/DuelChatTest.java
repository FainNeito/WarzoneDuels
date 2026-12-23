package dev.minecraft.warzoneduels.adapter.bukkit.chat;

import java.io.File;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DuelChatTest {
    private static String colors(Component component) {
        return LegacyComponentSerializer.builder().hexColors().character('&').build().serialize(component);
    }

    @Test
    void legacyColorsBecomeTheEnthusiaPalette() {
        assertEquals("&#fff6e0Hi &#ffcf1fSteve &#b6d7a8yes &#bfae98quiet", colors(DuelChat.themed("&eHi §6Steve &ayes &7quiet")));
    }

    @Test
    void errorsGetARedTagAndEverythingElseAGoldOne() {
        assertEquals("&#c0261d[Duel] &#ff8f82No.", colors(DuelChat.themed("§6[Duel]§r §cNo.")));
        assertEquals("&#ffcf1f[Duel] &#fff6e0Yes.", colors(DuelChat.themed("&6[Duel]&r &eYes.")));
    }

    @Test
    void playerTextIsNeverReadAsFormatting() {
        // Names and typed values reach the formatter after ampersand codes were already translated.
        assertEquals("a&cb", PlainTextComponentSerializer.plainText().serialize(DuelChat.themedSection("§ea&cb")));
    }

    @Test
    void untouchedOldMessagesAreUpgradedAndEditedOnesKept() {
        var defaults = YamlConfiguration.loadConfiguration(new File("src/main/resources/config.yml"));
        var old = YamlConfiguration.loadConfiguration(new File("src/main/resources/messages-1.0.5.yml"));
        assertTrue(old.getKeys(false).size() > 60);
        var live = new YamlConfiguration();
        live.setDefaults(defaults);
        old.getKeys(false).forEach(key -> live.set("messages." + key, old.getString(key)));
        live.set("messages.duel-draw", "&bOur own words");
        DuelChat.upgradeMessages(live, old);
        assertEquals("&bOur own words", live.getString("messages.duel-draw"));
        for (String key : old.getKeys(false)) {
            assertNotNull(defaults.getString("messages." + key), key);
            if (!key.equals("duel-draw")) assertEquals(defaults.getString("messages." + key), live.getString("messages." + key));
        }
    }

    @Test
    void messagesKeepEveryPlaceholder() {
        var defaults = YamlConfiguration.loadConfiguration(new File("src/main/resources/config.yml"));
        var old = YamlConfiguration.loadConfiguration(new File("src/main/resources/messages-1.0.5.yml"));
        var placeholder = java.util.regex.Pattern.compile("\\{\\w+}");
        for (String key : old.getKeys(false)) {
            var before = placeholder.matcher(old.getString(key)).results().map(r -> r.group()).sorted().toList();
            var after = placeholder.matcher(defaults.getString("messages." + key)).results().map(r -> r.group()).sorted().toList();
            assertEquals(before, after, key);
        }
    }

    @Test
    void repeatedTagsAreShownOnce() {
        String plain = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
            .serialize(DuelChat.themedSection("§6[Duel]§r §6[Duel]§r §cNo."));
        org.junit.jupiter.api.Assertions.assertEquals("[Duel] No.", plain);
    }
}
