# Status

1 January 2027

| Milestone | Status |
|---|---|
| P0 | Done |
| P0b | Done, except the blocked items below |
| P1 | Done |
| GUI-0 | Done |
| P2 | Done. Runs on Cleanroom 0.7.21, client and dedicated server |
| P2A-1 | Done. No known fault loses a maid or an item. Maid registry running |
| P2A-2 | Done. Only her owner can change a maid. Works on servers and in local network games |
| GUI-1 | Done. New main screen |
| P2A-3 | Done. Texture, model and voice packs load |
| P2A-4 | Done. Every job passes its test. Doors, rails, teleport, home |
| GUI-2 | Done. Screens for look, armour and voice |
| GUI-3 | Done. Movement, temper, whom she fights, protected slots |
| GUI-4 | Done. Maid Manager and "call all maids" |
| First manual session | Done. Everything fine except missing models, now fixed (LMMX-073) |
| P3 | Done. Classic and Enhanced, settings screen, rules for servers |
| Trial | Done. Maids may look like creatures of other mods |
| P3B | Done. Totem, shield, hotbar, sorting, breeder, guard |
| P3A | Done. Worlds of 8.0.1.66 and of Firis's Patch: 23 of 23 maids each, every field |
| **MF-4, MF-5** | **Next: difficult packs, speed. Needs approval** |

## Blocked or left for later

| What | Why | When |
|---|---|---|
| Sound heard by a person | Test computer has no sound card | First manual session |
| Speed with a real graphics card | Same | First manual session |
| Rewards for levels | Saved and loaded, not tested one by one | P4 |
| Old forum civa.jp | Not reachable, only search summaries read | Open |
| LMLibrary licence | No request sent yet | Maintainer |
| 564 Firis changes | Sorted automatically, **not reviewed**. Each is read when its subsystem is worked on | P2A |
| 387 ReBirth changes | Sorted by their title only | When needed |
| Reward setting of the CurseForge project | Only the maintainer can see it | P7S |

## Known limits of 8.2.0-dev

**For testing. Make a backup of the world first.**

- Models that call the game by its short names of 1.6 show the default look: five looks of ymntSet, and Maia. MF-4. The versions of these packs converted for LittleMaidReBirth work.
- Packs for ModchuLib do not load their models (BL-09).
- A maid is known to the registry after her area has been loaded once with this version.
- A recovered maid is as she was at her last copy, up to one minute before she was last seen.
- `/lmmx` answers in English only.
- The Maid Manager cannot call maids who are far away or in another dimension.

Tested on Cleanroom 0.7.21 only, on Linux. The build with its unit tests also passes on Windows.

Rarely, the game can freeze while leaving a single-player world. This is the game's own fault and comes after the world is saved, see LMMX-054.

## Seen in the platform, not in this mod

On Cleanroom 0.7.21 a player who joins can be disconnected with "Can't serialize unregistered packet". The first two packets of the login are sent after the connection has already been switched to the game. It is a matter of timing: often on the slow test computer, mostly in a local network game. Joining again helped after one to four tries. Seen packet by packet; this mod has not sent anything at that point. To be reported to Cleanroom.
