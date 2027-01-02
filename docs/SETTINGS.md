# Settings

All settings are in `config/LittleMaidReengaged.cfg`. The name is that of 8.0.1.66, so an old file goes on working.

## Classic or Enhanced

`Preset=Classic` is how 8.0.1.66 plays, with its faults repaired. `Preset=Enhanced` is more comfortable. **Worlds are the same with both**, and you can change it at any time.

In the game: list of mods, LittleMaidMobX, "Config". A change counts at once, without a restart.
On a server, operators use `/lmmx rules`, `/lmmx preset Enhanced` and `/lmmx rule CallMaids on`. Players see the rules of their server on the same screen, but cannot change them.

Each of these can follow the preset (`preset`) or be set by itself (`on`, `off`):

| Setting | Classic | Enhanced | What it does |
|---|---|---|---|
| `UseUpDyes` | on | off | A new colour costs one dye |
| `TracerCostsRedstone` | on | off | Following redstone costs one redstone dust |
| `BoostUsesMoreSugar` | off | on | With a boost of 3 she eats three pieces of sugar at once, for her salary and to heal. Without this, always one |
| `ProtectFirstSlots` | off | on | The first nine slots of a newly hired maid are protected. Maids you already have stay as they are |
| `ProtectEachOther` | off | on | She fights first whoever attacks her, then whoever attacks you, then whoever attacks your other maids. Without this, whoever is next to you. Maids without a weapon job do not join in for others |
| `CallMaids` | off | on | The Maid Manager can bring maids to you |
| `OrdersForFarMaids` | off | on | "Wait" and "go on" also for maids who are far away or in another dimension. Who is not in the world obeys when she is back |
| `CreatureLooks` | off | on | A maid may look like a creature of the game or of another mod. Only her look changes |
| `MaidTotem` | off | on | The maid's totem can be crafted, and saves her life once from anywhere in her inventory |
| `BlockWithShield` | off | on | With a shield in her other hand she blocks blows and arrows from the front, at most one in two seconds |
| `RefillHotbar` | off | on | A maid who follows you refills stacks in your hotbar that are less than half full, from her unprotected slots |
| `SortIntoChests` | off | on | A full maid looks first for chests that already hold the same things |
| `BreedAnimals` | off | on | A maid with wheat or seeds in her hand breeds animals |
| `GuardPlace` | off | on | "Guard" on the movement button |
| `OtherChests` | off | on | A full maid also uses chests and drawers of other mods, those named in `ChestBlocks`. Drawers only get more of what they already hold |
| `MaidContracts` | off | on | "Transfer Contract" in her inventory: the contract of a maid with empty slots becomes an item, and whoever uses it on the ground is her new employer. Existing contracts always work |
| `WelcomeBack` | off | on | A maid who has not had you near for a day greets you when she sees you again. `WelcomeAfter` sets the time |
| `TeleportToOwner` | on | on | A maid who cannot walk to you appears beside you |

## Everything else

These count after a restart. They are as in 8.0.1.66, except for `ModelPackInventory`, `BreedLimit`, `WelcomeAfter` and `ChestBlocks`, which are new.

| Setting | At first | What it does |
|---|---|---|
| `spawnWeight` | 5 | How often wild maids appear. 0: never. Pigs have 10 |
| `spawnLimit` | 20 | No more wild maids appear if there are this many |
| `minGroupSize`, `maxGroupSize` | 1, 3 | How many appear together |
| `Dominant` | false | Wild maids appear anywhere there is room, not only on grass in the light |
| `canDespawn` | false | Wild maids may disappear again. Never hired or named ones |
| `isFixedWildMaid` | false | Every wild maid has the default look |
| `enableSpawnEgg` | true | The spawn egg can be crafted |
| `checkOwnerName` | true | In a world for one player, a maid obeys only the player who hired her. On servers this is always so |
| `Aggressive` | true | Maids may attack things that do not live, for example minecarts |
| `BreedLimit` | 10 | A breeder stops if there are so many animals of a kind within 12 blocks |
| `WelcomeAfter` | 20 | For `WelcomeBack`: for how many minutes you must have been away. 20 are a day in the game |
| `ChestBlocks` | Iron Chests and Storage Drawers | For `OtherChests`: `mod:block`, or `mod:*` for all of a mod, with commas. Do not name machines |
| `maidOverdriveDelay` | 32 | How long it takes until she runs fast, 1 to 128 |
| `DeathMessage` | true | A message when your maid dies |
| `voiceRate` | 0.2 | How often she talks by herself, if her voice pack does not say |
| `BuiltInVoice` | true | Without a voice pack, maids speak with the voice in the mod, by [Amitaro](https://amitaro.net/). Off: the sounds of the game, as before 8.3.0 |
| `VoiceDistortion` | false | Her voice varies in pitch, like those of other creatures |
| `isModelAlphaBlend` | true | Transparent parts of her look |
| `ModelPackInventory` | false | Her screen uses the picture of her model pack, if it has one |
| `PrintDebugMessage` | false | For developers |

A value that makes no sense is replaced by the first one, and the log says so.
