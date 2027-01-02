# Issue register

Problems in 8.0.1.66 that this project must fix. Player reports with their sources are in `HISTORICAL_ISSUES.csv`.

**Evidence:** *Run* = seen in a running game. *Read* = found in the source. *Reported* = from players only.
**Priority 1:** maids, items or worlds can be lost, or the game does not start.

## Maids and items

| ID | Problem | Cause | Evidence | Test | Milestone | Status |
|---|---|---|---|---|---|---|
| LMMX-001 | World never finishes loading, or a maid is dropped, when she is near the world spawn | Creating her creates a player, which loads the spawn, which loads her again | Run: both maids near the spawn gone after one restart, which took 104 seconds | REG-001 | P2A-1 | **Fixed in P2A-1** |
| LMMX-002 | Opening an 8.0.1.66 world in Firis deletes maids | Unknown job name | Run: 5 of 23 lost | REG-002 | P2A-1, P3A | **Fixed in P2A-1** |
| LMMX-003 | `Escorter`, the normal state of a hired maid, is one of those names | Firis renamed it `Escort` | Run. Giving a loaded maid this job in Firis also **crashes the client**, also with `Ripper` | REG-003 | P2A-1 | **Fixed in P2A-1** |
| LMMX-004 | Maid lost while loading with some modded armour | Armour without a vanilla texture number, or read too early | Run: gone after leaving and entering the world. Also Firis `502521a`, `1269f4f` | REG-004 | P2A-1 | **Fixed in P2A-1** |
| LMMX-005 | Maid lost when another mod asks for her potion effects | Stand-in not created yet | Run: no maid can be created or loaded. Also Firis `86f5bb1` | REG-005 | P2A-1 | **Fixed in P2A-1** |
| LMMX-006 | Any other error while loading also costs the maid | One failure stops the whole load | Run | REG-006 | P2A-1 | **Fixed in P2A-1** |
| LMMX-012 | Items stored in a chest take on the data of other items, for example names | Compares items without their data | Run: 30 plain papers became copies of a named one | REG-012 | P2A-1 | **Fixed in P2A-1** |
| LMMX-014 | Error for every stack she puts in a chest. Players report crashes | Clears her slot with "nothing" instead of an empty stack. The error is caught and hidden | Run: 17 stacks, 17 errors, no crash, no item lost | REG-014 | P2A-1 | **Fixed in P2A-1** |
| LMMX-035 | Items of a missing mod are deleted when she is loaded. An item with a wrong slot number replaces another | Unreadable items are skipped, taken slots not checked | Run | REG-038 | P2A-1 | **Fixed in P2A-1** |
| LMMX-036 | Maid gone after quitting while she rides on the player's shoulders | The game does not save riders of a player | Run | REG-039 | P2A-1 | **Fixed in P2A-1** |
| LMMX-037 | Error when another mod takes an item from her hands or asks for slot -1 | Hand slots missing in one method, numbers not checked | Run | REG-040 | P2A-1 | **Fixed in P2A-1** |
| LMMX-038 | Maid released from a Maid Porter is lost at the next save | Created as a nameless subclass the game cannot save | Run | REG-041 | P2A-1 | **Fixed in P2A-1** |
| LMMX-039 | Her attacker is created again each time she is loaded | Whole attacker saved as the cause of death | Read | - | P2A-1 | **Fixed in P2A-1.** Only the kind of damage is kept |
| LMMX-040 | With cake or sugar in the off hand, an item from the **main** hand is used up instead | Always takes from the selected slot | Run: a diamond paid for the contract | REG-042 | P2A-1 | **Fixed in P2A-1** |
| LMMX-041 | The empty bottle of a potion disappears | Asks what the item was after it is gone | Run | REG-042 | P2A-1 | **Fixed in P2A-1** |
| LMMX-042 | **Cook destroys finished food that does not fit into her inventory** | Furnace emptied in any case | Run: 16 of 80 steaks | REG-043 | P2A-1 | **Fixed in P2A-1.** It stays in the furnace |
| LMMX-043 | Errors when other mods use her stand-in like a player: shoulders, main hand, teleport, recipes | It has the maid's data and no connection | Run: five functions. Found by Firis `b52e222`, `ab5066a`, `91098a0` | REG-044 | P2A-1 | **Fixed in P2A-1** |

## Dedicated server

8.0.1.66 cannot run on a dedicated server. Firis's Patch can. All four were seen on Forge and Cleanroom.

