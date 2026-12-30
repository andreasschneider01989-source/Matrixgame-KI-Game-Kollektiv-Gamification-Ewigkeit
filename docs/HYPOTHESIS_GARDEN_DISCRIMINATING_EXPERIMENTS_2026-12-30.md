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

## Fallstudie: Erdgestalt durch mehrere unabhängige Beobachtungswege

Dein Vorschlag ergänzt die Schattenmessung durch die Beobachtung eines Schiffes am Horizont. Das ist eine qualitative geometrische Prüfung:

- Entfernt sich ein Schiff, verschwindet bei klarer Sicht typischerweise zuerst der Rumpf; Mast und Segel bleiben länger sichtbar.
- Nähert es sich, werden die oberen Teile zuerst sichtbar und danach der Rumpf.
- Ein höherer Beobachtungspunkt erweitert den geometrischen Horizont und kann wieder mehr vom Rumpf sichtbar machen.

Die NASA-Erklärung und das OpenStax-Astronomiekapitel beschreiben diesen Effekt. Die geometrische Horizontentfernung ohne Refraktion folgt aus der Tangentialgeometrie:
\[
d=\sqrt{2Rh+h^2}\approx\sqrt{2Rh}\approx3.57\sqrt{h}\;\text{km},
\]
mit Erd-Radius \(R\), Augenhöhe \(h\) in Metern und \(h\ll R\). Atmosphärische Refraktion kann den optischen Horizont verändern; Wellengang, Dunst und Objektgröße müssen als Störgrößen protokolliert werden.

### Evidenz-Mosaik

1. **Schiff am Horizont:** qualitative Beobachtung der vertikalen Abschattung.
2. **Beobachterhöhe variieren:** testet die vorhergesagte Abhängigkeit des Horizonts von der Augenhöhe.
3. **Zwei-Orte-Schattenmessung:** verbindet Winkelunterschied und bekannte Nord-Süd-Distanz. Eratosthenes nutzte diese Geometrie zur Schätzung des Erdumfangs.
4. **Sternhöhen an verschiedenen Breitengraden:** prüft eine weitere, astronomische Ortsabhängigkeit.
5. **Mondfinsternis:** die Form des Erdschattens auf dem Mond liefert eine zusätzliche geometrische Beobachtung.

Die Messwege sind komplementär, aber nicht automatisch statistisch unabhängig. Eine gemeinsame Auswertung muss geteilte Störfaktoren, Messunsicherheiten und Modellannahmen berücksichtigen. Ein einzelner Test widerlegt nicht sämtliche denkbaren Alternativmodelle; er prüft die konkret vorab spezifizierten Vorhersagen.

**Quellen für die Fallstudie:**
- NASA, *The Round Earth and Christopher Columbus*: https://cdaweb.gsfc.nasa.gov/pub/documents/archived_websites/pwg.gsfc.nasa.gov/stargaze/Scolumb.htm
- OpenStax / Physics LibreTexts, *Ancient Astronomy*: https://phys.libretexts.org/Bookshelves/Astronomy__Cosmology/Astronomy_2e_(OpenStax)/02%3A_Observing_the_Sky_-_The_Birth_of_Astronomy/2.03%3A_Ancient_Astronomy
- San Diego State University, *Distance to the Horizon*: https://aty.sdsu.edu/explain/atmos_refr/horizon.html
- Eratosthenes Experiment: https://eratosthenes.ea.gr/eratosthenes/
- Smithsonian, *Measurement of the Earth (Eratosthenes)*: https://www.si.edu/object/nmah_694634

Eine maschinenlesbare Forschungsdesign-Datei liegt unter `research/inbox/2026-12-30-earth-shape-discriminating-observations.json`. Ihr Status ist ausdrücklich `DESIGN_ONLY`, nicht `OBSERVED`.
