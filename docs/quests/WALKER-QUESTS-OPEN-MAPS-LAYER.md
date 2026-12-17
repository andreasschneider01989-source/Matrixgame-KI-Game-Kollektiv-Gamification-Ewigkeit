# WALKER-QUESTS — Die Open-Maps-Schicht des Matrixgame (07.12.2026, Evidenzklasse C)

Vision: Wie in den Alan-Walker-Musikvideos — Menschen finden sich auf der Karte, treffen sich real, wandern, musizieren, verbessern die Karte selbst und bauen darauf kollektive Reisen. Umsetzbar SOFORT, ohne eigene App, auf offener Basis.

## 1. Ehrliche Plattform-Korrekturen (Klasse A)
- Google Maps und Google Earth sind NICHT open source. Als Plugin-Basis ungeeignet. Lizenzierte Nutzung wäre fremdgesteuert (ASYMMETRIE-WÄCHTER: eine Seite lesbar, andere opak).
- Die offene Alternative existiert und ist reif: **OpenStreetMap** (Daten), **Organic Maps / OsmAnd** (FOSS-Apps, offline, Tracks), **uMap** (kollaborative Karten mit Markern direkt im Browser), **Mapillary** (offene Street-Level-Bilder, CC-BY-SA), **Sentinel-2 / Copernicus** (freies Satellitenbild, 10 m Auflösung, Klasse A), **OpenAerialMap** (Drohnenbilder, offen).
- Echtzeit-Standort teilen ist möglich (OsmAnd Online-GPS-Tracking, Google-Standortfreigabe), aber: **Consent-first** (Anschluss an PR #192): Teilen nur beidseitig, zeitlich begrenzt, abschaltbar. Kein Dauertracking.

## 2. Quest-Kette W1–W7 (klein, real, messbar)

| Nr. | Quest | Tool | Aufwand | XP |
|---|---|---|---|---|
| W1 | Erste kollektive Karte anlegen: 5 Marker (Treffpunkte Darmstadt: Weinbergsstraße, Bergstraße-Osthang, Herrngarten, Odenwald-Einstiege) | uMap (Browser, kostenlos) | 30 min | +100 |
| W2 | Erste Route planen und GEHEN: Odenwald-Route 5–10 km, in Organic Maps aufnehmen | Organic Maps + Track-Aufnahme | 1 Nachmittag | +200 |
| W3 | Karte verbessern: einen Weg in OSM korrekt eintragen oder Mapillary-Fotos beitragen — "Satellitenbild verbessern" ist real: jede Aufnahme verbessert die offene Karte für alle | OSM/iD-Editor, Mapillary-App | 1 h | +300 |
| W4 | Satelliten-Vergleich: dieselbe Route im Sentinel-2-Bild (Copernicus Browser) vs. eigene Track-Aufnahme — Physik-Didaktik: Auflösung, Wolken, Multispektral | Copernicus Browser | 1 h | +200 |
| W5 | Erstes reales Treffen: 1 Person aus eigenem Umfeld (Vater-Quest-Fortschritt Q-H-002) oder Walker-/Musik-Community-Event in der Nähe — Treffen über bestehende Strukturen (Meetup/Komoot/OSM-Community-Treffen Darmstadt) statt App-Bau | Real | 2 h | +500 |
| W6 | Runalyze-Messpfad: Wanderung mit GPS-Track, Distanz/Höhe/Zeit als echte Klasse-A-Messwerte (Runalyze-Connector vorhanden) — Harmonie-XP für nachweisbare Bewegung, nie für Selbstauskunft allein | Runalyze | integriert in W2 | +150 |
| W7 | Musik-Kollektiv-Quest: eigene Playlist zum Track, Video (Tür-Format 3×10 s, Q37) vom Weg — Andreas5564 als Nachweis und Begeisterungs-Kanal | YouTube | 1 h | +200 |

Anti-Casino: XP nur für nachweisbare Artefakte (Link, Track, Foto, Commit). Keine Zufallsbelohnungen. Regeneration (Pause in der Natur) ist vollwertiger Quest-Inhalt (V15 Recovery-Loss: Recovery-Time ist die Metrik).

## 3. Skalierungspfad (erst nach W5)
- Stufe 1: wiederkehrende Wochen-Walker-Quest (gleiche Karte, neue Route).
- Stufe 2: kollektive Karte mit mehreren Beitragenden (uMap teilen, Q48 CRDT-Geist).
- Stufe 3: Eigenes Web-Overlay auf OSM-Tiles (Leaflet, FOSS) mit Quest-Layer — erst wenn Stufe 1–2 lebendig sind (Maintenance before Maximization).
- Stufe 4: eigene App = MVP 5+ der Boulder-Dash-Architektur, nicht davor.

## 4. Anbindung ans Matrixgame
- W2/W6-Läufe speisen die Healthspan-Variablen (Bewegung, Regeneration, Schlaf-Qualität aus Rhythmus) — getrennte Outcome-Vektoren, nie ein einzelner "Glückswert".
- W3 ist das erste reale "Guardian-Projekt": kollektive Infrastruktur verbessern statt nur konsumieren ("Der Weg ist ein Archiv, das man betreten kann").
- W5 erfüllt die Relatedness-Komponente der SDT-Drei-Bedürfnisse (Q73): Autonomie ✓ Kompetenz ✓ Relatedness ← hier.
- Musik: Alan-Walker-Motive als Erzähl-Ebene (Klasse D, deklariert) — gemeinsames Hören und Wandern ist der messbare Kern, nicht die Fiktion.
