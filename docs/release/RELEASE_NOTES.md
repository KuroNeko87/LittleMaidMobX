# Release notes

## 8.3.0

**You can transfer a maid's contract to another player.**

- Empty her inventory, click **Transfer Contract** and confirm. Her contract becomes an item. Hand it to somebody, and whoever uses it on the ground is her new employer.
- It is the **same maid:** her name, level, look, voice and settings all come with her.
- A contract counts once, does not burn and does not disappear on the ground. If it is lost anyway, an operator can bring her back with `/lmmx recover`.

**She welcomes you back.** おかえりなさいませ！

- Were you away for a day in the game (20 minutes), or not in the game at all? She looks at you, shows hearts and greets you when she sees you again. Not on strike, of course.

**She speaks, without any pack!** No more ghast noises.

- She has words for everything now: good morning and good night, rain, snow and heat, cooking, fighting, sugar, and of course the welcome.
- The voice is by **[Amitaro's Voice Material Studio (あみたろの声素材工房)](https://amitaro.net/)**. You may know her: many little maids have spoken with her voice over the years.
- **Your own voice packs come first,** nothing changes for them. In the list of voices you can choose Amitaro for any maid. Back to the old noises: `BuiltInVoice=false` in the settings file.
- Do you make voice packs? The new line for the welcome is `se_welcomeBack`.

The contract and the welcome are on with **Enhanced.** With Classic, switch them on in the settings of the mod, or with `/lmmx rule MaidContracts on` and `/lmmx rule WelcomeBack on`.

**Repaired:** a maid with a clock says good morning and good night every time. Before, she mostly forgot.

| Your game | File |
|---|---|
| **Regular Forge** with Java 8 | `LittleMaidMobX-8.3.0-forge-14.23.5.2860.jar` |
| **CleanroomMC** with Java 25 | `LittleMaidMobX-8.3.0-cleanroom-0.7.21.jar` |

The icon of the contract is by [finalbossblues](https://finalbossblues.itch.io/icons). The icon and the voice are not under the licence of the mod, so please do not take them out of it.

On a server, everybody needs 8.3.0. Your worlds, settings and packs stay as they are. If you ever go back to an older version, let your maids out of their contracts first.

**The version for Minecraft 1.12.2 is complete with this.** From here on it gets repairs, so please keep telling me what breaks.

[Wiki](https://github.com/KuroNeko87/LittleMaidMobX/wiki) | [All changes, with reasons](https://github.com/KuroNeko87/LittleMaidMobX/blob/main/docs/CHANGES.md)

## 8.2.2

**For everybody who loves model packs.** 286 of them were tested at once, and 469 models were checked in nine poses each.

- **Chloe2, Beverly7, Elsa5 and Maia move properly again.** They used to fold over when sneaking and throw their legs about when walking, and that since the days of Minecraft 1.8!
- **Newer packs work:** Amelia4, Betty2, Cheryl, Allen, the GSF creatures, the Pre_ characters, the maids with the big hats, and everything else made for the newer loader of Firis.
- **Tall maids keep their head** above their shoulders when sneaking.
- **Packs from 2012 work:** everything made for Minecraft 1.2.5, and with it the **Tachikoma**, models that wear ordinary player skins, Black Rock Shooter, Cirno and many more.

| Your game | File |
|---|---|
| **Regular Forge** with Java 8 | `LittleMaidMobX-8.2.2-forge-14.23.5.2860.jar` |
| **CleanroomMC** with Java 25 | `LittleMaidMobX-8.2.2-cleanroom-0.7.21.jar` |

On a server, everybody needs 8.2.2. Your worlds, settings and packs stay as they are.

[Wiki](https://github.com/KuroNeko87/LittleMaidMobX/wiki) | [All changes, with reasons](https://github.com/KuroNeko87/LittleMaidMobX/blob/main/docs/CHANGES.md) | [What was tried](https://github.com/KuroNeko87/LittleMaidMobX/blob/main/docs/model-framework/PACK_COMPATIBILITY.csv) | [Source for regular Forge](https://github.com/KuroNeko87/LittleMaidMobX/tree/1.12.2-forge)

Free and non-commercial. An unofficial continuation; thanks to MMM, EMB4, Verclene, ArcusMaximus and firis-games, and to everybody who made maids.

## 8.2.1

**LittleMaidMobX now runs on regular Forge.** For Minecraft 1.12.2, and there are two files:

| Your game | File |
|---|---|
| **Regular Forge** with Java 8 | `LittleMaidMobX-8.2.1-forge-14.23.5.2860.jar` |
| **CleanroomMC** with Java 25 | `LittleMaidMobX-8.2.1-cleanroom-0.7.21.jar` |

Both do the same. Worlds can be moved between them, and players of both can meet on one server.

- **Heads stay on.** Models like Chloe2 and Beverly7 had theirs on the ground beside them.
- **Stef stands up again** after sneaking. She tipped over a little more with every frame until she had sunk into the ground.
- **More packs work:** those made for the first version of the ReBirth loader.
- **Creative mode has a tab LittleMaidMobX** with the spawn egg, the Trigger Item Registerer and the Maid's Totem.

On a server, everybody needs 8.2.1; 8.2.0 cannot join. Your worlds and settings stay as they are. Coming from 8.0.1.66 or Firis's Patch? Read the notes of 8.2.0 as well, and **make a backup first.**

**On Forge, not yet tried:** versions older than 14.23.5.2860, and large packs of mods. Please report what you find.

[Wiki](https://github.com/KuroNeko87/LittleMaidMobX/wiki) | [All changes, with reasons](https://github.com/KuroNeko87/LittleMaidMobX/blob/main/docs/CHANGES.md)

Free and non-commercial. An unofficial continuation; thanks to MMM, EMB4, Verclene, ArcusMaximus and firis-games.

## 8.2.0

The first new version since 2019. For **Minecraft 1.12.2 with CleanroomMC and Java 25**; 0.7.21 is the recommended Cleanroom version. It does not run on regular Forge. No other mod is needed. On a server, everybody needs it.

**Make a backup of your world before you open it with this version.**

- **Maids do not get lost any more.** Every maid is remembered, and an operator can bring a lost one back.
- **Servers work.** Only her employer can open, change or lead a maid.
- **Worlds of 8.0.1.66 and of Firis's Patch open as they are,** with all maids and everything they have. Do not go back to Firis's Patch with such a world: it deletes maids.
- **Old packs load again,** from Minecraft 1.5 to 1.12.2. Put them into the folder `LittleMaidPacks`. Packs with programs in them ask you first.
- **New screens** for her look, armour, voice, targets and protected slots, and the **Maid Manager.**
- **Classic or Enhanced.** Classic is the default and plays like before. Enhanced adds calling maids, the Maid's Totem and chests of other mods, and maids can use shields, stand guard, breed farm animals and sort chests.
- Every job works again, and doors, rails and steps are no problem.
- Works together with Epic Fight, Carry On, Ice and Fire, Metallurgy, MineFantasy Reforged and many others: [what was tried](https://github.com/KuroNeko87/LittleMaidMobX/blob/main/docs/INTEROPERABILITY_MATRIX.md).
- Addons can add jobs and buttons: [how](https://github.com/KuroNeko87/LittleMaidMobX/blob/main/docs/ADDON_API.md).

[Guide](https://github.com/KuroNeko87/LittleMaidMobX/blob/main/docs/guide/README.md) | [All changes, with reasons](https://github.com/KuroNeko87/LittleMaidMobX/blob/main/docs/CHANGES.md)

**Why 8.2.0, when Firis's Patch has 9.3.8?** It continues the numbers of the original, not those of Firis. It is the newer one.

**Known limits:** farmers do not ask mods that protect land before they harvest. Rarely, joining a server on Cleanroom 0.7.21 fails at first; try again. [All known limits](https://github.com/KuroNeko87/LittleMaidMobX/blob/main/docs/PROJECT_STATUS.md)

Free and non-commercial. An unofficial continuation; thanks to MMM, EMB4, Verclene, ArcusMaximus and firis-games.
