# ADR-0012: Target settings

**Status:** Accepted, built in GUI-3. 1 January 2027

## Why

The original has friend, unknown and enemy, kept in files outside the world.

## Decision

Per player, saved in the world. Five flags per mob type. Old files are read once.

## Consequences

Old values map as follows: friend = never attack, unknown = only fight back, enemy = may attack first.

The "five flags" are two choices and a mark: when she attacks (three values), what she may not use (nothing, hand to hand, bow), and whether she stays away. Staying away also rules out fighting hand to hand.

Only what differs from the default is saved. The default comes from the class of the creature, without making one. The old file is still written: it is the start for new worlds, and 8.0.1.66 can read it.
