# VaPvP – Regeln

> Entwurf v0.1 – Stand 2026-11-27. VaPvP setzt die Regeln von **Varo** um, verschiebt aber den
> Schwerpunkt vom Überleben zum **Kampf**: Wer sich versteckt, wird gefunden, wer kämpft, wird
> belohnt. Alle Zahlen sind Standardwerte und in der `config.yml` einstellbar.

## 1. Grundprinzip

- Gespielt wird in **Teams zu 2 Spielern** (konfigurierbar 1–3).
- Jeder Spieler hat **genau ein Leben**. Wer stirbt, ist raus – endgültig.
- Ein Team ist ausgeschieden, wenn alle Mitglieder tot oder disqualifiziert sind.
- **Das letzte überlebende Team gewinnt.**

## 2. Spielzeit (Folgen)

| Regel | Standard |
|---|---|
| Länge einer Folge | **20 Minuten** |
| Folgen pro Tag | **1** (nicht nachholbar über mehr als 1 zusätzliche Folge) |
| Tageswechsel | 06:00 Uhr Serverzeit |
| Mindestspielzeit | **3 Folgen pro Woche**, sonst Strike (siehe 6.) |

- Mit dem Einloggen beginnt die Folge, die Restzeit steht in der Actionbar.
- Nach Ablauf wird der Spieler automatisch ausgeloggt – **außer er ist im Kampf** (siehe 4.).
- Freiwilliges Ausloggen beendet die Folge; die restliche Zeit verfällt.
- Teammitglieder dürfen getrennt spielen.

## 3. Start und Schutzzeiten

1. Alle Spieler stehen auf Startpodesten rund um den Spawn, Countdown 60 s, Bewegung gesperrt.
2. Nach dem Start gilt **Friedenszeit von 15 Minuten** (kein PvP). Danach ist PvP dauerhaft an.
3. **Login-Schutz:** In den ersten **15 Sekunden** nach dem Einloggen ist man unverwundbar,
   darf aber selbst nicht angreifen und sich nicht weiter als 5 Blöcke bewegen (Lagecheck).
4. Es gibt **keine** weitere Schutzzeit – auch nicht nachts oder in der eigenen Basis.

## 4. Kampfregeln (PvP-Schwerpunkt)

- **Kampfmarkierung:** Wer einen Spieler trifft oder getroffen wird, ist **30 Sekunden** im Kampf.
- Im Kampf gilt:
  - Ausloggen ist verboten. Wer es trotzdem tut (oder rausfliegt), lässt einen **Platzhalter**
    (wehrloser Körper mit vollem Inventar) für 30 s stehen. Stirbt der Platzhalter, ist der
    Spieler tot. → zusätzlich 1 Strike.
  - Die Folge endet nicht, bevor die Markierung abgelaufen ist.
  - Enderperlen und Chorusfrüchte haben 15 s Abklingzeit.
- **Ausloggen in Gegnernähe:** Steht ein Gegner innerhalb von **50 Blöcken**, verzögert sich das
  reguläre Ausloggen am Folgenende, bis der Abstand größer ist (max. 2 Minuten, dann Platzhalter).
- **Kopfgeld / Kill-Belohnung:** Wer einen Gegner tötet, erhält
  - den **Kopf** des Opfers (Trophäe, zählt in der Rangliste),
  - **+5 Minuten** auf die aktuelle Folge,
  - einen **Goldenen Apfel**.
- **Kill-Ansage:** Jeder Tod wird im Chat und im Discord-Kanal verkündet (Täter, Opfer, Waffe).
  Der Ort wird **nicht** genannt.

## 5. Kein Verstecken – Ortung

Damit Kämpfe stattfinden, werden Positionen regelmäßig preisgegeben:

