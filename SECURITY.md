# Security Policy

## Reporting a Vulnerability

If you discover a security vulnerability in IReader, please **do not** open a public GitHub issue.

Instead, please report it privately via **GitHub Security Advisories** (`Security → Advisories → Report a vulnerability` on this repository).

Please include:
- A clear description of the vulnerability and its potential impact
- Steps to reproduce or a minimal proof of concept
- Affected platform(s) (Android, Desktop, iOS, or Cloudflare Worker proxy) and app version

We aim to acknowledge reports within 72 hours and coordinate a fix before public disclosure.

## Security Architecture Notes

- **Secrets & Backend Proxy**: Cloudflare D1/R2 credentials and Discord webhook URLs must be kept server-side in `cloudflare-worker/community-proxy` (`wrangler secret put`) rather than compiled into client binaries. Clients communicate exclusively via `COMMUNITY_PROXY_URL`.
- **Local Secret Storage**: Sensitive tokens on Android are encrypted at rest with AES-256-GCM backed by the Android Keystore (`AndroidKeystorePreferences`).
- **Supabase**: Only public `anon` keys protected by Row-Level Security (RLS) policies should ever be configured in client builds — never `service_role` keys.
