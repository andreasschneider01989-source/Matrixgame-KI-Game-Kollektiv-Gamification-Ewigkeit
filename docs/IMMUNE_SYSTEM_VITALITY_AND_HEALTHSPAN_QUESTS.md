# Immunsystem, Vitalität und Healthspan – Matrixgame-Forschungs- und Questarchitektur

**Stand:** 5. Dezember 2026  
**Status:** Forschungs- und Produktkonzept; keine klinische Leitlinie und kein validiertes biologisches Simulationsmodell

## 1. Zielbild

Das Matrixgame soll Menschen dabei unterstützen, Gesundheitswissen zu verstehen, freiwillige Präventionsziele zu verfolgen und wissenschaftliche Entwicklungen kritisch einzuordnen. Das Ziel ist nicht ein unrealistisches Versprechen ewiger Jugend, sondern eine möglichst lange **Healthspan**: Lebensjahre mit Selbstständigkeit, körperlicher Funktion, geistiger Leistungsfähigkeit, sozialer Teilhabe und subjektivem Wohlbefinden.

Leitprinzip:

> Mehr Schutz, mehr Verständnis und mehr selbstbestimmte Handlungsmöglichkeiten – nicht mehr Angst, Zwang oder ein künstlicher Gesundheits-Score.

Das Dokument übersetzt zwei bereitgestellte Transkripte über zwölf schwere Infektionskrankheiten in eine didaktische und technische Architektur. Die Videos sind populärwissenschaftliche Erklärungen; ihre Aussagen werden nicht als vollständige klinische Leitlinie behandelt. Wo möglich, sind aktuelle WHO-, CDC-, NIH- und RKI-Quellen ergänzt.

## 2. Evidenzklassen und Grenzen

Jeder Inhalt im Game erhält einen expliziten Status:

- **FACT:** durch eine benannte, aktuelle Fachquelle gestützte Aussage.
- **MODEL:** vereinfachte, ausführbare Abbildung mit erklärten Annahmen.
- **HYPOTHESIS:** plausible Forschungsfrage, noch nicht ausreichend bestätigt.
- **OPEN:** Datenlage oder Kausalität unklar.
- **FICTION:** narrative Metapher oder Science-Fiction, nicht als reale Biologie auszugeben.

Eine Simulation darf einen Mechanismus illustrieren. Sie beweist weder, dass der Mechanismus beim Menschen genau so abläuft, noch dass eine Intervention klinisch wirksam ist.

## 3. Was das Immunsystem leistet

Das Immunsystem ist kein einzelnes Organ und kein einfacher „Abwehrwert“. Es ist ein verteiltes Netzwerk aus Barrieren, Zellen, Geweben, Botenstoffen und Gedächtnisfunktionen.

### 3.1 Schutzschichten

1. **Barrieren:** Haut, Schleimhäute, Flimmerhärchen, Magensäure und die Zusammensetzung normaler Mikrobengemeinschaften erschweren das Eindringen von Erregern.
2. **Angeborene Abwehr:** Erkennung typischer Gefahrensignale, Entzündung, Fresszellen, natürliche Killerzellen und frühe antivirale Antworten.
3. **Adaptive Abwehr:** B- und T-Lymphozyten erkennen spezifische Antigene; Antikörper und zelluläre Antworten können Erreger kontrollieren.
4. **Regulation:** Immunreaktionen müssen stark genug sein, um zu schützen, und gleichzeitig begrenzt werden, damit körpereigenes Gewebe nicht unnötig geschädigt wird.
5. **Immunologisches Gedächtnis:** Nach Infektion oder Impfung können Gedächtniszellen und Antikörperantworten eine spätere Reaktion beschleunigen.

**Designregel:** Immunität ist nicht mit „möglichst starker Entzündung“ gleichzusetzen. Gute Abwehr benötigt Erkennung, passende Reaktion, Begrenzung und Erholung.

### 3.2 Immunalterung

Mit dem Alter verändern sich angeborene und adaptive Immunantworten. Häufig verwendete Begriffe sind:

- **Immunoseneszenz:** altersbezogene Veränderung und in Teilen nachlassende Leistungsfähigkeit des Immunsystems.
- **Inflammaging:** niedriggradige, chronische Entzündungsaktivität, die in vielen Alterskontexten beobachtet wird.
- **Immun-Organ-Wechselwirkung:** Immunzellen, Stoffwechsel, Nervensystem, Hormone, Gefäße und Gewebe beeinflussen sich gegenseitig.

Eine frei zugängliche Übersichtsarbeit aus npj Aging vom 19. Juni 2026 beschreibt Immunalterung als kontextabhängigen Treiber, Verstärker oder auch Folge von Organveränderungen. Die Autoren betonen, dass Ursache und Wirkung je nach Gewebe, Person und Krankheitskontext unterschiedlich sein können. Die klinischen Interventionsdaten sind heterogen; eine umfassende, dauerhafte Umkehr der menschlichen Immunalterung ist damit nicht belegt.

