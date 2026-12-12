# Ritalin Quest: Zugang zu ADHS-Versorgung, Evidenz und Selbstbestimmung

**Version:** 1.0  
**Stand:** 12. Dezember 2026  
**Status:** öffentliche Forschungs- und Designnotiz; keine persönliche Fallakte, keine medizinische Beratung und keine Verschreibungsempfehlung  
**Leitmotiv:** Nicht das Medikament als Trophäe behandeln, sondern einen sicheren, nachvollziehbaren und wirksamen Behandlungsweg ermöglichen.

## 1. Zweck und zentrale Erkenntnis

Das Matrixgame-Journal beschreibt wiederholt die Erfahrung, dass eine erhoffte ADHS-Behandlung nicht rechtzeitig verfügbar wird. Dafür wird das Bild einer „Auslöschung“ verwendet.

Diese Formulierung kann als **subjektive Beschreibung eines erlebten Verlusts** verstanden werden: Hoffnung, Zeit, Energie und Handlungsfähigkeit fühlen sich durch einen nicht abgeschlossenen Versorgungsweg entwertet an. Das Erleben verdient ernsthafte Beachtung. Es ist aber **kein Beleg für eine absichtliche Auslöschung, eine intergalaktische Übertragung oder einen einzelnen äußeren Verursacher**.

Für eine überprüfbare Analyse unterscheiden wir:

- **Versorgungslücke:** Eine benötigte Abklärung oder Behandlung ist noch nicht ausreichend verfügbar.
- **Verfahrensverzögerung:** Ein Schritt wartet auf Termin, Dokument, Rückmeldung oder Zuständigkeit.
- **Klinische Unsicherheit:** Diagnose, Nutzen-Risiko-Verhältnis oder geeignete Therapie sind noch nicht abschließend beurteilt.
- **Verschreibungs-/Abgabeproblem:** Erst wenn eine konkrete Verordnung vorliegt, kann getrennt geprüft werden, ob ein Rezept, eine Apothekenabgabe oder eine Lieferkette nicht funktioniert hat.

Ein nicht erhaltenes Medikament ist nicht automatisch ein verlorenes oder verschwundenes Paket. Der tatsächliche Prozessstatus muss anhand seiner einzelnen Stationen festgestellt werden.

**Ziel des Quests:** eine fachlich begründete, verständliche und gemeinsam abgestimmte Versorgungslösung – nicht zwingend eine bestimmte Marke oder ein bestimmtes Medikament.

## 2. Der Versorgungspfad als überprüfbare Zustandsmaschine

Die Quest bildet nicht „Wunsch → Ritalin“, sondern einen transparenten Behandlungspfad ab:

1. **ANLIEGEN ERFASST** – Beschwerden, bisherige Erfahrungen und gewünschte Verbesserungen werden beschrieben.
2. **ZUGANG GEKLÄRT** – Anlaufstelle, Zuständigkeit, Termin und notwendige Unterlagen sind bekannt.
3. **DIAGNOSTIK GEPRÜFT** – aktuelle ADHS-Symptomatik, Kindheitsgeschichte, Funktionsbeeinträchtigung und mögliche andere Erklärungen werden fachlich eingeordnet.
4. **BEGLEITFAKTOREN GEPRÜFT** – Schlaf, Stimmung, körperliche Gesundheit, weitere Diagnosen und Substanzgebrauch werden offen und nicht wertend berücksichtigt.
5. **BEHANDLUNGSOPTIONEN BESPROCHEN** – Nutzen, Risiken, Alternativen und Präferenzen werden verständlich abgewogen.
6. **GEMEINSAME ENTSCHEIDUNG** – eine qualifizierte behandelnde Fachperson entscheidet gemeinsam mit der betroffenen Person über den geeigneten Plan.
7. **BEHANDLUNG BEGONNEN** – nur nach ärztlicher Verordnung und den dazugehörigen Kontrollen.
8. **WIRKUNG ÜBERPRÜFT** – Alltag, Funktion, Nebenwirkungen, Sicherheit und persönliche Behandlungsziele werden erneut beurteilt.

Jeder Übergang erhält einen Status: **bestätigt / offen / wartet auf Dritte / abgelehnt mit Begründung / erneute Prüfung nötig**.

### Datenmodell für einen späteren LUMINI-/Java-Baustein

Ein anonymes Quest-Objekt könnte enthalten:

