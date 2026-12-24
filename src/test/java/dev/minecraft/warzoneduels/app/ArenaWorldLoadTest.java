package dev.minecraft.warzoneduels.app;

import dev.minecraft.warzoneduels.WarzoneDuelsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sun.misc.Unsafe;

import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** REQ-047: world managers may load the arena world after this plugin has started. */
class ArenaWorldLoadTest {
    private final World lobby = world("world");
    private final World arenaWorld = world("Builders_Hub");
    private final List<World> loaded = new ArrayList<>(List.of(lobby));
    private Object previousServer;

    @BeforeEach
    void installServer() throws Exception {
        previousServer = serverField().get(null);
        serverField().set(null, Proxy.newProxyInstance(Server.class.getClassLoader(), new Class<?>[]{Server.class},
            (proxy, method, args) -> switch (method.getName()) {
                case "getWorlds" -> List.copyOf(loaded);
                case "getWorld" -> loaded.stream().filter(world -> world.getName().equalsIgnoreCase(String.valueOf(args[0])))
                    .findFirst().orElse(null);
                default -> null;
            }));
    }

    @AfterEach
    void restoreServer() throws Exception {
        serverField().set(null, previousServer);
    }

    @Test
    void missingArenaWorldIsNeverReplacedByAnotherWorld() throws Exception {
        DuelService service = service();
        loadArena(service);
        loaded.add(arenaWorld);
        assertNotSame(lobby, service.arena().spawn1().getWorld());
        assertNotSame(lobby, service.arena().exit().getWorld());
        assertFalse(service.isArenaReady(), "positions resolved before the world loaded must not be used");
    }

    @Test
    void arenaIsReadyOnceItsWorldLoads() throws Exception {
        DuelService service = service();
        loadArena(service);
        assertFalse(service.isArenaReady());
        service.arenaWorldLoaded(lobby);
        assertFalse(service.isArenaReady());
        loaded.add(arenaWorld);
        service.arenaWorldLoaded(arenaWorld);
        assertTrue(service.isArenaReady());
        assertSame(arenaWorld, service.arena().spawn1().getWorld());
        assertEquals(-2465.5, service.arena().spawn1().getX());
        assertSame(arenaWorld, service.arena().exit().getWorld());
    }

    @Test
    void multiverseStartsFirstWhenInstalled() {
        var yaml = YamlConfiguration.loadConfiguration(new InputStreamReader(
            getClass().getResourceAsStream("/plugin.yml"), StandardCharsets.UTF_8));
        assertTrue(yaml.getStringList("softdepend").contains("Multiverse-Core"));
    }

    private void loadArena(DuelService service) throws Exception {
        var method = DuelService.class.getDeclaredMethod("loadArena", org.bukkit.configuration.file.FileConfiguration.class);
        method.setAccessible(true);
        set(service, DuelService.class, "arena", method.invoke(service, service.plugin().getConfig()));
    }

    private DuelService service() throws Exception {
        Field field = Unsafe.class.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        Unsafe unsafe = (Unsafe) field.get(null);
        YamlConfiguration config = new YamlConfiguration();
        config.set("arena.world", "builders_hub");
        config.set("arena.spawn1", "-2465.5,205,-1445.5");
        config.set("arena.spawn2", "-2465.5,205,-1485.5");
        config.set("arena.exit", "-2159.5,98,-1240.5");
        WarzoneDuelsPlugin plugin = (WarzoneDuelsPlugin) unsafe.allocateInstance(WarzoneDuelsPlugin.class);
        set(plugin, JavaPlugin.class, "newConfig", config);
        DuelService service = (DuelService) unsafe.allocateInstance(DuelService.class);
        set(service, DuelService.class, "plugin", plugin);
        return service;
    }

    private static World world(String name) {
        return (World) Proxy.newProxyInstance(World.class.getClassLoader(), new Class<?>[]{World.class},
            (proxy, method, args) -> switch (method.getName()) {
                case "getName" -> name;
                case "equals" -> proxy == args[0];
                case "hashCode" -> System.identityHashCode(proxy);
                case "toString" -> name;
                default -> null;
            });
    }

    private static Field serverField() throws Exception {
        Field field = Bukkit.class.getDeclaredField("server");
        field.setAccessible(true);
        return field;
    }

    private static void set(Object target, Class<?> owner, String name, Object value) throws Exception {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
