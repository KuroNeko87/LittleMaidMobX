# For pack authors

What the mod reads, in short. For players: [Packs](../guide/PACKS.md).

**New to this?** [Make your own maid](https://github.com/KuroNeko87/LittleMaidMobX/wiki/Making-Your-Own) goes step by step, with the cat maid in [example](example). [Tall maids](https://github.com/KuroNeko87/LittleMaidMobX/wiki/Making-a-Tall-Maid) with elbows and knees have a page of their own.

## Texture packs

A zip file with this path. Capital letters are fine from this version on.

```
assets/minecraft/textures/entity/littleMaid/<Name>_<Model>/<anything>_<number>.png
```

| Number (hex) | Texture |
|---|---|
| 0 to f | Contract maid in wool colour order |
| 30 to 3f | Wild maid |
| 40, 50 | Armour, inner and outer. The name before the number is the material: `leather`, `chainmail`, `iron`, `diamond`, `gold`, or `default` for the rest |
| 60 to 6f, 70 to 7f | Glowing eyes, contract and wild, by colour |
| 20 | Inventory background |

`<Model>` is the part after the last underscore, for example `Orign`, `SR2` or `Aug`.

## Model packs

Class names start with `ModelLittleMaid_` or `ModelMulti_`. Extend `net.blacklab.lmr.entity.maidmodel.ModelLittleMaidBase` for new work. Old packs for `MMM_` and `mmmlibx` classes are converted while loading. Packs for Firis classes and packs that use the short class names of 1.6 are planned.

The mod's JAR for regular Forge is enough to compile against, and the result works with both loaders:

```
javac --release 8 -encoding UTF-8 -cp LittleMaidMobX-8.2.1-forge-14.23.5.2860.jar -d MyPack ModelLittleMaid_Neko.java
```

The mod calls only the constructor with one `float`. An unpacked folder in `LittleMaidPacks` works like a zip.

Players must approve packs with code. Keep your files unchanged after release: every change asks the player again.

Compile models for **Java 8** (`javac --release 8`). Then they run on regular Forge and on Cleanroom.

## Voice packs

`littleMaidMob.cfg` beside a folder of `.ogg` files. Capitals do not matter, other files are ignored:

```
LivingVoiceRate=0.2
se_hurt=littleMaidMob.hurt
se_living_daytime=littleMaidMob.living_daytime
se_welcomeBack=littleMaidMob.welcomeBack
```

`se_welcomeBack` is new in 8.3.0: what she says when you come back after a long time, for example おかえりなさいませ. Older versions ignore it, so you can add it to every pack. `LivingVoiceRate` counts only for the lines that begin with `se_living`.

Several files with a number at the end, such as `hurt1.ogg` and `hurt2.ogg`, are chosen at random. A file named after a texture instead of `littleMaidMob` applies to that texture only.

## Please add

A text file with your name and what others may do with your work. Without one, nobody may share it.

## If something is missing

The list of packs is behind "Config" in the list of mods. A yellow line has notes: put the mouse over it. The same text is in the log.
