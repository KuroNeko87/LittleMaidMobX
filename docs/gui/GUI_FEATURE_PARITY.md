# Interface: what the reference shows and what we need

Visual reference: 17 screenshots from 31 December 2026 (Minecraft 1.20.1, ReBirth 8.9.3, Model Loader 8.2.0). They stay out of the repository. **Reference only, no code or images copied.**

## Three things that are not what they seem

1. **"InsideSkirt" is not the model name.** It is the title of the maid's inventory, an old joke of the original mod. 8.0.1.66 shows the same word in the same place. We can put the model name there and keep the joke in the tooltip: decision D-GUI-01.
2. **The left book changes your settings, not hers.** Target settings belong to the player and apply to all of their maids. The original works the same way.
3. **The marked slots are a row from the start.** Clicking a slot marks everything before it. We can let players mark any slot, which is more useful.

The layout itself comes from the original: 8.0.1.66 already has the same panel, armour slots, preview, MAIN and OFF slots. Its texture is licensed for our use.

## Screenshot by screenshot

| Screenshot | Shows | In ReBirth | In 8.0.1.66 | In Firis | Needed |
|---|---|---|---|---|---|
| 04.04.59 | Inventory screen, aggressive state (axe) | LittleMaidScreen, LittleMaidScreenHandler | GuiMaidInventory, ContainerInventoryLittleMaid | Same as the original | New layout on the original texture |
| 04.05.04 | Tooltip: Target Tag Setting (left book) | OpenTargetTagScreenPacket | GuiIFF, opened with a book | Same | Button plus new screen |
| 04.05.11 | Target list: Donkey to Fox, three buttons each, search | TargetTagScreen, TargetTagManagerImpl, TargetingSystem | GuiIFF, IFF (friend, unknown, enemy) | Same | Five flags, search, defaults |
| 04.05.15 | Tooltip: Sound Pack Selection | SoundPackSelectScreen (Model Loader) | None. Voices follow the texture name | Texture list screen | New |
| 04.05.17 | Sound packs: DefaultGhast, littleMaid_MORU, empty; search | SoundPackSelectScreen, LMConfigManager, SyncSoundPackPacket | SoundLoader, SoundRegistry | LMSoundHandler | New screen, choice saved per maid |
| 04.05.23 | Tooltip: Model Selection | ModelSelectScreen (Model Loader) | Select button, GuiTextureSelect | LMGuiTextureSelect | Button plus new browser |
| 04.05.26 | Model browser: rows CF_Kagami, CF_long, CF_twinD with 16 colours; wild/contract and skin/armour buttons | ModelSelectScreen, FilterableListGUI, SyncMultiModelPacket | GuiTextureSelect, GuiTextureSlot | LMGuiTextureSelect | New browser with lazy previews |
| 04.05.28 | Movement: Escort | MovingMode, C2SSetMovingStatePacket | Freedom button, feather | Same | Button |
| 04.05.30 | Movement: Freedom | FreedomGoal | setFreedom, SERVER_CHAMGE_FREEDOM | Same | Button |
| 04.05.32 | Movement: Tracer | RedstoneTraceGoal | EntityAILMTracerMove, redstone dust while free | Same | Button. The behaviour exists already |
| 04.05.34 | Movement: back to Escort | LittleMaidScreen | See above | Same | Order Escort, Freedom, Tracer |
| 04.05.37 | Combat: aggressive, also hunts unknown mobs | C2SSetBloodSuckPacket, TargetingSystem | Only the Bloodsucker job | Same | New setting per maid, default calm |
| 04.05.43 | Combat: calm, only enemies | Same | Normal behaviour | Same | Default |
| 04.05.49 | Tooltip: work item slots (chest) | C2SSetWorkItemSlotSizePacket, StoreItemToContainerGoal | putChest keeps only sugar and clocks | Same, plus sugar box | New |
| 04.05.55 | Choosing work slots, 13 slots marked, rest darkened | LittleMaidScreen (setting mode) | None | None | New, each slot on its own |
| 04.05.59 | Tooltip: Maid Manager (right book) | OpenMaidManagerScreenPacket | None | None | New |
| 04.06.05 | Maid Manager: name, Alive / Loaded, dimension, position, distance, job, preview, chest, wait, search | MaidManagerScreen, MaidManager, C2SOpenInventoryPacket, C2SCallWaitPacket | None | None | New, on the world registry |

## The target icons

Three buttons per mob, read from the ReBirth source:

| Button | Icon | Meaning |
|---|---|---|
| 1 Attack | Prohibited sign | Never attack, not even back |
| | Shield | Only fight back |
| | Sword | May attack first |
| 2 Weapon | Empty | Any weapon |
| | Sword | No melee attacks |
| | Bow | No ranged attacks |
| 3 Distance | Empty | May come close |
| | Creeper head | Must stay away |

So "Enderman: shield, bow" means: only fight back, and never with a bow. An unknown mob counts as "only fight back". The aggressive setting lets her attack those too; it never overrides the prohibited sign.

Button 2 is easy to misread, because the sword means "no sword" there. Ours crosses the icon out.

## Feature by feature

| Feature | Must also handle | 1.12.2 and Cleanroom | Effort | Milestone |
|---|---|---|---|---|
| Main screen | Level, experience boost, armour on/off, potion effects: the original shows these, the reference does not. **They stay** | Own button and tooltip classes; the game has none like the reference | Medium | GUI-1 |
| Live preview | Any model size, broken models | Standard entity drawing, state restored afterwards | Small | GUI-1 |
| Container | 18 slots, 4 armour, 2 hands as now | Fix the shift-click and distance rules | Medium | GUI-1 |
| Network layer | Owner, distance, state, size | Handler must move to the server thread, see LMMX-010 | Medium | P2A-2 |
| Model browser | Thousands of textures, missing packs, dyes | Draw only visible rows, limited preview cache | Large | GUI-2 |
| Armour browser | Four pieces separately | Four names, see save plan | Medium | GUI-2 |
| Sound browser | Preview, silent, missing packs | Client only | Medium | GUI-2 |
| Movement button | Job stays the same | Existing flags | Small | GUI-3 |
| Calm / aggressive | Pets and other players' maids are always safe | New flag per maid | Small | GUI-3 |
| Target settings | Every registered mob, other mods, reset, search by name and ID | Read the entity registry. No tags on 1.12.2: defaults by class plus an API | Large | GUI-3 |
| Work slots | Chests, sorting, pickup, jobs, saving | One place decides what may be stored | Medium | GUI-3 |
| Maid Manager | See its own document | World data | Large | P2A-1, GUI-4 |
| Addon API | Jobs, movement, mobs, packs, buttons, status | Small public package, checked on the server | Medium | GUI-5 |

No feature needs another mod.

### Protected slots: what stays possible

A protected slot is only closed to **automatic storing**. The maid can still use what is in it: sugar, food, arrows, tools, fuel and seeds. Items she picks up fill open slots first, then matching stacks in protected slots, never an empty protected slot. Players can always move everything by hand.

## Tests

Each row above gets a client screenshot compared with the reference, plus server tests for every action: not the owner, too far, wrong dimension, unknown maid, wrong slot, wrong name, oversized data, two players at once. Screen sizes 1 to 4 and Auto, English and Japanese.
