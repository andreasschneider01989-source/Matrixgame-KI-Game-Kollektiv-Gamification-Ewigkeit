# Matrixgame Logic Lab

Eigenständiges, additives Java-Modul für Java 17+ / Eclipse. Es ersetzt keine vorhandenen Trainingsspiele.

## Start
1. In Eclipse ein Java-Projekt anlegen.
2. `src/MatrixgameLogicLab.java` in den Source-Ordner kopieren.
3. `MatrixgameLogicLab` als Java Application starten.
4. Für den Selbsttest als Programmargument `--self-test` eintragen.

## Lernmodule
- Geführte Spur: Zuweisungen werden Schritt für Schritt ausgewertet.
- Boolean-Quiz: sechs Variablen, Vergleichsoperatoren und direkte Rückmeldung.
- double-Lektion: `==`, Kopien, Rundung, Division durch null und NaN.

## Designprinzip
Genauigkeit, Bearbeitungszeit und XP werden getrennt angezeigt. Die XP hängen nicht vom zufälligen Platz einer Frage ab. Die Zufallswerte sind für das Kopfrechnen auf Hundertstel begrenzt; identische Variablenwerte sind bewusst enthalten, damit `==` und `!=` tatsächlich geübt werden.

## Integration
Der vorhandene Morse-/Language-Loop-Trainer bleibt eigenständig. Dieses Modul baut die nächste Lernstufe auf: Zeichen und Sprache -> Variablen und Werte -> boolesche Aussagen -> formale Aussagenlogik -> Stochastik -> wissenschaftlich geprüfte Multiple-Choice-Quests -> später LUMINI.
