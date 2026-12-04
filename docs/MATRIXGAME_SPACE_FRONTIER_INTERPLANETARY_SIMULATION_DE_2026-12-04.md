# MATRIXGAME SPACE FRONTIER
## Von BoulderDash zur kooperativen interplanetaren Simulation

**Stand:** 04.12.2026  
**Modus:** STABLE FIRST · EXPLORATORY SECOND  
**Leitmotiv:** LET'S PLAY · LET'S BUILD · LET'S BE

## 1. Leitentscheidung

BoulderDash bleibt der spielbare Kern und didaktische Einstieg. Space Frontier wird kein paralleles Großprojekt, sondern eine additive Welt- und Missionsschicht: dieselben Grundideen (Raster, Einheiten, Ressourcen, Hindernisse, Regeln, Ticks, Ziele) werden schrittweise auf Satelliten, Rover, Orbitalstationen, Mond- und Marsmissionen übertragen.

Zuerst die letzte bekannte funktionierende BoulderDash/Grid-Evolution-Version wiederherstellen und sichern. Danach nur kleine, einzeln testbare Erweiterungen. Keine neue Engine, kein kostenpflichtiges Abo und keine komplizierte lokale Einrichtung als Voraussetzung.

## 2. Evidenz und Status

### Aus dem bereitgestellten WELT-Space-Videoauszug
Die Beschreibung kündigt eine Premiere am 06.12.2026 an. Zum Berichtsdatum 04.12.2026 liegt hier nur die vom Nutzer eingefügte Beschreibung samt Kapitelübersicht vor, nicht die vollständig geprüfte Dokumentation. Themen: Satellitenrevolution, Nanosatelliten und Konstellationen, kostengünstige Starts, Weltraumschrott, Weltraumrecht und kommerzielle Raumfahrt.

### Externe Recherche
- NASA: CubeSats nutzen standardisierte Baugrößen ab 1U = 10 × 10 × 10 cm; sie dienen Forschung, Technologieerprobung und verteilten Missionskonzepten. https://science.nasa.gov/svs/galleries/cubesats/
- NASA/JPL: Kleine Satelliten und Konstellationen eröffnen kostengünstige, verteilte Beobachtungs- und Forschungsoptionen. https://www.jpl.nasa.gov/topics/cubesats/
- NASA, 04.11.2026: Die veröffentlichte Artemis-Planung nennt einen Testflug 2027 und eine Mondlandemission 2028; Zeitpläne sind Planungen und können sich ändern. https://www.nasa.gov/missions/artemis/nasa-shares-plans-to-accelerate-artemis-return-to-moon/
- NASA Gateway: internationale Station im Mondorbit als geplante Plattform für Forschung, Mondmissionen und spätere Exploration. https://www.nasa.gov/mission/gateway/
- ESA Space Environment Report 2026: Weltraumschrott und langfristige Orbitalbelastung verschärfen sich; Prävention, End-of-Life-Entsorgung und aktive Entfernung werden benötigt. https://www.esa.int/articles/esa-space-environment-report-2026
- ESA Zero Debris Charter: gemeinsamer Rahmen zur Reduktion von neuem Weltraumschrott. https://blogs.esa.int/spacesafety-community/zero-debris/zero-debris-charter/
- NASA JPL Missions: Europa Clipper, Psyche und Deep Space Optical Communications sind Beispiele realer robotischer Exploration und Kommunikationstechnologie; Voyager-Sonden sind in den interstellaren Raum gelangt. https://www.nasa.gov/jet-propulsion-laboratory-current-missions/
- TU Delft / Acta Astronautica (2026): Raumsegel können interplanetare und langfristig interstellare Konzepte verbinden; zentrale technische Risiken sind unter anderem Lageregelung, Segelmaterial und Systemintegration. https://research.tudelft.nl/en/publications/from-interplanetary-to-interstellar-current-status-of-exploration/

## 3. Was real ist, was geplant ist, was hypothetisch bleibt

**Real:** Satelliten, CubeSats, Erdbeobachtung, Kommunikationskonstellationen, robotische Planetenmissionen, Asteroidenmissionen, Deep-Space-Kommunikation, Voyager im interstellaren Raum.

**In Entwicklung / geplant:** Artemis-Mondmissionen, Gateway, aktive Trümmerentfernung, In-Orbit-Service, fortgeschrittene Raumsegel und neue Logistikarchitekturen.

**Langfristig / hypothetisch:** dauerhafte Mond- und Mars-Siedlungen, industrielle Asteroidenförderung, autonome interplanetare Wirtschaft und interstellare Nanoflotten. Diese Szenarien sind Simulationsoptionen, keine gegenwärtig verfügbare Infrastruktur.

## 4. BoulderDash-Mapping

