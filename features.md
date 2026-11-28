# VaPvP – Features

> Entwurf v0.2 – Stand 2026-11-27. Was das Plugin können muss, damit die [Regeln](rules.md)
> technisch durchgesetzt werden. Priorität: **M** = Muss (MVP), **S** = Soll, **K** = Kann.
> Der **Automodus** ist der Hauptmodus und kommt zuerst; der Klassik-Modus ist **zurückgestellt**.

## F1 Spielablauf (beide Modi)

| ID | Feature | Prio |
|---|---|---|
| F1.1 | Spielphasen: `LOBBY → COUNTDOWN → FRIEDEN → LAUFEND → FINALE → SUDDEN_DEATH → ENDE → RESET` | M |
| F1.2 | Startpodeste im Kreis um den Spawn, Bewegung bis Start gesperrt | M |
| F1.3 | Countdown mit Titel, Sound und Bossbar | M |
| F1.4 | Sieg-Erkennung, Unentschieden-Regel (mehr Lebende → Kills → Herzen → Los) | M |
| F1.5 | Siegerehrung mit Feuerwerk und Statistik | M |

## F2 Automodus – Lobby (ohne Admin)

| ID | Feature | Prio |
|---|---|---|
| F2.1 | Lobby-Welt (kleine Plattform), Spieler landen beim Join dort im Abenteuermodus | M |
| F2.2 | Team-Einladung `/vp team <spieler>` (gegenseitig = Team), auflösen mit `/vp team verlassen` | M |
| F2.3 | Zufälliges Zulosen ohne Partner, Einzelspieler bei ungerader Zahl mit +4 Herzen; 2 Spieler → 1 gegen 1 ohne Bonus | M |
| F2.4 | Abstimmung über die Dauer per Hotbar-Item + Menü (30 min / 1 h / 2 h / 3 h), Anzeige im Scoreboard | M |
| F2.5 | „Bereit“-Knopf | S |
| F2.6 | Auto-Start: min. 2 Spieler → 3 min Countdown, voll/alle bereit → 30 s, Abbruch bei < 2 | M |
| F2.7 | Nachzügler nach dem Start → Zuschauer | M |
| F2.8 | Mindest-/Höchstspielerzahl (Standard 2 / 30, Überzählige → Zuschauer) und Dauer-Optionen konfigurierbar | M |

## F3 Automodus – Zeitskalierung

| ID | Feature | Prio |
|---|---|---|
| F3.1 | `Schedule` aus Dauer *T*: alle Ereignisse als Anteil von *T* (Tabelle in rules.md 6.3) | M |
| F3.2 | Startgröße der Grenze aus Teamanzahl und *T* | M |
| F3.3 | Startausrüstung je Dauer (Kits in `kits.yml`) | M |
| F3.4 | Bossbar: aktuelle Phase + Zeit bis zum nächsten Ereignis | M |
| F3.5 | Sudden Death: Grenze auf 10 × 10, Regeneration aus, alle leuchten | M |
| F3.6 | Tag/Nacht: in 30-min-Runden immer Tag (konfigurierbar) | S |

## F4 Automodus – Rundenwechsel

| ID | Feature | Prio |
|---|---|---|
| F4.1 | Nach Spielende alle in die Lobby, Ergebnis in SQLite | M |
| F4.2 | Alte Spielwelt (Overworld + Nether) entladen und löschen – **umgesetzt 0.1.2** | M |
| F4.3 | Neue Welt mit zufälligem Seed erzeugen, Spawn auf festem Land suchen (kein Ozean) – **umgesetzt 0.1.2** | M |
| F4.4 | Chunks innerhalb der Startgrenze schrittweise vorgenerieren, während die Lobby wartet | S |
| F4.5 | Absturz/Neustart während einer Runde: Runde fortsetzen, wenn ≥ 50 % der Lebenden innerhalb von 5 min zurück sind (60 s Schutz-Countdown), sonst Runde als „abgebrochen“ werten | M |

## F5 Kampf

| ID | Feature | Prio |
|---|---|---|
| F5.1 | Kampfmarkierung 30 s mit Bossbar-Restzeit | M |
| F5.2 | Platzhalter-Körper bei Logout (Automodus: immer, bis Rückkehr; Klassik: nur im Kampf, 30 s) | M |
| F5.3 | Offline-Zeit-Grenze (10 % von *T*) → Ausscheiden, Inventar fällt | M |
| F5.4 | Abklingzeit Enderperle/Chorusfrucht im Kampf | S |
| F5.5 | Kill-Belohnung: Kopf, Goldener Apfel, Kompass-Ladung | M |
| F5.6 | Kein Friendly Fire | M |
| F5.7 | Statistik: Kills, Schaden ausgeteilt/genommen, längster Bogenschuss, Überlebenszeit | M |

## F6 Ortung

