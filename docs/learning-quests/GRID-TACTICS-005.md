# GRID-TACTICS-005 — The Thinking Trace: messen statt vermuten

**Version:** Grid Tactics AI Lab v0.5 → v0.6  
**Typ:** freiwillige Forschungs- und Verbesserungsquest

## Ausgangsproblem

In v0.4 wirkte die KI trotz erhöhter Suchtiefe und Zeitlimits sehr schnell. Zwei Dinge müssen getrennt werden:

1. **Bedienungsfalle in v0.4:** Die alten Seitenpanel-Felder für Suchtiefe und Zeitbudget wurden nur von den Profil-Benchmarks verwendet. Die normale Partie las separate Einstellungen aus den Menüs Blau und Rot. Wer nur die Benchmark-Felder veränderte, änderte damit nicht die Live-Suche.
2. **Algorithmische Semantik:** Das Zeitbudget ist ein Höchstwert, keine Mindestdenkzeit. Iterative Vertiefung beendet die Suche, sobald die konfigurierte Tiefe vollständig untersucht wurde. Wenn das schnell gelingt, gibt die KI vor Ablauf des Zeitbudgets einen Zug aus.

Ein schneller Zug ist daher weder ein Beleg für besonders starke Analyse noch automatisch ein Beleg für einen Defekt.

## Änderung in v0.5

- Die tatsächlichen Einstellungen für Blau und Rot sind direkt im Seitenpanel sichtbar und werden von der laufenden Partie verwendet.
- Benchmark-Einstellungen sind klar getrennt beschriftet.
- Pro KI-Zug zeigt das Suchprotokoll die erreichte/maximale Tiefe, den tatsächlichen Zeitverbrauch, das Zeitbudget, Wurzel-Verzweigung, Knoten, Blattbewertungen, Prunes, Knoten pro Sekunde und den Stoppgrund.
- Die maximale Suchbegrenzung ist auf 32 Teamaktivierungen angehoben.
- Es wird keine künstliche Mindestwartezeit eingeführt: Verzögerung ist kein Qualitätsgewinn.

## Reproduzierbares Experiment

1. Verwende dieselbe Startstellung und dieselbe Farbe.
2. Stelle für beide Teams Controller, Strategie, Tiefe und Zeitbudget getrennt ein.
3. Spiele dieselbe Stellung mehrfach mit kontrollierten Parametern.
4. Notiere für jeden KI-Zug Tiefe, Zeit, Wurzelzüge, Knoten, Prunes, Stoppgrund und gewählte Aktion.
5. Vergleiche zuerst nur eine Variable: zum Beispiel Tiefe 4/8/12/16 bei identischem Zeitbudget.
6. Danach vergleiche Zeitbudgets bei gleicher Tiefengrenze.
7. Beurteile Qualität durch identische Positionen, Farbtausch und mehrere Partien – nicht allein durch längere Denkzeit.

## Nächste algorithmische Forschungsaufgaben

**A. Transposition Table**
- Zustände über einen vollständigen regelrelevanten Schlüssel identifizieren.
- Einträge mit Suchtiefe, Score, Exact/Lower/Upper-Bound und bevorzugter Aktion speichern.
- Repetition-Historie in den Suchschlüssel einbeziehen, damit Remisregeln korrekt bleiben.
- Trefferquote und gesparte Knoten zählen.

**B. Principal Variation**
- Die beste untersuchte Zugfolge je abgeschlossener Iteration anzeigen.
- Nachvollziehbar machen, welche Antwortzüge die Bewertung bestimmen.

**C. Taktische Erweiterung**
- Eine begrenzte Quiescence-/Capture-Extension untersuchen, damit die Suche nicht genau an einer offenen Schlagabtausch-Stellung abbricht.
- Maximale Erweiterungstiefe und Zeitlimit strikt begrenzen.

**D. Evaluation statt bloßer Rechenzeit**
- Königssicherheit, erzwungene Drohungen, freie Felder, Mobilität und Unit-Verluste auf festen Teststellungen gewichten.
- Profile auf getrennten Trainings- und Holdout-Stellungen vergleichen.
- Heuristikwerte nicht als Gewinnwahrscheinlichkeit ausgeben.

**E. Qualitätssicherung**
- KI gegen feste Referenzpositionen und deterministische Baselines testen.
- Farbgetauschte Matches, mehrere Seeds und Fehler-/Regressionstests verwenden.
- Knoten, Zeit und erreichte Tiefe getrennt von Spielqualität berichten.

## Grenzen und Architektur

Das Spiel bleibt ein Zwei-Team-Spiel. Individuelle Darstellungsfarben erzeugen keine neuen logischen Teams. Der Erhaltungs-Ledger bleibt ein dimensionsloses Buchungsmodell, keine vollständige Mechanik. Echte Mehrteam-Zugfolge, Max-n/Paranoid Search, Impuls, kinetische Energie und Wechselwirkungsgesetze sind eigenständige spätere Arbeitspakete.

## Keine Strafwertung

Schnelle KI-Züge, verlorene Partien, Fehler oder Pausen sind keine Niederlage der Quest. Jeder reproduzierbare Befund ist ein Fortschritt im Verständnis des Systems.
