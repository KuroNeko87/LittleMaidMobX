# Maid Manager: architecture

The registry is part of keeping maids safe, so its foundation belongs to **P2A-1**, long before its screen (GUI-4).

## What the reference does

ReBirth stores a list inside each player's data. A maid reports herself while her owner is online. The server checks about once a second for maids that have gone. The screen gets a copy when it opens; the chest button works within the normal 8 blocks and "wait" / "call" works for any loaded maid.

Limits: nothing is recorded while the owner is offline, and a maid who was lost still says "Alive".

## Ours

One registry per world, saved with the overworld through the game's own world data (`MapStorage`, file `data/lmmx_maids.dat`).

| Field | Notes |
|---|---|
| Maid UUID | The only key. Never the entity number or name |
| Owner UUID | |
| Name, look, colour | For the list and preview |
| Dimension, position | Last known, with the world time it was recorded |
| Movement, job, health, contract | Last known |
| State | See below |
| Generation | Counter that prevents copies after a recovery |
| Last saved copy | Her complete saved data, for recovery only |

### States

| State | Meaning | Set when |
|---|---|---|
| Loaded | Seen in the world now | She joins the world |
| Unloaded | Saved with her chunk | Her chunk unloads, or the server stops |
| Carried | Inside an item | Porter or another mod picks her up, if we can tell |
| Reviving | Between death and revival | The original's revival starts |
| Dead | Death confirmed | Death event only |
| Released | No longer under contract | Contract ends |
| **Not found** | Her chunk is loaded but she is not there | Check below |

Unloading never means dead. Nothing is deleted automatically.

### Finding out what is true

- The registry **never loads a chunk** and never searches the world.
- When a chunk loads for any other reason, the registry checks only the maids recorded there, a few seconds later.
- If one is missing, she becomes "Not found". If she appears anywhere later, the entry corrects itself.
- At most 20 entries are checked per tick.

### Old worlds

There is no list to import. A maid is added the first time her chunk loads. The screen says so, instead of showing an empty list as if it were complete.

### Copies

| Case | Result |
|---|---|
| Two loaded maids with one UUID | The game already refuses the second. We log it |
| Recovery, then the old maid appears | Her generation is lower, so she is set aside with her data kept in a file, never merged |
| Another mod copies her with a new UUID | Treated as a new maid, reported in the log |

### Recovery

Operators only, by command, never from the screen: `/lmmx maid info`, `list-missing`, `recover`. Recovery works only on "Not found" and asks for confirmation. It uses the last saved copy, so items may differ from the moment she vanished; the command says how old the copy is.

## Actions in the screen

| Action | Loaded, near | Loaded, far | Unloaded |
|---|---|---|---|
| Inventory | Yes, 8 blocks | No | No |
| Wait, follow, movement | Yes | See decision D-GUI-04 | Enhanced: saved and done when she loads |
| Show position | Yes | Yes | Last known, marked with its age |

Every action goes to the server with the maid's UUID and is checked there: owner, state, distance, dimension, preset. A saved command is checked again when it runs, and only the newest is kept.

## As built in GUI-4

- Calling works for loaded maids in the owner's dimension, near or far.
- Since P3 "wait" and "go on" also reach maids who are away, in Enhanced. The newest order is kept with her entry and carried out when she loads, if she still has the same owner and is not on strike.
- The list is sent in parts below 1,000 bytes instead of pages of 20, because names can be long and a message may have 1,024. The search is done by the client and needs the whole list.
- The preview is the picture in the list. There is no second page with details: everything fits into the row.

## Size

The saved copy is about 2 to 6 KB per maid with a full inventory, an estimate to be measured. Names and values are limited. The list is sent in pages of 20, without the saved copies.

## Tests

100 restarts with 23 maids; unload and reload; Nether and back; owner offline; death and revival; two maids, two players; recovery followed by the old maid; a counter that proves **no chunk is loaded** by opening, searching or scrolling the screen.
