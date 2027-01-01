# For pack authors

What the mod reads, and how to make it. For players: [Packs](../guide/PACKS.md).

## Texture packs

A zip file with this path. Capital letters are fine from this version on.

```
assets/minecraft/textures/entity/littleMaid/<Name>_<Model>/<anything>_<number>.png
```

| Number (hex) | Texture |
|---|---|
| 0 to f | Contract maid in wool colour order |
| 30 to 3f | Wild maid |
| 40, 50 | Armour, inner and outer |
| 60, 70 | Glowing eyes, contract and wild |
| 20 | Inventory background |

`<Model>` is the part after the last underscore, for example `Orign`, `SR2` or `Aug`.

## Model packs

Class names start with `ModelLittleMaid_` or `ModelMulti_`. Extend `net.blacklab.lmr.entity.maidmodel.ModelLittleMaidBase` for new work. Old packs for `MMM_` and `mmmlibx` classes are converted while loading. Packs for Firis classes and packs that use the short class names of 1.6 are planned.

Players must approve packs with code. Keep your files unchanged after release: every change asks the player again.

Compile models for **Java 8** (`javac --release 8`). Then they run on regular Forge and on Cleanroom.

## Voice packs

`littleMaidMob.cfg` beside a folder of `.ogg` files. Capitals do not matter, other files are ignored:

```
LivingVoiceRate=0.2
se_hurt=littleMaidMob.hurt
se_living_daytime=littleMaidMob.living_daytime
```

Several files with a number at the end, such as `hurt1.ogg` and `hurt2.ogg`, are chosen at random. A file named after a texture instead of `littleMaidMob` applies to that texture only.

## Please add

A text file with your name and what others may do with your work. Without one, nobody may share it.

## If something is missing

The list of packs is behind "Config" in the list of mods. A yellow line has notes: put the mouse over it. The same text is in the log.
