package dev.minecraft.warzoneduels.domain.analytics;

import java.util.List;
import java.util.regex.Pattern;

/**
 * REQ-049: what a player visibly brought into a duel. Items are registry keys, without the namespace for
 * vanilla ones ("netherite_sword"). Empty slots are null.
 */
public record DuelGear(Piece head, Piece chest, Piece legs, Piece feet, String mainHand, String offHand) {
    private static final Pattern KEY = Pattern.compile("[a-z0-9_.:/-]{1,64}");
    private static final Pattern WEAPON = Pattern.compile("(.+_)?(sword|axe|spear|mace|trident|bow|crossbow)");
    private static final int SLOTS = 6;
    private static final int PIECE_FIELDS = 5;
    private static final int MAX_DYE = 0xFFFFFF;
    private static final int HEX = 16;

    public DuelGear {
        mainHand = keyOrNull(mainHand);
        offHand = keyOrNull(offHand);
    }

    /** One armor piece. {@code asset} is the look of a custom-textured piece, such as "enthusia:crown_of_sorrow". */
    public record Piece(String item, String trimPattern, String trimMaterial, Integer dye, String asset) {
        public Piece {
            if (keyOrNull(item) == null) {
                throw new IllegalArgumentException("An armor piece requires an item key.");
            }
            trimPattern = keyOrNull(trimPattern);
            trimMaterial = keyOrNull(trimMaterial);
            if (trimPattern == null || trimMaterial == null) {
                trimPattern = null;
                trimMaterial = null;
            }
            dye = dye == null || dye < 0 || dye > MAX_DYE ? null : dye;
            asset = keyOrNull(asset);
        }

        private String encode() {
            return String.join(";", item, text(trimPattern), text(trimMaterial),
                dye == null ? "" : Integer.toHexString(dye), text(asset));
        }

        private static Piece decode(String stored) {
            if (stored.isEmpty()) {
                return null;
            }
            String[] fields = stored.split(";", -1);
            if (fields.length != PIECE_FIELDS) {
                throw new IllegalArgumentException("Unreadable armor piece.");
            }
            return new Piece(fields[0], fields[1], fields[2],
                fields[3].isEmpty() ? null : Integer.valueOf(fields[3], HEX), fields[4]);
        }
    }

    /** One short text value for storage. */
    public String encode() {
        return String.join("|", piece(head), piece(chest), piece(legs), piece(feet), text(mainHand), text(offHand));
    }

    /** Null when nothing usable was stored, so damaged gear never hides the match it belongs to. */
    public static DuelGear decode(String stored) {
        String[] slots = stored == null ? new String[0] : stored.split("\\|", -1);
        if (slots.length != SLOTS) {
            return null;
        }
        try {
            return new DuelGear(Piece.decode(slots[0]), Piece.decode(slots[1]), Piece.decode(slots[2]),
                Piece.decode(slots[3]), slots[4], slots[5]);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /** The held weapon, else the first weapon on the hotbar, else whatever was held. */
    public static String mainWeapon(String held, List<String> hotbar) {
        if (isWeapon(held)) {
            return held;
        }
        return hotbar.stream().filter(DuelGear::isWeapon).findFirst().orElse(held);
    }

    private static boolean isWeapon(String item) {
        return item != null && WEAPON.matcher(item).matches();
    }

    private static String keyOrNull(String value) {
        return value != null && KEY.matcher(value).matches() ? value : null;
    }

    private static String piece(Piece piece) {
        return piece == null ? "" : piece.encode();
    }

    private static String text(String value) {
        return value == null ? "" : value;
    }
}
