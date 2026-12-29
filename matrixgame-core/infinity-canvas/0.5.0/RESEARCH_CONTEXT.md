# Research context — Matrixgame Infinity Canvas 0.5.0

**Status:** Implementierungsprototyp auf Basis von 0.4.9; Review und Java-21-CI sind Teil dieses Pull Requests.

## Ausgangslage

0.4.9 hatte bereits cursorzentrierten Mausrad-Zoom, Kamera-Follow, Kamera-Fokus, Rechteckauswahl, Shift-Klick für additive Einzelauswahl, Mitteltasten-Panning und Space+Drag-Panning. WASD und Pfeiltasten waren beide Kamera-Steuerung. Die Units bewegten sich ansonsten über RTS-Zielbefehle und die bestehende Physikintegration.

## Änderung in 0.5.0

- WASD wird zur gehaltenen Richtungssteuerung der ersten ausgewählten eigenen Unit.
- Pfeiltasten verschieben ausschließlich die Kamera.
- Diagonale Richtungsvektoren werden normiert.
- Manuelle Eingabe ersetzt nur die gewünschte Geschwindigkeit; Beschleunigung, Dämpfung, Geschwindigkeit, Energiekosten und Weltgrenzen bleiben in der Simulation.
- Fokusverlust löst alle gehaltenen Bewegungstasten und die manuelle Steuerung.
- Shift+Rechteckauswahl ergänzt die bestehende Auswahl.
- Turm-Bauauftrag erhält die Taste 4 und einen Button.
- Sichtbarer Hinweis auf die Eingaben im Canvas.

## Bestehende Grundlagen, die erhalten bleiben

- Deterministische Seed-basierte Simulation.
- Massen- und Energiebilanzen als Modellinvarianten.
- Ressourcen-Patches, Gebäude, Teams, Rollen, Kampf, Bauaufträge und Evolution.
- Export/Report und Forschungsansicht.
- Bestehende 0.4.9-Version bleibt unverändert.

## Lernbrücken

- **Datenstrukturen:** Unit-/Building-Listen und lineare Suche sind für kleine Szenen verständlich. Bei höheren Objektzahlen ist ein Uniform Grid / Spatial Hash als eigener, testbarer Index der nächste sinnvolle Schritt.
- **Algorithmen:** Rechteckauswahl, Nachbarschaftssuche, Wegfindung und Zielwahl sind unterschiedliche Probleme und brauchen jeweils eigene Akzeptanztests.
- **Strategie:** Die spätere Tactical Action Layer sollte einen kanonischen Aktionsraum von den momentan legalen Aktionen trennen. Eine Unit erhält nur Aktionen, die ihre Fähigkeiten und der Weltzustand erlauben.
- **Boulder-Dash:** Das Rasterspiel bleibt als eigener Regelmodus bestehen. Rasterbewegung und kontinuierliche RTS-Bewegung sollen nicht in einer einzigen unklaren Physik vermischt werden.
- **Infinity Canvas:** World-to-Screen- und Screen-to-World-Transformation sind die zentrale Grundlage für Zoomen, Panning, Achsenprojektionen und Auswahl.

## Offene nächste Schritte

1. Tactical Action Layer mit legalen Aktionen für MOVE, ATTACK, INTERACT, COLLECT, BUILD und WAIT.
2. Spatial Hash mit Vergleich gegen lineare Suche und reproduzierbare Benchmarks.
3. Grid/RTS Bridge mit stabilen IDs und klar getrennten Domänenregeln.
4. Replay der Eingabeereignisse mit Seed und Version.
5. Optionale, nicht-bestrafende Lernquests für Steuerung, Datenstrukturen und algorithmisches Denken.

Simulationsergebnisse bleiben Modellbefunde. Das Bestehen der Softwaretests ist keine Validierung eines realen physikalischen oder gesellschaftlichen Modells.
