# Issue register

Problems in 8.0.1.66 that this project must fix. Player reports with their sources are in `HISTORICAL_ISSUES.csv`.

**Evidence:** *Run* = seen in a running game. *Read* = found in the source. *Reported* = from players only.
**Priority 1:** maids, items or worlds can be lost, or the game does not start.

## Maids and items

| ID | Problem | Cause | Evidence | Test | Milestone | Status |
|---|---|---|---|---|---|---|
| LMMX-001 | World never finishes loading, or a maid is dropped, when she is near the world spawn | Creating her creates a player, which loads the spawn, which loads her again | Run | REG-001 | P2A-1 | Open |
| LMMX-002 | Opening an 8.0.1.66 world in Firis deletes maids | Unknown job name | Run: 5 of 23 lost | REG-002 | P2A-1, P3A | Open |
| LMMX-003 | `Escorter`, the normal state of a hired maid, is one of those names | Firis renamed it `Escort` | Run. Giving a loaded maid this job in Firis also **crashes the client**, also with `Ripper` | REG-003 | P2A-1 | Open |
| LMMX-004 | Maid lost while loading with some modded armour | Armour without a vanilla texture number, or read too early | Read: Firis `502521a`, `1269f4f` | REG-004 | P2A-1 | Open |
| LMMX-005 | Maid lost when another mod asks for her potion effects | Stand-in not created yet | Read: Firis `86f5bb1` | REG-005 | P2A-1 | Open |
| LMMX-006 | Any other error while loading also costs the maid | One failure stops the whole load | Run | REG-006 | P2A-1 | Open |
| LMMX-012 | Items stored in a chest take on the data of other items, for example names | Compares items without their data | Run: 30 plain papers became copies of a named one | REG-012 | P2A-1 | Open |
| LMMX-014 | Error for every stack she puts in a chest. Players report crashes | Clears her slot with "nothing" instead of an empty stack. The error is caught and hidden | Run: 17 stacks, 17 errors, no crash, no item lost | REG-014 | P2A-1 | Open |

## Dedicated server

8.0.1.66 cannot run on a dedicated server. Firis's Patch can. All four were seen on Forge and Cleanroom.

| ID | Problem | Cause | Reports | Test | Milestone | Status |
|---|---|---|---|---|---|---|
| LMMX-007 | Stops at the start | Loads the client class `IResourcePack` | CurseForge issues 1 and 12, comments since 2018 | REG-007 | P2 | **Fixed in P2** |
| LMMX-008 | Stops at the start, client too | EBLib missing and not declared | At least eight comments | REG-008 | P2 | **Fixed in P2** |
| LMMX-009 | Stops at the start when natural spawning is on | Client-only method for biome names | None, hidden by the first | REG-009 | P2 | **Fixed in P2** |
| LMMX-011 | Stops as soon as a maid exists | Client-only inventory method | None, hidden by the first | REG-011 | P2 | **Fixed in P2** |

## Multiplayer

| ID | Problem | Cause | Evidence | Test | Milestone | Status |
|---|---|---|---|---|---|---|
| LMMX-010 | Messages are handled on the network thread | No hand-over to the game thread | Read | NET-001 | P2A-2 | Open |
| LMMX-018 | Any player can change any maid: look, colour, armour, freedom, experience boost | No owner or distance check | Read | NET-002 | P2A-2 | Open |
| LMMX-019 | Colouring takes one dye from **every** matching stack, and works without any dye | Loop does not stop, result not checked | Read | NET-003 | P2A-2 | Open |
| LMMX-020 | LAN guests are ignored | Owner compared by player object | Reported; Firis `4863f45` | NET-004 | P2A-2 | Open |

## Other

| ID | Problem | Cause | Evidence | Test | Milestone | Status |
|---|---|---|---|---|---|---|
| LMMX-013 | **Every player's default skin changes** | The JAR contains its own `entity/steve.png` | Read, matches five reports | REG-013 | P2 | **Fixed in P2** |
| LMMX-016 | Archer and farmer misjudge the way at negative coordinates | Rounds toward zero | Read | REG-016 | P2A-4 | **Fixed in P2.** Check in the game in P2A-4 |
| LMMX-017 | Only one listener receives the mod's events | Loop returns after the first | Read | REG-017 | P2A-1 | **Fixed in P2.** Own test in P2A-1 |
| LMMX-021 | Shown as `entity.LittleMaid.name` | Name in code and language file differ | Run | REG-021 | P2 | **Fixed in P2** |
| LMMX-022 | Spawn egg appears in every creative tab | Tab not checked | Read, two reports | REG-022 | P2 | **Fixed in P2** |
| LMMX-023 | Old model packs do not load | Converter missing from the released JAR | Read, run | PACK-001 | P2A-3 | Open |
| LMMX-030 | **Old texture packs are listed but drawn purple and black** | Pictures of the old folder `mob/littleMaid` are never opened | Run, both: 71 looks from 14 packs | PACK-001 | P2A-3 | Open |
| LMMX-031 | One faulty model stops the whole client | Errors while drawing are not caught | Run, both. Firis too | PACK-006 | P2A-3 | Open |
| LMMX-032 | The JAR contains 12 armour pictures of the game, which hide those of resource packs | Copied with older versions, identical to the game's | Compared with Minecraft 1.12.2 | REG-013 | P2 | **Fixed in P2.** Removed |
| LMMX-033 | An error in the log on every tick for dying maids | A maid without a job was not expected | Run: same number of errors in the original | REG-037 | P2 | **Fixed in P2** |
| LMMX-034 | "Your outOfWorld was killed by" | Her name was missing from the message | Run | REG-021 | P2 | **Fixed in P2** |
| LMMX-024 | Maids stay behind instead of teleporting | Not in this version | Run: 40 blocks | AI-001 | P2A-4 | Open |
| LMMX-025 | Maids stuck at doors and on rails | Path search | Reported; Verclene fixes exist | AI-002 | P2A-4 | Open |

## Not reproduced

Kept open, with what was tried. "Both" means Forge with Java 8 and Cleanroom 0.7.21 with Java 25, single-player, only EBLib added.

| ID | Report | Tried | Result |
|---|---|---|---|
| LMMX-015 | Crash when a tool breaks in her hand | Both, survival: iron sword, shears, axe, bow | All broke, no crash |
| LMMX-026 | Crash whenever a maid kills something | Both, survival: husk, spider, slime, enderman, one after another. Also a server with the owner away, and creative mode | No crash. With The Betweenlands the cause is known, Firis `b52e222` |
| LMMX-027 | Crash on picking up items | Same runs: plain and enchanted items, arrows, experience | No crash |
| LMMX-028 | Maximum health drops to one or two hearts | Not tried | - |
| LMMX-029 | Crash with Avatar Mod 2 and BetterPortals | Not tried | Tested only if someone reports it again |

## Notes for testers

- A maid copies creative mode from her owner. Her tools then never wear out, so tool tests need a survival owner.
- She stores items only when hired, free, not waiting and full.
