# IReader Community Proxy (Cloudflare Worker)

Replaces client-embedded `COMMUNITY_CLOUDFLARE_API_TOKEN`, `DISCORD_CHARACTER_ART_WEBHOOK_URL`, and `DISCORD_QUOTE_WEBHOOK_URL` with a thin server-side proxy bound directly to Cloudflare D1 and R2.

## Why
Embedding a Cloudflare API token or Discord webhook URL in `BuildConfig` exposes write-capable credentials to anyone who decompiles the APK or Desktop JAR. With this Worker:
- D1 and R2 are accessed via native Worker bindings (`env.DB`, `env.TRANSLATIONS_BUCKET`) — **no Cloudflare API token is ever shipped to clients**.
- Discord webhook URLs are stored as encrypted Worker secrets (`wrangler secret put`).
- Clients only ship a single public URL: `COMMUNITY_PROXY_URL=https://ireader-community-proxy.<your-subdomain>.workers.dev`.

## Deploy to the existing account

Run these commands from this directory with Node 24 and a Wrangler login for the configured account.

```sh
npm ci
node --test test/object-key.test.mjs
npm run typecheck
npm run deploy -- --keep-vars
curl https://ireader-community-proxy.ireaderorg.workers.dev/v1/health
```

The D1 database is `community-translations`. Its schema includes `book_cover`. The Worker reads translation files from `ireader-community-translations`. The similarly named R2 bucket `community-translations` is empty. Character art is stored separately.

Keep the Discord secrets on the Worker. Use `npx wrangler secret put` with the names listed in wrangler.toml when rotating them. Set `community.proxy.url` locally and the GitHub Actions secret `COMMUNITY_PROXY_URL` to `https://ireader-community-proxy.ireaderorg.workers.dev`. Leave direct Cloudflare credentials and Discord webhook URLs unset in client builds.

Health checks only test the handler. Verify a known translation via the hash and object routes after migrations. The current Worker accepts unauthenticated webhook submissions and translation writes by default.
