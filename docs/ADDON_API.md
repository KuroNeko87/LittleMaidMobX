# Writing addons

Everything in `net.blacklab.lmr.api` is for other mods and stays as it is in later versions. Everything else may change. A complete example is in [`example-addon`](../example-addon): a gardener with a button. It is built and checked with every build of the mod.

## Setup

- Compile against `LittleMaidMobX-<version>-mcp.jar`, which the build puts beside the normal one.
- `@Mod(dependencies = "required-after:lmreengaged")`. For an addon that also works without maids: `after:lmreengaged`, and ask `Loader.isModLoaded("lmreengaged")` before you touch a class of the API.
- A mod needs a `pack.mcmeta` with `pack_format` 3, or the game does not find its `en_us.lang`.
- Register in `preInit` or `init`, on server and client. Later is an error, and so is a name that exists already.
- All names have the ID of your mod in front: `mymod:beekeeper`.

## What there is

| You want | Use |
|---|---|
| A new job | `LittleMaidApi.registerJob(new MyJob())`, see `MaidJob` |
| Maids to attack your monster, or to leave it alone | `LittleMaidApi.setDefaultTarget(name, MaidTarget.NEVER)`. What a player chooses always counts more |
| A button beside her inventory | `LittleMaidClientApi.addButton(name, icon, tooltip)` and `LittleMaidApi.registerAction(name, action)` |
| The same from a key or your own screen | `LittleMaidClientApi.sendAction(maid, name)` |
| All maids of a player, also far away | `LittleMaidApi.maidsOf(player)`, on the server |
| To know when something happens | `EventLMRE` on `MinecraftForge.EVENT_BUS`: `HiredEvent`, `JobChangedEvent`, `MaidLevelUpEvent`, `ItemPutChestEvent` |
| A look, a picture or a voice | No code: see the [guide for packs](model-framework/PACK_AUTHOR_GUIDE.md). A mod may contain them like a pack |

## Jobs

A `MaidJob` exists once for all maids. What belongs to one maid is in the task that `addTasks` gives her, an ordinary `EntityAIBase`.

- **Tools.** With one in her hand she gets the job, and she takes the next one from her inventory. The jobs of the mod are asked first, so a sword always makes a fencer.
- **Tasks.** Following, collecting, doors and the rest are already there. Use number 9.
- **`maid.mayWork()`** is false while she is not hired, on strike, told to wait or while her inventory is open. Ask it in `shouldExecute` and `shouldContinueExecuting`.
- Do not search for blocks or creatures in every tick. Every 40 ticks is enough, for a hundred maids too.
- She pays with `maid.maidInventory`. A few items she must keep are the owner's business: protected slots only stop her from storing things.
- **Her save** has the name of the job. Without your mod she follows her owner, and when it is back, she has the job again.
- The name for players is `littleMaidMob.mode.mymod:beekeeper` in your language files.

## Actions are checked

An action runs on the server, and only if the player owns the maid, both are in the same world and close to each other, and she is alive. You get a maid and a player who may do this, and nothing else from the client. If an action or a button of yours fails, it is logged and the game goes on.

## Useful methods of a maid

`getMaidMasterEntity()`, `getMaidMasterUUID()`, `isContract()`, `isFreedom()`, `getMovement()`, `isWithinHomeDistanceFromPosition(pos)`, `addMaidExperience(points)`, `getMaidLevel()`, `setSwing(...)`, `maidInventory`.

## Addons for older versions

Classes named `EntityMode_...` that extend `EntityModeBase` are still found and work as before. New jobs are easier with `MaidJob`: no numbers that can collide, and no copies of her usual tasks.
