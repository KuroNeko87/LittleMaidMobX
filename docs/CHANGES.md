# What changed, and why

Every change to the code of 8.0.1.66, in order. Each entry says what players or addon authors notice, the reason, and how it was tested. Details of a fault are in [ISSUE_REGISTER](ISSUE_REGISTER.md), tests in [TEST_MATRIX](TEST_MATRIX.md), larger decisions in [adr](adr).

**Rule for new entries:** no commit that changes the mod without an entry here. "Because it is better" is not a reason; the entry names the fault, the player report or the decision behind it.

## GUI-1: New main screen

| Change | Why | Tested |
|---|---|---|
| Only her owner can put a lead on a hired maid. Wild maids can be led by anyone | D-MP-01. A stranger could walk away with her (LMMX-057) | Owner, stranger, wild maid on a server. The same check on the old string trick: read, not run |
| Her inventory is arranged like the 17 reference screenshots: buttons on the left, health at the top right, one line that says what she does | D-P1-03. The old screen showed health, armour and job in turns, so one had to wait for the right one | Client screenshots in English and Japanese |
| Level, experience boost, armour layers, model arrows and potion effects stay | The reference has none of them, but players of the original use them | Client |
| Buttons for the friend/foe list, the model and her movement | They were a book in the hand, an invisible button on her picture and a small symbol. The items still work | Each button clicked |
| Items show their names and enchantments under the mouse | They never did (LMMX-055, player reports) | Client |
| The model arrows look like arrows | Their drawing was never called since 1.12, so grey boxes appeared (LMMX-056) | Client |
| Shift and click puts armour on her if the place is free. Taken-off armour goes to the player first | Everything went into her bag, and she had to be dressed by hand | Helmet, second chestplate, chestplate taken off |
| Large models are made smaller and stay in their field. A model that cannot be drawn is left out and reported | Pack models covered the screen, and one faulty model closed the game (part of LMMX-031) | Read. With packs in P2A-3 |
| The grey panel is always used. Setting `ModelPackInventory` brings back the pictures of model packs | The reference is grey. Panels of old packs, also the pink one of the built-in "alternative" model, have no place for her hands: the slots worked but could not be seen. With the setting on, they are drawn | Client, both ways |
| Closing the friend/foe list leads back to her inventory | Less clicking | Client |
| No error when she swings her arm before her first tick on the player's side | Our own fault from P2A-1: her stand-in does not exist yet at that moment | Client |

**For addon authors:** gone are `GuiButtonFreedomToggle`, `GuiButtonSwimToggle` and the public buttons of `GuiMaidInventory`. An API for own buttons comes in GUI-5.

## P2A-2: Multiplayer is safe

| Change | Why | Tested |
|---|---|---|
| **The server checks who sends a message.** Look, armour, colour, freedom and boost can only be changed by her owner, in the same world, within eight blocks. The rule is in one place, `EntityLittleMaid.mayBeChangedBy`, and the inventory uses it too | Any player could change any maid from anywhere (LMMX-018). One rule in one place cannot be forgotten for a new button. Eight blocks is what the game allows for a chest | Two real players on a server: every action from the stranger and from 50 blocks away is refused |
| **Messages from players arrive on a server.** They are read byte by byte instead of asking for the buffer's own memory | On a server that memory does not exist, so every button on her screens did nothing (LMMX-047). Single-player hides this, because nothing is sent over a network there | Unit, and the owner's real clicks on a server |
| Messages are handled by the game's own thread | They were handled by the network's thread while the game worked with the same maid. That can damage data at random moments (LMMX-010) | Game thread paused for six seconds: she changes only afterwards |
| Damaged, unknown and very long messages are ignored | A damaged message threw its sender out of the server (LMMX-053) | Unit, and eleven damaged messages on a server |
| One dye for one change of colour. Without the dye nothing changes | A dye was taken from every matching stack, and colouring also worked without any (LMMX-019). Which presets use up dyes is D-P0-13 | Server: 1 of 15 dyes used, colour refused without one |
| Her owner is recognised by his ID, not by "the first player" | Guests in a local network game were ignored, because every maid belonged to the host there (LMMX-020). In a world for one player she still obeys that player, as before, because an ID can change with the account | Local network game: the guest hires, pays and opens her screen, the host cannot |
| After another player has taken over a maid on strike, she obeys only him | She kept the former owner in memory, and one click gave her back to him (LMMX-051). Taking her over with a cake is the original's rule and stays | Two players on a server |
| Everyone sees her new model and armour at once, also players who come later. The server tells them when she comes into view; their games no longer ask | Others saw the old look until they joined again (LMMX-052) | Two players: change, leave the area, come back |
| A model that has not her colour is replaced only in the picture, not in her data | The player's game forgot the chosen model, so it stayed wrong after the colour had changed again (LMMX-052) | Two players: colour 5, then 12 |
| Sounds, arm movements and her death are sent only to players who can see her | They went to everyone on the server, in every dimension | Read, and both players' games |
| The friend/foe screen works on a server | Screen and server used different numbers for the same message, so saved values were never shown and "save" was ignored (LMMX-048) | Server: value saved, screen shows it |
| Friend/foe lists and registered items are read again in single-player | They were saved, but only a server read them (LMMX-049) | Set, quit, start again |
| Only names of real creatures and the three real values are accepted in a list. One bad line no longer stops the reading of the rest | A player could write anything into the file, also new lines (LMMX-053) | Server |
| Creatures from other mods get their proper first value in a server's list | They were looked up by the wrong name and became "neutral" | Read |
| An item registered with the key counts only for that player | All players shared one list (LMMX-050) | Unit |
| The number of the maid is sent when a screen opens | Both sides remembered "the last maid clicked" in one place. With two quick clicks the screen showed one maid and the items of another could follow | Two maids clicked in the same moment |
| `EntityModeBase.showSpecial` exists only on the client | Any mod that looked at the job classes on a server got an error (LMMX-046) | Server |

