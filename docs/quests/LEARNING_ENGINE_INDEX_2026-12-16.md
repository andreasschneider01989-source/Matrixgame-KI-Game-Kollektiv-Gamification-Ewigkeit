# Matrixgame Learning Engine – Quest Index

**Stand:** 2026-12-16  
**Entwicklungszweig:** `feature/matrixgame-logic-loop-2026-12-16`  
**Prinzip:** Preserve → Recover → Verify → Improve → Evolve

## Verbundene Module

| Modul | Lernziel | Nachweis / Status |
|---|---|---|
| Morse / Language Loop | Symbole in beide Richtungen codieren und decodieren | 106/109 richtige Antworten (97,25 %) |
| English Micro-Lesson | Satzstellung, Bedeutung und Übersetzung | vorbereitet; nächster kompakter Lernschritt |
| ASCII / Unicode / UTF-8 | Zeichensatz, Codepoint und Bytecodierung unterscheiden | Demonstrator implementiert |
| Boolean Trace / Logic Lab | Zuweisungsfolge, Variablenzustände und Vergleiche | 68/90 richtig (75,6 %); Runde 3: 86,7 % |
| Aussagen-Quest / P-Values | geprüfte Aussagen, Begründungen, Quellen, Bedingungen und adaptive Schwierigkeit | nächster Architektur-Schritt |
| LUMINI Bridge | eigene Zeichen- und Zahlenregeln anschließen | wartet auf Sichtung des aktuellen Original-Quelltexts |

## XP-Protokoll

- Vorheriger Lern-/Projektstand: 266 XP.
- Boolean-Training: +95 XP.
- **Neuer dokumentierter Stand: 361 XP.**

XP sind spielerische Projektpunkte, keine psychologische oder klinische Messgröße.

## Architekturregel

Die Module bleiben eigenständig und werden über gemeinsame Datenformate und Quest-Metadaten verbunden. Bestehende Java-Spiele werden nicht überschrieben. Vor jeder Integration: Original sichern, Quelltext lesen, Verhalten testen und erst dann Adapter ergänzen.

## Nächste Ausbaustufe

1. Variablen-Zuweisungen als nachvollziehbaren State-Trace protokollieren.
2. Boolesche Operatoren `AND`, `OR`, `NOT`, `XOR` ergänzen.
3. Aus kontrollierten Mutationen Viererblöcke mit genau einer wahren Aussage generieren.
4. Jede Aussage mit Evidenztyp, Quelle, Gültigkeitsbedingung und Begründung annotieren.
5. Schwierigkeit adaptiv über ein transparentes Elo-/Mastery-Modell anpassen.
6. Erst nach überprüfter Spezifikation LUMINI an den Sprach- und Encoding-Loop anbinden.
