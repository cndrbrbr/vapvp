package io.github.cndrbrbr.vapvp.game;

import io.github.cndrbrbr.vapvp.VaPvPPlugin;
import io.github.cndrbrbr.vapvp.lobby.AutoStartPolicy;
import io.github.cndrbrbr.vapvp.lobby.LobbyService;
import io.github.cndrbrbr.vapvp.lobby.TeamPairing;
import io.github.cndrbrbr.vapvp.round.Schedule;
import io.github.cndrbrbr.vapvp.round.TeamStanding;
import io.github.cndrbrbr.vapvp.round.Tiebreak;
import io.github.cndrbrbr.vapvp.util.Msg;
import io.github.cndrbrbr.vapvp.util.PlayerReset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Difficulty;
import org.bukkit.FireworkEffect;
import org.bukkit.GameMode;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

/** Zustandsmaschine und 1-s-Tick des Automodus. */
public final class RoundManager {

    private final VaPvPPlugin plugin;
    private final LobbyService lobby;
    private final GameWorlds worlds;
    private final Random random = new Random();
    private final Scoreboard board;
    private final BossBar bar;
    private BukkitTask task;

    private volatile Phase phase = Phase.LOBBY;
    private volatile Round round;
    private int countdown = AutoStartPolicy.NONE;
    private int endCountdown;
    private Integer forcedDuration;
    private final Map<UUID, Location> deathLocations = new HashMap<>();

    public RoundManager(VaPvPPlugin plugin, LobbyService lobby) {
        this.plugin = plugin;
        this.lobby = lobby;
        this.worlds = new GameWorlds(plugin);
        this.board = Bukkit.getScoreboardManager().getNewScoreboard();
        this.bar = Bukkit.createBossBar("VaPvP", BarColor.YELLOW, BarStyle.SOLID);
    }

    public Phase phase() { return phase; }
    public Round round() { return round; }
    public Scoreboard board() { return board; }

