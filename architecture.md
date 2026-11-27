# VaPvP – Architektur

> Entwurf v0.1 – Stand 2026-11-27. Kurzfassung nach arc42; bei Bedarf später in `architektur/`
> aufteilen (wie bei BlockWatch/Correctness).

## 1. Randbedingungen

- Spigot-Plugin für Minecraft **26.3**, Java **25**, Build mit Maven (Shade nur falls nötig)
- Ein Server = ein Spiel. Keine Proxy-/Mehrserver-Logik.
- Keine Abhängigkeit zu anderen Plugins; optionale Hooks (BlueMap, Correctness) per Soft-Depend.
- Alles auf Deutsch (Meldungen in `messages_de.yml`), Code und Bezeichner auf Englisch.

## 2. Kontext

```
             ┌────────────┐   Befehle    ┌──────────────────────────┐
 Spielleitung│  Admin     ├─────────────►│                          │
             └────────────┘              │        VaPvP-Plugin      │──► Discord-Webhook
             ┌────────────┐  Events      │   (im Spigot-Server)     │──► status.json (Web)
 Spieler ───►│ Minecraft- ├─────────────►│                          │──► BlueMap-Marker (opt.)
             │  Client    │◄─────────────┤                          │
             └────────────┘  Meldungen,  └────────────┬─────────────┘
                             Bossbar, Kick            │
                                                      ▼
                                              plugins/VaPvP/ (Zustand, Logs)
```

## 3. Lösungsstrategie

- **Zentrale Zustandsmaschine** (`GameState`) bestimmt, welche Regeln gerade gelten. Jeder Dienst
  fragt die Phase ab statt eigene Flags zu führen.
- **Dienste mit klarer Zuständigkeit**, verbunden über eigene Bukkit-Events
  (`PlayerEliminatedEvent`, `CombatTagEvent`, `RevealEvent`, `StrikeEvent`, …). Dadurch hängt z. B.
  der Discord-Dienst nur an Events, nicht an der Spiellogik.
- **Ein Tick-Scheduler** (1×/s) treibt Folgen-Zeit, Kampfmarkierung, Grenze und Ortung –
  keine Vielzahl einzelner Tasks.
- **Zeit kommt aus einer `Clock`-Schnittstelle**, damit Testmodus und Unit-Tests Tage vorspulen
  können.
- **Zustand wird nach jeder relevanten Änderung gespeichert** (asynchron, atomar per
  Temp-Datei + Rename), zusätzlich beim Shutdown.

## 4. Bausteinsicht

```
de.cndrbrbr.vapvp
├── VaPvPPlugin            Einstieg, Verdrahtung, Lebenszyklus
├── game
│   ├── GameState          Phasen + Übergänge, Sieg-Erkennung
│   ├── StartService       Podeste, Countdown, Friedenszeit
│   └── DayClock           Spieltage, Tageswechsel 06:00, Wochenauswertung
├── team
│   ├── TeamService        Teams, Mitglieder, lebend/tot, Scoreboard-Teams
│   └── TeamChatListener
├── session
│   ├── SessionService     Folgen-Kontingent, laufende Folge, Restzeit, Kick
│   └── LoginGuard         Login prüfen, Login-Schutz 15 s
├── combat
│   ├── CombatService      Kampfmarkierung, Gegnernähe
│   ├── CombatLogger       Platzhalter-Körper bei Kampf-Logout
│   └── KillRewardService  Kopf, Apfel, Kompass, Zeitbonus
├── reveal
│   ├── RevealService      Ortungstag, Inaktivität, Finale-Dauerortung
│   └── TrackerCompass     Kompass mit Ladungen
├── strike
│   └── StrikeService      Strikes, Strafen, Disqualifikation, Protokoll
├── world
│   ├── BorderService      Grenze Overworld/Nether, tägliches Schrumpfen
│   ├── SpawnProtection    Fallen/Lava/TNT-Verbot am Spawn
│   └── DimensionGuard     End sperren
├── items
│   └── ItemRuleService    Verbote, Verzauberungs-Limits, Mengenlimits (items.yml)
├── chest
│   └── ChestLockService   Team-Sperre, Aufbrechen, Trichter-/Explosionsschutz
├── announce
│   ├── Announcer          Chat/Titel/Sounds
│   ├── DiscordWebhook     asynchroner HTTP-Versand mit Warteschlange
│   └── StatusExporter     status.json
├── storage
│   ├── GameStore          Laden/Speichern des Gesamtzustands
│   └── EventLog           Append-only-Protokoll (events.log, JSON-Zeilen)
└── command
    └── VpCommand          /vp mit Unterbefehlen + Tab-Completion
```

### Datenmodell (vereinfacht)

