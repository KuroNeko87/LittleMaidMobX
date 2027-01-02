# Tests

A test counts only after it has failed once on the old behaviour. The column "Original" says what the original did. "Unit" tests run with `gradlew build`; `gradlew test -Pchecked=<folder>` runs them on an unpacked older JAR. "Game" tests run in the game. `gradlew gameTest -Peula=true` runs most of them on a dedicated server: jobs, walking, hiring, targets, levels, saving, the restart and the maids of old versions, in Classic and Enhanced (`-Ponly=<text>` for some of them; results in `build/reports/gametest`). The option says that you accept the [EULA](https://aka.ms/MinecraftEULA) of Minecraft. Screens, packs and games with two players were tested in the maintainer's workspace, not with this command.

## Maids and items

| ID | Test | Issue | Original |
|---|---|---|---|
| REG-001 | Maid within the spawn area, restart | LMMX-001 | Loses both maids near the spawn. **Now passes**, game: three restarts |
| REG-002 | World with one maid per job, 23 maids, opened after an upgrade | LMMX-002 | Firis loses 5. **Now passes**, game: **23 of 23 from 8.0.1.66 and 23 of 23 from Firis, every field**, in Classic and Enhanced, opened twice |
| REG-003 | Hired maid with the job `Escorter` | LMMX-003 | Firis loses her. **Now passes**, game |
| REG-004 | Armour with texture number -1, and armour read early | LMMX-004 | Loses her. **Now passes**, game, client and server |
| REG-005 | Another mod asks for potion effects while she loads | LMMX-005 | Loses every maid. **Now passes**, game |
| REG-006 | Broken data in one field: maid stays, field is reported | LMMX-006 | Loses her. **Now passes**, game |
| REG-012 | Store named, enchanted and damaged items beside plain ones | LMMX-012 | Papers take on a name. **Now passes**, unit and game |
| REG-014 | Full inventory, full chest, every storing job | LMMX-014 | An error per stack. **Now passes**, game, one job |
| REG-015 | Every tool worn out in her hand, every job | LMMX-015 | Sword, shears, axe, bow: fine |
| REG-017 | Two listeners for the same event | LMMX-017 | Second is never called. **Now passes**, game |
| REG-030 | 100 restarts, 23 maids with modded items and effects | All | Fails at REG-001. **Now passes**, game: 23 of 23 each time. The only change in 100 restarts: two pieces of sugar eaten |
| REG-031 | Unload and reload the chunk 100 times | All | Not run. **Now passes**, game: nothing changed |
| REG-032 | Nether and End, there and back, with and without her | All | Same. **Now passes**, game: five trips to the Nether and one to the End, 23 of 23 |
| REG-033 | Owner leaves and returns; owner never returns | All | Server: maids stay. **Now passes**, game: owner never there |
| REG-034 | Pick up with Carry On, place, restart in between | All | Not run. **Now passes**, with a simulation that saves and removes her as such mods do. **Carry On itself is still to do:** its file for 1.12.2 was not at hand in P3A |
| REG-035 | Stop the game while she is cooking, storing, dying, reviving | All | Not run. **Now passes**, game: server killed five times while running, once while a maid waited for revival. Cooking, brewing, farming and storing: stopped and started again in P2A-4, nothing lost |
| REG-036 | Same maid loaded twice: one copy is kept aside, reported, never deleted silently | All | Second copy removed without a word. **Now passes**, game: the game itself refuses it while the first is loaded. After a recovery, the old copy goes into a file |
| REG-038 | Items of a missing mod, items with wrong or taken slots | LMMX-035 | Deleted. **Now passes**, unit and game |
| REG-039 | Quit while she rides on the player, enter again | LMMX-036 | Loses her. **Now passes**, game |
| REG-040 | Fill and empty each of her 24 slots | LMMX-037 | Error for both hands. **Now passes**, unit and game |
| REG-041 | Release a maid from a Maid Porter, save | LMMX-038 | Not saved. **Now passes**, game |
| REG-042 | Hire, pay and give potions with either hand | LMMX-040, 041 | Wrong item used up, bottle lost. **Now passes**, game |
| REG-043 | Cook with a full inventory empties a furnace | LMMX-042 | 16 of 80 steaks destroyed. **Now passes**, game |
| REG-044 | Use the stand-in like a player | LMMX-043 | Five errors. **Now passes**, game |
| REG-045 | Delete the region file with 23 maids, then recover all | Registry | No registry. **Now passes**, game: every item and setting as before |
| REG-047 | Something put into her empty hand by a command or another mod | LMMX-079 | Gone. **Now passes**, game |
| REG-048 | Death with doMobLoot off | LMMX-078 | Everything gone. **Now passes**, game |
| REG-049 | Values other mods give to players, when she is hurt | LMMX-082 | Server stops with Epic Fight. **Now passes**, game |
| REG-050 | Armour that answers a blow by hurting everyone near | LMMX-083 | Dead. **Now passes**, game |
| REG-051 | Nonsense in a book | LMMX-088 | Server stops. **Now passes**, game |
| REG-052 | The trigger item is used up after 32 times | LMMX-090 | Error. **Now passes**, game |
| REG-053 | The tab of creative mode shows the three items of the mod | | New. **Passes**, client |
| REG-060 | A contract brings the same maid to another owner: name, colour, level, look, voice, protected slots, days left. Not by a stranger, not inside a wall, and a copy does nothing | LMMX-100 | New. **Passes**, game |
| REG-061 | No contract while she wears a helmet, or where the setting is off | LMMX-100 | New. **Passes**, game |
| REG-062 | A lost contract: she is recovered for her former owner, and the contract does not count any more | LMMX-100 | New. **Passes**, game |
| REG-063 | When a welcome is due: after a day of the world or 20 minutes outside of the game, not at the first meeting, not for a new employer, kept in saves | LMMX-101 | New. **Passes**, unit |
| REG-064 | Maids welcome their employer once he is near and seen, one after another. Not from 20 blocks away, not on strike | LMMX-101 | New. **Passes**, game |
| REG-065 | Greetings are not left to chance, only chatter is, and the new line takes none of another sound | LMMX-101, LMMX-102 | New. **Passes**, unit |
| REG-066 | The cast of the voice in the mod has lines for every sound a maid knows and for no other, and the files fit to it | LMMX-103 | New. **Passes**, unit. In the running game, with the final files: heard without a pack on both versions; with `BuiltInVoice=false` only the sounds of the game; with a voice pack only the pack |
| REG-046 | Damaged entry in the registry file | Registry | No registry. **Now passes**, unit |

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

NET tests use a dedicated server with two real game clients, or a local network game. "Original" was run with only the reading of messages repaired, because without that nothing arrives at all (LMMX-047).

| ID | Test | Issue | Original |
|---|---|---|---|
| NET-001 | Server's game thread asleep while a message arrives | LMMX-010 | **Now passes**, game. The original was only read: its test player had been disconnected by NET-005 |
| NET-002 | Every action from a stranger and from 50 blocks away | LMMX-018 | All accepted. **Now passes**, game |
| NET-003 | One dye used per colouring, refused without dye | LMMX-019 | Three used, not refused. **Now passes**, game |
| NET-004 | A guest in a local network game hires, pays and opens her screen; the host cannot | LMMX-020 | Player reports. Could not be run, see PROJECT_STATUS. **Now passes**, game |
| NET-005 | Damaged, unknown, very long messages, unknown maid, any text for a list | LMMX-053 | Disconnected, text stored. **Now passes**, unit and game |
| NET-006 | Two maids clicked in one moment, two owners at once, somebody else's maid | - | **Now passes**, game |
| NET-007 | The owner's clicks on a dedicated server | LMMX-047 | Nothing happens. **Now passes**, unit and game |
| NET-008 | Friend/foe value: change, save, open the screen again, restart | LMMX-048, 049 | Wrong value shown, lost. **Now passes**, game |
| NET-009 | Item registered by one player | LMMX-050 | Counts for all. **Now passes**, unit |
| NET-010 | Maid on strike taken over with a cake | LMMX-051 | Former owner gets her back. **Now passes**, game |
| NET-011 | New look seen by others, at once and after coming back | LMMX-052 | Not seen. **Now passes**, game |
| NET-012 | A lead from her owner, from a stranger, on a wild maid | LMMX-057 | Stranger succeeds. **Now passes**, game |

## Interface

| ID | Test | Result |
|---|---|---|
| GUI-T1 | Main screen: job, movement, health, armour, level, effects, all tooltips, English and Japanese, small and normal size | Pass. Larger sizes do not fit the test window |
| GUI-T2 | Shift and click for armour, both directions | Pass |
| GUI-T3 | Every button of the main screen on a dedicated server | Same messages as in NET-007 |
| GUI-T4 | Look, colour and dye chosen in the list; armour for one piece; voice; each saved and loaded | **Passes**, game |
| GUI-T5 | 3,000 looks with sixteen colours: search, scroll, memory | **Passes**, game: 13 ms per frame, 1,024 pictures kept |
| GUI-T6 | Two players: a stranger cannot change look or voice, the other player sees and hears the choice, also after coming back | **Passes**, game |
| GUI-T12 | Looks of creatures: chosen, drawn, saved, mod removed, unknown names and strangers refused | **Passes**, game |
| GUI-T10 | Settings screen: preset, each switch, cancel, on a server, English and Japanese | **Passes**, game |
| GUI-T11 | Rules: both presets on a server, changed while two players play, saved, wrong words | **Passes**, unit and game |
| GUI-T8 | Maid Manager: list, search, every button and reason, near, far, Nether, dead, after coming back | **Passes**, game |
| GUI-T9 | Maid Manager on a server: 300 maids, strangers, broken commands, chunks loaded | **Passes**, game: 0 chunks, 0 dimensions, 1.2 ms per request |
| GUI-T7 | Movement, temper, target list and protected slots: every button, saved and loaded, English and Japanese | **Passes**, game |

## Behaviour

| ID | Test | Issue |
|---|---|---|
| REG-016 | Archer and farmer at x and z below zero | LMMX-016. **Now passes**, game: the whole course of AI-010 |
| AI-001 | Teleport: safe spot, not while working, not across dimensions | LMMX-024. **Now passes**, game: open field, walled in, lava around the owner, waiting, on a lead, free, owner in the air |
| AI-002 | Open doors, village doors at night, rails | LMMX-025. **Now passes**, game: wooden door open and closed, open iron door, rails, rails in a gap, village at night |
| AI-003 | Set a home, move, save, load: the home is the same | LMMX-044. **Now passes**, game, also through the Nether |
| AI-010 | One test per job, from tool to result to storing | LMMX-063 to 068. **Now passes**, game: every job in one course of 36 maids, also below zero, and with a restart in the middle of the work |
| AI-012 | Friends of her victim fight back | LMMX-069. **Now passes**, game: wolves, zombie pigmen, melee and bow |
| AI-013 | 60 idle farmers, cooks and brewers | LMMX-070. **Now passes**, game: 5 ms per tick |
| AI-015 | Wooden hoe, wooden sword, torch: the right job although they burn | LMMX-086. **Now passes**, game |
| AI-011 | What is in a protected slot is never put into a chest, and nothing new is put into an empty one | **Now passes**, unit and game. She may still use it |
| AI-014 | Every target setting against real creatures: first, back, never, not hand to hand, no bow, stay away; calm and aggressive | LMMX-071. **Now passes**, game: 11 pens |
| LEVEL-001, 002 | Every reward up to level 300, one by one and all at once: 15 name tags, 6 emeralds, 3 diamonds, 2 nether stars, 20 more hearts | LMMX-080, 081. **Now passes**, game |
| LEVEL-003, 004 | On strike no experience, no level is lost, health after loading | **Passes**, game |
| P3B-T1 | Totem, shield, hotbar, sorting, breeder and guard, each in Classic and in Enhanced | **Passes**, game |
| P3B-T2 | All old jobs with the new ones present | **Passes**, game: same results as before |
| P3A-T1 | Maids in items and animals of Firis's Patch come out with their data | LMMX-074. Old: lost with the items. **Now passes**, game |
| P3A-T2 | Dropped maid and contract villager of Firis's Patch | LMMX-075. Old: deleted. **Now passes**, game |
| P3A-T3 | Job after loading | LMMX-076. Old: 20 of 23 changed. **Now passes**, game |
| P3A-T4 | Back in 8.0.1.66 | 23 of 23, game. Back in Firis's Patch: 7 of 28 deleted, not repairable here |

## Packs

| ID | Test | Result |
|---|---|---|
| PACK-001 | Every pack of PACK_COMPATIBILITY.csv: its result is as recorded | Table filled from a run in the game, every look drawn |
| PACK-002 | Remove a pack, save, return it: the look comes back | Pass, single-player. On a server the names stay |
| PACK-003 | Pack code does not run before approval; changed file asks again; approval withdrawn | Pass. Game: asking and allowing. Unit: changed file, withdrawal |
| PACK-004 | Damaged, huge and dishonest archives | Pass, unit, game and server |
| PACK-005 | Voices with other files in the folder, wrong capitals, missing sounds | Pass, game. Not heard |
| PACK-006 | A model that fails while it is drawn: that model is replaced and reported, the game goes on | Old: the game ends. **Now passes**, game |
| PACK-007 | F3+T: pictures and voices are still there | Old: voices gone. **Now passes**, game |
| PACK-009 | Models of 1.5.1 and 1.6.4: Elsa5, Maia, ymntSet | Old: client stops or default look. **Now passes**, game and unit |
| PACK-010 | Models of ModchuLib v21d with MultiModelSet v30b, beside 48 packs | **Passes**, game: 319 looks |
| PACK-011 | 66 packs at once: 443 looks with and without armour, 103 more that are only armour or only wild, each in eight poses, looked at by eye | 41 had no head (LMMX-093). **Now passes**, game. Cirno of ymntSet has her ribbons above her head: the numbers in her pack say so |
| PACK-012 | 102 packs at once, among them 36 from 2012 to 2014: 571 looks with and without armour, each in eight poses, looked at by eye | Stef was broken after sneaking (LMMX-095). **Now passes**, game |
| PACK-013 | The example maid of the guide, compiled with only the JAR for Forge: as zip on Forge, as unpacked folder on Cleanroom, with armour, glowing eyes and a picture changed while the game runs | **Passes**, game |
| PACK-014 | The tall example maid beside Chloe2: eight poses, a bow and a sword in the bending hand, a ride in a minecart, both loaders | **Passes**, game. Armour looks of the ordinary maid are too small for her, as they have their own model |
| PACK-015 | 286 packs at once, 2,227 looks and 3,556 voices. Each of 469 models standing, waiting, walking on either foot, sneaking, sitting, aiming, with a sword and from behind, looked at by eye and compared before and after each repair. Two models without clothes and one pack of them were run for errors only | LMMX-096 to 098. **Now passes**, game. Six models of 2012 (skinload, Tachikoma) need Minecraft 1.2.5 and do not load. Elsa and Elsa2 have a loose skirt box when sneaking: their own numbers |
| PACK-016 | 14 packs for Minecraft 1.2.5 without any newer one beside them: 25 models in nine poses, with bow and sword, with and without armour. Then 286 packs at once, compared with before | LMMX-099. **Passed** on Cleanroom and Forge |
| PACK-008 | Armour of the built-in looks, in the world and in the list | Same picture as before the change |

## Addons

| ID | Test | Result |
|---|---|---|
| API-001 | The example addon builds against the mod | Every build |
| API-002 | Its job works, survives the removal of the addon and comes back | **Passes**, server |
| API-003 | Its button and action; the maid of another player; an unknown action | **Passes**, game |
| API-004 | Double, late and nameless registrations are refused | **Passes**, unit |

## Setup

| ID | Test | Result |
|---|---|---|
| BUILD-001 | Java 8 and Forge present, no class of Cleanroom | Pass |
| FORGE-001 | `gameTest` on a real server of Forge 14.23.5.2860 | 100 of 100, and 18 of 18 after a restart |
| FORGE-002 | A world of Forge opens on Cleanroom | 18 of 18 |
| FORGE-003 | A world of Cleanroom opens on Forge | 18 of 18 |
| FORGE-004 | Client: every screen, 321 looks of 50 packs | Pass |
| FORGE-005 | Players of Forge and Cleanroom on one server | Pass. Both see the same, a stranger can change nothing |
| BUILD-002 | Baseline source is in the history | Pass |
| BUILD-003 | Built from a fresh clone | Pass. Same test computer, downloads already present |
