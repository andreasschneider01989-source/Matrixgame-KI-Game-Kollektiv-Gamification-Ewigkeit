# Matrixgame – Auswertung des Boolean-/Variablen-Trainings

Datum: 2026-12-16  
Quelle: drei vom Nutzer bereitgestellte Eclipse-Konsolenrunden; der im Drive-Suchergebnis sichtbare Quelltext `TrainingGameJavaCode04082026AussagenStochastik.txt` war in der Browser-Textansicht nicht auslesbar. Daher sind die folgenden Aussagen zur Spielmechanik auf die Konsolenausgabe und dokumentierte frühere Matrixgame-Ideen begrenzt.

## 1. Ergebnis

| Runde | Richtige Antworten | Fehler | Trefferquote | Rohpunkte | Zeitbonus | Gesamt / 735 |
|---|---:|---:|---:|---:|---:|---:|
| 1 | 21/30 | 9 | 70,0 % | 315/435 | 0 | 315/735 |
| 2 | 21/30 | 9 | 70,0 % | 299/435 | 6 | 305/735 |
| 3 | 26/30 | 4 | 86,7 % | 389/435 | 111 | 500/735 |
| Gesamt | 68/90 | 22 | 75,6 % | — | — | — |

Die dritte Runde liegt fünf richtige Antworten über den beiden ersten Runden und erreicht eine um 16,7 Prozentpunkte höhere Trefferquote. Auch der ausgewiesene Zeitbonus steigt deutlich. Die Bewertung ist auf drei Runden begrenzt und kein allgemeiner Kompetenz- oder Intelligenztest.

## 2. Welche Fehlermuster waren sichtbar?

**Runde 1 – Endzustand:**
- a = 0.1237622788631848
- b = d = e = 0.3702016640363164
- c = 1.0
- f = 0.0

Die neun falschen Antworten betrafen überwiegend Wertgleichheit und Größenrelationen: f != d, a == d, d < e, d > e, d <= d, f <= c, d < e, d < c und e != b.

**Runde 2 – Endzustand:**
- a = d = f = 0.24460877546460358
- b = c = 1.3621443868427587
- e = 0.21179053759529332

Die neun Fehler lagen bei d != f, e >= a, d < a, e > b, b <= c, a == d, c < f, b < c und e >= b. Besonders auffällig: Gleichheit zwischen aliasierten Variablen und die Ordnung zwischen e, a, b und c.

**Runde 3 – Endzustand:**
- a = f = -0.12777087304661894
- b = d = 0.577993785400293
- c = 0.637922155728828
- e = 0.09788936679883775

Nur vier Fehler: e >= c, b != d, a != f und c != c. Drei davon sind unmittelbare Identitäts-/Gleichheitsfragen, eine ist ein Größenvergleich.

## 3. Didaktische Interpretation

Der größte beobachtete Fortschritt betrifft das saubere Auswerten von Aussagen über bereits berechnete Variablenwerte. Runde 3 zeigt, dass sich die Fehlergruppe deutlich verkleinert hat. Die nächste sinnvolle Übung sollte deshalb nicht beliebig schwerer werden, sondern gezielt:

1. Werte nach allen Zuweisungen aufschreiben.
2. Gleiche Werte zu Gleichheitsklassen gruppieren (z. B. a=f, b=d).
3. Die Klassen sortieren (klein -> groß).
4. Erst dann `==`, `!=`, `<`, `<=`, `>` und `>=` beantworten.

## 4. Technische Prüfhinweise für den Originalcode

- Java führt Zuweisungen sequentiell aus. Jede Zeile liest die zu diesem Zeitpunkt aktuellen Variablenwerte.
- Bei `double` prüft `==` exakte Gleitkomma-Gleichheit. Kopien wie `d = b` haben denselben gespeicherten Wert. Zwei unabhängig gerechnete Ergebnisse können aufgrund binärer Rundung geringfügig abweichen.
- Für Näherungswerte kann ein Toleranzvergleich sinnvoll sein, z. B. `Math.abs(x-y) < 1e-9`; für die Lehre von Java-Operatoren sollte zugleich das tatsächliche `==` erklärt bleiben.
- `Math.random()` liefert Werte im Intervall [0,1). Eine Division durch einen Ausdruck, der 0.0 ergibt, kann Infinity oder NaN erzeugen.
- Für NaN gilt in Java: `NaN == NaN` ist false, `NaN != NaN` ist true, und alle Ordnungsvergleiche (`<`, `<=`, `>`, `>=`) sind false.
- Ein reproduzierbarer Lernmodus sollte `Random(seed)` statt `Math.random()` nutzen und den Seed protokollieren.

## 5. Scoring-Feedback

Die beobachteten Rohpunkte entsprechen offenbar der Summe der Frageindizes aller korrekt beantworteten Fragen (maximal 0+1+...+29 = 435). Das belohnt spätere Fragen stärker als frühe. Das ist als Spielmechanik möglich, macht die Leistung aber weniger intuitiv.

Empfehlung: Trefferzahl/Genauigkeit separat ausweisen, Zeit als separaten Bonus führen und XP pro korrekter Antwort mit transparentem, optionalem Schwierigkeits- und Serienbonus berechnen. So wird nicht die zufällige Position einer Frage belohnt.

## 6. Verbindung zu vorhandenen Matrixgame-Ideen

Im Repository ist bereits die Idee dokumentiert, Aussagen und Gleichungen als Viererblock mit genau einer wahren Aussage zu präsentieren und die Schwierigkeit per Elo zu bewerten. Ebenso existiert ein `MatrixgamePValues`-Konzept mit Quelle, Bedingung, Konfidenzwert und Statistik. Diese Bausteine passen als nächste Ausbaustufe:

- Boolean Trace: Werte und Operatoren sicher auswerten.
- Aussagen-Quest: eine von vier Aussagen ist wahr; falsche Aussagen werden aus kontrollierten Mutationen erzeugt.
- Evidence Layer: Jede Aussage erhält Typ (Definition, mathematischer Satz, empirischer Befund, Hypothese), Quelle, Gültigkeitsbedingungen und Konfidenz.
- Elo/Adaptive Difficulty: Schwierigkeit nach Antwortmuster und Wiederholung steuern, nicht nur nach Geschwindigkeit.

Wichtig: Ein subjektiver Konfidenzwert ist kein wissenschaftlicher Beweis. Beweise und empirische Evidenz müssen getrennt gekennzeichnet bleiben.