**Matrixgame-Schluss:** Statt „Immunsystem 90/100“ braucht das Modell mehrere getrennte Dimensionen: Barrierefunktion, Impf- und Immunisierungsschutz, Entzündungsregulation, Erholung, Organfunktion und klinisch relevante Resilienz.

## 4. Die zwölf Krankheiten aus den Transkripten – Mechanismus und Schutz

Die folgende Übersicht beschreibt ausschließlich Krankheitsmechanismen, gesundheitliche Folgen und Präventions- bzw. Versorgungsprinzipien. Sie enthält keine Anleitung zur Vermehrung, Veränderung oder Verbreitung von Krankheitserregern.

| Krankheit | Erreger / betroffene Ebene | Wie Schaden entsteht | Schutz- und Versorgungsprinzip |
|---|---|---|---|
| Tollwut | Virus; Nervensystem | Das Virus erreicht das zentrale Nervensystem und stört unter anderem Schlucken, Bewusstsein und später lebenswichtige Funktionen. | Nach möglichem Biss oder Kratzer sofort Wunde gründlich mit Wasser und Seife waschen und umgehend medizinische Hilfe zur Prüfung einer Postexpositionsprophylaxe suchen. Symptome abzuwarten ist gefährlich. |
| Cholera | Bakterium; Darm, Flüssigkeit und Elektrolyte | Das Toxin stört den Salztransport in Darmzellen; Wasser und Elektrolyte gehen über den Darm verloren. Schwere Austrocknung kann rasch zum Kreislaufschock führen. | Sicheres Wasser, Sanitärversorgung und Hygiene; frühzeitiger Ersatz von Flüssigkeit und Salzen, bei schweren Verläufen medizinische intravenöse Rehydrierung. |
| Pest | Bakterium; Lymphknoten, Blut oder Lunge | Je nach Form entstehen schmerzhafte Lymphknotenschwellungen, eine Blutstrominfektion oder eine schwere Lungeninfektion. | Frühzeitige ärztliche Diagnose und Antibiotikabehandlung; Schutz vor infizierten Flöhen und kein Umgang mit Tierkadavern. |
| Tetanus | Bakterium und Neurotoxin; Nervensystem | Das Toxin beeinträchtigt hemmende Nervensignale; Muskeln können sich nicht normal entspannen. | Impfstatus aktuell halten und Wunden sachgerecht medizinisch beurteilen lassen. Tetanus wird nicht von Mensch zu Mensch übertragen. |
| Ebola | Virus; mehrere Organsysteme | Schwere Verläufe können Flüssigkeitsverlust, Kreislaufstörungen und Organfunktionsstörungen verursachen; bei Überlebenden können Folgen bleiben. | Früherkennung, spezialisierte medizinische Versorgung, Infektionsschutz und – abhängig von der Virusart – passende Impfstoffe und spezifische Therapien. Ein Impfstoff gegen eine Ebola-Virusart schützt nicht automatisch gegen alle anderen. |
| COVID-19 | SARS-CoV-2; Atemwege und weitere Organsysteme | Die meisten Erkrankten erholen sich, schwere Verläufe können aber Lunge und andere Organsysteme beeinträchtigen. Eine Post-COVID-Erkrankung kann länger anhaltende Beschwerden verursachen. | Risikogerechte Prävention, Impfempfehlungen, Lüftung und medizinische Abklärung bei schweren oder anhaltenden Beschwerden. |
| Nekrotisierende Fasziitis | Verschiedene Bakterien; tiefe Weichteile | Eine seltene, schnell fortschreitende Infektion kann Gewebe zerstören und eine Sepsis auslösen. Starke Schmerzen können stärker sein, als die sichtbare Hautveränderung vermuten lässt. | Bei rasch zunehmender Rötung, Fieber und ungewöhnlich starken Schmerzen sofort medizinische Hilfe; Behandlung im Krankenhaus mit Antibiotika und häufig dringlicher Operation. |
| Hantavirus-Lungensyndrom | Bestimmte Hantaviren; Lunge und Kreislauf | Nach Kontakt mit Ausscheidungen infizierter Nagetiere können manche Hantaviren schwere Lungenschäden und Kreislaufprobleme auslösen. | Kontakt mit Nagetieren und deren Ausscheidungen vermeiden; bei Reinigungsarbeiten offizielle Gesundheits- und Arbeitsschutzanweisungen befolgen. Bei Beschwerden plus passender Exposition medizinische Hilfe informieren. |
| Bulbäre Poliomyelitis | Poliovirus; Rückenmark oder Hirnstamm | Seltene schwere Verläufe können Nervenzellen schädigen, die Muskeln, Schlucken und Atmung steuern. | Impfstatus prüfen und Impfschutz vervollständigen, wenn erforderlich. |
| Typhus abdominalis | Salmonella Typhi; Darm und systemische Infektion | Eine Infektion über verunreinigte Nahrung oder Wasser kann anhaltendes Fieber und in schweren Verläufen Darmblutung oder Darmdurchbruch verursachen. Antibiotikaresistenzen erschweren die Behandlung. | Sichere Nahrung und Wasser, Reiseberatung und je nach Reiseziel bzw. Risiko Impfung; Antibiotika nur ärztlich und nach geeigneter Diagnostik. |
| Nipah | Nipah-Virus; Gehirn und Atemwege | Eine schwere Infektion kann eine Gehirnentzündung, Bewusstseinsstörungen und Atemprobleme auslösen. | Öffentliche Gesundheitsüberwachung, Schutzmaßnahmen bei bekannten Ausbrüchen und rasche spezialisierte Abklärung bei passender Reise- oder Expositionsgeschichte. Der CDC-Überblick nennt derzeit keine zugelassene spezifische Behandlung. |
| HIV / AIDS | Retrovirus; CD4-T-Zellen und Immunregulation | HIV schädigt zentrale Immunzellen. AIDS bezeichnet ein fortgeschrittenes Krankheitsstadium mit schwerer Immunschwäche und opportunistischen Erkrankungen – nicht den Erreger selbst. | Testangebote, Prävention, frühe Diagnose und antiretrovirale Therapie. Wirksame Therapie kann die Lebenserwartung stark verbessern; anhaltende Virussuppression verhindert die sexuelle Übertragung von HIV. |

