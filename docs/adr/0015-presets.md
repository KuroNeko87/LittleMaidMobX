# ADR-0015: Presets and rules

**Status:** Accepted, built in P3. 1 January 2027

## Why

Players of 8.0.1.66 want their maids as they were. Others want more comfort. Two versions of the mod would mean two kinds of worlds.

## Decision

One setting, Classic or Enhanced, and a switch for each difference. A switch follows the preset until somebody sets it. Classic is the default.

## Consequences

- A preset never changes what is saved with a maid. A world can go back and forth.
- The server decides. It tells each player which rules are in force, as one bit each, when he joins and after each change. The client uses that only for its texts and buttons.
- The rules in force are one object that is never changed, only replaced. Screens and server run in different threads.
- Every new idea for Enhanced gets its own rule here, and does nothing in Classic.
