package io.github.cndrbrbr.vapvp.lobby;

import io.github.cndrbrbr.vapvp.VaPvPPlugin;
import io.github.cndrbrbr.vapvp.util.Msg;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Sign;
import org.bukkit.block.data.Rotatable;
import org.bukkit.block.data.type.WallSign;
import org.bukkit.block.sign.Side;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.persistence.PersistentDataType;

/**
 * Lobby-Raum wie bei BuildContest: offener Raum aus Grundgestein mit Leuchtsteinband,
 * Abstimmungssteine (Stein + Schild je Spieldauer), schwebende Statustafel und
 * leuchtende Siegertafel. Wird einmal am Weltspawn der Lobby gebaut (/vp lobby baut neu).
 */
public final class LobbyRoom implements Listener {

    static final String TAG = "vapvp_lobby";
    /** Innenmaße wie bei BuildContest. */
    static final int HALF_X = 6, HALF_Z = 5, WALL = 5;

    private final VaPvPPlugin plugin;
    private final LobbyService lobby;
    private final Supplier<List<String>> status;
    private final NamespacedKey voteKey;
    private final File winnersFile;
    private final List<String> winners = new ArrayList<>();
    private TextDisplay board;
    private TextDisplay winnersBoard;

    public LobbyRoom(VaPvPPlugin plugin, LobbyService lobby, Supplier<List<String>> status) {
        this.plugin = plugin;
        this.lobby = lobby;
        this.status = status;
        this.voteKey = new NamespacedKey(plugin, "vote_stone");
        this.winnersFile = new File(plugin.getDataFolder(), "sieger.yml");
        winners.addAll(YamlConfiguration.loadConfiguration(winnersFile).getStringList("sieger"));
    }

    // ================================================================ Bauen

    /** Beim Start: einmalig am Weltspawn der Lobby bauen. */
    public void buildIfMissing() {
        if (plugin.getConfig().getBoolean("lobby-room.built", false)) return;
        World w = lobby.world();
        Location s = w.getSpawnLocation();
        build(new Location(w, s.getBlockX(), w.getHighestBlockYAt(s.getBlockX(), s.getBlockZ()), s.getBlockZ()));
        plugin.getLogger().info("Lobby-Raum am Weltspawn gebaut (neu aufstellen: /vp lobby).");
    }

