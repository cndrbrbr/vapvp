package io.github.cndrbrbr.vapvp.round;

import java.util.Map;
import java.util.TreeMap;

/** Skalierungsfaktoren aus der config.yml (auto.scaling). Bukkit-frei. */
public record Scaling(
        double peace,
        double borderShrinkStart,
        double borderFinalAt,
        int borderFinalSize,
        double firstReveal,
        double revealInterval,
        double inactivity,
        double finale,
        int finaleTeams,
        double offlineLimit,
        int borderMin,
        int borderMax,
        TreeMap<Integer, Integer> borderBase) {

    public Scaling {
        if (borderBase == null || borderBase.isEmpty()) {
            throw new IllegalArgumentException("border-base darf nicht leer sein");
        }
        borderBase = new TreeMap<>(borderBase);
    }

    /** Standardwerte wie in rules.md 6.3. */
    public static Scaling defaults() {
        return new Scaling(0.10, 0.20, 0.90, 50, 0.25, 0.15, 0.15, 0.75, 3, 0.10, 200, 1500,
                new TreeMap<>(Map.of(30, 150, 60, 225, 120, 300, 180, 350)));
    }

    /** Seitenlänge pro Team für eine Dauer in Minuten, linear interpoliert, außen geklemmt. */
    public double baseFor(int minutes) {
        var floor = borderBase.floorEntry(minutes);
        var ceil = borderBase.ceilingEntry(minutes);
        if (floor == null) return ceil.getValue();
        if (ceil == null) return floor.getValue();
        if (floor.getKey().equals(ceil.getKey())) return floor.getValue();
        double t = (minutes - floor.getKey()) / (double) (ceil.getKey() - floor.getKey());
        return floor.getValue() + t * (ceil.getValue() - floor.getValue());
    }
}
