package dev.minecraft.warzoneduels.app;

import dev.minecraft.warzoneduels.domain.LoadoutSnapshot;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpoilsSnapshotTest {
    private static final int INVENTORY_SIZE = 41;
    private static final int OFFHAND_SLOT = 40;

    @Test
    void everyCarriedItemIsListedOnce() {
        ItemStack[] contents = new ItemStack[INVENTORY_SIZE];
        contents[0] = new TestItem(Material.DIAMOND_SWORD);
        ItemStack[] armor = {
            new TestItem(Material.NETHERITE_BOOTS), new TestItem(Material.NETHERITE_LEGGINGS),
            new TestItem(Material.NETHERITE_CHESTPLATE), new TestItem(Material.NETHERITE_HELMET)
        };
        System.arraycopy(armor, 0, contents, 36, armor.length);
        contents[OFFHAND_SLOT] = new TestItem(Material.TOTEM_OF_UNDYING);

        List<Material> listed = SpoilsService.toItemList(snapshot(contents, armor, contents[OFFHAND_SLOT]))
            .stream().map(ItemStack::getType).toList();

        assertEquals(List.of(
            Material.DIAMOND_SWORD, Material.NETHERITE_BOOTS, Material.NETHERITE_LEGGINGS,
            Material.NETHERITE_CHESTPLATE, Material.NETHERITE_HELMET, Material.TOTEM_OF_UNDYING
        ), listed);
    }

    private static LoadoutSnapshot snapshot(ItemStack[] contents, ItemStack[] armor, ItemStack offHand) {
        return new LoadoutSnapshot(contents, armor, offHand, 20D, 20, 5F, 0, 0, 0F, 0, List.of());
    }

    /** An item that works without a running server. */
    private static final class TestItem extends ItemStack {
        private final Material material;

        private TestItem(Material material) {
            super();
            this.material = material;
        }

        @Override
        public Material getType() {
            return material;
        }

        @Override
        public ItemStack clone() {
            return new TestItem(material);
        }
    }
}
