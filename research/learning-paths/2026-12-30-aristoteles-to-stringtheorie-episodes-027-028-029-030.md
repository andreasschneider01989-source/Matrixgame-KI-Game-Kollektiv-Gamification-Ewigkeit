# Von Aristoteles zur Stringtheorie — Folgen 27 bis 30: Photon, Wellenfunktion, Tunneln und Pauli-Prinzip

**Erfasst:** 30. Dezember 2026  
**Status:** vier öffentliche Transcript-Abschnitte gelesen; SOURCE_REPORT, unabhängige Referenzen, mathematische Rekonstruktion und offene Interpretationsfragen getrennt.

## Quellenzugriff

| Folge | Thema | Transkript | Zugriff |
|---|---|---:|---|
| 27 | Photoeffekt und Comptonstreuung | 25.270 Zeichen | öffentlicher Transcript-Abschnitt, ohne Cue-Zeitmarken |
| 28 | Wellenfunktion, Wahrscheinlichkeit und Messung | 25.156 Zeichen | öffentlicher Transcript-Abschnitt, ohne Cue-Zeitmarken |
| 29 | Schrödinger-Gleichung und Tunneleffekt | 22.506 Zeichen | öffentlicher Transcript-Abschnitt, ohne Cue-Zeitmarken |
| 30 | Pauli-Prinzip, Orbitale und Kernschalenmodell | 34.586 Zeichen | öffentlicher Transcript-Abschnitt, ohne Cue-Zeitmarken |

Die Videoseiten lieferten jeweils einen sichtbaren Transcript-Abschnitt. Die Sprache-Metadaten der Scrape-Ergebnisse waren teilweise falsch als Englisch eingestuft, obwohl der extrahierte Text deutsch ist. Für Formeln, historische Daten und quantenmechanische Aussagen ist deshalb die Originalvideoseite nicht die einzige Referenz; die folgenden Lehrquellen dienen zur unabhängigen Kontrolle.

## Folge 27 — Photoeffekt und Comptonstreuung

**SOURCE_REPORT:** Das Video kontrastiert den Photoeffekt mit einem rein klassischen Intensitätsbild: Rotes Licht löst bei einer gegebenen Metalloberfläche trotz höherer Intensität nicht zwingend Elektronen aus; Licht höherer Frequenz kann die Austrittsarbeit überwinden. Die maximale kinetische Energie der Photoelektronen steigt oberhalb der Grenzfrequenz linear mit der Photonenfrequenz. Danach wird Comptonstreuung als Energie- und Impulsübertragung zwischen Photon und Elektron dargestellt.

**MODEL / Photoeffekt:**
\[
E_\gamma=h\nu=\frac{hc}{\lambda},\qquad
K_{\max}=h\nu-W,
\qquad \nu_0=\frac{W}{h}.
\]
\(W\) ist die materialspezifische Austrittsarbeit. Für \(\nu<\nu_0\) gibt es im idealisierten Einphotonen-Photoeffekt keine Photoemission, auch wenn die Intensität erhöht wird. Die Intensität beeinflusst oberhalb der Schwelle typischerweise die Zahl der Photonen pro Zeit und damit den Photostrom; die Frequenz bestimmt die Energie jedes einzelnen Photons und damit \(K_{\max}\).

**MODEL / Comptonstreuung:**
\[
\Delta\lambda=\lambda'-\lambda
=\frac{h}{m_ec}(1-\cos\theta)
=\lambda_C(1-\cos\theta).
\]
Hier ist \(\theta\) der Streuwinkel des Photons und \(\lambda_C=h/(m_ec)\) die Compton-Wellenlänge des Elektrons. Die Beziehung folgt aus Energie- und Impulserhaltung für ein Photon, das an einem zunächst ruhenden freien Elektron gestreut wird. Das gestreute Photon hat eine längere Wellenlänge (kleinere Energie); das Elektron erhält Rückstoßenergie und Impuls.

