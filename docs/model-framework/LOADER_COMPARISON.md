# Model loaders compared

Read from source: 8.0.1.66 (Arcus), LMLibrary 1.1.5 (used by Firis's Patch), ReBirth's Model Loader at `2677cea`. Measured values are in `BENCHMARKS.md`.

**ReBirth is reference only. LMLibrary has no licence, so it is study only as well.** Our code comes from 8.0.1.66 or is new.

| # | Area | 8.0.1.66 | LMLibrary | ReBirth Model Loader | Ours | Record |
|---|---|---|---|---|---|---|
| 1 | Finding packs | `mods` and version folder, by file name parts | `mods`, `LittleMaidResource` | `LMMLResources` | All three folders, plus our own. One pass per file | ADR-0005 |
| 2 | Class loading | Packs join the game's own class path | Own class loader over the game's | Own class loader, pack files as sources | Own class loader **per pack** | ADR-0003 |
| 3 | Old model classes | One set | Two sets | One set, everything mapped to it | One set, historical names kept | ADR-0004 |
| 4 | Changing class files | **Every class in the game** is checked | Its own classes and packs | Pack classes only | Pack classes only | ADR-0003 |
| 5 | Renaming | `MMM_`, `mmmlibx`, 2 entity names; plain text search | Same plus `firis` names, both ways | Same plus old entities and drawing calls | Exact names, list in a data file | ADR-0004 |
| 6 | Texture paths | Two spellings | Four, any case | Any path, any case | Any case, original name kept | ADR-0005 |
| 7 | Letter case | Exact. Packs with capitals fail on 1.11 and later | Lower-cased | Lower-cased, other characters become `-` | Lookup ignores case; two files that then collide are reported | ADR-0005 |
| 8 | Animation | In the model classes | Same, plus motions | Same, through an adapter | In the model classes | ADR-0004 |
| 9 | Armour drawing | One look for all pieces | Four looks | Four looks | Four looks | ADR-0004 |
| 10 | Held items | Model gives the position | Same | Own layer | As in the original. Missing hand parts fall back to a default | ADR-0004 |
| 11 | Voices | `.cfg` plus `.ogg`, by texture name and colour | By pack | By pack, chosen in a screen | Both: by texture as before, or chosen | ADR-0007 |
| 12 | Caching | None | List kept in files, **not refreshed when packs change** | None | Index kept by file hash | ADR-0008 |
| 13 | Memory | Every model created at start | Every model created at start | Every model created at start | Model created when first shown | ADR-0008 |
| 14 | Start time | Two passes | One pass, or the kept list | One pass, plus one URL per file | One pass, changed files only | ADR-0008 |
| 15 | Security | Pack code runs at once | Same | Same | Runs only after approval | ADR-0006 |
| 16 | Errors | Prints and goes on. Some errors stop the game | Per file | Per file, often without the reason | Per pack, with the reason, shown to the player | ADR-0005 |
| 17 | Dedicated server | Broken | Works, loads models too | Reads models, not textures | Reads names only. Pack code never runs | ADR-0002 |
| 18 | Java 25, Cleanroom | Class files are fine, see the test runs | Starts | Other platform | Own tests | ADR-0003 |
| 19 | Upkeep | Mixed into the mod | Separate mod, archived | Separate mod | Own package, own tests, no other mod needed | ADR-0002 |

## Faults to avoid

| Loader | Fault |
|---|---|
| 8.0.1.66 | The converter is missing from the released JAR's manifest, so it never ran |
| 8.0.1.66 | Text search also matches longer names that only contain an old name |
| 8.0.1.66 | A voice pack line with an unknown name throws an error that is not caught |
| LMLibrary | New packs do not show up while the kept list is on |
| ReBirth | All packs share one loader, so two packs with the same class name disturb each other. The earlier 1.20.1 conversion hit this with `HiFMBase` |
| ReBirth | Zip files with Japanese names are retried only on Windows |
