# Loaders, measured

39 archives in the `mods` folder (Firis: `LittleMaidResource`), single-player, Cleanroom 0.7.21 with Java 25, software graphics, one run each. Results per pack: `PACK_COMPATIBILITY.csv`.

Every look was given to a maid and drawn once. "Drawn" means: no error, and its picture was found. It does not mean that it looks right.

| | 8.0.1.66 | With its converter switched on | Firis 9.3.8 with LMLibrary |
|---|---|---|---|
| Looks found | 78 | 79 | 171 with pictures |
| Drawn | 7, all built in | 7 | **165** |
| Purple and black | 71 | 71 | 0 |
| Stops the client | 0 | 1 | 6 |
| Archives that work completely | 0 | 0 | 28 |
| Start until the main menu | 11 s | not timed | 13 s |

On Forge with Java 8, 8.0.1.66 with its converter gives the same result.

## What it means

- Even with the converter, 8.0.1.66 cannot use these old packs. The converter alone is not the solution.
- Firis's result is the mark to beat. **All 165 looks must work with our own loader**, plus the 6 that crash.
- The 6 crashes have three causes: calls to obfuscated 1.6 names such as `ls` and `of`, one class of the old mod (`LMM_EntityCaps`), and no protection while drawing.

## Ours (MF-5)

38 packs, same computer, two runs.

| | |
|---|---|
| Reading all packs | 47 to 86 ms |
| Making all models, three sizes each | 710 to 789 ms |
| Looks drawn | 231 of 231 |

100 waiting maids in view, mean of ten seconds:

| | Server, per tick | Drawing, per frame |
|---|---|---|
| No maids | 1.0 to 1.2 ms | 2.4 to 2.6 ms |
| 100 maids, one look | 3.9 to 4.6 ms | 7.6 to 8.6 ms |
| 100 maids, 100 different models | 3.3 to 4.1 ms | 13.9 to 15.3 ms |

80 snapshots of the running game: the drawing time is spent in the graphics driver, and the server waits most of the time.

## Not measured

- LMLibrary's kept list on a second start
- ReBirth's loader: it runs on Minecraft 1.20.1 only, so its times cannot be compared
- Voices heard, armour looks, memory per model
