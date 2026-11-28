package io.github.cndrbrbr.vapvp.command;

import io.github.cndrbrbr.vapvp.VaPvPPlugin;
import io.github.cndrbrbr.vapvp.game.GameTeam;
import io.github.cndrbrbr.vapvp.game.Phase;
import io.github.cndrbrbr.vapvp.game.Round;
import io.github.cndrbrbr.vapvp.game.RoundManager;
import io.github.cndrbrbr.vapvp.lobby.LobbyService;
import io.github.cndrbrbr.vapvp.util.Msg;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

/** /vapvp bzw. /vp. */
public final class VpCommand implements TabExecutor {

    private static final String ADMIN = "vapvp.admin";

    private final VaPvPPlugin plugin;
    private final RoundManager rounds;
    private final LobbyService lobby;

    public VpCommand(VaPvPPlugin plugin, RoundManager rounds, LobbyService lobby) {
        this.plugin = plugin;
        this.rounds = rounds;
        this.lobby = lobby;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        String sub = args.length == 0 ? "status" : args[0].toLowerCase();
        switch (sub) {
            case "team" -> team(sender, args);
            case "vote" -> vote(sender, args);
            case "bereit", "ready" -> ready(sender);
            case "status" -> status(sender);
            case "spec" -> spec(sender, args);
            case "forcestart" -> forceStart(sender, args);
            case "abort" -> {
                if (admin(sender) && !rounds.abort()) Msg.send(sender, "Es läuft keine Runde.");
            }
            case "neuewelt" -> {
                if (admin(sender)) {
                    Msg.send(sender, rounds.newWorld() ? "Neue Spielwelt erzeugt: " + rounds.gameWorld().getName()
                            : "Geht nur, wenn keine Runde läuft.");
                }
            }
            case "lobby" -> {
                if (admin(sender)) {
                    if (!(sender instanceof org.bukkit.entity.Player p) || !lobby.isLobby(p.getWorld())) {
                        Msg.send(sender, "Im Spiel in der Lobby-Welt an der gewünschten Stelle stehen.");
                    } else {
                        var l = p.getLocation();
                        plugin.room().build(new org.bukkit.Location(l.getWorld(), l.getBlockX(), l.getBlockY() - 1, l.getBlockZ()));
                        Msg.send(sender, "Lobby-Raum hier gebaut, Weltspawn in den Raum gesetzt.");
                    }
                }
            }
            case "reload" -> {
                if (admin(sender)) {
                    plugin.reloadAll();
                    Msg.send(sender, "Konfiguration neu geladen (gilt ab der nächsten Runde).");
                }
            }
            default -> help(sender);
        }
        return true;
    }

    private void help(CommandSender s) {
        Msg.send(s, ChatColor.YELLOW + "/vp team <spieler>" + ChatColor.RESET + " – Teampartner einladen / Einladung annehmen");
        Msg.send(s, ChatColor.YELLOW + "/vp team verlassen" + ChatColor.RESET + " – Team auflösen");
        Msg.send(s, ChatColor.YELLOW + "/vp vote <minuten>" + ChatColor.RESET + " – Spieldauer wählen");
        Msg.send(s, ChatColor.YELLOW + "/vp bereit" + ChatColor.RESET + " – bereit melden");
        Msg.send(s, ChatColor.YELLOW + "/vp status" + ChatColor.RESET + " – Stand der Runde");
        Msg.send(s, ChatColor.YELLOW + "/vp spec <spieler>" + ChatColor.RESET + " – als Zuschauer mitschauen");
        if (s.hasPermission(ADMIN)) {
            Msg.send(s, ChatColor.YELLOW + "/vp forcestart [minuten] | abort | reload | lobby | neuewelt");
        }
    }

    private boolean admin(CommandSender s) {
        if (s.hasPermission(ADMIN)) return true;
        Msg.send(s, ChatColor.RED + "Keine Berechtigung.");
        return false;
    }

    private Player lobbyPlayer(CommandSender s) {
        if (!(s instanceof Player p)) {
            Msg.send(s, "Nur für Spieler.");
            return null;
        }
        if (rounds.round() != null) {
            Msg.send(p, "Das geht nur in der Lobby vor dem Start.");
            return null;
        }
        return p;
    }

    private void team(CommandSender s, String[] args) {
        Player p = lobbyPlayer(s);
        if (p == null) return;
        if (args.length < 2) {
            UUID partner = lobby.partnerOf(p.getUniqueId());
            Msg.send(p, partner == null ? "Du hast noch keinen Partner. " + ChatColor.YELLOW + "/vp team <spieler>"
                    : "Dein Partner: " + Bukkit.getOfflinePlayer(partner).getName());
            return;
        }
        if (args[1].equalsIgnoreCase("verlassen") || args[1].equalsIgnoreCase("leave")) {
            lobby.leaveTeam(p);
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            Msg.send(p, args[1] + " ist nicht online.");
            return;
        }
        lobby.invite(p, target);
    }