| Feld | Bedeutung |
|---|---|
| stage | aktueller Prozessschritt |
| enteredAt / updatedAt | Zeitstempel des Schritts |
| blockerType | Dokument, Termin, Zuständigkeit, Diagnostik, Risikoabwägung oder Abgabe |
| evidenceRefs | Referenzen auf geprüfte Quellen oder Unterlagen |
| patientGoal | freiwillig formulierter Alltagsnutzen |
| optionsDiscussed | besprochene Behandlungs- und Unterstützungsoptionen |
| decisionOwner | zuständige menschliche Fachperson bzw. betroffene Person |
| nextAction | genau ein überprüfbarer nächster Schritt |
| reviewAt | vereinbarter Überprüfungspunkt |

Gesundheitsdaten gehören nicht in öffentliche Repositories. Eine reale persönliche Umsetzung müsste lokal oder in einem ausdrücklich geschützten, vom Nutzer kontrollierten Bereich liegen.

Maschinenlesbarer Ausgangspunkt (Designartefakte, noch keine Laufzeitfunktion):
- [JSON Schema für den Quest-Datensatz](../matrixgame-protocol/adhd-care-access-quest.schema.json)
- [Synthetischer Beispieldatensatz](../examples/adhd-care-access-quest-synthetic.json)

## 3. Pro und Contra: Was spricht für eine medikamentöse ADHS-Behandlung?

Es gibt keinen vernünftigen Grund, ADHS-Medikamente pauschal zu verteufeln – ebenso wenig, sie pauschal als Heilmittel für jede Belastung darzustellen.

| Gesichtspunkt | Möglicher Nutzen | Zu prüfende Risiken / Grenzen |
|---|---|---|
| Aufmerksamkeit und Impulssteuerung | Bei passender Indikation können Kernsymptome sinken und Alltagsfunktionen besser werden. | Wirkung ist individuell und nicht garantiert; Diagnose und Zielkriterien müssen stimmen. |
| Selbstständigkeit und Teilhabe | Bessere Aufgabenorganisation kann Lernen, Arbeit und Beziehungen erleichtern. | Ein Medikament ersetzt keine passende Umwelt, Psychotherapie, Beratung oder soziale Unterstützung. |
| Methylphenidat | Etabliertes ADHS-Medikament mit nachgewiesener Wirksamkeit bei geeigneten Patientinnen und Patienten. | Blutdruck und Puls, Schlaf, Appetit, psychische Symptome, Wechselwirkungen und Missbrauchs-/Weitergaberisiko müssen beurteilt werden. |
| Substanzbezogene Vorgeschichte | Eine frühere oder gleichzeitige Substanzgebrauchsstörung schließt eine qualifizierte ADHS-Beurteilung nicht automatisch aus. | Aktueller Konsum, Rückfallrisiko, Stabilität, Präparatewahl und Monitoring können die Entscheidung wesentlich verändern. |
| Alternativen | Nicht-stimulierende Medikamente, Psychotherapie, Coaching und alltagsbezogene Hilfen können passend oder ergänzend sein. | Nicht jede Alternative wirkt gleich gut oder gleich schnell; gemeinsam bewerten statt pauschal versprechen. |

### Evidenzhinweis: ADHS und Substanzgebrauch

Eine systematische Evidenzübersicht des US-amerikanischen VA Evidence Synthesis Program von 2024 fand in den verfügbaren Studien keine breite Evidenz dafür, dass verschriebene Stimulanzien bei Menschen mit ADHS generell schaden oder das spätere Risiko einer Substanzgebrauchsstörung erhöhen. Gleichzeitig waren Daten zu Missbrauch und Weitergabe begrenzt. Die Autorinnen und Autoren empfehlen eine gründliche individuelle Nutzen-Risiko-Abwägung – nicht eine automatische Verschreibung.

Eine deutsche fachgesellschaftliche Empfehlung von 2025 für Jugendliche mit ADHS und substanzbezogenen Störungen hält eine sorgfältige, integrierte Behandlung einschließlich möglicher ADHS-Medikation grundsätzlich für vertretbar; langwirksame Präparate und Nicht-Stimulanzien werden zur Risikoreduktion mitberücksichtigt. Diese Empfehlung für Jugendliche darf nicht unbesehen auf jeden Erwachsenen übertragen werden.