### 4.1 Wichtige Korrekturen und Kontext

- **HIV ist nicht AIDS.** HIV ist das Virus; AIDS ist ein mögliches spätes Stadium einer unbehandelten oder nicht ausreichend kontrollierten Infektion. Die NIH-Leitlinie vom 24. September 2026 beschreibt, dass wirksame antiretrovirale Therapie die HIV-assoziierte Krankheitshäufigkeit und Sterblichkeit deutlich reduziert und die Lebenserwartung nahezu an die von Menschen ohne HIV heranführen kann.
- **Ebola ist nicht gleich Ebola.** Die WHO unterscheidet mehrere Ebola-Virusarten. Der WHO-Ausbruchseintrag für 2026 beschreibt einen Ausbruch mit Bundibugyo-Virus in der Demokratischen Republik Kongo und Uganda. Die für eine andere Ebola-Virusart zugelassene Impfung ist nicht automatisch als Schutz gegen Bundibugyo bestätigt.
- **Tetanus entsteht nicht durch Rost an sich.** Entscheidend ist die Kontamination einer Wunde mit bakteriellen Sporen. Die WHO betont, dass Impfung schützt und Erkrankte nach überstandenem Tetanus keine verlässliche natürliche Immunität entwickeln.
- **Eine hohe Letalität bedeutet nicht automatisch hohe Ansteckungsfähigkeit.** Krankheitsfolgen, Übertragungsweg, Umweltbedingungen, Inkubationszeit und verfügbare Behandlung sind getrennte Größen.
- **Ein Symptom ist keine Diagnose.** Fieber, Müdigkeit, Husten, Schmerzen und Durchfall kommen bei zahlreichen Erkrankungen vor. Das Game darf aus einzelnen Symptomen keine automatische Diagnose ableiten.

## 5. Die Didaktikreihe – Sprache und Mathematik → Physik → Chemie → Biologie → Psychologie

Die Disziplinen werden nicht als starre Einbahnstraße verstanden. Sie bilden ein wiederholbares Lernsystem: Begriffe klären, Größen messen, Mechanismen verstehen, biologische Folgen einordnen und menschliche Entscheidungen verbessern.

### Stufe 1 – Sprache, Logik und Begriffsbildung

Lernziele:
- Krankheit, Infektion, Symptom, Erreger, Toxin, Immunität, Impfung und Behandlung sauber unterscheiden.
- Ursache, Korrelation, Risiko und Unsicherheit nicht vermischen.
- Aussagen einer Quelle auf Datum, Herkunft und Geltungsbereich prüfen.

**Quest:** „Begriffe entwirren“ – ordne jedem Fall Erregerart, Übertragungsweg, betroffenes Organsystem, Komplikation und Präventionsprinzip zu.

### Stufe 2 – Mathematik und Wahrscheinlichkeit

Lernziele:
- absolute und relative Risiken unterscheiden;
- Prävalenz, Inzidenz, Letalität und Sterblichkeit nicht verwechseln;
- Unsicherheit, Stichprobengröße und Konfidenzintervalle verstehen;
- vermeiden, aus einem Extremfall eine allgemeine Wahrscheinlichkeit abzuleiten.

