package io.github.cndrbrbr.vapvp.game;

/** Spielphasen (architecture.md 3). FINALE, SUDDEN_DEATH und RESET folgen ab 0.2/0.3. */
public enum Phase {
    LOBBY("Lobby"),
    COUNTDOWN("Countdown"),
    PEACE("Friedenszeit"),
    RUNNING("Kampf"),
    FINALE("Finale"),
    SUDDEN_DEATH("Sudden Death"),
    ENDED("Ende");

    private final String label;

    Phase(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public boolean inRound() {
        return this == PEACE || this == RUNNING || this == FINALE || this == SUDDEN_DEATH;
    }
}
