# Matrixgame: Von Wissen zu Materie — sichere Robotik und Produktion

**Stand:** 5. Dezember 2026  
**Status:** ARCHITECTURE PROPOSAL — Forschungs- und Integrationsplan, kein implementiertes Robotiksystem  
**Leitidee:** Information wird erst dann zu verantwortbarer materieller Wirkung, wenn Modelle, Simulation, Risikoprüfung, menschliche Freigabe und reale Tests sauber verbunden sind.

## 1. Übergangskette

```text
PROBLEM / BEDARF
      |
      v
QUELLEN + WISSENSKNOTEN + EVIDENZSTATUS
      |
      v
TYPISIERTE SPEZIFIKATION (SI-EINHEITEN, GRENZEN, TOLERANZEN)
      |
      v
MATHEMATISCHES MODELL + DIGITALER ZWILLING
      |
      v
SIMULATION / MONTE-CARLO / SENSITIVITÄT
      |
      v
RISIKOANALYSE + SICHERHEITSKONZEPT
      |
      v
HUMAN REVIEW + FREIGABE
      |
      v
PROTOTYP / HARDWARE-IN-THE-LOOP
      |
      v
PILOT / UNABHÄNGIGE PRÜFUNG
      |
      v
PRODUKTION + MONITORING + WARTUNG
      |
      +----> FEEDBACK / MODELLREVISION / NÄCHSTE ITERATION
```

Ein erfolgreicher Simulationslauf ist kein Nachweis für reale Sicherheit. Simulationsergebnisse müssen gegen reale Sensoren, Materialdaten, Kalibrierung, Toleranzen und definierte Grenzfälle geprüft werden.

## 2. Geeignete Open-Source-Bausteine

Die folgenden Projekte sind konkrete technische Anknüpfungspunkte. Sie sind Werkzeuge, keine automatisch sichere Produktionslösung.

### ROS 2 — Kommunikations- und Integrationsschicht

