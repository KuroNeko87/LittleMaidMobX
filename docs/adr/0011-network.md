# ADR-0011: Network

**Status:** Accepted. 31 December 2026. Done in P2A-2

## Why

Any player can change any maid, and messages are handled on the wrong thread.

## Decision

One entry per action in one list (`EnumPacketMode`), which also says in which direction it may travel. Handled on the game thread. One shared check: owner, distance, dimension, state, size.

The envelope of the original stays instead of one class per action. All of its faults could be repaired, and the new screens only add entries.

## Consequences

Old and new versions cannot be mixed on one server. The mod refuses the connection with a clear message.