**For addon authors:** `LMRNetwork` has new methods. Gone: `GuiHandler.maidClient` and `maidServer`, `EnumPacketMode.SERVER_UPDATE_SLOTS`, `SERVER_REQUEST_BOOST` and `SERVER_REQUEST_MODEL`, `EntityLittleMaid.requestExpBoost`. `setFreedom` no longer sends a message from the client, use `requestFreedom`.

## P2A-1: Maids and items are safe

| Change | Why | Tested |
|---|---|---|
| Her stand-in player is made at her first tick in the world, not while she is loaded | Making a player loads the spawn area. A maid living there was then loaded again and again, until the game gave up and dropped her (LMMX-001, ADR-0009) | Restarts with maids at the spawn: 0 of 2 left before, 2 of 2 now |
| Each part of her data is saved and loaded on its own. What cannot be read is kept and reported | One bad detail cost the whole maid (LMMX-004, 005, 006) | Eight maids with one fault each |
| Unknown jobs are kept. The four names of Firis's Patch are understood | Worlds from Firis lost maids or their jobs (LMMX-002, 003) | Worlds of 8.0.1.66 and Firis |
| Items of missing mods stay in her data. No item replaces another | They were deleted or overwritten (LMMX-035) | Unit, restart |
| She is saved while she rides on a player | The game does not save riders of players (LMMX-036) | Quit while she rides |
| Hand slots work like the others. A slot that does not exist is empty | Other mods got an error (LMMX-037) | Unit |
| A maid from a Maid Porter is a normal maid | The game could not save her (LMMX-038) | Release, save |
| Of the cause of death only the kind is saved | Her attacker was created again at each load (LMMX-039) | Read |
| Items are put together in a chest only if they are exactly equal | Plain items took on the name of others (LMMX-012). Errors for each stack are gone (LMMX-014) | Unit, game |
| The cook leaves food in the furnace that she cannot carry | It was destroyed (LMMX-042) | 80 steaks in, 80 out |
| Cake, sugar and potions are taken from the hand that gives them. The bottle comes back | An item from the other hand was used up (LMMX-040), the bottle vanished (LMMX-041) | Both hands |
| Her stand-in answers questions only a player can be asked | Other mods got errors (LMMX-043) | Six questions |
| New: maid registry and `/lmmx` | Nobody could tell a lost maid from one far away, and nothing could bring her back (ADR-0010) | Map region with 23 maids deleted, all recovered |
| Setting `antiDoppelganger` removed | The game itself refuses a second maid with the same ID, so the code never did anything | Second copy on a server |

## P2: Runs on Cleanroom, client and server

| Change | Why | Tested |
|---|---|---|
| Built for Cleanroom and Java 25 | D-P0-03. Regular Forge follows in P10 | Client, server |
| EBLib is no longer needed. Its settings and events are replaced by our own reader of the same file and by Forge's events | The original did not say that it needs EBLib and stopped without it (LMMX-008). With its events only the first listener was called (LMMX-017) | Start without other mods, two listeners |
| Client classes are no longer loaded on a server | It could not start (LMMX-007, 009, 011) | Server, ten minutes, 22 maids |
| 13 pictures of the game removed from the JAR | One of them replaced every player's default skin (LMMX-013), twelve hid resource packs (LMMX-032) | Unit |
| Spawn egg only under Miscellaneous and in the search | It was in every tab (LMMX-022) | Client |
| She is called LittleMaid, and death messages name her | Raw text was shown (LMMX-021, 034) | Unit, client |
| Sight is calculated correctly at negative coordinates | Rounding toward zero (LMMX-016) | Unit |
| A maid without a job causes no error | An error on every tick (LMMX-033) | 34 cases |
