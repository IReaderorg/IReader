# Consolidated Single-Project Supabase Setup

IReader previously split tables across 7 separate Supabase projects (Auth, Reading, Library, Book Reviews, Chapter Reviews, Badges, Analytics). Running a single consolidated Supabase project eliminates cross-project auth/JWT drift, enables relational foreign keys, and reduces client connections from 7 `SupabaseClient` pools down to **1 shared instance**.

## Client Configuration (Single Project)
Set only two credentials in `local.properties` or CI secrets:
```properties
supabase.url=https://<your-project-ref>.supabase.co
supabase.anon.key=<your-anon-key>
```
(or env vars `SUPABASE_URL` and `SUPABASE_ANON_KEY`).

`MultiSupabaseClientProvider` automatically deduplicates clients by `(url, apiKey)`, so all 7 logical endpoints (`authClient`, `readingClient`, `libraryClient`, `bookReviewsClient`, `chapterReviewsClient`, `badgesClient`, `analyticsClient`) share **one** `SupabaseClient` and **one** authenticated session.

Legacy per-project keys (`supabase.auth.url`, `supabase.library.url`, etc.) remain supported as optional overrides.

## Database Bootstrap Order
Run the existing schema files in your single Supabase SQL Editor (or via `psql`) in this order:
1. `supabase/split/schema_1_auth.sql`
2. `supabase/split/schema_2_reading.sql`
3. `supabase/split/schema_3_library.sql`
4. `supabase/split/schema_4_book_reviews.sql`
5. `supabase/split/schema_5_chapter_reviews.sql`
6. `supabase/split/schema_6_badges.sql`
7. `supabase/split/schema_7_analytics.sql`
8. `supabase/split/schema_8_quotes.sql`
9. `supabase/split/schema_9_community_source.sql`
10. `supabase/split/schema_10_glossary.sql`
11. `supabase/split/schema_11_character_art.sql`
12. `supabase/split/schema_12_plugin_marketplace.sql`
13. `supabase/split/schema_13_plugin_social.sql`
14. `supabase/split/schema_14_plugin_analytics.sql`
15. `supabase/split/schema_15_plugin_reviews.sql`
16. Apply incremental migrations `supabase/migrations/001_*.sql` through `008_*.sql`.

Or execute the helper script `supabase/consolidated/apply_all_schemas.sh` against your `DATABASE_URL`.
