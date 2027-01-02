# Servers, old worlds, problems

## Old worlds

Worlds of LittleMaidReengaged 8.0.1.66 and of Firis's Patch open as they are, with all maids and everything they have. **Make a backup first.** Do not go back to Firis's Patch with such a world: it deletes most of your maids.

## Servers

- A maid obeys only her employer. Nobody else can open, change or lead her.
- Operators: `/lmmx rules`, `/lmmx preset Enhanced`, `/lmmx rule CallMaids on`.
- Settings are in `config/LittleMaidReengaged.cfg`: [all of them](../SETTINGS.md).

## A maid is missing

1. Open the Maid Manager. "Far away" means that she is safe: the game does not run where nobody is.
2. If it says "Missing", something took her out of the world. An operator sees her with `/lmmx missing` and brings her back with `/lmmx recover <id>`, as she was when she was last seen.
3. "Taken away" mostly means that she is inside an item of another mod, for example carried by somebody.

## Questions

**She does nothing.** Is she waiting? Sugar. On strike? Cake. Otherwise look at the job in her inventory, and whether she is free or follows you.

**She does not go to the chest.** She must be free and completely full. Or the chest is from another mod: [`OtherChests`](../SETTINGS.md).

**She does not harvest.** She needs a hoe in her hand, and plants that are fully grown. Plants on stakes and trees are not for her.

**She looks wrong after I removed a pack.** Put it back.

**The mouse over her shows another name for her job.** Many jobs have one name while she follows you and another while she is free.

**Something is broken.** Please report it on [GitHub](https://github.com/KuroNeko87/LittleMaidMobX/issues) with the file `logs/latest.log`.
