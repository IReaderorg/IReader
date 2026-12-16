# ADR 0001: Clean Architecture Boundaries & Pure-Kotlin `DomainHttpClient` Port

- **Status:** Accepted
- **Date:** 2026-12-16

## Context
IReader targets Android, Desktop (JVM), and iOS with Clean Architecture (`:domain` → `:data` → `:presentation` / `:feature:*`). Previously, `:domain` and several `:feature:*` modules imported `io.ktor.*` directly, coupling business logic and UI ViewModels to a specific HTTP client implementation and complicating unit testing.

## Decision
1. Define a pure-Kotlin HTTP port (`ireader.domain.http.DomainHttpClient`) in `:domain` with zero Ktor dependencies.
2. Provide the Ktor implementation (`KtorDomainHttpClient`) in `:data` and a lightweight `FakeDomainHttpClient` for unit tests.
3. Enforce module boundaries at build time via the `checkArchitecture` Gradle task in `IReaderBaseConventionPlugin`:
   - `:domain` and `:domain-models` must never depend on Compose UI or `io.ktor:*`.
   - `:presentation` and `:feature:*` `commonMain` must never depend on `:data` or `io.ktor:*`.
   - No module may depend on `material-icons-extended` (use `:core-icons`).

## Consequences
- `:domain` and all 11 `:feature:*` modules have zero Ktor dependencies and can be tested deterministically with pure fakes.
- Any accidental architectural regression fails CI immediately in `checkArchitecture`.
