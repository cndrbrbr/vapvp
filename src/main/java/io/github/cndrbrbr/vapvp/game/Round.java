package io.github.cndrbrbr.vapvp.game;

import io.github.cndrbrbr.vapvp.round.Schedule;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Zustand einer laufenden Runde (nur im Speicher; Persistenz folgt mit 0.3). */
public final class Round {

    private final Schedule schedule;
    private final Map<Integer, GameTeam> teams = new LinkedHashMap<>();
    private final Map<UUID, Participant> participants = new ConcurrentHashMap<>();
    /** Spielzeit in s; negativ = Startpodeste (Bewegung gesperrt). */
    private int elapsed;
    private UUID lastEliminated;

    public Round(Schedule schedule, List<GameTeam> teamList, Map<UUID, String> names, int freezeSeconds) {
        this.schedule = schedule;
        for (GameTeam t : teamList) {
            teams.put(t.id(), t);
            for (UUID u : t.members()) participants.put(u, new Participant(u, names.get(u), t.id()));
        }
        this.elapsed = -freezeSeconds;
    }

    public Schedule schedule() { return schedule; }
    public Collection<GameTeam> teams() { return teams.values(); }
    public GameTeam team(int id) { return teams.get(id); }
    public Participant participant(UUID u) { return participants.get(u); }
    public Collection<Participant> participants() { return participants.values(); }
    public int elapsed() { return elapsed; }
    public boolean frozen() { return elapsed < 0; }
    public UUID lastEliminated() { return lastEliminated; }

    void tick() {
        elapsed++;
    }

    public boolean isAlive(UUID u) {
        Participant p = participants.get(u);
        return p != null && p.alive();
    }

    public GameTeam teamOf(UUID u) {
        Participant p = participants.get(u);
        return p == null ? null : teams.get(p.teamId());
    }

    void eliminate(UUID u) {
        Participant p = participants.get(u);
        if (p == null || !p.alive()) return;
        p.eliminate(Math.max(0, elapsed));
        lastEliminated = u;
    }

    public List<GameTeam> aliveTeams() {
        return teams.values().stream()
                .filter(t -> t.members().stream().anyMatch(this::isAlive))
                .toList();
    }

    public int teamKills(GameTeam t) {
        return t.members().stream().map(participants::get).mapToInt(Participant::kills).sum();
    }

    public long alivePlayers() {
        return participants.values().stream().filter(Participant::alive).count();
    }
}
