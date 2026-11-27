package io.github.cndrbrbr.vapvp.round;

import java.util.ArrayList;
import java.util.List;

/**
 * Zeitplan einer Runde, berechnet aus Dauer T und Teamanzahl. Alle Zeiten in Sekunden
 * Spielzeit seit Rundenstart. Unveränderlich und Bukkit-frei.
 */
public record Schedule(
        int durationMinutes,
        int teamCount,
        int peaceEnd,
        int borderShrinkStart,
        int borderFinalAt,
        int borderStartSize,
        int borderFinalSize,
        List<Integer> reveals,
        int inactivityThreshold,
        int finaleAt,
        int finaleTeams,
        int suddenDeathAt,
        int offlineLimit) {

    public Schedule {
        reveals = List.copyOf(reveals);
    }

    public static Schedule of(int durationMinutes, int teamCount, Scaling s) {
        if (durationMinutes <= 0) throw new IllegalArgumentException("Dauer muss > 0 sein");
        if (teamCount < 1) throw new IllegalArgumentException("mindestens 1 Team");
        int t = durationMinutes * 60;
        int peaceEnd = sec(t, s.peace());
        int finaleAt = Math.max(peaceEnd, sec(t, s.finale()));

        List<Integer> reveals = new ArrayList<>();
        for (double f = s.firstReveal(); f < s.finale() - 1e-9; f += s.revealInterval()) {
            int at = sec(t, f);
            if (at >= peaceEnd) reveals.add(at);
        }

        double side = Math.sqrt(teamCount) * s.baseFor(durationMinutes);
        int start = (int) Math.round(Math.max(s.borderMin(), Math.min(s.borderMax(), side)));

        return new Schedule(durationMinutes, teamCount, peaceEnd,
                sec(t, s.borderShrinkStart()), sec(t, s.borderFinalAt()),
                start, s.borderFinalSize(), reveals, sec(t, s.inactivity()),
                finaleAt, s.finaleTeams(), t, sec(t, s.offlineLimit()));
    }

    private static int sec(int total, double fraction) {
        return (int) Math.round(total * fraction);
    }

    public int durationSeconds() {
        return durationMinutes * 60;
    }
}
