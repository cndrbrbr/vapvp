package io.github.cndrbrbr.vapvp.lobby;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Abstimmung über die Spieldauer. Mehrheit gewinnt, Gleichstand → kürzere Dauer. */
public final class VoteTally {

    private final List<Integer> options;
    private final int defaultMinutes;
    private final Map<UUID, Integer> votes = new HashMap<>();

    public VoteTally(List<Integer> options, int defaultMinutes) {
        if (options.isEmpty()) throw new IllegalArgumentException("keine Dauer-Optionen");
        this.options = options.stream().sorted().toList();
        this.defaultMinutes = defaultMinutes;
    }

    public List<Integer> options() {
        return options;
    }

    public boolean vote(UUID player, int minutes) {
        if (!options.contains(minutes)) return false;
        votes.put(player, minutes);
        return true;
    }

    public void remove(UUID player) {
        votes.remove(player);
    }

    public Integer voteOf(UUID player) {
        return votes.get(player);
    }

    public void clear() {
        votes.clear();
    }

    /** Stimmen je Option in aufsteigender Reihenfolge. */
    public Map<Integer, Integer> counts() {
        Map<Integer, Integer> c = new LinkedHashMap<>();
        for (int o : options) c.put(o, 0);
        for (int v : votes.values()) c.merge(v, 1, Integer::sum);
        return c;
    }

    public int result() {
        if (votes.isEmpty()) {
            return options.contains(defaultMinutes) ? defaultMinutes : options.getFirst();
        }
        int best = -1;
        int bestCount = -1;
        for (var e : counts().entrySet()) { // aufsteigend → bei Gleichstand bleibt die kürzere
            if (e.getValue() > bestCount) {
                best = e.getKey();
                bestCount = e.getValue();
            }
        }
        return best;
    }
}
