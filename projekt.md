# VaPvP – Projekt

> Entwurf v0.2 – Stand 2026-11-27

## Idee

VaPvP ist ein Spigot-Plugin, das Varo-Runden auf einem Minecraft-Server durchführt.
Varo lebt vom Grundsatz „ein Leben, Teams zu zweit, letztes Team gewinnt“. Klassisch dauert eine
Runde Wochen, und viele Teams verstecken sich in Bunkern. VaPvP macht daraus ein **kompaktes,
kampfbetontes Spiel**: Im **Automodus** läuft eine Runde wahlweise **30 min, 1 h, 2 h oder 3 h** – alle
Phasen, die Grenze und die Ortung skalieren automatisch auf diese Dauer, und der Server betreibt
sich ohne Admin selbst: Lobby, Start, Spiel, Siegerehrung, neue Welt, nächste Runde.

## Ziele

1. **Vollautomatisch:** Eine Runde startet, läuft und endet ohne Spielleitung, danach beginnt die
   nächste. Auch ein Neustart des Servers wird selbständig behandelt.
2. **Skalierend:** Dieselben Regeln funktionieren für 30 min, 1 h, 2 h und 3 h und für 2–30 Spieler (2 Spieler = 1 gegen 1).
3. **PvP statt Bunkern:** Ortung, Kill-Belohnung und schrumpfende Grenze erzwingen Kämpfe.
4. **Fair und nachvollziehbar:** Jede automatische Entscheidung wird in SQLite gespeichert.
5. **Wiederspielwert:** Statistik und Ranglisten über alle Runden hinweg.

## Nicht-Ziele

- Kein Netzwerk mit mehreren Spielservern, kein Matchmaking über Server hinweg.
- Keine Anti-Cheat-Lösung (separat).
- Keine Aufzeichnung/Videofunktion.

## Zielumgebung

- Minecraft **26.3**, Spigot-API, Java 25 (wie BlockWatch und Correctness)
- Eigener Slot **mc6 auf nc3** (2.56.99.112, cndrbrbr.de), Port **25570**, ca. 4–5 GB RAM –
  nur für VaPvP (Lobby-Welt + wechselnde Spielwelt). Alle anderen Slots sind belegt (geprüft 2026-11-27).
- SQLite-Datei im Plugin-Ordner

## Beteiligte

| Rolle | Aufgabe |
|---|---|
| Spieler | bilden Teams, stimmen über die Dauer ab, spielen |
| Zuschauer | Ausgeschiedene und Nachzügler, schauen im Spiel zu |
| Betreiber | installiert das Plugin, passt bei Bedarf die Konfiguration an – greift ins Spiel nicht ein |

## Meilensteine

| Version | Inhalt | Features |
|---|---|---|
| **0.1** | Kernrunde: Phasen, Lobby, Teams, Abstimmung, Auto-Start, ein Leben, Sieg, Zuschauer | F1, F2, F7.1–F7.3 |
| **0.2** | Zeitskalierung: Zeitplan aus *T*, Grenze, Startausrüstung, Sudden Death | F3, F9.1–F9.3 |
| **0.3** | Rundenwechsel: Welt löschen/neu erzeugen, Absturz-Wiederaufnahme, SQLite | F4, F11.1 |
| **0.4** | Kampf und Ortung: Kampfmarkierung, Platzhalter, Kill-Belohnung, Ortung, Finale | F5, F6 |
| **0.5** | Regeln: Strikes, Gegenstandsregeln, Ranglisten | F8.1–F8.2, F9.4–F9.5, F11.2 |
| **0.6** | Truhen-Sperre, Testmodus, status.json | F10, F13.3, F11.4 |
| **1.0** | Testrunden mit echten Spielern (je Dauer mind. eine), Balancing, Doku | – |
| (zurückgestellt) | Klassik-Modus | F12 |

## Risiken

| Risiko | Gegenmaßnahme |
|---|---|
| Neue Welt erzeugen ruckelt den Server | Erzeugen in der Lobbyphase, Chunks schrittweise (n pro Tick) vorgenerieren; Start erst, wenn fertig |
| Zufälliger Seed liefert schlechten Spawn (Ozean, Berg) | Spawnsuche mit Biom-Prüfung, bis zu 10 Seeds probieren |
| 30-min-Runde zu kurz für Varo-Gefühl | Startausrüstung, kleine Welt, Balancing in Testrunden |
| Zu wenige Spieler → Server wartet ewig | Lobby-Anzeige „noch n Spieler fehlen“; Minimum konfigurierbar |
| Absturz während der Runde | Zustand laufend in SQLite; Wiederaufnahme-Regel (F4.5) |
| Platzhalter-Mechanik ausnutzbar/fehleranfällig | Platzhalter gegen Despawn/Chunk-Entladen schützen (Chunk-Ticket), Tests |
| Absprachen zwischen Teams (Teaming) ohne Admin nicht ahndbar | Ortung + Finale machen Teaming unattraktiv; Strikes bleiben automatisch |

## Entscheidungen (aus Rückfragen, 2026-11-27)

- Teamgröße **2** (fest).
- **Automodus** mit Dauer **30 min / 1 h / 2 h / 3 h**, vollautomatisch, ohne Admin.
- **2 bis 30 Spieler** pro Runde; bei genau 2 Spielern **1 gegen 1**.
- **Klassik-Modus zurückgestellt.**
- Ausgeschiedene dürfen **zuschauen**.
- Datenhaltung in **SQLite**.

- Betrieb auf **nc3 mc6** (neuer Slot, Port 25570).

## Offene Fragen

- keine

## Ablage

- `rules.md` – Spielregeln
- `features.md` – Anforderungen an das Plugin
- `architecture.md` – technischer Aufbau
