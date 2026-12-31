# LittleMaidMobX Model Framework

Part of this mod, in this repository, inside the one JAR. It needs no other mod.

```
Pack files (read only)
      |
  Scanner        finds packs, computes each file's SHA-256, reads the entry list
      |
  Index          textures, voices, class names, settings; letter case ignored
      |-----------------------------.
  Trust          approved / textures only / blocked      Diagnostics
      |                                                   one report per pack
  Class loader   one per pack; renames old names; only approved packs
      |
  Models         created when first needed
      |
  Catalogue      what the game, the screens and other mods ask
```

| Package | Job | Side |
|---|---|---|
| `...lmr.pack.scan` | Files, hashes, entries, limits | Both |
| `...lmr.pack.index` | Names, letter case, duplicates | Both |
| `...lmr.pack.trust` | Decisions and their file | Client |
| `...lmr.pack.legacy` | Rename list, class loader, adapters | Client |
| `...lmr.pack.sound` | Voice packs | Client; names on both |
| `...lmr.pack.api` | What pack and mod authors may use | Both |
| `net.blacklab.lmr.entity.maidmodel` | Historical model classes, names unchanged | Client |

## Rules

- Original files are never changed, moved or written next to.
- The dedicated server knows pack and texture **names** only. It never loads pack code or drawing classes.
- A bad pack is skipped with a reason. The game still starts.
- A missing pack never changes what is saved. She shows the default look and the screen says which pack is missing. When it returns, she looks right again without any action.
- Names saved in worlds stay as the original wrote them.
- Reloading resources (F3+T) reloads textures and voices. New pack code needs a restart: Java cannot replace loaded classes safely.

## Order of work

| Step | Result |
|---|---|
| MF-1 | Scanner, index, letter case, diagnostics. All texture-only packs work |
| MF-2 | Trust, class loader, renaming. Packs for the Arcus classes work |
| MF-3 | Voices |
| MF-4 | Companion packs, old entity class, obfuscated packs |
| MF-5 | On-demand creation, kept index, measurements |
| Later | Pack manager screen, native format |

MF-1 to MF-3 are P2A-3. MF-4 and MF-5 follow before the release candidate. ModchuLib packs are studied in MF-4; they may stay unsupported.
