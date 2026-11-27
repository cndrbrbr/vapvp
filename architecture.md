# VaPvP – Architektur

> Entwurf v0.2 – Stand 2026-11-27. Kurzfassung nach arc42; bei Bedarf später in `architektur/`
> aufteilen (wie bei BlockWatch/Correctness).

## 1. Randbedingungen

- Spigot-Plugin für Minecraft **26.3**, Java **25**, Build mit Maven
- Ein Server = ein VaPvP-Spiel. Keine Proxy-/Mehrserver-Logik.
- **Betrieb ohne Admin**: Jeder Ablauf muss ohne Befehl zu Ende laufen, auch nach einem Neustart.
- **SQLite** über `org.xerial:sqlite-jdbc`, geladen per `libraries:` in der `plugin.yml`
  (kein Shading nötig).
- Keine Pflicht-Abhängigkeit zu anderen Plugins.
- Meldungen auf Deutsch (`messages_de.yml`), Code und Bezeichner auf Englisch.

## 2. Kontext

```
              ┌────────────┐  Join, Votes,  ┌───────────────────────────┐
  Spieler ───►│ Minecraft- ├───────────────►│        VaPvP-Plugin       │──► status.json (Web, opt.)
 Zuschauer    │  Client    │◄───────────────┤    (im Spigot-Server)     │──► Discord-Webhook (opt.)
              └────────────┘  Bossbar,      └──────┬──────────────┬─────┘
                              Titel, Chat          │              │
                                                   ▼              ▼
                                         vapvp.db (SQLite)   Welten: vapvp_lobby,
                                                             vapvp_game_<n>, _nether
```

## 3. Lösungsstrategie

- **Zustandsmaschine** (`RoundStateMachine`) mit den Phasen
  `LOBBY → COUNTDOWN → PEACE → RUNNING → FINALE → SUDDEN_DEATH → ENDED → RESET → LOBBY`.
  Alle Dienste fragen die Phase ab, statt eigene Flags zu führen.
- **Zeitplan als Daten:** Beim Start wird aus der gewählten Dauer *T*, der Teamanzahl und der
  Konfiguration ein unveränderliches `Schedule`-Objekt berechnet (Zeitpunkte relativ zum Start).
  Ein zentraler **1-s-Tick** vergleicht die Spielzeit mit dem Zeitplan und löst fällige Ereignisse
  aus. Dadurch ist die Skalierung an **einer** Stelle und reine, testbare Logik.
- **Spielzeit statt Uhrzeit:** Die Runde zählt `elapsedSeconds`, nicht die Wanduhr. Nach einem
  Absturz wird sie dort fortgesetzt – Pausen verfälschen den Zeitplan nicht.
- **Dienste über eigene Bukkit-Events** gekoppelt (`PlayerEliminatedEvent`, `PhaseChangeEvent`,
  `RevealEvent`, `StrikeEvent`, `RoundEndEvent`). Statistik, Ansagen und Export hängen nur an Events.
- **Persistenz:** Spiellogik arbeitet im Speicher; Änderungen gehen über eine
  Schreib-Warteschlange asynchron in SQLite. Laufzustand (Phase, Spielzeit, Lebende, Grenze)
  wird zusätzlich alle 10 s als Snapshot gesichert.

## 4. Bausteinsicht

