# Formelsammlung 2.0 — Vision-Module V15 + V16 (06.12.2026, Evidenzklasse C)

Anschluss an V1–V14. Quellen: Upload "Weltformel Andreas Schneider" (13.07.2026) und die Recovery-Didaktik aus dem Gemini-Chat (Juli 2026, hier als Spielregel formuliert, ohne klinischen Anspruch).

## V15 — Recovery-Loss (Die neue Verlustfunktion)

**Kernsatz:** "Gewonnen ist nicht, dass der Fehler verschwindet. Gewonnen ist, wie schnell und gelassen du wieder im Fluss bist."

**Problem der alten Verlustfunktion:** `L_alt = Anzahl der Fehler`. Diese Funktion hat in einer Welt mit unvermeidlicher Entropie (Flusswiderstände, Rauschen, Reibung) ihr Minimum nie bei 0 — das System verliert definitionsgemäß immer.

**Neue Verlustfunktion:**
`L_neu = Recovery-Time` — die Dauer bis zur Wiederherstellung der inneren Stabilität und Arbeitsfähigkeit nach einem Fehler.

**Drei abgeleitete Spielregeln:**
1. **Gradient-Clipping (emotionale Obergrenze):** Der Frustrationswert pro Tick hat einen harten Deckel (Guardian-Konvention Q33: step = min(speed, dist, MAX_SCHRITT) auf die Emotion übertragen). Formel: `Frustration_eff = min(Frustration_raw, CLIP)`. Kleinere Abweichung ≠ Eskalation.
2. **Noise-Injection / Regularisierung:** Die 80/20-Regel als festes Feature — ein Ergebnis bei 80 % gilt als "kompiliert". Kleine Missgeschicke sind Dropout-Raten: sie machen das Netz resilient (unvollkommenheit als Anti-Overfitting-Feature).
3. **Anti-Adversarial-Wächter:** Der innerste Kritiker sucht gezielt das kleinste Rauschen, um die Gesamtklassifikation umzukippen (Adversarial-Pixel-Angriff auf die eigene Stimmung). Gegenmittel: Der ETIKETT-WÄCHTER (Q44): "Das ist ein Pixel, nicht das Bild."

**XP-Anbindung (Anti-Casino bleibt):** +XP für schnelle Recovery nach dokumentiertem Fehler (Z9-Tradition: dokumentierte Falsifikation zahlt sich aus). Nie XP für Fehlerfreiheit — das wäre eine Casino-Metrik mit unendlichem Hausvorteil.

## V16 — Existenz-Axiome und die Weltformel (Mapping in den Genesis-Core)

Upload "Weltformel" als geprüfte Axiom-Kette, mit Check-Nummern für die Genesis-Core-Testsuite:

| Axiom | Gehalt | Evidenz | Genesis-Check |
|---|---|---|---|
| A1 Existenz | "Es existiert eine Form von Existenz" — ohne Existenz nicht einmal die Möglichkeit künftiger Existenz | definitorisch (Klasse B) | existierender Check (Existenzaxiom, Kampf der Formeln) |
| A2 Veränderung | Ohne Möglichkeit zur Veränderung keine Zeit und keine Kausalität | definitorisch (Klasse B) | dS≥0/Zeitpfeil (bestehend) |
| A3 Messgrößen | Masse/Strecke/Zeit/Kraft mit SI-Einheiten kg/m/s/N | Klasse A (SI-Basis) | Dim-Wächter [L M T I Θ N J] (bestehend) |
| A4 3D-Raum | 1/r²-Intensitätsabfall beweist genau 3 Raumdimensionen + Pythagoras a²+b²=c² | Klasse B (Begründung: 1/r² entspricht Kugeloberfläche 4πr²; VORSICHT: Beweis ist zu stark formuliert — 1/r² zeigt Konsistenz mit 3D, nicht logische Notwendigkeit; Überbietung: "Konsistenz-Check", nicht "Beweis") | NEU: Check V16-1 (1/r² ↔ Kugelgeometrie, numerisch) |
| A5 Kinematik | v = s/t; a = 0.5·s/t² (nur bei konstanter Beschleunigung aus Ruhe — Präzisierung) | Klasse A | bestehend |
| A6 Trägheit | Ohne Kraft bleiben Richtung und Geschwindigkeit unverändert | Klasse A (Newton I) | bestehend |
| A7 Dynamik | F = m·a | Klasse A | Dim-Check (bestehend) |
| A8 Actio = Reactio | F(A→B) = −F(B→A) | Klasse A (Newton III) | bestehend (elastischer Stoß) |
| A9 Gravitation | F = G·m1·m2/r², G = 6,67430·10⁻¹¹ m³/(kg·s²) (CODATA) | Klasse A | bestehend (Fluchtgeschwindigkeit/Erde) |

**Ehrliche Überbietung (V16-Kernsatz):** A4 wird vom "Beweis" zum "Konsistenz-Check" abgestuft — ein Detail, aber genau so funktioniert Evidenzkultur: auch die eigene Weltformel bekommt Etiketten.

## V17 — Synapse-Brücke (neuer Connector, 06.12.2026)

Sage Synapse (Forschungsdatenplattform) ist verbunden: Projekt-/Entities-Suche, Wiki- und Metadaten-Abruf. Verwendung im Matrixgame: Klasse-A-Datenanker für Healthspan-/CRISPR-/Biologie-Module (Q69, Q30, Cellular-Maintenance-Simulator) — Datenprovenance und Lizenz pro Entity prüfen (Provenance = provenance-Feld im WorldSnapshot, gleiche Konvention).
