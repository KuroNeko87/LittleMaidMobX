# ADR-0008: Speed and memory

**Status:** Proposed, needs measurements. 31 December 2026

## Why

All loaders create every model at start.

## Decision

Create a model when it is first shown. Keep the index by file hash. Draw only visible rows in browsers, with a limited number of previews.

## Consequences

The first look at a model may take a moment.