Ein einfaches, ausdrücklich vereinfachtes Risikoschema:

P(schwerer Verlauf) = P(Exposition) × P(Infektion | Exposition) × P(schwerer Verlauf | Infektion)

Die Faktoren hängen von Erreger, Expositionsart, Immunstatus, Alter, Begleiterkrankungen und Versorgung ab. Das Produkt ist kein universeller persönlicher Risikorechner und darf nur mit passenden Daten verwendet werden.

**Quest:** „Risiko entdramatisieren“ – vergleiche zwei hypothetische Szenarien und kennzeichne alle unbekannten Parameter.

### Stufe 3 – Physik

Lernziele:
- Transport, Druck, Diffusion, Strömung und Mechanik begreifen.
- nachvollziehen, warum Wasser- und Salzverlust den Kreislauf gefährdet;
- verstehen, warum gestörter Gasaustausch trotz vorhandener Luft zu Sauerstoffmangel führen kann;
- Nervenleitung und Muskelbewegung als gekoppelte Systeme betrachten.

**Quest:** „Kreislauf und Gasaustausch“ – ein rein didaktisches Modell zeigt, wie Flüssigkeitsvolumen, Blutdruck und Sauerstofftransport zusammenhängen. Keine Patientenprognose.

### Stufe 4 – Chemie und Biochemie

Lernziele:
- Elektrolyte, Proteine, Enzyme, Rezeptoren und Signalstoffe unterscheiden;
- erklären, dass bestimmte bakterielle Toxine normale Zell- und Nervensignale verändern;
- pH-Wert, Osmose, Stoffwechsel und Energieversorgung einordnen;
- verstehen, warum Antibiotika gegen Bakterien, nicht aber gegen Viren wirken.

**Quest:** „Signal statt Muskelkraft“ – veranschauliche, wie die chemische Signalübertragung an einer Nerv-Muskel-Verbindung reguliert wird und wie Toxine sie stören können. Keine Toxinherstellung oder Wirkstoffoptimierung.

### Stufe 5 – Biologie

Lernziele:
- angeborene und adaptive Immunität unterscheiden;
- Schleimhaut, Gewebe, Lymphknoten, Blut und Organe als verbundenes System verstehen;
- Impfgedächtnis, Immunregulation, Erregerabwehr und Gewebereparatur zuordnen;
- Immunalterung und chronische Entzündung als komplexe, nicht eindimensionale Prozesse einordnen.

**Quest:** „Die fünf Schutzschichten“ – Barriere, angeborene Abwehr, adaptive Abwehr, Regulation und Gedächtnis an einem sicheren abstrakten Modell durchspielen.

### Stufe 6 – Psychologie und Verhalten

Lernziele:
- Angst als verständliche Reaktion erkennen, aber nicht mit einer Risikoanalyse verwechseln;
- Gewohnheiten, Motivation, Selbstwirksamkeit und soziale Unterstützung verstehen;
- Informationen so gestalten, dass sie Entscheidungen erleichtern statt lähmen;
- bei Symptomen und Unsicherheit rechtzeitig professionelle Hilfe einbeziehen.

**Quest:** „Vom Wissen zur Handlung“ – eine selbstgewählte, kleine Präventionsgewohnheit formulieren, freiwillig testen und ohne Schuld- oder Strafmechanik reflektieren.

## 6. Vitalität und gesunde Lebensspanne

Die wissenschaftlich sinnvollste Strategie besteht zunächst darin, gut belegte Schutzfaktoren zuverlässig umzusetzen und experimentelle Anti-Aging-Versprechen kritisch zu prüfen.

### 6.1 Robuste Gesundheitshebel

**Bewegung:** Die WHO-Faktenübersicht vom 4. November 2026 nennt für Erwachsene 150–300 Minuten Bewegung mit moderater Intensität pro Woche oder eine entsprechende Kombination mit intensiver Bewegung. Zusätzlich werden muskelkräftigende Aktivitäten an mindestens zwei Tagen pro Woche empfohlen. Die Dosis muss zu Gesundheit, Leistungsstand und Belastbarkeit passen.

**Kraft, Gleichgewicht und Beweglichkeit:** Muskelkraft, Koordination und funktionelle Bewegung helfen, Selbstständigkeit zu bewahren. Das Game sollte Fortschritt an Regelmäßigkeit und Funktion messen, nicht an maximaler Belastung.

**Ernährung:** Eine abwechslungsreiche Ernährung mit Gemüse, Obst, Hülsenfrüchten, Vollkorn, geeigneten Proteinquellen und überwiegend wenig stark verarbeiteten Lebensmitteln unterstützt die allgemeine Gesundheit. Nahrungsergänzung ist kein Ersatz für Ernährung und sollte nicht pauschal als Anti-Aging-Lösung beworben werden.

