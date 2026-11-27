package io.github.cndrbrbr.vapvp.round;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** Unentschieden-Regel: mehr Lebende → mehr Kills → mehr Herzen → Los. */
public final class Tiebreak {

    public enum Reason { LAST_TEAM, ALIVE, KILLS, HEALTH, LOT }

    public record Result(int teamId, Reason reason) {}

    private static final Comparator<TeamStanding> ORDER = Comparator
            .comparingInt(TeamStanding::alivePlayers)
            .thenComparingInt(TeamStanding::kills)
            .thenComparingDouble(TeamStanding::health)
            .reversed();

    private Tiebreak() {}

    public static Result decide(List<TeamStanding> standings, Random random) {
        if (standings.isEmpty()) throw new IllegalArgumentException("keine Teams");
        if (standings.size() == 1) return new Result(standings.getFirst().teamId(), Reason.LAST_TEAM);

        List<TeamStanding> sorted = new ArrayList<>(standings);
        sorted.sort(ORDER);
        TeamStanding best = sorted.get(0);
        TeamStanding second = sorted.get(1);

        if (best.alivePlayers() != second.alivePlayers()) return new Result(best.teamId(), Reason.ALIVE);
        if (best.kills() != second.kills()) return new Result(best.teamId(), Reason.KILLS);
        if (Double.compare(best.health(), second.health()) != 0) return new Result(best.teamId(), Reason.HEALTH);

        List<TeamStanding> tied = new ArrayList<>();
        for (TeamStanding ts : sorted) {
            if (ORDER.compare(ts, best) == 0) tied.add(ts);
        }
        Collections.shuffle(tied, random);
        return new Result(tied.getFirst().teamId(), Reason.LOT);
    }
}
