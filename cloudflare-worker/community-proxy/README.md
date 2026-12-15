# IReader Community Proxy (Cloudflare Worker)

Replaces client-embedded `COMMUNITY_CLOUDFLARE_API_TOKEN`, `DISCORD_CHARACTER_ART_WEBHOOK_URL`, and `DISCORD_QUOTE_WEBHOOK_URL` with a thin server-side proxy bound directly to Cloudflare D1 and R2.

## Why
Embedding a Cloudflare API token or Discord webhook URL in `BuildConfig` exposes write-capable credentials to anyone who decompiles the APK or Desktop JAR. With this Worker:
- D1 and R2 are accessed via native Worker bindings (`env.DB`, `env.TRANSLATIONS_BUCKET`) — **no Cloudflare API token is ever shipped to clients**.
- Discord webhook URLs are stored as encrypted Worker secrets (`wrangler secret put`).
- Clients only ship a single public URL: `COMMUNITY_PROXY_URL=https://ireader-community-proxy.<your-subdomain>.workers.dev`.

## Deploy
1. Update `database_id` and `bucket_name` in `wrangler.toml`.
2. Initialize the D1 schema:
   ```bash
   npx wrangler d1 execute ireader-community-translations --file=../../supabase/split/cloudflare_d1_schema.sql
   ```
3. Configure secrets:
   ```bash
   npx wrangler secret put DISCORD_CHARACTER_ART_WEBHOOK_URL
   npx wrangler secret put DISCORD_QUOTE_WEBHOOK_URL
   npx wrangler secret put DISCORD_CRASH_WEBHOOK_URL
   ```
4. Deploy:
   ```bash
   npm install
   npm run deploy
   ```
5. In your CI / `local.properties`, set `community.proxy.url` (or `COMMUNITY_PROXY_URL`) and remove `COMMUNITY_CLOUDFLARE_API_TOKEN` & `DISCORD_*_WEBHOOK_URL` from client builds.
