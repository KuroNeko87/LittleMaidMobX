<p align="center"><img src="docs/images/logo-horizontal.png" alt="LittleMaidMobX" width="706"></p>

# LittleMaidMobX

Little maids for Minecraft 1.12.2. Hire them with a cake, pay them in sugar, and they fight, farm, cook and keep you company.

This is an **unofficial continuation** of LittleMaidReengaged 8.0.1.66 for Minecraft Forge. **This branch is for regular Forge 1.12.2 with Java 8.** The version for [CleanroomMC](https://github.com/CleanroomMC/Cleanroom) is in the branch [main](https://github.com/KuroNeko87/LittleMaidMobX). The original authors are not involved and do not endorse it.

**Version 8.3.0:** [download](https://github.com/KuroNeko87/LittleMaidMobX/releases). There is one file for Cleanroom and one for regular Forge 1.12.2 with Java 8, which is made in the branch [1.12.2-forge](https://github.com/KuroNeko87/LittleMaidMobX/tree/1.12.2-forge). Both do the same, open the same worlds, and can play on one server. It runs in single-player and on servers, and the known faults that lost maids or items are fixed. Only her employer can change a maid, old texture, model and voice packs load again, and every job works. New screens make it easy to choose her look, armour and voice, whom she fights, and what she keeps for herself. The Maid Manager lists all your maids and can call them to you. Play it as it was, or with more comfort: [Classic or Enhanced](docs/SETTINGS.md). Make a backup before you open an old world. **The mod for 1.12.2 is complete:** from here on it gets repairs, but no new features. The 2019 release and older versions are on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/littlemaidmobx).

**[Wiki](https://github.com/KuroNeko87/LittleMaidMobX/wiki):** every job, item, level and setting in detail.
**[Guide](docs/guide/README.md):** the short version, with pictures.

<p align="center"><img src="docs/guide/images/maids.png" alt="Three maids in front of a field, a fourth is hoeing" width="520"></p>

## What makes this version different from the other ports?

<p align="center"><img src="docs/images/creature-look.png" alt="Maids who look like creatures of Grimoire of Gaia, some with swords" width="680"></p>

*All of them are maids. The looks come from Grimoire of Gaia, which belongs to its authors and must be installed.*

**These are new. Neither 8.0.1.66 nor Firis's Patch has them:**

- **She can look like a creature of another mod.** Do you play with Grimoire of Gaia? Your maid can be a Holstaurus, and still cook your dinner. She keeps her job, her things and her voice. No patch and no pack is needed: the other mod draws her itself. Creatures of the game work, too, even the ender dragon, in maid size. *(Enhanced)*
- **The Maid Manager.** All your maids in one list, with where they are and how they are. In Enhanced you can call them all to you.
- **A maid who is lost can be brought back.** The world remembers her with everything she had.
- **The Maid's Totem** saves her life once. *(Enhanced)*
- **New things she can do:** block with a shield, refill your hotbar while you build, sort your chests, breed your farm animals, and guard a place. *(Enhanced)*
- **Very old packs show their own models,** such as Maia and ymntSet, made for Minecraft 1.5.1 and 1.6.4, and the Tachikoma, made for 1.2.5. So do many packs converted for LittleMaidReBirth.
- **Packs with programs in them ask first.** Nothing of them runs before you say yes.
- **She speaks,** without any pack: おかえりなさいませ！ The voice is by [Amitaro's Voice Material Studio (あみたろの声素材工房)](https://amitaro.net/). Voice packs still work and come first.
- **Big lists of looks and voices with a search,** instead of clicking through all of them one by one.
- **Classic or Enhanced,** and every extra has its own switch. If you want her exactly as she was, leave it on Classic.
- **Regular Forge and Cleanroom,** and both can play on one server.

**And when another one is better for you:**

| You want | Take |
|---|---|
| Maids who fish and cut trees on 1.12.2 | [Firis's Patch](https://github.com/firis-games/LittleMaidReengagedFirisPatch) |
| Maids on newer Minecraft | [LittleMaidReBirth](https://github.com/SistrScarlet/LittleMaidReBirth-Architectury) |

Many of the repairs here were first worked out by firis-games.

## Credits

| | |
|---|---|
| MMM | littleMaidMob, the original, up to Minecraft 1.6.2 |
| EMB4 | LittleMaidMobX for 1.7 |
| Verclene (EliseBlacklab) | LittleMaidMobNX and LittleMaidReengaged |
| ArcusMaximus | The 1.11.2 and 1.12.2 version this project continues |
| firis-games | Firis's Patch, the source of many fixes |
| KuroNeko87 | LittleMaidMobX on CurseForge, this continuation |
| finalbossblues | The icon of the Maid Contract in the released JARs, from [1000+ Fantasy RPG Icons](https://finalbossblues.itch.io/icons). **Not under the licence of this mod:** [please do not reuse it](THIRD_PARTY_ASSETS.md) |
| [Amitaro's Voice Material Studio (あみたろの声素材工房)](https://amitaro.net/) | Voice: the maid's voice in the released JARs. **Not under the licence of this mod:** [her rules](https://amitaro.net/voice/voice_rule/) count |

The complete history of the original code is part of this repository.

Claude did me a solid with this one.

## Building

You need Java 25 and Git. Gradle downloads Java 8, with which the mod is made and tested.

```
gradlew build
```

The JAR is written to `build/libs`. Use the one with `-forge-` in its name. No other mod is needed.

`gradlew gameTest -Peula=true` also runs the tests in a real server. With it you accept the [EULA](https://aka.ms/MinecraftEULA) of Minecraft.

Your JAR has another icon for the Maid Contract than the released one, because that one was bought, and no voice, because her clips may be in the mod but not be offered by themselves. Neither is in this repository. You can [make the voice yourself](docs/release/PRIVATE_ASSETS.md#the-voice) from her free archive. Everything else is the same.

## Licence

Non-commercial, see [LICENSE.md](LICENSE.md). Model, texture and voice packs belong to their authors. The files in [THIRD_PARTY_ASSETS.md](THIRD_PARTY_ASSETS.md) are not covered by this licence and may not be taken out of the mod.

## Documents

Plans, decisions, known issues and test results are in [docs](docs/README.md).
