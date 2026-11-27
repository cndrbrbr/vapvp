# VaPvP – Regeln

> Entwurf v0.2 – Stand 2026-11-27. VaPvP setzt die Regeln von **Varo** um, verschiebt aber den
> Schwerpunkt vom Überleben zum **Kampf**: Wer sich versteckt, wird gefunden, wer kämpft, wird
> belohnt. Alle Zahlen sind Standardwerte und in der `config.yml` einstellbar.

Es gibt zwei Spielmodi:

| | **Automodus** (Hauptmodus) | **Klassik-Modus** (zurückgestellt) |
|---|---|---|
| Dauer | eine Runde von **30 min, 1 h, 2 h oder 3 h** am Stück | mehrere Wochen, Folgen pro Tag |
| Spielleitung | **keine** – Start, Ablauf, Ende, Neustart automatisch | Admin legt Teams an und startet |
| Zeitskala | alles skaliert auf die gewählte Dauer | Spieltage |

Die Abschnitte 1–5 gelten für beide Modi, Abschnitt 6 nur für den Automodus, Abschnitt 7 nur für
den Klassik-Modus. **Der Klassik-Modus ist zurückgestellt** und wird vorerst nicht gebaut.

---

## 1. Grundprinzip

- Gespielt wird in **Teams zu 2 Spielern**.
- Jeder Spieler hat **genau ein Leben**. Wer stirbt, ist raus und wird **Zuschauer**.
- Ein Team ist ausgeschieden, wenn beide Mitglieder tot oder disqualifiziert sind.
- **Das letzte überlebende Team gewinnt.**

## 2. Kampfregeln (PvP-Schwerpunkt)

- **Friedenszeit** nach dem Start: kein PvP (Dauer siehe 6.3 bzw. 7).
- **Kampfmarkierung:** Wer einen Spieler trifft oder getroffen wird, ist **30 Sekunden** im Kampf.
  - Ausloggen im Kampf → es bleibt ein **Platzhalter** (wehrloser Körper mit vollem Inventar)
    stehen. Stirbt er, ist der Spieler tot. Zusätzlich 1 Strike.
  - Enderperlen und Chorusfrüchte haben im Kampf 15 s Abklingzeit.
- **Kein Friendly Fire** im eigenen Team.
- **Kill-Belohnung** für den Täter:
  - der **Kopf** des Opfers (Trophäe, zählt in der Rangliste),
  - ein **Goldener Apfel**,
  - eine Ladung **Ortungskompass** (zeigt 60 s auf den nächsten Gegner).
- **Kill-Ansage** im Chat (Täter, Opfer, Waffe, noch lebende Teams). Kein Ort.

## 3. Ortung – kein Verstecken

- Regelmäßig werden die **Koordinaten aller Teams** veröffentlicht (Ortung).
- Teams, die zu lange **keinen Kampf** hatten, werden zusätzlich einzeln geortet und kurz zum
  **Leuchten** gebracht (für alle durch Wände sichtbar).
- Im **Finale** zeigt jedem Spieler dauerhaft ein Kompass zum nächsten Gegner.
- Intervalle: siehe 6.3 (Automodus) bzw. 7 (Klassik).

## 4. Strikes

| Strike | Strafe |
|---|---|
| 1 | Team wird sofort geortet und leuchtet 30 s |
| 2 | Inventar des Spielers wird geleert |
| 3 | **Ausscheiden** des Spielers |

Strikes gibt es automatisch für Kampf-Logout und für Versuche, verbotene Gegenstände zu benutzen
oder am Spawn Fallen zu bauen. Im Klassik-Modus kann die Spielleitung zusätzlich Strikes vergeben.

## 5. Welt, Gegenstände, Truhen

- Die **Weltgrenze schrumpft** im Lauf des Spiels. Außerhalb: 1 Herz Schaden alle 2 s.
- **Nether** erlaubt (Grenze 1:8), **End** gesperrt.
- Spawn-Schutz 30 Blöcke: kein Bauen, keine Lava, kein TNT.
- Verboten bzw. begrenzt:

