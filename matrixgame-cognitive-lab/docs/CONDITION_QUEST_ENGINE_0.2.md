# Condition Quest Engine 0.2 — Regelmodell und Scoring-Vertrag

**Status:** implementierter Referenzkern mit Sudoku-Adapter; JSON-Ladeprogramm und frei editierbarer Rule-Editor sind Folgeschritte.

## 1. Kernmodell

Ein Spielzustand wird als unveränderlicher GameSnapshot übergeben. Er enthält:
- turnIndex: streng steigender Aktionszähler,
- elapsedMillis: monotone verstrichene Zeit,
- facts: Map mit Boolean-, Number- oder String-Werten.

Der Domänenadapter ist für die Bedeutung der Fakten verantwortlich. Beispiele:
- sudoku.row.4.solved = true
- sudoku.boxViolations = 2
- physics.massResidualAbs = 0.000001
- strategy.supplySecure = true

Der Engine-Kern kennt keine fachliche Bedeutung dieser Fakten. Er wertet nur die deklarierten Regeln aus.

## 2. Bedingungen als Logikbaum

Die Bedingungssprache unterstützt:
- atomare Vergleiche: EXISTS, NOT_EXISTS, EQ, NE, GT, GTE, LT, LTE,
- ALL: alle Teilbedingungen müssen wahr sein,
- ANY: mindestens eine Teilbedingung muss wahr sein,
- NOT: negiert eine Teilbedingung.

So können Listen von Aussagen für Sudoku, Brettspiele, Ressourcenmodelle und Simulationen gleichartig aufgebaut werden.

## 3. Regeldefinition

Jede Regel enthält:
- eindeutige ID,
- lesbare Beschreibung,
- logische condition,
- pointsPerTrigger (positiv oder negativ),
- severity (INFO, MINOR, MAJOR, CRITICAL),
- fundamental (Kennzeichnung einer fundamentalen Invariante),
- triggerMode,
- maxTriggers zur Begrenzung wiederholter Auszahlungen.

Aktuelle Trigger-Modi:

### RISING_EDGE

Eine Regel löst Punkte aus, wenn ihre Bedingung von false auf true wechselt. Ein einmaliges Erfolgserlebnis kann so nur einmal pro Session belohnt werden. Das verhindert, dass ein bereits gelöstes Feld oder eine bereits abgeschlossene Quest durch bloßes Wiederholen unbegrenzt Punkte erzeugt.

### COUNT_INCREASE

Eine Regel löst für jede ganzzahlige Erhöhung eines benannten Zählers Punkte aus. Das ist für Sammelevents, Fortschrittswerte oder Konfliktzähler geeignet. Ein Maximalwert begrenzt die Zahl der Aktivierungen.

## 4. Punkteformel und Undo

Für eine Aktion gilt:

Score_neu = Score_alt + Summe(pointsPerTrigger_r × ausgelösteTrigger_r)

Eine Aktion kann gleichzeitig mehrere Regeln erfüllen oder verletzen. Deshalb können mehrere positive und negative Ereignisse im selben Schritt entstehen. Das Ereignisprotokoll speichert Regel-ID, Beschreibung, Schweregrad, Fundamental-Kennzeichnung, Trigger-Anzahl und Punkteänderung.

Undo stellt exakt den vorigen Spielzustand, die vorherige Aktivierungszahl, den Score und das Ereignisprotokoll wieder her. **Die Zeit läuft weiter.** Nach Ablauf der Rundenzeit werden neue Spielzüge abgelehnt.

Das fundamental-Flag ist eine Review-/Anzeigeinformation und verstärkt nicht automatisch die Physik. Ein Regelverstoß erhält seinen expliziten negativen Punktwert. Ein späterer ActionGuard könnte bestimmte Aktionen vor Anwendung ablehnen; dieser Mechanismus ist in 0.2 noch nicht implementiert.

## 5. Sudoku-Beispiel

Die aktuelle Sudoku-Scoring-Regelbasis verwendet:

| Bedingung | Punkte | Grenzwert |
|---|---:|---|
| Korrekte Zahl in einer freien Zelle | +1 | einmal pro Zelle |
| Korrekt gelöste Reihe | +4 | einmal pro Reihe |
| Korrekt gelöste Spalte | +4 | einmal pro Spalte |
| Korrekt gelöstes 3×3-Quadrat | +5 | einmal pro Quadrat |
| Komplettes korrektes Sudoku | +30 | einmal pro Session |
| Falscher Eintrag | −2 | einmal pro Zelle |
| Doppelpaar in Reihe | −3 | pro neuer Konfliktzählung |
| Doppelpaar in Spalte | −3 | pro neuer Konfliktzählung |
| Doppelpaar im 3×3-Quadrat | −4 | pro neuer Konfliktzählung |

Die Testpartie ist auf fünf Minuten begrenzt. Die bekannte Lösung dient der Trainingsvalidierung. Der Adapter belohnt keine bloß gefüllten Felder, sondern nur korrekte Einträge.

## 6. Physik- und Simulationsbeispiel

ConditionRulePresets.physicsConservation(massTolerance, energyTolerance) definiert zwei FUNDAMENTAL-Regeln:
- physics.massResidualAbs > massTolerance → −50 Punkte,
- physics.energyResidualAbs > energyTolerance → −40 Punkte.

Die Fakten müssen vom jeweiligen Physikadapter mit konsistenten Einheiten und nachvollziehbaren Bilanzdefinitionen berechnet werden. Das Regelpreset selbst beweist keine Massenerhaltung oder Energieerhaltung; es bewertet lediglich die übergebenen Residuen.

Weitere geeignete Fakten können etwa sein:
- kollisionsbedingte Impulsresiduen,
- Ressourcenbilanz,
- verletzte Bau- oder Bewegungsbedingungen,
- erfüllte Quest-Abhängigkeiten,
- Sicherheit von Versorgungspfaden,
- Strategie- oder Kooperationsziele.

## 7. Schutz vor Punkt-Arbitrage

- RISING_EDGE plus maxTriggers begrenzt wiederholbare Milestone-Belohnungen.
- COUNT_INCREASE besitzt ein Aktivierungslimit.
- Wiederholte Regelverletzungen können weiter bestraft werden, sind aber ebenfalls begrenzt.
- Undo nimmt Score und Events des letzten Zugs zurück, nicht die Zeit.
- Highscores werden im Desktop-Prototyp ausschließlich lokal als JSONL gespeichert.
- Es gibt keinen Netzwerk-Upload und keine automatische Veröffentlichung von Spielernamen.

## 8. Implementierungsstand und nächste Erweiterungen

**Implementiert:** generischer Snapshot-Vertrag, Logikbaum, gewichtete Regeln, zwei Trigger-Modi, Aktivierungslimits, Score-Ledger, monotone Zeit, Undo, Zeitablauf, Sudoku-Adapter, Fundamental-Conservation-Preset, lokale Highscore-Ablage.

**Noch offen:** JSON-Ruleset laden, visueller Regel-Editor, 2D-Grid-Adapter außerhalb Sudoku, ActionGuard/Veto-Modus, persistente Highscore-Tabelle mit Sortierung, mehrere Spielvarianten und ein Adapter für Infinity Canvas.

Die Erweiterungen sollten jeweils durch kleine, deterministische Tests ergänzt werden. Änderungen an realen Simulationsregeln benötigen zusätzlich domänenspezifische Validierung.