    private void vote(CommandSender s, String[] args) {
        Player p = lobbyPlayer(s);
        if (p == null) return;
        if (args.length < 2) {
            lobby.openVoteMenu(p);
            return;
        }
        try {
            lobby.vote(p, Integer.parseInt(args[1]));
        } catch (NumberFormatException ex) {
            lobby.vote(p, -1);
        }
    }

    private void ready(CommandSender s) {
        Player p = lobbyPlayer(s);
        if (p != null) lobby.toggleReady(p);
    }

    private void status(CommandSender s) {
        Round r = rounds.round();
        if (r == null) {
            Msg.send(s, "Lobby: " + lobby.count() + " Spieler, " + lobby.readyCount() + " bereit, Dauer-Favorit "
                    + Msg.duration(lobby.votes().result()) + ".");
            return;
        }
        var sc = r.schedule();
        Msg.send(s, "Phase " + ChatColor.YELLOW + rounds.phase().label() + ChatColor.RESET + ", Spielzeit "
                + Msg.time(Math.max(0, r.elapsed())) + " von " + Msg.duration(sc.durationMinutes()) + ", Grenze "
                + (int) rounds.gameWorld().getWorldBorder().getSize() + ".");
        for (GameTeam t : r.teams()) {
            List<String> members = new ArrayList<>();
            for (UUID u : t.members()) {
                var part = r.participant(u);
                members.add((part.alive() ? ChatColor.WHITE : ChatColor.DARK_GRAY + "" + ChatColor.STRIKETHROUGH)
                        + part.name() + ChatColor.RESET + (part.kills() > 0 ? " (" + part.kills() + "☠)" : ""));
            }
            Msg.send(s, "  " + t.display() + ": " + String.join(", ", members));
        }
    }

    private void spec(CommandSender s, String[] args) {
        if (!(s instanceof Player p)) {
            Msg.send(s, "Nur für Spieler.");
            return;
        }
        if (!rounds.isSpectator(p.getUniqueId()) || p.getGameMode() != GameMode.SPECTATOR) {
            Msg.send(p, "Nur Zuschauer können das während einer Runde.");
            return;
        }
        if (args.length < 2) {
            Msg.send(p, "/vp spec <spieler>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null || !rounds.round().isAlive(target.getUniqueId())) {
            Msg.send(p, "Kein lebender Spieler mit diesem Namen.");
            return;
        }
        p.setSpectatorTarget(null);
        p.teleport(target.getLocation());
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (p.isOnline() && target.isOnline() && p.getGameMode() == GameMode.SPECTATOR) p.setSpectatorTarget(target);
        }, 5L);
        Msg.send(p, "Du schaust " + target.getName() + " zu. Shift = loslassen.");
    }

    private void forceStart(CommandSender s, String[] args) {
        if (!admin(s)) return;
        Integer minutes = null;
        if (args.length >= 2) {
            try {
                minutes = Integer.parseInt(args[1]);
            } catch (NumberFormatException ex) {
                Msg.send(s, "Minuten als Zahl angeben.");
                return;
            }
            if (minutes < 1) {
                Msg.send(s, "Mindestens 1 Minute.");
                return;
            }
        }
        if (rounds.phase() != Phase.LOBBY && rounds.phase() != Phase.COUNTDOWN) {
            Msg.send(s, "Es läuft schon eine Runde.");
        } else if (!rounds.forceStart(minutes)) {
            Msg.send(s, "Mindestens 2 Spieler in der Lobby nötig.");
        } else {
            Msg.send(s, "Start in 10 Sekunden.");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            List<String> subs = new ArrayList<>(List.of("team", "vote", "bereit", "status", "spec"));
            if (s.hasPermission(ADMIN)) subs.addAll(List.of("forcestart", "abort", "reload", "lobby", "neuewelt"));
            subs.stream().filter(x -> x.startsWith(args[0].toLowerCase())).forEach(out::add);
        } else if (args.length == 2) {
            switch (args[0].toLowerCase()) {
                case "team" -> {
                    out.add("verlassen");
                    Bukkit.getOnlinePlayers().forEach(p -> out.add(p.getName()));
                }
                case "spec" -> {
                    Round r = rounds.round();
                    if (r != null) Bukkit.getOnlinePlayers().stream().filter(p -> r.isAlive(p.getUniqueId()))
                            .forEach(p -> out.add(p.getName()));
                }
                case "vote", "forcestart" -> plugin.cfg().durations().forEach(d -> out.add(String.valueOf(d)));
                default -> { }
            }
            out.removeIf(x -> !x.toLowerCase().startsWith(args[1].toLowerCase()));
        }
        return out;
    }
}
