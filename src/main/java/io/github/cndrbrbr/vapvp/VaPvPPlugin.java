package io.github.cndrbrbr.vapvp;

import io.github.cndrbrbr.vapvp.command.VpCommand;
import io.github.cndrbrbr.vapvp.game.GameListener;
import io.github.cndrbrbr.vapvp.game.RoundManager;
import io.github.cndrbrbr.vapvp.lobby.LobbyRoom;
import io.github.cndrbrbr.vapvp.lobby.LobbyService;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** Einstieg: Konfiguration laden, Dienste verdrahten, Tick starten. */
public final class VaPvPPlugin extends JavaPlugin {

    private VaPvPConfig cfg;
    private LobbyService lobby;
    private RoundManager rounds;
    private LobbyRoom room;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cfg = VaPvPConfig.load(getConfig());
        lobby = new LobbyService(this);
        rounds = new RoundManager(this, lobby);
        rounds.initWorlds(); // frische Spielwelt (benutzte nach Neustart ersetzen)
        room = new LobbyRoom(this, lobby, rounds::boardLines);
        getServer().getPluginManager().registerEvents(room, this);
        room.buildIfMissing();
        getServer().getScheduler().runTaskTimer(this, room::update, 40L, 20L);

        getServer().getPluginManager().registerEvents(new GameListener(this, rounds, lobby), this);
        VpCommand cmd = new VpCommand(this, rounds, lobby);
        getCommand("vapvp").setExecutor(cmd);
        getCommand("vapvp").setTabCompleter(cmd);

        for (Player p : Bukkit.getOnlinePlayers()) rounds.handleJoin(p); // /reload
        rounds.start();
        getLogger().info("VaPvP " + getDescription().getVersion() + " aktiv – Automodus, Dauern " + cfg.durations()
                + " min, Spieler " + cfg.autoStart().minPlayers() + "–" + cfg.autoStart().maxPlayers() + ".");
    }

    @Override
    public void onDisable() {
        if (room != null) room.remove();
        if (rounds != null) rounds.shutdown();
    }

    public LobbyRoom room() {
        return room;
    }

    public VaPvPConfig cfg() {
        return cfg;
    }

    /** Konfiguration neu laden; gilt für die nächste Runde. */
    public void reloadAll() {
        reloadConfig();
        cfg = VaPvPConfig.load(getConfig());
        if (rounds.round() == null) lobby.reloadVotes();
    }
}
