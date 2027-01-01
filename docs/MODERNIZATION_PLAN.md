# Plan

Order: maids and items first, then servers and multiplayer, then packs, then comfort.

| ID | Outcome | Done when |
|---|---|---|
| P0 | The original is understood | Assessment, ledgers, both client and server baselines |
| P1 | The project can be built | Clean build from a fresh clone, records in place |
| P2 | The original runs on Cleanroom, client and server | No errors from the mod in either log. LMMX-007, 008, 009, 011, 013, 021, 022 fixed with tests |
| P2A-1, done | Maids and items are safe | LMMX-001 to 006, 012, 014, 015, 017 fixed. Each test failed before the fix. 100 restarts with the 23 test maids, nothing lost. **Maid registry running** |
| P2A-2, done | Multiplayer is safe | LMMX-010, 018 to 020. Every action refused for the wrong player, distance, dimension, value |
| GUI-1, done | New main screen on the new network layer | Client screenshots, two players at once |
| P2A-3, done | Packs load: MF-1 textures, MF-2 model classes, MF-3 voices | Every look that Firis draws is drawn, except one that needs MF-4 (219 against 161), and the MORU voice pack. Missing pack comes back by itself |
| GUI-2, done | Model, armour and sound browsers | Usable with 3,000 textures, measured |
| P2A-4, done | Jobs, doors, rails, teleport | Every 8.0.1.66 job passes its test |
| GUI-3, done | Movement, calm or aggressive, target settings, protected slots | Old friend/foe files imported. Protected slots pass every storing test |
| GUI-4, done | Maid Manager screen | Opens and searches without loading a chunk, proven by a counter |
| P3, done | Presets and settings | Every setting documented and tested |
| P3B, done | Approved ideas for Enhanced: BL-12 to 17 | Each has its own switch, does nothing in Classic, and passes a test |
| P3A, done | Old worlds upgrade | 8.0.1.66 and Firis: 23 of 23 maids, every field |
| MF-4, MF-5, done | Difficult packs, speed | Result recorded for every pack |
| GUI-5, done | Addon API | One example addon builds against it |
| P4, done | Automatic tests complete | `gradlew gameTest`: 90 tests in the game and 18 after a restart. What needs a screen or two players stays in TEST_MATRIX |
| P5, done | Primitive Start | 11 of 15 scenarios in INTEROPERABILITY_MATRIX pass with the 75 mods that matter. Open: stages, claims, seasons, other cookers |
| P6, done | Audit and speed | All targets below met |
| P7, GUI-7, done | Guide, screenshots | `guide/`, and PACK_AUTHOR_GUIDE for pack authors |
| P7S | CurseForge page | Draft approved |
| P8, P9, done | Release 8.2.0 | Approved by the maintainer on 1 January 2027. Recommended: Cleanroom 0.7.21 |
| P10, done, branch `1.12.2-forge` | The same version for regular Forge 1.12.2 with Java 8 | Same features and same saves. Every test of P4 passes on Forge 14.23.5.2860, client and server. A world can be moved between both versions without a loss |

GUI-0 is done: `gui/GUI_FEATURE_PARITY.md`. GUI-6 is part of P8.

## Why the registry comes early

It changes how a maid is created, unloaded, killed and saved. Adding it after P2A-1 would mean testing all of that twice.

## Regular Forge comes last

Not everyone uses Cleanroom. Doing it after the release means carrying over finished code once instead of every change twice.

Until then, no class that only Cleanroom has is used without need. As of P2A-1 there is none. Known work: a second build setup, Java 8 instead of 25 (three places in the code so far), and whatever the tests on Forge show.

## Manual tests

Three sessions, not more: after P2A-2, after GUI-4, and at P8. Everything else runs automatically.

## Targets

| What | Target |
|---|---|
| Lost maids or items | 0 in 100 restarts |
| Idle maid | Not slower than 8.0.1.66 |
| 25 fighting maids | At most 5 ms per tick on the test computer |
| 100 maids | Playable: under 20 ms per tick on average |
| Model browser, 3,000 textures | Opens in under one second, no visible stutter |
| Primitive Start | Two hours without an error from this mod |
