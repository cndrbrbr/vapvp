package io.github.cndrbrbr.vapvp;

import io.github.cndrbrbr.vapvp.lobby.AutoStartPolicy;
import io.github.cndrbrbr.vapvp.round.Scaling;
import java.util.List;
import java.util.TreeMap;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

/** Gelesene config.yml. */
public record VaPvPConfig(
        String lobbyWorld,
        String gameWorld,
        List<Integer> durations,
        int defaultDuration,
        AutoStartPolicy autoStart,
        int startFreeze,
        int endCelebration,
        int soloBonusHearts,
        Scaling scaling) {

    public static VaPvPConfig load(FileConfiguration c) {
        Scaling d = Scaling.defaults();
        ConfigurationSection s = c.getConfigurationSection("auto.scaling");
        TreeMap<Integer, Integer> base = new TreeMap<>();
        ConfigurationSection bs = s == null ? null : s.getConfigurationSection("border-base");
        if (bs != null) {
            for (String k : bs.getKeys(false)) {
                try {
                    base.put(Integer.parseInt(k.trim()), bs.getInt(k));
                } catch (NumberFormatException ignored) {
                    // ungültiger Schlüssel
                }
            }
        }
        if (base.isEmpty()) base = d.borderBase();
        Scaling scaling = s == null ? d : new Scaling(
                s.getDouble("peace", d.peace()),
                s.getDouble("border-shrink-start", d.borderShrinkStart()),
                s.getDouble("border-final-at", d.borderFinalAt()),
                s.getInt("border-final-size", d.borderFinalSize()),
                s.getDouble("first-reveal", d.firstReveal()),
                s.getDouble("reveal-interval", d.revealInterval()),
                s.getDouble("inactivity", d.inactivity()),
                s.getDouble("finale", d.finale()),
                s.getInt("finale-teams", d.finaleTeams()),
                s.getDouble("offline-limit", d.offlineLimit()),
                s.getInt("border-min", d.borderMin()),
                s.getInt("border-max", d.borderMax()),
                base);

        List<Integer> durations = c.getIntegerList("auto.durations").stream()
                .filter(m -> m > 0).distinct().sorted().toList();
        if (durations.isEmpty()) durations = List.of(30, 60, 120, 180);

        return new VaPvPConfig(
                c.getString("lobby-world", ""),
                c.getString("game-world", "vapvp_game"),
                durations,
                c.getInt("auto.default-duration", 60),
                new AutoStartPolicy(
                        Math.max(2, c.getInt("auto.min-players", 2)),
                        Math.max(2, c.getInt("auto.max-players", 30)),
                        Math.max(5, c.getInt("auto.countdown-long", 180)),
                        Math.max(5, c.getInt("auto.countdown-short", 30))),
                Math.max(0, c.getInt("auto.start-freeze", 10)),
                Math.max(5, c.getInt("auto.end-celebration", 30)),
                Math.max(0, c.getInt("auto.solo-bonus-hearts", 4)),
                scaling);
    }
}
