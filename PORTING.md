# Differences from the original

Every intentional difference from LittleMaidReengaged 8.0.1.66 is listed here, by area.

| Area | Difference | Decision |
|---|---|---|
| Platform | Cleanroom with Java 25 only | D-P0-03 |
| Name | Shown as LittleMaidMobX. The mod ID stays `lmreengaged` | D-P0-01 |

| Libraries | EBLib is no longer needed | LMMX-008 |
| Settings | Same file, same names. A wrong number becomes the default instead of stopping the game | - |
| Events | `EventLMRE` events are sent on Forge's event bus. Every listener receives them, not only the first | LMMX-017 |
| Servers | Dedicated servers work | LMMX-007, 009, 011 |
| Pictures | 13 copies of the game's own pictures removed. "Crafter_Steve" is made from the player's game | LMMX-013, 032 |
| Spawn egg | Only under Miscellaneous and in the search | LMMX-022 |
| Names | She is called LittleMaid, not `entity.LittleMaid.name`. Death messages contain her name | LMMX-021, 034 |
| Sight | Right block at negative coordinates, for archers and farmers | LMMX-016 |
| Removed for addons | `CommonHelper.mc`, `CommonHelper.isLocalPlay` | - |

The rules of the game, the amounts and the looks are unchanged.
