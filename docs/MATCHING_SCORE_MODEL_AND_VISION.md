# Vier-Ebenen-Matching: Gemini-Output, Vision und Automatisierung

**Status:** PROPOSED / experimenteller Code-Prototyp, keine validierte Bewertungsmethode.  
**Stand:** 2026-12-29  
**Quellhinweis:** Die folgende Archivfassung beruht auf dem vom Nutzer bereitgestellten Gemini-Text. Der geteilte Link wurde hier nicht unabhängig abgerufen.

## Kurzüberblick

Der Gemini-Text schlägt einen transparenten gewichteten Score aus vier normierten Werten vor: Resonanz, Realisierung, Familie und Makro. Er illustriert den Ansatz mit drei Beispielprofilen und einem Python-Skript. Die berechneten Endwerte der Tabelle sind korrekt: 0,6250, 0,7500 und 0,7200. Die Gesprächsantwort rechnet die zwischenzeitliche Variante mit Makro = 1,00 ebenfalls korrekt als 0,8400 aus; für das Familien-Fokus-Profil gilt in der Tabelle jedoch Makro = 0,40 und damit 0,7500.

Der Code ist als kleiner, deterministischer Modellbaustein in `matrixgame_science/matching_score.py` umgesetzt und durch `tests/test_matching_score.py` abgedeckt. Er verlangt eine explizite Einwilligungsangabe, validiert endliche Eingaben im Bereich 0 bis 1 und liefert ohne Einwilligung `None` statt eines missverständlichen Scores von 0.

## Vision und Zielsetzung

Im Einklang mit der bestehenden Matrixgame-Vision und dem [Collective Improvement Network](COLLECTIVE_IMPROVEMENT_NETWORK.md) ist die vorläufige Vision, freiwillige und nachvollziehbare Begegnungen oder Kooperationen als erkundbare Optionen sichtbar zu machen. Das Modell soll Fragen und Gespräche unterstützen, nicht Menschen sortieren oder Entscheidungen für sie treffen.

**Ziel für einen ersten Prototyp:** vier explizite, erklärbare Dimensionen und ein konfigurierbares Gewichtungsmodell so darstellen, dass die Beispielwerte reproduzierbar geprüft und später mit echten Definitionen versehen werden können.

Der konkrete Einsatzzweck ist im Gemini-Text nicht definiert. „Alltags-Dialog“, „Familien-Fokus“ und „Matrixgame-Pioniere“ sind daher ausschließlich illustrative Profilnamen. Vor einer Nutzung mit realen Personen muss geklärt werden, was Resonanz, Realisierung, Familie und Makro jeweils bedeuten, wer diese Werte festlegt und auf welcher freiwilligen Datengrundlage. Es gibt keine Evidenz, dass die Dimensionen oder Gewichte valide, fair oder prädiktiv sind.

**Nicht-Ziele:** keine Partnerschafts-, Familien-, Eignungs-, Persönlichkeits- oder Wertdiagnose; keine automatische Kontaktaufnahme; keine Rangliste als Entscheidung; keine Ableitung von Einwilligung aus einem hohen Score oder aus fehlenden Daten.

## Modell und reproduzierbare Beispiele

Jeder Dimensionswert liegt in `[0.0, 1.0]`. Die Standardgewichte sind:

| Dimension | Gewicht |
| --- | ---: |
| Resonanz | 0.40 |
| Realisierung | 0.25 |
| Familie | 0.20 |
| Makro | 0.15 |

Für eine ausdrücklich einvernehmliche Auswertung gilt:

`score = 0.40 × resonanz + 0.25 × realisierung + 0.20 × familie + 0.15 × makro`

| Beispielprofil | Resonanz | Realisierung | Familie | Makro | Score |
| --- | ---: | ---: | ---: | ---: | ---: |
| Alltags-Dialog | 0.90 | 0.70 | 0.30 | 0.20 | **0.6250** |
| Familien-Fokus | 0.75 | 0.80 | 0.95 | 0.40 | **0.7500** |
| Matrixgame-Pioniere | 0.80 | 0.60 | 0.50 | 1.00 | **0.7200** |

Die Schreibweise `zwang_filter = 1.0` taucht im Gemini-Text als Rahmung auf, ist aber weder Teil der dargestellten Formel noch des dortigen Python-Skripts. Im Paket ist Einwilligung deshalb eine separate boolesche Schranke und kein numerischer Faktor. Einwilligung muss ausdrücklich vorliegen; sie ist jederzeit widerrufbar und kann nicht aus Profilwerten abgeleitet werden.

## Ausführbarer Vertrag

Import: `from matrixgame_science import MatchingWeights, matching_score`

- Vier Positionsargumente entsprechen Resonanz, Realisierung, Familie und Makro.
- `consented` ist ein erforderliches, boolesches Schlüsselwortargument. `False` liefert `None`; dabei werden Profilwerte nicht ausgewertet.
- Bei Einwilligung müssen alle vier Werte endlich und im Intervall `[0, 1]` liegen.
- `MatchingWeights` akzeptiert nur endliche, nichtnegative Gewichte, deren Summe innerhalb `1e-9` bei `1.0` liegt.
- Der Score wird auf vier Nachkommastellen gerundet. Fehlerhafte Werte oder Gewichte lösen `TypeError` beziehungsweise `ValueError` aus.
- Laufzeitabhängigkeiten: keine. Die Tests werden von der vorhandenen Python-CI ausgeführt.

