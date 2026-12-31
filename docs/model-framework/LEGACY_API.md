# Old model classes

## One set of classes

`net.blacklab.lmr.entity.maidmodel` is the real one. Every other name leads to it.

| Name in a pack | Era | Leads to | How |
|---|---|---|---|
| `net/blacklab/lmr/entity/maidmodel/X` | Reengaged | itself | Nothing to do |
| `MMM_X` | up to 1.6.2 | `.../maidmodel/X` | Rename |
| `mmmlibx/lib/multiModel/model/mc162/X` | MobX 1.7 | `.../maidmodel/X` | Rename |
| `mmmlibx/lib/MMM_EntityCaps`, `littleMaidMobX/EntityCaps` | MobX | `net/blacklab/lmr/util/EntityCapsLiving`, `EntityCaps` | Rename |
| `firis/lmmm/api/model/X`, `api/caps`, `api/renderer`, `api/model/parts`, `builtin/model` | Firis | `.../maidmodel/X` | Rename, plus an adapter where the methods differ |
| `littleMaidMobX/LMM_EntityLittleMaid` | MobX | Small adapter around the maid | Adapter |
| `modchu/...` | ModchuLib | - | Studied later |
| Short names such as `bfj` | 1.6.2 obfuscated | Current names | Per-pack name table |

The list lives in a data file, so a new name needs no code. Names are compared whole, never as part of a longer name.

## Kept for other mods

| Class | Why |
|---|---|
| `net.blacklab.lmr.entity.EntityLittleMaid` | Addons test for it |
| `...entity.maidmodel.*`, `IModelCaps` | Model packs |
| `...api.event.EventLMRE` and its events | Addons listen to them. They become normal Forge events |
| `...entity.mode.EntityModeBase` | Addons add jobs |

Checked at every build: a list of public classes and methods is compared with 8.0.1.66. A missing one fails the build.
