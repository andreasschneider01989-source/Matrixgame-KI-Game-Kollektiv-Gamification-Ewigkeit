# Matrixgame Evolution Lab — Real-data evidence pipeline v0.2

**Date:** 19 December 2026  
**Status:** First external weather snapshot committed; no field calibration claimed.  
**Related implementation:** [Farm Patch v0.1 PR #275](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/275)  
**Related quest:** [Evolution Lab issue #274](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/274)

## 1. Why this stage matters

The goal is not to replace illustrative inputs with numbers that merely look real. The goal is to create an auditable chain:

**source → evidence class → measurement/model metadata → unit contract → time and location alignment → normalized data → simulation input → validation result.**

A value is only eligible for a calibration run when its source, units, time support, spatial support, quality flags and uncertainty are known. A station measurement, reanalysis grid cell, soil profile and model estimate are different evidence objects.

## 2. First reproducible weather snapshot

Two official DWD station locations were selected as geographic reference points:

| DWD station | Coordinates | Elevation | Historical daily archive |
|---|---:|---:|---|
| Darmstadt 00917 | 49.8809° N, 8.6779° E | 162 m | 01.08.1995–31.12.2025 |
| Frankfurt/Main 01420 | 50.0259° N, 8.5213° E | 100 m | 01.07.1935–31.12.2025 |

The DWD catalogue and daily-KL description identify these as station observation sources. DWD distinguishes the historical directory, whose records have completed operational quality control, from the recent directory, whose data are not yet fully quality controlled. The DWD ZIP payload was not reliably retrievable through the available download route during this execution; therefore **no DWD daily observation values are included in the committed CSV**.

Instead, the first data snapshot uses the Open-Meteo Historical Weather API with the explicit `models=era5` selection for 1 April–30 September 2025. It contains 183 daily values per location and 366 rows in total. ERA5 is gridded reanalysis, not a local thermometer or rain-gauge record.

| Location requested | ERA5 grid point returned | Precipitation total | FAO ET₀ total | Mean daily temperature |
|---|---|---:|---:|---:|
| Darmstadt 00917 | 50.00° N, 8.75° E | 335.80 mm | 689.16 mm | 17.2262 °C |
| Frankfurt/Main 01420 | 50.00° N, 8.50° E | 366.00 mm | 681.00 mm | 17.5322 °C |

The two grid cells differ by 30.20 mm in seasonal precipitation, −8.16 mm in reference ET₀ and +0.3060 °C in mean daily temperature (Frankfurt minus Darmstadt). This is a **regional reanalysis contrast**, not proof of a field-scale difference and not yet a comparison against DWD station readings.

## 3. Source and evidence classes

The machine-readable registry is `examples/agriculture/data_sources_v01.json`.

| Evidence class | Source | Current status | Interpretation |
|---|---|---|---|
| Station observation | DWD daily KL, Darmstadt 00917 and Frankfurt 01420 | Catalogue verified; raw archive pending | Actual station records, with quality flags and station metadata still to ingest |
| Gridded reanalysis | Open-Meteo Historical API / ERA5 | Daily snapshot committed | Observation-constrained model analysis; not a direct point measurement |
| Measured soil sample | HLNUG BodenViewer Hessen | Regional candidate | HLNUG describes about 5,000 georeferenced soil profiles; lab data availability varies |
| Measured soil sample | EU LUCAS 2018 TOPSOIL | Dataset catalogued; registration requested | 18,984 samples with measured soil chemistry, including organic carbon, N and P |
| Modelled soil estimate | ISRIC SoilGrids | REST API paused; WCS alternatives documented | Spatial model predictions, not laboratory measurements |
| Scenario assumption | Farm Patch v0.1 synthetic CSV | Existing reference scenario | Useful for tests and demonstrations, not empirical calibration |

Source links:
- DWD daily climate archive: https://opendata.dwd.de/climate_environment/CDC/observations_germany/climate/daily/kl/historical/
- DWD daily-KL dataset description: https://opendata.dwd.de/climate_environment/CDC/observations_germany/climate/daily/kl/DESCRIPTION_obsgermany-climate-daily-kl_en.pdf
- Open-Meteo Historical Weather API: https://open-meteo.com/en/docs/historical-weather-api
- Open-Meteo licence: https://open-meteo.com/en/license
- HLNUG BodenViewer Hessen: https://www.hlnug.de/themen/boden/information/internetviewer/bodenviewer-hessen
- LUCAS 2018 TOPSOIL: https://esdac.jrc.ec.europa.eu/content/lucas-2018-topsoil-data
- SoilGrids data access: https://docs.isric.org/globaldata/soilgrids/

Open-Meteo API data are offered under CC BY 4.0. Attribute Open-Meteo, identify ERA5 as the source model, link the licence, and state that the data have been transformed into a Matrixgame daily CSV snapshot. The free API tier is for non-commercial use; check the current terms before any commercial deployment.

## 4. Canonical daily data contract

The first normalized file is `examples/agriculture/era5_darmstadt_frankfurt_2025_apr_sep.csv`.

| Field | Canonical unit | Source variable | Temporal meaning |
|---|---|---|---|
| `date` | ISO date | `time` | Daily date in Europe/Berlin |
| `precipitation_sum_mm` | mm | `precipitation_sum` | Daily precipitation sum |
| `temperature_mean_c` | °C | `temperature_2m_mean` | Daily mean at 2 m |
| `temperature_min_c` | °C | `temperature_2m_min` | Daily minimum at 2 m |
| `temperature_max_c` | °C | `temperature_2m_max` | Daily maximum at 2 m |
| `et0_fao_mm` | mm | `et0_fao_evapotranspiration` | Daily reference evapotranspiration |
| `station_id` | identifier | DWD catalogue reference | Location key only; does not mean the row is a DWD observation |
| `source_id` | identifier | registry | Provenance foreign key |

The Python module `matrixgame_science/weather_archive.py` validates units, equal daily-array lengths, chronological unique dates, finite numeric values and non-negative precipitation/ET₀. Missing values remain missing. A seasonal total is returned only when the calendar is complete and every daily value for that variable is present. It does not silently convert units.

## 5. Why we do not calibrate Farm Patch v0.1 yet

The first Farm Patch model has one aggregate season and a deliberately synthetic water demand, soil bucket, mineral nutrient pools and carbon coefficients. The new weather series has a defined 183-day window. These are not automatically interchangeable.

In particular:
- seasonal rainfall and ET₀ totals do not encode the sequence of dry spells and rainfall events;
- no measured field soil-water, mineral-N, available-P or soil-carbon starting stocks have been joined;
- ERA5 spatial resolution is much coarser than a field plot;
- DWD station measurements have not yet been imported and quality-checked;
- crop, soil and management parameters remain scenario assumptions.

Therefore the new values are a **source-ingestion and scale check**, not a validation score. A proper validation needs a daily state-transition model and independent observed targets.

## 6. Six-step implementation sequence

1. **DWD observations:** retrieve station 00917 and 01420 historical daily-KL archives; parse product columns, missing-value codes, quality flags and station metadata. Compare daily precipitation and temperature with ERA5 on matched dates.
2. **Measured soil profiles:** inspect suitable HLNUG profile points around the Darmstadt region; preserve sampling date, horizon/depth, method, coordinates and measured properties. Use LUCAS for broader European samples where access conditions allow.
3. **Unit and support harmonization:** normalize mm, °C, kg/ha, depth in cm or m, carbon fractions and nutrient units; retain original values and conversion metadata. Join only within explicit temporal and spatial tolerances.
4. **Daily water-balance model:** introduce daily rainfall, ET₀ and soil-water states. Represent infiltration, runoff, drainage and crop water stress as time-stepped processes; keep all new coefficients explicit.
5. **Calibration and validation:** calibrate only against independent measured targets, use separate calibration and holdout periods, report residuals, bias, RMSE/MAE, mass-balance closure and sensitivity/uncertainty ranges.
6. **Cross-location and language parity:** replay the same versioned weather/soil fixtures at multiple places; compare Python and Java outputs; export verified causal nodes to Infinity Canvas and Evolution Lab without collapsing uncertainty or evidence classes.

## 7. Reproduction

From the repository root:

```bash
python examples/agriculture/fetch_era5_darmstadt_2025.py
python -m pytest -q
```

The first command calls the public Open-Meteo API for the fixed 2025 period and rewrites the daily CSV and manifest. Since an upstream reanalysis can later be corrected, the committed snapshot is the reproducible record for this run; rerunning the request is a refresh, not a guarantee of byte-identical data.

The targeted normalizer tests include completeness, unit rejection, missing values, duplicate dates, array shape and URL validation. No external API call is made by unit tests.

## 8. Next scientific checkpoint

The next decisive checkpoint is **DWD-versus-ERA5, same date, same variable, two distinct evidence classes**. Only after that succeeds should we fit the weather-to-soil-water transition. The project keeps a red line: no source class is upgraded to “measurement”, no model is called “validated”, and no synthetic parameter becomes “calibrated” merely because the code runs.

*Let's play, let's build, let's measure, let's validate.*


## 9. Satellite catalogue metadata — first Sentinel-2 slice

The official Copernicus Data Space STAC v1 endpoint was queried for the test bbox **8.66–8.70° E, 49.87–49.90° N** and period **1 April–30 September 2025**. The query returned **56 Sentinel-2 Level-2A product records**, of which **14** have tile-level `eo:cloud_cover` at or below 20%.

The clearest matching scene in the catalogue snapshot is:
- Product: `S2B_MSIL2A_20250811T102559_N0511_R108_T32UMA_20250811T131147`
- Acquisition: 2025-08-11T10:25:59.024Z
- Tile-level cloud cover: 0.004353%.
- Product metadata: https://stac.dataspace.copernicus.eu/v1/collections/sentinel-2-l2a/items/S2B_MSIL2A_20250811T102559_N0511_R108_T32UMA_20250811T131147

The item exposes:
- `B04_10m` — red surface-reflectance band at 10 m;
- `B08_10m` — near-infrared surface-reflectance band at 10 m;
- `SCL_20m` — scene-classification layer at 20 m.

The catalogue and metadata were retrieved successfully. The HTTPS asset alternatives identify OIDC authentication, and **no raster pixels have been downloaded**. Consequently, no field NDVI value or vegetation condition is claimed.

The reproducible snapshot is `examples/agriculture/sentinel2_darmstadt_2025_scene_index.json`; the standard-library adapter is `matrixgame_science/satellite_catalog.py`; refresh it with `python examples/agriculture/fetch_sentinel2_scene_catalog.py`.

The source registry now also includes NASA SMAP L3 daily surface-soil-moisture retrievals and SMAP L4 three-hourly surface/root-zone soil-moisture analyses. SMAP L4 is classified as a model estimate because it combines observations with a land-surface model and data assimilation. NASA's product overview reports 9 km grids, around 50-hour latency for L3 and around 7-day latency for L4.

Satellite data add spatial perception, but they do not remove the need for local quality masks, matched time windows, field boundaries and independent ground observations.
