# Matrixgame Language Loop Trainer

Ein eigenständiges, abhängigkeitfreies Begleitmodul für Java 17+ (getestet; Zielumgebung Java 22/Eclipse).

## Start in Eclipse

1. Neue Java-Klasse `LanguageLoopTrainer` erstellen.
2. Inhalt aus `src/LanguageLoopTrainer.java` einfügen.
3. Als Java Application ausführen.
4. Für den Selbsttest als Programmargument `--self-test` eintragen.

## Menüs

- Morse-Lernkarte
- Morse-Quiz in beiden Richtungen
- Englisch-Mikrolektion zur Satzstellung
- ASCII-/Unicode-/UTF-8-Demonstration
- Text codieren und Morse decodieren

## Didaktische Reihenfolge

1. Morse-Grundalphabet wiederholen und Zeichen sicher abrufen.
2. Deutsche Erweiterungen als eigenen Zusatz lernen (Ä, Ö, Ü, ß, CH).
3. Übersetzungsrichtung wechseln: Text → Morse und Morse → Text.
4. Englisch anhand von Bedeutung und Satzstruktur üben.
5. ASCII, Unicode-Codepoints und UTF-8-Bytes unterscheiden.
6. Erst nach Sichtung des aktuellen persönlichen LUMINI-Quelltexts einen Adapter entwickeln.

## Integrationshinweis

Dieses Modul ersetzt keinen vorhandenen Morse- oder LUMINI-Code. Es ist absichtlich separat, damit bestehende Eclipse-Projekte erhalten bleiben. LUMINI wird nicht geraten oder stillschweigend neu definiert: Der Adapter folgt erst, wenn die aktuelle Quellklasse und ihr Zeichensatz zuverlässig vorliegen.

## Technische Hinweise

- Internationales Morse-Grundalphabet, Ziffern und gebräuchliche Satzzeichen.
- Deutsche Erweiterungen sind als Zusatz gekennzeichnet; deren Interpretation muss mit dem jeweiligen Empfänger/Lehrsystem abgestimmt werden.
- ASCII: 7-Bit-Zeichensatz (128 Positionen).
- Unicode: Codepoints; UTF-8: variable Byte-Codierung.
- Keine externen Bibliotheken.
