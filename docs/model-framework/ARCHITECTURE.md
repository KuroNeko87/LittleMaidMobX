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

| Class | Job | Side |
|---|---|---|
| `...lmr.pack.PackLibrary` | Finds packs, says which file gives which picture | Both |
| `...lmr.pack.PackFile` | One archive or folder: names, limits, hash, problems | Both |
| `...lmr.pack.PackTrust` | Decisions and their file | Both, asked on the client |
| `...lmr.pack.PackClassLoader` | One per pack, renames old names from `assets/lmreengaged/packs/old-names.txt` | Client |
| `...client.renderer.ModelGuard` | A fault in a model costs one look | Client |
| `...client.resource.PackResources` | Gives pictures and sounds to the game | Client |
| `...client.sound.SoundLoader` | Voice packs | Client |
| `...client.gui.GuiPackList` | The question, and the list of packs with their problems | Client |
| `net.blacklab.lmr.entity.maidmodel` | Historical model classes, names unchanged | Client |

The packages planned before were not needed: eight small classes do the work.

## Where packs lie

`mods`, `mods/1.12.2`, `LittleMaidPacks`, `LittleMaidResource`, `LMMLResources`, and folders inside them up to three deep. Zip, jar or unpacked. **`LittleMaidPacks` is recommended:** Forge looks into everything in `mods` and logs errors for damaged packs. The order is this mod, other mods, then packs by name. The first picture with a name wins.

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

MF-1 to MF-3 are done (P2A-3), companion packs too. MF-4 is done: packs of 1.5.1 and 1.6.4 work, models of ModchuLib work if it is installed. MF-5: measured, and neither on-demand creation nor a kept index is needed.