**Didaktische Präzisierung:** Beim Photoeffekt steht die Schwellenfrequenz im Mittelpunkt; bei Compton die winkelabhängige Wellenlängenverschiebung. Beides sind unterschiedliche Experimente und unterschiedliche Evidenz für Photoneneigenschaften. Ein einziges „Photonenenergie-Spiel“ sollte sie nicht in eine identische Messoperation zusammenziehen.

**Spielidee — PHOTON_MATTER_COLLISION_LAB:** Zwei getrennte Missionen:
1. *Photoelectric Threshold:* Metallarbeit \(W\), Frequenz \(\nu\), Intensität und Photostrom variieren; \(K_{\max}\) aus der Gegenspannung ableiten.
2. *Compton Collision:* Streuwinkel einstellen, \(\Delta\lambda\) vorhersagen und Photon-/Elektronenimpuls nach dem Stoß auf Bilanz prüfen.

## Folge 28 — Wellenfunktion, Born-Regel und Messung

**SOURCE_REPORT:** Der Text erklärt die Wellenfunktion \(\psi\) über eine Wahrscheinlichkeitsverteilung und verwendet zunächst ein einfaches diskretes Drei-Zustände-Beispiel. Die Betragsquadrate der Amplituden geben die Wahrscheinlichkeiten. Bei vielen Einzelereignissen entsteht eine reproduzierbare Verteilung. Anschließend wird die Superposition zweier Pfade beschrieben und erläutert, dass eine Messwechselwirkung die Zustandsbeschreibung verändert. Der Videotitel verweist auf Schrödingers Katze; im abgerufenen Transkripttext liegt der Schwerpunkt jedoch auf Wellenfunktion, Born-Regel, Superposition und Messung, nicht auf einer vollständigen Katze-Herleitung.

**MODEL / Born-Regel:** Für eine normierte Ortswellenfunktion:
\[
\rho(x,t)=|\psi(x,t)|^2,\qquad
P(a\le x\le b)=\int_a^b|\psi(x,t)|^2\,dx,
\qquad \int_{-\infty}^{\infty}|\psi(x,t)|^2dx=1.
\]
Bei diskreten orthonormalen Zuständen \(|i\rangle\) mit Amplituden \(c_i\):
\[
|\psi\rangle=\sum_i c_i|i\rangle,\qquad
P(i)=|c_i|^2,\qquad \sum_i|c_i|^2=1.
\]
Die Amplituden sind im Allgemeinen komplex; relative Phasen entscheiden über Interferenz. Die Wahrscheinlichkeit ist nicht einfach die Wellenfunktion selbst.

**Superposition und Messung:** Eine Superposition ist eine kohärente Zustandsbeschreibung, nicht bloß Unwissen über einen bereits feststehenden klassischen Ort. Eine Messung koppelt das System physikalisch an ein Messgerät/Umfeld und liefert ein bestimmtes Ergebnis. In der üblichen Lehrbuchbeschreibung wird der Zustand nach Kenntnis des Ergebnisses entsprechend aktualisiert („Kollaps“). Wie dieser Zustandsübergang ontologisch zu interpretieren ist, gehört zum weiterhin diskutierten Messproblem; die operative Vorhersage der Born-Regel ist davon zu unterscheiden.

**Spielidee — WAVEFUNCTION_PROBABILITY_LAB:** Spieler formen komplexe Amplituden, normalisieren einen diskreten oder kontinuierlichen Zustand, sagen Trefferwahrscheinlichkeiten voraus und vergleichen Simulationsergebnisse mit der Born-Verteilung. Ein zweiter Level zeigt zwei Pfade mit veränderlicher relativer Phase und einen Messdetektor, der Weginformation aufzeichnet. Keine Behauptung, dass menschliches Bewusstsein den Zustand kollabieren lässt.

