#!/usr/bin/env bash
# Applies all split IReader Supabase schemas and migrations into a SINGLE consolidated Supabase project.
# Usage: DATABASE_URL="postgresql://postgres:...@db.<ref>.supabase.co:5432/postgres" ./apply_all_schemas.sh
set -euo pipefail

: "${DATABASE_URL:?Set DATABASE_URL to your single consolidated Supabase PostgreSQL connection string}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SUPABASE_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"

for schema in \
  schema_1_auth.sql \
  schema_2_reading.sql \
  schema_3_library.sql \
  schema_4_book_reviews.sql \
  schema_5_chapter_reviews.sql \
  schema_6_badges.sql \
  schema_7_analytics.sql \
  schema_8_quotes.sql \
  schema_9_community_source.sql \
  schema_10_glossary.sql \
  schema_11_character_art.sql \
  schema_12_plugin_marketplace.sql \
  schema_13_plugin_social.sql \
  schema_14_plugin_analytics.sql \
  schema_15_plugin_reviews.sql
do
  echo "Applying split/${schema}..."
  psql "$DATABASE_URL" -v ON_ERROR_STOP=1 -f "${SUPABASE_DIR}/split/${schema}"
done

for migration in "${SUPABASE_DIR}"/migrations/*.sql; do
  echo "Applying migration $(basename "$migration")..."
  psql "$DATABASE_URL" -v ON_ERROR_STOP=1 -f "$migration"
done

echo "Consolidated Supabase schema applied successfully."
