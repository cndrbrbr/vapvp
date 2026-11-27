# VaPvP – Features

> Entwurf v0.1 – Stand 2026-11-27. Was das Plugin können muss, damit die [Regeln](rules.md)
> technisch durchgesetzt werden. Priorität: **M** = Muss (MVP), **S** = Soll, **K** = Kann.

## F1 Spielablauf

| ID | Feature | Prio |
|---|---|---|
| F1.1 | Spielphasen: `VORBEREITUNG → START → FRIEDEN → LAUFEND → FINALE → ENDE` | M |
| F1.2 | Startpodeste automatisch im Kreis um den Spawn erzeugen, Bewegung bis Start sperren | M |
| F1.3 | Countdown mit Titel, Sound und Bossbar | M |
| F1.4 | Friedenszeit nach Start (PvP aus) | M |
| F1.5 | Sieg-Erkennung (letztes Team), Siegerehrung mit Feuerwerk, Spiel einfrieren | M |
| F1.6 | Pausieren/Fortsetzen des ganzen Spiels durch die Spielleitung | S |

## F2 Teams

| ID | Feature | Prio |
|---|---|---|
| F2.1 | Teams anlegen/auflösen per Befehl (Name, Farbe, Mitglieder) | M |
| F2.2 | Teamname und -farbe in Tabliste und über dem Kopf (Scoreboard-Teams) | M |
| F2.3 | Kein Friendly Fire im eigenen Team | M |
| F2.4 | Teamchat mit `!`-Präfix | S |
| F2.5 | Anmeldung per GUI/Einladung (`/vapvp team einladen`) vor dem Start | K |

## F3 Folgen (Spielzeit)

| ID | Feature | Prio |
|---|---|---|
| F3.1 | Login nur mit verfügbarer Folge, sonst Kick mit Hinweis auf nächste Folge | M |
| F3.2 | Restzeit in der Actionbar, Warnung bei 5 min / 1 min / 10 s | M |
| F3.3 | Automatischer Logout nach Ablauf (Kampf und Gegnernähe beachten) | M |
| F3.4 | Wochenzähler, Strike bei zu wenig Folgen | M |
| F3.5 | Zeitbonus bei Kills | M |
| F3.6 | Whitelist-Logik: Ausgeschiedene können nicht mehr einloggen (außer Zuschauer) | M |

## F4 Kampf

| ID | Feature | Prio |
|---|---|---|
| F4.1 | Kampfmarkierung mit Bossbar-Restzeit | M |
| F4.2 | Kampf-Logout → Platzhalter-Körper (Mob mit Inventar), Tod des Platzhalters = Tod des Spielers | M |
| F4.3 | Gegnernähe-Prüfung vor Folgenende | M |
| F4.4 | Login-Schutz 15 s (unverwundbar, eingeschränkte Bewegung) | M |
| F4.5 | Abklingzeit für Enderperlen/Chorusfrucht im Kampf | S |
| F4.6 | Kill-Belohnung: Kopf, Goldener Apfel, Ortungskompass | M |
| F4.7 | Kill-Statistik (Kills, Schaden, längster Bogenschuss) | S |

## F5 Ortung

| ID | Feature | Prio |
|---|---|---|
| F5.1 | Ortungstag: Koordinaten aller Teams (Chunk) im Chat und Discord | M |
| F5.2 | Inaktivitäts-Ortung (kein Kampf seit N Tagen) | M |
| F5.3 | Ortungskompass mit Ladungen | M |
| F5.4 | Dauer-Ortung im Finale | M |
| F5.5 | Position eines offline Spielers = letzte Logout-Position | M |

## F6 Strikes und Moderation

| ID | Feature | Prio |
|---|---|---|
| F6.1 | Strike-Verwaltung (`/vapvp strike <spieler> <grund>`), Protokoll mit Zeit und Grund | M |
| F6.2 | Automatische Strafen je Strike-Stufe | M |
| F6.3 | Disqualifikation (sofortiges Ausscheiden) | M |
| F6.4 | Spieler wiederbeleben / Folge gutschreiben (Notfall) mit Protokolleintrag | S |
| F6.5 | Anbindung an Correctness (Chat-Verstöße → optional Strike) | K |

