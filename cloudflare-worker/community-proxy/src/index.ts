/**
 * IReader Community Proxy Worker
 *
 * Moves Cloudflare D1/R2 credentials and Discord webhook URLs completely off the client.
 * Clients call this Worker over HTTPS (`COMMUNITY_PROXY_URL`) with zero embedded secrets.
 *
 * Routes:
 *   GET  /v1/health
 *   GET  /v1/translations/hash?contentHash=&targetLanguage=&engineId=
 *   GET  /v1/translations/book?bookHash=&chapterNumber=&targetLanguage=
 *   GET  /v1/translations/object/<key>
 *   PUT  /v1/translations/object/<key>
 *   POST /v1/translations/metadata
 *   POST /v1/translations/:id/download
 *   POST /v1/translations/:id/rate
 *   POST /v1/webhooks/discord
 */

export interface Env {
  DB: D1Database;
  TRANSLATIONS_BUCKET: R2Bucket;
  DISCORD_CHARACTER_ART_WEBHOOK_URL?: string;
  DISCORD_QUOTE_WEBHOOK_URL?: string;
  DISCORD_CRASH_WEBHOOK_URL?: string;
  PROXY_SHARED_APP_KEY?: string;
}

const MAX_UPLOAD_BYTES = 10 * 1024 * 1024; // 10 MB cap per compressed chapter
const CORS_HEADERS: Record<string, string> = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET, POST, PUT, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type, Authorization, X-IReader-App",
};

function jsonResponse(body: unknown, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...CORS_HEADERS, "Content-Type": "application/json" },
  });
}

function sanitizeObjectKey(raw: string): string | null {
  const decoded = decodeURIComponent(raw).replace(/^\/+/, "");
  if (!decoded || decoded.includes("..") || decoded.length > 512) return null;
  if (!/^[a-zA-Z0-9._/\-]+$/.test(decoded)) return null;
  return decoded;
}