**Schlaf und Erholung:** Regelmäßiger, ausreichender Schlaf unterstützt Stoffwechsel, Stimmung, Lernen und körperliche Regeneration. Bei anhaltenden Schlafproblemen ist Ursachenklärung sinnvoller als ein immer komplexeres Selbstoptimierungsprogramm.

**Nikotin und andere Risikofaktoren:** Rauchverzicht, ein möglichst risikoarmer Umgang mit Alkohol, Blutdruckkontrolle und die Behandlung relevanter Erkrankungen sind wirksame Präventionsfelder. Auch Luftqualität, soziale Umgebung und Zugang zu Gesundheitsversorgung beeinflussen die Gesundheit.

**Impf- und Vorsorgestatus:** Der RKI-/STIKO-Stand 2026 empfiehlt Erwachsenen unter anderem, Tetanus und Diphtherie im empfohlenen Abstand aufzufrischen und fehlende Grund- oder Nachholimpfungen zu prüfen. Weitere Empfehlungen hängen unter anderem von Alter, Vorerkrankungen, Risiko und Impfbiografie ab. Die jeweils aktuelle STIKO-Empfehlung und ärztliche Beratung sind maßgeblich.

### 6.2 Was Langlebigkeitsforschung untersucht

Aktuelle Forschungsfelder umfassen:

- **Immunoseneszenz und Inflammaging:** Wie verändern sich Immunzellen, Entzündungsregulation und Gewebeinteraktionen im Alter?
- **Zelluläre Seneszenz:** Wie lassen sich dauerhaft geschädigte oder seneszente Zellen erkennen und ihre schädlichen Signale beeinflussen, ohne nützliche Schutz- und Reparaturfunktionen zu zerstören?
- **mTOR- und Stoffwechselwege:** Wie beeinflussen Nährstoffsensorik, Zellwachstum und Autophagie die Alterungsprozesse?
- **Stammzell- und Gewebereparatur:** Wie kann Regeneration verbessert werden, ohne unkontrolliertes Zellwachstum oder Krebsrisiken zu erhöhen?
- **Immuntherapie und Impfantwort:** Wie lassen sich Schutz und Impfantwort im höheren Lebensalter verbessern?
- **Biomarker des biologischen Alters:** Welche Marker sind reproduzierbar, klinisch relevant und tatsächlich mit funktionellen Ergebnissen verbunden?

Eine systematische Übersicht zu klinischen Studien über Senolytika und Senomorphika vom 5. Oktober 2026 fand nur sechs abgeschlossene klinische Studien in ihrer Evidenzsynthese. Die Autorinnen und Autoren betonen kleine Stichproben, kurze Nachbeobachtung und unzureichende Daten zu Langzeitsicherheit. Solche Ansätze sind deshalb Forschungsgegenstand – keine etablierte Selbstbehandlung und kein belegter Weg, menschliche Jugend zurückzudrehen.

**Forschungsregel:** Ein veränderter Biomarker ist noch kein Beweis für längeres oder gesünderes Leben. Entscheidend sind robuste, langfristige klinische und funktionelle Ergebnisse.

## 7. Plug-in-Gamifizierung: aus Wissen wird ein freiwilliges System

Das Plugin-System soll Module austauschbar machen. Jedes Modul bekommt einen klaren Zweck, einen Datenvertrag, Evidenzstatus, Datenschutzregeln, Tests und eine Möglichkeit zum Abschalten.

### 7.1 Vorgeschlagene Plug-ins

| Plug-in | Aufgabe | Ergebnis im Game |
|---|---|---|
| Immune Basics | Immunbiologie und Immunalterung didaktisch erklären | Lernpfade und Wissenskarten |
| Vaccine & Prevention | Offizielle Impf- und Vorsorgequellen aktuell halten | Persönliche, freiwillige Fragenliste für den Arzttermin |
| Healthspan Quest | Selbstgewählte Bewegung-, Schlaf- und Erholungsziele begleiten | Wochenrückblick und kleine Quests |
| Disease Mechanism Atlas | Erregerklassen und Organsysteme erklären | Sichere Krankheits- und Schutzkarten |
| Evidence Monitor | Quellen, Studiendesigns, Aktualität und Unsicherheit prüfen | FACT / MODEL / HYPOTHESIS / OPEN |
| Care Navigation | Informationen zu ärztlicher Abklärung und Notfallhinweisen anzeigen | Verständliche nächste Schritte, keine Diagnose |
| Collective Learning | Anonyme, freiwillige Lernergebnisse zusammenführen | Verbesserte Erklärungen und gemeinsame Lernquests |

### 7.2 Standardvertrag eines Plugins