## Folge 29 — Schrödinger-Gleichung und quantenmechanisches Tunneln

**SOURCE_REPORT:** Der Vortrag entwickelt aus Energieerhaltung und Wellenvorstellung eine stationäre Schrödinger-Gleichung für ein eindimensionales Potential. Beim unendlich hohen Potentialtopf erzwingen Randbedingungen diskrete Energieniveaus. Bei einer endlichen Barriere, deren Höhe größer als die Teilchenenergie ist, klingt die Wellenfunktion in der Barriere exponentiell ab, wird aber im Allgemeinen nicht exakt null. Hinter der Barriere besteht daher eine endliche Transmissionswahrscheinlichkeit.

**MODEL / zeitunabhängige Schrödinger-Gleichung:**
\[
-\frac{\hbar^2}{2m}\frac{d^2\psi(x)}{dx^2}
+V(x)\psi(x)=E\psi(x).
\]
Für zeitabhängige Zustände im nichtrelativistischen Einteilchenmodell:
\[
i\hbar\frac{\partial\Psi(x,t)}{\partial t}
=\left[-\frac{\hbar^2}{2m}\frac{\partial^2}{\partial x^2}+V(x,t)\right]\Psi(x,t).
\]
Für einen rechteckigen Barrierenteil mit Höhe \(V_0>E\) gilt im Inneren:
\[
\psi(x)\propto e^{-\kappa x}\quad\text{(abklingender Anteil)},\qquad
\kappa=\frac{\sqrt{2m(V_0-E)}}{\hbar}.
\]
Für eine ausreichend breite/hohe Barriere sinkt die Transmission näherungsweise exponentiell mit der Barrierenbreite \(L\), etwa \(T\sim e^{-2\kappa L}\) bis auf Vorfaktoren. Die exakte Transmission hängt von Randbedingungen, Barrierenform und Energie ab.

**Wichtige Korrektur:** Tunneln bedeutet nicht, dass ein Teilchen klassisch „Energie leiht“ oder beliebig Energieerhaltung verletzt. Die stationäre Streulösung erhält die Energie; die Transmission ist eine quantenmechanische Wahrscheinlichkeit aus der Wellenfunktion. Tunneln ist für Alpha-Zerfall, Rastertunnelmikroskopie und bestimmte Schritte der stellaren Fusion relevant. Die konkrete Fusionsrate in Sternen hängt zusätzlich von Temperatur, Dichte, Coulomb-Barriere und quantenstatistischer Verteilung ab; „die Sonne funktioniert nur wegen Tunneln“ wäre zu grob.

**Spielidee — QUANTUM_BARRIER_LAB:** Höhe \(V_0\), Breite \(L\), Teilchenmasse \(m\) und Energie \(E\) variieren. Spieler lösen die stückweise Schrödinger-Gleichung, matchen \(\psi\) und Ableitung an den Grenzen, berechnen Reflexion/Transmission und vergleichen mit der exponentiellen Näherung. Ein Test prüft Normerhaltung \(R+T=1\) für das idealisierte verlustfreie eindimensionale Streuproblem.

## Folge 30 — Pauli-Prinzip, Fermionen/Bosonen und Atom-/Kernschalen

**SOURCE_REPORT:** Das Video entwickelt das Pauli-Ausschlussprinzip über die Vertauschung zweier identischer Elektronen und die Symmetrie ihrer gemeinsamen Wellenfunktion. Die antisymmetrische Kombination verschwindet, wenn zwei identische Fermionen exakt denselben Einteilchenzustand einnehmen sollen. Daraus folgen Elektronenbesetzung, vier Quantenzahlen und Unterschiede zwischen Fermionen und Bosonen. Anschließend wird der Gedanke auf Protonen und Neutronen in Kernschalen übertragen.

