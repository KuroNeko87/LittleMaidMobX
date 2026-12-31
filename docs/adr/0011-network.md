# ADR-0011: Network

**Status:** Accepted. 31 December 2026

## Why

Any player can change any maid, and messages are handled on the wrong thread.

## Decision

One message type per action, handled on the server thread. One shared check: owner, distance, dimension, state, size.

## Consequences

Old and new versions cannot be mixed on one server. The mod refuses the connection with a clear message.
