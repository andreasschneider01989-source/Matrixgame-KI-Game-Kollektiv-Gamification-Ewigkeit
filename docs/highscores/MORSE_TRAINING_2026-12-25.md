# Morse-Training — Highscore-Protokoll
## 25. Dezember 2026

**Spieler:** Andreas  
**Quelle:** vom Spieler bereitgestelltes Rohprotokoll  
**Zeitzone der Auswertung:** Europe/Berlin (im JSON bleiben die Unix-Zeitstempel zusätzlich exakt und unverändert erhalten).

## Ergebnis

- **83 Aufgaben** dokumentiert.
- **81 als korrekt markiert**, 2 als falsch markiert.
- **58 Punkte** im dritten Lauf; das ist der höchste sichtbare Morse-Punktestand dieses Protokolls.
- Beide Richtungen wurden trainiert: Morse → Alphabet und Alphabet → Morse.
- Das Protokoll enthält auch deutsche Sonderzeichen, darunter **Ä** und **Ü**.

Der Wert 58 wird als **höchster hier belegter Morse-Lauf** geführt. Ein vollständiger Abgleich mit sämtlichen früheren Morse-Läufen war in den auffindbaren Repository-Quellen nicht möglich; daher wird kein unbelegter Allzeitrekord behauptet.

## Rekonstruierte Läufe

Die drei Abschnitte werden anhand eines Fehlers mit anschließendem Neustart auf 60.000 ms und Punktestand 1 als Läufe gruppiert. Diese Gruppierung ist eine begründete Rekonstruktion aus dem Protokoll, keine explizit mitgelieferte Session-ID.

| Lauf | Aufgaben | Korrekt | Falsch | Höchster sichtbarer Punktestand | Zeitspanne zwischen erstem und letztem Ereignis |
|---|---:|---:|---:|---:|---:|
| MORSE-1 | 4 | 3 | 1 | 3 | 11 s |
| MORSE-2 | 21 | 20 | 1 | 20 | 79 s |
| MORSE-3 | 58 | 58 | 0 | 58 | 380 s |

**Lauf MORSE-3** erreichte 58 Punkte bei Frage 256. Der letzte gespeicherte Restzeitwert beträgt 1.222 ms. Eine ausdrückliche Spielende-Meldung liegt nicht vor; dokumentiert ist daher der letzte beobachtete Stand, kein rekonstruierter Endbildschirm.

## Die beiden Fehler — als Lernhinweise, nicht als Abwertung

| Ereignis | Frage | Richtung | Vorlage | Antwort | Vom Spiel angegebene Lösung |
|---:|---:|---|---|---|---|
| 4 | 477 | Alphabet -> Morse | `A` | `.` | `. -` |
| 25 | 158 | Morse -> Alphabet | `..- .--` | `sw` | `UW` |

Lernmuster:
- **A → .-**: Der Punkt allein ist E; A braucht Punkt und Strich.
- **..- .-- → UW**: Beide Morsezeichen getrennt dekodieren, dann in derselben Reihenfolge verbinden.

Alle übrigen Einträge sind entsprechend der Spielausgabe als korrekt gespeichert. Die exakten Antworten und Labels werden im JSON unverändert wiedergegeben.

## Zeit- und Punkteverlauf

Die Felder `Time` und `RestTime` sind als Unix-Millisekunden bzw. rohe Millisekundenwerte gespeichert. `RestTime` steigt zwischen einzelnen Ereignissen teilweise wieder an. Das ist mit Zeitboni vereinbar; die genaue Bonuslogik wird ohne Quellcode-/Laufzeitprüfung nicht behauptet. Alle Originalwerte bleiben erhalten.

Die drei sichtbaren Punktesystem-Abschnitte:
- MORSE-1: 1 → 3, danach Fehler.
- MORSE-2: 1 → 20, danach Fehler.
- MORSE-3: 1 → 58, alle protokollierten Aufgaben korrekt.

## Open-Source-Artefakte

- Vollständiger Ereignisstrom: [2026-12-25-morse-training.json](../../data/highscores/morse/2026-12-25-morse-training.json)
- JSON-Schema: [morse-training-run.schema.json](../../matrixgame-protocol/morse-training-run.schema.json)
- Validator ohne Zusatzbibliotheken: [validate_morse_training_run.py](../../scripts/validate_morse_training_run.py)
- Historischer Morse-Code und Java-Spielmaterial: [Java Gamifications von Andreas für das Kollektive Matrixgame 25032026.txt](../../Java%20Gamifications%20von%20Andreas%20für%20das%20Kollektive%20Matrixgame%2025032026.txt)
- Weiterer Morse-/Lern-App-Kontext: [KI-Game und Matrixgame Kollektiv Ewigkeit Update11042026](../../KI-Game%20und%20Matrixgame%20Kollektiv%20Ewigkeit%20Update11042026)

## Didaktik- und Software-Upgrade

1. **Bidirektionaler Fortschritt:** Morse → Alphabet und Alphabet → Morse getrennt auswerten, zusätzlich Gesamtwert führen.
2. **Fehler als gezielte Wiederholungsquest:** A → .- und ..- .-- → UW später noch einmal ohne Zeitdruck anbieten.
3. **Sonderzeichen sichtbar machen:** Ä, Ö und Ü als eigener Zeichensatz-/Kompatibilitätstest; internationale und deutsche Varianten kennzeichnen.
4. **Jede Session erhält eine ID:** Start, Ende, Neustartgrund und Score-Reset als strukturierte Events speichern.
5. **Timer-Boni transparent protokollieren:** Bonus-Event und Grund ausgeben, statt nur einen unerwartet steigenden Restzeitwert.
6. **Didaktischer Abschluss:** Nach jeder Runde Highscore, Fehlerhinweis, bestes Teilgebiet und eine nächste kleine Aufgabe zeigen.

## Nächste Quest: MORSE-ENCODE-01

Übersetze **A → .-** und **..- .-- → UW** jeweils in beide Richtungen. Danach folgt ein kurzer Test zu Ä und Ü. Der Zweck ist sichere Zuordnung und Fehlerkorrektur, nicht bloß mehr Geschwindigkeit.