| Gegenstand | Regel |
|---|---|
| Verzauberter Goldener Apfel | verboten |
| Stärke-Trank II, Schaden-/Gift-Wurftränke | verboten |
| Totem der Unsterblichkeit | verboten |
| End-Kristall, Bett/Respawn-Anker als Sprengmittel | verboten |
| Schutz auf Rüstung | max. III |
| Schärfe auf Schwert/Axt | max. III |
| Streitkolben (Mace) | Dichte max. II, kein Bruch |
| Goldene Äpfel | max. 16 im Inventar |

- Truhen, Fässer und Shulker-Kisten sind für das **eigene Team gesperrt**. Andere können sie
  **aufbrechen**: 20 s daneben stehen (Klassik: 60 s), das Besitzerteam wird benachrichtigt.

## 6. Automodus

### 6.1 Lobby und Teams

1. Wer den Server betritt, landet in der **Lobby** (eigene kleine Welt).
2. Teams bilden: `/vp team <spieler>` lädt ein, der andere bestätigt mit demselben Befehl.
   Wer beim Start keinen Partner hat, wird **zufällig** zugelost. Bei ungerader Spielerzahl spielt
   ein Spieler allein und bekommt **+4 Herzen** Maximalleben.
   Sind nur **2 Spieler** da, spielen sie **1 gegen 1** (auch wenn sie ein Team gebildet haben).
   Dann gibt es keine Extra-Herzen.
3. **Dauer wählen:** Jeder Spieler stimmt per Lobby-Menü ab: **30 min / 1 h / 2 h / 3 h**.
   Mehrheit gewinnt, bei Gleichstand die kürzere Dauer.
4. **Start:** Sind mindestens **2 Spieler** da, beginnt ein Countdown von **3 Minuten**.
   Bei voller Lobby (**30 Spieler** = 15 Teams; weitere Spieler werden Zuschauer) oder wenn alle „bereit“ geklickt haben: **30 Sekunden**.
   Fällt die Spielerzahl unter 2, wird der Countdown abgebrochen.
5. Wer nach dem Start kommt, ist **Zuschauer** und spielt die nächste Runde.

### 6.2 Startausrüstung

Damit auch kurze Runden kampfbetont sind, gibt es eine Startausrüstung je Dauer:

| Dauer | Ausrüstung |
|---|---|
| 30 min | Eisenschwert, Eisenrüstung, Bogen + 16 Pfeile, Steinwerkzeug, 16 Steaks, 1 Goldener Apfel |
| 1 h | Steinschwert, Lederrüstung, Steinwerkzeug, 8 Steaks |
| 2 h | 4 Steaks |
| 3 h | 4 Steaks |

### 6.3 Zeitplan – skaliert auf die Dauer *T*

Alle Phasen werden als **Anteil der Spieldauer** berechnet:

| Ereignis | Anteil von *T* | 30 min | 1 h | 2 h | 3 h |
|---|---|---|---|---|---|
| Friedenszeit | 0 – 10 % | 3 min | 6 min | 12 min | 18 min |
| Grenze beginnt zu schrumpfen | 20 % | 6 min | 12 min | 24 min | 36 min |
| Ortung aller Teams | alle 15 % ab 25 % | alle 4,5 min | alle 9 min | alle 18 min | alle 27 min |
| Inaktivitäts-Ortung (kein Kampf seit) | 15 % | 4,5 min | 9 min | 18 min | 27 min |
| **Finale** (Dauer-Ortung) | 75 % *oder* ≤ 3 Teams übrig | 22,5 min | 45 min | 90 min | 135 min |
| Grenze erreicht Endgröße 50 × 50 | 90 % | 27 min | 54 min | 108 min | 162 min |
| **Sudden Death** | 100 % | 30 min | 60 min | 120 min | 180 min |

