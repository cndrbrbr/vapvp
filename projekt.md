# VaPvP – Projekt

> Entwurf v0.1 – Stand 2026-11-27

## Idee

VaPvP ist ein Spigot-Plugin, das ein Varo-Event auf einem Minecraft-Server automatisch durchführt.
Varo lebt vom Grundsatz „ein Leben, begrenzte Spielzeit, letztes Team gewinnt“. In klassischen
Runden verstecken sich viele Teams wochenlang in Bunkern – Kämpfe sind selten. VaPvP dreht das
um: Ortung, Kill-Belohnungen und eine schnell schrumpfende Grenze sorgen dafür, dass **gekämpft
wird**.

## Ziele

1. Ein Varo-Event läuft **ohne ständige Spielleitung**: Folgen, Grenze, Ortung und Strafen
   erledigt das Plugin.
2. **PvP statt Bunkern**: Jedes Team hat mindestens alle 3 Spieltage einen Grund, sich zu bewegen.
3. **Fair und nachvollziehbar**: Jede automatische Entscheidung (Strike, Ortung, Tod) wird
   protokolliert und ist für alle sichtbar.
4. **Robust**: Neustarts, Abstürze und Verbindungsabbrüche verfälschen das Spiel nicht.
5. Eine Runde dauert mit 8–12 Teams ca. **2–3 Wochen**.

## Nicht-Ziele

- Kein Minispiel-Netzwerk, kein Matchmaking, keine Lobby-Verwaltung über mehrere Server.
- Keine Anti-Cheat-Lösung (wird separat eingesetzt).
- Keine Aufzeichnung/Videofunktion.

## Zielumgebung

- Minecraft **26.3**, Spigot-API, Java 25 (wie BlockWatch und Correctness)
- Eigener Server/Container für die Varo-Welt (z. B. eigener mc-Slot auf meckminecraft)
- Discord-Webhook für die Bekanntmachungen

## Beteiligte

| Rolle | Aufgabe |
|---|---|
| Spielleitung | Teams anlegen, Start auslösen, manuelle Strikes, Notfälle |
| Spieler | spielen ihre Folgen |
| Zuschauer | Discord, Statusseite, BlueMap |

## Meilensteine

| Version | Inhalt | Features |
|---|---|---|
| **0.1** | Grundgerüst: Phasen, Teams, Start mit Podesten, ein Leben, Sieg | F1.1–F1.5, F2.1–F2.3, F11.1–F11.3 |
| **0.2** | Folgen und Kampf: Spielzeit, Kampfmarkierung, Platzhalter, Login-Schutz | F3, F4.1–F4.4 |
| **0.3** | Welt: Grenze, End-Sperre, Spawn-Schutz, Gegenstandsregeln | F7.1–F7.4, F8 |
| **0.4** | PvP-Schwerpunkt: Ortung, Kill-Belohnung, Finale | F4.6, F5 |
| **0.5** | Moderation & Öffentlichkeit: Strikes, Discord, Rangliste | F6.1–F6.3, F10.1–F10.2 |
| **0.6** | Truhen-Sperre, Testmodus | F9, F11.4 |
| **1.0** | Testrunde mit echten Spielern, Balancing, Doku | – |

## Risiken

| Risiko | Gegenmaßnahme |
|---|---|
| Serverabsturz während eines Kampfes tötet Spieler unfair | Platzhalter nur bei echtem Logout, nicht bei Shutdown; Notfall-`revive` |
| Lag/Disconnect wird als Kampf-Logout gewertet | Kurze Kulanz (5 s Reconnect) vor Platzhalter; Protokoll für die Spielleitung |
| Spieler finden Wege um die Gegenstandsregeln (neue Items in 26.x) | Regeln in `items.yml`, Verbot als Allowlist-Option |
| Zu viel Ortung macht das Spiel frustrierend | Alle Intervalle konfigurierbar, Balancing in der Testrunde |
| Zu wenig Spieler aktiv → Spiel stockt | Wochen-Mindestfolgen + Inaktivitäts-Ortung |

## Offene Fragen

1. Teamgröße fest 2 oder pro Runde wählbar?
2. Auf welchem Server/Slot läuft die erste Runde?
3. Sollen Ausgeschiedene zuschauen dürfen oder wird ihnen der Zugang ganz gesperrt?
4. Discord-Kanal für die Bekanntmachungen – vorhandener oder neuer?
5. Speicherung: YAML-Dateien reichen für ~30 Spieler – oder gleich SQLite für die Statistik?
6. Kill-Belohnung +5 min Folgenzeit: lädt das zum „Farmen“ schwacher Teams ein?

## Ablage

- `rules.md` – Spielregeln für die Spieler
- `features.md` – Anforderungen an das Plugin
- `architecture.md` – technischer Aufbau
