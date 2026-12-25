package dev.minecraft.warzoneduels.domain.analytics;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DuelGearTest {
    @Test
    void everyDetailSurvivesStorage() {
        DuelGear gear = new DuelGear(
            new DuelGear.Piece("golden_helmet", null, null, null, "enthusia:crown_of_sorrow"),
            new DuelGear.Piece("netherite_chestplate", "wayfinder", "gold", null, null),
            new DuelGear.Piece("leather_leggings", "coast", "amethyst", 0x0A141E, null),
            null, "netherite_sword", "totem_of_undying");
        assertEquals(gear, DuelGear.decode(gear.encode()));
    }

    @Test
    void emptySlotsStayEmpty() {
        DuelGear bare = new DuelGear(null, null, null, null, null, null);
        assertEquals(bare, DuelGear.decode(bare.encode()));
    }

    @Test
    void unreadableStoredGearCountsAsNone() {
        for (String stored : Arrays.asList(null, "", "nonsense", "||||", "netherite_helmet;a;b;zz;|||||",
            "Bad Key;;;;|||||", "netherite_helmet|||||")) {
            assertNull(DuelGear.decode(stored), String.valueOf(stored));
        }
    }

    @Test
    void valuesThatAreNotItemKeysAreLeftOut() {
        DuelGear.Piece piece = new DuelGear.Piece("iron_boots", "x|y", "gold", 0x1FFFFFF, "a".repeat(65));
        assertEquals(new DuelGear.Piece("iron_boots", null, null, null, null), piece);
        assertThrows(IllegalArgumentException.class, () -> new DuelGear.Piece("no;good", null, null, null, null));
    }

    @Test
    void theMainWeaponIsTheHeldOneOrTheFirstOnTheHotbar() {
        List<String> hotbar = Arrays.asList("golden_apple", null, "netherite_pickaxe", "mace", "netherite_sword");
        assertEquals("netherite_sword", DuelGear.mainWeapon("netherite_sword", hotbar));
        assertEquals("mace", DuelGear.mainWeapon("golden_apple", hotbar));
        assertEquals("mace", DuelGear.mainWeapon(null, hotbar));
        assertEquals("golden_apple", DuelGear.mainWeapon("golden_apple", List.of("golden_apple")));
        assertNull(DuelGear.mainWeapon(null, List.of()));
    }
}
