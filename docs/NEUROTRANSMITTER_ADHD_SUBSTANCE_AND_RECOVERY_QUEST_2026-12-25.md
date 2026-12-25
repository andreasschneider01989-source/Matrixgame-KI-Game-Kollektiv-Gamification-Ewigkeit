# Matrixgame — Der Baum der Signalwege
## Neurotransmitter, ADHS, Suchtmedizin und Recovery-Quests

**Stand:** 25. Dezember 2026  
**Status:** additive Forschungs- und Game-Design-Notiz; keine persönliche Fallakte, keine Diagnose, keine Verschreibungs- oder Absetzempfehlung  
**Leitmotiv:** Nicht nach dem stärksten Reiz suchen, sondern ein verlässliches System für Aufmerksamkeit, Gesundheit, Selbstbestimmung und Regeneration aufbauen.

## 0. Zweck und Anschluss an vorhandene Arbeit

Diese Notiz verbindet das Simpleclub-Video **„Wie wirken Drogen?! 1 – Einführung“** (Transkript im Browser-Kontext) mit den vorhandenen Matrixgame-Bausteinen:

- [Responsible Learning Quests](LEARNING_QUESTS_AND_GAMIFICATION.md)
- [Selbstbestimmung, psychische Sicherheit und ADHS-/SUD-Versorgung](SELF_DETERMINATION_MENTAL_SAFETY_AND_ADHD_SUD_CARE.md)
- [Computational Neuroscience primitives](../matrixgame_science/neuroscience.py)
- [Ritalin Quest: Care Access and Evidence Model](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/docs/adhd-access-quest-2026-12-12/docs/RITALIN_QUEST_CARE_ACCESS_AND_EVIDENCE_MODEL_2026-12-12.md)
- [Ritalin Quest: Next Steps Checklist](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/docs/adhd-access-quest-2026-12-12/docs/RITALIN_QUEST_NEXT_STEPS_CHECKLIST_2026-12-12.md)

Die zwei letztgenannten Dokumente sind vorhandene Arbeitsstände auf einem separaten Branch. Diese neue Notiz ergänzt sie, ersetzt sie nicht und übernimmt keine persönlichen Falldaten.

**Ziel:** ein didaktisch leichtes, wissenschaftlich korrektes Quest-System, das ADHS-Versorgung, Suchtmedizin, Psychologie und Recovery miteinander verbindet. Das Spiel darf informieren, Fragen strukturieren und die Vorbereitung auf Fachgespräche erleichtern. Es darf keine Diagnose stellen, keine Medikamente auswählen und keine Dosierungen oder Behandlungsänderungen anweisen.

## 1. Analyse des Videos: sechs Mechanismen — plus wichtige Korrekturen

Das Video vermittelt eine nützliche Grundidee: Psychoaktive Substanzen verändern die Signalübertragung im Nervensystem. Es fasst unterschiedliche Mechanismen aber teilweise zu stark zusammen.

