# Tests

A test counts only after it has failed once on the old behaviour. The column "Original" says what the original did. "Unit" tests run with `gradlew build`; `gradlew test -Pchecked=<folder>` runs them on an unpacked older JAR. "Game" tests were run in the maintainer's test workspace and are not in the repository yet, see P4.

## Maids and items

| ID | Test | Issue | Original |
|---|---|---|---|
| REG-001 | Maid within the spawn area, restart | LMMX-001 | Freezes or loses her |
| REG-002 | World with one maid per job, 23 maids, opened after an upgrade | LMMX-002 | Firis loses 5 |
| REG-003 | Hired maid with the job `Escorter` | LMMX-003 | Firis loses her |
| REG-004 | Armour with texture number -1, and armour read early | LMMX-004 | To do |
| REG-005 | Another mod asks for potion effects while she loads | LMMX-005 | To do |
| REG-006 | Broken data in one field: maid stays, field is reported | LMMX-006 | Loses her |
| REG-012 | Store named, enchanted and damaged items beside plain ones | LMMX-012 | Papers take on a name |
| REG-014 | Full inventory, full chest, every storing job | LMMX-014 | An error per stack |
| REG-015 | Every tool worn out in her hand, every job | LMMX-015 | Sword, shears, axe, bow: fine |
| REG-017 | Two listeners for the same event | LMMX-017 | Second is never called |
| REG-030 | 100 restarts, 23 maids with modded items and effects | All | To do |
| REG-031 | Unload and reload the chunk 100 times | All | To do |
| REG-032 | Nether and End, there and back, with and without her | All | To do |
| REG-033 | Owner leaves and returns; owner never returns | All | Server: maids stay |
| REG-034 | Pick up with Carry On, place, restart in between | All | To do |
| REG-035 | Stop the game while she is cooking, storing, dying, reviving | All | To do |
| REG-036 | Same maid loaded twice: one copy is kept aside, reported, never deleted silently | All | To do |

After each: number of maids by ID, every slot with full item data, job, owner, contract, model, level.

## Start and servers

| ID | Test | Issue | Original |
|---|---|---|---|
| REG-007 | Server starts, no client class is loaded | LMMX-007 | Stops. **Now passes**, unit and game |
| REG-008 | Starts with no other mod | LMMX-008 | Stops. **Now passes**, unit and game |
| REG-009 | Server starts with natural spawning on | LMMX-009 | Stops. **Now passes**, unit and game |
| REG-011 | Maid lives on a server for ten minutes | LMMX-011 | Stops. **Now passes**, game: 22 of 22 maids, no error, 2.4 ms per tick |
| REG-013 | JAR replaces no file of the game. The maids' own pictures in `assets/minecraft/textures/entity/littlemaid` stay, packs refer to them | LMMX-013, 032 | Replaces 13. **Now passes**, unit |
| REG-021 | Every name has a translation | LMMX-021, 034 | No. **Now passes**, unit and game |
| REG-022 | Spawn egg in one tab and in search | LMMX-022 | In all 12. **Now passes**, game |
| REG-037 | A maid without a job causes no error | LMMX-033 | An error every tick. **Now passes**, game: 34 cases |

## Multiplayer

| ID | Test | Issue |
|---|---|---|
| NET-001 | Every handler runs on the game thread | LMMX-010 |
| NET-002 | Every action from a stranger, from far away, from another dimension, for a dead or missing maid: refused | LMMX-018 |
| NET-003 | One dye used per colouring, refused without dye | LMMX-019 |
| NET-004 | Second player on LAN hires and commands his maid | LMMX-020 |
| NET-005 | Damaged and oversized messages | LMMX-010 |
| NET-006 | Two screens open on the same maid | - |

## Behaviour

| ID | Test | Issue |
|---|---|---|
| REG-016 | Archer and farmer at x and z below zero | LMMX-016 |
| AI-001 | Teleport: safe spot, not while working, not across dimensions | LMMX-024 |
| AI-002 | Open doors, village doors at night, rails | LMMX-025 |
| AI-010 | One test per job, from tool to result to storing | - |
| AI-011 | Protected slots are never stored, burned or given away | - |

## Packs

| ID | Test |
|---|---|
| PACK-001 | Every pack of PACK_COMPATIBILITY.csv: its result is as recorded |
| PACK-002 | Remove a pack, save, return it: the look comes back |
| PACK-003 | Pack code does not run before approval; changed file asks again; approval withdrawn |
| PACK-004 | Damaged, huge and dishonest archives |
| PACK-006 | A model that fails while it is drawn: that model is replaced and reported, the game goes on |
| PACK-005 | Voices with other files in the folder, wrong capitals, missing sounds |

## Setup

| ID | Test | Result |
|---|---|---|
| BUILD-001 | Java 25 and Cleanroom classes present, transformation works | Pass |
| BUILD-002 | Baseline source is in the history | Pass |
| BUILD-003 | Built from a fresh clone | Pass. Same test computer, downloads already present |