```
io.github.cndrbrbr.vapvp
├── VaPvPPlugin              Einstieg, Verdrahtung, Lebenszyklus, Wiederaufnahme
├── round
│   ├── RoundStateMachine    Phasen + Übergänge, Sieg-/Unentschieden-Ermittlung
│   ├── Schedule             berechneter Zeitplan (rein, ohne Bukkit) ← ScheduleFactory
│   ├── RoundTicker          1-s-Tick, löst fällige Zeitplan-Ereignisse aus
│   └── RoundContext         laufende Runde: Dauer, Spielzeit, Teams, Welt, Grenze
├── lobby
│   ├── LobbyService         Lobby-Welt, Hotbar-Items, Scoreboard, Mindestspielerzahl
│   ├── VoteService          Abstimmung Dauer, „bereit“
│   ├── TeamFormation        Einladungen, Zulosen, Einzelspieler-Bonus
│   └── AutoStarter          Countdown-Logik (3 min / 30 s / Abbruch)
├── world
│   ├── WorldManager         Spielwelt erzeugen (zufälliger Seed), Spawnsuche, löschen
│   ├── ChunkPregenerator    n Chunks pro Tick innerhalb der Startgrenze
│   ├── BorderService        Grenze Overworld/Nether nach Zeitplan
│   ├── SpawnProtection      Startpodeste, Schutzzone
│   └── DimensionGuard       End sperren
├── combat
│   ├── CombatService        Kampfmarkierung, Abklingzeiten, Friendly Fire
│   ├── PlaceholderService   Platzhalter-Körper bei Logout, Offline-Frist
│   └── KillRewardService    Kopf, Goldener Apfel, Kompass-Ladung
├── reveal
│   ├── RevealService        Intervall-Ortung, Inaktivität, Leuchten
│   └── TrackerCompass       Kompass-Ladungen, Dauer-Ortung im Finale
├── spectator
│   └── SpectatorService     Zuschauermodus, /vp spec, getrennter Chat
├── rules
│   ├── StrikeService        automatische Strikes und Strafen
│   ├── ItemRuleService      Verbote, Verzauberungs-/Mengenlimits (items.yml)
│   ├── KitService           Startausrüstung je Dauer (kits.yml)
│   └── ChestLockService     Team-Sperre, Aufbrechen
├── stats
│   ├── StatsCollector       Kills, Schaden, Bogenschuss, Überlebenszeit
│   └── Leaderboard          /vp top, /vp stats
├── storage
│   ├── Database             Verbindung, Migrationen (schema_version)
│   ├── WriteQueue           Einzel-Thread-Executor für alle Schreibzugriffe
│   └── Repositories         RoundRepo, ParticipantRepo, EventRepo, StatsRepo
├── announce
│   ├── Announcer            Chat/Titel/Bossbar/Sounds
│   └── StatusExporter       status.json (opt.), DiscordWebhook (opt.)
└── command
    └── VpCommand            /vp mit Unterbefehlen + Tab-Completion
```

## 5. Zeitskalierung

`ScheduleFactory.create(durationSec T, teamCount, config)` liefert:

| Feld | Formel (Standard) |
|---|---|
| `peaceEnd` | 0,10 · T |
| `borderShrinkStart` | 0,20 · T |
| `borderFinalAt` | 0,90 · T, Endgröße 50 |
| `borderStartSize` | clamp(√teams · base(T), 200, 1500); base: 30 min 150, 1 h 225, 2 h 300, 3 h 350 (Zwischenwerte linear) |
| `reveals` | 0,25 · T, dann alle 0,15 · T bis Finale |
| `inactivityThreshold` | 0,15 · T |
| `finaleAt` | max(peaceEnd, min(0,75 · T, Zeitpunkt „≤ 3 Teams“)) – letzteres dynamisch |
| `suddenDeathAt` | T; Grenze in 180 s auf 10 |
| `offlineLimit` | 0,10 · T |
| `chestBreakSeconds` | 20 |

Alle Faktoren stehen in `config.yml` unter `auto.scaling`. Die Dauer-Optionen sind eine Liste
(`auto.durations: [30, 60, 120, 180]`), d. h. weitere Dauern brauchen keinen Code. Unit-Tests prüfen
die Tabelle aus rules.md 6.3 für alle vier Dauern. Spielerzahl: `auto.min-players: 2`, `auto.max-players: 30`.

## 6. Datenmodell (SQLite)

