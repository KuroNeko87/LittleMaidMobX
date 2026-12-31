# Addons for Firis's Patch, compared

31 December 2026. Read from their pages and, for the first, from the list of files in its JAR. **Neither was run, and no code was read or copied.**

| | LittleMaid Loving Crossover Mod 1.2.2 | Maid Companions 1.1.0 |
|---|---|---|
| Author | Tenshi_Akuma | ExiledRadio |
| Page | CurseForge 462498, last update November 2022 | CurseForge 1877515 and GitHub `ExiledRadio/MaidCompanions`, December 2026. Both are the same project |
| Needs | LittleMaidReengaged, Firis's Patch advised | Firis's Patch 9.3.8, LMLibrary 1.1.5, for some jobs other backports |
| Licence | MIT on its page, no licence file in the JAR. **Some pictures are borrowed from others, says the author** | MIT, contains no maid code |
| Usable for us | Ideas only. Its names, pictures and sounds belong to other games | Ideas. Its code could be used with its notice, but it is written for Firis's classes |

## What they do, and where we stand

"Classic" never changes by default. "Enhanced" is the second preset.

### Maid Companions

| Feature | We | Proposal |
|---|---|---|
| Follows through portals and teleports | Teleport in P2A-4 (LMMX-024), between dimensions BL-05 | Take, already planned |
| Stores in any container, also from mods | Chests and everything that behaves like one. Containers with only the newer interface: no | Take, P2A-4 |
| Heals, feeds and cures the player | Healer job feeds and gives potions. Milk against poison: no | Take milk, Enhanced |
| Hits never land on you, your maids or pets | Partly, by the friend/foe list | Take, P2A-4. Already a candidate from ReBirth |
| Collector, Porter, Harvester | Picks up, FarmPorter, Farmer | Nothing new |
| Quartermaster: refills your hotbar | No | **New, good fit.** Enhanced, BL-12 |
| Sorter: sorts into matching chests | No | **New.** Enhanced, BL-13 |
| Rancher: breeds animals | Only shears | **New.** Enhanced, BL-14 |
| Guard and Patrol: a place or a route | Free maids stay near their home | **New.** Fits the movement settings of GUI-3, BL-15 |
| Miner, Merchant | No | Later. Miner changes the balance a lot |
| Beekeeper, Archaeologist, mace, crossbow, spears | Need other mods | Leave to addons, by our addon API (GUI-5) |

### Loving Crossover

| Feature | We | Proposal |
|---|---|---|
| Item that saves her life once | Revival with sugar from level 20 | **New, good fit** for beginners' maids: an own item modelled on the Totem of Undying, made with diamonds. BL-16 |
| Wand that calls all maids | No | Take as a button of the Maid Manager (GUI-4), loaded maids only |
| Alarm when a maid is left behind | No | Take as a message of the Maid Manager, can be switched off |
| Item that ends the need for sugar | No | As a setting in Enhanced, not as an item. Classic keeps her salary |
| Uses healing food by herself in a fight | Eats sugar | Later, Enhanced |
| Blocks with a shield | No | **New.** Enhanced, BL-17 |
| Guns, magic staffs, boomerang, hookshot, berries, tablets, villagers | No | **Not taken.** Things from other games and a different kind of mod. Maids with weapons of other mods: by the addon API |

**Decided, D-ADD-01:** refilling the hotbar, sorting, breeding, guarding, the totem, "call all maids" and the shield are taken, all in Enhanced. The rest of the last columns are proposals.