```
Game      { phase, startedAt, day, border{size, target}, finaleSince }
Team      { id, name, color, members[uuid], eliminated }
PlayerRec { uuid, teamId, alive, strikes[{at, reason, by}], episodesLeft,
            episodesThisWeek, lastLogout{world,x,y,z}, lastFightDay, kills, stats{} }
ChestLock { world, x, y, z, teamId }
```

## 5. Laufzeitsicht (wichtige Abläufe)

### Login
1. `AsyncPlayerPreLoginEvent`: lebt der Spieler? Folge verfügbar? Sonst Kick mit Begründung.
2. `PlayerJoinEvent`: `SessionService.startEpisode()`, Login-Schutz 15 s, Actionbar-Timer.

### Folgenende
1. Tick stellt Restzeit 0 fest.
2. `CombatService.isTagged()` oder Gegner < 50 Blöcke → verlängern (max. 2 min).
3. Sonst Kick „Folge beendet“, `lastLogout` speichern.

### Kampf-Logout
1. `PlayerQuitEvent` während Markierung → 5 s Kulanz (Reconnect hebt auf).
2. Danach `CombatLogger` setzt Platzhalter (Mob ohne KI, Name des Spielers, Inventar als Drop).
3. Platzhalter stirbt → `PlayerEliminatedEvent`, Drop des Inventars. Überlebt er 30 s → entfernen,
   Strike vergeben.
4. Shutdown/Absturz zählt **nicht** als Kampf-Logout (`PluginDisableEvent` setzt Flag).

### Tod
1. `PlayerDeathEvent` → Spieler `alive=false`, Kill-Belohnung an Täter, Ansage, Discord.
2. `GameState.checkWinner()`; bei 3 Teams Übergang zu `FINALE`.
3. Spieler wird nach 10 s gekickt bzw. Zuschauer.

### Tageswechsel (06:00)
Grenze schrumpfen → Folgen-Kontingent auffüllen → Ortung prüfen (Ortungstag, Inaktivität) →
montags Wochenauswertung (Mindestfolgen) → speichern.

## 6. Verteilungssicht

- Ein Docker-Container mit Spigot 26.3 (wie die übrigen mc-Slots), Plugin-JAR unter `plugins/`.
- Konfiguration: `plugins/VaPvP/config.yml`, `items.yml`, `messages_de.yml`
- Zustand: `plugins/VaPvP/game.yml`, Protokoll: `plugins/VaPvP/events.log`
- `status.json` wird in ein per Volume freigegebenes Verzeichnis geschrieben, das der Webserver
  (Caddy) ausliefert.

## 7. Querschnittliche Konzepte

- **Threading:** Spiellogik nur im Haupt-Thread. Datei- und HTTP-Ausgabe asynchron.
- **Konfiguration:** Alle Zahlen aus den Regeln stehen in `config.yml`; `/vp reload` lädt sie
  neu, ohne laufenden Zustand zu verlieren.
- **Nachvollziehbarkeit:** Jede Zustandsänderung erzeugt eine Zeile in `events.log`
  (Zeit, Typ, Beteiligte, Grund). Daraus lassen sich Statistik und Streitfälle rekonstruieren.
- **Testbarkeit:** Dienste bekommen `Clock` und Konfiguration injiziert; Logik ohne Bukkit-Abhängigkeit
  (z. B. Folgenberechnung, Grenzverlauf, Strike-Stufen) wird mit JUnit getestet. Bukkit-nahe
  Teile mit MockBukkit, sofern für 26.3 verfügbar.

## 8. Entscheidungen

| # | Entscheidung | Begründung |
|---|---|---|
| E1 | YAML statt Datenbank für den Zustand | < 50 Spieler, einfach einsehbar und von Hand korrigierbar |
| E2 | Eigene Events zwischen den Diensten | lose Kopplung, Discord/Status/BlueMap hängen sich nur an |
| E3 | Platzhalter als Mob statt NPC-Bibliothek | keine Abhängigkeit (Citizens o. ä.), reicht für 30 s |
| E4 | Zentraler 1-s-Tick | einfacher, deterministisch, leicht pausierbar |
| E5 | Truhen-Sperre im Plugin statt LWC/Bolt | Team-Bezug und Aufbrech-Mechanik sind spielspezifisch |

## 9. Risiken / technische Schulden

- Platzhalter-Mob muss vor Despawn, Chunk-Entladen und Plugin-Reload geschützt werden.
- Neue Items/Verzauberungen in späteren Minecraft-Versionen müssen in `items.yml` nachgezogen werden.
- Discord-Webhook-Ratenlimit: Warteschlange mit Zusammenfassung bei vielen Ereignissen.