| Aussage bzw. Motiv aus dem Transkript | Präzisere Einordnung | Lernanker |
|---|---|---|
| Eine Substanz gelangt ins Blut und danach zu Synapsen. | Grobe Einführung. Aufnahme, Verteilung, Blut-Hirn-Schranke, Stoffwechsel, Rezeptorbindung und Wirkdauer unterscheiden sich erheblich. Nicht jede Substanz erreicht jedes Zielgewebe gleich gut. | **Pharmakokinetik:** Was kommt wann und in welcher Konzentration an? |
| Drogen hemmen die Produktion von Transmittern. | Bestimmte Stoffe können Synthese oder Speicherung beeinflussen. Das ist aber keine allgemeine Erklärung für psychoaktive Substanzen. | **Synthese / Speicherung** |
| Speed und Opioide verändern die Ausschüttung. | Beides sind unterschiedliche Mechanismen. Amphetamine können über Transporter und vesikuläre Prozesse die Verfügbarkeit von Dopamin und Noradrenalin erhöhen. Opioide aktivieren Opioidrezeptoren und können dadurch die Freisetzung bestimmter Botenstoffe hemmen. | **Freisetzung und Rezeptorwirkung** |
| Speed schaltet ein Abbauenzym aus. | Als allgemeine Hauptbeschreibung von Amphetaminen ist das irreführend. Amphetamine sind Transporter-Substrate und können unter anderem Transporterumkehr sowie Veränderungen der vesikulären Speicherung auslösen. Das ist nicht dasselbe wie ein einfaches Abschalten eines Abbauenzyms. | **Transporter ≠ Abbauenzym** |
| Koffein verhindert den Abbau von Transmittern im synaptischen Spalt. | Die zentrale stimulierende Wirkung von Koffein beruht vor allem auf der Blockade von Adenosinrezeptoren. Adenosin vermittelt unter anderem Müdigkeitssignale. | **Adenosinrezeptor-Antagonismus** |
| Kokain blockiert die Wiederaufnahme. | Das ist eine brauchbare Kurzbeschreibung: Kokain blockiert Monoamin-Transporter, insbesondere DAT, NET und SERT. Amphetamin und Kokain erhöhen die Verfügbarkeit von Monoaminen jedoch auf unterschiedliche Weise. | **Wiederaufnahmehemmung** |
| Nikotin imitiert Acetylcholin. | Nikotin aktiviert nikotinische Acetylcholinrezeptoren. Wiederholte Exposition führt zusätzlich zu Anpassungen, etwa Desensibilisierung und Veränderungen der Rezeptorverfügbarkeit. | **Agonist und Anpassung** |
| Opioide imitieren Endorphine. | Opioide aktivieren körpereigene Opioidrezeptoren. Die resultierenden Effekte hängen von Rezeptortyp, Ort im Nervensystem und Netzwerk ab. | **Opioidrezeptor-System** |
| THC macht dasselbe wie körpereigene Cannabinoide. | THC wirkt unter anderem als partieller Agonist an CB1-Rezeptoren. Dadurch beeinflusst es präsynaptisch die Freisetzung anderer Botenstoffe. Es ist keine simple Kopie eines einzelnen Transmitters. | **Endocannabinoid-System** |
| Alkohol bindet an einer anderen Stelle eines Transmitterrezeptors. | Zu einfach. Alkohol beeinflusst zahlreiche molekulare Ziele und Netzwerke, darunter GABA- und Glutamatsysteme. Seine Wirkung lässt sich nicht auf einen einzelnen Rezeptor reduzieren. | **Mehrzielwirkung** |

**Kernkorrektur:** Dopamin ist kein buchstäbliches Zellgeld und kein einfacher Glücks- oder Konzentrationsvorrat. Es ist ein Botenstoff in mehreren Netzwerken, die unter anderem Lernen, Motivation, Bewegung und Belohnungsverarbeitung beeinflussen. Eine Metapher darf das Lernen erleichtern; sie darf nicht als Messwert oder medizinischer Mechanismus ausgegeben werden.

## 2. Die Brücke zu ADHS und Methylphenidat

Methylphenidat hemmt vor allem die Dopamin- und Noradrenalin-Transporter DAT und NET und vermindert dadurch die Wiederaufnahme dieser Botenstoffe. Das ist ein anderer Mechanismus als die freisetzungsfördernden Wirkungen von Amphetaminen.

Daraus folgen vier Regeln für das Matrixgame:

1. **ADHS ist nicht einfach ein einzelner Dopaminmangel.** Diagnose und Behandlung betrachten Symptome, Kindheitsgeschichte, Funktionsbeeinträchtigung, Begleiterkrankungen und Lebensumfeld.
2. **Methylphenidat ist eine mögliche ärztlich verordnete ADHS-Behandlung, kein allgemeines Motivationsmittel.** Wirkung und Verträglichkeit sind individuell.
3. **Eine therapeutische Verordnung ist nicht mit illegalem Speed gleichzusetzen.** Wirkstoffklasse, Darreichungsform, Dosis, Aufnahmegeschwindigkeit, medizinische Indikation und Überwachung unterscheiden sich.
4. **Das Spiel misst keine Neurotransmitter.** Es kann Selbstberichte und funktionelle Ziele strukturieren, aber weder Dopaminwerte noch die passende Dosis berechnen.

Sinnvolle, gemeinsam mit einer Fachperson überprüfbare Behandlungsziele sind funktionell: Aufgaben beginnen und beenden, Termine organisieren, Ablenkbarkeit im Alltag bewältigen, Schlaf und Stimmung beobachten, Nebenwirkungen rechtzeitig melden und die eigene Lebensqualität einschätzen.

