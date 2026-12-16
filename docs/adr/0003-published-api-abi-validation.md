# ADR 0003: Binary Compatibility Validation & Explicit API Warnings for Published Libraries

- **Status:** Accepted
- **Date:** 2026-12-16

## Context
`:source-api` and `:plugin-api` are published Maven artifacts consumed by external novel source extensions and plugins. Accidental binary-breaking signature changes cause `NoSuchMethodError` or `AbstractMethodError` crashes at runtime for installed extensions.

## Decision
1. Enable Kotlin Gradle Plugin's built-in `abiValidation()` on `:source-api` and `:plugin-api`, checking committed `.api` dumps (`:source-api:checkKotlinAbi`, `:plugin-api:checkKotlinAbi`) on every PR and push.
2. Enable `explicitApiWarning()` on both modules so developers are warned before exposing unintended public declarations.

## Consequences
- Any public ABI change requires an explicit, reviewed diff to `source-api/api/` or `plugin-api/api/` via `updateKotlinAbi`.
- External extension authors get stable binary compatibility guarantees.