    public void start() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 20L, 20L);
    }

    public void shutdown() {
        if (task != null) task.cancel();
        if (round != null) {
            Msg.broadcast(ChatColor.RED + "Server wird neu gestartet – die Runde ist abgebrochen.");
        }
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (round != null) p.teleport(lobby.spawn());
            bar.removePlayer(p);
        }
        bar.removeAll();
    }

    // ================================================================ Spielwelt

    /** Admin: neue Spielwelt erzwingen (nur ohne laufende Runde). */
    public boolean newWorld() {
        if (round != null) return false;
        worlds.reset();
        return true;
    }

    public void initWorlds() {
        worlds.init();
    }

    public World gameWorld() {
        return worlds.world();
    }

    public Location gameSpawn() {
        World w = gameWorld();
        Location s = w.getSpawnLocation();
        int y = w.getHighestBlockYAt(s.getBlockX(), s.getBlockZ());
        return new Location(w, s.getBlockX() + 0.5, y + 1, s.getBlockZ() + 0.5);
    }

    // ================================================================ Tick

    private void tick() {
        switch (phase) {
            case LOBBY, COUNTDOWN -> tickLobby();
            case PEACE, RUNNING, FINALE, SUDDEN_DEATH -> tickRound();
            case ENDED -> tickEnded();
        }
        updateSidebar();
    }

    private void tickLobby() {
        int players = lobby.count();
        int next = forcedDuration != null && countdown != AutoStartPolicy.NONE
                ? countdown
                : plugin.cfg().autoStart().next(countdown, players, lobby.readyCount());
        if (forcedDuration != null && players < 2) next = AutoStartPolicy.NONE;

        if (next == AutoStartPolicy.NONE) {
            if (countdown != AutoStartPolicy.NONE) {
                Msg.broadcast(ChatColor.RED + "Countdown abgebrochen – zu wenige Spieler.");
            }
            countdown = AutoStartPolicy.NONE;
            forcedDuration = null;
            phase = Phase.LOBBY;
            int missing = plugin.cfg().autoStart().minPlayers() - players;
            bar.setColor(BarColor.WHITE);
            bar.setProgress(Math.min(1.0, players / (double) plugin.cfg().autoStart().minPlayers()));
            bar.setTitle(ChatColor.YELLOW + "VaPvP-Lobby " + ChatColor.GRAY + "– noch " + Math.max(0, missing)
                    + " Spieler bis zum Start");
            return;
        }
        if (countdown == AutoStartPolicy.NONE || next < countdown && next == plugin.cfg().autoStart().shortCountdown()) {
            Msg.broadcast("Runde startet in " + ChatColor.YELLOW + Msg.time(next) + ChatColor.RESET + ".");
        }
        countdown = next;
        phase = Phase.COUNTDOWN;
        int dur = forcedDuration != null ? forcedDuration : lobby.votes().result();
        bar.setColor(BarColor.GREEN);
        bar.setProgress(Math.max(0, Math.min(1, countdown / (double) plugin.cfg().autoStart().longCountdown())));
        bar.setTitle(ChatColor.GREEN + "Start in " + Msg.time(countdown) + ChatColor.GRAY + " – Dauer: "
                + ChatColor.YELLOW + Msg.duration(dur));
        if (countdown <= 5 && countdown > 0 || countdown == 10 || countdown == 60) {
            for (UUID u : lobby.players()) {
                Player p = Bukkit.getPlayer(u);
                if (p != null) p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 1f, 1.2f);
            }
            if (countdown <= 5) Msg.titleAll(ChatColor.GOLD + String.valueOf(countdown), "");
        }
        if (countdown <= 0) {
            startRound(dur);
        } else {
            countdown--;
        }
    }

    private void tickRound() {
        Round r = round;
        r.tick();
        Schedule s = r.schedule();
        int t = r.elapsed();

        if (t == 0) {
            Msg.titleAll(ChatColor.GREEN + "Los!", ChatColor.GRAY + "Friedenszeit: " + Msg.time(s.peaceEnd()));
            Msg.broadcast("Die Runde läuft! Friedenszeit " + Msg.time(s.peaceEnd()) + ", danach ist PvP an.");
        } else if (t < 0 && t >= -3) {
            Msg.titleAll(ChatColor.GOLD + String.valueOf(-t), "");
        }
        if (t == s.peaceEnd() && phase == Phase.PEACE) {
            phase = Phase.RUNNING;
            Msg.titleAll(ChatColor.RED + "PvP ist an!", ChatColor.GRAY + "Die Friedenszeit ist vorbei");
            Msg.broadcast(ChatColor.RED + "Die Friedenszeit ist vorbei – PvP ist an!");
            for (Player p : Bukkit.getOnlinePlayers()) p.playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.6f, 1f);
        }
        if (t >= s.suddenDeathAt()) {
            Msg.broadcast("Die Zeit ist abgelaufen!");
            finishByTiebreak();
            return;
        }
        updateRoundBar(r);
    }

    private void updateRoundBar(Round r) {
        Schedule s = r.schedule();
        int t = r.elapsed();
        if (t < 0) {
            bar.setColor(BarColor.WHITE);
            bar.setProgress(1);
            bar.setTitle(ChatColor.WHITE + "Gleich geht's los …");
        } else if (phase == Phase.PEACE) {
            bar.setColor(BarColor.GREEN);
            bar.setProgress(clamp(1 - t / (double) s.peaceEnd()));
            bar.setTitle(ChatColor.GREEN + "Friedenszeit " + Msg.time(s.peaceEnd() - t) + ChatColor.GRAY + " | Runde "
                    + Msg.time(s.suddenDeathAt() - t));
        } else {
            bar.setColor(BarColor.RED);
            bar.setProgress(clamp(1 - t / (double) s.suddenDeathAt()));
            bar.setTitle(ChatColor.RED + "Kampf" + ChatColor.GRAY + " | Restzeit " + ChatColor.WHITE
                    + Msg.time(s.suddenDeathAt() - t) + ChatColor.GRAY + " | Teams: " + r.aliveTeams().size());
        }
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }

    private void tickEnded() {
        endCountdown--;
        bar.setColor(BarColor.PURPLE);
        bar.setProgress(clamp(endCountdown / (double) plugin.cfg().endCelebration()));
        bar.setTitle(ChatColor.LIGHT_PURPLE + "Zurück in die Lobby in " + Msg.time(endCountdown));
        if (endCountdown % 3 == 0 && round != null) fireworks();
        if (endCountdown <= 0) returnToLobby();
    }

    // ================================================================ Start

    /** Admin: Runde mit fester Dauer in 10 s starten (ab 2 Spielern). */
    public boolean forceStart(Integer minutes) {
        if (phase != Phase.LOBBY && phase != Phase.COUNTDOWN) return false;
        if (lobby.count() < 2) return false;
        forcedDuration = minutes != null ? minutes : lobby.votes().result();
        countdown = Math.min(countdown == AutoStartPolicy.NONE ? 10 : countdown, 10);
        phase = Phase.COUNTDOWN;
        return true;
    }

    private void startRound(int minutes) {
        forcedDuration = null;
        countdown = AutoStartPolicy.NONE;
        var cfg = plugin.cfg();

        var result = TeamPairing.pair(lobby.players(), lobby.pairs(), cfg.autoStart().maxPlayers(), random);
        List<List<UUID>> teamLists = new ArrayList<>(result.teams());
        if (teamLists.size() < 2) {
            Msg.broadcast(ChatColor.RED + "Zu wenige Spieler – Start abgebrochen.");
            phase = Phase.LOBBY;
            return;
        }

        List<GameTeam> teams = new ArrayList<>();
        for (int i = 0; i < teamLists.size(); i++) teams.add(GameTeam.create(i, teamLists.get(i)));
        Map<UUID, String> names = new HashMap<>();
        teamLists.forEach(l -> l.forEach(u -> names.put(u, Bukkit.getPlayer(u).getName())));

        Schedule schedule = Schedule.of(minutes, teams.size(), cfg.scaling());
        Round r = new Round(schedule, teams, names, cfg.startFreeze());

        worlds.markUsed();
        World w = gameWorld();
        Location center = gameSpawn();
        w.setDifficulty(Difficulty.NORMAL);
        w.setTime(1000);
        w.setStorm(false);
        w.setThundering(false);
        w.setGameRule(GameRule.KEEP_INVENTORY, false);
        w.getWorldBorder().setCenter(center);
        w.getWorldBorder().setSize(schedule.borderStartSize());
        w.getWorldBorder().setDamageAmount(0.5);
        w.getWorldBorder().setDamageBuffer(0);

        setupBoardTeams(teams);
        List<Location> spots = podests(center, teams);

        // Extra-Herzen nur für einen Einzelspieler unter Zweierteams, nicht im 1 gegen 1
        boolean mixed = teams.stream().anyMatch(t -> t.members().size() > 1);
        int idx = 0;
        for (GameTeam t : teams) {
            double maxHealth = 20 + (mixed && t.members().size() == 1 ? cfg.soloBonusHearts() * 2 : 0);
            for (UUID u : t.members()) {
                Player p = Bukkit.getPlayer(u);
                lobby.leave(u);
                if (p == null) continue;
                PlayerReset.reset(p, GameMode.SURVIVAL, maxHealth);
                p.teleport(spots.get(idx++));
                p.sendTitle(t.color() + "Team " + t.name(), ChatColor.GRAY + mates(t, u), 5, 60, 15);
            }
        }
        for (UUID u : result.overflow()) {
            Player p = Bukkit.getPlayer(u);
            lobby.leave(u);
            if (p != null) {
                makeSpectator(p, center);
                Msg.send(p, "Die Runde ist voll – du schaust zu und spielst die nächste Runde.");
            }
        }

        round = r;
        phase = Phase.PEACE;
        Msg.broadcast(ChatColor.GREEN + "Neue Runde: " + ChatColor.YELLOW + Msg.duration(minutes) + ChatColor.GREEN
                + ", " + teams.size() + " Teams, Welt " + schedule.borderStartSize() + " × " + schedule.borderStartSize()
                + " Blöcke.");
        for (GameTeam t : teams) {
            Msg.broadcast("  " + t.display() + ": " + String.join(", ", t.members().stream().map(names::get).toList()));
        }
    }

    private static String mates(GameTeam t, UUID self) {
        List<String> others = t.members().stream().filter(u -> !u.equals(self))
                .map(u -> Bukkit.getOfflinePlayer(u).getName()).toList();
        return others.isEmpty() ? "Du spielst allein" : "mit " + String.join(", ", others);
    }

    /** Startpunkte im Kreis um den Spawn; Teammitglieder stehen nebeneinander. */
    private List<Location> podests(Location center, List<GameTeam> teams) {
        int n = teams.stream().mapToInt(t -> t.members().size()).sum();
        double radius = Math.max(8, n * 3 / (2 * Math.PI));
        List<Location> out = new ArrayList<>();
        int i = 0;
        for (GameTeam t : teams) {
            for (int k = 0; k < t.members().size(); k++, i++) {
                double a = 2 * Math.PI * i / n;
                int x = center.getBlockX() + (int) Math.round(Math.cos(a) * radius);
                int z = center.getBlockZ() + (int) Math.round(Math.sin(a) * radius);
                World w = center.getWorld();
                int y = w.getHighestBlockYAt(x, z);
                Block top = w.getBlockAt(x, y, z);
                if (top.isLiquid() || top.getType() == Material.AIR) top.setType(Material.SMOOTH_STONE);
                Location loc = new Location(w, x + 0.5, y + 1, z + 0.5);
                loc.setDirection(center.toVector().subtract(loc.toVector()).setY(0));
                out.add(loc);
            }
        }
        return out;
    }

    private void setupBoardTeams(List<GameTeam> teams) {
        clearBoardTeams();
        for (GameTeam t : teams) {
            Team st = board.registerNewTeam("vp" + t.id());
            st.setColor(t.color());
            st.setPrefix(t.color() + "");
            st.setAllowFriendlyFire(false);
            st.setCanSeeFriendlyInvisibles(true);
            for (UUID u : t.members()) {
                String n = Bukkit.getOfflinePlayer(u).getName();
                if (n != null) st.addEntry(n);
            }
        }
    }

    private void clearBoardTeams() {
        for (Team t : new ArrayList<>(board.getTeams())) t.unregister();
    }

    // ================================================================ Ausscheiden und Ende

    public void rememberDeath(UUID u, Location loc) {
        deathLocations.put(u, loc);
    }

    public Location takeDeathLocation(UUID u) {
        return deathLocations.remove(u);
    }

    /** Spieler ist tot (oder anderweitig raus). killer darf null sein. */
    public void eliminate(Player victim, Player killer) {
        Round r = round;
        if (r == null || !phase.inRound() || !r.isAlive(victim.getUniqueId())) return;
        r.eliminate(victim.getUniqueId());
        GameTeam vt = r.teamOf(victim.getUniqueId());
        String vName = vt.color() + victim.getName() + ChatColor.RESET;
        if (killer != null && r.isAlive(killer.getUniqueId())) {
            r.participant(killer.getUniqueId()).addKill();
            GameTeam kt = r.teamOf(killer.getUniqueId());
            String weapon = killer.getInventory().getItemInMainHand().getType() == Material.AIR
                    ? "Faust" : pretty(killer.getInventory().getItemInMainHand().getType());
            Msg.broadcast(ChatColor.RED + "☠ " + vName + " wurde von " + kt.color() + killer.getName() + ChatColor.RESET
                    + " getötet (" + weapon + ").");
        } else {
            Msg.broadcast(ChatColor.RED + "☠ " + vName + " ist ausgeschieden.");
        }
        if (vt.members().stream().noneMatch(r::isAlive)) {
            Msg.broadcast(vt.display() + ChatColor.RED + " ist ausgeschieden.");
        }
        List<GameTeam> alive = r.aliveTeams();
        Msg.broadcast(ChatColor.GRAY + "Noch " + alive.size() + " Teams, " + r.alivePlayers() + " Spieler.");
        for (Player p : Bukkit.getOnlinePlayers()) p.playSound(p.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.5f, 1f);

        if (alive.size() == 1) {
            finish(alive.getFirst(), Tiebreak.Reason.LAST_TEAM);
        } else if (alive.isEmpty()) {
            finish(r.teamOf(r.lastEliminated()), Tiebreak.Reason.LAST_TEAM);
        }
    }

    private static String pretty(Material m) {
        String s = m.name().toLowerCase().replace('_', ' ');
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private void finishByTiebreak() {
        Round r = round;
        List<TeamStanding> standings = new ArrayList<>();
        for (GameTeam t : r.aliveTeams()) {
            double health = 0;
            int aliveCount = 0;
            for (UUID u : t.members()) {
                if (!r.isAlive(u)) continue;
                aliveCount++;
                Player p = Bukkit.getPlayer(u);
                if (p != null) health += p.getHealth();
            }
            standings.add(new TeamStanding(t.id(), aliveCount, r.teamKills(t), health));
        }
        if (standings.isEmpty()) {
            finish(r.teamOf(r.lastEliminated()), Tiebreak.Reason.LAST_TEAM);
            return;
        }
        Tiebreak.Result res = Tiebreak.decide(standings, random);
        finish(r.team(res.teamId()), res.reason());
    }

    private void finish(GameTeam winner, Tiebreak.Reason reason) {
        Round r = round;
        phase = Phase.ENDED;
        endCountdown = plugin.cfg().endCelebration();
        String why = switch (reason) {
            case LAST_TEAM -> "als letztes Team";
            case ALIVE -> "mit den meisten Überlebenden";
            case KILLS -> "mit den meisten Kills";
            case HEALTH -> "mit den meisten Herzen";
            case LOT -> "per Los";
        };
        String names = winner == null ? "" : String.join(" & ",
                winner.members().stream().map(u -> r.participant(u).name()).toList());
        Msg.titleAll(winner == null ? ChatColor.GRAY + "Kein Sieger" : winner.color() + "Team " + winner.name() + " gewinnt!",
                ChatColor.GRAY + names);
        Msg.broadcast(ChatColor.GOLD + "★ " + (winner == null ? "Kein Sieger" : winner.display() + ChatColor.GOLD
                + " (" + names + ") gewinnt " + why) + "!");
        if (winner != null) {
            plugin.room().addWinner(winner.color() + names + ChatColor.GRAY + " (" + Msg.duration(r.schedule().durationMinutes()) + ")");
        }
        Msg.broadcast(ChatColor.GRAY + "Spielzeit " + Msg.time(r.elapsed()) + ". Kills:");
        r.participants().stream()
                .filter(p -> p.kills() > 0)
                .sorted(Comparator.comparingInt(Participant::kills).reversed())
                .limit(5)
                .forEach(p -> Msg.broadcast("  " + r.team(p.teamId()).color() + p.name() + ChatColor.RESET + ": " + p.kills()));
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
            if (r.isAlive(p.getUniqueId())) p.setInvulnerable(true);
        }
    }

    /** Admin: laufende Runde ohne Sieger beenden. */
    public boolean abort() {
        if (round == null) return false;
        Msg.broadcast(ChatColor.RED + "Die Runde wurde von der Spielleitung abgebrochen.");
        returnToLobby();
        return true;
    }

    private void fireworks() {
        Round r = round;
        for (GameTeam t : r.aliveTeams()) {
            for (UUID u : t.members()) {
                Player p = Bukkit.getPlayer(u);
                if (p == null || !p.getWorld().equals(gameWorld())) continue;
                p.getWorld().spawn(p.getLocation().add(0, 1, 0), Firework.class, fw -> {
                    FireworkMeta meta = fw.getFireworkMeta();
                    meta.addEffect(FireworkEffect.builder().withColor(Color.ORANGE, Color.YELLOW)
                            .with(FireworkEffect.Type.BALL_LARGE).withFlicker().build());
                    meta.setPower(1);
                    fw.setFireworkMeta(meta);
                });
            }
        }
    }

    private void returnToLobby() {
        round = null;
        phase = Phase.LOBBY;
        countdown = AutoStartPolicy.NONE;
        forcedDuration = null;
        deathLocations.clear();
        clearBoardTeams();
        lobby.resetForNextRound();
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.setInvulnerable(false);
            lobby.enter(p);
        }
        Msg.broadcast("Willkommen zurück in der Lobby! Die Welt wird neu erzeugt, die nächste Runde startet automatisch.");
        // Einen Tick später, damit alle Spieler die alte Welt sicher verlassen haben
        Bukkit.getScheduler().runTaskLater(plugin, worlds::reset, 2L);
    }

    // ================================================================ Join / Zuschauer

    /** Spieler kommt auf den Server oder zurück in die Lobby-Logik. */
    public void handleJoin(Player p) {
        p.setScoreboard(board);
        bar.addPlayer(p);
        p.setInvulnerable(false);
        Round r = round;
        if (r == null || phase == Phase.LOBBY || phase == Phase.COUNTDOWN) {
            lobby.enter(p);
            return;
        }
        if (r.isAlive(p.getUniqueId())) {
            if (lobby.isLobby(p.getWorld())) p.teleport(gameSpawn());
            Msg.send(p, "Willkommen zurück – die Runde läuft.");
            return;
        }
        makeSpectator(p, gameSpawn());
        Msg.send(p, r.participant(p.getUniqueId()) != null
                ? "Du bist ausgeschieden und schaust zu."
                : "Eine Runde läuft gerade – du schaust zu und spielst die nächste Runde mit.");
    }

    public void handleQuit(Player p) {
        lobby.leave(p.getUniqueId());
        bar.removePlayer(p);
    }

    public void makeSpectator(Player p, Location at) {
        AttributeReset.reset(p);
        PlayerReset.reset(p, GameMode.SPECTATOR, 20);
        if (at != null) p.teleport(at);
        Msg.actionBar(p, ChatColor.GRAY + "Zuschauer – /vp spec <spieler>");
    }

    /** Lebende Teilnehmer, die gerade nicht bewegt werden dürfen. */
    public boolean isFrozen(Player p) {
        Round r = round;
        return r != null && phase.inRound() && r.frozen() && r.isAlive(p.getUniqueId());
    }

    public boolean isAlivePlayer(Player p) {
        Round r = round;
        return r != null && phase.inRound() && r.isAlive(p.getUniqueId());
    }

    public boolean pvpAllowed() {
        Round r = round;
        return r != null && (phase == Phase.RUNNING || phase == Phase.FINALE || phase == Phase.SUDDEN_DEATH) && !r.frozen();
    }

    /** Zuschauer im Sinne des Chats: Runde läuft und Spieler lebt nicht. */
    public boolean isSpectator(UUID u) {
        Round r = round;
        return r != null && phase.inRound() && !r.isAlive(u);
    }

    // ================================================================ Statustafel in der Lobby

    /** Zeilen für die schwebende Statustafel über den Abstimmungssteinen. */
    public List<String> boardLines() {
        List<String> l = new ArrayList<>();
        l.add(ChatColor.RED + "" + ChatColor.BOLD + "VaPvP");
        Round r = round;
        var cfg = plugin.cfg();
        if (r == null) {
            l.add(ChatColor.GRAY + "Spieler: " + ChatColor.WHITE + lobby.count() + "/" + cfg.autoStart().maxPlayers()
                    + ChatColor.GRAY + "  Bereit: " + ChatColor.WHITE + lobby.readyCount());
            l.add(ChatColor.GRAY + "Spieldauer: " + ChatColor.YELLOW + Msg.duration(forcedDuration != null ? forcedDuration : lobby.votes().result()));
            l.add(countdown == AutoStartPolicy.NONE
                    ? ChatColor.GRAY + "Warte auf " + Math.max(0, cfg.autoStart().minPlayers() - lobby.count()) + " Spieler …"
                    : ChatColor.GREEN + "Start in " + Msg.time(countdown));
        } else {
            l.add(ChatColor.GRAY + "Runde läuft: " + ChatColor.WHITE + phase.label());
            l.add(ChatColor.GRAY + "Restzeit: " + ChatColor.WHITE + Msg.time(r.schedule().suddenDeathAt() - Math.max(0, r.elapsed())));
            l.add(ChatColor.GRAY + "Teams: " + ChatColor.WHITE + r.aliveTeams().size() + "/" + r.teams().size()
                    + ChatColor.GRAY + "  Spieler: " + ChatColor.WHITE + r.alivePlayers());
        }
        return l;
    }

    // ================================================================ Seitenleiste

    private void updateSidebar() {
        Objective old = board.getObjective("vapvp");
        if (old != null) old.unregister();
        Objective o = board.registerNewObjective("vapvp", org.bukkit.scoreboard.Criteria.DUMMY,
                ChatColor.GOLD + "" + ChatColor.BOLD + "VaPvP");
        o.setDisplaySlot(DisplaySlot.SIDEBAR);
        List<String> lines = new ArrayList<>();
        Round r = round;
        if (r == null) {
            var cfg = plugin.cfg();
            lines.add(ChatColor.GRAY + "Spieler: " + ChatColor.WHITE + lobby.count() + "/" + cfg.autoStart().maxPlayers());
            lines.add(ChatColor.GRAY + "Bereit: " + ChatColor.WHITE + lobby.readyCount());
            lines.add(" ");
            lines.add(ChatColor.YELLOW + "Spieldauer (Stimmen)");
            int winner = lobby.votes().result();
            for (var e : lobby.votes().counts().entrySet()) {
                lines.add((e.getKey() == winner ? ChatColor.GREEN + "» " : ChatColor.GRAY + "  ")
                        + Msg.duration(e.getKey()) + ": " + e.getValue());
            }
            lines.add("  ");
            lines.add(countdown == AutoStartPolicy.NONE
                    ? ChatColor.GRAY + "Warte auf Spieler …"
                    : ChatColor.GREEN + "Start in " + Msg.time(countdown));
        } else {
            Schedule s = r.schedule();
            lines.add(ChatColor.GRAY + "Phase: " + ChatColor.WHITE + phase.label());
            lines.add(ChatColor.GRAY + "Restzeit: " + ChatColor.WHITE + Msg.time(s.suddenDeathAt() - Math.max(0, r.elapsed())));
            lines.add(ChatColor.GRAY + "Grenze: " + ChatColor.WHITE + (int) gameWorld().getWorldBorder().getSize());
            lines.add(" ");
            lines.add(ChatColor.YELLOW + "Teams (" + r.aliveTeams().size() + "/" + r.teams().size() + ")");
            int shown = 0;
            for (GameTeam t : r.teams()) {
                long alive = t.members().stream().filter(r::isAlive).count();
                if (alive == 0) continue;
                if (++shown > 8) break;
                lines.add(t.color() + t.name() + ChatColor.GRAY + " " + "❤".repeat((int) alive) + " " + r.teamKills(t) + "☠");
            }
        }
        int score = lines.size();
        for (String line : lines) o.getScore(line).setScore(score--);
    }

    /** Hilfsklasse, damit Extra-Herzen beim Zuschauen verschwinden. */
    private static final class AttributeReset {
        static void reset(Player p) {
            var hp = p.getAttribute(Attribute.MAX_HEALTH);
            if (hp != null) hp.setBaseValue(20);
        }
    }
}
