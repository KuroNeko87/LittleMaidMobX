# Pack security

A model pack with class files is a program. **An approved pack can do anything the game can do.** Its own class loader keeps packs apart from each other. It is not a sandbox, and we never call it one.

## Approval

| | |
|---|---|
| Asked | Once per file, before the main menu. All packs are listed in one screen, later behind "Config" in the list of mods |
| Tied to | The file's SHA-256 |
| Changed file | Approval ends, the player is asked again |
| Choices | Allow, textures only, block |
| Until answered | Textures only |
| Taking it back | Works at once from the main menu, otherwise from the next start |
| Stored in | `config/littlemaidmobx/pack-trust.json`, on the player's computer |
| Servers | Cannot approve anything, and cannot send packs |
| Modpack authors | May ship `config/littlemaidmobx/recommended-packs.json`, a list of hashes: `["..."]`. Those packs are set to "allow" on the screen, and the player confirms with "Done". A shipped `pack-trust.json` would be obeyed. That is no new danger: a modpack can contain any mod anyway |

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
| Links to outside files | Not followed |
| Files that are no PNG | Refused. The game itself stops drawing at them |

Nothing is ever unpacked to disk, so a pack cannot write files by its entry names.

## Only pack classes

- Only class files from approved packs are read or renamed.
- No transformer for the whole game. The old one is removed.
- Cleanroom puts all archives in `mods` on the class path of the game. The loader checks where a class comes from, so the raw classes of a pack are never taken from there.
- Packs cannot replace classes of the game, Forge, this mod or another pack.