| ID | Problem | Cause | Reports | Test | Milestone | Status |
|---|---|---|---|---|---|---|
| LMMX-007 | Stops at the start | Loads the client class `IResourcePack` | CurseForge issues 1 and 12, comments since 2018 | REG-007 | P2 | **Fixed in P2** |
| LMMX-008 | Stops at the start, client too | EBLib missing and not declared | At least eight comments | REG-008 | P2 | **Fixed in P2** |
| LMMX-009 | Stops at the start when natural spawning is on | Client-only method for biome names | None, hidden by the first | REG-009 | P2 | **Fixed in P2** |
| LMMX-011 | Stops as soon as a maid exists | Client-only inventory method | None, hidden by the first | REG-011 | P2 | **Fixed in P2** |

## Multiplayer

| ID | Problem | Cause | Evidence | Test | Milestone | Status |
|---|---|---|---|---|---|---|
| LMMX-010 | Messages are handled on the network thread | No hand-over to the game thread | Run: two players on a server, once the messages arrived (LMMX-047) | NET-001 | P2A-2 | **Fixed in P2A-2** |
| LMMX-018 | Any player can change any maid: look, colour, armour, freedom, experience boost | No owner or distance check | Run: two players on a server, once the messages arrived (LMMX-047) | NET-002 | P2A-2 | **Fixed in P2A-2** |
| LMMX-019 | Colouring takes one dye from **every** matching stack, and works without any dye | Loop does not stop, result not checked | Run: two players on a server, once the messages arrived (LMMX-047) | NET-003 | P2A-2 | **Fixed in P2A-2** |
| LMMX-020 | LAN guests are ignored | Owner compared by player object | Reported; Firis `4863f45` | NET-004 | P2A-2 | **Fixed in P2A-2** |
| LMMX-046 | A mod that inspects her job classes on a server gets an error | Public methods name client classes | Run | REG-007 | P2A-2 | **Fixed in P2A-2** |
| LMMX-047 | **On a dedicated server every button on her screens does nothing** | Asks for memory a server's network buffer does not have | Run: an error for each message | NET-007 | P2A-2 | **Fixed in P2A-2** |
| LMMX-048 | On a server the friend/foe screen shows wrong values and does not save | Different numbers for the same message | Run | NET-008 | P2A-2 | **Fixed in P2A-2** |
| LMMX-049 | In single-player friend/foe lists and registered items are lost at the next start | Saved, never read | Run. Player report, Verclene 108 | NET-008 | P2A-2 | **Fixed in P2A-2** |
| LMMX-050 | An item registered by one player counts for all | All share one list | Run | NET-009 | P2A-2 | **Fixed in P2A-2** |
| LMMX-051 | A former owner takes his maid back with one click | She remembers him until he leaves | Run | NET-010 | P2A-2 | **Fixed in P2A-2** |
| LMMX-052 | Others do not see her new look. A model is forgotten when it has not her colour | Not sent on; fallback stored as the choice | Run | NET-011 | P2A-2 | **Fixed in P2A-2** |
| LMMX-053 | A damaged message disconnects its sender. Friend/foe files accept any text | Nothing is checked | Run | NET-005 | P2A-2 | **Fixed in P2A-2** |
| LMMX-057 | A stranger can lead a hired maid away | The game's own rule for leads knows no owner | Run | NET-012 | GUI-1 | **Fixed after GUI-1** |

## Other