**MODEL / Austausch-Symmetrie:**
Für identische Fermionen:
\[
\Psi(\ldots,x_1,\ldots,x_2,\ldots)
=-\Psi(\ldots,x_2,\ldots,x_1,\ldots).
\]
Werden zwei identische Fermionen in denselben vollständigen Quantenzustand gesetzt, erzwingt die Antisymmetrie \(\Psi=-\Psi\), also \(\Psi=0\): dieser Zustand ist ausgeschlossen. Für identische Bosonen ist die Vielteilchenwellenfunktion symmetrisch. Elektronen, Protonen und Neutronen sind Fermionen; Photonen sind Bosonen.

**MODEL / Elektronenorbitale:** Ein Elektron im Atom wird im einfachen nichtrelativistischen Zentralpotential durch Quantenzahlen \(n,l,m_l,m_s\) beschrieben. Das Pauli-Prinzip bedeutet: Keine zwei Elektronen im selben Atom besitzen denselben vollständigen Satz dieser Quantenzahlen. Ein räumliches Orbital \((n,l,m_l)\) kann daher maximal zwei Elektronen mit entgegengesetztem Spin \(m_s=\pm\frac12\) enthalten.

**Kernschalenmodell:** Protonen und Neutronen füllen jeweils eigene Nukleonenzustände; beide Spezies sind Fermionen. Das Kernschalenmodell ist jedoch kein direktes Kopieren der Elektronenhülle: Nukleon-Nukleon-Wechselwirkung, Spin-Bahn-Kopplung, Paarung und Kernkräfte beeinflussen die Schalenstruktur. Die im Video verwendeten einfachen Energieleitern sind ein didaktisches Modell und keine vollständige Kernstrukturrechnung.

**Neutronensterne — Vorsicht:** Entartungsdruck und Pauli-Statistik sind wichtige Beiträge zum Zustand dichter fermionischer Materie. Die Stabilität eines Neutronensterns ist aber nicht allein mit dem Satz erklärbar, dass Zerfallsprodukte „keinen Platz mehr finden“. Dafür braucht man Gleichgewicht von Gravitation, Druck, Zustandsgleichung, Beta-Gleichgewicht und die Zusammensetzung dichter Materie. Diese Details gehören in ein eigenes, fachlich abgesichertes Modul.

**Spielidee — PAULI_SHELL_BUILDER:** Spieler platzieren Elektronen in Zuständen \((n,l,m_l,m_s)\) und das System verweigert doppelte vollständige Quantenzahlensätze. Danach wird dieselbe Zähl-/Besetzungslogik getrennt für Protonen und Neutronen in einem stark vereinfachten Kernschalenmodell angewendet. Ein Fortgeschrittenen-Level demonstriert symmetrische Bosonenzustände und antisymmetrische Fermionenzustände, ohne beide zu vermischen.

## Gemeinsamer Erkenntnisbogen 23–30

- 23: Modellregime, Vorhersage und Falsifizierbarkeit.
- 24: Planck quantisiert den Energieaustausch, nachdem das klassische Schwarzkörpermodell versagt.
- 25: Wellenfronten und stationäre optische Wege.
- 26: Interferenz im klassischen Wellenmodell und Quanten-Amplitudenmodell.
- 27: Photonenergie und Photonenimpuls werden in Photoeffekt und Comptonstreuung messbar.
- 28: Wellenfunktion, Normierung, Born-Wahrscheinlichkeit und Zustandsaktualisierung.
- 29: Schrödinger-Gleichung macht erlaubte Energiezustände und Tunneln berechenbar.
- 30: Austausch-Symmetrie und Pauli-Prinzip erklären Besetzungsregeln für Fermionen.

Die zentrale didaktische Progression ist jetzt vom Lichtsignal zu Quantenzustand und Vielteilchenstatistik gewachsen. Das ist eine fortlaufende Begriffskette, keine vollständige Theorie der Quantenmechanik.

## Neue Quests und bestehende Anschlussstellen

