# ADR-0003: Loading pack classes

**Status:** Accepted, to be proven in MF-2. 31 December 2026

## Why

8.0.1.66 checks every class in the game. A shared loader mixes packs.

## Decision

One class loader per approved pack. It asks the game first, then companion packs named in the pack's own needs, then its own files. Old names are replaced only in pack classes.

## Consequences

Packs that use each other's classes need a declared or detected link: KMExtend and UFPack.