## 3. ADHS plus Substanzgebrauch: nicht gegeneinander ausspielen

Die deutsche ADHS-Leitlinienarbeit Version 2.0 war laut DGPPN-Magazin vom 13. Oktober 2026 noch in Vorbereitung; die veröffentlichte Konsultationsfassung war ein Entwurf, kein verabschiedeter endgültiger Leitlinientext. Die dort zusammengefassten Empfehlungen sehen eine wertneutrale Anamnese des Substanzkonsums, ein ADHS-Screening bei Menschen mit Substanzgebrauchsstörung und grundsätzlich eine gemeinsame Behandlung beider Themen vor. Bei akuter Intoxikation oder schweren Entzugserscheinungen soll zunächst die substanzbezogene Störung vorrangig behandelt werden. Ist eine ADHS-Medikation indiziert, soll sie Teil der psychiatrischen und psychosozialen Behandlung sein.

Die ASAM/AAAP-Leitlinie zur Stimulanziengebrauchsstörung empfiehlt bei gleichzeitigem ADHS, ADHS-Symptome im Rahmen der Suchtbehandlung mit zu adressieren. Je nach individueller Nutzen-Risiko-Abwägung kommen psychostimulierende oder nicht-stimulierende Medikamente sowie verhaltenstherapeutische Ansätze in Betracht. Wenn ein Stimulans verschrieben wird, nennt die Leitlinie unter anderem langwirksame Formulierungen und ein risikoadaptiertes Monitoring.

**Wichtig:** Das ist keine pauschale Empfehlung für ein bestimmtes Medikament. Die ASAM/AAAP-Leitlinie bezieht sich auf Stimulanziengebrauchsstörungen; die deutsche ADHS-Leitlinienfassung 2.0 war im genannten Zeitraum noch nicht final verabschiedet. Die konkrete Versorgung muss eine qualifizierte Fachperson individuell planen.

### Leitlinienstatus in Deutschland — Snapshot 25.12.2026

- Die öffentlich gelistete ADHS-S3-Leitlinie Version 1.0 war bis 01.05.2022 gültig. Die Version-2.0-Konsultationsfassung erschien am 22.05.2026; der Konsultationszeitraum endete am 23.06.2026. Der DGPPN-Hinweis vom 13.10.2026 bezeichnete die Veröffentlichung der Version 2.0 noch als in Vorbereitung. Vor einer klinischen Entscheidung muss der jeweils neueste AWMF-Status geprüft werden.
- Die S3-Leitlinie zu alkoholbezogenen Störungen, Version 3.1, war bis 31.12.2025 gültig. Sie darf daher nicht als derzeit gültige S3-Leitlinie ausgegeben werden.
- Die S3-Leitlinie zu opioidbezogenen Störungen (2025) ist laut Leitlinienübersicht bis 06.07.2030 gültig. Die Bundesärztekammer aktualisierte ihre Richtlinie zur substitutionsgestützten Behandlung; die Überarbeitung trat am 16.07.2026 in Kraft.

## 4. Substitution ist nicht gleich Substitution

Das Matrixgame muss den Begriff präzise verwenden:

| Bereich | Was gemeint ist | Was es nicht bedeutet |
|---|---|---|
| **Opioid-Agonisten-Therapie (OAT)** | Ärztlich überwachte Behandlung einer Opioidgebrauchsstörung, etwa mit dafür vorgesehenen Wirkstoffen und einem umfassenden Behandlungsplan. | Kein allgemeines Ersatzmittel für ADHS oder für beliebige Substanzen. |
| **Nikotinersatz / Tabakentwöhnung** | Eine eigene Versorgungsschiene zur Behandlung von Nikotinabhängigkeit und Entwöhnung. | Nicht gleichzusetzen mit Opioidsubstitution. |
| **Alkoholbezogene Behandlung** | Diagnostik, psychosoziale und psychotherapeutische Behandlung, Rückfallprävention und gegebenenfalls ärztlich ausgewählte Medikamente. | Keine einfache „Substitution“ mit einem Stimulans. |
| **Stimulanziengebrauchsstörung** | Suchtmedizinische und psychotherapeutische Behandlung, Schadensminimierung und Behandlung möglicher Begleiterkrankungen. | Keine Selbstsubstitution von illegalem Speed durch eigenständig beschafftes Methylphenidat. |

