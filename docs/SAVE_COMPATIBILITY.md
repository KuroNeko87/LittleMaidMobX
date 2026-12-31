# Saved worlds

**Rule: one field that cannot be read never costs the maid or her items.** Unknown data is kept and written back.

| Data | 8.0.1.66 | Firis | Read | Write |
|---|---|---|---|---|
| Entity | `lmreengaged:littlemaid` | same | Both | same |
| `Mode` | `Escorter`, `FarmPorter`, `Torcher`, `Ripper` | `Escort`, `FarmPort`, `TorchLayer`, `Shearer` | Both | 8.0.1.66 name |
| `Mode`, unknown or empty | - | - | Keep the text, act as `Escorter`, log it | The kept text |
| `Wait`, `Freedom`, `Tracer` | Yes | Yes | Both | same |
| Revival (`DeathWait` and its fields) | Yes | Ignored | Both, also the misspelled name | same |
| Colour | `Color` | `ColorB` | Both | `Color` |
| Look | `texName` | same | Both | same |
| Armour look | `texArmor`, one | Four names | Both | Four, plus `texArmor` |
| Missing pack | Name kept | Mixed | Keep the name | Unchanged |
| `lmreengaged:MAID_EXP`, `EXP_BOOST` | Yes | Yes | Both | same |
| `homeX/Y/Z`, `homeWorld` | Yes | Yes | Both | same |
| Items: spawn egg, register key, porter | Yes | Missing | Keep | same |
| Items: six Firis items and the sugar box | - | Yes | Keep the IDs, behaviour decided after testing | same |
| Friend/foe files | `config/littleMaidMob_<uuid>.iff` | same | Once per world | World data |

New fields go into one group, `lmmx`: generation, calm or aggressive, protected slots, voice, saved command. A world opened again in 8.0.1.66 simply ignores the group.

## Test worlds

| ID | Content | State |
|---|---|---|
| FIX-A23 | 23 maids from the 8.0.1.66 save code: 21 jobs, one with armour, one with a missing pack | Exists. In Firis: **18 of 23 survive** |
| FIX-A1 | One maid at the world spawn | Exists. The original never finishes loading |
| FIX-F23 | The same 23 from Firis | Exists |
| FIX-X | Full inventories, revival, carried, strike, potion effects, modded armour, two owners, Nether and End | To be built in P2A-1 |

Each fault gets a test that **fails with the old code first**.
