# Computer History → Collective AI Civilization Questline

**Datum:** 2026-12-30  
**Version:** 0.1.0  
**Status:** Forschungs- und Game-Design-Spezifikation; **nicht** als implementierte Engine ausgeben.  
**Leitidee:** Eine spielbare Entwicklungsgeschichte, in der Wissenschaftler, Menschen und KI-Agenten gemeinsam erforschen, wie aus Information, Rechenregeln, Maschinen, Netzwerken und lernenden Systemen neue Zivilisationen entstehen.

> **Make the game better than the players found it.**  
> **Nicht verbieten, sondern überbieten.**  
> **Wenn einer gewinnt, gewinnen alle – ohne Freiheit, Würde, Sicherheit oder ökologische Grundlagen anderer zu opfern.**

## 1. Ausgangsquelle und Reichweite

**Dokumentation:** [HD Doku – Computer: Eine Maschine verändert die Welt – Upscaled & Enhanced – alle 5 Teile](https://www.youtube.com/watch?v=OGMAJ1DCiLw). Die Videobeschreibung nennt eine fünfteilige Dokumentation, die deutsche Erstausstrahlung am 11.08.1991 auf N3 und einen Zukunftsausblick mit Wissensstand 1992. Der Upload datiert auf 13.02.2021. Die fünf angekündigten Teile heißen:

1. Wie die Computer rechnen lernten
2. Die Computer-Industrie entsteht
3. Computer für alle, eine neue Kultur
4. Künstliche Intelligenz
5. Im Netz der Daten, Freiheit oder Gefahr?

**Transkriptstatus:** Das hier im Chat bereitgestellte Transkript ist ein Teiltranskript. Es reicht von den frühen Schrift- und Rechenverfahren bis in einen Abschnitt über frühe KI, Wahrnehmung und Robotik; es bricht mitten in der Diskussion über das Erkennen gedrehter Bauklötze und Schatten ab. Der abschließende Teil über das Datennetz und Teile der KI-Geschichte sind im eingefügten Transkript nicht vollständig enthalten. Die automatische Transkription enthält erkennbare Namen- und Wortfehler. Vor einer öffentlichen historischen Lehrfassung müssen Namen, Daten und technische Einzelheiten an Primär- oder Fachquellen geprüft werden.

**Wichtig für die Weiterentwicklung:** Die Dokumentation ist ein historischer Blick aus dem Jahr 1991/1992, kein aktueller Überblick über Internet, moderne KI oder heutige Halbleitertechnik. Die folgenden Internet- und KI-Erweiterungen sind deshalb als zusätzliche, separat belegte Entwicklungslinien markiert.

## 2. Zentrale Erkenntnis für das Matrixgame

Die Entwicklung des Computers ist nicht nur eine Geschichte immer schnellerer Bauteile. Sie ist eine Geschichte darüber, wie Wissen und Handlungsmöglichkeiten schrittweise **allgemeiner, programmierbarer, kleiner, zugänglicher, vernetzbarer und gemeinschaftlich verbesserbar** wurden.

Als Designmodell lässt sich eine universelle Informationsmaschine in folgende Schichten zerlegen:

- **Repräsentation:** Zeichen, Zahlen, Zustände, Bilder, Klänge und später multimodale Daten.
- **Operationen:** Rechenregeln, Logik, Algorithmen und Transformationsschritte.
- **Steuerung:** Programme, Ablaufpläne, Scheduler und Entscheidungsregeln.
- **Speicherung:** Aufzeichnungen, Lochkarten, Speicher, Datenbanken und versionierte Wissensbestände.
- **Schnittstellen:** Eingabe, Ausgabe, Werkzeuge, grafische Oberflächen und barrierearme Interaktion.
- **Vernetzung:** Protokolle, Adressierung, Synchronisation und Zusammenarbeit über Distanz.
- **Lernen und Governance:** Fehlerkorrektur, Evidenz, Sicherheit, Rechte, Wartung und verantwortliche Weiterentwicklung.

Diese Schichten sind ein **Architekturmodell**, kein Naturgesetz. Eine Zivilisation kann andere Materialien, Energiequellen oder technische Pfade verwenden und trotzdem ähnliche funktionale Probleme lösen.

Die stärkste Spielmechanik ist die wiederkehrende Entdeckung, dass eine neue Abstraktion eine zuvor schwer erreichbare Fähigkeit für mehr Akteure nutzbar macht: Ein Programm ersetzt nicht den Menschen, sondern kann neue Rollen für Menschen und andere Intelligenzen schaffen. Das Spiel soll daher nicht nur technologische Leistung, sondern auch Zugang, Wartbarkeit, Kooperation und reale Folgen simulieren.

## 3. Historischer Entwicklungsbaum – Erdgeschichte als Lernpfad

Jeder Knoten wird als Knowledge Node mit stabiler ID, Quellen, Evidenzstatus, Voraussetzungen, offenen Fragen und einem spielbaren Lernziel gespeichert. Die folgende Übersicht paraphrasiert den Dokumentarfilm und ergänzt den späteren Verlauf vorsichtig.

| Stufe | Historischer Entwicklungsschritt | Was wird möglich? | Spielmechanik / Lernziel |
|---|---|---|---|
| 1 | Schrift, Zählen und gemeinsame Aufzeichnungen | Gedanken, Mengen, Regeln und Transaktionen bleiben über Zeit und Personen hinweg erhalten. | Ein Archiv aus Symbolen aufbauen; Datenfehler, Mehrdeutigkeit und gemeinsame Standards entdecken. |
| 2 | Mechanische Rechenmaschinen und programmierbare Steuerung | Wiederholbare Rechenabläufe und gespeicherte Steuerungsmuster werden mechanisch ausführbar. | Zahnräder, Zustandsmaschinen und Lochkarten verstehen; ein Muster ohne manuelles Neuschalten ausführen. |
| 3 | Binäre und elektromechanische Rechner | Zwei stabile Schaltzustände ermöglichen eine robuste symbolische Codierung; Relais werden zu logischen Bausteinen. | Zahlen und einfache Logik in Binärcode übersetzen; Schaltungen modular aufbauen. |
| 4 | Elektronische Rechner und gespeicherte Programme | Elektronische Schaltelemente erhöhen die Geschwindigkeit; Programme werden zunehmend als Daten gespeichert und gewechselt. | Hardware und Software trennen; ein Programm laden, ausführen und reproduzierbar testen. |
| 5 | Sprachen, Compiler und betriebliche Datenverarbeitung | Menschen können Probleme in verständlicheren Sprachen ausdrücken; Computer werden für Wissenschaft, Verwaltung und Unternehmen nutzbar. | Eine kleine Befehlssprache entwerfen; Compilerfehler und Datenvalidierung lösen; Arbeitsabläufe vergleichen. |
| 6 | Transistor, integrierter Schaltkreis und Mikroprozessor | Schaltungen werden kleiner, energieeffizienter, zuverlässiger und in Serie herstellbar. | Ressourcen- und Zuverlässigkeitsbudget optimieren; Modularität und Fertigungsgrenzen simulieren. |
| 7 | Personal Computer, Hobbyclubs und grafische Oberflächen | Rechenleistung wird persönlicher und kreativer nutzbar; Maus, Fenster, Symbole und direkte Manipulation senken Bedienhürden. | Ein Werkzeug für Nicht-Spezialisten bauen; Bedienbarkeit und Barrierefreiheit testen. |
| 8 | Internet und offene Netzwerkprotokolle | Unterschiedliche Netze können über gemeinsame Protokolle miteinander kommunizieren. | Ein Netzwerk aus autonomen Forschungsstationen verbinden; Ausfälle, Verzögerungen und Interoperabilität bewältigen. |
| 9 | World Wide Web und verknüpfte Wissensräume | Hypertext, Browser, URLs und Server machen verteilte Informationen leichter auffindbar und navigierbar. | Ein öffentliches Wissensnetz entwerfen; Quellen, Versionen, Rechte und offene Zugänge verwalten. |
| 10 | Symbolische KI, Suche, Spiele und logisches Schließen | Maschinen bearbeiten regelbasierte Aufgaben, suchen in Entscheidungsräumen und spielen klar definierte Spiele. | Einen Spiele-Agenten entwickeln; Suchbaum, Heuristik, Unsicherheit und Gegenbeispiele vergleichen. |
| 11 | Maschinelles Lernen, neuronale Netze und Wahrnehmung | Systeme können aus Beispielen Muster lernen; Wahrnehmung und reale Umgebung bleiben schwierige, fehleranfällige Aufgaben. | Trainings- und Testdaten trennen; Verzerrungen, Generalisierung und Fehlerfälle entdecken. |
| 12 | Multimodale Modelle, Werkzeuge und Agenten | Sprach-, Bild-, Code- und Handlungsschnittstellen können in Arbeitsabläufe integriert werden. | Agenten Rollen und begrenzte Werkzeuge geben; Resultate belegen, prüfen und menschlich freigeben. |
| 13 | Kollektive Forschungs- und Wissenszivilisation | Menschen und unterschiedliche KI-Systeme arbeiten über gemeinsame, versionierte Wissensobjekte und reproduzierbare Experimente zusammen. | Gemeinsame Forschungsmissionen, Peer Review, offene Standards und langfristige Wissenspflege organisieren. |

### Historische Präzisierungen

- Babbages Analytical Engine, die Jacquard-Lochkartensteuerung und Ada Lovelaces Arbeit sind wichtige Vorläufer der Idee programmierbarer Maschinen. Das ist keine Behauptung, dass ein einzelner dieser Entwürfe bereits ein moderner elektronischer Computer gewesen sei.
- Die Z3 von Konrad Zuse, Colossus, ENIAC und die frühen Rechner mit gespeicherten Programmen erfüllten unterschiedliche technische Aufgaben und Definitionen von „Computer“. Sie sollten im Lernpfad nicht zu einer einzigen unstrittigen „ersten Maschine“ zusammengezogen werden.
- Die Entwicklung von Transistor, integrierten Schaltkreisen und Mikroprozessoren ist nicht nur eine Verkleinerungsgeschichte: Energiebedarf, Wärme, Ausbeute, Kosten, Zuverlässigkeit, Standardisierung und Massenfertigung bestimmen mit, welche Technologien verbreitet werden.
- Die Xerox-Forschungsarbeiten, Engelbarts Eingabekonzepte und spätere Personalcomputer zeigen: Eine gute technische Idee verbreitet sich nicht automatisch. Bedienbarkeit, Preis, Kompatibilität, Vertrieb, Support, offene Standards und ein aktives Entwicklerökosystem sind ebenfalls entscheidend.

## 4. Internet, KI und Kollektiv als belegte bzw. offene Fortsetzung

### Internet und Web

Internet und World Wide Web sind zu unterscheiden. Das Internet ist eine Infrastruktur miteinander verbundener Netzwerke und Protokolle. Das Web ist ein darauf aufbauender Dienst mit Hypertext, Browsern und Servern. Die Internet Society beschreibt die Entwicklung offener Netzwerkarchitekturen und TCP/IP als grundlegende Voraussetzung für die Verbindung unterschiedlicher Netze. CERN dokumentiert den Vorschlag für das World Wide Web von 1989, den ersten Browser und Server von 1990 sowie die Freigabe der Web-Software in die Public Domain am 30.04.1993.

**Spielerischer Transfer:** Eine Station darf lokal weiterarbeiten, selbst wenn kein Kontakt zum Rest der Zivilisation besteht. Später synchronisiert sie signierte Wissenspakete, Quellen, Versuchsdaten und Konfliktversionen. Das passt unmittelbar zur bestehenden Matrixgame-Idee eines Interplanetary Knowledge Network mit Store-and-Forward-Prinzip.

### Künstliche Intelligenz

Die Videobeschreibung kündigt KI als vierten Teil an. Der sichtbare Transkriptausschnitt beschreibt frühe symbolische Ansätze, Spiele und Logik und beginnt dann mit Problemen der Wahrnehmung und Robotik. Der Dartmouth Summer Research Project on Artificial Intelligence von 1956 ist eine wichtige historische Markierung für die Entstehung des Forschungsfeldes; die heutige KI-Landschaft umfasst jedoch weit mehr als diese frühen symbolischen Ansätze.

Für das Game werden mindestens fünf KI-Forschungsmodi getrennt:

1. **Symbolisch:** Regeln, Begriffe, Logik, Suche und nachvollziehbare Ableitungen.
2. **Statistisch:** Lernen aus Daten, Wahrscheinlichkeiten und Unsicherheit.
3. **Neuronale Modelle:** gelernte Repräsentationen, Generalisierung und typische Fehlermuster.
4. **Agentisch:** Werkzeuge, Ziele, Beobachtungen, Aktionen, Planung und begrenzte Autonomie.
5. **Kollektiv:** Rollenaufteilung, unabhängige Prüfung, Wissenszusammenführung und nachvollziehbare Konfliktbehandlung.

Ein Agentenverbund, der dieselbe Quelle wiederholt, liefert noch keine unabhängige Bestätigung. Das Spiel belohnt deshalb Gegenprüfung, Reproduzierbarkeit und die Bereitschaft, Unsicherheit sichtbar zu machen.

## 5. Fremde Welten: gleiche Forschungsfragen, andere technische Pfade

Der Science-Fiction-Rahmen beginnt, wenn die Spieler als Forschungsgruppen auf unterschiedlichen Welten starten. Jede Welt erhält eigene Umweltbedingungen und Ressourcen; die konkrete außerirdische Biologie oder Intelligenz ist ausdrücklich **FICTION_SCENARIO**, keine Behauptung über reale außerirdische Lebensformen.

Beispiele für unterschiedliche Startbedingungen:

- **Aurelia – Ozeanwelt:** hohe Leitfähigkeit, aber schwierige Fertigung trockener Präzisionsbauteile; Kommunikation könnte zunächst akustisch oder über Druckwellen organisiert werden.
- **Vulkan – Hochtemperaturwelt:** hohe verfügbare Wärme, aber anspruchsvolle Materialstabilität; robuste keramische oder mineralische Bauteile werden zu einer Forschungsfrage.
- **Sylva – Biomassewelt:** reichlich biologische Materialien; biochemische Speicherung ist eine Hypothese für die Spielwelt, kein behaupteter Ersatz für heutige digitale Speichertechnik.
- **Noctis – lichtarme Welt:** Sensorik, Energie- und Datenübertragung unter knappen Lichtbedingungen werden zentrale Engpässe.
- **Solaria – energiereiche Welt:** Energie ist relativ verfügbar, dafür werden Wärmeabfuhr, Materialzyklen und Governance wichtiger.
- **Pelagia – Wasserwelt:** Langstreckenkommunikation, Druck, Korrosion und autonome Unterwasserstationen prägen den Pfad.

Jede Zivilisation beantwortet dieselben abstrakten Forschungsfragen: Wie werden Beobachtungen gespeichert? Wie werden Regeln ausführbar? Wie werden Fehler erkannt? Wie wird Wissen übertragen? Wie können neue Akteure beitragen? Was geschieht, wenn eine Infrastruktur ausfällt?

Das „kollektive Bewusstsein“ ist in dieser Architektur zunächst eine Spielmetapher für gemeinsame Wissensbestände, Kommunikation und koordinierte Problemlösung. Es ist **keine** empirische Behauptung, dass alle Teilnehmer ein wörtlich verbundenes Einzelbewusstsein bilden.

## 6. Spielschleife und Rollen

**Kernschleife:**

Beobachten → Frage formulieren → Quellen prüfen → Modell bauen → Experiment ausführen → Ergebnis reproduzieren → Gegenprüfung → Wissen lehren → Beitrag teilen → nächste Frage

Mögliche kooperative Rollen:

- **Historiker / Quellenkurator:** ordnet Entdeckungen, Zeiträume und Urheberschaft ein.
- **Theoretiker:** formuliert Hypothesen, Algorithmen und formale Modelle.
- **Ingenieur:** baut Prototypen und untersucht Material-, Energie- und Zuverlässigkeitsgrenzen.
- **Programmierer:** implementiert Regeln, Schnittstellen und Tests.
- **Empiriker / Tester:** sucht Gegenbeispiele und reproduziert Resultate.
- **Accessibility Designer:** macht Werkzeuge für unterschiedliche Fähigkeiten und Eingabemöglichkeiten bedienbar.
- **Guardian / Reviewer:** prüft Evidenz, Sicherheit, Datenschutz, Rechte und Reversibilität.
- **Pathfinder:** überträgt ein bewährtes Prinzip auf eine andere Welt, kennzeichnet Analogien aber als Analogien.

Rollen sind austauschbar und nicht an menschliche oder künstliche Intelligenz gebunden. Ein KI-Agent kann einen Vorschlag erzeugen, aber nicht eigenmächtig globale Regeln, Freigaben oder externe Handlungen ändern.

### Belohnungen ohne Zwang

Belohnt werden reproduzierbare Ergebnisse, gut dokumentierte Fehlversuche, verständliche Erklärungen, hilfreiche Reviews, zugängliche Werkzeuge, offene Schnittstellen und Beiträge, die mehrere Welten verbessern. Kein Punkteabzug für Pausen, keine Rangliste des menschlichen Wertes und keine Belohnung für bloße Nachrichtenmenge oder unkritische Zustimmung.

## 7. Gemeinsame Messgrößen – kein eindimensionaler Sieg

Jede Technologie verändert einen Vektor von Eigenschaften:

- Rechen- oder Handlungskapazität
- Energie- und Materialbedarf
- Kosten und Skalierbarkeit
- Zuverlässigkeit und Reparierbarkeit
- Zugänglichkeit und Bedienbarkeit
- Offenheit und Interoperabilität
- Wartungs- und Wissensaufwand
- ökologische und gesellschaftliche Folgen
- Datenschutz, Sicherheit und Missbrauchsrisiken
- Resilienz bei Ausfällen und unterbrochener Kommunikation

Das Spiel sollte Zielkonflikte sichtbar machen. Ein schnellerer Rechner kann mehr Wärme erzeugen. Eine offene Schnittstelle kann Kooperation erleichtern, benötigt aber klare Sicherheitsgrenzen. Ein leistungsfähiger Agent kann neue Arbeit ermöglichen und zugleich neue Abhängigkeiten erzeugen. Ein einzelner Gesamtscore darf diese Unterschiede nicht verdecken.

## 8. Anschluss an vorhandene Matrixgame-Architektur

Diese Questline wird in bereits vorhandene Strukturen integriert; sie ist kein neues Parallelprojekt.

| Bestehender Baustein | Anschluss |
|---|---|
| Research Inbox → Quest Router und research-signal.schema.json | Video als ResearchSignal erfassen, Grenzen markieren und zur BACKLOG-Quest routen. |
| Knowledge Node and Evidence Schema | Jede Technologie, Behauptung, Quelle, offene Frage und Beziehung erhält eine stabile ID und Evidenzhistorie. |
| Universal Knowledge Engine | Historische Fakten, Modelle, Experimente, Software und Lernpfade miteinander verknüpfen. |
| LUMINI / Model IR | Formale Regeln, Ressourcenmodelle und Simulationseingaben typisieren und dimensional prüfen, statt freie Texte ungeprüft auszuführen. |
| Infinity Canvas und Dual Interface | Tech-Tree, Weltenkarte, Abhängigkeiten und Messvektoren interaktiv darstellen; Anzeige standardmäßig read-only. |
| Learning Quests and Responsible Gamification | Begriffe erkennen, erklären, anwenden, übertragen, testen und lehren. |
| Interplanetary Knowledge Network | Lokale Forschungsarchive, verzögerte Synchronisation, Inhalts-Hashes und Versionskonflikte simulieren. |
| Development Orchestration & Continuity | Kleine, überprüfbare Umsetzungsschritte; die bestehenden P0/P1-Integrationsprioritäten bleiben unberührt. |

### Vorgeschlagene portable Datentypen

Die folgenden Typen sind zunächst Entwurfsnamen; vor Implementierung werden sie gegen vorhandene Verträge abgeglichen:

- **TechnologyNode:** stabile ID, Titel, Epoche, Voraussetzungen, Freischaltungen, Ressourcenbedarf, Quellen, Evidenz- und Implementierungsstatus.
- **TechnologyEdge:** REQUIRES, DERIVES_FROM, RELATED_TO, CHALLENGES oder IMPLEMENTS.
- **ResearchQuest:** Ziel, Lernschritte, Rollen, Inputs, Quellen, reproduzierbares Deliverable und Abnahmekriterien.
- **ExperimentConfig:** Welt, Startzustand, Parameter, Zufalls-Seed und Modellversion.
- **RunManifest:** Code-Revision, Datenquellen, Algorithmus, Einheiten, Zeitschritt, Seed und Umgebung.
- **ResearchEvent:** unveränderliches Ereignis mit Akteur, Zeitpunkt, Aktion und Ergebnis.
- **ContributionPacket:** Wissensänderung mit Provenienz, Lizenz, Inhaltshash, Sichtbarkeit und Konfliktbezug.

Die vorhandenen WorldState-, Observation-, KnowledgeClaim-, ActionProposal-, DecisionRecord-, Event-, MetricVector-, RunManifest- und Replay-Konzepte aus der kollektiven Synthese bleiben vorrangig. Neue Namen dürfen keine inkompatible zweite Wahrheit schaffen.

## 9. Open-Source-Schnittstellen – Kandidaten, keine sofortige Migration

Die vorhandene Java-/LUMINI-/Infinity-Canvas-Arbeit bleibt der Ausgangspunkt. Externe Projekte sollen über Adapter angebunden werden, nicht durch einen unkontrollierten Technologiewechsel.

| Projekt | Geeignete Rolle | Vorsicht / Grenze |
|---|---|---|
| [Godot](https://docs.godotengine.org/en/stable/about/introduction.html) | Optionale 2D-/3D-Präsentation, Weltkarten und spielbare Benutzeroberfläche; Web-Export und Erweiterungsschnittstellen sind verfügbar. | Nicht als neue Quelle der Simulationswahrheit einführen; zunächst nur evaluieren, falls das bestehende Canvas nicht ausreicht. |
| [Mesa](https://mesa.readthedocs.io/stable/) | Python-basierte agentenbasierte Modelle für Zivilisationen, Wirtschaft, Ökologie und kollektive Dynamik; mit Browser-Visualisierung und Analysewerkzeugen. | Forschungs-/Simulationsbibliothek, kein vollständiger Game-Client. |
| [PettingZoo](https://pettingzoo.farama.org/) | Einheitliche Multi-Agent-Umgebungs-API; AEC für abwechselnde Aktionen und Parallel API für gleichzeitige Aktionen. | Für KI-Agenten-Experimente, nicht als Ersatz für das Matrixgame-Datenmodell. |
| [OpenSpiel](https://github.com/google-deepmind/open_spiel) | Spieltheorie, Suche und RL-Forschung; kooperative, Nullsummen- und allgemeine Auszahlungsspiele. | Vor Windows-Integration Kompatibilität prüfen; das Projekt dokumentiert eingeschränkte Windows-10-Unterstützung. |

**Adapterprinzip:** Ein gemeinsames, versioniertes JSON-/JSONL-Protokoll verbindet Simulation und Visualisierung. Der Spielzustand bleibt vom Renderer getrennt. Fremde Engines erhalten nur die nötigen Fähigkeiten und Daten; keine beliebige Codeausführung und keine versteckten Netzwerkaktionen.

## 10. Kleinster sinnvoller Implementierungspfad

**Phase A – Wissensfundament (jetzt dokumentiert):**
- eine ResearchSignal-Aufzeichnung für das Video;
- ein versionierter, maschinenlesbarer Technologiebaum;
- stabile IDs und explizite Markierungen für historische Quelle, zusätzliche belegte Fakten, Modelle, offene Fragen und Fiktion.

**Phase B – erste spielbare Vertikalscheibe (geplant):**
- vier aufeinander aufbauende Knoten: Symbolische Aufzeichnung → programmierbare Steuerung → gespeichertes Programm → benutzbare Oberfläche;
- ein kurzer Lernschritt pro Knoten;
- ein einfacher Ressourcen-/Zuverlässigkeitsvergleich;
- ein reproduzierbarer RunManifest und ein kleiner Testdatensatz;
- Anzeige im bestehenden Infinity Canvas oder einer vorhandenen Projektoberfläche.

**Phase C – vernetztes Forschen (geplant):**
- zwei lokale Forschungsstationen;
- getrennte Wissensstände und verzögerte Verbindung;
- Datenpakete mit Hash, Version, Quelle und Lizenz;
- Konflikte werden als konkurrierende Revisionen erhalten, nicht still überschrieben.

**Phase D – KI-Agenten und fremde Welten (geplant):**
- getrennte Agentenrollen mit begrenzten Werkzeugrechten;
- unabhängige Quellen- und Testprüfung;
- mehrere Umweltprofile für die sechs vorhandenen Infinity-Canvas-Zivilisationen;
- erst später optionale externe Agenten-Frameworks evaluieren.

### Definition of Done einer ersten Vertikalscheibe

- [ ] JSON ist syntaktisch gültig und gegen einen festgelegten Vertrag validierbar.
- [ ] Jeder Knoten hat eine stabile ID, Voraussetzungen und einen Evidenzstatus.
- [ ] Der Spieler kann eine Technologie erklären und ihre Kosten/Nebenwirkungen sehen.
- [ ] Ein Test erkennt fehlende oder zyklische Voraussetzungen.
- [ ] Ein Seed und ein RunManifest ermöglichen die Wiederholung.
- [ ] Der Renderer verändert den kanonischen Simulationszustand nicht.
- [ ] Eine andere Person kann den Lernpfad ohne privaten Chatkontext verstehen.
- [ ] Es wird klar angezeigt, was umgesetzt, getestet, geplant oder fiktional ist.

## 11. Offene Forschungsfragen

1. Welche Teile der dokumentarischen Chronologie sollten anhand von Primärquellen genauer korrigiert oder ergänzt werden?
2. Wie lässt sich eine verständliche, aber nicht falsche Brücke zwischen früher symbolischer KI, datengetriebenem Lernen und heutigen Werkzeug-Agenten bauen?
3. Welche minimalen JSON-Verträge können Java-Simulation, LUMINI, Infinity Canvas, Mesa oder PettingZoo verbinden, ohne unnötige Abhängigkeiten einzuführen?
4. Wie modellieren wir technische Pfadabhängigkeit – etwa einen alten Maschinenpark, Standards, Ausbildung und Service – als spielbare Entscheidung?
5. Wie können fremde Welten andere technische Materialien verwenden, während Energieerhaltung, Wärme, Informationsübertragung und Reproduzierbarkeit als überprüfbare Grenzen erhalten bleiben?
6. Wie verhindern wir, dass ein „kollektives Bewusstsein“ im Spiel zu einer unbelegten Behauptung über reale Bewusstseinszustände oder zu einer zentralisierten Autorität wird?

## 12. Quellen und Referenzpunkte

- [YouTube-Dokumentation: Computer – Eine Maschine verändert die Welt](https://www.youtube.com/watch?v=OGMAJ1DCiLw) — historische Fünf-Teile-Dokumentation; Teiltranskript des Nutzers, 30.12.2026.
- [Internet Society: A Brief History of the Internet](https://www.internetsociety.org/internet/history-internet/brief-history-internet/) — offene Netzwerkarchitektur und TCP/IP.
- [CERN: The birth of the Web](https://home.cern/science/computing/the-birth-of-the-web) — Web-Ursprung bei CERN 1989 und Freigabe der Web-Software 1993.
- [CERN: History of the WorldWideWeb](https://worldwideweb.cern.ch/history/) — Vorschlag 1989 und frühe Implementierung 1990.
- [Dartmouth: The Founding and Future of AI](https://ai.dartmouth.edu/our-story) — Dartmouth-Sommerprojekt 1956 als wichtige historische Markierung der KI-Forschung.
- [Godot stable documentation](https://docs.godotengine.org/en/stable/about/introduction.html), [Mesa documentation](https://mesa.readthedocs.io/stable/), [PettingZoo documentation](https://pettingzoo.farama.org/) und [OpenSpiel](https://github.com/google-deepmind/open_spiel) — potenzielle technische Adapter, deren Eignung im konkreten Projekt getestet werden muss.

## 13. Kontinuitätsnotiz für künftige KI-Sitzungen

Beim nächsten Einstieg nicht die ganze Vision neu formulieren. Zuerst dieses Dokument, docs/DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md, docs/RESEARCH_INBOX_AND_QUEST_ROUTER.md, docs/KNOWLEDGE_NODE_AND_EVIDENCE_SCHEMA.md, docs/UNIVERSAL_KNOWLEDGE_ENGINE.md und den aktuellen Status der relevanten Issues/PRs prüfen.

Die nächste sinnvolle kleine Aufgabe ist **nicht** ein Komplettumbau und auch keine neue Engine. Sie ist die Validierung des Technologiebaum-JSON, gefolgt von einem einzigen spielbaren Lernpfad im bestehenden Framework. Jede neue Erkenntnis soll an bestehende Knoten angefügt, mit Evidenz und Versionshistorie versehen und erst dann als neue Quest priorisiert werden.

## 14. Erweiterung: Datenstrukturen als Zivilisations-Infrastruktur

Die nächste informatische Vertiefung ist [Algorithms & Data Structures as Matrixgame Infrastructure](ALGORITHMS_DATA_STRUCTURES_AS_MATRIXGAME_ARCHITECTURE_2026-12-30.md). Der zugehörige [Data Structures Tech Tree v0.1](../matrixgame-protocol/data-structures-tech-tree.v0.1.json) enthält 19 Lern- und Integrationsknoten.

Die Entwicklungsgeschichte soll nicht bei der Erfindung des Computers stehen bleiben. Sie führt weiter zu den Datenstrukturen, mit denen eine Forschungszivilisation ihr Wissen organisiert: Listen, Hash Maps, Heaps, Tries, Graphen, Textindizes, Ereignisprotokolle und räumliche Indizes. Diese Werkzeuge werden zugleich zum Lerngegenstand und zur möglichen Infrastruktur der Matrixgame-Module.

Der konkrete Grid-Tactics-Suchcode auf `feature/grid-tactics-ai-lab-v0.2-2026-12-30` enthält bereits iteratives Minimax, Alpha-Beta-Pruning, Aktionsordnung und messbare Suchzähler. Im geprüften Stand wurde keine Transposition Table gefunden. Eine optionale Zustands-Cache-Erweiterung bleibt eine Hypothese und muss gegen dieselben Seeds und Zeitbudgets benchmarked werden. Ein Suchzeitlimit ist eine Obergrenze und keine Mindestwartezeit.

Der neue Browser-Research-Batch vom 30.12.2026 verknüpft Datenstrukturen mit Gaming-Lernen, neuronalen Netzen, Fusionsenergie, Immunologie, Krebsforschung, Philosophie des Bewusstseins und theoretischer Physik. Die jeweiligen Aussagen behalten ihre Quellen- und Evidenzgrenzen. Nicht abrufbare Browser-Tabs werden nicht als gelesen ausgegeben.

Die kleinste sinnvolle Umsetzung ist ein Test- und Lern-Vertical-Slice mit `ArrayList`, `HashMap`, `PriorityQueue` und einer Graph-Adjazenzliste. Er soll Korrektheit, p50/p95-Latenz, Durchsatz und Speicherverbrauch messen. Erst danach wird entschieden, ob Trie, Textindex, räumlicher Index oder Transposition Table tatsächlich einen Vorteil bringen.