## F7 Welt und Grenze

| ID | Feature | Prio |
|---|---|---|
| F7.1 | Weltgrenze setzen und täglich schrumpfen lassen (Overworld + Nether 1:8) | M |
| F7.2 | End sperren | M |
| F7.3 | Spawn-Schutzzone gegen Fallen, Lava, TNT | M |
| F7.4 | Finale-Grenze mit beschleunigtem Schrumpfen | M |
| F7.5 | Welt-Vorgenerierung vor dem Start (Hinweis/Integration Chunky) | K |

## F8 Gegenstandsregeln

| ID | Feature | Prio |
|---|---|---|
| F8.1 | Verbotsliste: Herstellen, Brauen, Handeln, Aufheben, Loot verhindern | M |
| F8.2 | Verzauberungs-Obergrenzen (Amboss, Zaubertisch, Loot, Dorfbewohner) | M |
| F8.3 | Mengenlimit für Goldene Äpfel | S |
| F8.4 | Regeln komplett in `items.yml` konfigurierbar | M |

## F9 Truhen

| ID | Feature | Prio |
|---|---|---|
| F9.1 | Automatische Team-Sperre beim Platzieren | M |
| F9.2 | Aufbrechen durch 60 s Stehen, Benachrichtigung des Besitzerteams | S |
| F9.3 | Trichter/Trichterloren dürfen gesperrte Truhen nicht leeren | M |
| F9.4 | Explosionen zerstören gesperrte Truhen nicht | S |

## F10 Öffentlichkeit

| ID | Feature | Prio |
|---|---|---|
| F10.1 | Discord-Webhook: Kills, Ausscheiden, Ortungen, Strikes, Grenze, Sieg | M |
| F10.2 | Rangliste im Spiel (`/vapvp top`) und Scoreboard (Teams übrig, Kills, Grenze) | M |
| F10.3 | Statusseite (JSON-Export für meckminecraft.de) | S |
| F10.4 | BlueMap-Marker für Ortungen | K |

## F11 Administration

| ID | Feature | Prio |
|---|---|---|
| F11.1 | `/vapvp` bzw. `/vp` mit Unterbefehlen, Tab-Vervollständigung | M |
| F11.2 | `config.yml`, `items.yml`, `messages_de.yml` mit `reload` | M |
| F11.3 | Zustand überlebt Neustarts (Phase, Teams, Folgen, Strikes, Grenze) | M |
| F11.4 | Testmodus: Zeit beschleunigen, Fake-Tageswechsel | S |

## Befehle (Entwurf)

| Befehl | Wirkung | Permission |
|---|---|---|
| `/vp status` | Phase, Teams übrig, eigene Folgen, Strikes | alle |
| `/vp top` | Rangliste | alle |
| `/vp team create <name> <farbe> <spieler…>` | Team anlegen | `vapvp.admin` |
| `/vp team remove <name>` | Team löschen (nur vor Start) | `vapvp.admin` |
| `/vp start` / `/vp pause` / `/vp resume` | Spielsteuerung | `vapvp.admin` |
| `/vp strike <spieler> <grund…>` | Strike vergeben | `vapvp.admin` |
| `/vp dq <spieler> <grund…>` | Disqualifizieren | `vapvp.admin` |
| `/vp revive <spieler>` | Wiederbeleben (Notfall) | `vapvp.admin` |
| `/vp folge <spieler> +<n>` | Folgen gutschreiben | `vapvp.admin` |
| `/vp reveal [team]` | Ortung sofort auslösen | `vapvp.admin` |
| `/vp border <größe> [tage]` | Grenze manuell setzen | `vapvp.admin` |
| `/vp reload` | Konfiguration neu laden | `vapvp.admin` |
