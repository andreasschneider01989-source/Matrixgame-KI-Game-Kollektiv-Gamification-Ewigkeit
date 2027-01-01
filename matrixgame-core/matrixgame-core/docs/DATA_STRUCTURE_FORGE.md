# Datenstruktur-Schmiede – erster Java-Baustein

**Datum:** 29. Dezember 2026  
**Status:** Implementierter Prototyp mit lokalen Selbsttests; Review und CI bleiben Teil des Pull Requests.  
**Modul:** Matrix Core 2.0 · Java 21 · keine externen Abhängigkeiten

## Lernziel

Ein kleiner, verständlicher Wissensindex zeigt, wie Datenstrukturen die Suche, Aktualisierung und Konsistenz eines Systems beeinflussen. Die Schmiede ist ein Einstieg in die spätere Wissensschicht – keine neue Datenbank und kein zweiter Matrixgame-Kern.

## Datenmodell

- **KnowledgeRecord:** unveränderlicher Datensatz mit stabiler ID, bestehendem Claim-Objekt und normalisierten Tags.
- **KnowledgeForge:** ein In-Memory-Index, der Einträge hinzufügen, nach ID/Status/Tag finden und entfernen kann.
- **KnowledgeForgeDemo:** synthetisches Beispiel ohne persönliche Daten.
- **KnowledgeForgeSelfCheck:** ausführbare Tests ohne Testbibliothek.

## Warum diese Datenstrukturen?

| Struktur | Einsatz | Zweck |
|---|---|---|
| LinkedHashMap | Primärspeicher nach ID | schnelle durchschnittliche ID-Suche und stabile Einfügereihenfolge |
| EnumMap + LinkedHashSet | Statusindex | effizienter Zugriff auf die kleine feste PAL-Statusmenge |
| LinkedHashMap + LinkedHashSet | Tagindex | findet passende IDs ohne alle Datensätze zu durchsuchen |
| LinkedHashSet | Indexwerte | eindeutige IDs und reproduzierbare Trefferreihenfolge |

Die Hash-basierten Operationen haben im üblichen Fall durchschnittliche O(1)-Kosten für einzelne Schlüsseloperationen. Eine Status- oder Tagabfrage benötigt O(k) zum Auflösen von k Treffern. Der Preis für die schnellere Suche ist zusätzlicher Speicher für die beiden Sekundärindizes.

## Verhalten und Schutzregeln

- IDs und Tags werden validiert; Tags werden kleingeschrieben und getrimmt.
- Doppelte IDs werden abgelehnt.
- Datensätze und Tagmengen sind unveränderlich.
- Entfernen bereinigt Primärspeicher und beide Indizes.
- Suchergebnisse sind nicht veränderbare Kopien.
- Die vorhandene PAL-Aufzählung (FACT, MODEL, HYPOTHESIS, FICTION) wird wiederverwendet. Offene Fragen sind noch kein eigener PAL-Wert und werden nicht stillschweigend in eine dieser Klassen umgedeutet.

## Start und Test

Im Ordner matrixgame-core/matrixgame-core:

PowerShell:

~~~powershell
.\test.ps1
java -cp out matrixgame.knowledge.KnowledgeForgeDemo
~~~

Linux/macOS:

~~~bash
bash test.sh
java -cp out matrixgame.knowledge.KnowledgeForgeDemo
~~~

Die Selbsttests prüfen stabile ID-Suche, Status- und Tagindizes, Reihenfolge, Duplikatbehandlung, Entfernen, Eingabevalidierung und Schutz vor Änderungen über zurückgegebene Collections.

## Bewusste Grenzen

- Der Index lebt nur im Arbeitsspeicher; es gibt noch keine Dateispeicherung oder Datenbank.
- Keine Netzwerkzugriffe, Webcrawler, Embeddings oder KI-Ausführung.
- Keine automatische Bewertung von Menschen oder persönlichen Beziehungen.
- Das Demo verwendet nur synthetische Beispiele.
- Das Modul behauptet weder wissenschaftliche Validierung noch eine produktionsreife Wissensdatenbank.

## Nächste kleine Lernschritte

1. Laufzeiten mit 10, 1.000 und 100.000 synthetischen Datensätzen messen.
2. Lineare Suche gegen die Sekundärindizes vergleichen.
3. Einen optionalen Filter für mehrere Tags hinzufügen, erst nachdem die Semantik festgelegt und getestet ist.
4. Eine versionierte, portable JSON-Projektion entwerfen, ohne den In-Memory-Index zum zweiten kanonischen Datenspeicher zu machen.
