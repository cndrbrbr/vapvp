package io.github.cndrbrbr.vapvp.lobby;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Bildet die Teams beim Start: feste Paare aus der Lobby bleiben zusammen, alle anderen werden
 * zufällig zugelost, bei ungerader Zahl bleibt ein Einzelspieler. Spieler über maxPlayers werden
 * Zuschauer (Paare zählen dabei als Ganzes, Reihenfolge = Beitrittsreihenfolge).
 * Ergäbe das nur ein einziges Team (z. B. genau 2 Spieler), spielt jeder für sich (1 gegen 1).
 */
public final class TeamPairing {

    public record Result<T>(List<List<T>> teams, List<T> overflow) {}

    private TeamPairing() {}

    /**
     * @param players  Spieler in Beitrittsreihenfolge
     * @param pairs    feste Paare (beide müssen in players enthalten sein, sonst ignoriert)
     */
    public static <T> Result<T> pair(List<T> players, List<List<T>> pairs, int maxPlayers, Random random) {
        Set<T> present = new HashSet<>(players);
        List<List<T>> teams = new ArrayList<>();
        Set<T> used = new HashSet<>();
        List<T> overflow = new ArrayList<>();
        int count = 0;

        // Feste Paare in der Reihenfolge ihres ersten Mitglieds aufnehmen
        List<List<T>> validPairs = new ArrayList<>();
        for (List<T> p : pairs) {
            if (p.size() == 2 && present.containsAll(p) && !used.contains(p.get(0)) && !used.contains(p.get(1))
                    && !p.get(0).equals(p.get(1))) {
                validPairs.add(p);
                used.addAll(p);
            }
        }
        used.clear();
        validPairs.sort((a, b) -> Integer.compare(
                Math.min(players.indexOf(a.get(0)), players.indexOf(a.get(1))),
                Math.min(players.indexOf(b.get(0)), players.indexOf(b.get(1)))));

        Set<T> paired = new HashSet<>();
        validPairs.forEach(paired::addAll);

        // Platz vergeben in Beitrittsreihenfolge
        List<T> singles = new ArrayList<>();
        for (T p : players) {
            if (used.contains(p)) continue;
            if (paired.contains(p)) {
                List<T> pair = validPairs.stream().filter(x -> x.contains(p)).findFirst().orElseThrow();
                if (count + 2 <= maxPlayers) {
                    teams.add(List.copyOf(pair));
                    count += 2;
                } else {
                    overflow.addAll(pair);
                }
                used.addAll(pair);
            } else {
                if (count + 1 <= maxPlayers) {
                    singles.add(p);
                    count++;
                } else {
                    overflow.add(p);
                }
                used.add(p);
            }
        }

        Collections.shuffle(singles, random);
        for (int i = 0; i + 1 < singles.size(); i += 2) {
            teams.add(List.of(singles.get(i), singles.get(i + 1)));
        }
        if (singles.size() % 2 == 1) {
            teams.add(List.of(singles.getLast()));
        }
        if (teams.size() == 1 && teams.getFirst().size() > 1) {
            List<T> only = teams.removeFirst();
            only.forEach(p -> teams.add(List.of(p)));
        }
        return new Result<>(teams, overflow);
    }
}
