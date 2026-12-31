# Status

31 December 2026

| Milestone | Status |
|---|---|
| P0 | Done |
| P0b | Done, except the blocked items below |
| P1 | Done |
| GUI-0 | Done |
| P2 | Done. Runs on Cleanroom 0.7.21, client and dedicated server |
| P2A-1 | Done. No known fault loses a maid or an item. Maid registry running |
| **P2A-2** | **Next: multiplayer is safe** |

## Blocked or left for later

| What | Why | When |
|---|---|---|
| Two real players at once | Needs two accounts or a test server of our own version | P2A-2 |
| Sound heard by a person | Test computer has no sound card | First manual session |
| Speed with a real graphics card | Same | First manual session |
| Speed of farmers, cooks and other searching jobs | Needs a repeatable test farm | P2A-4 |
| Old forum civa.jp | Not reachable, only search summaries read | Open |
| LMLibrary licence | No request sent yet | Maintainer |
| 564 Firis changes | Sorted automatically, **not reviewed**. Each is read when its subsystem is worked on | P2A |
| 387 ReBirth changes | Sorted by their title only | When needed |
| Reward setting of the CurseForge project | Only the maintainer can see it | P7S |

## Known limits of 8.2.0-dev

**For testing. Make a backup of the world first.**

- Multiplayer is not protected yet: any player can change any maid (LMMX-018). P2A-2.
- Old texture packs are still purple (LMMX-030). P2A-3.
- A maid is known to the registry after her area has been loaded once with this version.
- A recovered maid is as she was at her last copy, up to one minute before she was last seen.
- `/lmmx` answers in English only until the Maid Manager exists.

Tested on Cleanroom 0.7.21 only, on Linux.