Die 2026 konsultierte Fassung Version 2.0 der deutschen S3-ADHS-Leitlinie enthält dazu eine weitergehende Empfehlung: Wenn ADHS-Medikation fachlich indiziert ist, soll sie nach dem Wortlaut des Entwurfs auch bei gleichzeitig bestehender substanzbezogener Störung angeboten werden, möglichst zusammen mit psychosozialer Behandlung und durch entsprechend qualifizierte Fachpersonen. Bei akuter Intoxikation oder schwerem Entzug kann zunächst deren Behandlung Vorrang haben. Das ist eine Aussage über den **Konsultationsentwurf**, nicht über eine endgültig verabschiedete Leitlinie und nicht über die Eignung für eine einzelne Person. Vor einer fachlichen Anwendung muss der aktuelle Status im AWMF-Register geprüft werden.

**Kernaussage:** Die Suchtvorgeschichte ist ein medizinisch bedeutsamer Risikofaktor, aber nicht automatisch ein Urteil, dass jede ADHS-Behandlung ausgeschlossen ist. Eine qualifizierte Fachperson muss die aktuelle Situation individuell beurteilen. Offenheit über Substanzgebrauch ist dafür ein Sicherheitsbaustein, kein moralisches Schuldeingeständnis.

## 4. Wirkstoffe nicht gleichsetzen

Vergleiche können Fragen anstoßen, dürfen aber pharmakologische Unterschiede nicht verwischen:

- **Ritalin** ist ein Handelsname für ein Methylphenidat-Präparat. **Methylphenidat** hemmt vor allem die Wiederaufnahme von Dopamin und Noradrenalin über entsprechende Transporter. Seine Wirkung und Risiken hängen von Indikation, Darreichungsform, Person und medizinischer Überwachung ab.
- **Amphetamin/Speed** wirkt pharmakologisch anders und beeinflusst zusätzlich Freisetzungs- und Transportprozesse. Illegale Produkte haben zudem unklare Zusammensetzung und Dosierung. Methylphenidat ist daher nicht einfach „sauberes Speed“ und keine eigenständig einzuleitende Substitution.
- **Heroin und Opioide** wirken primär über Opioidrezeptoren. Das ist eine andere Wirkstoffklasse und ein anderer Behandlungsbereich.
- **Sputnik** ist ohne genaue Stoffbezeichnung mehrdeutig. Falls der Sputnik-V-Impfstoff gemeint ist, handelt es sich um eine Impfung gegen eine Infektionskrankheit und nicht um eine ADHS-Medikation.

Auch ein pharmazeutisch hergestellter Wirkstoff ist nicht automatisch risikofrei. Qualität, korrekte Indikation, ärztliche Kontrolle und Verlaufsauswertung gehören zusammen.

Aus Motivation, Freude, Konzentration oder einem Spielwert lässt sich kein Dopamin- oder Serotoninspiegel ableiten. Solche Werte dürfen im Matrixgame nur als subjektive Selbstauskunft oder ausdrücklich fiktive Spielvariable bezeichnet werden.

## 5. Kinder, Einwilligung und Schutz

Bei Kindern entfällt Beteiligung nicht einfach. Die Fähigkeit, in eine konkrete medizinische Maßnahme selbst einzuwilligen, hängt von individueller Einsichts- und Urteilsfähigkeit sowie der konkreten Behandlung ab – nicht allein von einer starren Altersgrenze.

Wenn ein Kind nicht selbst wirksam einwilligen kann, ist grundsätzlich eine dazu berechtigte Person einzubeziehen. Das Kind soll jedoch entsprechend seinem Entwicklungsstand verständlich informiert und beteiligt werden. Seine Wünsche und sein Verständnis sind ernst zu nehmen.

Bei ADHS und gleichzeitigem Substanzproblem können zusätzliche Schutzvorkehrungen nötig sein, beispielsweise verlässliche Aufbewahrung und kontrollierte Ausgabe von Medikamenten. Diese Schutzvorkehrungen müssen verhältnismäßig, individuell und unterstützend gestaltet werden; sie sind kein Freibrief für Beschämung oder unnötigen Zwang.

## 6. Matrixgame: Gamification, ohne Behandlung zum Wettbewerb zu machen

Die Quest soll den Zugang zu guter Versorgung leichter machen – nicht Menschen zu Medikamenteneinnahme, Offenlegung oder einem bestimmten Behandlungsergebnis drängen.

**Geeignete Quest-Erfolge:**
- eine Zuständigkeit oder offene Frage geklärt;
- Unterlagen sinnvoll geordnet;
- ein Arztgespräch vorbereitet;
- Nutzen, Risiken und Alternativen verständlich erklärt bekommen;
- ein gemeinsamer Behandlungs- und Überprüfungsplan festgehalten;
- eine ungünstige oder nicht passende Option rechtzeitig erkannt;
- ein nächster Schritt mit klarer Zuständigkeit vereinbart.

