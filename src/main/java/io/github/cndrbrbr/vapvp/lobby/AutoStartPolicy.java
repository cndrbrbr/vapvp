package io.github.cndrbrbr.vapvp.lobby;

/**
 * Entscheidet über den Lobby-Countdown (rules.md 6.1 Punkt 4). Bukkit-frei.
 * Rückgabe: neue Restzeit in Sekunden oder -1 = kein Countdown.
 */
public record AutoStartPolicy(int minPlayers, int maxPlayers, int longCountdown, int shortCountdown) {

    public static final int NONE = -1;

    public int next(int current, int players, int ready) {
        if (players < minPlayers) return NONE;
        int remaining = current == NONE ? longCountdown : current;
        boolean fast = players >= maxPlayers || ready >= players;
        if (fast) remaining = Math.min(remaining, shortCountdown);
        return remaining;
    }
}
