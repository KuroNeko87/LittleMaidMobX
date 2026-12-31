# The original, verified

| | |
|---|---|
| File | `LittleMaidReengaged-8.0.1.66-unofficial-1.12.2.jar`, 572,672 bytes, built 28 October 2017 |
| SHA-256 | `aa72e9d7b888d3e81545eb719edbd1ada46dc2f0df5a4f685c318e18ab0bba59` |
| SHA-1 | `e434267c1ac6aa49eaa5486d3364898035fe744d` |
| MD5 | `2bdeb935e376aabb8b65659f809c5ab6` |
| Source | Tag `v8.0.1.66-unofficial-1.12.2`, commit `f2d2e6c8687c91bf6e2d15108834261ea591fa22` |
| Compared | 145 of 145 classes, 2,182 members, all resources |
| Difference | The manifest: the source names a class converter, the released file does not |

`gradlew verifyBaseline` checks that this source is still in the history.

## Where it runs

EBLib is needed in every case.

| | Forge 14.23.5.2860, Java 8 | Cleanroom 0.7.21, Java 25 |
|---|---|---|
| Client, single-player | **Runs** | **Runs, unchanged file** |
| Dedicated server | Stops | Stops |

Seen in the client on both: she appears, is hired with a cake, opens her inventory, collects items, changes jobs, and is still there after leaving and joining again.

## Firis's Patch 9.3.8 with LMLibrary 1.1.5

| | Forge | Cleanroom 0.7.21 | Cleanroom 0.7.14 |
|---|---|---|---|
| Server | Runs | Runs | Runs |
| Client | Not tried | Runs | Not tried |

Test computer: two processor cores, 8 GB, Linux, software graphics, no sound card. Fugue and Scalar were not installed.
