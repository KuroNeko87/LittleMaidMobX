# What changed, and why

Every change to the code of 8.0.1.66, in order. Each entry says what players or addon authors notice, the reason, and how it was tested. Details of a fault are in [ISSUE_REGISTER](ISSUE_REGISTER.md), tests in [TEST_MATRIX](TEST_MATRIX.md), larger decisions in [adr](adr).

**Rule for new entries:** no commit that changes the mod without an entry here. "Because it is better" is not a reason; the entry names the fault, the player report or the decision behind it.

## 8.3.0

| Change | Why | Tested |
|---|---|---|
| **New setting `MaidContracts`, on in Enhanced, off in Classic: transfer a maid to another player.** "Transfer Contract" in her inventory screen asks once more, and then she is a contract, an item. Whoever uses it on the ground is her employer. She is the same maid with her name, level, look, voice and settings, and follows her new employer | The maintainer wants to give maids away. Until now a maid could only change hands by starving her of sugar for a week, and then anybody with a cake could take her. His design: a button with a confirmation, an item with all her data, and an empty inventory (LMMX-100) | Game: REG-060 to REG-062. The button, the question and the item in the client |
| Her inventory must be empty, with armour and hands | So nobody gives away his things by mistake. It is checked again on the server | REG-061 |
| A contract counts once. The registry of maids knows its number, so a copy, for example from creative mode, makes no second maid | Two maids with the same identity would be the old fault of doubled maids again | REG-060 |
| The contract neither burns nor disappears on the ground. If it is lost all the same, an operator brings her back to her former employer with `/lmmx recover`, and the contract no longer counts. The Maid Manager shows her as "In a contract" | A maid must not be lost with an item | REG-062 |
| Contracts that exist can be used even where the setting is off | Otherwise a maid would be stuck in hers | REG-060 runs with the setting off when it is used |
| A maid who has not been paid for a week (on strike) or is waiting to be revived cannot be transferred. The days she has left are kept and not filled up | The contract must not be a way around sugar or death | REG-060 |
| The icon of the contract is by finalbossblues, from a pack that the maintainer bought. It is only in the released JARs. Who builds the mod from the source gets a drawing of ours. `THIRD_PARTY_ASSETS.md` says what may not be reused | The pack may not be passed on by itself, and a public repository would do that (D-8.3-03) | Built with and without it. Git was searched for it, by content and by picture |
| `LICENSE.md` in the JAR is the licence | It contained only the line `../../../LICENSE.md`, left over from a link that Windows had turned into a text | Unit: ReleaseContentTest |
| **New setting `WelcomeBack`, on in Enhanced, off in Classic.** If her employer was more than 32 blocks away for a day in the game, or out of the game for 20 minutes, she looks at him when she sees him again, shows hearts and says a line. Several maids speak one after another. Not on strike. `WelcomeAfter` sets the minutes | Idea of KuroNeko87: small things like おかえりなさいませ make the mod fun (BL-20, LMMX-101). The time outside of the game counts because a world for one player stops with him | Unit: REG-063. Game: REG-064. Heard in the client with a test pack |
| New line for voice packs, `se_welcomeBack`. Without it she shows only the hearts | Older packs cannot have it, and another line in its place would sound wrong | REG-065 |
| **Maids speak without a voice pack.** 157 recordings for all 43 moments, by [Amitaro's Voice Material Studio](https://amitaro.net/). Good morning, good night, rain, snow, heat, cooking, finding something: each has words of its own, and the welcome is おかえりなさいませ、ご主人様 | Without a pack they made the noises of ghasts and blazes, and good voice packs are hard to find today. Her lines are what many players remember: packs have used them for years. The choice was made from the packs of Firis and of UMU Little Maid, and filled up where one line had to do for everything (LMMX-103, D-8.3-06) | REG-066, and heard in the client |
| A voice pack comes before the voice in the mod. It can be chosen for a single maid, as "Amitaro (あみたろ)" | Nobody's favourite voice may change | REG-066 |
| New setting `BuiltInVoice` | Who liked the sounds of the game gets them back with one word | Client |
| **With a clock she always says good morning and good night.** Before, she said it only one time in five | The game took both for chatter, which is left to chance, `LivingVoiceRate` in the pack. Found while listening to the new line (LMMX-102) | REG-065 |
| Chatter does not keep her from saying something else in the next half second | It swallowed one of three greetings (LMMX-102) | Client: 9 of 9 heard |
| Texts speak of her employer, no longer of her owner. In the code and in saved worlds the word stays | Maids are neither slaves nor property. They work under a contract, and that is why they can go on strike | Every text read |

## 8.2.2

| Change | Why | Tested |
|---|---|---|
| Maids with the models Chloe2, Beverly7, Elsa5 and Maia move as their maker meant: they bend a little when they sneak instead of folding over, and walk with normal steps | Since Minecraft 1.8 the game itself asks a model to move before it draws it, and our drawing did it a second time. Models that *add* to their angles moved twice as far (LMMX-097). Every model is now asked exactly once. Glowing parts and armour follow the same rule | 469 models in nine poses, compared before and after |
| Packs made for the newer loader of Firis work: Amelia4, Betty2, Cheryl, Allen, Byron, Cecil, the creatures of GSF, the Pre_ characters, the maids with hats, and more | Its classes are called `firis.lmmm`, which we did not know, so about half of the newer packs for 1.12.2 had no models (LMMX-096). Its models expect to be moved *before* they are drawn, and are | Unit, and drawn in the client |
| Tall maids keep their head above their shoulders when they sneak | The head was set to a fixed height, which is inside the body of a tall model. Now it goes down by the same small step from where it was (LMMX-098) | The same comparison: about 20 models are better, none is worse |
| Models made for Minecraft 1.2.5 work: the Tachikoma, the maids for ordinary player skins (`skinload`), Black Rock Shooter, Cirno, Yukkuri and more | They are made from a maid of 2012 whose parts moved by other rules: a part could take the pose of another one and turn a second time after it. `Maid125Model` and `Maid125Part` follow these rules, written anew after reading how the original did it (LMMX-099). If a newer pack has a model of the same name, that one is still used, so nobody's maid changes. The old short names are kept in a list of their own, because later versions used them for other things | 25 models in nine poses and with armour. 286 packs at once: nothing else changed |
| The list of packs that were tried is longer by 190. Nothing changes in the mod | The maintainer collected them | See the list |

## 8.2.1

For Cleanroom and for regular Forge, with the same changes and the same number.

| Change | Why | Tested |
|---|---|---|
| Creative mode has a tab LittleMaidMobX with the spawn egg, the Trigger Item Registerer and the Maid's Totem. They are no longer under Miscellaneous and Combat. The search finds them as before | The maintainer looked for a tab himself and thought that the mod had not loaded, because most mods have one | Opened in the client |
| Heads of Chloe2, Beverly7 and other models that bend at the hip no longer lie on the ground | Sine and cosine of an angle below zero were wrong: 360 was added to an angle that is not in degrees (LMMX-093). The bend of a body is below zero. The game's own functions take every angle, so the correction is removed. Arms and skirts that move by these functions may look a little smoother | Unit. 41 looks were wrong in the client and are right now |
| Models made for the first version of the ReBirth loader work | It was called `lmml` then. Only the later name was known, so Elsa5, Chloe2 and Beverly7 of one pack could not be used (LMMX-094). Both names now lead to our own classes | Unit, and drawn in the client |
| Maids with the model Stef, or a model of a pack that is built on Steve, stand up straight again after they have sneaked | They were tilted a little more in every frame and never put back, until they had sunk into the ground (LMMX-095) | Client, drawn in eight poses with and without armour |
| The [wiki](https://github.com/KuroNeko87/LittleMaidMobX/wiki) describes every job, item, level, setting and command. README links to it. Nothing changes in the mod | The guide says what one needs at first, but not everything one may want to know | Every statement compared with the code of 8.2.0, all links checked |
| The banner of the CurseForge page is in `docs/images`. Nothing changes in the mod | The page needs an address for it | Opened |
| README says what is different from the other ports: first of all what only this version has, such as looks of creatures of other mods. Texts say that maids breed *farm animals*. Nothing changes in the mod | People ask which version to take. "Breeding" alone sounded as if one could breed the maids | Read |
| A [step by step guide](https://github.com/KuroNeko87/LittleMaidMobX/wiki/Making-Your-Own) for new maids, with an example pack and a layout picture in English in `docs/model-framework/example`. Nothing changes in the mod | The old instructions are gone with the old sites, and the layout picture was in Japanese only | The example was made by following the guide, with the released JAR and a Java compiler, and drawn in the client: both loaders, as zip and folder, with armour and glowing eyes (PACK-013) |
| A [second guide](https://github.com/KuroNeko87/LittleMaidMobX/wiki/Making-a-Tall-Maid) for tall maids with elbows and knees, with an example of our own, and a layout picture for the models Beverly7 and Chloe2. Nothing changes in the mod | The maintainer asked how to make maids like these. Most packs of the last years use them, and there was no layout picture | The example was drawn in the client on both loaders: standing, walking, sneaking, sitting, aiming, with a sword and in a minecart. The layout was read from the running models (PACK-014) |
| The file for Cleanroom is called `LittleMaidMobX-8.2.1-cleanroom-0.7.21.jar`. Nothing changes in the mod | The one for Forge had its loader in the name already. Both pages show both files as "Forge", so the name has to say it | Same content as before |

## P10: Regular Forge 1.12.2

Only in the branch `1.12.2-forge`. What she does is the same as in 8.2.0 for Cleanroom.

| Change | Why | Tested |
|---|---|---|
| The mod runs on Forge 14.23.5.2860 with Java 8 | Not everybody uses Cleanroom | 100 tests in the game and 18 after a restart on a real Forge server. Every screen opened in the client, 321 looks of 50 packs drawn |
| The build uses ForgeGradle 7. The file is called `LittleMaidMobX-8.2.1-forge-14.23.5.2860.jar` | The build for Cleanroom cannot make a mod for Forge. With the version of Forge in its name, nobody takes the wrong file | Two clean builds are equal |
| Records, `switch` with arrows and a few short functions are written in the old way | Java 8 does not know them | Unit tests. The JAR uses the same 1,009 names of the game as the one for Cleanroom |
| Three graphics functions have their names of LWJGL 2, and ASM is used in version 5 | Forge has older libraries | All looks drawn |
| Model packs made with a Java newer than 8 run as well | 31 models of three known packs were refused (LMMX-092). Most of these classes need nothing that Java 8 does not have: only the way of joining texts, and access to private parts of a class that belongs to them. Both are translated while the pack is loaded. The pack itself is not changed | Unit, and drawn in the client |

Worlds were moved from Forge to Cleanroom and back: all 18 tests after a restart pass on the other side. A player with Forge and one with Cleanroom played on one server of Cleanroom.

## 8.2.0

| Change | Why | Tested |
|---|---|---|
| Version 8.2.0 instead of 8.2.0-dev. Nothing else changes in the game | Release | All game tests |

## P7: Guide

| Change | Why | Tested |
|---|---|---|
| A [guide](guide/README.md) for players with pictures. In the repository and not in the wiki of GitHub, so that it changes together with the mod and is checked like everything else | Until now, one had to know the mod from the old days | Every statement compared with the code; pictures from the game with the built-in looks |
| The Trigger Item Registerer is used up properly | Found while writing the guide (LMMX-090) | Game |

## P6: Audit and speed

| Change | Why | Tested |
|---|---|---|
| **A book with nonsense in it cannot stop the server** | Found with SpotBugs, a program that searches for faults: a negative number for her arm was accepted (LMMX-088) | Game |
| Her stand-in gets the skills that MineFantasy Reforged gives to players. Done by name, for this mod only | Otherwise an error for every blow (LMMX-089). Telling all mods that a player has joined would do much more than wanted | 40 tests beside it, no message left |
| The game tests have a mode for a long time and many maids | The target "two hours in the pack without an error" needed a way to measure it | Two hours, see [PERFORMANCE](PERFORMANCE.md) |

Of 502 places that SpotBugs named, 54 could have been real faults and were read. One was. The others are matters of style or old code that is right.

## P5: Together with other mods

Tested with 75 mods of the pack Primitive Start, see [INTEROPERABILITY_MATRIX](INTEROPERABILITY_MATRIX.md).

| Change | Why | Tested |
|---|---|---|
| **Her stand-in player has the values that other mods give to players.** They are not saved with her | With Epic Fight, the first blow against a maid stopped the server (LMMX-082) | 126 monsters of 10 mods; game |
| While a blow is being worked out, nothing that comes from it can hurt her again | Shadow Steel armour killed its wearer (LMMX-083) | 619 pieces of armour |
| **She harvests what has its full age** | Before, she asked a question that other mods answer differently (LMMX-084) | Crops of three kinds of mods and wheat |
| **She never uses chests of Lootr** | Things would be lost there (LMMX-085) | Game |
| **New setting `OtherChests`, on in Enhanced:** a full maid also uses Iron Chests and Storage Drawers, or what you name in `ChestBlocks`. A drawer only gets what it already holds | She knew only ordinary chests. Only named blocks, because many machines look like a chest to her | Game: everything arrives once |
| A hoe always makes a farmer and a torch always lights the dark, also if they burn. With `BreedAnimals` on, wheat makes a breeder also where it is food | A wooden hoe made a cook (LMMX-086) | Game |
| She waits for a slow weapon, at most two seconds, and hits before she swings her arm, as players do | The axes of Ice and Fire's trolls did nothing (LMMX-087). Nothing changes for weapons of the game itself | 1,158 weapons |
| A maid who is recovered after another mod took her has at least half a heart | Carry On takes the health away first; she would have died on arrival | Read |
| The game tests can also run as a mod in a server with other mods | That is how all of this was found | Itself |

## P4: Tests in the running game

| Change | Why | Tested |
|---|---|---|
| **`gradlew gameTest` starts a server, runs 90 tests in it, starts it again and compares what was saved.** About half a minute. Needs `-Peula=true`. In `src/gametest`, not part of the mod | The tests existed only in the maintainer's workspace. Nobody else could run them, and a later change could break an old repair unnoticed | Itself: 30 tests failed at first, five of them because of real faults, below |
| The same with 46 maids saved by 8.0.1.66 and by Firis's Patch | Old worlds are the reason for this version | Every field |
| **A maid whose time for revival is over leaves her things**, and the registry knows that she died | She vanished with everything she had (LMMX-077) | Game |
| **Her things are left also with the game rule doMobLoot off.** Sugar and dye, her real loot, are not | They are her owner's, like those in the chest of a horse (LMMX-078) | Game |
| What a command or another mod puts into her empty hand stays there, or goes into her inventory | It vanished (LMMX-079) | Game |
| The reward of a level is given once | Rounding gave some twice (LMMX-080) | Game, every level up to 300 |
| The event for a new level names that level. Her contract counts from the moment she is hired, not from her next tick | Addons got wrong answers (LMMX-081) | Game |
| Two old helper methods for her tasks return a list instead of an error | Nothing in the mod uses them, addons may | Read |

## GUI-5: Addon API

| Change | Why | Tested |
|---|---|---|
| **A small, stable package for other mods:** jobs, default targets, buttons, actions, a player's maids, two new events. See [ADDON_API](ADDON_API.md) | Until now an addon had to use the inside of the mod, with job numbers that could collide, and broke with every change | Game and unit |
| **An example addon**, `example-addon`: a gardener who uses bone meal, and a button. Built with every build | An API that nobody uses breaks without being noticed | Game: 49 plants fertilized; button; addon removed, job kept, addon back |
| Actions of addons are checked on the server like our own: owner, distance, alive | A button is only a picture; anyone can send the message | Game: the maid of another player and an unknown action are refused |
| An addon that fails is logged and left out | It must not stop a server | Read |
| `EntityLittleMaid.mayWork()` | One question instead of four for every task | Game |

## ModchuLib

| Change | Why | Tested |
|---|---|---|
| **If ModchuLib is installed, maids can have its models.** All 98 looks of MultiModelSet work, with swords, armour, waiting and riding. Optional: without ModchuLib nothing changes | BL-09, packs supplied by KuroNeko87. ModchuLib has its own bridge for LittleMaidReengaged, but looks for a mod with that display name | Game: 319 looks from 48 packs and ModchuLib v21d together, none fails. Seen: about 40 models, 7 of them with sword, armour, waiting and in minecarts |
| How: a look whose model is in no pack gets it from ModchuLib, through that bridge. Nothing of ModchuLib is in this mod | Its terms do not allow copies of it, and none are needed | Same |
| Looks are read a second time a few moments after the menu appears, only with ModchuLib | Until then it is still starting | Game |
| Converted packs that bring parts of ModchuLib use their own parts | They do not fit the real one | Game: the converted MultiModelSet beside the real one |

**Good to know:** ModchuLib writes very much into the log. `debugMessage=false` in `config/Modchu_ModchuLib.cfg` turns that off. Do not put old packs for other versions of ModchuLib into `mods`: the game then mixes both versions and stops. `LittleMaidPacks` is safe.

## MF-4 and MF-5: Difficult packs, and speed

| Change | Why | Tested |
|---|---|---|
| **Models made for Minecraft 1.5.1 and 1.6.4 work as they are.** Elsa5, Maia and ymntSet (Angel, ChibiNeko, DogAngel, Tenshi, Utsuho, Yomu, DressYukari) show their own models. 231 looks of 39 packs are drawn, none fails; 219 before | They call the game by the short names of their time, such as `ls.b` for the cosine. Other classes have these names today (LMMX-023) | Game: every look of every pack. These packs also looked at: standing, waiting, armour |
| How: each old call leads to a small function of our own that does the same today. The list is a text file, `packs/old-names.txt`. No pack is changed and nothing of the old game is included | A new old pack needs new lines, not new code | Unit: every entry leads to something that exists, and a model of that time gives the right numbers |
| Old meanings are kept: no item is "null", the vector between two points goes the old way round, and a maid with the Elsa5 model named Dinnerbone stands on her head | Otherwise hats disappear and light comes from the wrong side | Game |
| One line in the log says how long the packs took | To see it on other computers | Game |

**Models for ModchuLib** need ModchuLib itself, see above. The version of MultiModelSet converted for LittleMaidReBirth works without it.

**Not built: on-demand creation of models, and a kept index of packs.** Both were planned for speed, and the measurements say they are not needed: 38 packs are read in 0.05 to 0.09 seconds, and all their models made in 0.7 to 0.8. See [BENCHMARKS](model-framework/BENCHMARKS.md).

## P3A: Old worlds

Two worlds were made with the old mods themselves, 23 maids each with jobs, looks, armour, effects, enchanted and named items, and opened here. First with time standing still, so that every field can be compared, then living, saved and opened again, in Classic and in Enhanced.

| Change | Why | Tested |
|---|---|---|
| **The items of Firis's Patch stay, and maids in them come out again.** Maid Souvenir and Maid Carry hold a maid: use them on the ground. Maid Sugar turns an animal that was a maid back into her, and her into the animal. Spawn egg and contract work. The baton and the sugar box are only kept. None of them can be crafted | The game deletes items it does not know, and the maids in them with them (LMMX-074) | Game: chest with eight items; maids from souvenir, carry, egg, contract and sheep |
| A dropped item with a maid in it does not burn and does not disappear. Those from Firis's Patch stay, too | Same. Firis protects them with a kind of entity that does not exist here (LMMX-075) | Game: kept |
| Villagers who sold maid contracts become librarians and keep what they sell | The game deleted them because of their unknown profession (LMMX-075) | Game: kept |
| **She keeps her job when her world is loaded**, whatever she holds. Another thing in her hand still gives her another job | After loading, everything in her hand counted as new: a cook from Firis's Patch who held a sword became a fencer (LMMX-076) | Game: 20 of 23 changed before, none now |
| `EntityLittleMaid.hire(player)`: the contract of the cake, moved into its own function | The contract item needs it, too | Game |

**Not taken over:** `MODETRIGGER` and `WaitMotion` of Firis's Patch. The first is a copy of its settings in each maid, the second the pose of the moment.

**Going back:** 8.0.1.66 reads these worlds, all 23 maids. **Firis's Patch does not:** it deletes every maid whose job it does not know, 7 of 28 in the test. Its items are its own code; ours only share names and saved data, and use pictures of this mod and of the game.

**Looks of creatures, the rest of the trial:** she sits while she rides, her lead is drawn, and the Maid Manager shows the creature. Tested in the game with Grimoire of Gaia, witch and zombie, in boats and minecarts.

## P3B: Extras for Enhanced

All of them were approved in D-ADD-01. Each has its own switch and does nothing in Classic.

| Change | Why | Tested |
|---|---|---|
| **The maid's totem** saves her life once, from anywhere in her inventory: a golden apple, 4 gold ingots and 4 diamonds. Not against the void | Losing a maid of many levels to one accident hurts. Modelled on the Totem of Undying, own picture | Game: two maids on fire, one with a totem. Crafted in Enhanced, not in Classic |
| **Blocking with a shield** in her other hand: blows and arrows from the front, one in two seconds. The shield wears out as a player's does | A shield did nothing for her. Without the pause nothing could hurt her from the front | Game: arrows from the front and from behind |
| **Refilling your hotbar:** a maid who follows you fills stacks that are less than half full, one each second, from her unprotected slots. Never sugar | Less clicking while building. She needs her sugar | Game: 10 cobblestone became 64, 40 dirt stayed 40 |
| **Sorting into chests:** a full maid first looks for chests that already hold the same things. If there are none, any chest will do | She filled the nearest chest with everything | Game: diamonds went past a chest with dirt to the one with diamonds |
| **New job: breeder**, with wheat or seeds in her hand. She feeds pairs of animals with any food she has for them, up to `BreedLimit` of a kind (10). Never animals of other players | Ranches. Without a limit it would slow down the server | Game: 4 cows became 6. 11 cows stayed 11 |
| **Guarding a place:** "Guard" on the movement button. She stays where she is, fights within 12 blocks and goes back | A free maid wandered up to 20 blocks away | Game: pulled away by an enemy, back at her post |

**Walking a route** needs nothing new: a maid with a sword who is set to Tracer already walks along redstone.

**For addon authors:** new job `Breeder` (0x0025), `MOVE_GUARD`, `EntityLittleMaid.isGuarding()`.

## Trial: looking like a creature

| Change | Why | Tested |
|---|---|---|
| **A maid may look like a creature of the game or of another mod**, for example Grimoire of Gaia. Enhanced, or the setting `CreatureLooks`. "Creatures" beside the looks and armour | Idea of KuroNeko87, BL-19. She stays a maid, with her job, her things and her voice | Game: nine creatures of Grimoire of Gaia, sheep, ender dragon. Walking, fighting, with a sword |
| The other mod draws her itself, in her pose and with what she holds. Nothing of it is in this mod | No picture or model is copied, and every mod works without support for it | Same |
| Her own look is kept beside it. If the mod is gone, she has her own look, and the other one again when the mod is back | Same rule as for packs | Game: world opened without Grimoire of Gaia |
| A creature that cannot be drawn costs this look, not the game | The code of other mods does not expect a maid | Read |
| Very large creatures are drawn smaller, at most 2.2 blocks high | A maid as large as a ghast would hide everything | Game: ender dragon |
| Pictures in the list of creatures have their real colours | They had the colour of the text beside them | Game |

**Not in the trial:** riding, leads and the Maid Manager, done in P3A. Armour and weapons are only seen on creatures that can show them.

## P3: Classic and Enhanced

| Change | Why | Tested |
|---|---|---|
| **A choice between Classic and Enhanced.** Classic is the default and plays as before | D-P0-07, ADR-0015 | Unit, and game |
| **Every difference has its own switch**, in "Config" in the list of mods. It counts at once. All of them are in [SETTINGS](SETTINGS.md) | Nobody has to take the whole package | Game, English and Japanese |
| A server's rules count for its players, who can look at them | Otherwise a screen would offer what the server refuses | Game: two players, changed while they play |
| `/lmmx rules`, `preset` and `rule` for operators | A dedicated server has no screen | Game: also with wrong words |
| Enhanced: new colours and Tracer are free | D-P0-13, D-GUI-02 | Game |
| Enhanced: the first nine slots of a new maid are protected | D-GUI-03 | Game: hired with a cake |
| Enhanced: a boost costs as much sugar as it says | D-AI-04. It was meant like this, but 8.0.1.66 took the smaller instead of the larger number | Game: nine meals, 9 pieces in Classic, 27 in Enhanced with a boost of 3 |
| Enhanced: maids protect themselves, then you, then each other | D-AI-01. In Classic she fights whoever is next to you, even if another one is hitting her | Game: four husks, both presets |
| Enhanced: "wait" and "go on" for maids who are far away | D-GUI-04 | Game: after a restart, obeyed when loaded. Another player's order ignored. No chunk loaded |
| **Calling maids belongs to Enhanced now.** In Classic the buttons are gone until you switch `CallMaids` on | D-ADD-01 | Game |
| "Config" opens these settings. The list of packs is the button beside the preset | One place for both | Game |

**If you used an earlier 8.2.0-dev:** your file says `CallMaids=true` and `TeleportToOwner=true`. That counts as "on". Set them to "Preset" if they shall follow it.

**For addon authors:** `Rule.X.isOn()` on the server, `isOnHere()` for screens. `LittleMaidReengaged.cfg_teleport` and `cfg_callMaids` are gone.

## After GUI-4

| Change | Why | Tested |
|---|---|---|
| The mod makes the folder `LittleMaidPacks`, with an empty file "Put skins, models and voice packs here.txt" | Asked for by KuroNeko87: nobody can guess the folder's name. Made only if it is missing, so the file stays away if you delete it | Unit, and game: server and client |
| **Packs converted for LittleMaidReBirth work.** Their models ask for the names of that mod, which now lead to our own classes. Written anew, no code taken from it | Found in the log of the first manual session: 35 models missing, and four more failed when shown. MultiModelSet had 3 looks, now 90, and Maia, Yomu, DressYukari and the sample model are back. ymntSet had 5, now 8 (LMMX-073) | Game: 16 packs of KuroNeko87, each of their looks drawn without an error |
| The log no longer has a line for each model that waits for permission. One line for the pack says it | About 190 lines at the first start with his collection | Game |
| **Cooks earn the experience of the furnace.** She picks it up herself, like any other experience | D-AI-03. Intended since the beginning, but she asked after the stack was empty, and asked the item instead of the recipe, which always says "none" (LMMX-045). The amount is that of the game | Game: five gold ingots, 0.5 more experience for her than before |
| **Maids cannot hurt maids and tamed animals of other players**, with any weapon and whatever is set for them. On a server that lets players fight (`pvp=true`) nothing changes | D-AI-05 | Game: sword and bow, with and without PvP. Monsters and the owner's own animals are as before |

**For players:** some packs for ReBirth need models that are inside that mod: Chloe2, Elsa5 and Beverly7. The old pack "voms-Beverly" has all three.

**Good to know:** without PvP she does not fight back either if another player's wolf attacks her.

## GUI-4: Maid Manager

| Change | Why | Tested |
|---|---|---|
| **New screen: a list of all your maids**, with picture, name, job, health, dimension, place and distance. It can be searched. The book on the right of her screen opens it, or a key | Players could not tell a lost maid from one far away. Follows the reference. The list behind it has existed since P2A-1 (ADR-0010) | Game: near, far away, in the Nether, dead. English and Japanese, small and normal window |
| The list says what is known, not what one hopes: "far away" with the time she was last seen, "missing", "taken away", "dead". Dead maids are hidden until you ask for them | A list that calls everybody alive does not help anyone who looks for a maid | Game, also after leaving and coming back |
| **Three buttons for each maid:** open her inventory (within 8 blocks, as by hand), wait or go on, and call her | Design. A button that cannot work now is grey and says why | Game: each of them, and each reason |
| **Call all** brings every maid in this dimension who waits or follows you. With Shift also the free ones, who follow you afterwards | D-ADD-01. A free maid has a home and work, so she is only fetched if you mean it | Game: a free farmer stays at home, and comes with Shift |
| A called maid appears beside you on safe ground, by the rules of P2A-4. She does not come on strike, on a lead or while riding, and not if there is no safe place. The chat says how many came | Calling her must never hurt or lose her | Game: lava, owner in the air, strike, lead |
| Calling can be switched off: `CallMaids` | Some packs want the way home to matter. On until the presets come in P3, then decided for Classic | Read |
| **The list never loads a chunk or a dimension.** That is why a maid who is far away cannot be called yet | Opening a list must not wake up half the world (ADR-0010, D-GUI-04) | Game: counted, 0 chunks and 0 dimensions, also after a restart |
| A server sends a player only his own maids, in small parts, and checks every command again | NET-007, and messages have a size limit | Unit, and game: a stranger, another owner's maid, unknown and broken commands |
| The list asks for news every two seconds while it is open | Maids move. 300 maids cost about 1.2 ms for each request | Game |
| The key has no default | M is used by map mods (D-GUI-05) | Game |

**For addon authors:** new are `MaidManager`, `MaidList` and `MaidDoll`, which draws a maid in a list. `EntityAILMTeleport.bringTo` moves her to her owner by the same safe rules.

## GUI-3: Movement, temper, whom she fights, protected slots

| Change | Why | Tested |
|---|---|---|
| **The movement button knows Tracer.** Escort, freedom, tracer, and back. Her job stays the same | Tracer could only be reached by giving a free maid redstone. **It costs one redstone dust, as before** (D-GUI-02). Without redstone the button leaves it out and says why | Game: all three, with and without redstone |
| **Calm or aggressive**, a new button for each maid. Calm is as before. Aggressive, she also attacks creatures that would otherwise have to attack first, such as animals and villagers. Never pets, hired maids, or what you forbade | Before, only the Bloodsucker and Blazing Star jobs did that, and they spare nobody | Game: with cow, villager, monster and somebody's wolf |
| **New screen: whom your maids may fight.** Every creature of the game and of all mods, with picture, search, "show only changed" and "all as default". Three buttons for each: attacks first, only fights back or never; not hand to hand or not with a bow; stays away from it | The old list needed double clicks, had no search and only the first of these. Follows the reference, but what is forbidden has a small sign on it, because a plain sword was easily read as "with a sword" | Game: every setting against real creatures. 58 entries, English and Japanese |
| Target settings are saved with the world (ADR-0012). Old files are read the first time a player enters a world | They lay beside the worlds and were shared by all of them. The file is still written, so a new world starts with the latest choices, and 8.0.1.66 can read it | Game: old file with errors in it, restart |
| **Wild wolves and ocelots follow the setting "Wolf" and "Ocelot".** So far they counted as somebody else's pet | A wild animal has no owner, and that was taken for another player (LMMX-071) | Game |
| **Protected slots.** The chest button, then a click on her slots, or drawing over several. She never puts what is in them into a chest, and puts nothing new into an empty one. She still uses it: food, sugar, arrows, tools | New. None is protected at first, as before (D-GUI-03) | Unit, and game: 3 of 18 protected, all protected, picking up |
| With nothing to store, a full maid no longer walks from chest to chest | She looked for a chest even if she only had sugar and clocks (LMMX-072) | Game: everything protected |
| A server accepts the new messages from her owner only, and ignores what is broken or unknown | NET-007 | Game: a stranger, broken lists, wrong numbers |

**For addon authors:** `GuiIFF` and `GuiSlotMobSelect` are gone, use `GuiTargets`. `IFF.getIFF` works as before. `IFF.UserIFF` and `setIFFValue` are replaced by `TargetSettings`, and `IFF.getRule` also tells what is forbidden. New: `EntityModeBase.isRanged`, `EntityLittleMaid.isAggressive`, `changeMovement`, `InventoryLittleMaid.isProtected`. `getFirstEmptyStack` leaves out protected slots.

## GUI-2: Choosing her look, armour and voice

| Change | Why | Tested |
|---|---|---|
| **New screen for looks**, with a search box. Every row shows a look in its sixteen colours, and the chosen one is shown large beside the list. The words may stand in any order and may be part of the pack's name | The old list had no search, and 226 looks in the test collection were too many to scroll through. Follows the reference screenshots | Game: 226 looks, the smallest window the game allows, and larger, in English and Japanese. Interface sizes 3 and 4 need a larger screen than the test computer has |
| Colours without a dye are darker, and the text at the mouse says what a colour costs | The old list marked them with coloured stripes that nobody explained. **The price is the same as before: one dye** | Game: one dye taken, no dye no colour |
| **Armour can have another look for each piece.** "All pieces" works as before. The list shows the armour on her, not as loose plates | Asked for by the design (GUI-2). Firis's Patch has it too, so its worlds lose nothing. Old packs need no change | Game: three different looks at once, saved, loaded, seen by another player |
| **Her voice can be chosen:** as her look, one from a pack, sounds of the game, or silent. The note beside a voice plays it | ADR-0007. Until now the voice was tied to the look. **The default is as before** | Game: a pack's voice chosen, heard by the game, saved, loaded, known to other players |
| A missing voice pack changes nothing that is saved. She speaks as her look does until it is back | Same rule as for looks | Game |
| Two voice packs may use the same names for their sounds | Each pack is also read for itself. Before, the sounds were mixed | Unit |
| Pictures are loaded a few at a time, and at most 1,024 stay in memory | Scrolling through thousands of looks would fill the graphics card | Game: 3,007 looks with sixteen colours, 13 ms per frame while scrolling, without a graphics card |
| Nothing changes before "Done". Escape and "Cancel" leave her as she was. Enter or a double click is "Done" | The same in all lists | Game |
| A dedicated server checks the new messages like the others: only her owner, no oversized names | NET-007 | Game: a stranger's messages refused |

**For players:** the button for her voice is the note block on her screen. A maid without armour shows armour looks only in the list.

**For addon authors:** `GuiTextureSelect` and `GuiTextureSlot` are gone, use `GuiLookBrowser`. New: `EntityLittleMaid.getModelNameArmor(piece)`, `setTextureNameArmor(piece, name)`, `getVoice()`, `setVoice(id)`, `ModelConfigCompound.pieceBox`. `GuiBrowser` can be used for lists of your own.

## P2A-4: Jobs, doors, rails, teleport

| Change | Why | Tested |
|---|---|---|
| **She comes to you if she cannot walk to you.** At 12 blocks, if she gets no nearer for two seconds, or at 24 blocks. She appears two or three blocks beside you, on solid ground, never in lava, water or a wall. Not while she waits, works, fights, rides, is on a lead or is free, and not while you are in the air. Can be switched off with `TeleportToOwner` | 8.0.1.66 had no teleport: 40 blocks away meant lost (LMMX-024) | Game: eight cases, before and after |
| **Maids walk over rails and through doors**, also open iron doors | The game keeps creatures off rails, and its path search did not know that she can open doors. It also takes the upper half of an open door for a closed one (LMMX-025) | Game: stuck in all five cases before, none now |
| She leaves a village house at night | The rule for villagers, who stay inside after dark, was applied to her too (LMMX-025) | Game |
| **A free maid keeps her home** when the world is saved, and walks back if something takes her away. Behind a portal, the place of arrival is her new home | Her position was saved as her home, so it moved with every save (LMMX-044). A home in another dimension cannot be reached | Game: moved 52 blocks away, server stopped on her way, went on after the restart. Nether and back |
| **No more server crash when the item in her hand changes while she is busy** at a chest, furnace or stand | Her job was taken away before its work was ended (LMMX-063) | Game: crash before, none now |
| **No more server crash when a maid with shears is near lit TNT.** She now walks to it and cuts it | TNT was handed to the code for living enemies (LMMX-064) | Game: crash before, now cut in time |
| A brewer, cook or farmer who finds nothing to do goes on with her life | She "worked" at a block that does not exist, froze for good and wrote about 26,000 lines a minute into the log (LMMX-065) | Game |
| An error while she acts is logged at most once a minute per maid | Same. The disk could fill up | Game, read |
| **A brewer finishes her potions with a single blaze powder** and takes them out. She no longer touches bottles while they brew | Her last powder is in the stand, where it is enough for twenty potions, but she took its absence for the end of the job. Taking the bottles out and putting them back started the same potion again and wasted the fuel (LMMX-066) | Game: water to night vision, with one powder and with three |
| A full farmer stores her whole harvest, and keeps hoe and seeds | The first empty slot sent her back to the field (LMMX-067) | Game: 17 stacks |
| A shearer gives up a sheep she cannot reach after ten seconds and looks for others for half a minute | One sheep behind a fence kept her standing there for ever (LMMX-068) | Game |
| **Friends of an animal or zombie pigman she hits now fight back** | They turned on the stand-in player with which she strikes, and nobody can hit that. She could beat a whole pack of wolves unharmed (LMMX-069). Cause found by firis, own code. **Wolves and zombie pigmen are more dangerous for her than before** | Game: before, four wolves did nothing. Now they bite |
| **Farmers cost far less time.** She asks the cheap questions first and remembers dry ground for two seconds | For each block in sight she looked for water at 162 others (LMMX-070). New water is noticed up to two seconds later. What she chooses is unchanged | Game: 60 idle farmers, cooks and brewers took 27 ms per tick, now 5 |
| Cooks and brewers see what is in her hands | Only her bag was searched | Game |
| Two lines per tick about her enemy are gone from the log | Left over from looking for an error | Game |

**Found and not changed, because it would change the balance:** the cook's missing experience (D-AI-03) and sugar with a boost (D-AI-04).

**For addon authors:** `EntityModeBase.overlooksBlock` of block jobs returns `false` when nothing was found. New tasks: `EntityAILMTeleport`, `EntityAILMDefuse`.

## P2A-3: Model, texture and voice packs load

| Change | Why | Tested |
|---|---|---|
| **Pictures of old packs are shown**, whatever their capitals, also from the old folder `mob/littleMaid` | Since 1.11 the game asks for small letters only, and 3,245 of 3,252 pictures in the test collection have capitals. Players saw purple maids or nothing (LMMX-030) | 38 packs: 219 looks drawn. Before, 71 of them purple and the rest missing. Firis's Patch draws 161 |
| **Models of old packs work.** Class names from 1.5 to 1.7 are replaced by today's while a pack is loaded | The converter was in the code of 8.0.1.66 but never in use (LMMX-023) | Every model of the collection |
| **A pack with models asks for permission once.** Until then its pictures are used, its models not. A changed file asks again. The list is also behind "Config" in the list of mods | D-P0-09. A model is a program and can do whatever the game can. 8.0.1.66 ran everything it found | Unit, and in the game: no model is there before the answer, all are there after "Allow all". The button in the list of mods: read |
| Only classes of packs are changed. The old converter looked at every class of the game, and is removed | Slow, and it could damage other mods | Read, unit |
| Each pack has its own class loader. It asks the game first, then its own file, then other allowed packs | Two packs may contain different classes with the same name. Packs that need another pack find it by themselves | KMExtend with KemonoMdl, and two versions of KemonoMdl at once |
| Classes that lie in a pack never count as part of the game | Cleanroom puts every archive in `mods` on the game's own class path. Models could have run from there without permission | Game: this was seen in the first test and is why the check exists |
| A pack is recognised by its place on the disk, not by the text of its address | Class loaders write addresses in different ways. With spaces, foreign letters or, on Windows, other capitals a pack could have been missed. Found while repairing the build on Windows, not seen in a game | Unit, and all 38 packs again |
| Our own pack tests close their files | Windows cannot delete open files, so 8 of 52 tests failed there and stopped the build. The tests now check this on Linux too | Same 8 failed on Linux with the new check, now all pass |
| **A model that fails costs one look, not the game.** Another pack's model of the same name is tried, then the default look is shown. The error is in the log once and in the list of packs | One faulty model closed the game (LMMX-031), also in Firis's Patch | Five looks that need old game classes, and a model whose twin works |
| **A missing pack changes nothing about her.** She has the default look, the name stays saved, her screen says "(not found)" | 8.0.1.66 gave her a random look, another one each time (LMMX-058) | Pack removed, world opened and closed, pack returned: same look. Also on a server |
| A maid without a picture for her colour is shown in the default look | A wild maid could become invisible (LMMX-058) | Read |
| **Voices from packs can be heard by the game.** Names are compared without capitals | The files were found but could not be opened, so MORU was silent (LMMX-059) | Game: 210 files, sound list and file content checked. Not heard, the test computer has no sound card |
| Voices and pictures survive F3+T, another language and another resource pack | They were registered once and forgotten at the next reload (LMMX-060) | Old: gone. New: still there |
| `LivingVoiceRate` of a voice pack is used | It was stored under a name with capitals and looked up without, so the general `voiceRate` was used instead (LMMX-061). **She may talk more often than before**, if her pack says so | Read |
| A line with an unknown sound in a voice pack is skipped and named | It stopped the game at the start (LMMX-062) | Game: unknown sound, wrong number, too many parts |
| Files that are no voices are ignored | A read-me in the folder stopped the MORU pack in Firis's Patch | MORU |
| Damaged, huge and dishonest archives are refused with a reason. Nothing is ever unpacked to the disk | A pack comes from strangers. Limits are in model-framework/SECURITY.md | Unit, and three bad archives in the game and on a server |
| Archives with Japanese file names can be read on every computer | Such names were only readable on Japanese Windows | Unit |
| Packs may also lie in `LittleMaidPacks`, `LittleMaidResource` (Firis's Patch) or `LMMLResources` (ReBirth) | Players with a collection need not move it. Outside of `mods` Forge does not look at them and logs no errors | Read |
| The mod no longer writes `mods/LittleMaidReengaged/sounds.json` | The list of sounds is made in memory. The old file can be deleted | Game |
| A dedicated server knows only the names of looks. It never runs models | Models are for drawing. Names must be known, or wild maids could not have them | Server with 38 packs |

**For players:** maids with a pack model have the default size on a dedicated server, because the size is in the model. In single-player they have their own.

**For addon authors:** jobs (`EntityMode_...`) in other mods load as before. In a loose archive that is no mod they now need permission, on a server in `config/littlemaidmobx/pack-trust.json`. Gone are `FileList.COMMON_CLASS_LOADER`, `getModFile` and the development folders, `LoaderHelper`, the `coremod` package, `OldZipTexturesWrapper`, `SoundResourcePack` and `SoundRegistry.getSoundStream`. New: `net.blacklab.lmr.pack.PackLibrary`.

## GUI-1: New main screen

| Change | Why | Tested |
|---|---|---|
| Only her owner can put a lead on a hired maid. Wild maids can be led by anyone | D-MP-01. A stranger could walk away with her (LMMX-057) | Owner, stranger, wild maid on a server. The same check on the old string trick: read, not run |
| Her inventory is arranged like the 17 reference screenshots: buttons on the left, health at the top right, one line that says what she does | D-P1-03. The old screen showed health, armour and job in turns, so one had to wait for the right one | Client screenshots in English and Japanese |
| Level, experience boost, armour layers, model arrows and potion effects stay | The reference has none of them, but players of the original use them | Client |
| Buttons for the friend/foe list, the model and her movement | They were a book in the hand, an invisible button on her picture and a small symbol. The items still work | Each button clicked |
| Items show their names and enchantments under the mouse | They never did (LMMX-055, player reports) | Client |
| The model arrows look like arrows | Their drawing was never called since 1.12, so grey boxes appeared (LMMX-056) | Client |
| Shift and click puts armour on her if the place is free. Taken-off armour goes to the player first | Everything went into her bag, and she had to be dressed by hand | Helmet, second chestplate, chestplate taken off |
| Large models are made smaller and stay in their field. A model that cannot be drawn is left out and reported | Pack models covered the screen, and one faulty model closed the game (part of LMMX-031) | Read. With packs in P2A-3 |
| The grey panel is always used. Setting `ModelPackInventory` brings back the pictures of model packs | The reference is grey. Panels of old packs, also the pink one of the built-in "alternative" model, have no place for her hands: the slots worked but could not be seen. With the setting on, they are drawn | Client, both ways |
| Closing the friend/foe list leads back to her inventory | Less clicking | Client |
| No error when she swings her arm before her first tick on the player's side | Our own fault from P2A-1: her stand-in does not exist yet at that moment | Client |

**For addon authors:** gone are `GuiButtonFreedomToggle`, `GuiButtonSwimToggle` and the public buttons of `GuiMaidInventory`. An API for own buttons comes in GUI-5.

## P2A-2: Multiplayer is safe

| Change | Why | Tested |
|---|---|---|
| **The server checks who sends a message.** Look, armour, colour, freedom and boost can only be changed by her owner, in the same world, within eight blocks. The rule is in one place, `EntityLittleMaid.mayBeChangedBy`, and the inventory uses it too | Any player could change any maid from anywhere (LMMX-018). One rule in one place cannot be forgotten for a new button. Eight blocks is what the game allows for a chest | Two real players on a server: every action from the stranger and from 50 blocks away is refused |
| **Messages from players arrive on a server.** They are read byte by byte instead of asking for the buffer's own memory | On a server that memory does not exist, so every button on her screens did nothing (LMMX-047). Single-player hides this, because nothing is sent over a network there | Unit, and the owner's real clicks on a server |
| Messages are handled by the game's own thread | They were handled by the network's thread while the game worked with the same maid. That can damage data at random moments (LMMX-010) | Game thread paused for six seconds: she changes only afterwards |
| Damaged, unknown and very long messages are ignored | A damaged message threw its sender out of the server (LMMX-053) | Unit, and eleven damaged messages on a server |
| One dye for one change of colour. Without the dye nothing changes | A dye was taken from every matching stack, and colouring also worked without any (LMMX-019). Which presets use up dyes is D-P0-13 | Server: 1 of 15 dyes used, colour refused without one |
| Her owner is recognised by his ID, not by "the first player" | Guests in a local network game were ignored, because every maid belonged to the host there (LMMX-020). In a world for one player she still obeys that player, as before, because an ID can change with the account | Local network game: the guest hires, pays and opens her screen, the host cannot |
| After another player has taken over a maid on strike, she obeys only him | She kept the former owner in memory, and one click gave her back to him (LMMX-051). Taking her over with a cake is the original's rule and stays | Two players on a server |
| Everyone sees her new model and armour at once, also players who come later. The server tells them when she comes into view; their games no longer ask | Others saw the old look until they joined again (LMMX-052) | Two players: change, leave the area, come back |
| A model that has not her colour is replaced only in the picture, not in her data | The player's game forgot the chosen model, so it stayed wrong after the colour had changed again (LMMX-052) | Two players: colour 5, then 12 |
| Sounds, arm movements and her death are sent only to players who can see her | They went to everyone on the server, in every dimension | Read, and both players' games |
| The friend/foe screen works on a server | Screen and server used different numbers for the same message, so saved values were never shown and "save" was ignored (LMMX-048) | Server: value saved, screen shows it |
| Friend/foe lists and registered items are read again in single-player | They were saved, but only a server read them (LMMX-049) | Set, quit, start again |
| Only names of real creatures and the three real values are accepted in a list. One bad line no longer stops the reading of the rest | A player could write anything into the file, also new lines (LMMX-053) | Server |
| Creatures from other mods get their proper first value in a server's list | They were looked up by the wrong name and became "neutral" | Read |
| An item registered with the key counts only for that player | All players shared one list (LMMX-050) | Unit |
| The number of the maid is sent when a screen opens | Both sides remembered "the last maid clicked" in one place. With two quick clicks the screen showed one maid and the items of another could follow | Two maids clicked in the same moment |
| `EntityModeBase.showSpecial` exists only on the client | Any mod that looked at the job classes on a server got an error (LMMX-046) | Server |

**For addon authors:** `LMRNetwork` has new methods. Gone: `GuiHandler.maidClient` and `maidServer`, `EnumPacketMode.SERVER_UPDATE_SLOTS`, `SERVER_REQUEST_BOOST` and `SERVER_REQUEST_MODEL`, `EntityLittleMaid.requestExpBoost`. `setFreedom` no longer sends a message from the client, use `requestFreedom`.

## P2A-1: Maids and items are safe

| Change | Why | Tested |
|---|---|---|
| Her stand-in player is made at her first tick in the world, not while she is loaded | Making a player loads the spawn area. A maid living there was then loaded again and again, until the game gave up and dropped her (LMMX-001, ADR-0009) | Restarts with maids at the spawn: 0 of 2 left before, 2 of 2 now |
| Each part of her data is saved and loaded on its own. What cannot be read is kept and reported | One bad detail cost the whole maid (LMMX-004, 005, 006) | Eight maids with one fault each |
| Unknown jobs are kept. The four names of Firis's Patch are understood | Worlds from Firis lost maids or their jobs (LMMX-002, 003) | Worlds of 8.0.1.66 and Firis |
| Items of missing mods stay in her data. No item replaces another | They were deleted or overwritten (LMMX-035) | Unit, restart |
| She is saved while she rides on a player | The game does not save riders of players (LMMX-036) | Quit while she rides |
| Hand slots work like the others. A slot that does not exist is empty | Other mods got an error (LMMX-037) | Unit |
| A maid from a Maid Porter is a normal maid | The game could not save her (LMMX-038) | Release, save |
| Of the cause of death only the kind is saved | Her attacker was created again at each load (LMMX-039) | Read |
| Items are put together in a chest only if they are exactly equal | Plain items took on the name of others (LMMX-012). Errors for each stack are gone (LMMX-014) | Unit, game |
| The cook leaves food in the furnace that she cannot carry | It was destroyed (LMMX-042) | 80 steaks in, 80 out |
| Cake, sugar and potions are taken from the hand that gives them. The bottle comes back | An item from the other hand was used up (LMMX-040), the bottle vanished (LMMX-041) | Both hands |
| Her stand-in answers questions only a player can be asked | Other mods got errors (LMMX-043) | Six questions |
| New: maid registry and `/lmmx` | Nobody could tell a lost maid from one far away, and nothing could bring her back (ADR-0010) | Map region with 23 maids deleted, all recovered |
| Setting `antiDoppelganger` removed | The game itself refuses a second maid with the same ID, so the code never did anything | Second copy on a server |

## P2: Runs on Cleanroom, client and server

| Change | Why | Tested |
|---|---|---|
| Built for Cleanroom and Java 25 | D-P0-03. Regular Forge follows in P10 | Client, server |
| EBLib is no longer needed. Its settings and events are replaced by our own reader of the same file and by Forge's events | The original did not say that it needs EBLib and stopped without it (LMMX-008). With its events only the first listener was called (LMMX-017) | Start without other mods, two listeners |
| Client classes are no longer loaded on a server | It could not start (LMMX-007, 009, 011) | Server, ten minutes, 22 maids |
| 13 pictures of the game removed from the JAR | One of them replaced every player's default skin (LMMX-013), twelve hid resource packs (LMMX-032) | Unit |
| Spawn egg only under Miscellaneous and in the search | It was in every tab (LMMX-022) | Client |
| She is called LittleMaid, and death messages name her | Raw text was shown (LMMX-021, 034) | Unit, client |
| Sight is calculated correctly at negative coordinates | Rounding toward zero (LMMX-016) | Unit |
| A maid without a job causes no error | An error on every tick (LMMX-033) | 34 cases |
