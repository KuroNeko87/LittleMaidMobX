# Differences from the original

Every intentional difference from LittleMaidReengaged 8.0.1.66 is listed here, by area.

| Area | Difference | Decision |
|---|---|---|
| Platform | This branch: regular Forge 1.12.2 with Java 8. Branch `main`: Cleanroom with Java 25 | D-P0-03, D-P10-01 |
| Name | Shown as LittleMaidMobX. The mod ID stays `lmreengaged` | D-P0-01 |
| Libraries | EBLib is no longer needed | LMMX-008 |
| Settings | Same file, same names. A wrong number becomes the default instead of stopping the game | - |
| Events | `EventLMRE` events are sent on Forge's event bus. Every listener receives them, not only the first | LMMX-017 |
| Servers | Dedicated servers work | LMMX-007, 009, 011 |
| Pictures | 13 copies of the game's own pictures removed. "Crafter_Steve" is made from the player's game | LMMX-013, 032 |
| Spawn egg | Only under Miscellaneous and in the search | LMMX-022 |
| Names | She is called LittleMaid, not `entity.LittleMaid.name`. Death messages contain her name | LMMX-021, 034 |
| Sight | Right block at negative coordinates, for archers and farmers | LMMX-016 |
| Loading | One unreadable detail no longer costs the maid, unknown jobs and items are kept | LMMX-002 to 006, 035 |
| Stand-in player | Made when she is in the world, not while she is loaded. `maidAvatar` is null until then | LMMX-001 |
| Shoulders | She is saved while she rides on you | LMMX-036 |
| Chests | Only exactly equal items are put together | LMMX-012 |
| Furnace | Food she cannot carry stays in it | LMMX-042 |
| Off hand | What you give her is taken from the hand that holds it. You get the bottle of a potion back | LMMX-040, 041 |
| New: maid registry | The world remembers every hired maid. Operators: `/lmmx list`, `missing`, `info`, `recover` | ADR-0010 |
| Servers, local network | Only her owner can change a maid, and he must be near. Guests can hire and command their own | LMMX-018, 020, 051 |
| Dye | One dye per change of colour | LMMX-019 |
| Leads | A hired maid can only be led by her owner | LMMX-057 |
| Friend/foe lists, registered items | Shown and saved correctly, one list per player | LMMX-048 to 050 |
| Her inventory | New arrangement, item names, armour by shift and click. Setting `ModelPackInventory` for the pictures of model packs | GUI-1, LMMX-055, 056 |
| Packs | Old texture, model and voice packs load. Models ask for permission once. Folders `LittleMaidPacks`, `LittleMaidResource` and `LMMLResources` work too | LMMX-023, 030, 031, 058 to 062 |
| Removed setting | `antiDoppelganger`. The game itself refuses a second maid with the same ID | ADR-0010 |
| Removed for addons | See "For addon authors" in docs/CHANGES.md. `EventHookLMRE.deleteDoppelganger`, `CommonHelper.mc`, `CommonHelper.isLocalPlay` | - |

The rules of the game, the amounts and the looks are unchanged.
