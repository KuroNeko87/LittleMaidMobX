# ADR-0002: Own model framework

**Status:** Accepted. 31 December 2026

## Why

The mod must not depend on projects that may stop. ReBirth's Model Loader and LMLibrary solve the same problem.

## Decision

Write and maintain our own framework inside the one JAR. ReBirth is reference only: nothing is copied. LMLibrary is not copied without permission. 8.0.1.66 is the code base.

## Consequences

More work than using a finished loader. Full control, no licence question.