Der ursprüngliche Gemini-Code setzt `einvernehmlich=True` standardmäßig voraus und prüft weder Wertebereich noch Endlichkeit der vier Profilwerte. Der neue Vertrag vermeidet eine implizite Zustimmung und weist ungültige Werte zurück. Er ist dennoch ein technischer Prototyp, keine Freigabe für produktive oder folgenreiche Anwendungen.

## Automatisierung und Governance

Das Repository hat bereits einen GitHub-Actions-Workflow unter `.github/workflows/python-app.yml`. Er installiert das Paket und führt `python -m pytest` bei Pushes auf `main` und Pull Requests gegen `main` aus; damit werden auch der neue Modulcode und die neuen Tests automatisch geprüft. Es wurde kein zusätzlicher Workflow angelegt.

Die Repository-Konfiguration meldet Copilot-Cloud-Automationen als deaktiviert und nicht verwaltbar. Daher wurde keine laufende Copilot-Automation erstellt. Eine spätere Automatisierung sollte zunächst nur deterministische Validierung und erklärbare Ausgaben übernehmen. Keine automatische Auswahl, Kontaktaufnahme, Veröffentlichung oder Entscheidung über Menschen. Änderungen an Dimensionen, Gewichtungen, Zweck und Datennutzung benötigen menschliche Prüfung.

## Provenienz: vom Nutzer bereitgestellter Gemini-Output

Referenz: [Gemini-Dialog](https://share.gemini.google/Yt61pOrh7pil). Die folgende Inhaltskopie erhält den in diesem Auftrag übermittelten relevanten Originaltext; die Aussage über fehlenden GitHub-Schreibzugriff beschreibt die damalige Antwort und nicht den aktuellen Repo-Status.

> **Berechneter Output (4-Ebenen-Matching-Modell)**
>
> Beispielwertebereich `0.0` bis `1.0`, `zwang_filter = 1.0`, Gewichte `0.40 / 0.25 / 0.20 / 0.15`:
>
> | Profil | Resonanz (0,40) | Realisierung (0,25) | Familie (0,20) | Makro (0,15) | Gesamt-Score |
> | --- | --- | --- | --- | --- | --- |
> | **Alltags-Dialog** | 0,90 | 0,70 | 0,30 | 0,20 | **0,6250** |
> | **Familien-Fokus** | 0,75 | 0,80 | 0,95 | 0,40 | **0,7500** |
> | **Matrixgame-Pioniere** | 0,80 | 0,60 | 0,50 | 1,00 | **0,7200** |
>
> Rechenweg für Familien-Fokus: `0.40 * 0.75 + 0.25 * 0.80 + 0.20 * 0.95 + 0.15 * 1.00` = `0.30 + 0.20 + 0.19 + 0.15` = `0.84` – Korrektur beim Makro-Wert: Mit `0.40` für Makro ergibt sich `0.30 + 0.20 + 0.19 + 0.06 = 0.7500`.
>
> **Python-Modul für dein GitHub-Repo (`matching_score.py`)**
>
> ```python
> from dataclasses import dataclass
>
>
> @dataclass(frozen=True)
> class Gewichte:
>     resonanz: float = 0.40
>     realisierung: float = 0.25
>     familie: float = 0.20
>     makro: float = 0.15
>
>     def validieren(self) -> None:
>         summe = self.resonanz + self.realisierung + self.familie + self.makro
>         if abs(summe - 1.0) > 1e-9:
>             raise ValueError(f"Gewichte muessen 1.0 ergeben, aktuell: {summe}")
>
>
> def gesamt_score(
>     resonanz: float,
>     realisierung: float,
>     familie: float,
>     makro: float,
>     gewichte: Gewichte = Gewichte(),
>     einvernehmlich: bool = True,
> ) -> float:
>     gewichte.validieren()
>     if not einvernehmlich:
>         return 0.0
>     wert = (
>         gewichte.resonanz * resonanz
>         + gewichte.realisierung * realisierung
>         + gewichte.familie * familie
>         + gewichte.makro * makro
>     )
>     return round(wert, 4)
>
>
> if __name__ == "__main__":
>     profile = {
>         "Alltags-Dialog": (0.90, 0.70, 0.30, 0.20),
>         "Familien-Fokus": (0.75, 0.80, 0.95, 0.40),
>         "Matrixgame-Pioniere": (0.80, 0.60, 0.50, 1.00),
>     }
>     for name, werte in profile.items():
>         score = gesamt_score(*werte)
>         print(f"{name}: {score:.4f}")
> ```
>
> **Vorlesefreundliche Kurzfassung:** Drei Profile wurden mit dem Vier-Ebenen-Modell ausgewertet. Alltags-Dialog erreicht null Komma sechs zwei fünf null. Familien-Fokus erreicht null Komma sieben fünf null null. Matrixgame-Pioniere erreicht null Komma sieben zwei null null.