Jedes Plugin beschreibt:
- Plugin-ID, Version und Zweck;
- Eingabedaten und zulässige Datenquellen;
- Einheiten, Zeitstempel und Provenienz;
- Evidenzklasse und Gültigkeitsbereich;
- erforderliche Einwilligung und Widerrufsmöglichkeit;
- lokale Verarbeitung bzw. externe Übertragung;
- Lösch- und Aufbewahrungsregeln;
- Tests, Fehlerfälle und Sicherheitsgrenzen;
- menschliche Freigabe für jede Handlung außerhalb des Lernsystems.

Beispiel für einen sicheren Quest-Datensatz:

~~~yaml
schema_version: "matrixgame.health-quest.v1"
record_type: "EDUCATIONAL_GOAL"
goal_id: "movement_consistency"
user_opt_in: true
user_defined: true
data_minimization: true
external_health_data: false
clinical_diagnosis: false
prescription_action: false
evidence_status: "FACT"
review_required: false
pause_allowed: true
delete_allowed: true
~~~

### 7.3 Bewusste Automatisierung statt Kontrollverlust

Der Automatisierungsgrad wird pro Funktion festgelegt:

1. **Informieren:** Das Game erklärt einen Sachverhalt.
2. **Vorschlagen:** Es bietet einen freiwilligen Quest-Vorschlag an.
3. **Erinnern:** Nur nach ausdrücklicher Aktivierung und zu selbstgewählten Zeiten.
4. **Zusammenfassen:** Es erstellt einen persönlichen Rückblick aus freigegebenen Daten.
5. **Handeln:** Keine medizinische Handlung, Diagnose, Medikamentenänderung oder externe Datenweitergabe ohne geeignete menschliche Freigabe.

Alle Ziele bleiben sichtbar, änderbar, pausierbar und löschbar. Es gibt keine Bestrafung für Pausen, keine manipulativen Streaks, keine Ranglisten für Gesundheit und keinen Zwang zur Datenfreigabe.

### 7.4 Datenschutz- und Sicherheitsprinzipien

- Keine Gesundheitsdaten standardmäßig in öffentliche GitHub-Dateien oder kollektive Trainingsdaten übernehmen.
- Wearables, Kalender oder Gesundheitsakten nur nach klarer Einwilligung verbinden.
- Keine automatische Diagnose aus Symptomen, Fotos, Sprache oder Vitaldaten.
- Keine automatische Änderung von Medikamenten, Therapie oder Impfstatus.
- Keine Einstufung realer Menschen als „schwach“, „krank“ oder „Risiko-Agent“.
- Keine Optimierung von Erregerfitness, Infektiosität, Virulenz, Toxinproduktion, Immunumgehung oder Krankheitsschwere.
- Im Zweifel Unsicherheit anzeigen und an qualifizierte medizinische Hilfe verweisen.

## 8. Kollektives KI-Game und Matrixgame: sichere Krankheitssimulation

Das Ziel ist ein **Defense- und Resilience-Simulator**, kein Pathogen-Engineering-Spiel.

### 8.1 Modellierte Ebenen

1. **Person und Haushalt:** verständliche Präventionsinformationen, freiwillige Gesundheitsziele und Zugang zu Hilfe.
2. **Gemeinschaft:** Impfangebote, Hygiene, Kommunikation, Versorgung und soziale Unterstützung.
3. **Gesundheitssystem:** Personal, Diagnostik, Behandlungskapazität, Medikamente, Impfstoffe und Versorgungsketten.
4. **Umwelt:** Wasser- und Lebensmittelhygiene, Wohn- und Arbeitsbedingungen, Tiergesundheit und Luftqualität.
5. **Forschung:** Diagnose, Impfstoffe, Therapien und evidenzbasierte Interventionen.

### 8.2 Sichere Modellvariablen

Mögliche Zustände sind:
- Schutzbarrieren und Präventionsabdeckung;
- Impf- und Immunisierungsschutz als aggregierte, kontextgebundene Variable;
- Zeit bis zur Erkennung;
- Zeit bis zur medizinischen Versorgung;
- Kapazität für Behandlung und Nachsorge;
- Kommunikation, Vertrauen und Informationsqualität;
- Erholung, Funktionsfähigkeit und Versorgungsresilienz.

Nicht modelliert werden die Optimierung von Erregerfitness, Infektiosität, Virulenz, Toxinproduktion, Umgehung von Immunabwehr oder konkrete Verbreitungsstrategien.

### 8.3 Spielmechanik

