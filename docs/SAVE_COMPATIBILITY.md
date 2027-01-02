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
| Items: six Firis items and the sugar box | - | Yes | Yes. Maids in them come out. Baton and sugar box are only kept | same |
| Dropped items with a maid, villagers selling contracts | - | Yes | Changed once into an ordinary item and a librarian | As those |
| `MODETRIGGER`, `WaitMotion` | - | Yes | No: copy of its settings, pose of the moment | - |
| Friend/foe files | `config/littleMaidMob_<uuid>.iff` | same | Once per world | World data |
| Items that cannot be read | - | - | Kept as they are | Unchanged, until their mod is back |
| Cause of death | Kind and whole attacker | - | Kind | Kind |

New fields go into one group, `lmmx`. Now: `generation`, rises with each recovery, `unread`, her complete data from a load in which something failed, `voice`, `creature`, `aggressive`, `guard` and `protectedSlots`. In the registry, `Order` is what her owner said while she was away. The target settings of all players are in `data/lmmx_targets.dat` of the world. Later: saved command. A world opened again in 8.0.1.66 simply ignores the group, and that version has all the old faults. Tested: all 23 maids are there.

**Worlds opened here must not go back to Firis's Patch.** It deletes maids with the job names of 8.0.1.66, for example everyone who just follows you. Make a backup before the first start; the game does not do it by itself.

## Files of the world

| File | Content |
|---|---|
| `data/lmmx_maids.dat` | The maid registry. If it is deleted, it fills again as maids are seen, but the copies of missing maids are gone |
| `data/lmmx_set_aside/` | Data of old copies that turned up after a recovery. Never read by the mod |

## Contracts (8.3.0)

A maid in a contract is saved twice: complete in the item `lmreengaged:transfer_contract`, and as the copy in the registry. Going back from 8.3.0 to an older version removes the item, as the game does with every unknown item. So let all maids out of their contracts first. Without that, she is still in the registry and can be recovered after coming back to 8.3.0.

## Test worlds

| ID | Content | State |
|---|---|---|
| FIX-A23 | 23 maids from the 8.0.1.66 save code: 21 jobs, one with armour, one with a missing pack | Exists. In Firis: **18 of 23 survive** |
| FIX-A1 | One maid at the world spawn | Exists. The original never finishes loading |
| FIX-F23 | The same 23 from Firis | Exists |
| FIX-A23F | 23 maids with items, armour, effects and looks, and a chest with egg, key and porter, made by 8.0.1.66. It cannot run on a server, so the one missing function was added to a private copy. Its save code is unchanged | P3A: **23 of 23, every field** |
| FIX-F23F | The same from Firis's Patch 058, unchanged, with its items, a maid who is a sheep, a dropped maid and a contract villager | P3A: **23 of 23, every field**, 3 maids from items and animals |
| FIX-X | 23 maids with full items, enchantments, effects, modded armour and an item of a missing mod | Made by the test script |

Each fault gets a test that **fails with the old code first**.
