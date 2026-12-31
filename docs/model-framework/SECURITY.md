# Pack security

A model pack with class files is a program. **An approved pack can do anything the game can do.** Its own class loader keeps packs apart from each other. It is not a sandbox, and we never call it one.

## Approval

| | |
|---|---|
| Asked | Once per file, the first time a pack with code is found. All packs are listed in one screen |
| Tied to | The file's SHA-256 |
| Changed file | Approval ends, the player is asked again |
| Choices | Allow, textures only, block |
| Until answered | Textures only |
| Taking it back | Works from the next start |
| Stored in | `config/littlemaidmobx/pack-trust.json`, on the player's computer |
| Servers | Cannot approve anything, and cannot send packs |
| Modpack authors | May ship a list of hashes. The player sees it and confirms it once |

## Limits

| Check | Limit (first values) |
|---|---|
| Packs | 512 |
| Pack file | 128 MB |
| Entries per pack | 20,000 |
| One texture | 16 MB unpacked, 4096 x 4096 |
| One class | 2 MB |
| One `.cfg` | 256 KB |
| All unpacked data per pack | 512 MB |
| Paths | No `..`, no absolute paths, no drive letters |
| Links to outside files | Ignored |

Nothing is ever unpacked to disk, so a pack cannot write files by its entry names.

## Only pack classes

- Only class files from approved packs are read or renamed.
- No transformer for the whole game. The old one is removed.
- Packs cannot replace classes of the game, Forge, this mod or another pack.
