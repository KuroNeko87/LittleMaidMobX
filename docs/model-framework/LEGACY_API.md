# Old model classes

## One set of classes

`net.blacklab.lmr.entity.maidmodel` is the real one. Every other name leads to it.

| Name in a pack | Era | Leads to | How |
|---|---|---|---|
| `net/blacklab/lmr/entity/maidmodel/X` | Reengaged | itself | Nothing to do |
| `MMM_X` | up to 1.6.2 | `.../maidmodel/X` | Rename |
| `mmmlibx/lib/multiModel/model/mc162/X` | MobX 1.7 | `.../maidmodel/X` | Rename |
| `mmmlibx/lib/MMM_EntityCaps`, `littleMaidMobX/EntityCaps` | MobX | `net/blacklab/lmr/util/EntityCapsLiving`, `EntityCaps` | Rename |
| `firis/lmmm/api/model/X`, `api/caps`, `api/renderer`, `api/model/parts`, `builtin/model` | Firis | `.../maidmodel/X` | **Not yet**: no such pack in the collection to test with |
| `LMM_EntityLittleMaid`, `littleMaidMobX/LMM_EntityLittleMaid` | up to 1.7 | `net/blacklab/lmr/entity/EntityLittleMaid` | Rename. A model that calls a method she no longer has gets the default look |
| `ModelLittleMaid`, `ModelRendererLittleMaid` | 1.2.5 | `net/blacklab/lmr/pack/old/Maid125Model`, `Maid125Part` | Rename, with their fields. The table is `old-names-1.2.5.txt` and only used for classes made from `ModelLittleMaid` |
| `LMM_ModelLittleMaid` | 1.5.1 | `net/blacklab/lmr/pack/old/OldMaidModel` | Rename, with its fields |
| `modchu/...` | ModchuLib | - | Only with ModchuLib installed, through its own bridge |
| Short names such as `bfj` | 1.5.1 and 1.6.4 obfuscated | `net/blacklab/lmr/pack/old`, our own small classes | Table in `old-names.txt`. For a name that is not in it, an empty class stands there, so that "is this a ...?" is answered with no |

The list lives in a data file, so a new name needs no code. Names are compared whole, never as part of a longer name.

## Kept for other mods

| Class | Why |
|---|---|
| `net.blacklab.lmr.entity.EntityLittleMaid` | Addons test for it |
| `...entity.maidmodel.*`, `IModelCaps` | Model packs |
| `...api.event.EventLMRE` and its events | Addons listen to them. They become normal Forge events |
| `...entity.mode.EntityModeBase` | Addons add jobs |

Checked at every build: a list of public classes and methods is compared with 8.0.1.66. A missing one fails the build.