    /** Raum um die Position bauen: Boden auf Höhe von base, Spawn im Raum. */
    public void build(Location base) {
        World w = base.getWorld();
        int cx = base.getBlockX(), y0 = base.getBlockY(), cz = base.getBlockZ();
        int x0 = cx - HALF_X - 1, x1 = cx + HALF_X, z0 = cz - HALF_Z - 1, z1 = cz + HALF_Z;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                boolean wall = x == x0 || x == x1 || z == z0 || z == z1;
                boolean corner = (x == x0 || x == x1) && (z == z0 || z == z1);
                w.getBlockAt(x, y0, z).setType(Material.BEDROCK, false);
                for (int y = y0 + 1; y <= y0 + WALL + 2; y++) {
                    Material m = Material.AIR;
                    if (wall && y <= y0 + WALL) m = y == y0 + WALL - 1 && !corner ? Material.GLOWSTONE : Material.BEDROCK;
                    w.getBlockAt(x, y, z).setType(m, false);
                }
            }
        }
        // Abstimmungssteine, Schilder nach Süden
        List<Integer> options = lobby.votes().options();
        int n = options.size();
        int sz = cz - 1;
        for (int i = 0; i < n; i++) {
            int x = cx - (n - 1) + i * 2;
            w.getBlockAt(x, y0 + 1, sz).setType(Material.STONE, false);
            Block sb = w.getBlockAt(x, y0 + 2, sz);
            sb.setType(Material.OAK_SIGN, false);
            Rotatable r = (Rotatable) sb.getBlockData();
            r.setRotation(BlockFace.SOUTH);
            sb.setBlockData(r, false);
            Sign sign = (Sign) sb.getState();
            var side = sign.getSide(Side.FRONT);
            side.setLine(0, ChatColor.BOLD + Msg.duration(options.get(i)));
            side.setLine(1, "Rechtsklick");
            side.setLine(2, "zum Abstimmen");
            side.setLine(3, "(Spieldauer)");
            sign.setWaxed(true);
            sign.getPersistentDataContainer().set(voteKey, PersistentDataType.INTEGER, options.get(i));
            sign.update(true, false);
        }
        // Schilder an der Nordwand
        wallSign(w.getBlockAt(cx - 1, y0 + 3, z0 + 1), ChatColor.BOLD + "VaPvP", "Varo mit PvP", "by:", "cndrbrbr");
        wallSign(w.getBlockAt(cx + 1, y0 + 3, z0 + 1), ChatColor.BOLD + "So geht's", "Uhr = Dauer", "Farbstoff =", "bereit");
        wallSign(w.getBlockAt(cx + 3, y0 + 3, z0 + 1), ChatColor.BOLD + "Teams", "/vp team", "<spieler>", "");
        wallSign(w.getBlockAt(cx - 3, y0 + 3, z0 + 1), ChatColor.BOLD + "Regeln", "ein Leben,", "letztes Team", "gewinnt");

        Location spawn = new Location(w, cx + 0.5, y0 + 1, cz + HALF_Z - 1 + 0.5, 180f, 0f);
        w.setSpawnLocation(spawn);
        w.setGameRule(GameRule.RESPAWN_RADIUS, 0);

        plugin.getConfig().set("lobby-room.built", true);
        plugin.getConfig().set("lobby-room.world", w.getName());
        plugin.getConfig().set("lobby-room.x", cx);
        plugin.getConfig().set("lobby-room.y", y0);
        plugin.getConfig().set("lobby-room.z", cz);
        plugin.saveConfig();
        respawnBoards();
    }

    private static void wallSign(Block b, String... lines) {
        b.setType(Material.OAK_WALL_SIGN, false);
        WallSign d = (WallSign) b.getBlockData();
        d.setFacing(BlockFace.SOUTH);
        b.setBlockData(d, false);
        Sign s = (Sign) b.getState();
        for (int i = 0; i < 4; i++) s.getSide(Side.FRONT).setLine(i, lines[i]);
        s.setWaxed(true);
        s.update(true, false);
    }

    // ================================================================ Tafeln

    private Location center() {
        if (!plugin.getConfig().getBoolean("lobby-room.built", false)) return null;
        World w = Bukkit.getWorld(plugin.getConfig().getString("lobby-room.world", ""));
        if (w == null) return null;
        return new Location(w, plugin.getConfig().getInt("lobby-room.x"), plugin.getConfig().getInt("lobby-room.y"),
                plugin.getConfig().getInt("lobby-room.z"));
    }

    private void respawnBoards() {
        Location c = center();
        if (c == null || !c.getWorld().isChunkLoaded(c.getBlockX() >> 4, c.getBlockZ() >> 4)) return;
        remove();
        for (Entity e : c.getWorld().getNearbyEntities(c, 12, 12, 12)) {
            if (e.getScoreboardTags().contains(TAG)) e.remove();
        }
        board = c.getWorld().spawn(c.clone().add(0.5, 3.8, -0.5), TextDisplay.class, d -> {
            d.setPersistent(false);
            d.addScoreboardTag(TAG);
            d.setBillboard(Display.Billboard.CENTER);
            d.setShadowed(true);
            d.setBackgroundColor(Color.fromARGB(110, 0, 0, 0));
        });
        winnersBoard = c.getWorld().spawn(c.clone().add(HALF_X - 1.5, WALL - 0.5, 0.5), TextDisplay.class, d -> {
            d.setPersistent(false);
            d.addScoreboardTag(TAG);
            d.setBillboard(Display.Billboard.CENTER);
            d.setGlowing(true);
            d.setShadowed(true);
        });
        refreshText();
    }

    public void remove() {
        if (board != null) board.remove();
        if (winnersBoard != null) winnersBoard.remove();
        board = null;
        winnersBoard = null;
    }

    /** Jede Sekunde: fehlende Tafeln neu erzeugen, Texte aktualisieren. */
    public void update() {
        if (board == null || !board.isValid() || winnersBoard == null || !winnersBoard.isValid()) {
            respawnBoards(); // tut nichts, solange der Chunk nicht geladen ist
            return;
        }
        refreshText();
    }

    private void refreshText() {
        if (board == null || winnersBoard == null) return;
        board.setText(String.join("\n", status.get()));
        List<String> lines = new ArrayList<>();
        lines.add(ChatColor.GOLD + "" + ChatColor.BOLD + "Letzte Sieger");
        if (winners.isEmpty()) lines.add(ChatColor.GRAY + "noch keine Runde");
        for (int i = 0; i < winners.size() && i < 10; i++) lines.add(winners.get(i));
        winnersBoard.setText(String.join("\n", lines));
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent e) {
        Location c = center();
        if (c == null) return;
        Chunk ch = e.getChunk();
        if (!ch.getWorld().equals(c.getWorld()) || ch.getX() != c.getBlockX() >> 4 || ch.getZ() != c.getBlockZ() >> 4) return;
        Bukkit.getScheduler().runTask(plugin, this::respawnBoards);
    }

    /** Nach einer Runde: Sieger oben in die Liste (max. 10, in sieger.yml gespeichert). */
    public void addWinner(String text) {
        winners.addFirst(ChatColor.GRAY + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM. HH:mm")) + " "
                + ChatColor.RESET + text);
        while (winners.size() > 10) winners.removeLast();
        YamlConfiguration y = new YamlConfiguration();
        y.set("sieger", winners);
        try {
            y.save(winnersFile);
        } catch (IOException ex) {
            plugin.getLogger().warning("sieger.yml nicht gespeichert: " + ex.getMessage());
        }
    }

    /** Keine natürlichen Monster in der Lobby-Welt (Spielregeln sind in 26.x teils weltübergreifend). */
    @EventHandler
    public void onSpawn(org.bukkit.event.entity.CreatureSpawnEvent e) {
        if (lobby.isLobby(e.getLocation().getWorld())
                && e.getSpawnReason() == org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL) {
            e.setCancelled(true);
        }
    }

    // ================================================================ Abstimmungssteine

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getClickedBlock() == null) return;
        if (!(e.getClickedBlock().getState() instanceof Sign sign)) return;
        Integer minutes = sign.getPersistentDataContainer().get(voteKey, PersistentDataType.INTEGER);
        if (minutes == null) return;
        e.setCancelled(true);
        Player p = e.getPlayer();
        if (!lobby.isLobby(p.getWorld())) return;
        lobby.vote(p, minutes);
    }
}
