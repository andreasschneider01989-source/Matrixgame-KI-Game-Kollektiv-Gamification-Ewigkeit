# BoulderDash Level JSON — schema version 1

A level file is portable game data. It contains no Swing components, rendering settings, runtime counters, or executable code.

## Fields

| Field | Type | Meaning |
|---|---|---|
| schemaVersion | integer | Must be 1; unknown versions are rejected |
| width / height | integer | Board dimensions, minimum 8 × 8 |
| seed | integer | Reproducibility seed reserved for future procedural extensions |
| requiredGems | integer | Number of gems required before the exit can be used |
| rows | string[] | Exactly height rows, each exactly width characters |

## Tile alphabet

- `#` — solid boundary wall
- `.` — empty space
- `d` — dirt
- `R` — rock
- `G` — gem
- `P` — player start
- `E` — exit

Exactly one `P` and one `E` are required. The outer boundary must be `#`. The exit and at least `requiredGems` gems must be reachable from the player start. Reachability currently treats rocks as blocking; dynamic pushing and falling are not simulated by the validator.

## Example A — compact tutorial level

```json
{
  "schemaVersion": 1,
  "width": 10,
  "height": 8,
  "seed": 42,
  "requiredGems": 1,
  "rows": [
    "##########",
    "#P..d...E#",
    "#..G.....#",
    "#........#",
    "#....R...#",
    "#........#",
    "#........#",
    "##########"
  ]
}
```

## Example B — two-gem challenge

```json
{
  "schemaVersion": 1,
  "width": 10,
  "height": 8,
  "seed": 31415,
  "requiredGems": 2,
  "rows": [
    "##########",
    "#P......E#",
    "#.G......#",
    "#........#",
    "#...R....#",
    "#.....G..#",
    "#........#",
    "##########"
  ]
}
```

## Compatibility contract

- Unknown schema versions and unknown fields are rejected.
- Duplicate JSON keys are rejected.
- Dimensions, row lengths, tile alphabet, boundary, player, exit, gem target, and basic reachability are validated before use.
- Loading a level never mutates the built-in seed-42 default.
- Future versions must define explicit migration rules; never silently discard fields.