**Ungeeignete Spielmechaniken:**
- Punkte, Ranglisten oder Streaks für Medikamentenbeschaffung oder Einnahme;
- Bonuspunkte für höhere Dosen, maximale Produktivität oder „mehr Dopamin“;
- Bestrafung für Pausen, Rückfälle, Nebenwirkungen oder eine ärztliche Entscheidung gegen ein bestimmtes Medikament;
- automatische Diagnosen, Verschreibungs- oder Absetzvorschläge aus Spielzuständen;
- Veröffentlichung persönlicher Gesundheitsdaten ohne informierte Zustimmung.

### Getrennte Variablen

Die Matrixgame-Variablen **ENERGY**, **ATTENTION**, **MOTIVATION**, **JOY**, **STRESS**, **AUTONOMY** und **FUNCTION** bleiben getrennte, freiwillige Selbstauskünfte. Sie sind keine Laborwerte und keine neurobiologischen Messungen.

Ein gutes Ergebnis maximiert nicht eine einzelne Zahl. Es verbessert nachhaltige Alltagsfunktion und Wohlbefinden, ohne Sicherheit, Würde oder Selbstbestimmung zu opfern.

### Modellierter Wirkpfad

**Versorgungszugang → fachliche Klärung → passende Unterstützung → überprüfbare Alltagsveränderung → Nachjustierung**

Jeder Pfeil ist eine prüfbare Annahme. Der Simulator darf Varianten vergleichen und Fragen erzeugen, aber keine individuelle medizinische Wirksamkeit oder Zukunft sicher vorhersagen.

## 7. Patientengeleitete Fragen für ein Fachgespräch

1. Welche Befunde sprechen aktuell für oder gegen ADHS, und welche offenen Differentialdiagnosen bestehen?
2. Welche Rolle spielen frühere Behandlungserfahrungen und die gesamte Substanzvorgeschichte für die heutige Nutzen-Risiko-Abwägung?
3. Welche medikamentösen und nicht-medikamentösen Optionen sind realistisch, und weshalb?
4. Welche Risiken müssen vor Beginn untersucht und während der Behandlung kontrolliert werden?
5. Welche konkreten Alltagsziele sollen verbessert werden, und wann wird gemeinsam überprüft, ob die Behandlung hilft?
6. Falls eine Option nicht empfohlen wird: Was ist die Begründung und welcher alternative Behandlungsplan folgt daraus?

## 8. Konstruktive Fragen für Selbsthilfe- und Austauschgruppen

Für öffentliche Gruppen ist eine kurze, konkrete und nicht anklagende Frage meist hilfreicher als eine globale Behauptung über „Auslöschung“:

> Wie habt ihr den Weg von der ADHS-Diagnostik zu einer passenden Behandlung im Erwachsenenalter erlebt? Welche Hürden gab es bei Terminen, Zuständigkeiten oder der fachärztlichen Nutzen-Risiko-Abwägung? Und welche Unterstützung hat euch geholfen, auch bei einer Suchtvorgeschichte offen und sicher über Behandlungsmöglichkeiten zu sprechen?

Keine Gruppe sollte zur Beschaffung verschreibungspflichtiger Medikamente außerhalb medizinischer Versorgung auffordern. Erfahrungsberichte können Orientierung geben, ersetzen aber keine individuelle fachärztliche Beurteilung.

## 9. Forschungsfragen und nächste Entwicklungs-Slices

**Slice A – Evidence Registry:** Jede medizinische Aussage erhält Quelle, Datum, Population, Evidenztyp, Status (final / Entwurf / Studie), Grenzen und Review-Datum.

**Slice B – Quest State Machine:** Zustandsübergänge und Blocker modellieren. Unit-Tests prüfen fehlende Dokumente, ausstehende Rückmeldung, abweichende Entscheidung und fehlende Verlaufskontrolle.

**Slice C – Patient-reported outcomes:** freiwillige, kurze Erfassung von Alltagsfunktion, Belastung, Nebenwirkungen und wahrgenommener Selbstbestimmung. Kein Biomarker-Ersatz.

**Slice D – Collective AI Review:** Rollen wie Researcher, Skeptic, Clinical-Evidence Summarizer und Privacy Reviewer. Rollen liefern Vorschläge; eine qualifizierte Fachperson und die betroffene Person entscheiden über klinische Schritte.

