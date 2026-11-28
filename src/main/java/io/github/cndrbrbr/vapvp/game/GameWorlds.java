package io.github.cndrbrbr.vapvp.game;

import io.github.cndrbrbr.vapvp.VaPvPPlugin;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Spielwelt je Runde: Jede Runde bekommt eine frische Welt mit Zufalls-Seed. Nach der Runde
 * (oder wenn eine benutzte Welt nach einem Neustart vorgefunden wird) wird sie entladen, ihr
 * Ordner gelöscht und eine neue erzeugt. Name: &lt;game-world&gt;_&lt;Zeit&gt;, gemerkt in welt.yml.
 */
public final class GameWorlds {

    private final VaPvPPlugin plugin;
    private final File stateFile;
    private String current;
    private boolean used;

    public GameWorlds(VaPvPPlugin plugin) {
        this.plugin = plugin;
        this.stateFile = new File(plugin.getDataFolder(), "welt.yml");
        YamlConfiguration y = YamlConfiguration.loadConfiguration(stateFile);
        current = y.getString("aktuell");
        used = y.getBoolean("benutzt", false);
    }

    private String prefix() {
        return plugin.cfg().gameWorld();
    }

    /** Beim Start: vorhandene unbenutzte Welt laden, sonst neu erzeugen; Reste löschen. */
    public void init() {
        if (current == null || used || !new File(Bukkit.getWorldContainer(), current).isDirectory()) {
            create();
        } else {
            load(current);
        }
        cleanupOthers();
    }

    public World world() {
        World w = current == null ? null : Bukkit.getWorld(current);
        if (w == null) {
            w = current != null && new File(Bukkit.getWorldContainer(), current).isDirectory() ? load(current) : create();
        }
        return w;
    }

    /** Beim Rundenstart: Welt gilt als benutzt (auch falls der Server abstürzt). */
    public void markUsed() {
        used = true;
        save();
    }

    /** Nach der Runde: alte Welt weg, neue her. Alle Spieler müssen die Welt schon verlassen haben. */
    public void reset() {
        String old = current;
        World w = old == null ? null : Bukkit.getWorld(old);
        if (w != null) {
            Location lobby = Bukkit.getWorlds().getFirst().getSpawnLocation();
            w.getPlayers().forEach(p -> p.teleport(lobby));
            if (!Bukkit.unloadWorld(w, false)) {
                plugin.getLogger().warning("Spielwelt " + old + " ließ sich nicht entladen – wird beim nächsten Start gelöscht.");
            }
        }
        create();
        cleanupOthers();
    }

    private World load(String name) {
        return new WorldCreator(name).type(WorldType.NORMAL).createWorld();
    }

    private World create() {
        String name = prefix() + "_" + (System.currentTimeMillis() / 1000);
        long seed = ThreadLocalRandom.current().nextLong();
        plugin.getLogger().info("Erzeuge neue Spielwelt " + name + " (Seed " + seed + ") …");
        World w = new WorldCreator(name).type(WorldType.NORMAL).seed(seed).createWorld();
        w.setKeepSpawnInMemory(false);
        Location spawn = findLandSpawn(w);
        if (spawn != null) w.setSpawnLocation(spawn);
        current = name;
        used = false;
        save();
        return w;
    }

    /** Fester Boden in der Nähe des Ursprungs, kein Wasser/Eis/Ozean; Suche in Ringen bis 640 Blöcke. */
    static Location findLandSpawn(World w) {
        for (int r = 0; r <= 10; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int x = dx * 64, z = dz * 64;
                    Block b = w.getHighestBlockAt(x, z);
                    Material m = b.getType();
                    String biome = w.getBiome(x, b.getY(), z).toString().toUpperCase(Locale.ROOT);
                    if (m == Material.WATER || m == Material.LAVA || m == Material.ICE || m == Material.PACKED_ICE
                            || biome.contains("OCEAN") || biome.contains("RIVER") || b.getY() < w.getSeaLevel()) {
                        continue;
                    }
                    return new Location(w, x + 0.5, b.getY() + 1, z + 0.5);
                }
            }
        }
        return null;
    }

    /** Alle anderen Spielwelt-Ordner (alte Runden, alter fester Name) im Hintergrund löschen. */
    private void cleanupOthers() {
        File[] dirs = Bukkit.getWorldContainer().listFiles(f -> f.isDirectory()
                && (f.getName().equals(prefix()) || f.getName().startsWith(prefix() + "_"))
                && !f.getName().equals(current) && Bukkit.getWorld(f.getName()) == null);
        if (dirs == null) return;
        for (File d : dirs) {
            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                try (Stream<Path> s = Files.walk(d.toPath())) {
                    s.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
                    plugin.getLogger().info("Alte Spielwelt " + d.getName() + " gelöscht.");
                } catch (IOException e) {
                    plugin.getLogger().warning("Konnte " + d.getName() + " nicht löschen: " + e.getMessage());
                }
            });
        }
    }

    private void save() {
        YamlConfiguration y = new YamlConfiguration();
        y.set("aktuell", current);
        y.set("benutzt", used);
        try {
            y.save(stateFile);
        } catch (IOException e) {
            plugin.getLogger().warning("welt.yml nicht gespeichert: " + e.getMessage());
        }
    }
}