function isAuthorizedWrite(request: Request, env: Env): boolean {
  if (!env.PROXY_SHARED_APP_KEY) return true;
  const header = request.headers.get("X-IReader-App");
  return header === env.PROXY_SHARED_APP_KEY;
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: CORS_HEADERS });
    }

    const url = new URL(request.url);
    const path = url.pathname;

    try {
      if (path === "/v1/health" && request.method === "GET") {
        return jsonResponse({ ok: true, service: "ireader-community-proxy" });
      }

      // ---- D1 Translation Lookups (strictly parameterized, no client SQL) ----

      if (path === "/v1/translations/hash" && request.method === "GET") {
        const contentHash = url.searchParams.get("contentHash")?.trim();
        const targetLanguage = url.searchParams.get("targetLanguage")?.trim();
        const engineId = url.searchParams.get("engineId")?.trim();
        if (!contentHash || !targetLanguage || !engineId) {
          return jsonResponse({ error: "Missing contentHash, targetLanguage, or engineId" }, 400);
        }

        const row = await env.DB.prepare(
          `SELECT * FROM translations
           WHERE content_hash = ? AND target_language = ? AND engine_id = ?
           ORDER BY rating DESC, download_count DESC
           LIMIT 1`,
        )
          .bind(contentHash, targetLanguage, engineId)
          .first();

        return jsonResponse({ result: row ?? null });
      }

      if (path === "/v1/translations/book" && request.method === "GET") {
        const bookHash = url.searchParams.get("bookHash")?.trim();
        const targetLanguage = url.searchParams.get("targetLanguage")?.trim();
        const chapterNumber = url.searchParams.get("chapterNumber")?.trim();
        if (!bookHash) {
          return jsonResponse({ error: "Missing bookHash" }, 400);
        }

        let stmt: D1PreparedStatement;
        if (chapterNumber && targetLanguage) {
          stmt = env.DB.prepare(
            `SELECT * FROM translations
             WHERE book_hash = ? AND chapter_number = ? AND target_language = ?
             ORDER BY rating DESC, download_count DESC
             LIMIT 50`,
          ).bind(bookHash, Number(chapterNumber), targetLanguage);
        } else if (targetLanguage) {
          stmt = env.DB.prepare(
            `SELECT * FROM translations
             WHERE book_hash = ? AND target_language = ?
             ORDER BY chapter_number ASC, rating DESC
             LIMIT 200`,
          ).bind(bookHash, targetLanguage);
        } else {
          stmt = env.DB.prepare(
            `SELECT * FROM translations
             WHERE book_hash = ?
             ORDER BY chapter_number ASC, rating DESC
             LIMIT 200`,
          ).bind(bookHash);
        }

        const { results } = await stmt.all();
        return jsonResponse({ results: results ?? [] });
      }

      if (path === "/v1/translations/metadata" && request.method === "POST") {
        if (!isAuthorizedWrite(request, env)) {
          return jsonResponse({ error: "Unauthorized" }, 401);
        }
        const m = (await request.json()) as Record<string, unknown>;
        const now = Date.now();
        await env.DB.prepare(
          `INSERT OR REPLACE INTO translations (
            id, content_hash, book_hash, book_title, book_author, book_cover,
            chapter_name, chapter_number, source_language, target_language, engine_id,
            r2_object_key, original_size, compressed_size, compression_ratio,
            contributor_id, contributor_name, rating, rating_count, download_count,
            created_at, updated_at
          ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
        )
          .bind(
            String(m.id ?? crypto.randomUUID()),
            String(m.contentHash ?? ""),
            String(m.bookHash ?? ""),
            String(m.bookTitle ?? ""),
            String(m.bookAuthor ?? ""),
            String(m.bookCover ?? ""),
            String(m.chapterName ?? ""),
            Number(m.chapterNumber ?? -1),
            String(m.sourceLanguage ?? ""),
            String(m.targetLanguage ?? ""),
            String(m.engineId ?? ""),
            String(m.r2ObjectKey ?? ""),
            Number(m.originalSize ?? 0),
            Number(m.compressedSize ?? 0),
            Number(m.compressionRatio ?? 1),
            String(m.contributorId ?? ""),
            String(m.contributorName ?? ""),
            Number(m.rating ?? 0),
            Number(m.ratingCount ?? 0),
            Number(m.downloadCount ?? 0),
            Number(m.createdAt ?? now),
            now,
          )
          .run();

        return jsonResponse({ ok: true }, 201);
      }

      const downloadMatch = path.match(/^\/v1\/translations\/([^/]+)\/download$/);
      if (downloadMatch && request.method === "POST") {
        await env.DB.prepare(
          `UPDATE translations SET download_count = download_count + 1, updated_at = ? WHERE id = ?`,
        )
          .bind(Date.now(), decodeURIComponent(downloadMatch[1]))
          .run();
        return jsonResponse({ ok: true });
      }

      // ---- R2 Object Storage (server-side R2 binding, zero client token) ----

      if (path.startsWith("/v1/translations/object/")) {
        const key = sanitizeObjectKey(path.slice("/v1/translations/object/".length));
        if (!key) return jsonResponse({ error: "Invalid object key" }, 400);

        if (request.method === "GET") {
          const obj = await env.TRANSLATIONS_BUCKET.get(key);
          if (!obj) return jsonResponse({ error: "Not found" }, 404);
          return new Response(obj.body, {
            status: 200,
            headers: {
              ...CORS_HEADERS,
              "Content-Type": "application/octet-stream",
              "Cache-Control": "public, max-age=86400",
            },
          });
        }

        if (request.method === "PUT") {
          if (!isAuthorizedWrite(request, env)) {
            return jsonResponse({ error: "Unauthorized" }, 401);
          }
          const contentLength = Number(request.headers.get("Content-Length") ?? "0");
          if (contentLength > MAX_UPLOAD_BYTES) {
            return jsonResponse({ error: "Payload exceeds 10 MB limit" }, 413);
          }
          const body = await request.arrayBuffer();
          if (body.byteLength === 0 || body.byteLength > MAX_UPLOAD_BYTES) {
            return jsonResponse({ error: "Invalid upload payload size" }, 400);
          }
          await env.TRANSLATIONS_BUCKET.put(key, body, {
            httpMetadata: { contentType: "application/octet-stream" },
          });
          return jsonResponse({ ok: true, objectKey: key }, 201);
        }
      }

      // ---- Discord Webhook Proxy (webhook URLs live strictly in Worker secrets) ----

      if (path === "/v1/webhooks/discord" && request.method === "POST") {
        const payload = (await request.json()) as {
          type?: "character_art" | "quote" | "crash_report" | "share";
          content?: string;
          username?: string;
          embeds?: unknown[];
          fileBase64?: string;
          fileName?: string;
          fileMimeType?: string;
        };

        const targetWebhook =
          payload.type === "character_art"
            ? env.DISCORD_CHARACTER_ART_WEBHOOK_URL
            : payload.type === "crash_report"
              ? env.DISCORD_CRASH_WEBHOOK_URL
              : env.DISCORD_QUOTE_WEBHOOK_URL;

        if (!targetWebhook) {
          return jsonResponse({ error: `Webhook not configured for type '${payload.type ?? "quote"}'` }, 503);
        }

        const forwardBody = {
          username: (payload.username ?? "IReader").slice(0, 80),
          content: payload.content ? payload.content.slice(0, 2000) : undefined,
          embeds: Array.isArray(payload.embeds) ? payload.embeds.slice(0, 4) : undefined,
        };

        let discordRes: Response;
        if (payload.fileBase64) {
          if (payload.fileBase64.length > MAX_UPLOAD_BYTES) {
            return jsonResponse({ error: "Attachment exceeds size limit" }, 413);
          }
          const binary = atob(payload.fileBase64);
          const bytes = new Uint8Array(binary.length);
          for (let i = 0; i < binary.length; i++) {
            bytes[i] = binary.charCodeAt(i);
          }
          const safeName = (payload.fileName ?? "attachment.png").replace(/[^a-zA-Z0-9._\-]/g, "_").slice(0, 100);
          const mimeType = payload.fileMimeType ?? (safeName.endsWith(".jpg") ? "image/jpeg" : "image/png");
          const form = new FormData();
          form.append("payload_json", JSON.stringify(forwardBody));
          form.append("file", new Blob([bytes], { type: mimeType }), safeName);

          discordRes = await fetch(targetWebhook, {
            method: "POST",
            body: form,
          });
        } else {
          discordRes = await fetch(targetWebhook, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(forwardBody),
          });
        }

        if (!discordRes.ok) {
          return jsonResponse({ error: `Discord rejected webhook (${discordRes.status})` }, 502);
        }
        return jsonResponse({ ok: true });
      }

      return jsonResponse({ error: "Not found" }, 404);
    } catch (err) {
      return jsonResponse(
        { error: err instanceof Error ? err.message : "Internal Worker error" },
        500,
      );
    }
  },
};