| Auslöser | Folge |
|---|---|
| Alle 3 Tage (Spieltage) | **Ortungstag:** Koordinaten aller Teams (Chunk-genau) werden veröffentlicht |
| Team hat 5 Spieltage keinen Kampf gehabt | Koordinaten dieses Teams werden veröffentlicht |
| Strike Nr. 1 | Koordinaten werden veröffentlicht |
| Ab Phase „Finale“ (siehe 7.) | Alle Spieler werden dauerhaft mit Kompass zum nächsten Gegner geortet |

- Jeder Spieler bekommt nach jedem eigenen Kill einen **Ortungskompass** mit einer Ladung
  (zeigt 60 s lang auf den nächsten Gegner außerhalb des eigenen Teams).

## 6. Strikes

Regelverstöße werden mit Strikes bestraft. Strikes verfallen **nicht**.

| Strike | Strafe |
|---|---|
| 1 | Koordinaten des Teams werden veröffentlicht |
| 2 | Inventar und Endertruhe des Spielers werden geleert |
| 3 | **Ausscheiden** des Spielers |

Strikes gibt es automatisch für:
- Kampf-Logout (4.)
- weniger als 3 Folgen in einer Woche (2.)
- Benutzung verbotener Gegenstände (8.), sofern nicht schon technisch verhindert

Strikes durch die Spielleitung (manuell) für: Spawn-Trapping, Ausnutzen von Bugs, Absprachen
zwischen Teams (Teaming), Beleidigungen, Hacks/Mods (dann sofort Disqualifikation).

## 7. Welt und Grenze

- Startgröße der Welt: **1500 × 1500 Blöcke** (Weltgrenze um den Spawn).
- Die Grenze schrumpft **jeden Tag um 100 Blöcke** bis auf **200 × 200**.
- Sind nur noch **3 Teams** übrig, beginnt das **Finale**:
  - Grenze schrumpft innerhalb von 3 Tagen auf 100 × 100,
  - dauerhafte Ortung (5.),
  - Folgenlänge 30 Minuten.
- Wer außerhalb der Grenze steht, nimmt Schaden (1 Herz / 2 s).
- **Nether** ist erlaubt (Grenze skaliert 1:8), **End** ist gesperrt.
- Beim Spawn gilt ein Radius von 50 Blöcken: kein Bauen von Fallen, keine Lava, kein TNT.

## 8. Verbotene und begrenzte Gegenstände

| Gegenstand | Regel |
|---|---|
| Verzauberter Goldener Apfel | verboten (nicht herstellbar, wird entfernt) |
| Stärke-Trank II | verboten |
| Schaden-/Gift-Wurftränke | verboten |
| Totem der Unsterblichkeit | verboten |
| End-Kristall, Bett/Respawn-Anker als Sprengmittel | verboten |
| Schutz IV auf Rüstung | maximal Schutz III |
| Schärfe auf Schwert/Axt | maximal Schärfe III |
| Streitkolben (Mace) | Dichte max. II, kein Bruch |
| Goldene Äpfel | max. 16 im Inventar |

Verbotene Gegenstände werden vom Plugin verhindert (Herstellen, Verzaubern, Handel, Loot).

## 9. Truhen und Basen

- Truhen, Fässer und Shulker-Kisten werden beim Platzieren automatisch für das **eigene Team
  gesperrt**. Andere können sie nur durch **Aufbrechen** öffnen: 60 s lang daneben stehen
  (Fortschritt sichtbar, Besitzer wird benachrichtigt).
- Basen dürfen nicht vollständig aus Grundgestein-ähnlich unzerstörbaren Blöcken bestehen
  (Obsidian-Bunker > 5×5×5 sind verboten).

## 10. Sonstiges

- Teamchat mit `!` am Anfang ist teamintern, sonst öffentlich.
- Ausgeschiedene Spieler werden **Zuschauer** (nur an der Seite eines lebenden Spielers mit
  dessen Zustimmung) oder verlassen den Server.
- Die Spielleitung darf in Ausnahmefällen (Serverabsturz, Bug) Folgen gutschreiben oder Tode
  rückgängig machen. Jede solche Entscheidung wird öffentlich protokolliert.
