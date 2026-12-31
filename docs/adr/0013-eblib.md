# ADR-0013: EBLib

**Status:** Accepted. 31 December 2026

## Why

The mod crashes without it and never says so.

## Decision

Replace all nine classes with the game, Forge or Java. Nothing is bundled. See DEPENDENCY_CONSOLIDATION.md.

## Consequences

Addons that use EBLib's own event system must move to Forge events.