Bei einer Opioid-Agonisten-Therapie hebt die Bundesärztekammer in der 2026 aktualisierten Richtlinie unter anderem die Bedeutung von Harm Reduction und nasalem Take-home-Naloxon zur Notfallbehandlung hervor. Die konkrete Eignung und Durchführung gehören ausschließlich in qualifizierte suchtmedizinische Versorgung.

## 5. „Neuroleptika-Aufwertung“: als Aufklärungs- und Recovery-Quest neu definieren

Der bisherige Projektbegriff sollte nicht als „Neuroleptika verbessern“ oder „Neuroleptika durch Ritalin ersetzen“ verstanden werden. Sinnvoller ist:

**Antipsychotika-Verständnis, Nutzen-Risiko-Prüfung und Recovery.**

Antipsychotika haben eigenständige medizinische Indikationen, beispielsweise bei psychotischen Erkrankungen und bestimmten anderen fachärztlich zu behandelnden Zuständen. Sie sind keine routinemäßige ADHS-Kernsymptom-Behandlung. Wirkung und Nebenwirkungen unterscheiden sich nach Wirkstoff und Person.

Eine gute Quest erfasst:
- Welches konkrete Behandlungsziel soll das Medikament unterstützen?
- Welche Wirkung wird tatsächlich beobachtet?
- Welche Nebenwirkungen oder Belastungen treten auf?
- Welche Kontrollen und Alternativen wurden besprochen?
- Wann findet die nächste gemeinsame Überprüfung statt?

**Sicherheitsregel:** Antipsychotika, Stimulanzien oder andere Psychopharmaka nicht eigenmächtig absetzen, austauschen oder dosieren. Bei Nebenwirkungen, Zweifeln oder einem veränderten Behandlungsziel eine ärztliche Überprüfung und bei Bedarf eine qualifizierte Zweitmeinung einholen.

## 6. Psychologie-Quest: vom Reiz zur selbstbestimmten Handlung

Eine einfache Lernkarte beschreibt einen möglichen Kreislauf:

**Auslöser → Zustand/Gedanke → Verlangen → Handlung → unmittelbare Wirkung → spätere Folgen → Lernen.**

Der Kreislauf ist ein Modell, keine vollständige Erklärung jeder Abhängigkeit. Er hilft, Situationen zu untersuchen, ohne Schuld oder Scham zu verstärken.

Mögliche Werkzeuge aus Psychotherapie und Rückfallprävention sind:
- Auslöser und Risikosituationen erkennen;
- Gefühle, Bedürfnisse und körperliche Zustände unterscheiden;
- eine kurze Pause zwischen Impuls und Handlung einbauen;
- eine alternative Handlung vorher planen;
- soziale Unterstützung und professionelle Hilfe nutzen;
- einen Rückschlag als Information behandeln, nicht als Totalverlust.

### „Image-durch-Drogen“ wird zu „Image, Identität und Medienkompetenz“

Das Quest untersucht, wie Musikvideos, Filme, Social Media und Gruppenerwartungen Substanzen als Energie, Freiheit, Attraktivität, Kreativität oder Zugehörigkeit darstellen. Das Video **„Luara – Addictive“** kann als künstlerisches Motiv für den Reiz- und Verlangenskreislauf dienen. Es ist kein medizinischer Beleg.

Drei Fragen:
1. Welche Wirkung oder Identität wird im Medium versprochen?
2. Welche realen Risiken, Kosten und Einschränkungen bleiben unsichtbar?
3. Welches menschliche Bedürfnis steckt hinter der Faszination – und welche weniger riskanten Wege könnten dieses Bedürfnis erfüllen?

## 7. Baumdidaktik: vom Fundament zu kleinen, tragfähigen Quests

Der Baum wird zum wiederverwendbaren Lernmodell:

- **Wurzeln:** Sicherheit, Schlaf, Grundwissen, medizinische Versorgung und Selbstbestimmung.
- **Stamm:** ein abgestimmter, überprüfbarer Unterstützungsplan.
- **Äste:** ADHS, Neurobiologie, Suchtmedizin, Psychologie, Medienkompetenz, Psychopharmaka und soziale Unterstützung.
- **Blätter:** kleine Lern- und Alltagsschritte, jeweils mit genau einem Ziel.
- **Früchte:** nachvollziehbare Verbesserungen der Alltagsfunktion und des Wissens.
- **Jahreszeiten:** Pausen, Rückkehr, Erholung und Anpassung. Ruhe ist ein gültiger Spielzug.