| Quest | Kernoperation | Bestehende Route |
|---|---|---|
| PHOTON_MATTER_COLLISION_LAB | Photoeffekt-Schwelle und Compton-Energie-/Impulsbilanz getrennt prüfen | Physics A–Z, Issue #22, PR #271 |
| WAVEFUNCTION_PROBABILITY_LAB | komplexe Amplituden, Normierung, Born-Regel, Messverteilung | Issue #22 Model IR/Adapter, Knowledge Forge, PR #293 |
| QUANTUM_BARRIER_LAB | Schrödinger-Randwertproblem, Reflexion/Transmission und Tunneln | Issue #22 Model IR/Adapter, PR #271 |
| PAULI_SHELL_BUILDER | Quantenzahlen, Austausch-Symmetrie und Besetzungsregeln | Physics A–Z, Knowledge Forge, Issue #22 |

Alle vier Quests sind BACKLOG/DESIGN, keine ausgeführten Simulatoren. Das bestehende LUMINI scalar Formula IR 0.1.0 führt keine komplexen Amplituden, Zustandsvektoren, Differentialgleichungs-Solver, Streumatrizen oder fermionischen Vielteilchenzustände aus. Der technische Anschluss muss über die vorhandenen Model-IR-/Adapterverträge erfolgen; keine zweite Quantenengine.

## Unabhängige Quellen

- OpenStax, [Photoelectric Effect and Compton Effect](https://openstax.org/books/university-physics-volume-3/pages/6-summary) — Schwellenfrequenz, Austrittsarbeit, Comptonstreuung und Energie-/Impulserhaltung.
- OpenStax, [Compton Effect and Photon Momentum](https://openstax.org/books/physics/pages/21-3-the-dual-nature-of-light) — Photonenimpuls \(p=h/\lambda\) und Comptonstreuung.
- OpenStax, [Schrödinger Equation](https://openstax.org/books/university-physics-volume-3/pages/7-3-the-schrodinger-equation) — stationäre Gleichung, Randbedingungen und Born-Interpretation.
- OpenStax, [Quantum Tunneling through Potential Barriers](https://openstax.org/books/university-physics-volume-3/pages/7-6-the-quantum-tunneling-of-particles-through-potential-barriers) — Transmission durch Barrieren und Abhängigkeit von Höhe/Breite.
- OpenStax, [Pauli Exclusion Principle](https://openstax.org/books/college-physics/pages/30-9-the-pauli-exclusion-principle) — identische Fermionen, Quantenzahlen und Elektronenbesetzung.
- OpenStax Chemistry, [Development of Quantum Theory](https://openstax.org/books/chemistry/pages/6-3-development-of-quantum-theory) — vier Quantenzahlen und maximal zwei Elektronen pro Orbital.
- NIST, [CODATA 2022 Fundamental Constants](https://physics.nist.gov/cuu/pdf/wallet_2022.pdf) — exakte SI-Definitionen von \(h\), \(e\) und \(c\); aktuelle numerische Konstantenreferenz für Tests.

## Offene Prüfaufgaben

- Welche Messdaten für Photoelektronen-Gegenspannung und Compton-Winkel sind offen lizenziert und reproduzierbar?
- Wie soll eine komplexe Amplitude in einer künftigen Model-IR-Erweiterung typisiert und serialisiert werden?
- Welche Messmodelle sollen zwischen projektivem Zustandsupdate, Dekohärenz und Interpretation unterscheiden, ohne offene Grundlagenfragen als geklärt darzustellen?
- Welche Randbedingungen und Solververfahren werden für die 1D-Schrödinger-Gleichung und Streumatrix verwendet?
- Welche Daten-/Einheitenstandards braucht das Kernschalenmodell, und welche Näherungen gelten nur für bestimmte Kernbereiche?
- Wie wird Neutronensternmaterie behandelt, ohne einfache Pauli-Bilder als vollständige Zustandsgleichung auszugeben?
