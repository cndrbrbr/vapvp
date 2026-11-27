package io.github.cndrbrbr.vapvp.lobby;

import io.github.cndrbrbr.vapvp.VaPvPPlugin;
import io.github.cndrbrbr.vapvp.util.Msg;
import io.github.cndrbrbr.vapvp.util.PlayerReset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

/** Lobby: Anwesenheit, Paare, Einladungen, Bereit-Status, Abstimmung, Hotbar-Items. */
public final class LobbyService {

    public static final String ITEM_VOTE = "vote";
    public static final String ITEM_READY = "ready";

    private final VaPvPPlugin plugin;
    private final NamespacedKey itemKey;
    private final NamespacedKey durationKey;
    private final LinkedHashSet<UUID> present = new LinkedHashSet<>();
    private final Map<UUID, UUID> partner = new HashMap<>();
    private final Map<UUID, Set<UUID>> invitesTo = new HashMap<>();
    private final Set<UUID> ready = new HashSet<>();
    private VoteTally votes;

    public LobbyService(VaPvPPlugin plugin) {
        this.plugin = plugin;
        this.itemKey = new NamespacedKey(plugin, "item");
        this.durationKey = new NamespacedKey(plugin, "duration");
        reloadVotes();
    }

    public void reloadVotes() {
        votes = new VoteTally(plugin.cfg().durations(), plugin.cfg().defaultDuration());
    }

    // ---------------------------------------------------------------- Ort

    public World world() {
        String name = plugin.cfg().lobbyWorld();
        World w = name == null || name.isBlank() ? null : Bukkit.getWorld(name);
        return w != null ? w : Bukkit.getWorlds().getFirst();
    }

    public Location spawn() {
        return world().getSpawnLocation().add(0.5, 0, 0.5);
    }

    public boolean isLobby(World w) {
        return w != null && w.equals(world());
    }

    // ---------------------------------------------------------------- Anwesenheit

    /** Spieler betritt die Lobby: teleportieren, zurücksetzen, Items geben. */
    public void enter(Player p) {
        present.add(p.getUniqueId());
        p.teleport(spawn());
        PlayerReset.reset(p, p.isOp() && p.getGameMode() == GameMode.CREATIVE ? GameMode.CREATIVE : GameMode.ADVENTURE, 20);
        giveItems(p);
    }

    public void leave(UUID u) {
        present.remove(u);
        ready.remove(u);
        votes.remove(u);
        invitesTo.remove(u);
        invitesTo.values().forEach(s -> s.remove(u));
        UUID other = partner.remove(u);
        if (other != null) {
            partner.remove(other);
            Player op = Bukkit.getPlayer(other);
            if (op != null) Msg.send(op, "Dein Teampartner hat die Lobby verlassen. Du bist wieder ohne Team.");
        }
    }

    /** Spieler in Beitrittsreihenfolge, nur wer online ist. */
    public List<UUID> players() {
        present.removeIf(u -> Bukkit.getPlayer(u) == null);
        return new ArrayList<>(present);
    }

    public int count() {
        return players().size();
    }

    public int readyCount() {
        players();
        ready.retainAll(present);
        return ready.size();
    }

    /** Nach einer Runde: Bereit-Status und Stimmen zurücksetzen, Paare auflösen. */
    public void resetForNextRound() {
        ready.clear();
        votes.clear();
        partner.clear();
        invitesTo.clear();
    }

    // ---------------------------------------------------------------- Teams

    public List<List<UUID>> pairs() {
        List<List<UUID>> out = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        for (var e : partner.entrySet()) {
            if (seen.add(e.getKey()) && seen.add(e.getValue())) out.add(List.of(e.getKey(), e.getValue()));
        }
        return out;
    }

    public UUID partnerOf(UUID u) {
        return partner.get(u);
    }

    public void invite(Player from, Player to) {
        UUID f = from.getUniqueId(), t = to.getUniqueId();
        if (f.equals(t)) {
            Msg.send(from, "Du kannst dich nicht selbst einladen.");
            return;
        }
        if (!present.contains(t)) {
            Msg.send(from, to.getName() + " ist nicht in der Lobby.");
            return;
        }
        if (partner.containsKey(f)) {
            Msg.send(from, "Du bist schon im Team mit " + name(partner.get(f)) + ". Erst " + ChatColor.YELLOW
                    + "/vp team verlassen" + ChatColor.RESET + ".");
            return;
        }
        if (partner.containsKey(t)) {
            Msg.send(from, to.getName() + " hat schon einen Partner.");
            return;
        }
        Set<UUID> mine = invitesTo.getOrDefault(f, Set.of());
        if (mine.contains(t)) {
            partner.put(f, t);
            partner.put(t, f);
            invitesTo.remove(f);
            invitesTo.remove(t);
            invitesTo.values().forEach(s -> {
                s.remove(f);
                s.remove(t);
            });
            Msg.send(from, ChatColor.GREEN + "Du spielst mit " + to.getName() + " im Team.");
            Msg.send(to, ChatColor.GREEN + "Du spielst mit " + from.getName() + " im Team.");
            return;
        }
        invitesTo.computeIfAbsent(t, k -> new HashSet<>()).add(f);
        Msg.send(from, "Einladung an " + to.getName() + " geschickt.");
        TextComponent text = new TextComponent(Msg.PREFIX + from.getName() + " möchte mit dir ein Team bilden. ");
        TextComponent accept = new TextComponent(ChatColor.GREEN + "[Annehmen]");
        accept.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/vp team " + from.getName()));
        text.addExtra(accept);
        to.spigot().sendMessage(text);
    }