```sql
CREATE TABLE schema_version (version INTEGER NOT NULL);

CREATE TABLE player (
  uuid TEXT PRIMARY KEY, name TEXT NOT NULL, first_seen INTEGER, last_seen INTEGER
);

CREATE TABLE round (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  mode TEXT NOT NULL,              -- AUTO | CLASSIC
  duration_sec INTEGER,            -- T
  seed INTEGER, world TEXT,
  started_at INTEGER, ended_at INTEGER,
  status TEXT NOT NULL,            -- RUNNING | FINISHED | ABORTED
  winner_team_id INTEGER,
  win_reason TEXT                  -- LAST_TEAM | TIEBREAK_ALIVE | TIEBREAK_KILLS | ...
);

CREATE TABLE team (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  round_id INTEGER NOT NULL REFERENCES round(id),
  name TEXT, color TEXT, placement INTEGER
);

CREATE TABLE participant (
  round_id INTEGER NOT NULL REFERENCES round(id),
  uuid TEXT NOT NULL REFERENCES player(uuid),
  team_id INTEGER NOT NULL REFERENCES team(id),
  alive INTEGER NOT NULL DEFAULT 1,
  eliminated_at INTEGER,           -- Spielzeit in s
  elimination_cause TEXT,          -- KILLED | BORDER | OFFLINE | STRIKES | ...
  strikes INTEGER NOT NULL DEFAULT 0,
  kills INTEGER NOT NULL DEFAULT 0,
  damage_dealt REAL DEFAULT 0, damage_taken REAL DEFAULT 0,
  longest_shot REAL DEFAULT 0,
  PRIMARY KEY (round_id, uuid)
);

CREATE TABLE kill (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  round_id INTEGER NOT NULL, game_time INTEGER NOT NULL,
  killer_uuid TEXT, victim_uuid TEXT NOT NULL,
  weapon TEXT, distance REAL, placeholder INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE strike (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  round_id INTEGER NOT NULL, uuid TEXT NOT NULL,
  game_time INTEGER NOT NULL, reason TEXT NOT NULL, issued_by TEXT  -- NULL = automatisch
);

CREATE TABLE event (                -- vollständiges Protokoll jeder Runde
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  round_id INTEGER, game_time INTEGER, wall_time INTEGER,
  type TEXT NOT NULL, data TEXT      -- JSON
);

CREATE TABLE round_snapshot (       -- für die Wiederaufnahme nach Absturz
  round_id INTEGER PRIMARY KEY, phase TEXT, elapsed_sec INTEGER,
  schedule TEXT, border_size REAL, saved_at INTEGER, data TEXT
);

CREATE INDEX idx_kill_round ON kill(round_id);
CREATE INDEX idx_event_round ON event(round_id, game_time);
```

- WAL-Modus, ein einziger Schreib-Thread (`WriteQueue`), Lesezugriffe für Ranglisten asynchron
  mit Ergebnis zurück in den Haupt-Thread.
- Ranglisten (`/vp top`) sind Views/Abfragen über `participant` und `round`.

## 7. Laufzeitsicht

### Lobby → Start
1. Join → Lobby-Welt, Hotbar-Items, Spieler in `player` anlegen/aktualisieren.
2. `AutoStarter` prüft jede Sekunde: ≥ min Spieler **und** Spielwelt fertig vorgeneriert →
   Countdown. Voll/alle bereit → auf 30 s verkürzen. < min → Abbruch.
3. Countdown 0: Dauer aus `VoteService`, Teams aus `TeamFormation`, `ScheduleFactory.create`,
   Zeile in `round`, Teleport auf Podeste, Kits verteilen, Phase `PEACE`.

### Tick (1 ×/s, Phasen PEACE … SUDDEN_DEATH)
`elapsed++` → fällige Zeitplan-Ereignisse (Friedensende, Grenzschritt, Ortung, Finale, Sudden
Death) → Kampfmarkierungen ablaufen → Offline-Fristen prüfen → Bossbar → alle 10 s Snapshot.

### Tod / Ausscheiden
`PlayerDeathEvent` oder Platzhalter-Tod oder Offline-Frist → `participant.alive=0`,
Kill-Belohnung, Ansage, Spieler → Zuschauer → `RoundStateMachine.check()`:
1 Team übrig → `ENDED`; ≤ 3 Teams → `FINALE` (falls noch nicht).

### Logout während der Runde
Platzhalter (Mob ohne KI, Name + Rüstung des Spielers, Inventar gespeichert, Chunk per Ticket
geladen) → Rückkehr: Platzhalter entfernen, Spieler an dessen Position mit dessen Leben setzen.
Kampf-Logout zusätzlich Strike. Offline-Frist abgelaufen → Ausscheiden, Inventar fällt.