**Slice E – Simulation:** synthetische, ausdrücklich nicht-klinische Beispieldaten nutzen, um Wartezeiten, Prozessabbrüche, Zuständigkeitswechsel und Informationsverluste zu untersuchen. Nicht versuchen, individuelle Dosis, Diagnose oder Therapieerfolg vorherzusagen.

**Definition of Done:** ein anonymes, versioniertes Prozessmodell mit Tests, Quellenregister, klaren Grenzen, verständlicher Darstellung und menschlichen Entscheidungspunkten. Die Spezifikation gilt nicht als implementierte klinische Funktion.

## 10. Quellen und Verknüpfungen

1. **AWMF-Leitlinienregister, ADHS, Registernummer 028-045.** Hier den aktuellen Status und verfügbare Fassungen prüfen: https://register.awmf.org/de/leitlinien/detail/028-045
2. **Rieke et al. (2024), VA Evidence Synthesis Program:** *ADHD and Substance Use Disorders in Adults: A Systematic Review.* https://hsrd.research.va.gov/publications/esp/adult-adhd.cfm
3. **Holtmann et al. (2025):** Empfehlungen zur medikamentösen Behandlung von ADHS bei komorbiden substanzbezogenen Störungen, Schwerpunkt Kinder und Jugendliche. https://pubmed.ncbi.nlm.nih.gov/39388529/
4. **European Medicines Agency:** Methylphenidat – kardiovaskuläre und psychiatrische Sicherheitsüberwachung. https://www.ema.europa.eu/en/medicines/human/referrals/methylphenidate
5. **BGB § 630d:** Einwilligung in medizinische Maßnahmen. https://www.gesetze-im-internet.de/bgb/__630d.html
6. **BGB § 630e:** Verständliche Aufklärung und alters-/entwicklungsangemessene Erläuterung. https://www.gesetze-im-internet.de/bgb/__630e.html
7. **NCBI Bookshelf, StatPearls – Methylphenidate:** pharmakologischer Überblick zu DAT/NET und Wiederaufnahmehemmung. https://www.ncbi.nlm.nih.gov/books/NBK482451/
8. **Faraone (2018):** Review zu Unterschieden der Pharmakologie von Amphetamin und Methylphenidat. https://pubmed.ncbi.nlm.nih.gov/29428394/
9. **NCBI Bookshelf, StatPearls – Opioids, Opioid Antagonists:** Überblick zur eigenständigen Opioid-Rezeptorklasse. https://www.ncbi.nlm.nih.gov/books/NBK547864/

Die Quellenlage ist nicht für jede Frage gleich stark. Ein Entwurf, eine Empfehlung für Jugendliche, eine systematische Übersichtsarbeit und eine Arzneimittelsicherheitsinformation beantworten unterschiedliche Fragen. Population, Studiendesign und Veröffentlichungsstatus müssen beim Zitieren sichtbar bleiben.

## 11. Anschluss an bestehende Matrixgame-Dokumente

- [Patient-led psychiatric care, reward learning and coercion reduction](PATIENT_LED_PSYCHIATRIC_CARE_REWARD_LEARNING_AND_COERCION_REDUCTION.md)
- [Self-determination, mental safety and ADHD/SUD care](SELF_DETERMINATION_MENTAL_SAFETY_AND_ADHD_SUD_CARE.md)
- [Matrixgame: Flusswiderstand reduzieren und Entwicklungspfade öffnen](Matrixgame_Flusswiderstand_Entwicklungspfade.md)
- [Fragment 6 – Gesamtsynthese und Zukunftsarchitektur](FRAGMENT_6_SYNTHESIS_AND_FUTURE_ARCHITECTURE_2026-11-23.md)
- [Decision Quality & Human Autonomy Guardrails](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/241) – separater Draft-PR, noch nicht in main integriert.

## 12. Leitsatz

**Die ausbleibende Behandlung ist ein ernstes Problem, das sichtbar, messbar und bearbeitbar gemacht werden sollte. Sie ist jedoch nicht der Beweis, dass eine bestimmte Medikation geschuldet, sicher oder absichtlich verhindert worden ist.**

Ein erfolgreiches Matrixgame hilft, den tatsächlichen Engpass zu finden, fachliche Entscheidungen nachvollziehbar zu machen und den nächsten sicheren Schritt zu ermöglichen.

**Nicht verbieten, sondern überbieten. Wenn einer gewinnt, gewinnen alle. Let's Be. Let's Play. Let's Build.**