- **Kooperative Rolle:** Lernende, medizinische Fachleute, öffentliche Gesundheitsdienste, Forschung und Versorgung erhalten unterschiedliche Perspektiven.
- **Gemeinsame Ziele:** rechtzeitige Hilfe, Präventionszugang, transparente Kommunikation, Schutz vulnerabler Gruppen und robuste Versorgung.
- **Konfliktmechanik:** Ressourcenknappheit, Wissenslücken, Verzögerungen und widersprüchliche Informationen werden als Systemprobleme modelliert.
- **Fairness:** Alle Agenten haben nachvollziehbare Regeln; keine verdeckte Manipulation und keine unfreiwilligen Interventionen.
- **Erfolg:** bessere Versorgung und mehr Selbstbestimmung, nicht ein möglichst hoher zentraler Score.

## 9. Messmodell: Vitalität ist mehrdimensional

Das Game soll keinen magischen „Gesundheitswert“ erzeugen. Es zeigt getrennte Dimensionen, Verlauf und Unsicherheit.

| Dimension | Mögliche Beobachtung | Grenze |
|---|---|---|
| Ausdauer | freiwillig dokumentierte Aktivität oder standardisierte, fachlich betreute Belastungswerte | nicht aus einem einzelnen Tag auf Gesundheit schließen |
| Kraft und Funktion | Bewegungsfähigkeit, Kraftübungen, Gleichgewicht | keine Bewertung oder Beschämung |
| Erholung | Schlafrhythmus und subjektive Erholung | Wearable-Schlafwerte sind Schätzungen |
| Prävention | Impfstatus anhand eigener Unterlagen oder ärztlicher Auskunft | Game entscheidet nicht über Impfungen |
| Stoffwechsel / Kreislauf | fachlich erhobene Werte wie Blutdruck oder Laborparameter | klinische Interpretation bleibt medizinisch |
| Wohlbefinden | selbst eingeschätzte Energie, Stimmung und Lebensqualität | subjektive Angaben bleiben freiwillig und privat |
| Resilienz | Fähigkeit, nach Belastung zu Alltag und Funktion zurückzukehren | keine pauschale Diagnose oder Prognose |

## 10. Lern- und Forschungsquests

### Q-IMM-01 – Immunsystem-Grundlagen
Erkläre Barrieren, angeborene Abwehr, adaptive Immunität, Regulation und Gedächtnis anhand eines didaktischen Modells.  
**Abnahme:** Begriffskarten, Quellen, Einheiten/Definitionen und Verständnisfragen.

### Q-IMM-02 – Zwölf Krankheitsmechanismen
Ordne die zwölf Krankheiten nach Erregerklasse, Organsystem, Schadensmechanismus und Schutzprinzip.  
**Abnahme:** Jede Aussage hat Evidenzstatus und mindestens eine überprüfbare Fachquelle.

### Q-AGE-01 – Immunalterung
Erstelle einen Quellenvergleich zu Immunoseneszenz, Inflammaging und Immun-Organ-Wechselwirkungen.  
**Abnahme:** Beobachtungen, Hypothesen und klinische Nachweise sind klar getrennt.

### Q-AGE-02 – Healthspan statt Anti-Aging-Versprechen
Vergleiche alltagsnahe Prävention mit experimentellen Ansätzen wie Senolytika und mTOR-Modulation.  
**Abnahme:** Humanstudien, Endpunkte, Stichproben, Langzeitrisiken und Evidenzgrenzen dokumentiert.

### Q-PLUG-01 – Health-Quest-Plugin
Definiere Plugin-Manifest, Einwilligung, Pause, Datenlöschung, Evidenzlabels und UI-Ausgaben.  
**Abnahme:** Kein Diagnose- oder Verschreibungsweg; Tests für Opt-out und Datenminimierung.

### Q-COL-01 – Kollektiver Resilienz-Simulator
Modelliere Prävention und Versorgung in einer synthetischen Gemeinschaft mit reproduzierbaren Szenarien.  
**Abnahme:** Seed, Parameter, Modellgrenzen und Ausgaben dokumentiert; keine individuellen Gesundheitsdaten und keine Pathogenoptimierung.

### Q-VIT-01 – Persönliche Mini-Quest
Eine selbstgewählte, realistische Gewohnheit für Bewegung, Schlaf oder Erholung freiwillig begleiten.  
**Abnahme:** Ziel ist vom Menschen gesetzt, jederzeit pausierbar und wird ohne Strafmechanik ausgewertet.

## 11. Nächste technische Ausbaustufe

Empfohlene Reihenfolge:

1. Quellen- und Begriffsschema für Gesundheit erweitern.
2. Kleine, deterministische Lernsimulation mit synthetischen Zuständen erstellen.
3. Einwilligungs- und Löschmechanik mit Tests absichern.
4. Plugin-Schnittstelle mit versioniertem Manifest und klaren Datentypen definieren.
5. Erst danach eine einfache Visualisierung ergänzen.
6. Später freiwillige, datensparsame Verknüpfungen mit externen Gesundheitsdaten evaluieren.