    public void leaveTeam(Player p) {
        UUID other = partner.remove(p.getUniqueId());
        if (other == null) {
            Msg.send(p, "Du bist in keinem Team.");
            return;
        }
        partner.remove(other);
        Msg.send(p, "Team aufgelöst.");
        Player op = Bukkit.getPlayer(other);
        if (op != null) Msg.send(op, p.getName() + " hat das Team aufgelöst.");
    }

    private static String name(UUID u) {
        Player p = Bukkit.getPlayer(u);
        return p != null ? p.getName() : Bukkit.getOfflinePlayer(u).getName();
    }

    // ---------------------------------------------------------------- Bereit / Abstimmung

    public boolean isReady(UUID u) {
        return ready.contains(u);
    }

    public void toggleReady(Player p) {
        if (!ready.remove(p.getUniqueId())) {
            ready.add(p.getUniqueId());
            Msg.send(p, ChatColor.GREEN + "Du bist bereit.");
        } else {
            Msg.send(p, "Du bist nicht mehr bereit.");
        }
        giveItems(p);
    }

    public VoteTally votes() {
        return votes;
    }

    public void vote(Player p, int minutes) {
        if (votes.vote(p.getUniqueId(), minutes)) {
            Msg.send(p, "Deine Stimme: " + ChatColor.YELLOW + Msg.duration(minutes));
        } else {
            Msg.send(p, "Wählbar: " + String.join(", ", votes.options().stream().map(Msg::duration).toList()));
        }
    }

    // ---------------------------------------------------------------- Items und Menü

    public void giveItems(Player p) {
        p.getInventory().setItem(0, item(Material.CLOCK, ChatColor.YELLOW + "Spieldauer wählen", ITEM_VOTE));
        boolean r = isReady(p.getUniqueId());
        p.getInventory().setItem(8, item(r ? Material.LIME_DYE : Material.GRAY_DYE,
                r ? ChatColor.GREEN + "Bereit ✔" : ChatColor.GRAY + "Bereit? (klicken)", ITEM_READY));
    }

    private ItemStack item(Material m, String name, String id) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        meta.setDisplayName(name);
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, id);
        it.setItemMeta(meta);
        return it;
    }

    /** Kennung eines Lobby-Items oder null. */
    public String itemId(ItemStack it) {
        if (it == null || !it.hasItemMeta()) return null;
        return it.getItemMeta().getPersistentDataContainer().get(itemKey, PersistentDataType.STRING);
    }

    public Integer menuDuration(ItemStack it) {
        if (it == null || !it.hasItemMeta()) return null;
        return it.getItemMeta().getPersistentDataContainer().get(durationKey, PersistentDataType.INTEGER);
    }

    public void openVoteMenu(Player p) {
        VoteMenu holder = new VoteMenu();
        Inventory inv = Bukkit.createInventory(holder, 9, "Spieldauer wählen");
        holder.inventory = inv;
        List<Integer> opts = votes.options();
        Map<Integer, Integer> counts = votes.counts();
        Integer mine = votes.voteOf(p.getUniqueId());
        int start = Math.max(0, (9 - opts.size()) / 2);
        for (int i = 0; i < opts.size() && start + i < 9; i++) {
            int m = opts.get(i);
            ItemStack it = new ItemStack(Integer.valueOf(m).equals(mine) ? Material.LIME_CONCRETE : Material.WHITE_CONCRETE, Math.max(1, Math.min(64, counts.get(m))));
            ItemMeta meta = it.getItemMeta();
            meta.setDisplayName(ChatColor.YELLOW + Msg.duration(m));
            meta.setLore(List.of(ChatColor.GRAY + "Stimmen: " + counts.get(m),
                    Integer.valueOf(m).equals(mine) ? ChatColor.GREEN + "Deine Wahl" : ChatColor.GRAY + "Klicken zum Wählen"));
            meta.getPersistentDataContainer().set(durationKey, PersistentDataType.INTEGER, m);
            it.setItemMeta(meta);
            inv.setItem(start + i, it);
        }
        p.openInventory(inv);
    }

    /** Markiert das Abstimmungsmenü. */
    public static final class VoteMenu implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
