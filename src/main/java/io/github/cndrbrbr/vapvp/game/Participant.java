package io.github.cndrbrbr.vapvp.game;

import java.util.UUID;

/** Teilnehmer einer Runde. */
public final class Participant {

    private final UUID uuid;
    private final String name;
    private final int teamId;
    private volatile boolean alive = true;
    private int kills;
    private int eliminatedAt = -1;

    public Participant(UUID uuid, String name, int teamId) {
        this.uuid = uuid;
        this.name = name;
        this.teamId = teamId;
    }

    public UUID uuid() { return uuid; }
    public String name() { return name; }
    public int teamId() { return teamId; }
    public boolean alive() { return alive; }
    public int kills() { return kills; }
    public int eliminatedAt() { return eliminatedAt; }

    void eliminate(int gameTime) {
        alive = false;
        eliminatedAt = gameTime;
    }

    void addKill() {
        kills++;
    }
}
