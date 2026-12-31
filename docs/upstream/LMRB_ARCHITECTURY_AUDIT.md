# LittleMaidReBirth-Architectury: audit

**Rule: reference only. No code, text or images may be copied from this project or its model loader.** We describe what a feature does and write our own.

| | |
|---|---|
| Repository | `SistrScarlet/LittleMaidReBirth-Architectury`, branch `1.20.1` |
| Commit studied | `a90b0614cfbe2ee90390c36c9652d1cafbb2c88d`, 5 April 2026, version 8.11.1 |
| History | 513 commits: 506 plus 7 merges, 2 November 2020 to 5 April 2026 |
| Model loader | `SistrScarlet/LittleMaidModelLoader-Architectury`, `2677cea690753391ed0e6f9e249d9ed1a28d5c65` |
| Licence | LittleMaid licence, non-commercial |
| Version in the reference screenshots | ReBirth 8.9.3 (`2c23003`), Model Loader 8.2.0, LMRBCompat 1.2.1 |

The screens in the screenshots are the same in 8.9.3 and 8.11.1. ReBirth's own work after 8.9.3 is brewing, tests, a split of the entity class and teleporting between dimensions.

## Who provides what

| Seen in the screenshots | Provided by |
|---|---|
| Inventory screen, side buttons, target settings, Maid Manager, work item slots | ReBirth |
| Model browser, sound pack browser, search lists, scroll bars | **Model Loader** |
| Mobs in the target list from other mods | The game's own list |
| Settings screens | Cloth Config |
| Nothing visible | LMRBCompat (guns and SlashBlade), Architectury |

## How it is built

| Area | How it works there | For us |
|---|---|---|
| Entity | One class, 1,640 lines after the split | Ours has 4,141 lines. Split it the same way over time |
| Stand-in player | **Removed** in 2023 (`a999462`), after a world-loading freeze (`bb0d537`) and several conflicts | Same defect as ours. We create it late and use it less |
| Jobs | Chosen by the item in her hand, with priorities. Item lists are data | We keep the original's trigger lists |
| Movement | Freedom, Escort, Tracer, plus Wait | The original already has all four |
| Targeting | Five flags per mob type, stored **per player** | See GUI-3 |
| Block work | One shared search, spread over several ticks | Good model for all our jobs |
| Saves | Entity data, plus a maid list in the player's data | We use a world registry |
| Network | One packet per action, owner checked, run on the server thread | Same idea, stricter checks |
| Tests | 93 automatic in-game tests in the Fabric test class | No such system on 1.12.2. We build a small one |

## Weak points we must not repeat

Read in the code, not tested in the game.

| Found | Consequence | Ours |
|---|---|---|
| The appearance packet does not check who owns the maid | Any player can change any maid's look | Owner checked |
| Target settings are accepted at any size | A client can send very large data | Size limit, known mobs only |
| Work slot count accepts 0 to 255 | Values above 18 are possible | Limited to real slots |
| Movement and wait packets have no distance rule | Works across the whole loaded area | Rule per preset, see GUI-4 |
| The movement change is sent only when the screen closes | Lost if the connection drops | Sent at once |
| The maid list is updated only while the owner is online | Position and state can be out of date without saying so | The world keeps it, with a time stamp |
| Entries for maids that no longer exist are never marked | "Alive" can be wrong | Own state for "not found" |
| The target list creates one of every mob to find defaults | Crashed with another mod (`8c0d482`) | Read from the registry, each failure caught |

## Their open problems

Their task list names unstable multiplayer with an unknown cause, maids lost while following redstone, and a drawing fault with KMExtend models. We cannot take any of this as finished.
