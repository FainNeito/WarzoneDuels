package dev.minecraft.warzoneduels.adapter.bukkit;

import dev.minecraft.warzoneduels.domain.LoadoutSnapshot;
import dev.minecraft.warzoneduels.domain.analytics.DuelGear;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** REQ-049: turns a loadout into the visible gear kept with the match. */
public final class DuelGearReader {
    /** For a loadout read back after a restart, where the held slot is no longer known. */
    public static final int UNKNOWN_SLOT = -1;
    private static final int HOTBAR_SIZE = 9;
    private static final Logger LOGGER = Logger.getLogger(DuelGearReader.class.getName());

    private DuelGearReader() {
    }

    /** Null when there is no loadout or it cannot be read; gear must never stop a duel. */
    public static DuelGear read(LoadoutSnapshot loadout, int heldSlot) {
        if (loadout == null) {
            return null;
        }
        try {
            ItemStack[] armor = loadout.armor();
            ItemStack[] contents = loadout.contents();
            List<String> hotbar = new ArrayList<>();
            for (int slot = 0; slot < HOTBAR_SIZE; slot++) {
                hotbar.add(key(at(contents, slot)));
            }
            String held = heldSlot >= 0 && heldSlot < HOTBAR_SIZE ? hotbar.get(heldSlot) : null;
            // Bukkit lists armor from the feet up.
            return new DuelGear(piece(at(armor, 3)), piece(at(armor, 2)), piece(at(armor, 1)), piece(at(armor, 0)),
                DuelGear.mainWeapon(held, hotbar), key(loadout.offHand()));
        } catch (RuntimeException ex) {
            LOGGER.log(Level.WARNING, "Could not read a duelist's starting gear; the match is recorded without it.", ex);
            return null;
        }
    }

    private static DuelGear.Piece piece(ItemStack item) {
        String key = key(item);
        if (key == null) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        String pattern = null;
        String material = null;
        if (meta instanceof ArmorMeta armorMeta && armorMeta.getTrim() != null) {
            ArmorTrim trim = armorMeta.getTrim();
            RegistryAccess registries = RegistryAccess.registryAccess();
            pattern = name(registries.getRegistry(RegistryKey.TRIM_PATTERN).getKey(trim.getPattern()));
            material = name(registries.getRegistry(RegistryKey.TRIM_MATERIAL).getKey(trim.getMaterial()));
        }
        Integer dye = meta instanceof LeatherArmorMeta leather && leather.isDyed() ? leather.getColor().asRGB() : null;
        String asset = meta != null && meta.hasEquippable() ? name(meta.getEquippable().getModel()) : null;
        return new DuelGear.Piece(key, pattern, material, dye, asset);
    }

    private static ItemStack at(ItemStack[] items, int slot) {
        return slot < items.length ? items[slot] : null;
    }

    private static String key(ItemStack item) {
        return item == null || item.isEmpty() ? null : name(item.getType().getKey());
    }

    private static String name(NamespacedKey key) {
        if (key == null) {
            return null;
        }
        return NamespacedKey.MINECRAFT.equals(key.getNamespace()) ? key.getKey() : key.toString();
    }
}
