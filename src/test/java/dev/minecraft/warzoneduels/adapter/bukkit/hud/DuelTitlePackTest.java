package dev.minecraft.warzoneduels.adapter.bukkit.hud;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DuelTitlePackTest {
    @Test
    void everyCueHasSixteenDistinctVisibleFrames() throws Exception {
        Path assets = Path.of("resource-pack/assets/warzoneduels");
        String font = Files.readString(assets.resolve("font/duel_hud.json"));
        for (int row = 0; row < 8; row++) {
            String name = row < 5 ? "countdown_" + (row + 1) : new String[]{"fight", "defeat", "victory"}[row - 5];
            assertTrue(font.contains("warzoneduels:font/" + name + ".png"));
            BufferedImage atlas = ImageIO.read(assets.resolve("textures/font/" + name + ".png").toFile());
            int width = atlas.getWidth() / 4;
            int height = atlas.getHeight() / 4;
            assertTrue(width <= 256 && height <= 256, "Minecraft cannot draw larger glyphs");
            var images = new java.util.HashSet<Integer>();
            for (int frame = 0; frame < DuelCue.FRAMES; frame++) {
                String glyph = Character.toString(0xE100 + row * DuelCue.FRAMES + frame);
                assertTrue(font.contains(glyph), glyph);
                int[] pixels = atlas.getRGB(frame % 4 * width, frame / 4 * height, width, height, null, 0, width);
                assertTrue(java.util.Arrays.stream(pixels).anyMatch(pixel -> (pixel >>> 24) == 255));
                assertTrue(images.add(java.util.Arrays.hashCode(pixels)), "Repeated frame in " + name);
            }
        }
    }
}
