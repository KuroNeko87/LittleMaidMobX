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
| Shearer, TNT-D | `EntityMode_Shearer` | Shearing yes | P2A-4 | Runs |
| Cooking | `EntityMode_Cooking` | No | P2A-4 | Runs |
| Healer | `EntityMode_Healer` | No | P2A-4 | Runs |
| Pharmacist | `EntityMode_Pharmacist` | No | P2A-4 | Runs |
| Torch layer | `EntityMode_TorchLayer` | No | P2A-4 | Runs |
| Farmer, porter | `EntityMode_Farmer`, `EntityMode_Basic` | Stores in chests | P2A-4 | Runs |
| Commands from a book and quill | `EntityMode_BookDecorder` | No | P2A-4 | Not a job. Only the command for her dominant hand does anything, already in 8.0.1.66. Left as it is, the look is chosen on her screen |
| Snowball fights | `EntityMode_Playing` | No | P2A-4 | Runs |
| Wait, follow, free, Tracer | `EntityLittleMaid`, `EntityAILMTracerMove` | Free and follow | P2A-4 | Runs |
| Contract, sugar, strike | `EntityLittleMaid` | Eats sugar | P2A-1 | Eats sugar |
| Revival | `EntityMode_DeathWait` | No | P2A-1 | Runs |
| Levels and boost | `ExperienceUtil`, screen | Shown | P2A-4 | Saved and loaded. Rewards not tested |
| Shoulder riding | `EntityLittleMaid` | No | P2A-4 | Runs |
| Friend/foe list | `IFF`, `TargetSettings`, `GuiTargets` | No | GUI-3 | Runs, old files are read |
| Armour on/off | `GuiButtonArmorToggle` | Shown | GUI-1 | Ported, not tested |
| Looks, dyes | `GuiLookBrowser` | No | GUI-2 | Runs |
| Voices | `SoundLoader` | Files are opened by the game. Not heard, no sound card | P2A-3 | Done, to be heard |
| Spawn egg, register key, porter | `item` | Loaded | P2 | Egg runs |
| 17 advancements | `advancements` | Two seen | P2 | One seen |
| Natural spawning, settings | `LittleMaidReengaged` | No | P3 | Ported, not tested |