Die bestehende Matrixgame-Science-Bibliothek ist laut ihrem README ein experimentelles, dependency-freies MVP mit ausgewählten Mathematik-, Physik-, Biochemie-, Evolutions- und Entscheidungsbausteinen. Die Healthspan-Erweiterung ist zunächst ein Konzept und wird nicht als bereits implementierte klinische Funktion ausgegeben.

## 12. Quellen und Referenzen

### Primärquellen zu Krankheiten
- WHO, [Rabies](https://www.who.int/news-room/fact-sheets/detail/rabies), 17. September 2026.
- WHO, [Cholera](https://www.who.int/news-room/fact-sheets/detail/Cholera), 29. September 2026.
- WHO, [Plague](https://www.who.int/news-room/fact-sheets/detail/Plague), 29. September 2026.
- WHO, [Tetanus](https://www.who.int/news-room/fact-sheets/detail/tetanus), 15. Juli 2026.
- WHO, [Ebola disease](https://www.who.int/news-room/fact-sheets/detail/ebola-disease), 24. April 2025.
- WHO, [Ebola outbreak – DRC 2026](https://www.who.int/emergencies/situations/ebola-outbreak---drc-2026).
- WHO, [Ebola vaccines](https://www.who.int/news-room/questions-and-answers/item/ebola-vaccines), 9. November 2026.
- WHO, [Post COVID-19 condition](https://www.who.int/news-room/fact-sheets/detail/post-covid-19-condition-%28long-covid%29), 26. Februar 2025.
- WHO, [COVID-19 Global Risk Assessment, version 10](https://www.who.int/publications/m/item/covid-19-global-risk-assessment--version-10), 6. August 2026.
- CDC, [Necrotizing Fasciitis](https://www.cdc.gov/group-a-strep/about/necrotizing-fasciitis.html), 7. August 2025.
- CDC, [Hantavirus Pulmonary Syndrome – Clinical Overview](https://www.cdc.gov/hantavirus/hcp/clinical-overview/hps.html), 8. Mai 2026.
- CDC, [About Polio](https://www.cdc.gov/polio/about/).
- CDC, [Treating Typhoid Fever](https://www.cdc.gov/typhoid-fever/treatment/index.html), 1. Dezember 2026.
- CDC, [Nipah Virus – Clinical Overview](https://www.cdc.gov/nipah-virus/hcp/clinical-overview/).
- NIH, [Guidelines for the Use of Antiretroviral Agents in Adults and Adolescents With HIV](https://clinicalinfo.hiv.gov/en/guidelines/hiv-clinical-guidelines-adult-and-adolescent-arv/introduction), aktualisiert 24. September 2026.

### Immunalterung, Healthspan und Prävention
- Wu et al., [Immunosenescence in systemic and multi-organ aging](https://www.nature.com/articles/s41514-026-00433-2), npj Aging, 19. Juni 2026.
- Trivedi et al., [Therapeutic reversal of cellular senescence: systematic review of human clinical trials](https://pubmed.ncbi.nlm.nih.gov/42834340/), British Journal of Clinical Pharmacology, 5. Oktober 2026.
- WHO, [Physical activity](https://www.who.int/news-room/fact-sheets/detail/physical-activity), 4. November 2026.
- WHO, [Healthy ageing and functional ability](https://www.who.int/news-room/questions-and-answers/item/healthy-ageing-and-functional-ability).
- NIH, [Healthy Aging](https://health.nih.gov/health-topics/healthy-aging) — Bewegung, Ernährung, Schlaf, Blutdruck und Rauchstopp als gesundheitsbezogene Ansatzpunkte.
- RKI / STIKO, [Vaccination recommendations 2026](https://www.rki.de/EN/Topics/Infectious-diseases/Immunisation/STIKO/STIKO-recommendations/recommendations_content.html).
- Bundesministerium für Gesundheit, [Schutzimpfungen und spezifische Vorsorge](https://www.bundesgesundheitsministerium.de/themen/praevention/impfungen/schutzimpfungen).

## 13. Definition of Done

Diese Erweiterung ist erst dann als umgesetzt zu bezeichnen, wenn:

- Quellen und Aktualisierungsdatum gespeichert sind;
- jede medizinische Aussage einen Evidenzstatus trägt;
- Modellvariablen, Einheiten und Gültigkeitsbereich dokumentiert sind;
- Tests Reproduzierbarkeit, Grenzwerte, Opt-out und Datenminimierung abdecken;
- das Plugin keine Diagnose, Therapieentscheidung oder Medikamentenänderung ausführt;
- persönliche Gesundheitsdaten nicht in öffentliche Artefakte gelangen;
- die Benutzeroberfläche verständlich, barrierearm und jederzeit pausierbar ist.

**Leitmotiv:** Nicht die Angst vor Krankheit gamifizieren, sondern Wissen, Schutz, Fürsorge, Forschung und selbstbestimmte Gesundheit.
