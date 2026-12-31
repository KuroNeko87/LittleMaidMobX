# ADR-0009: Stand-in player

**Status:** Accepted, highest priority. 31 December 2026

## Why

Creating a maid creates a player, which loads the world spawn, which may load the maid. Reproduced as an endless loop. ReBirth had the same fault and later removed its stand-in.

## Decision

Create the stand-in when she first needs it, only while her world is running. Never in her constructor, never while loading. Its position is hers, so no spawn search happens. If it cannot be created, that action fails, not the maid.

## Consequences

Every use of the stand-in must accept that it may not exist yet: it is named 66 times in 11 files.