| ID | Problem | Cause | Evidence | Test | Milestone | Status |
|---|---|---|---|---|---|---|
| LMMX-013 | **Every player's default skin changes** | The JAR contains its own `entity/steve.png` | Read, matches five reports | REG-013 | P2 | **Fixed in P2** |
| LMMX-016 | Archer and farmer misjudge the way at negative coordinates | Rounds toward zero | Read | REG-016 | P2A-4 | **Fixed in P2.** Checked in the game in P2A-4 |
| LMMX-017 | Only one listener receives the mod's events | Loop returns after the first | Read | REG-017 | P2A-1 | **Fixed in P2.** Own test since P2A-1 |
| LMMX-021 | Shown as `entity.LittleMaid.name` | Name in code and language file differ | Run | REG-021 | P2 | **Fixed in P2** |
| LMMX-022 | Spawn egg appears in every creative tab | Tab not checked | Read, two reports | REG-022 | P2 | **Fixed in P2** |
| LMMX-023 | Old model packs do not load | Converter missing from the released JAR | Read, run | PACK-001 | P2A-3 | **Fixed in P2A-3.** Packs that call the game by its short names of 1.5 and 1.6: **fixed in MF-4** |
| LMMX-030 | **Old texture packs are listed but drawn purple and black** | Pictures of the old folder `mob/littleMaid` are never opened | Run, both: 71 looks from 14 packs | PACK-001 | P2A-3 | **Fixed in P2A-3** |
| LMMX-031 | One faulty model stops the whole client | Errors while drawing are not caught | Run, both. Firis too | PACK-006 | P2A-3 | **Fixed in P2A-3** |
| LMMX-058 | A maid whose pack is missing gets a random look, another one each time, or cannot be seen | The replacement is chosen by chance, and may not have her colour | Read | PACK-002 | P2A-3 | **Fixed in P2A-3** |
| LMMX-059 | Voice packs are silent | Names with capitals cannot be opened since 1.11 | Run: the file comes back empty | PACK-005 | P2A-3 | **Fixed in P2A-3.** To be heard by a person |
| LMMX-060 | Pack voices are gone after F3+T or another language | Registered once, forgotten when the game reloads | Run | PACK-007 | P2A-3 | **Fixed in P2A-3** |
| LMMX-061 | `LivingVoiceRate` of a pack has no effect | Stored with capitals, looked up without | Read | PACK-005 | P2A-3 | **Fixed in P2A-3** |
| LMMX-062 | An unknown line in a voice pack stops the game at the start | The error is not caught | Read | PACK-005 | P2A-3 | **Fixed in P2A-3** |
| LMMX-032 | The JAR contains 12 armour pictures of the game, which hide those of resource packs | Copied with older versions, identical to the game's | Compared with Minecraft 1.12.2 | REG-013 | P2 | **Fixed in P2.** Removed |
| LMMX-033 | An error in the log on every tick for dying maids | A maid without a job was not expected | Run: same number of errors in the original | REG-037 | P2 | **Fixed in P2** |
| LMMX-034 | "Your outOfWorld was killed by" | Her name was missing from the message | Run | REG-021 | P2 | **Fixed in P2** |
| LMMX-055 | Items in her inventory show no name under the mouse | The screen never asks for it, needed since 1.12 | Run. Player report | GUI-T1 | GUI-1 | **Fixed in GUI-1** |
| LMMX-056 | Grey boxes instead of arrows for changing the model | Old form of a method, never called | Run | GUI-T1 | GUI-1 | **Fixed in GUI-1** |
| LMMX-024 | Maids stay behind instead of teleporting | Not in this version | Run: 40 blocks | AI-001 | P2A-4 | **Fixed in P2A-4** |
| LMMX-025 | Maids stuck at doors and on rails | Path search | Run: five cases | AI-002 | P2A-4 | **Fixed in P2A-4** |
| LMMX-044 | Her home is wherever she was when the world was saved | Saves her position instead of her home | Run | AI-003 | P2A-4 | **Fixed in P2A-4** |
| LMMX-045 | No experience from the furnace when she takes everything | Asks for the experience after the stack is empty | Read | AI-010 | - | **Fixed after GUI-4**, D-AI-03 |
| LMMX-063 | **Server crash when the item in her hand changes while she is busy** at a chest or furnace | The job is removed before its task ends | Run | AI-010 | P2A-4 | **Fixed in P2A-4** |
| LMMX-064 | **Server crash when a maid with shears is near lit TNT** | TNT is treated as a living enemy | Run | AI-010 | P2A-4 | **Fixed in P2A-4** |
| LMMX-065 | A brewer without a stand freezes for good and fills the log, 26,000 lines a minute | Works at a block that was never found | Run | AI-010 | P2A-4 | **Fixed in P2A-4** |
| LMMX-066 | A brewer leaves potions unfinished or in the stand, and wastes fuel | Stops when her last blaze powder is in the stand. Takes bottles out while they brew | Run | AI-010 | P2A-4 | **Fixed in P2A-4** |
| LMMX-067 | A full farmer stores one stack, then goes back to the field | Her job is chosen again after every stack | Run | AI-010 | P2A-4 | **Fixed in P2A-4** |
| LMMX-068 | A shearer stands at a fence for ever | No limit for a sheep she cannot reach | Run | AI-010 | P2A-4 | **Fixed in P2A-4** |
| LMMX-069 | Wolves and zombie pigmen do not help their friends against her | They attack her stand-in player | Run, `9d546e0` | AI-012 | P2A-4 | **Fixed in P2A-4** |
| LMMX-070 | Idle farmers slow down the server | Looks for water 162 times per block | Run: 60 idle maids, 27 ms per tick | AI-013 | P2A-4 | **Fixed in P2A-4**: 5 ms |
| LMMX-071 | The friend/foe setting of wild wolves and ocelots does nothing | An animal without owner counts as another player's pet | Read and run | AI-014 | GUI-3 | **Fixed in GUI-3** |
| LMMX-073 | Models of packs converted for LittleMaidReBirth are missing | They ask for the class names of that mod | Log of the first manual session, run | PACK-001 | After GUI-4 | **Fixed.** 90 looks of MultiModelSet instead of 3 |
| LMMX-074 | Items of Firis's Patch are deleted with the maids in them | Unknown items | Run: 8 items, 2 maids | P3A-T1 | P3A | **Fixed in P3A** |
| LMMX-075 | Dropped maids and contract villagers of Firis's Patch are deleted | Unknown entity and profession | Run: both gone | P3A-T2 | P3A | **Fixed in P3A** |
| LMMX-076 | Maids change their job because the world was loaded | Everything in her hand counts as new after loading | Run: 20 of 23 | P3A-T3 | P3A | **Fixed in P3A** |
| LMMX-077 | A maid from level 20 who is not revived in time vanishes with all her things. No drop, no entry in the registry | She is "hurt" once more to end it, but the game refuses to hurt who has no health | Run: 9 diamonds gone | REG-035 | P4 | **Fixed in P4** |
| LMMX-078 | With the game rule doMobLoot off, a dead maid leaves nothing | Her things are dropped as loot | Run | REG-048 | P4 | **Fixed in P4** |
| LMMX-079 | An item that a command or another mod puts into her hand vanishes while she holds nothing | Ignored without a slot in use | Run: 5 diamonds gone | REG-047 | P4 | **Fixed in P4** |
| LMMX-080 | The reward of a level is now and then given twice | Rounding: right after a new level she counts as one lower | Run: 16 name tags for 15 | LEVEL-001 | P4 | **Fixed in P4** |
| LMMX-081 | Several levels at once: every event for addons names the last level. Right after being hired she counts as on strike for a moment | The level after all of them is sent; the contract is only looked at in her next tick | Run | LEVEL-002, REG-042 | P4 | **Fixed in P4** |
| LMMX-082 | With Epic Fight the server stops when a monster hits a maid | Her stand-in player has only her own values, not those other mods give to every player | Run | INT-09, REG-049 | P5 | **Fixed in P5** |
| LMMX-083 | Armour that hurts everyone near its wearer, such as Shadow Steel of Metallurgy, kills her at the first blow | The wearer is her stand-in, so she counts as somebody near, again and again | Run | INT-08, REG-050 | P5 | **Fixed in P5** |
| LMMX-084 | Ripe plants can be taken for unripe ones, and in a winter of another mod the other way round | She asks whether bone meal would help, and other mods answer that in their own way | Read | INT-01 | P5 | **Fixed in P5** |
| LMMX-085 | What she puts into a chest of Lootr is lost | It looks like a chest, but every player finds only his own things in it | Read | INT-05 | P5 | **Fixed in P5** |
| LMMX-086 | A wooden hoe makes a cook of her, and torches too if another mod makes them burn | Anything that burns counted before hoes and torches | Run | AI-015 | P5 | **Fixed in P5** |
| LMMX-087 | Weapons that need time before each blow do nothing in her hand | She hits at her own pace and swings her arm first | Run | INT-07 | P5 | **Fixed in P5** |
| LMMX-088 | A book with the text `dominantArm:-1`, used on one's own maid, stops the server. Any player could do it | The number is not checked downwards | Read, then run | REG-051 | P6 | **Fixed in P6** |
| LMMX-089 | With MineFantasy Reforged the log fills with "Skill Stats are null" | It prepares a player when he enters the world, which her stand-in never does | Run | INT-07 | P6 | **Fixed in P6** |
| LMMX-090 | The last of the 32 uses of the Trigger Item Registerer causes an error, and the item stays | The empty hand of older versions of the game is used | Read | REG-052 | P7 | **Fixed in P7** |
| LMMX-091 | A torch of another mod, registered with the Trigger Item Registerer, gives her the job of Torch Layer, but she never places it | `EntityMode_TorchLayer.executeBlock` accepts only the torch of the game | Read | | After 8.2.0 | Open. The wiki says so |
| LMMX-092 | On regular Forge, 31 models of three packs cannot be used: `IllegalArgumentException` | They were compiled for Java 17, and the game runs on Java 8 | Client | PackTest, tour of all looks | P10 | **Fixed in P10** |
| LMMX-093 | The heads of models like Chloe2 and Beverly7 lie on the ground beside them | `ModelBase.mh_sin` and `mh_cos` add 360 to an angle below zero, but the angle is in radians | Client, 41 looks | ModelBaseTest | 8.2.1 | **Fixed in 8.2.1** |
| LMMX-094 | `ClassNotFoundException: net.sistr.lmml.maidmodel.ModelLittleMaidBase`: three models of one pack cannot be used | The first name of the ReBirth loader was not known | Report with a picture | OldNamesTest | 8.2.1 | **Fixed in 8.2.1** |
| LMMX-095 | A maid with the model Stef disappears, or only her legs are left | `ModelMulti_Stef.setDefaultPause`, and its copies in packs, do not put the upper body back, which sneaking tilts. It adds up with every frame. Now `ModelMulti_Steve` does it before | Client | PACK-012 | 8.2.1 | **Fixed in 8.2.1** |
| LMMX-096 | `ClassNotFoundException: firis.lmmm.api.model.ModelLittleMaidBase`: newer packs for 1.12.2 have no models | The names of that loader lead to our classes, and `LmmmMaidModel` has what is new in its base class | Client, 71 packs | OldNamesTest, PACK-015 | 8.2.2 | **Fixed in 8.2.2** |
| LMMX-097 | Chloe2, Beverly7, Elsa5 and Maia fold over when they sneak and walk too wildly | `setRotationAngles` was called by the game and again by `render`, and these models add to their angles. `ModelBaseSolo` now passes on only the call that a model needs, see `movesInRender` | Client, nine poses | PACK-015 | 8.2.2 | **Fixed in 8.2.2** |
| LMMX-098 | The head of tall models is inside their body when they sneak | `ModelLittleMaidBase` set `bipedHead.rotationPointY` to 1 instead of adding 1 | Client, nine poses | PACK-015 | 8.2.2 | **Fixed in 8.2.2** |
| LMMX-099 | `ClassNotFoundException: ModelLittleMaid`: models made for Minecraft 1.2.5 cannot be used | `old-names-1.2.5.txt`, `Maid125Model` and `Maid125Part` stand in for the maid of that time | Client, 14 packs | OldNamesTest, PACK-016 | 8.2.2 | **Fixed in 8.2.2** |
| LMMX-100 | Wish: a maid cannot be transferred to another player | `ItemMaidContract`, state `IN_CONTRACT` and the number of the contract in `MaidRegistry`, message `SERVER_CONTRACT`, rule `MaidContracts` | Game, client | REG-060, REG-061, REG-062 | 8.3.0 | **Done in 8.3.0** |
| LMMX-101 | Wish: a maid welcomes her employer back | `WelcomeBack`, rule `WelcomeBack`, setting `WelcomeAfter`, sound `welcomeBack` | Unit, game, client | REG-063, REG-064 | 8.3.0 | **Done in 8.3.0** |
| LMMX-102 | Good morning and good night are mostly silent, and chatter swallows other lines | Every sound from 0x500 counted as chatter, and every sound blocked the next for half a second | Heard, log | REG-065 | 8.3.0 | **Fixed in 8.3.0** |
| LMMX-103 | Wish: maids speak without a voice pack | `SoundLoader.loadOwnVoice`, `Voices.OWN`, `tools/voice`, setting `BuiltInVoice` | Unit, client | REG-066 | 8.3.0 | **Done in 8.3.0** |
| LMMX-072 | A full maid who has only sugar and clocks searches chests for ever | Asks only whether she is full | Read | AI-011 | GUI-3 | **Fixed in GUI-3** |

