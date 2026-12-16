# ADR 0004: SQLDelight Compile-Time Migration Verification

- **Status:** Accepted
- **Date:** 2026-12-16

## Context
`data/build.gradle.kts` previously set `verifyMigrations = false`, allowing broken `.sqm` syntax and migration numbering gaps (such as missing `34.sqm`) to go undetected until runtime on user devices.

## Decision
1. Maintain a verified schema snapshot (`data/src/commonMain/sqldelight/databases/39.db`) and contiguous migration numbering (`34.sqm` no-op placeholder preserving existing version numbers).
2. Enable `verifyMigrations = true` in `data/build.gradle.kts`.
3. Run `:data:verifyCommonMainDatabaseMigration` in CI (`Check.yaml` and `build_pull_request.yml`).

## Consequences
- Future schema migrations are verified against the live SQLite dialect at compile time before merging.
