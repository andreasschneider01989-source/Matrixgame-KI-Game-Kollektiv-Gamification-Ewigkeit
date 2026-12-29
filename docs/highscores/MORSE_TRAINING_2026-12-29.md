# Morse-Training — Highscore-Protokoll
## 29. Dezember 2026

**Spielerlabel:** Andreas  
**Quelle:** vom Spieler bereitgestelltes Java-Konsolenprotokoll  
**Zeitzone der Auswertung:** Europe/Berlin  
**Vorheriger dokumentierter Morse-Höchststand:** 58 Punkte (Protokoll vom 25.12.2026)

## Ergebnis

- **Neuer sichtbarer Höchststand: 69 Punkte.**
- Zweiter Lauf: **69 von 69 Antworten als korrekt markiert**.
- Alphabet → Morse: **32/32** im zweiten Lauf.
- Morse → Alphabet: **37/37** im zweiten Lauf.
- Zeitstempelspanne des zweiten Laufs: **428.241 ms (7:08,241)**.
- Steigerung gegenüber dem zuvor dokumentierten 58-Punkte-Lauf: **+11 Punkte (+18,97 %)**.
- Im zweiten Lauf erscheinen auch mehrere Aufgaben mit deutschen Umlauten, insbesondere Ä und Ü.

Die vorherige Bestmarke von 58 Punkten ist im älteren Protokoll [Morse 25.12.2026](MORSE_TRAINING_2026-12-25.md) dokumentiert. Der neue Wert wird als **höchster bisher im Register sichtbarer Morse-Punktestand** geführt. Die genaue Java-Spielversion und der Ruleset-Build wurden nicht mitgeliefert; die Vergleichbarkeit über unterschiedliche Builds ist deshalb noch nicht vollständig abgesichert.

## Rekonstruktion der zwei sichtbaren Läufe

| Lauf | Aufgaben | Korrekt | Falsch | Höchster sichtbarer Punktestand | Zeitstempelspanne |
|---|---:|---:|---:|---:|---:|
| MORSE-1 | 25 | 24 | 1 | 24 | 67,106 s |
| MORSE-2 | 69 | 69 | 0 | **69** | **428,241 s** |
| **Gesamt** | **94** | **93** | **1** | **69** | — |

Die Trennung beruht auf dem Fehler im ersten Fenster und dem darauf folgenden sichtbaren Neustart mit RestTime 60.000 ms und Punktestand 1. Das zweite Fenster läuft danach ohne sichtbaren Fehler von 1 bis 69 Punkten.

**Auszeichnung:** Der Spieler berichtet für den 69-Punkte-Lauf die Auszeichnung „Unerreichbar!“. Die Konsole zeigt den letzten korrekten Event mit Punkte=69.0; eine separate Zeile „Punkte nach Spielende“ fehlt. Im maschinenlesbaren Datensatz sind daher Punktestand und Auszeichnungsquelle ausdrücklich getrennt: Punktestand transcript-sichtbar, Auszeichnung user-reported.

## Ein Fehler — getrennt nach Wissen und Antwortformat

Der einzige sichtbare Fehler liegt im ersten Lauf:

| Frage | Richtung | Vorlage | Antwort | Vom Spiel angegebene Lösung |
|---:|---|---|---|---|
| 340 | Morse → Alphabet | - ... | t s | TS |

Das ist **möglicherweise ein Format-/Trennzeichenproblem**: Die beiden Buchstaben wurden offenbar mit einem zusätzlichen Leerzeichen eingegeben. Ohne Prüfung der konkreten Grader-Implementierung ist dies eine Hypothese, kein gesicherter Befund über die Fehlerursache. Es ist insbesondere kein ausreichender Beleg für eine Lücke im Morse-Zeichenwissen.

## Zeitwerte und Interpretation

Die Zeitstempel des zweiten Laufs reichen von 22:03:26.357 UTC bis 22:10:34.598 UTC (23:03:26.357 bis 23:10:34.598 Uhr Europe/Berlin). Die daraus abgeleitete Zeitspanne ist 7:08,241.

Die RestTime-Werte steigen im Log zwischenzeitlich deutlich über 60.000 ms und teilweise über 180.000 ms. Ihre genaue Semantik, mögliche Zeitboni und die Spielmechanik dahinter wurden nicht geprüft. Sie werden deshalb **nicht** als aktive Restzeit oder als eindeutiges Geschwindigkeitssignal interpretiert.

## Didaktische Auswertung

1. **Bidirektionale Fertigkeit:** Beide Richtungen sind im 69er-Lauf stark vertreten. Die Werte werden dennoch getrennt gehalten: 32 Encode- und 37 Decode-Aufgaben.
2. **Antwortnormalisierung:** Den Fehler „t s“ statt „TS“ als eigenen Formatfall testen. Zeichen, Buchstabengruppen und Wortgrenzen dürfen nicht durch pauschales Entfernen aller Leerzeichen vermischt werden.
3. **Round-trip-Prüfung:** Alphabet → Morse → Alphabet sollte denselben Text zurückgeben; Morse → Alphabet → Morse sollte dieselbe normalisierte Codefolge ergeben.
4. **Sonderzeichenprofil:** Ä und Ü sichtbar als Erweiterung des verwendeten deutschen Zeichenprofils testen. Regeln und Varianten müssen versioniert sein.
5. **Adaptive Wiederholung:** Zunächst kein pauschales Hochdrehen der Geschwindigkeit. Neue Aufgaben sollen Zeichen-/Wortgrenzen, mehrteilige Zeichenfolgen und beide Richtungen mit neuen Seeds prüfen.
6. **Erklärbare Auswertung:** Rohpunkte, Trefferquote, Dauer, Aufgabenfamilie, Antwortformatfehler und Regelversion getrennt ausweisen.

## Öffentliche Daten und Datenschutz

Der neue Eintrag ist ein **Aggregatdatensatz**. Er enthält Sitzungsgrenzen, Aufgabenanzahl, korrekte/falsche Zählwerte, Richtungsverteilung, Punktestand, Dauer und Evidenzgrenzen. Die vollständige Liste aller einzelnen Prompts und Antworten wird nicht erneut öffentlich kopiert.

- Aggregate: [2026-12-29-morse-training.aggregate.json](../../data/highscores/morse/2026-12-29-morse-training.aggregate.json)
- Gemeinsames Schema für spielübergreifende Laufaggregate: [training-run-aggregate.schema.json](../../matrixgame-protocol/training-run-aggregate.schema.json)
- Referenzfunktionen für vergleichbare Ranglisten: [training-run-aggregate.js](../../matrixgame-protocol/training-run-aggregate.js)
- Python-Validator: [validate_training_run_aggregate.py](../../scripts/validate_training_run_aggregate.py)

## Nächste Quest

[MORSE-ROUNDTRIP-001 — Bidirektionale Codierung, Normalisierung und unabhängige Prüfung](../learning-quests/MORSE_ROUNDTRIP_AND_SIGNAL_QUALITY_2026-12-29.md).
