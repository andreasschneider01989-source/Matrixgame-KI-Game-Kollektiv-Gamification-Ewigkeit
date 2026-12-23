# Software-Engineering-Index — Matrixgame / Kollektives KI-Game

Verknüpft Software-Engineering-Vorlesungsmaterial mit den Matrixgame-Projekten und dem
LLM-Entwicklungsprozess. Kuratiert; historische Dateien bleiben unverändert.

## Befund im Repository

Bereits strukturiert:
- `00_START_HERE.md`, `docs/INDEX.md`, `docs/AI_READING_GUIDE.md`, `llms.txt`
- `docs/DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md` — lebender Arbeitsplan für Mensch+KI
- `research/` — datierte Synthesen und Metriken
- `matrixgame-core/`, `matrixgame-protocol/`, `matrixgame_science/`, `src/`, `tests/`

Nicht indexiert (Root):
- `gametech1.pdf` … `gametech8.pdf`, `loesung01.pdf` … `loesung14.pdf`
  (vermutlich Vorlesungsmaterial — **Inhalt in dieser Session nicht ausgewertet, zu prüfen**)

## Strukturierungsvorschlag

```
docs/
  SOFTWARE_ENGINEERING_INDEX.md   (dieses Dokument)
  SE_Vorlesung/                   ( falls Material bestätigt:)
    README.md                     ( Überblick und Abhängigkeit zu Matrixgame)
    gametech/                     ( verlinkte PDFs mit Kurzbeschreibung)
    loesungen/                    ( verlinkte PDFs mit Kurzbeschreibung)
research/
  MATRIXGAME_SE_LLM_VERKNUEPFUNG.md ( SE-Lerninhalte ↔ LLM-Entwicklung)
```

## Verknüpfung mit den aktuellen Projekten

| Thema | Projekt-Bezug | Status |
|---|---|---|
| Testgetriebene Entwicklung | 41/41 Selbsttests + 9/9 Research-Tests, Mehrseed-Robustheit 18/18 | aktiv |
| Entwicklungskontinuität | DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md + ENTWICKLUNGSPLAN.md | aktiv |
| Modellvalidierung/Evidenz | Research-Workspace (Beleglage E0–E4, Brier-Score) | aktiv |
| Simulation als Lehrbeispiel | Kollisionsphysik, Battle-Royal-Zone, Belagerung mit Tests | aktiv |

## Nächste Schritte
1. PDF-Inhalte von gametech/loesung prüfen (Titel, Thema) und indexieren
2. Diese Struktur bei Bestätigung in `docs/INDEX.md` verlinken
3. Robustheitsergebnisse als datierte Synthese in `research/` ergänzen
