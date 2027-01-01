# Speed of the originals

Client with its own server, Cleanroom 0.7.21, Java 25, flat world, two processor cores, **software graphics**. Ten seconds per value, one run each. Milliseconds. Only differences of about 1 ms or more mean anything. Different computers give different values.

Maids: job Fencer, free, with a diamond sword. "Fighting": husks with 400 health nearby.

## Server time per tick (limit: 50 ms)

| Maids | 8.0.1.66 free | 8.0.1.66 fighting | Firis free | Firis fighting |
|---|---|---|---|---|
| 0 | 0.96 | - | 0.73 | - |
| 1 | 0.88 | 1.21 | 0.75 | 0.74 |
| 10 | 1.22 | 2.90 | 1.46 | 1.20 |
| 25 | 2.47 | 4.38 | 3.02 | 1.77 |
| 50 | 3.90 | 6.70 | 4.48 | 3.51 |

Slowest 5 percent with 50 maids: 6.7 free, 11.0 fighting (8.0.1.66); 7.3 and 7.4 (Firis).

The time per drawn frame stayed between 1.8 and 3.6 ms in every case.

## What it means

- Maids cost about 0.05 to 0.15 ms each per tick. **Speed is not the first problem of the original.**
- 50 maids are no problem for a normal computer. The target of 100 maids is realistic.
- Firis's fencers cost less while fighting. Why was not examined.

## Jobs that search for blocks (P2A-4)

60 idle maids, 20 each of farmers, cooks and brewers, on a grass field. Server time per tick:

| Before | After |
|---|---|
| 27 ms | 5 ms |

Nearly all of it was the farmers' search for water.

## Not measured

Large working farms; many different models; real graphics cards; other mods.

An earlier run without any maids in it, caused by a cut-off command, was thrown away.
