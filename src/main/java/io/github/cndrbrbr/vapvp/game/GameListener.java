package io.github.cndrbrbr.vapvp.game;

import io.github.cndrbrbr.vapvp.lobby.LobbyService;
import io.github.cndrbrbr.vapvp.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.plugin.Plugin;

/** Bukkit-Ereignisse → Lobby und Runde. */
public final class GameListener implements Listener {

    private final Plugin plugin;
    private final RoundManager rounds;
    private final LobbyService lobby;

    public GameListener(Plugin plugin, RoundManager rounds, LobbyService lobby) {
        this.plugin = plugin;
        this.rounds = rounds;
        this.lobby = lobby;
    }

    // ---------------------------------------------------------------- Join / Quit

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        rounds.handleJoin(e.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        rounds.handleQuit(e.getPlayer());
    }

    // ---------------------------------------------------------------- Tod

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent e) {
        Player victim = e.getEntity();
        if (rounds.round() == null || !rounds.phase().inRound()) return;
        rounds.rememberDeath(victim.getUniqueId(), victim.getLocation());
        rounds.eliminate(victim, victim.getKiller());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Player p = e.getPlayer();
        Round r = rounds.round();
        if (r == null) {
            e.setRespawnLocation(lobby.spawn());
            Bukkit.getScheduler().runTask(plugin, () -> lobby.enter(p));
            return;
        }
        if (r.isAlive(p.getUniqueId())) return;
        Location at = rounds.takeDeathLocation(p.getUniqueId());
        if (at == null || !at.getWorld().equals(rounds.gameWorld())) at = rounds.gameSpawn();
        e.setRespawnLocation(at);
        Location target = at;
        Bukkit.getScheduler().runTask(plugin, () -> {
            rounds.makeSpectator(p, target);
            Msg.send(p, "Du bist ausgeschieden. Zuschauen: " + ChatColor.YELLOW + "/vp spec <spieler>");
        });
    }

    // ---------------------------------------------------------------- Schaden

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        if (lobby.isLobby(p.getWorld()) && !rounds.isAlivePlayer(p)) {
            e.setCancelled(true);
            if (e.getCause() == EntityDamageEvent.DamageCause.VOID) p.teleport(lobby.spawn());
            return;
        }
        if (rounds.isFrozen(p)) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPvp(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player victim)) return;
        Player attacker = attacker(e.getDamager());
        if (attacker == null || attacker.equals(victim)) return;
        Round r = rounds.round();
        if (r == null) {
            e.setCancelled(true);
            return;
        }
        if (!rounds.pvpAllowed()) {
            e.setCancelled(true);
            if (e.getDamager() == attacker) Msg.actionBar(attacker, ChatColor.GREEN + "Friedenszeit – noch kein PvP");
            return;
        }
        GameTeam a = r.teamOf(attacker.getUniqueId());
        if (a != null && a.equals(r.teamOf(victim.getUniqueId()))) e.setCancelled(true);
    }

    private static Player attacker(Entity damager) {
        if (damager instanceof Player p) return p;
        if (damager instanceof Projectile pr && pr.getShooter() instanceof Player p) return p;
        return null;
    }

    @EventHandler(ignoreCancelled = true)
    public void onFood(FoodLevelChangeEvent e) {
        if (e.getEntity() instanceof Player p && (lobby.isLobby(p.getWorld()) || rounds.isFrozen(p))) {
            e.setCancelled(true);
        }
    }

    // ---------------------------------------------------------------- Bewegung

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e) {
        Location from = e.getFrom(), to = e.getTo();
        if (to == null) return;
        Player p = e.getPlayer();
        if (rounds.isFrozen(p) && (from.getX() != to.getX() || from.getZ() != to.getZ() || to.getY() > from.getY())) {
            Location back = from.clone();
            back.setYaw(to.getYaw());
            back.setPitch(to.getPitch());
            e.setTo(back);
            return;
        }
        if (p.getGameMode() == GameMode.SPECTATOR && rounds.round() != null
                && to.getWorld().equals(rounds.gameWorld()) && !to.getWorld().getWorldBorder().isInside(to)) {
            e.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPortal(PlayerPortalEvent e) {
        if (e.getFrom().getWorld().equals(rounds.gameWorld()) || lobby.isLobby(e.getFrom().getWorld())) {
            e.setCancelled(true);
            Msg.actionBar(e.getPlayer(), ChatColor.RED + "Nether und End sind gesperrt.");
        }
    }

    // ---------------------------------------------------------------- Lobby-Items

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() == Action.PHYSICAL) return;
        String id = lobby.itemId(e.getItem());
        if (id == null) return;
        e.setCancelled(true);
        Player p = e.getPlayer();
        if (rounds.round() != null) return;
        switch (id) {
            case LobbyService.ITEM_VOTE -> lobby.openVoteMenu(p);
            case LobbyService.ITEM_READY -> lobby.toggleReady(p);
            default -> { }
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (e.getView().getTopInventory().getHolder() instanceof LobbyService.VoteMenu) {
            e.setCancelled(true);
            if (e.getClickedInventory() == e.getView().getTopInventory()) {
                Integer m = lobby.menuDuration(e.getCurrentItem());
                if (m != null && rounds.round() == null) {
                    lobby.vote(p, m);
                    p.closeInventory();
                }
            }
            return;
        }
        if (lobby.isLobby(p.getWorld()) && p.getGameMode() != GameMode.CREATIVE) e.setCancelled(true);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof LobbyService.VoteMenu) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent e) {
        if (lobby.isLobby(e.getPlayer().getWorld()) && e.getPlayer().getGameMode() != GameMode.CREATIVE) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onSwap(PlayerSwapHandItemsEvent e) {
        if (lobby.isLobby(e.getPlayer().getWorld()) && e.getPlayer().getGameMode() != GameMode.CREATIVE) e.setCancelled(true);
    }

    // ---------------------------------------------------------------- Chat

    @EventHandler(ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent e) {
        Player p = e.getPlayer();
        Round r = rounds.round();
        if (r == null || !rounds.phase().inRound()) return;
        if (rounds.isSpectator(p.getUniqueId())) {
            // Zuschauer-Chat: lebende Spieler lesen nicht mit
            e.getRecipients().removeIf(x -> r.isAlive(x.getUniqueId()));
            e.setFormat(ChatColor.GRAY + "[Zuschauer] %s: %s");
        } else {
            GameTeam t = r.teamOf(p.getUniqueId());
            if (t != null) e.setFormat(t.color() + "[" + t.name() + "] %s" + ChatColor.RESET + ": %s");
        }
    }
}
