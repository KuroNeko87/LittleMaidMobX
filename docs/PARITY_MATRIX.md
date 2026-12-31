# What must still work

Everything 8.0.1.66 can do. "Checked" means seen in the running original. "Runs" means seen in our build on Cleanroom 0.7.21.

| Feature | Where | Checked in the original | Milestone | Status |
|---|---|---|---|---|
| Hire with cake | `EntityLittleMaid.processInteract` | Yes | P2 | Runs |
| Inventory screen | `GuiMaidInventory` | Yes | P2, GUI-1 | Runs |
| Collect items | `EntityAILMCollectItem` | Yes | P2 | Runs |
| Fencer | `EntityMode_Fencer` | Yes | P2A-4 | Runs |
| Bloodsucker | `EntityMode_Fencer` | Yes | P2A-4 | Runs |
| Archer | `EntityMode_Archer` | Yes | P2A-4 | Runs |
| Shearer, TNT-D | `EntityMode_Shearer` | Shearing yes | P2A-4 | Shearing runs |
| Cooking | `EntityMode_Cooking` | No | P2A-4 | Ported, not tested |
| Healer | `EntityMode_Healer` | No | P2A-4 | Ported, not tested |
| Pharmacist | `EntityMode_Pharmacist` | No | P2A-4 | Ported, not tested |
| Torch layer | `EntityMode_TorchLayer` | No | P2A-4 | Ported, not tested |
| Farmer, porter | `EntityMode_Farmer`, `EntityMode_Basic` | Stores in chests | P2A-4 | Ported, not tested |
| Bookshelf job | `EntityMode_BookDecorder` | No | P2A-4 | Ported, not tested |
| Snowball fights | `EntityMode_Playing` | No | P2A-4 | Ported, not tested |
| Wait, follow, free, Tracer | `EntityLittleMaid`, `EntityAILMTracerMove` | Free and follow | P2A-4 | Ported, not tested |
| Contract, sugar, strike | `EntityLittleMaid` | Eats sugar | P2A-1 | Eats sugar |
| Revival | `EntityMode_DeathWait` | No | P2A-1 | Ported, not tested |
| Levels and boost | `ExperienceUtil`, screen | Shown | P2A-1 | Ported, not tested |
| Shoulder riding | `EntityLittleMaid` | No | P2A-4 | Ported, not tested |
| Friend/foe list | `IFF`, `GuiIFF` | No | GUI-3 | Ported, not tested |
| Armour on/off | `GuiButtonArmorToggle` | Shown | GUI-1 | Ported, not tested |
| Looks, dyes | `GuiTextureSelect` | No | GUI-2 | Ported, not tested |
| Voices | `SoundLoader` | Voice files are found. Not heard, no sound card | P2A-3 | Ported, not tested |
| Spawn egg, register key, porter | `item` | Loaded | P2 | Egg runs |
| 17 advancements | `advancements` | Two seen | P2 | One seen |
| Natural spawning, settings | `LittleMaidReengaged` | No | P3 | Ported, not tested |
