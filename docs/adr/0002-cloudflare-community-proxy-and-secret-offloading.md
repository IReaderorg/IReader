# ADR 0002: Cloudflare Worker Community Proxy & Client Secret Offloading

- **Status:** Accepted
- **Date:** 2026-12-16

## Context
Embedding Cloudflare D1/R2 API tokens or Discord webhook URLs inside client `BuildConfig` fields exposes privileged credentials to anyone decompiling the APK or desktop JAR.

## Decision
1. Introduce a thin Cloudflare Worker proxy (`cloudflare-worker/community-proxy/`) that holds D1 bindings, R2 bindings, and Discord webhook secrets exclusively on the server side.
2. Route client community translation, glossary, and Discord submission calls through `COMMUNITY_PROXY_URL`.
3. Enforce HTTPS-only connections for first-party domains in `android/src/main/res/xml/network_security_config.xml` and restrict user-installed CA trust to `<debug-overrides>`.

## Consequences
- Privileged write tokens never ship inside client binaries once `COMMUNITY_PROXY_URL` is deployed and legacy secrets are rotated.
- Server-side rate limiting and schema validation can evolve without requiring app updates.