Didaktischer Loop:

**SEHEN → VERSTEHEN → IN EIGENEN WORTEN ERKLÄREN → ANWENDEN → PRÜFEN → PAUSIEREN → WIEDERHOLEN.**

Eine Quest sollte in 5–10 Minuten in einem kleinen Abschnitt bearbeitbar sein. Sie muss keine lange Konzentrationsphase voraussetzen.

## 8. Quest-Katalog

| ID | Quest | Kleines Ergebnis | Sicherheitsgrenze |
|---|---|---|---|
| NQ-01 | **Synapsen-Kompass** | Fünf Mechanismen korrekt unterscheiden: Wiederaufnahmehemmung, Freisetzung, Rezeptor-Agonismus, Antagonismus und Mehrzielwirkung. | Keine Dosis- oder Konsumexperimente. |
| ADHD-01 | **ADHS-Evidenzpfad** | Symptome, Kindheitsbeginn, Alltagsauswirkungen und offene Diagnosefragen in einer übersichtlichen Gesprächsvorlage sammeln. | Keine Selbstdiagnose durch das Spiel. |
| RQ-01 | **Ritalin-/Versorgungsquest** | Einen nachvollziehbaren Pfad von Diagnostik über gemeinsame Entscheidung bis zur Verlaufskontrolle abbilden. | Kein Versprechen einer bestimmten Verordnung. |
| SUD-01 | **Suchtmedizin-Navigator** | Das betroffene Substanzfeld und die passende Art professioneller Versorgung unterscheiden. | Keine Selbstsubstitution oder Beschaffung. |
| PSY-01 | **Trigger- und Recovery-Karte** | Einen Auslöser-Wirkungs-Kreislauf beschreiben und eine sichere Alternative planen. | Keine Schuld- oder Streak-Mechanik. |
| IMG-01 | **Image & Identität** | Eine Medienerzählung von belegbaren Wirkungen und ausgelassenen Risiken trennen. | Keine Verherrlichung oder Stigmatisierung. |
| MED-01 | **Antipsychotika-Verständnis** | Behandlungsziel, beobachtete Wirkung, Nebenwirkungen und Fragen für eine Medikamentenüberprüfung notieren. | Keine eigenständige Änderung der Medikation. |
| TREE-01 | **Baumdidaktik** | Ein Thema in Wurzeln, Stamm, Äste, Blätter und Früchte gliedern. | Pausen und Abbruch bleiben jederzeit möglich. |

### Lernpunkte — nur für nachvollziehbares Lernen

Punkte werden für überprüfbare Lernhandlungen vergeben, nicht für Medikamente oder Gesundheitszustände:

- +1 Signalpunkt: einen Mechanismus richtig benennen;
- +2 Signalpunkte: die Erklärung in eigenen Worten wiedergeben und eine Grenze nennen;
- +3 Signalpunkte: eine verlässliche Quelle korrekt zuordnen;
- +3 Signalpunkte: eine gute Frage für ein Fachgespräch formulieren;
- +3 Signalpunkte: eine alternative Erklärung oder ein Gegenbeispiel finden.

**Keine Punkte** für Medikamenteneinnahme, Dosierung, Euphorie, Entzug, Abstinenzserien, Rückfallfreiheit oder vermeintliche Dopaminwerte. Kein öffentliches Gesundheits-Leaderboard, keine Bestrafung für Pausen und keine prognostizierten Verschreibungswahrscheinlichkeiten.

## 9. Schnittstellen und Datenverantwortung

- **GitHub:** öffentliche, quellenbasierte Lernmodule, Schemata, synthetische Beispiele, Versionsgeschichte und Review.
- **Matrixgame / LUMINI:** Quest-Router und Wissensknoten können die Lernmodule verknüpfen; ein bestandener Softwaretest ist kein klinischer Wirksamkeitsnachweis.
- **YouTube / „Heiliges Hirn“:** Videos als Lernsignale erfassen, Transkripte fachlich prüfen und an vorhandene Quests routen.
- **Mistral / andere Sprachmodelle:** als unterschiedliche Didaktik- und Review-Rollen nutzen; medizinische Aussagen müssen unabhängig verifiziert werden.
- **Private Gesundheitsunterlagen:** bleiben außerhalb des öffentlichen Repositorys. Für öffentliche Tests nur synthetische Beispieldaten verwenden.

