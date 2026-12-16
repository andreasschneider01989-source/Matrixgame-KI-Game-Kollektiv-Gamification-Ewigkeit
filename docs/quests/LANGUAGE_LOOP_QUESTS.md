# Language Loop – Quest Map

**Status:** additive Erweiterung, 2026-12-16  
**Leitprinzip:** Preserve → Recover → Verify → Improve → Evolve

## 1. Lernpfad

| Quest | Inhalt | Nachweis | Status |
|---|---|---|---|
| Q1 Morse Recall | A–Z in beide Richtungen | mindestens 90 % in zwei kurzen Runden | in Arbeit; aktueller Bericht: 97,25 % über 109 Antworten |
| Q2 Morse Extensions | Ä, Ö, Ü; optionale deutsche Sonderzeichen | korrekte Zuordnung und Erklärung der Abweichung vom internationalen Grundalphabet | vorbereitet |
| Q3 English Word Order | Hauptsatz, Zeitangabe, Nebensatz mit because | eigene Übersetzung und Erklärung der Satzstellung | vorbereitet |
| Q4 Character Encoding | ASCII, Unicode-Codepoint und UTF-8-Bytes auseinanderhalten | drei Symbole korrekt analysieren, z. B. A, Ü, € | vorbereitet |
| Q5 LUMINI Bridge | das aktuelle LUMINI-Regelwerk anbinden | verlustfreie Roundtrips und eindeutige Zeichenzuordnung | blockiert bis persönlicher Quelltext geprüft ist |

## 2. Morse-Leistungsprotokoll vom 16.12.2026

Aus der vom Nutzer bereitgestellten Eclipse-Konsolenausgabe wurden drei Blöcke gelesen:

| Block | Korrekt | Fehler | Trefferquote |
|---|---:|---:|---:|
| 1 | 19 | 1 | 95,0 % |
| 2 | 37 | 1 | 97,4 % |
| 3 | 50 | 1 | 98,0 % |
| Gesamt | 106 | 3 | 97,25 % |

Drei beobachtete Fehlerbilder:

1. Leere Antwort auf `.-` (A).
2. Eingabe `u m` statt `K M` bei `-.- / --`.
3. Eingabe `v kvq ke` statt `V KVÜ KE`; `..--` ist in der deutschen Erweiterung Ü, nicht Q.

Diese drei Fälle sprechen eher für einzelne Abruf-/Eingabefehler bzw. Verwechslungen im erweiterten Zeichensatz als für ein grundsätzliches Verständnisproblem.

## 3. Gamification

Vorläufige Punktevergabe für diese Aktivität:

- 106 XP für 106 korrekte Antworten.
- 10 XP für den Wechsel zwischen beiden Übersetzungsrichtungen.
- 5 XP für Umfang und längere Tokenfolgen.
- **Gesamt: +121 XP.**

Der zuvor im Gespräch dokumentierte Zwischenstand von 145 XP ergibt rechnerisch 266 XP. Der Gesamtstand ist ein spielerisches Projektkonto und keine psychologische oder kognitive Messgröße.

## 4. Didaktische Regeln

- Vor einer neuen Übung zuerst eine kurze Regel bzw. ein Beispiel zeigen.
- Danach eine kleine Aufgabe geben und Rückmeldung liefern.
- Erst nach stabiler Einzelerkennung längere Zeichenfolgen üben.
- Fehler diagnostisch verwenden, nicht bestrafen.
- Wortgetreue Übersetzung nicht erzwingen: Bedeutung und grammatische Funktion haben Vorrang.
- Morse, ASCII, Unicode und LUMINI sind unterschiedliche Codierungs-/Repräsentationsebenen; die Übergänge müssen explizit sein.

## 5. Architekturprinzip für LUMINI

LUMINI soll nicht einfach „ASCII ersetzen“, bevor ein messbarer Vorteil definiert wurde. Zu vergleichen sind mindestens:

- Eindeutigkeit und verlustfreies Dekodieren
- Erweiterbarkeit des Zeichensatzes
- Speicherbedarf (Bits/Bytes pro Zeichen oder Nachricht)
- Fehlererkennung und Robustheit bei Übertragungsfehlern
- Trennzeichen-/Framing-Aufwand
- Normalisierung (z. B. Groß-/Kleinschreibung, Umlaute, Unicode)
- Lesbarkeit für Menschen und Maschinen
- Sicherheit: Codierung ist keine Verschlüsselung

ASCII ist nicht identisch mit UTF-8: ASCII bezeichnet ein 7-Bit-Zeichenset; UTF-8 ist eine variable Unicode-Codierung und bildet ASCII im unteren Bereich unverändert ab.

## 6. Nächste kleine Schritte

1. Einen kurzen Morse-Abrufblock wiederholen, inklusive K, M, V, Ü.
2. Eine English-Mikrolektion mit genau einem Grammatikthema durchführen.
3. Eine Mini-Aufgabe ASCII vs. UTF-8 lösen.
4. Den persönlichen Morse-/LUMINI-Quelltext als Datei bereitstellen oder in einer Form exportieren, die den eigentlichen Quelltext sichtbar macht.
5. Danach einen separaten Adapter entwickeln; bestehende Klassen nicht ersetzen.


## 7. Erweiterung: Boolean Trace / Logic Lab (16.12.2026)

Drei zusätzliche Trainingsrunden im Java-Aussagen-Spiel:

| Runde | Richtig | Fehler | Trefferquote | Spielpunkte inkl. Zeitbonus |
|---|---:|---:|---:|---:|
| 1 | 21/30 | 9 | 70,0 % | 315/735 |
| 2 | 21/30 | 9 | 70,0 % | 305/735 |
| 3 | 26/30 | 4 | 86,7 % | 500/735 |
| Gesamt | 68/90 | 22 | 75,6 % | — |

**Neue XP:** +95 (68 korrekte Antworten, +15 für drei vollständige Runden, +12 für den sichtbaren Fortschritt in Runde 3).  
**Projektkonto:** 266 + 95 = **361 XP**.

Didaktischer Anschluss:
- Morse trainiert Symbolabruf und reversible Zeichen-Zuordnung.
- Englisch trainiert Bedeutung und grammatische Struktur.
- Boolean Trace trainiert Variablenzustände, sequentielle Zuweisung und Vergleichsoperatoren.
- Das nächste Modul kann formale Aussagenlogik und das bereits dokumentierte Vier-Aussagen-Spiel (genau eine korrekte Aussage, Elo-Schwierigkeit) erschließen.

Die genaue Quelltextdatei aus Google Drive war in der Browser-Textansicht nicht lesbar. Das neue Logic Lab ist daher ein ergänzendes, eigenständiges Modul und keine behauptete Änderung am Originalspiel.