Das Finale beginnt frühestens nach der Friedenszeit.

**Startgröße der Welt** richtet sich nach Teamanzahl und Dauer
(Fläche pro Team: 30 min ≈ 150 × 150, 1 h ≈ 225 × 225, 2 h ≈ 300 × 300, 3 h ≈ 350 × 350):

> Seitenlänge = √(Teams) × Basis(T), mindestens 200, höchstens 1500 Blöcke

Beispiele: 6 Teams, 1 h → √6 × 225 ≈ **550 × 550**; 15 Teams, 3 h → √15 × 350 ≈ **1360 × 1360**.

### 6.4 Sudden Death und Unentschieden

- Bei 100 % schrumpft die Grenze in 3 Minuten auf **10 × 10**, natürliche Regeneration ist aus,
  alle Spieler leuchten.
- Leben danach noch mehrere Teams, entscheidet in dieser Reihenfolge:
  1. mehr lebende Spieler, 2. mehr Kills, 3. mehr verbleibende Herzen (Summe), 4. Los.

### 6.5 Verbindungsabbruch

- Wer das Spiel **verlässt** (egal ob im Kampf), lässt einen **Platzhalter** zurück, der bis zur
  Rückkehr stehen bleibt und getötet werden kann. Ausloggen schützt also nie.
- Rückkehr ist jederzeit möglich, solange der Platzhalter lebt.
- Wer länger als **10 % von *T*** offline ist, scheidet aus; das Inventar fällt an der Stelle des
  Platzhalters zu Boden.
- Kampf-Logout gibt zusätzlich 1 Strike (siehe 2.).

### 6.6 Zuschauer

- Ausgeschiedene und Nachzügler sind im **Zuschauermodus**: frei fliegen innerhalb der Grenze,
  unsichtbar, keine Interaktion.
- `/vp spec <spieler>` hängt sich an einen lebenden Spieler.
- Zuschauer haben einen **eigenen Chat**; lebende Spieler sehen ihn nicht (kein Verraten von
  Positionen). Nach Spielende sehen wieder alle alles.

### 6.7 Spielende und nächste Runde

1. Siegerehrung 30 s (Titel, Feuerwerk, Statistik im Chat: Kills, Schaden, MVP).
2. Alle kehren in die Lobby zurück, Ergebnis und Statistik sind gespeichert (`/vp top`).
3. Die Spielwelt wird gelöscht und durch eine **neue Welt mit zufälligem Seed** ersetzt.
   Danach öffnet die Lobby die nächste Abstimmung.

## 7. Klassik-Modus (mehrtägig, mit Spielleitung) – zurückgestellt

> Wird vorerst nicht umgesetzt. Die Regeln bleiben als Referenz stehen.

- Spielleitung legt Teams an (`/vp team create`) und startet (`/vp start`).
- **Folgen:** 20 Minuten pro Tag, Tageswechsel 06:00, mindestens 3 Folgen pro Woche (sonst Strike).
  Nach Ablauf automatischer Logout – außer im Kampf oder wenn ein Gegner näher als 50 Blöcke ist
  (max. 2 min Verlängerung). Kill gibt +5 min Folgenzeit.
- Login-Schutz 15 s nach dem Einloggen (unverwundbar, kein Angriff, max. 5 Blöcke Bewegung).
- Kampf-Logout: Platzhalter 30 s.
- Friedenszeit 15 min nach Start.
- Grenze 1500 × 1500, schrumpft täglich um 100 bis 200 × 200; Finale ab 3 Teams:
  in 3 Tagen auf 100 × 100, Folgen 30 min.
- Ortungstag alle 3 Spieltage, Inaktivitäts-Ortung nach 5 Tagen ohne Kampf.
- Die Spielleitung darf Strikes vergeben, disqualifizieren, Folgen gutschreiben und im Notfall
  wiederbeleben. Jede solche Entscheidung wird öffentlich protokolliert.
