# Dependencies

**Goal: one JAR, no other mod needed.** 8.0.1.66 needs EBLib and does not say so. That was the most common crash report from players.

## EBLib, class by class

Nine of its 13 classes are used, on 84 lines in 14 files. **None is needed. All were replaced in P2.**

| Class | Used methods | Purpose here | Replace with | Found |
|---|---|---|---|---|
| `FileClassUtil` | `getLinuxAntiDotName`, `getClassName`, `getParentDir`, `getFileName` | Paths while searching packs | `java.nio.file.Path` in the new scanner | |
| `ConfigList` | `loadConfig`, `saveConfig`, `getBoolean`, `getInt`, `getFloat`, `setComment` | Settings file | `SettingsFile`, same file and format. Forge configuration comes with the presets in P3 | Prints `SSS=<name>` to the log for each number. A wrong number stops the game |
| `ItemUtil` | `isHelm` | Is it a helmet? | One line | |
| `VectorUtil` | `canMoveThrough` | Can she reach or see a spot? Archer, farmer | Own method with the game's ray trace | **Rounds the wrong way at negative coordinates**, LMMX-016 |
| `VectorUtil` | `canBlockBeSeen` | Torch job | Own method | |
| `Pair`, `SinglePair` | Constructor, `equals`, `hashCode` | Voice by texture and colour | A small record | Fails with an empty name |
| `VEventBus` | `registerListener`, `post` | The mod's own events | Forge's event bus | **Only the first listener ever runs**, LMMX-017 |
| `SubscribeVEvent`, `IVEventCancelable` | - | Same | Forge's `@SubscribeEvent`, `@Cancelable` | |

| Question | Answer |
|---|---|
| Licence | EBLib licence, Verclene: change and redistribute, non-commercial only |
| May we include it? | Yes, but there is no reason to |
| Is anything lost? | Only for addons that listen through EBLib. Their two events stay under the same class name |
| EBLib still installed? | No conflict. It is ignored |

## Others

| Mod | Decision |
|---|---|
| LMLibrary | Not needed. Our framework does its job |
| LittleMaidReBirth and its Model Loader | Never a dependency, never copied |
| ModchuLib | Not needed. Packs built only for it are looked at later |
| LittleMaidAvatar, GVC addon | Out of scope |
| Scala | One accidental import in `LoaderHelper`, removed in P2 |
| HEI, Hwyla | Optional, if present |

## Build only

Cleanroom 0.7.21-alpha, CleanroomGradle 0.22.0, Gradle 9.8.1, Java 25, JUnit 5.11.4. None is included in the JAR.
