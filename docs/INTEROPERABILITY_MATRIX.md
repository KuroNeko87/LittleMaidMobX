# Other mods

Main test pack: Cleanroom - Primitive Start, always a copy. Mod versions from its list on 31 December 2026. Nothing here is tested yet.

| Workflow | Mods | Expected | How | Test | Status |
|---|---|---|---|---|---|
| Farm | Pam's HarvestCraft 1.12.2zg, Growthcraft 4.4.0, Rustic 1.2.0 | Harvest and replant without loss | The crop's own rules, never block names | INT-01 | Open |
| Seasons | Serene Seasons 1.2.18 | No planting out of season | Skip what cannot grow | INT-02 | Open |
| Cook | Vanilla furnace; Ex Sartagine: Requiem 0.4.2 | Furnace works. Cookers only with an adapter | Item handler, then adapter | INT-03 | Open |
| Food age | Food Funk 4.9.6 | Storing never resets or merges ages | Compare full item data, LMMX-012 | INT-04 | Open |
| Store | Storage Drawers 5.5.3, Iron Chests 7.0.72 | Items arrive once | Item handler interface | INT-05 | Open |
| Backpacks | Retro Sophisticated Backpacks 1.1.4 | Not emptied, not nested | Treated as a normal item | INT-06 | Open |
| Weapons | Spartan Weaponry 1.6.1, MineFantasy Reforged 0.3.9 | Damage once, wear once | Weapon type by behaviour | INT-07 | Open |
| Armour | Metallurgy 1.4.1, MineFantasy, IC2 2.8.222 | Loads, shows, protects | LMMX-004 | INT-08 | Open |
| Fighting | Epic Fight 2.2.8, Ice and Fire 2.2.9 | No crash, correct drawing | | INT-09 | Open |
| Picking her up | Carry On 1.12.7.23 | Nothing lost, no copy | Registry state "Carried" | INT-10 | Open |
| Progress | Game, Item and Mob Stages | Her owner's stage counts | Ask with the owner | INT-11 | Open |
| Protection | None in this pack | Refused where the owner would be refused | Forge events with the owner. One claim mod added to the copy | INT-12 | Open |
| Display | OptiFine G6 pre1, HEI 4.37.3, Hwyla 1.8.26 | Correct drawing, useful tooltip | | INT-13 | Open |
| Folder `mods/1.12.2` | Exists in this pack | Packs still found | Scanner | INT-14 | Open |

Reported with other mods, not in this pack: The Betweenlands, Avatar Mod 2, BetterPortals, BiblioCraft chairs, Grimoire of Gaia textures.
