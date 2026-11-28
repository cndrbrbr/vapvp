# VaPvP

Spigot-Plugin (Minecraft 26.3) für **Varo** mit **PvP-Schwerpunkt**: Zweierteams, ein Leben,
schrumpfende Grenze – plus Ortung und Kill-Belohnungen, damit gekämpft statt gebunkert wird.

Im **Automodus** läuft der Server ohne Admin: Lobby, Abstimmung über die Dauer (30 min / 1 h / 2 h / 3 h, 2–30 Spieler),
Auto-Start, alle Phasen auf die Dauer skaliert, Siegerehrung, neue Welt, nächste Runde.
Statistik in SQLite.

Status: **0.1.2** – Kernrunde (Lobby, Teams, Abstimmung, Auto-Start, ein Leben, Sieg, Zuschauer).
Ziel-Server: nc3 mc6 (Port 25570).

## Stand 0.1

- Lobby (flache Hauptwelt) im Stil von BuildContest: offener Raum aus Grundgestein mit Leuchtsteinband,
  Abstimmungssteine je Spieldauer (Rechtsklick aufs Schild), schwebende Statustafel, leuchtende Siegertafel
  (letzte 10 Runden, `sieger.yml`). Wird beim ersten Start am Spawn gebaut, `/vp lobby` stellt ihn neu auf.
- Außerdem: Uhr = Spieldauer wählen, Farbstoff = bereit; Seitenleiste mit Stimmen und Countdown
- Teams: `/vp team <spieler>` (gegenseitig = Team), Rest wird zugelost, Einzelspieler +4 Herzen
- Auto-Start ab 2 Spielern (3 min), voll (30) oder alle bereit → 30 s; 2 Spieler = 1 gegen 1
- Jede Runde eine **neue Spielwelt mit Zufalls-Seed** (`vapvp_game_<zeit>`, Startpunkt an Land gesucht); die alte wird nach der Runde gelöscht, `/vp neuewelt` erzwingt eine neue (Admin)
- Grenze nach Teamanzahl und Dauer, Startpodeste mit 10 s Bewegungssperre
- Friedenszeit 10 % der Dauer, danach PvP; kein Friendly Fire
- Tod = raus → Zuschauer (`/vp spec <spieler>`, eigener Chat)
- Sieg: letztes Team, oder bei Zeitablauf Unentschieden-Regel (Lebende → Kills → Herzen → Los)
- Siegerehrung 30 s, danach zurück in die Lobby

Noch **nicht** in 0.1: schrumpfende Grenze, Ortung, Finale/Sudden Death, Startausrüstung (0.2/0.4),
SQLite/Wiederaufnahme nach Absturz (0.3), Platzhalter bei Logout (0.4).
Nether/End sind vorerst gesperrt.

## Bauen

```
docker run --rm -v $PWD:/src -v /root/.m2:/root/.m2 -w /src maven:3.9-eclipse-temurin-25 mvn -q -B package
```

## Dokumente


- [rules.md](rules.md) – Spielregeln
- [features.md](features.md) – Funktionsumfang
- [projekt.md](projekt.md) – Ziele, Meilensteine, offene Fragen
- [architecture.md](architecture.md) – technischer Aufbau