| BoulderDash | Space Frontier |
|---|---|
| Spielerfigur | Rover, Satellit, Serviceroboter, Crew |
| Kristalle | Wissenschaftsdaten, Energie, nutzbare Ressourcen |
| Felsen | Gelände, technische Hindernisse, Trümmer |
| Ausgang | Missionsziel, Landeplatz, Station |
| Bewegung | Navigation und Manöver |
| Ticks | Missionszeit |
| Inventar | Energie, Treibstoff, Ersatzteile, Daten |
| Level | Erdorbit, Mond, Mars, Asteroid, Jupitersystem |
| Gegner | Risiken, Ausfälle, konkurrierende Ziele – nicht automatisch andere Menschen |

## 5. Agentenrollen

1. **Observer:** sammelt Erd- und Weltraumdaten.
2. **Navigator:** plant sichere Routen und berücksichtigt Unsicherheit.
3. **Engineer:** wartet Systeme und repariert Einheiten.
4. **Logistics:** verteilt Energie, Treibstoff, Ersatzteile und Daten.
5. **Scientist:** priorisiert Experimente und Erkenntnisgewinn.
6. **Steward:** überwacht Trümmer, Kontamination und Langzeitfolgen.
7. **Coordinator:** vermittelt zwischen Agenten und plant kooperative Missionen.
8. **Human Operator:** behält Aufsicht, Freigabe und Not-Aus.

Ein Agent darf begrenzte Aufgaben autonom erledigen. Kritische Manöver, irreversible Aktionen und Risiken für Menschen benötigen abgestufte menschliche Freigabe.

## 6. Interaktions- und Simulationsmodell

Ein gemeinsamer Tick-Zyklus:
1. Sensoren erfassen Zustand und Unsicherheit.
2. Agenten erstellen Vorschläge.
3. Kommunikationsverzögerungen werden berücksichtigt.
4. Regeln prüfen Ressourcen, Sicherheit und Rechte.
5. Der Scheduler löst kompatible Aktionen auf.
6. Physik- und Umweltmodell aktualisieren den Zustand.
7. Ereignisse, Metriken und Provenienz werden gespeichert.

Kommunikation ist nicht instantan. Näherungswerte für die einfache Einweg-Lichtlaufzeit:
- Erde–Mond: ca. 1,28 Sekunden.
- Erde–Mars: ca. 4,3 bis 21 Minuten bei beispielhaften Entfernungen von 0,52 bis 2,52 AU.
- Erde–Jupiter: ca. 35 bis 52 Minuten bei 4,2 bis 6,2 AU.
- Erde–Saturn: ca. 67 bis 92 Minuten bei 8 bis 11 AU.
- Erde–Pluto: ca. 4,0 bis 6,8 Stunden bei 29 bis 49 AU.

Diese Werte sind Näherungen aus der Lichtlaufzeit, keine Missionsflugzeiten. Echte Flugbahnen erfordern Ephemeriden, Transferfenster, Gravitation, Antriebsmodell und Kurskorrekturen.

## 7. Durchgeführte Modellrechnungen

### 7.1 Lichtlaufzeit
Mit mittleren Beispielentfernungen in Astronomischen Einheiten wurde die Einweg-Lichtlaufzeit berechnet. Ergebnis: Kommunikation mit Mars, Jupiter und weiter entfernten Zielen hat erhebliche Verzögerungen. Deshalb braucht Space Frontier lokale Autonomie, Nachrichtenwarteschlangen, Zeitstempel und Konfliktauflösung bei verspäteten Informationen.

### 7.2 Interstellare Größenordnung
Für Alpha Centauri mit rund 4,246 Lichtjahren Entfernung ergibt eine rein kinematische Division der Entfernung durch konstante Geschwindigkeit:
- 0,1 % Lichtgeschwindigkeit: ca. 4.246 Jahre
- 1 % Lichtgeschwindigkeit: ca. 424,6 Jahre
- 10 % Lichtgeschwindigkeit: ca. 42,5 Jahre
- 20 % Lichtgeschwindigkeit: ca. 21,2 Jahre

Das ignoriert Beschleunigung, Abbremsung, Energiebedarf, Schutz, Kommunikation und technische Machbarkeit. Es ist eine Größenordnungsrechnung, keine Missionsprognose.

### 7.3 Illustrative Monte-Carlo-Ressourcenübung
Es wurden 20.000 Durchläufe eines ausdrücklich hypothetischen Modells gerechnet. Ein Budget von 100 Einheiten wurde auf vier Projekte verteilt: Erdbeobachtung, Orbitalmüll-Sicherheit, Mondinfrastruktur und Marswissenschaft. Jedes Projekt hat im Spielmodell eine erfundene Mindestschwelle, Erfolgswahrscheinlichkeit und Nutzenpunkte.

Mittlerer Nutzen pro Durchlauf:
- Prestige-Fokus (75 % Budget Marswissenschaft): ca. 42,8 Punkte
- Ausgewogenes Portfolio (je 25 %): ca. 71,9 Punkte
- Erdresilienz zuerst (40 % Erdbeobachtung, 35 % Orbitalmüll, 15 % Mond, 10 % Mars): ca. 70,0 Punkte

