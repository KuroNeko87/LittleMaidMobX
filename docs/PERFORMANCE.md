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

## The same with 8.2.0-dev

1 January 2027, same computer and same script, Classic.

| Maids | Free | Fighting |
|---|---|---|
| 0 | 1.57 | - |
| 1 | 1.77 | 1.27 |
| 10 | 2.22 | 1.32 |
| 25 | 3.24 | **2.01** (target: 5) |
| 50 | **2.83** (8.0.1.66: 3.90) | **3.74** (8.0.1.66: 6.70) |

Slowest 5 percent with 50 maids: 5.0 free, 7.0 fighting. The time per drawn frame stayed between 2.3 and 3.5 ms. Up to 25 free maids there is no difference that means anything; with many and in fights she is faster than the original.

## A long time

`-Dlmmx.gametest.minutes` in the game tests: maids of twelve jobs get new work every minute. Dedicated server, Enhanced.

| | Maids | Time in the game | Milliseconds per tick | Memory |
|---|---|---|---|---|
| Alone | 100, all at work | 4 minutes | 7.8 to 9.7 (target: 20) | - |
| With the 74 server mods of INTEROPERABILITY_MATRIX | 48, all at work | **2 hours** | 2.5 to 5.3, slowest 5 percent under 10 | 682 MB after 10 minutes, 694 MB after 120 |

In these two hours the log has no error of this mod. Five of eight fighters fell against husks that never stopped coming; the registry has each of them as dead or waiting for revival.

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

Many different models at once in a pack of mods; real graphics cards.

An earlier run without any maids in it, caused by a cut-off command, was thrown away.
