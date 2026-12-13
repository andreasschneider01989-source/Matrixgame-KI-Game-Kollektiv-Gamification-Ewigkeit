# Gaia dryland-biocrust micro-model v0.1

This is the first executable ecological slice in the Gaia Commons track. It models a deliberately small dryland biological soil crust with four carbon pools (cyanobacterial biomass, fungal biomass, EPS and detritus) plus substrate water storage.

## Run locally

From the repository root:

```bash
python -m pip install -e .
python -m lumini_compiler check examples/gaia/biocrust_parameters.lumini
python -m gaia_microcosm --days 28 --seed 42 --lumini-parameters examples/gaia/biocrust_parameters.lumini --output build/gaia/biocrust_run.json
python -m py_compile gaia_microcosm/*.py
pytest -q tests/test_gaia_microcosm.py
```

Open `web/gaia-canvas/index.html` in a browser. Use **JSON-Lauf laden** and select `build/gaia/biocrust_run.json`. The viewer is read-only: it does not change model state.

A four-day sample output is included at `examples/gaia/biocrust_run_demo.json`; it can be loaded directly without running Python first.

## Colab

The same code can run in Google Colab after cloning the public repository and running the commands above. Colab is an optional notebook environment; GitHub remains the canonical source and a Colab session is not a permanent server.

## Scope and limitations

- Evidence class: `MODEL`; no site calibration or field validation is claimed.
- The model demonstrates deterministic-by-seed execution and water/carbon bookkeeping.
- It does not yet model nitrogen, phosphorus, dissolved oxygen, species-level diversity, detailed biochemistry, atmospheric oxygen or a complete rainforest.
- Fungal assimilation is a simplified detrital-carbon transfer, not a universal description of mycorrhizal exchange.
- The model is not a restoration recommendation. Real interventions require local ecological assessment, permissions, landholder consent and monitoring.
