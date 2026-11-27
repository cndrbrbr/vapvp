package io.github.cndrbrbr.vapvp.round;

/** Werte eines Teams für die Unentschieden-Regel (rules.md 6.4). */
public record TeamStanding(int teamId, int alivePlayers, int kills, double health) {}