Die offenen YouTube-Playlists mit Titeln wie „Heiliges Hirn – Speed, Neuronale Netzwerke, Hirnforschung und das kollektive Bewusstsein“ passen thematisch. Die Playlist-Titel zeigen die Themenauswahl, nicht die wissenschaftliche Richtigkeit jedes Videos. Der Browser-Kontext zu NeuroNation und Brilliant war in dieser Sitzung nicht lesbar; deshalb werden dazu keine neuen Aussagen behauptet.

## 10. Erster Spielzug

**Aktive Quest: NQ-01 — Synapsen-Kompass.**  
Dauer: etwa 3–5 Minuten.

Ordne diese drei Aussagen gedanklich zu:

1. Methylphenidat: hemmt vor allem DAT/NET und damit die Wiederaufnahme von Dopamin/Noradrenalin.
2. Koffein: blockiert Adenosinrezeptoren.
3. Amphetamine: können über Transporter und vesikuläre Prozesse die Monoaminfreisetzung erhöhen.

Das genügt als erste Runde. Eine korrekte Erklärung mit einer Grenze ist mehr wert als zehn weitere Videos ohne Erinnerung.

---

## Quellen und Prüfstand

**Transkript / Lernimpuls**
- Simpleclub: [Wie wirken Drogen?! 1 – Einführung](https://www.youtube.com/watch?v=VXDsM-1McE0)

**Pharmakologie / Neurobiologie**
- NCBI Bookshelf, StatPearls: [Stimulants](https://www.ncbi.nlm.nih.gov/books/NBK539896/) (letzte Aktualisierung der Seite: 2. November 2026).
- [The Neuroscience of Drug Reward and Addiction](https://pmc.ncbi.nlm.nih.gov/articles/PMC6890985/).
- [Trafficking of Dopamine Transporters in Psychostimulant Actions](https://pmc.ncbi.nlm.nih.gov/articles/PMC3248240/).

**ADHS und Sucht**
- DGPPN, *Psyche im Fokus* 2/2026, ADHS-Leitlinie Version 2.0 in Vorbereitung; Zusammenfassung der Konsultationsfassung und des Kapitels zu koexistierenden substanzbezogenen Störungen: [PDF, Seiten 28–29](https://www.dgppn.de/_Resources/Persistent/dc0e1e41c7cebb2f6123c3318dfc07e97fb361f2/2026-10-13_PIF_02_2026.pdf#page=16).
- AWMF: [Konsultationsfassung ADHS, Registernummer 028-045 KF](https://www.awmf.org/aktuelles/awmf-aktuell/konsultationsfassung-aufmerksamkeitsdefizit-/-hyperaktivitaetsstoerung-adhs-im-kindes-jugend-und-erwachsenenalter).
- ASAM/AAAP: [Clinical Practice Guideline on the Management of Stimulant Use Disorder](https://pmc.ncbi.nlm.nih.gov/articles/PMC11105801/), 2024.

**Substitution**
- Bundesärztekammer: [Substitutionsgestützte Behandlung von Opioidabhängigen](https://www.bundesaerztekammer.de/themen/aerzte/public-health/suchtmedizin/substitution), Richtlinienüberarbeitung in Kraft seit 16. Juli 2026.
- AWMF S3: [Opioidbezogene Störungen, Registernummer 076-012](https://register.awmf.org/de/leitlinien/detail/076-012).

**ADHS-Medikation und Spezialistenentscheidung**
- NICE: [Attention deficit hyperactivity disorder: diagnosis and management](https://www.ncbi.nlm.nih.gov/books/NBK493361/). Internationale Leitlinie, nicht deutsches Recht und nicht die deutsche AWMF-Leitlinie.

**Quellenstatus:** Die ADHS-Version 2.0 war in den hier geprüften offiziellen Angaben noch als in Vorbereitung beschrieben; die Konsultationsfrist ist abgelaufen. Die letzte aufgeführte deutsche S3-Leitlinie zu alkoholbezogenen Störungen hatte ein Gültigkeitsende am 31.12.2025. Diese Dokumente dürfen nicht als aktuell gültige finale Leitlinien dargestellt werden.
