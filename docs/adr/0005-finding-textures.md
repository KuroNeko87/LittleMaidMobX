# ADR-0005: Finding textures

**Status:** Accepted. 31 December 2026

## Why

1.11 and later want lower-case names. 3,245 of 3,252 textures in the test collection have capitals.

## Decision

A virtual resource pack looks names up without regard to case. It reads from the archive directly. Files are never changed.

## Consequences

If two files differ only in case, the first one wins and the report says so.
