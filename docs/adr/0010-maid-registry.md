# ADR-0010: Maid registry

**Status:** Accepted in principle. 31 December 2026

## Why

Players cannot tell a lost maid from one far away.

## Decision

World data keyed by her UUID. It never loads chunks and never deletes by itself. See gui/MAID_MANAGER_ARCHITECTURE.md.

## Consequences

World data grows by a few KB per maid.