### Rundenende → Reset
`ENDED`: Siegerehrung 30 s, Ergebnis + Platzierungen schreiben → alle in die Lobby →
`RESET`: Spielwelten entladen, Ordner asynchron löschen, neue Welt mit zufälligem Seed erzeugen,
Spawnsuche (fester Boden, kein Ozean-Biom, sonst neuer Seed, max. 10 Versuche),
Pregeneration starten → `LOBBY`.

### Server-Neustart
Beim Aktivieren: gibt es eine Runde mit `status=RUNNING`?
- **Ja:** Snapshot laden, Phase `RESUMING`: Grenze und Platzhalter wiederherstellen,
  5 min auf Rückkehrer warten. ≥ 50 % der Lebenden zurück → 60 s Schutz-Countdown, weiter bei
  `elapsed_sec`. Sonst Runde `ABORTED`, Reset.
- **Nein:** Ist eine fertige Spielwelt da? Sonst erzeugen. → `LOBBY`.

Beim **regulären** Herunterfahren werden keine Platzhalter erzeugt und keine Strikes vergeben.

## 8. Verteilungssicht

- Neuer Slot **mc6** im minecraftHostingServer auf **nc3** (2.56.99.112), Port 25570,
  Spigot 26.3, Speicher ca. 4–5 GB. Plugin-JAR unter `plugins/`.
- `server.properties`: `level-name=vapvp_lobby`; Spielwelten erzeugt das Plugin selbst.
  End in `bukkit.yml` deaktiviert (`allow-end: false`).
- Dateien: `plugins/VaPvP/config.yml`, `items.yml`, `kits.yml`, `messages_de.yml`, `vapvp.db`.
- Backup: `vapvp.db` täglich mitsichern (Online-Backup per `VACUUM INTO`).

## 9. Querschnittliche Konzepte

- **Threading:** Spiellogik nur im Haupt-Thread; SQLite, Dateilöschung, HTTP asynchron.
  Welterzeugung muss im Haupt-Thread laufen → nur in der Lobbyphase, Pregeneration in kleinen
  Portionen pro Tick.
- **Testbarkeit:** `Schedule`, Tiebreak, Strike-Stufen, Team-Zulosung und Grenzberechnung sind
  Bukkit-frei und per JUnit getestet. `Clock`/Zeitfaktor erlaubt den Testmodus (z. B. 30-min-Runde
  in 3 min).
- **Konfiguration:** Alle Zahlen in `config.yml`; `/vp reload` wirkt auf die **nächste** Runde,
  der Zeitplan einer laufenden Runde bleibt unverändert.
- **Nachvollziehbarkeit:** Jede Zustandsänderung ist eine Zeile in `event`.

## 10. Entscheidungen

| # | Entscheidung | Begründung |
|---|---|---|
| E1 | SQLite statt YAML | Statistik über viele Runden, Abfragen für Ranglisten, atomare Schreibvorgänge |
| E2 | Zeitplan als vorab berechnetes Objekt aus *T* | Skalierung an einer Stelle, testbar, Absturz-sicher |
| E3 | Spielzeit (`elapsed`) statt Wanduhr | Pausen/Neustarts verschieben den Zeitplan nicht |
| E4 | Platzhalter als Mob statt NPC-Bibliothek | keine Abhängigkeit (Citizens o. ä.) |
| E5 | Neue Welt pro Runde statt Zurücksetzen | sauber, kein Rückbau nötig, Abwechslung |
| E6 | Eigene Events zwischen den Diensten | lose Kopplung |
| E7 | Nur Automodus, Klassik zurückgestellt | Automodus ist das gewünschte Hauptspiel |

## 11. Risiken / technische Schulden

- Welterzeugung und Pregeneration bremsen den Server; Lobbyzeit muss ausreichen
  (Start wartet, bis die Welt fertig ist).
- Platzhalter-Mob muss vor Despawn, Chunk-Entladen und Plugin-Reload geschützt werden.
- Neue Items/Verzauberungen in späteren Minecraft-Versionen müssen in `items.yml` nachgezogen werden.
- `libraries:`-Download von sqlite-jdbc braucht beim ersten Start Zugriff auf Maven Central.