| ID | Feature | Prio |
|---|---|---|
| F6.1 | Ortung aller Teams im Intervall (Koordinaten im Chat + Titel) | M |
| F6.2 | Inaktivitäts-Ortung mit Leuchten | M |
| F6.3 | Ortungskompass mit Ladungen | M |
| F6.4 | Dauer-Ortung im Finale (Kompass zum nächsten Gegner, 1×/s aktualisiert) | M |

## F7 Zuschauer

| ID | Feature | Prio |
|---|---|---|
| F7.1 | Zuschauermodus für Ausgeschiedene und Nachzügler, an Grenze gebunden | M |
| F7.2 | `/vp spec <spieler>` | M |
| F7.3 | Getrennter Zuschauer-Chat bis Spielende | M |
| F7.4 | Zuschauer-Scoreboard mit allen Teams, Leben und Kills | S |

## F8 Strikes

| ID | Feature | Prio |
|---|---|---|
| F8.1 | Automatische Strikes (Kampf-Logout, verbotene Items, Spawn-Fallen) | M |
| F8.2 | Strafen je Stufe (Ortung, Inventar leeren, Ausscheiden) | M |
| F8.3 | Manuelle Strikes / Disqualifikation durch Admin (nur Klassik, im Automodus optional) | S |

## F9 Welt und Gegenstände

| ID | Feature | Prio |
|---|---|---|
| F9.1 | Weltgrenze Overworld + Nether (1:8), Schrumpfen nach Zeitplan | M |
| F9.2 | End sperren | M |
| F9.3 | Spawn-Schutzzone | M |
| F9.4 | Verbotsliste und Verzauberungs-Limits (`items.yml`) | M |
| F9.5 | Mengenlimit Goldene Äpfel | S |

## F10 Truhen

| ID | Feature | Prio |
|---|---|---|
| F10.1 | Automatische Team-Sperre beim Platzieren | S |
| F10.2 | Aufbrechen (Automodus 20 s, Klassik 60 s) mit Benachrichtigung | S |
| F10.3 | Schutz gegen Trichter und Explosionen | S |

## F11 Daten und Öffentlichkeit

| ID | Feature | Prio |
|---|---|---|
| F11.1 | **SQLite**-Datenbank: Runden, Teams, Teilnehmer, Kills, Strikes, Ereignisse, Statistik | M |
| F11.2 | Rangliste `/vp top [kills\|siege\|kd]`, `/vp stats [spieler]` | M |
| F11.3 | Ewige Bestenliste als Hologramm/Schild in der Lobby | K |
| F11.4 | `status.json` für die Webseite (laufende Runde, letzte Sieger) | S |
| F11.5 | Discord-Webhook (Rundenstart, Kills, Sieg) | K |

## F12 Klassik-Modus (zurückgestellt)

| ID | Feature | Prio |
|---|---|---|
| F12.1 | Teams per Admin-Befehl, Start/Pause durch Admin | S |
| F12.2 | Folgen pro Tag, Wochen-Minimum, Gegnernähe-Prüfung, Login-Schutz | S |
| F12.3 | Tageswechsel-Logik (Grenze, Ortung, Kontingente) | S |
| F12.4 | Notfall-Befehle: revive, Folgen gutschreiben | S |

## F13 Administration (optional – nicht nötig für den Betrieb)

| ID | Feature | Prio |
|---|---|---|
| F13.1 | `config.yml`, `items.yml`, `kits.yml`, `messages_de.yml` mit `/vp reload` | M |
| F13.2 | `/vp forcestart [dauer]`, `/vp abort` | S |
| F13.3 | Testmodus: Zeitfaktor (z. B. 10×), Bots für Platzhalter-Tests | S |

## Befehle (Entwurf)

| Befehl | Wirkung | Permission |
|---|---|---|
| `/vp team <spieler>` | Einladen / Einladung annehmen | alle (Lobby) |
| `/vp team verlassen` | Team auflösen | alle (Lobby) |
| `/vp vote <30\|60\|120\|180>` | Dauer wählen (auch per Menü) | alle (Lobby) |
| `/vp bereit` | Bereit melden | alle (Lobby) |
| `/vp status` | Phase, Restzeit, lebende Teams | alle |
| `/vp spec <spieler>` | Zuschauen bei einem Spieler | Zuschauer |
| `/vp top [kategorie]`, `/vp stats [spieler]` | Rangliste / Statistik | alle |
| `/vp forcestart [dauer]`, `/vp abort` | Runde erzwingen / abbrechen | `vapvp.admin` |
| `/vp reload` | Konfiguration neu laden | `vapvp.admin` |
| Klassik: `/vp team create`, `/vp start`, `/vp strike`, `/vp dq`, `/vp revive`, `/vp folge` | siehe rules.md 7 | `vapvp.admin` |
