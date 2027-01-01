<p align="center"><img src="docs/images/logo-horizontal.png" alt="LittleMaidMobX" width="706"></p>

# LittleMaidMobX

Little maids for Minecraft 1.12.2. Hire them with a cake, pay them in sugar, and they fight, farm, cook and keep you company.

This is an **unofficial continuation** of LittleMaidReengaged 8.0.1.66 for Minecraft Forge. **This branch is for regular Forge 1.12.2 with Java 8.** The version for [CleanroomMC](https://github.com/CleanroomMC/Cleanroom) is in the branch [main](https://github.com/KuroNeko87/LittleMaidMobX). The original authors are not involved and do not endorse it.

**Version 8.2.1:** [download](https://github.com/KuroNeko87/LittleMaidMobX/releases). There is one file for Cleanroom and one for regular Forge 1.12.2 with Java 8, which is made in the branch [1.12.2-forge](https://github.com/KuroNeko87/LittleMaidMobX/tree/1.12.2-forge). Both do the same, open the same worlds, and can play on one server. It runs in single-player and on servers, and the known faults that lost maids or items are fixed. Only its owner can change a maid, old texture, model and voice packs load again, and every job works. New screens make it easy to choose her look, armour and voice, whom she fights, and what she keeps for herself. The Maid Manager lists all your maids and can call them to you. Play it as it was, or with more comfort: [Classic or Enhanced](docs/SETTINGS.md). Make a backup before you open an old world. The 2019 release and older versions are on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/littlemaidmobx).

**[Wiki](https://github.com/KuroNeko87/LittleMaidMobX/wiki):** every job, item, level and setting in detail.
**[Guide](docs/guide/README.md):** the short version, with pictures.

<p align="center"><img src="docs/guide/images/maids.png" alt="Three maids in front of a field, a fourth is hoeing" width="520"></p>

## What makes this version different from the other ports?

There are a few little maid mods around, and each is good at something. This one is for people who want the classic maid on Minecraft 1.12.2, without the old troubles.

- **She plays like you remember.** Classic is the default. Extras only come if you switch to Enhanced: you can call your maids, and they can use shields, breed your farm animals and sort your chests.
- **She doesn't get lost.** The world remembers every maid, and an operator can bring a missing one back.
- **She is yours, also on a server.** Nobody else can open, change or lead her.
- **Your old world comes along.** Worlds from 8.0.1.66 and from Firis's Patch open with their maids and their things.
- **Your old packs come along, too.** Packs made for Minecraft 1.5 up to 1.12.2 load, even some converted for newer versions. If a pack contains programs, the mod asks you first.
- **Regular Forge or Cleanroom.** Same maids, same worlds, and both can play on one server.
- **One file.** No library or other mod needed.

| You want | Take |
|---|---|
| Classic maids on 1.12.2, looked after today | This one |
| The extra items of Firis's Patch, like the baton | [Firis's Patch](https://github.com/firis-games/LittleMaidReengagedFirisPatch) |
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

The complete history of the original code is part of this repository.

Claude did me a solid with this one.

## Building

You need Java 25 and Git. Gradle downloads Java 8, with which the mod is made and tested.

```
gradlew build
```

The JAR is written to `build/libs`. Use the one with `-forge-` in its name. No other mod is needed.

`gradlew gameTest -Peula=true` also runs the tests in a real server. With it you accept the [EULA](https://aka.ms/MinecraftEULA) of Minecraft.

## Licence

Non-commercial, see [LICENSE.md](LICENSE.md). Model, texture and voice packs belong to their authors.

## Documents

Plans, decisions, known issues and test results are in [docs](docs/README.md).