## Not reproduced

Kept open, with what was tried. "Both" means Forge with Java 8 and Cleanroom 0.7.21 with Java 25, single-player, only EBLib added.

| ID | Report | Tried | Result |
|---|---|---|---|
| LMMX-015 | Crash when a tool breaks in her hand | Both, survival: iron sword, shears, axe, bow | All broke, no crash |
| LMMX-026 | Crash whenever a maid kills something | Both, survival: husk, spider, slime, enderman, one after another. Also a server with the owner away, and creative mode | No crash. With The Betweenlands the cause is known, Firis `b52e222` |
| LMMX-027 | Crash on picking up items | Same runs: plain and enchanted items, arrows, experience | No crash |
| LMMX-028 | Maximum health drops to one or two hearts | Not tried | - |
| LMMX-029 | Crash with Avatar Mod 2 and BetterPortals | Not tried | Tested only if someone reports it again |
| LMMX-054 | The game stops while leaving a single-player world. Seen four times by us, never reported | Caught once with a list of what every thread does. The server of the world had already ended by itself, because its player had left. The client was waiting, without a limit, for an answer from it | **Not our code.** The original game waits like this, read in its code. It depends on timing. The world is saved before. No fix here: changing how the game ends is not a maid mod's business |

## Notes for testers

- A maid copies creative mode from her owner. Her tools then never wear out, so tool tests need a survival owner.
- She stores items only when hired, free, not waiting and full.
