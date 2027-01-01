# Other mods

Tested with a copy of the pack Cleanroom - Primitive Start, versions of 31 December 2026: **the 75 of its 285 files that have to do with creatures, weapons, armour, farming, food, storage, effects, screens and the core of the game.** Not the whole pack. Epic Knights and Fantasy Armor are left out: the first does not start on a server, the second needs a library that was not at hand.

Two runs: a dedicated server with all game tests and those below, and a client with OptiFine. The server tests are in the repository: put the JAR of `gradlew gametestModJar` into a server together with the mods. Each test runs only if its mods are there.

| Workflow | Mods | Test | Status |
|---|---|---|---|
| Farm | Pam's HarvestCraft 1.12.2zg, Growthcraft 4.4.0 | INT-01 | **Passes:** ripe tomatoes, corn, onions and rice are harvested, unripe ones left alone. Needed LMMX-084. Rustic's plants on stakes are not harvested |
| Seasons | Serene Seasons 1.2.18 | INT-02 | Runs beside it. She may sow what cannot grow now; nothing is lost |
| Cook | Vanilla furnace; Ex Sartagine: Requiem 0.4.2 | INT-03 | The furnace **passes**. Other cookers are not used |
| Food age | Food Funk 4.9.6 | INT-04 | **Passes:** ages are kept and never put together |
| Store | Storage Drawers 5.5.3, Iron Chests 7.0.72 | INT-05 | **Passes** with `OtherChests` (Enhanced) |
| Loot chests | Lootr 0.6.2 | INT-05 | **Passes:** she never uses them. Before: LMMX-085 |
| Backpacks | Retro Sophisticated Backpacks 1.1.4 | INT-06 | **Passes:** a normal item, its contents stay |
| Weapons | 1,158 swords and axes of 11 mods, among them Spartan Weaponry 1.6.1, MineFantasy Reforged 0.3.9, Metallurgy 1.4.1, Ice and Fire | INT-07 | **Passes:** each hits once and wears once |
| Armour | 619 pieces of 11 mods, among them Metallurgy, MineFantasy, IC2 2.8.222, Ice and Fire, Thaumcraft | INT-08 | **Passes:** worn, hit, saved. Needed LMMX-083 |
| Fighting | 126 monsters of 10 mods: each hits her, shoots at her and is hit. Epic Fight 2.2.8 | INT-09 | **Passes**, server and client. Needed LMMX-082 |
| Picking her up | Carry On 1.12.7.23 | INT-10 | **Passes:** the same maid with everything. The registry knows that she was taken, not that she is dead |
| Progress | Game, Item and Mob Stages | INT-11 | Runs beside them. **Open:** whether what her owner may not use is refused to her |
| Protection | None in this pack | INT-12 | **Open.** Needs a mod for claims. Harvesting does not ask anyone yet |
| Display | OptiFine G6 pre1, HEI 4.37.3, Hwyla 1.8.26 | INT-13 | **Passes:** drawn correctly, armour too; the list of items leaves room for her screen; tooltip with name and health |
| Folder `mods/1.12.2` | Exists in this pack | INT-14 | Packs there are found |

With so many mods some things differ, and are not ours: iron hoes last 16 uses, wheat is food (so it makes a healer in Classic), torches are fuel.

Reported with other mods, not in this pack: The Betweenlands, Avatar Mod 2, BetterPortals, BiblioCraft chairs.
