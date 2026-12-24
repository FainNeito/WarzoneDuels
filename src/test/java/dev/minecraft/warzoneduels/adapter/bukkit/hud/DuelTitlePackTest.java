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

    /** The last frame stays on screen and then fades, so sparks left in it would hang still (REQ-037). */
    @Test
    void heldFrameHasNoLooseSparks() throws Exception {
        for (String name : new String[]{"fight", "defeat", "victory"}) {
            BufferedImage atlas = ImageIO.read(
                Path.of("resource-pack/assets/warzoneduels/textures/font/" + name + ".png").toFile());
            int width = atlas.getWidth() / 4;
            int height = atlas.getHeight() / 4;
            BufferedImage held = atlas.getSubimage(3 * width, 3 * height, width, height);
            assertEquals(0, looseSparks(held), name);
        }
    }

    /** Counts separate opaque specks no larger than the biggest spark, four by four pixels. */
    private static int looseSparks(BufferedImage image) {
        boolean[][] seen = new boolean[image.getWidth()][image.getHeight()];
        int specks = 0;
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                int size = fill(image, seen, x, y);
                if (size > 0 && size <= 16) specks++;
            }
        }
        return specks;
    }

    private static int fill(BufferedImage image, boolean[][] seen, int startX, int startY) {
        var open = new java.util.ArrayDeque<int[]>();
        open.push(new int[]{startX, startY});
        int size = 0;
        while (!open.isEmpty()) {
            int[] at = open.pop();
            if (at[0] < 0 || at[1] < 0 || at[0] >= image.getWidth() || at[1] >= image.getHeight()
                || seen[at[0]][at[1]] || image.getRGB(at[0], at[1]) >>> 24 != 255) continue;
            seen[at[0]][at[1]] = true;
            size++;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) open.push(new int[]{at[0] + dx, at[1] + dy});
            }
        }
        return size;
    }
}