[ROS 2](https://docs.ros.org/) bietet eine modulare Middleware- und Tooling-Umgebung, über die Komponenten, Sensoren, Steuerungen und Anwendungen kommunizieren können. Matrixgame könnte seine typisierten Wissens- und Zustandsmodelle später über klar definierte ROS-2-Schnittstellen anbinden.

### Gazebo Sim — Physik- und Sensorsimulation

[Gazebo Sim](https://gazebosim.org/docs/latest/) ist ein Open-Source-Robotersimulator mit Physik-, Rendering- und Sensormodellen. Die offizielle [ROS-2-Integration](https://gazebosim.org/docs/latest/ros2_integration/) ermöglicht es, Roboterzustände und Befehle zwischen Simulation und ROS 2 auszutauschen.

Möglicher erster Versuch: ein einfacher Zwei-Gelenk-Arm, der in einer simulierten Werkstatt Objekte erkennt, aufnimmt und in definierte Zielzonen ablegt.

### MoveIt 2 — Bewegungsplanung und Manipulation

[MoveIt 2](https://moveit.picknik.ai/) ist eine Manipulationsplattform für ROS 2. Sie unterstützt unter anderem Kinematik, Bewegungsplanung, 3D-Wahrnehmung und Kollisionsprüfung. Die Bewegungsplanung berücksichtigt Gelenk- und Positionsgrenzen sowie Kollisionsbedingungen; sie ersetzt aber keine vollständige Anlagen-Risikobeurteilung.

### OpenRMF — Koordination von Roboterflotten

[OpenRMF](https://openrmf.readthedocs.io/en/latest/) unterstützt Aufgabenwarteschlangen, konfliktfreie Ressourcenplanung und die Anbindung verschiedener Roboterflotten. Das eignet sich als spätere Brücke von Einzelrobotern zu Logistik- und Produktionsabläufen.

## 3. Sicherheit und Normen

Die internationalen Standards **ISO 10218-1:2025** und **ISO 10218-2:2025** behandeln Sicherheitsanforderungen an Industrieroboter und die Integration von Roboteranwendungen bzw. Roboterzellen. Die zweiteilige Normenreihe ist 2025 veröffentlicht worden. Die Anwendung muss immer anhand des konkreten Einsatzfalls, der geltenden europäischen bzw. nationalen Rechtslage und qualifizierter Sicherheitsfachleute geprüft werden.

Quellen:
- [ISO 10218-1:2025 — Industrial robots](https://www.iso.org/standard/73933.html)
- [ISO 10218-2:2025 — Robot applications and robot cells](https://www.iso.org/standard/73934.html)

Nicht verhandelbare Architekturregeln:
- Not-Aus, sichere Betriebsarten, Geschwindigkeits- und Kraftgrenzen sowie Schutzbereiche werden durch dafür geeignete, validierte Sicherheitsfunktionen umgesetzt — nicht durch eine freie Sprachmodellantwort.
- Kein Sprachmodell sendet ungeprüfte Rohbefehle direkt an Motoren oder Aktoren.
- Reale Bewegungen werden durch deterministische, begrenzte Steuerungssoftware und eine geeignete Sicherheitssteuerung abgesichert.
- Menschliche Freigabe, lokaler manueller Stopp und nachvollziehbare Zuständigkeit bleiben erhalten.
- Unsicherheit, Sensorfehler, Kommunikationsverlust oder Grenzwertüberschreitung führen zu einem definierten sicheren Zustand.
- Keine autonome Robotik für Fixierung, Einsperrung, Bestrafung oder andere Zwangsausübung gegenüber Menschen.

## 4. Matrixgame-Schnittstellen

Das bestehende Projekt besitzt bereits Bausteine für Einheiten, Formeln, Zustandsübergänge, Kausalgraphen und Visualisierung. Diese können als Vorstufe dienen — aber nur mit klaren Verträgen:

| Matrixgame-Layer | Robotik-Entsprechung | Erforderliche Prüfung |
|---|---|---|
| Knowledge Node / Evidence | Bauteil-, Material- und Prozesswissen | Quellen, Version, Lizenz und Gültigkeit |
| LUMINI / Model IR | Typisierte Prozess- und Bewegungsparameter | Einheiten, Wertebereiche, Abhängigkeiten |
| Causal State Engine | Deterministische Prozesssimulation | Zeitstep, Randbedingungen, Reproduzierbarkeit |
| Causal Graph | Trace einer Produktionsentscheidung | Modellabhängigkeit nicht mit realer Kausalität verwechseln |
| Infinity Canvas | Digitaler Zwilling / Anlagenübersicht | Read-only-Ansicht und Statusprovenienz |
| Guardian / Safety Gate | Freigabe- und Fehlersicherheitsarchitektur | Unabhängige Sicherheitsvalidierung |

Alle Größen brauchen Typ, Einheit, Gültigkeitsbereich und Herkunft. Beispiele sind Position (m), Geschwindigkeit (m/s), Beschleunigung (m/s²), Kraft (N), Energie (J), Leistung (W), Temperatur (K bzw. °C mit klarer Umrechnung), Drehmoment (N·m) und Zeit (s). Freitext darf niemals stillschweigend in Aktorwerte übersetzt werden.

## 5. Drei realistische Prototyp-Quests

### Q-ROB-01 — Simulierte Pick-and-Place-Zelle

- Roboterarm und Werkbank ausschließlich in Gazebo Sim.
- Einfache geometrische Objekte mit bekannten Abmessungen und Massen.
- Bewegungsplanung mit MoveIt 2.
- Kollisionsfälle, Grenzwerte und Abbruchtests.
- Erfolgsmetriken: sichere Zielerreichung, Wiederholbarkeit, Fehlererkennung und korrektes Stoppen.

### Q-ROB-02 — Produktionsfluss als Agentenmodell

- Werkstücke, Maschinen, Warteschlangen, Energieverbrauch und Ausfallzeiten als getrennte Zustandsvariablen.
- Monte-Carlo-Läufe mit festem Seed und dokumentierter Parameterverteilung.
- Engpass- und Sensitivitätsanalyse.
- Pareto-Vergleich zwischen Durchsatz, Energiebedarf, Kosten, Wartbarkeit und Arbeitssicherheit — keine willkürliche Einzahl-Optimierung.

### Q-ROB-03 — Digitale Fabriklogistik

- OpenRMF als Forschungsanker für Flottenkoordination.
- Simulierte Transportaufträge, Verkehrs- und Ressourcen-Konflikte.
- Nachweis, dass menschliche Arbeitsbereiche, Notfallwege und manuelle Eingriffe Vorrang erhalten.
- Kein Hardware-Rollout ohne professionelle Integration und Risikobeurteilung.

## 6. Stochastik: reproduzierbar statt scheinpräzise

Stochastische Simulationen sollen Unsicherheit sichtbar machen, nicht exakte Zukunft vortäuschen.

Jeder Lauf enthält:
- Modellversion und Code-Commit;
- Zufallszahlengenerator und Seed;
- Eingabeverteilungen samt Quelle oder Kennzeichnung als hypothetisch;
- Anzahl der Läufe;
- Konfidenz- bzw. Quantilintervalle;
- Sensitivitätsanalyse;
- bekannte Auslassungen und Randbedingungen.

Für eine Größe (Y) werden nicht nur Mittelwert und Bestwert gespeichert, sondern beispielsweise Median, 5./95. Perzentil, Ausfallwahrscheinlichkeit für ein genau definiertes Ereignis und Sensitivität gegenüber unsicheren Parametern. Ohne geeignete Daten bleiben Verteilungen ausdrücklich HYPOTHESIS oder MODEL.

## 7. Verbindung zu Second Earth und Human Flourishing

Sinnvolle physische Anwendungen sind zunächst solche, die Ressourcen sparen, Belastungen reduzieren und Versorgung verbessern:
- präzise Bewässerung und Gewächshaus-Monitoring;
- Reparatur, Sortierung und Wiederverwendung von Materialien;
- energieeffiziente Produktions- und Lagerlogistik;
- Unterstützung bei Barrierefreiheit und körperlich belastenden Routinen;
- Monitoring für Renaturierung, Aufforstung und ökologische Projekte.

Die Wirkung wird an messbaren Größen geprüft: Energie pro Produkt, Materialverlust, Wasserverbrauch, Anlagenverfügbarkeit, Reparierbarkeit, Unfall- und Beinaheunfallrate sowie Auswirkungen auf Beschäftigte und Umwelt.

## 8. Definition of Done

Ein Robotikmodul ist erst bereit für eine reale Pilotumgebung, wenn:
- Anforderungen, Gefahren und Einsatzgrenzen dokumentiert sind;
- Einheiten und Datenherkunft validiert wurden;
- Simulationen reproduzierbar sind;
- Grenzfälle und Fehlermodi getestet wurden;
- Sicherheitskonzept und Not-Aus unabhängig geprüft wurden;
- menschliche Freigabe und manuelle Übersteuerung funktionieren;
- einschlägige Normen und Rechtsanforderungen von qualifizierten Fachleuten bewertet wurden;
- Betrieb, Wartung, Schulung und Störfallreaktion festgelegt sind.

**Leitformel:** Wissen → Modell → Simulation → Sicherheitsnachweis → menschliche Freigabe → kontrollierte Produktion → Messung → Verbesserung.

Die Vision bleibt groß. Die Umsetzung wird bewusst in kleinen, nachvollziehbaren und sicheren Schritten aufgebaut.
