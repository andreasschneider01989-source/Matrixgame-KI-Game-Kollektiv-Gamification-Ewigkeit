# Sentinel-2 and SMAP input source note — 19 December 2026

**Matrixgame layer:** Evidence-to-Simulation / IOO v0.1  
**Scope:** public catalogue metadata and product access documentation; no raster-pixel download or scientific vegetation/soil estimate is claimed.

## Copernicus Sentinel-2 L2A

The current Copernicus Data Space Ecosystem STAC API is `https://stac.dataspace.copernicus.eu/v1/`. The collection `sentinel-2-l2a` provides Level-2A atmospherically corrected surface reflectance. Depending on band, assets are provided at 10 m, 20 m or 60 m resolution.

For a small Darmstadt test area (WGS84 bounding box 8.66, 49.87, 8.70, 49.90), the official catalogue returned 56 product metadata records over 1 April–30 September 2025. Fourteen scenes had tile-level cloud cover no greater than 20%.

The clearest scene in this catalogue response:
- `S2B_MSIL2A_20250811T102559_N0511_R108_T32UMA_20250811T131147`
- Acquired: 2025-08-11T10:25:59.024Z
- Tile-level cloud cover: 0.004353%
- Product: https://stac.dataspace.copernicus.eu/v1/collections/sentinel-2-l2a/items/S2B_MSIL2A_20250811T102559_N0511_R108_T32UMA_20250811T131147

Verified assets in the item metadata:
- `B04_10m`: red surface reflectance, 10 m.
- `B08_10m`: near-infrared surface reflectance, 10 m.
- `SCL_20m`: scene classification, 20 m.

The product asset HTTPS alternatives declare OIDC authentication. The catalogue metadata was retrieved; image rasters were not downloaded. To calculate NDVI, retrieve red and NIR assets, apply the SCL mask, align the 10-metre grids and aggregate over a defined field polygon. Tile-level cloud cover cannot replace local pixel screening.

NDVI is a normalized spectral index:
[
NDVI = rac{NIR-Red}{NIR+Red}
]
It is a reflectance-derived indicator, not a direct measurement of crop yield, biomass, soil moisture or biodiversity.

Official sources:
- STAC API: https://documentation.dataspace.copernicus.eu/APIs/STAC.html
- Sentinel-2 mission and L2A product: https://documentation.dataspace.copernicus.eu/Data/SentinelMissions/Sentinel2.html
- Terms and conditions: https://documentation.dataspace.copernicus.eu/General/TermsAndConditions.html

## NASA SMAP

NASA Earthdata identifies:
- SMAP L3: daily surface soil-moisture retrievals, 9 km grid, approximately 50-hour latency.
- SMAP L4: surface and root-zone soil-moisture analyses, 9 km grid, 3-hourly time-averaged products, approximately 7-day latency.

L3 is a satellite retrieval. L4 is a data-assimilation/model product and must be represented as `model_estimate`, not a direct satellite reading. Neither product resolves a small field; it is best used as regional context or as an independent comparison layer where scale and product physics are compatible.

Official sources:
- NASA SMAP overview: https://www.earthdata.nasa.gov/data/platforms/space-based-platforms/smap
- SMAP L3: https://www.earthdata.nasa.gov/data/catalog/nsidc-cprd-spl3smp-e-006
- SMAP L4 V008: https://www.earthdata.nasa.gov/data/catalog/nsidc-cprd-spl4smgp-008

## Current Matrixgame status

- Sentinel-2 STAC query and compact metadata normalization: implemented in `matrixgame_science/satellite_catalog.py`.
- Snapshot: `examples/agriculture/sentinel2_darmstadt_2025_scene_index.json`.
- SMAP: registered as future source candidates; no SMAP observations downloaded.
- Raster pixels, NDVI, SCL masks, and in-situ validation: not yet implemented.
