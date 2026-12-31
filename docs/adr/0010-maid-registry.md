# ADR-0010: Maid registry

**Status:** Accepted. 31 December 2026. Done in P2A-1, the screen follows in GUI-4

## Why

Players cannot tell a lost maid from one far away.

## Decision

World data keyed by her UUID. It never loads chunks and never deletes by itself. See gui/MAID_MANAGER_ARCHITECTURE.md.

## Consequences

World data grows by a few KB per maid.

- She reports her place every five seconds. A complete copy is kept when she is first seen, every minute, and when her area is unloaded.
- "Dead" only if her death was seen. "Removed" if something took her without killing her, "not found" if her area was loaded for five seconds without her.
- Recovery is for operators, only for removed and missing maids, and says how old the copy is. Each recovery raises her generation. An older copy that turns up later goes into a file and not into the world.
- 23 maids: 1.0 ms per server tick, all of the game included.