Interpretation: In diesem konstruierten Modell schneiden breit abgestützte Portfolios besser ab als die Konzentration auf ein Prestigeprojekt. Das ist kein empirischer Nachweis über reale Raumfahrtbudgets. Die Zahlen sind reine Spielparameter und müssen später gemeinsam kalibriert werden.

## 8. Gamification ohne Fehlanreize

Keine Punkte für Zerstörung, riskante Manöver oder das Ausbeuten von Menschen und Umwelt. Punkte gibt es für:
- erfolgreiche, sichere Missionen,
- bessere Datenqualität und reproduzierbare Erkenntnisse,
- verhinderte Kollisionen und vermiedenen neuen Schrott,
- Reparatur, Wiederverwendung und Ressourceneffizienz,
- Kooperation zwischen Agenten,
- transparente Unsicherheitsangaben,
- verständliche Dokumentation und offene Lernmodule.

Mehrziel-Vektor statt eines einzigen Gesamtscores:
**F = (S, H, K, E, R, C)**
- S: Sicherheit
- H: menschliches Wohlergehen
- K: Wissen und Datenqualität
- E: ökologische und orbitale Nachhaltigkeit
- R: Resilienz und Reparierbarkeit
- C: Kooperation und Fairness

Ein Fortschritt darf nicht einen kritischen Sicherheits- oder Umweltwert durch hohe Prestige-Punkte kompensieren.

## 9. Stufenplan

**SF-0 – BoulderDash Baseline:** funktionierende Version wiederherstellen, Regeln dokumentieren, unverändert sichern.

**SF-1 – Space Tiles:** neue Kacheln und Einheiten als Daten, noch ohne komplexe Orbitalphysik.

**SF-2 – Multi-Agent Grid:** Observer, Rover, Engineer und Logistics kooperieren; Energie, Inventar, Aufgaben und Ereignisprotokoll.

**SF-3 – Orbit Sandbox:** 2D-Orbit als vereinfachtes Modell, Einheiten in SI, Zeitschritt- und Energiechecks, keine Behauptung hochpräziser Astrodynamik.

**SF-4 – Debris Stewardship:** Kollisionsrisiko als vereinfachte Näherung, Vermeidungsentscheidungen, End-of-Life und aktive Entfernung.

**SF-5 – Moon/Mars Logistics:** Kommunikationsverzögerung, lokale Autonomie, Ressourcen- und Ersatzteilketten.

**SF-6 – Interplanetary Network:** mehrere Körper, Transferfenster und Ephemeriden aus überprüfbaren Datenquellen.

**SF-7 – Interstellar Sandbox:** Lichtsegel, lange Zeitskalen und Kommunikationsverzögerung als ausdrücklich hypothetisches Forschungsmodul.

## 10. Technische Architektur

Kleine, wiederverwendbare Module:
- WorldState
- Entity / Unit
- Action / Rule
- TickEngine
- Agent / AgentPolicy
- ResourceLedger
- CommunicationNetwork
- DelayQueue
- EventLog / Provenance
- MetricVector
- Scenario / Seed
- PhysicsAdapter
- SafetyGate
- RendererAdapter

BoulderDash bleibt die Referenzimplementierung des Kernspiels. Space Frontier konsumiert dieselben Schnittstellen, statt eine zweite inkompatible Engine zu bauen.

## 11. Definition of Done

Jede Erweiterung benötigt:
- klaren Zweck und Nicht-Ziele,
- versionierte Ein- und Ausgaben,
- Einheiten und Annahmen,
- reproduzierbaren Seed,
- Tests für Grenzfälle,
- dokumentierte Testausgabe,
- Kennzeichnung von FACT / MODEL / HYPOTHESIS,
- verständliche Bedienhilfe,
- Rückrollmöglichkeit.

## 12. Erste spielbare Mission: ORBIT CLEANUP 001

**Lage:** Ein vereinfachtes Orbitalraster enthält einen Beobachtungssatelliten, einen Serviceroboter, eine Bodenstation und mehrere als ungefährlich/unklar/risikoreich markierte Objekte.

**Aufgaben:** Beobachten, Unsicherheit reduzieren, eine sichere Wartungsroute planen, einen Satelliten am Lebensende kontrolliert aus dem Betriebsbereich entfernen und Daten an die Bodenstation liefern.

**Siegbedingungen:** kein absichtlicher neuer Schrott, keine unkontrollierte Annäherung, Energiegrenze eingehalten, Datenqualität verbessert, jede Aktion nachvollziehbar.

**Lernziel:** Weltraum ist kein unendlicher Abstellplatz. Infrastruktur ist ein gemeinsames Gut, das gepflegt werden muss.

## 13. Matrixgame-Nordstern

Von BoulderDash zu Space Frontier, von Space Frontier zu Second Earth: Das Spiel belohnt nicht die größte Expansion, sondern die Fähigkeit, Wissen, Sicherheit, Lebensqualität und Kooperation nachhaltig zu erhöhen.

**LET'S PLAY · LET'S BUILD · LET'S BE**
