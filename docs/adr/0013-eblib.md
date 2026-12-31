# ADR-0013: EBLib

**Status:** Accepted. 31 December 2026

## Why

The mod crashes without it and never says so.

## Decision

Replace all nine classes with the game, Forge or Java. Nothing is bundled. See DEPENDENCY_CONSOLIDATION.md.

## Result (P2)

| EBLib | Now |
|---|---|
| `FileClassUtil` | `LoaderHelper` |
| `ConfigList` | `SettingsFile`, about 80 lines, reads the existing file |
| `VectorUtil` | `SightHelper` |
| `ItemUtil` | `ItemHelper.isHelmet` |
| `Pair`, `SinglePair` | A record inside `SoundRegistry` |
| `VEventBus` and annotations | `MinecraftForge.EVENT_BUS` |

## Consequences

Addons that use EBLib's own event system must move to Forge events.
