# Hypothesen-Garten – trennscharfe Experimente im Matrixgame

**Status:** Protokoll- und Questentwurf; keine neue Laufzeit-Engine.  
**Issue:** #346 · **Vorgänger:** Episode-1-Research-Pipeline / PR #345.

## Kernidee

Wenn mehrere Modelle dieselben bisherigen Beobachtungen erklären, ist die nächste gute Messung nicht einfach „mehr Daten“. Gesucht wird eine Messung, bei der die Modelle vorab möglichst unterschiedliche, quantitative und überprüfbare Vorhersagen machen.

Das Ziel ist nicht, künstlich einen Widerspruch zu erzeugen. Das Ziel ist, eine faire Beobachtung zu wählen, die zwischen Modellen unterscheiden kann. Ein unerwartetes Ergebnis ist zunächst eine Diskrepanz; es wird nicht ohne Prüfung der Messkette automatisch zum endgültigen Todesurteil für ein Modell.

## Matrixgame-Verbindung: gefundene Prinzipien aus dem eigenen Archiv

1. **KnowledgeGap:** Frühere Notizen unterscheiden simulierten/latenten Zustand von öffentlich bekanntem Zustand. Die Lücke ist nur dann empirisch interpretierbar, wenn der latente Zustand unabhängig messbar oder belastbar schätzbar ist. Für Wissenschaft übertragen wir das auf Modellvorhersage vs. Beobachtung.
2. **Contradiction Resolver:** Das Archiv formuliert die Schleife „Konflikt erkennen → Variable isolieren → Überbietungs-Lösung simulieren“. Hier ergänzen wir: Vorhersagen präzisieren → trennscharfe Messung wählen → Unsicherheit und Hilfsannahmen prüfen → Ergebnis replizieren → Modellversion aktualisieren.
3. **Guardian / Z9-Falsifikation:** Ein reproduzierter Gegenbefund ist ein Erfolg des Erkenntnisprozesses, kein persönliches oder spielerisches Versagen. Die ursprüngliche Vorhersage bleibt im Ledger erhalten.
4. **Evidenzklassen A–E:** Aussagen behalten ihren Status. Eine Hypothese wird nicht durch Wiederholung zum Fakt.
5. **Hogen / Phi_Game:** Stabilität, Adaptabilität, Konnektivität und Joy können die Qualität der Lernumgebung beschreiben. Die Phi-Formel ist eine projektinterne Heuristik, keine validierte wissenschaftliche Gütefunktion und darf empirische Evidenz nicht ersetzen.

## Wissenschaftliche Arbeitsfolge

1. **Problem und Modelle:** Formuliere die konkurrierenden Erklärungen samt Geltungsbereich und Hilfsannahmen.
2. **Vorhersagen:** Leite für jede mögliche Messung erwartete Werte oder Verteilungen ab, nicht nur verbale Richtungen.
3. **Trennschärfe:** Bevorzuge eine Messung, bei der die Vorhersageverteilungen wenig überlappen. Berücksichtige Messfehler, Kosten, ethische Vertretbarkeit und Durchführbarkeit.
4. **Vorregistrierung:** Fixiere primäre Messgröße, Protokoll, Ausschlusskriterien, Analyse, Unsicherheitsbehandlung und Entscheidungsregel vor der Datensicht.
5. **Messung und Kalibrierung:** Dokumentiere Instrument, Kalibrierung, Stichprobe, Datenherkunft und mögliche Störgrößen.
6. **Diagnose:** Bei Diskrepanz prüfe zuerst Datenintegrität, Instrument, Ausführung, Randbedingungen und Hilfsannahmen.
7. **Replikation und Revision:** Ein robuster, reproduzierter Gegenbefund kann eine Hypothese falsifizieren oder ihren Geltungsbereich einschränken. Versioniere jede Revision und leite eine neue, riskante Vorhersage ab.

## Nützliche mathematische Form

Für Modell (M_i), Messdesign (d) und mögliche Beobachtung (y) betrachten wir die prädiktive Verteilung (p(y\mid M_i,d,D)), wobei (D) die bisherigen Daten bezeichnet.

Ein Design ist informativ, wenn die Modelle unterschiedliche Verteilungen erwarten. Ein mögliches formales Ziel ist der erwartete Informationsgewinn:
[
\operatorname{EIG}(d)=\mathbb{E}_{y\sim p(y\mid d,D)}
\left[\operatorname{KL}\left(p(M\mid y,d,D)\;\|\;p(M\mid D)\right)\right].
]
Das ist eine optionale Bayesianische Formalisierung, keine Pflichtformel. Alternativ kann man erwartete Trennschärfe, Power, Kosten und Robustheit vergleichen. Ein hoher Informationsgewinn unter falschen Modellannahmen ist kein Erkenntnisgewinn; deshalb gehören Sensitivitätsanalysen und Modellkritik dazu.

## Quest und Spielregeln

Vier Szenen trainieren Testwahl, Vorregistrierung, Diagnose von Diskrepanzen und transparente Revision. Maximal 20 Punkte: Genauigkeit 10, Begründung 4, Evidenzhygiene 3, Transfer 3. Keine Geschwindigkeitsboni und keine Strafpunkte für Unsicherheit, Hinweise, Pausen oder falsifizierte Hypothesen.

## Anschluss an die Physik-Playlist

Episode 1 beschreibt den wissenschaftlichen Zyklus aus Beobachtung, Modellbildung, Vorhersage, unterscheidendem Test und Revision. Diese Quest operationalisiert genau diesen Übergang. Für Episode 2 (Erde: Scheibe oder Kugel? Aristoteles, Aristarch und Eratosthenes) können wir historische Messideen als konkrete Fälle nachbauen: Welche Beobachtung trennt flache Erde und Kugelmodell, welche Zusatzannahmen sind nötig, und welche Messung ist am robustesten?

## Grenzen

- Ein Modell kann außerhalb seines Geltungsbereichs scheitern, ohne innerhalb seines Geltungsbereichs nutzlos zu sein.
- Ein Test kann mehrere Hilfsannahmen zugleich prüfen; ein einzelner Gegenbefund identifiziert nicht automatisch, welche Annahme falsch ist.
- „Modelle unterscheiden“ ist nicht dasselbe wie „ein Modell beweisen“.
- Simulierte Daten testen die Implementierung und Logik eines Modells, nicht unmittelbar die Natur.
- Öffentliche Quest-Punkte sind didaktische Rückmeldung, keine wissenschaftliche Qualitätsmetrik.

## Status und nächste technische Schritte

Schema und Questdaten sind Dokumentation. Ein Validator, ein EIG-Rechner, ein Agenten-Orchestrator oder eine Messdatenpipeline sind noch nicht implementiert. Diese Aufgaben bleiben getrennt und werden erst nach Tests und Prioritätsprüfung angegangen.
