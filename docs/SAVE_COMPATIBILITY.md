# Saved worlds

**Rule: one field that cannot be read never costs the maid or her items.** Unknown data is kept and written back.

| Data | 8.0.1.66 | Firis | Read | Write |
|---|---|---|---|---|
| Entity | `lmreengaged:littlemaid` | same | Both | same |
| `Mode` | `Escorter`, `FarmPorter`, `Torcher`, `Ripper` | `Escort`, `FarmPort`, `TorchLayer`, `Shearer` | Both | 8.0.1.66 name |
| `Mode`, unknown or empty | - | - | Keep the text, act as `Escorter`, log it | The kept text |
| `Wait`, `Freedom`, `Tracer` | Yes | Yes | Both | same |
| Revival (`DeathWait` and its fields) | Yes | Ignored | Both | same |
| Colour | `Color` | `ColorB` | Both | `Color` |
| Look | `texName` | same | Both | same |
| Armour look | `textureArmorNameForClient`, one | The same with `Head`, `Chest`, `Legs`, `Feet` | Both | All five |
| Voice | - | - | `lmmx.voice` | same. Missing means: as her look |
| Missing pack | Name kept | Mixed | Keep the name | Unchanged |
| `lmreengaged:MAID_EXP`, `EXP_BOOST` | Yes | Yes | Both | same |
| `homeX/Y/Z`, `homeWorld` | Yes | Yes | Both | same |
| Items: spawn egg, register key, porter | Yes | Missing | Keep | same |
| Items: six Firis items and the sugar box | - | Yes | Keep the IDs, behaviour decided after testing | same |
| Friend/foe files | `config/littleMaidMob_<uuid>.iff` | same | Once per world | World data |
| Items that cannot be read | - | - | Kept as they are | Unchanged, until their mod is back |
| Cause of death | Kind and whole attacker | - | Kind | Kind |

New fields go into one group, `lmmx`. Now: `generation`, rises with each recovery, `unread`, her complete data from a load in which something failed, `voice`, `aggressive` and `protectedSlots`. The target settings of all players are in `data/lmmx_targets.dat` of the world. Later: saved command. A world opened again in 8.0.1.66 simply ignores the group, and that version has all the old faults.

## Files of the world

| File | Content |
|---|---|
| `data/lmmx_maids.dat` | The maid registry. If it is deleted, it fills again as maids are seen, but the copies of missing maids are gone |
| `data/lmmx_set_aside/` | Data of old copies that turned up after a recovery. Never read by the mod |

## Test worlds

| ID | Content | State |
|---|---|---|
| FIX-A23 | 23 maids from the 8.0.1.66 save code: 21 jobs, one with armour, one with a missing pack | Exists. In Firis: **18 of 23 survive** |
| FIX-A1 | One maid at the world spawn | Exists. The original never finishes loading |
| FIX-F23 | The same 23 from Firis | Exists |
| FIX-X | 23 maids with full items, enchantments, effects, modded armour and an item of a missing mod | Made by the test script |

Each fault gets a test that **fails with the old code first**.
