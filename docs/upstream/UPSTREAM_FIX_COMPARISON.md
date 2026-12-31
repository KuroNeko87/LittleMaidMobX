# The same problem in three projects

One fix per problem. "Ours" says which idea we follow.

| Problem | 8.0.1.66 | Later Verclene / Firis | ReBirth | Ours |
|---|---|---|---|---|
| World hangs with a maid near spawn | Present, reproduced | `3db922a` changes a game rule while loading | `bb0d537` skips the spawn search, later removes the stand-in | Create the stand-in after loading |
| Maid lost when her job is unknown | Job becomes empty | `be3a4f0`; unknown jobs still delete her, reproduced | Falls back to no job | Keep the name, act as Escorter |
| Modded armour breaks loading | Present | `502521a`, `1269f4f` | Different system | Firis's idea |
| Another mod asks for potion effects too early | Present | `86f5bb1` | No stand-in | Goes away with the late stand-in, plus a check |
| Server cannot start | Four faults, reproduced | Fixed | `251bd00`, `b0d237f`, `04904a4` | Own fix, build check |
| LAN guests ignored | Present | `4863f45` | Owner by UUID from the start | Owner by UUID |
| Stuck at doors | Present | `71d7ca1`, `aab178c` | Uses the newer game's paths | Verclene |
| No teleport when far away | Reproduced: she stayed 40 blocks behind | Teleport series | Built in, wait bug fixed in `3b4ec33` | Verclene, plus the wait rule |
| Mobs do not fight back | Present | `9d546e0` | `48dc6f4` | Firis |
| Snowball fights stop | Present | `afdc989` | `24163b4` | Verclene |
| Letter case in packs | Present | LMLibrary | Model Loader | Own index |
| Old pack classes | Converter switched off in the released JAR | LMLibrary | Own class loader | Own class loader, rename list from the original |
| Missing pack | Name kept | Sometimes replaced | Default shown | Name kept, recovers |
| Friend/foe settings | Files in `config`, three states | Same | Player data, five flags | World data, five flags, old files imported |
| Advancements per stand-in | One each | `38e300b` uses the owner | `5b2dc68`, then removed | Firis |
| Chest storing | Loses item data, see LMMX-012 | Same code in most builds, check | `e5826b3` rewrites it | Own, through the item handler interface |
