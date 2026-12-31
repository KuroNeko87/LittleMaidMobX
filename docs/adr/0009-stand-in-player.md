# ADR-0009: Stand-in player

**Status:** Accepted, highest priority. 31 December 2026. Done in P2A-1

## Why

Creating a maid creates a player, which loads the world spawn, which may load the maid. Reproduced as an endless loop. ReBirth had the same fault and later removed its stand-in.

## Decision

Create the stand-in at her first tick, when she is in the world. Never in her constructor, never while loading. If it cannot be created, she waits, the log says why, and it is tried again every five seconds. She is never removed for it.

## Consequences

Every use of the stand-in must accept that it may not exist yet: it is named 66 times in 11 files.
