# GRID-TACTICS-003 — Vier KI-Profile im Round-Robin

**Status:** freiwillige Strategie- und Experimentierquest  
**Version:** Grid Tactics AI Lab v0.3

## Ziel

Vergleiche MATERIAL, KING_HUNT, MOBILITY und BALANCED unter gleichen Suchbedingungen. Das Spielziel bleibt, den gegnerischen König zu besiegen und den eigenen zu schützen.

## Durchführung

1. Starte das Grid-Tactics-v0.3-JAR.
2. Öffne den Editor und stelle die Round-Robin-Konfiguration ein.
3. Beginne mit 1–2 Seeds, Suchtiefe 1 oder 2 und einem moderaten Zeitbudget.
4. Starte „Alle vier KI-Profile: Turnier“.
5. Vergleiche Siege, Remis, Niederlagen und Punkte. Jedes Profilpaar spielt mit vertauschten Teamfarben.
6. Wiederhole den Versuch mit einer höheren Tiefe oder mehr Seeds. Ändere pro Vergleich möglichst nur eine Variable.

## Beobachtungsfragen

- Wie ändert sich die Rangfolge, wenn die Suchtiefe steigt?
- Welche Strategie nimmt Königbedrohungen früh wahr?
- Erzeugt MOBILITY sinnvolle Positionierung oder unnötige Bewegungen?
- Verändert ein höheres Zeitbudget die Entscheidung oder nur die Suchknotenzahl?
- Bleibt ein Ergebnis bei vertauschten Teamfarben stabil?

## Evidenzgrenzen

Das Round-Robin ist eine reproduzierbare Experimentbasis, keine wissenschaftlich kalibrierte Spielstärkerangliste. Seeds variieren eine kleine Gruppe synthetischer Startaufstellungen; sie repräsentieren noch keine breite Positionsverteilung. Die 0–100-Anzeige ist eine Heuristik-Skala, keine Gewinnwahrscheinlichkeit. Die Gewichte sind handdefiniert und nicht trainiert.

Es gibt keine Strafe für verlorene Partien, Fehler oder Pausen. Ergebnisse dürfen als lokale aggregierte Notizen festgehalten werden; private Spielverläufe werden nicht automatisch hochgeladen.

## Nächster Forschungsabschnitt

Erweitere später das Benchmark-Set um Unit-Balance-Varianten, Geländeprofile und unabhängige Holdout-Stellungen. Erst mit vielen Spielen und Unsicherheitsintervallen sollte eine Aussage zur relativen Spielstärke getroffen werden.
