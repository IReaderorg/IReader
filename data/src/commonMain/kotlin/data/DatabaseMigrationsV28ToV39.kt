package data

import app.cash.sqldelight.db.SqlDriver
import data.MigrationLogger as Logger

/**
 * Migration from version 28 to version 29
 * Adds cached chapter counts and last_read_at columns to book table for fast library queries.
 * These columns are maintained by triggers on the chapter and history tables.
 */
internal fun DatabaseMigrations.migrateV28toV29(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(28, 29)
        
        // Check which columns already exist
        val columnsCheck = "PRAGMA table_info(book)"
        var hasCachedUnreadCount = false
        var hasCachedReadCount = false
        var hasCachedTotalChapters = false
        var hasLastReadAt = false
        
        driver.executeQuery(
            identifier = null,
            sql = columnsCheck,
            mapper = { cursor ->
                var result = cursor.next()
                while (result.value) {
                    val columnName = cursor.getString(1)
                    when (columnName) {
                        "cached_unread_count" -> hasCachedUnreadCount = true
                        "cached_read_count" -> hasCachedReadCount = true
                        "cached_total_chapters" -> hasCachedTotalChapters = true
                        "last_read_at" -> hasLastReadAt = true
                    }
                    result = cursor.next()
                }
                result
            },
            parameters = 0
        )
        
        // Add missing columns
        if (!hasCachedUnreadCount) {
            driver.execute(null, "ALTER TABLE book ADD COLUMN cached_unread_count INTEGER NOT NULL DEFAULT 0;", 0)
            Logger.logColumnAdded("book", "cached_unread_count")
        }
        
        if (!hasCachedReadCount) {
            driver.execute(null, "ALTER TABLE book ADD COLUMN cached_read_count INTEGER NOT NULL DEFAULT 0;", 0)
            Logger.logColumnAdded("book", "cached_read_count")
        }
        
        if (!hasCachedTotalChapters) {
            driver.execute(null, "ALTER TABLE book ADD COLUMN cached_total_chapters INTEGER NOT NULL DEFAULT 0;", 0)
            Logger.logColumnAdded("book", "cached_total_chapters")
        }
        
        if (!hasLastReadAt) {
            driver.execute(null, "ALTER TABLE book ADD COLUMN last_read_at INTEGER NOT NULL DEFAULT 0;", 0)
            Logger.logColumnAdded("book", "last_read_at")
        }
        
        // Create indexes for sorting by cached counts
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_book_favorite_unread ON book(favorite, cached_unread_count DESC) WHERE favorite = 1;", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_book_favorite_total_chapters ON book(favorite, cached_total_chapters DESC) WHERE favorite = 1;", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_book_favorite_last_read ON book(favorite, last_read_at DESC) WHERE favorite = 1;", 0)
        Logger.logIndexCreated("book cached count indexes")
        
        // Populate cached counts from existing chapter data
        Logger.logDebug("Populating cached chapter counts...")
        val populateCountsSql = """
            UPDATE book SET
                cached_total_chapters = COALESCE((SELECT COUNT(*) FROM chapter WHERE book_id = book._id), 0),
                cached_unread_count = COALESCE((SELECT COUNT(*) FROM chapter WHERE book_id = book._id AND read = 0), 0),
                cached_read_count = COALESCE((SELECT COUNT(*) FROM chapter WHERE book_id = book._id AND read = 1), 0)
            WHERE favorite = 1;
        """.trimIndent()
        driver.execute(null, populateCountsSql, 0)
        Logger.logDebug("Populated cached chapter counts")
        
        // Populate last_read_at from history table
        Logger.logDebug("Populating last_read_at from history...")
        val populateLastReadSql = """
            UPDATE book SET
                last_read_at = COALESCE(
                    (SELECT MAX(h.last_read) 
                     FROM history h 
                     JOIN chapter c ON h.chapter_id = c._id 
                     WHERE c.book_id = book._id), 
                    0
                )
            WHERE favorite = 1;
        """.trimIndent()
        driver.execute(null, populateLastReadSql, 0)
        Logger.logDebug("Populated last_read_at")
        
        // Create triggers to keep cached counts in sync
        Logger.logDebug("Creating triggers for cached counts...")
        
        // Trigger: After INSERT on chapter
        driver.execute(null, "DROP TRIGGER IF EXISTS trigger_chapter_insert_update_book_counts;", 0)
        val triggerInsertSql = """
            CREATE TRIGGER IF NOT EXISTS trigger_chapter_insert_update_book_counts
            AFTER INSERT ON chapter
            BEGIN
                UPDATE book SET
                    cached_total_chapters = (SELECT COUNT(*) FROM chapter WHERE book_id = NEW.book_id),
                    cached_unread_count = (SELECT COUNT(*) FROM chapter WHERE book_id = NEW.book_id AND read = 0),
                    cached_read_count = (SELECT COUNT(*) FROM chapter WHERE book_id = NEW.book_id AND read = 1)
                WHERE _id = NEW.book_id;
            END;
        """.trimIndent()
        driver.execute(null, triggerInsertSql, 0)
        
        // Trigger: After UPDATE on chapter read status
        driver.execute(null, "DROP TRIGGER IF EXISTS trigger_chapter_update_read_status;", 0)
        val triggerUpdateSql = """
            CREATE TRIGGER IF NOT EXISTS trigger_chapter_update_read_status
            AFTER UPDATE OF read ON chapter
            BEGIN
                UPDATE book SET
                    cached_unread_count = (SELECT COUNT(*) FROM chapter WHERE book_id = NEW.book_id AND read = 0),
                    cached_read_count = (SELECT COUNT(*) FROM chapter WHERE book_id = NEW.book_id AND read = 1),
                    last_read_at = CASE WHEN NEW.read = 1 THEN strftime('%s', 'now') * 1000 ELSE last_read_at END
                WHERE _id = NEW.book_id;
            END;
        """.trimIndent()
        driver.execute(null, triggerUpdateSql, 0)
        
        // Trigger: After DELETE on chapter
        driver.execute(null, "DROP TRIGGER IF EXISTS trigger_chapter_delete_update_book_counts;", 0)
        val triggerDeleteSql = """
            CREATE TRIGGER IF NOT EXISTS trigger_chapter_delete_update_book_counts
            AFTER DELETE ON chapter
            BEGIN
                UPDATE book SET
                    cached_total_chapters = (SELECT COUNT(*) FROM chapter WHERE book_id = OLD.book_id),
                    cached_unread_count = (SELECT COUNT(*) FROM chapter WHERE book_id = OLD.book_id AND read = 0),
                    cached_read_count = (SELECT COUNT(*) FROM chapter WHERE book_id = OLD.book_id AND read = 1)
                WHERE _id = OLD.book_id;
            END;
        """.trimIndent()
        driver.execute(null, triggerDeleteSql, 0)
        
        // Trigger: After INSERT on history (when user reads a chapter)
        driver.execute(null, "DROP TRIGGER IF EXISTS trigger_history_insert_update_book_last_read;", 0)
        val triggerHistoryInsertSql = """
            CREATE TRIGGER IF NOT EXISTS trigger_history_insert_update_book_last_read
            AFTER INSERT ON history
            BEGIN
                UPDATE book SET
                    last_read_at = NEW.last_read
                WHERE _id = (SELECT book_id FROM chapter WHERE _id = NEW.chapter_id)
                AND NEW.last_read > last_read_at;
            END;
        """.trimIndent()
        driver.execute(null, triggerHistoryInsertSql, 0)
        
        // Trigger: After UPDATE on history (when user continues reading)
        driver.execute(null, "DROP TRIGGER IF EXISTS trigger_history_update_update_book_last_read;", 0)
        val triggerHistoryUpdateSql = """
            CREATE TRIGGER IF NOT EXISTS trigger_history_update_update_book_last_read
            AFTER UPDATE OF last_read ON history
            BEGIN
                UPDATE book SET
                    last_read_at = NEW.last_read
                WHERE _id = (SELECT book_id FROM chapter WHERE _id = NEW.chapter_id)
                AND NEW.last_read > last_read_at;
            END;
        """.trimIndent()
        driver.execute(null, triggerHistoryUpdateSql, 0)
        
        Logger.logDebug("Created triggers for cached counts")
        
        Logger.logMigrationSuccess(29)
        
    } catch (e: Exception) {
        Logger.logMigrationError(29, e)
    }
}

/**
 * Migration from version 29 to version 30
 * Adds track table for external tracking services (AniList, MAL, Kitsu, etc.)
 */
internal fun DatabaseMigrations.migrateV29toV30(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(29, 30)
        
        // Create track table
        val createTrackTableSql = """
            CREATE TABLE IF NOT EXISTS track (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                manga_id INTEGER NOT NULL,
                site_id INTEGER NOT NULL,
                entry_id INTEGER NOT NULL DEFAULT 0,
                media_id INTEGER NOT NULL DEFAULT 0,
                media_url TEXT NOT NULL DEFAULT '',
                title TEXT NOT NULL DEFAULT '',
                last_read REAL NOT NULL DEFAULT 0,
                total_chapters INTEGER NOT NULL DEFAULT 0,
                score REAL NOT NULL DEFAULT 0,
                status INTEGER NOT NULL DEFAULT 1,
                start_read_time INTEGER NOT NULL DEFAULT 0,
                end_read_time INTEGER NOT NULL DEFAULT 0,
                UNIQUE(manga_id, site_id)
            );
        """.trimIndent()
        
        driver.execute(null, createTrackTableSql, 0)
        Logger.logTableCreated("track")
        
        // Create indexes
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_track_manga_id ON track(manga_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_track_site_id ON track(site_id);", 0)
        Logger.logIndexCreated("track indexes")
        
        Logger.logMigrationSuccess(30)
        
    } catch (e: Exception) {
        Logger.logMigrationError(30, e)
    }
}

/**
 * Migration from version 30 to version 31
 * Adds explore_book table for temporary storage of browsed books
 * This table has a fixed size limit and auto-cleans old entries
 * Books are promoted to the main 'book' table when favorited or viewed in detail
 */
internal fun DatabaseMigrations.migrateV30toV31(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(30, 31)
        
        // Create explore_book table
        val createExploreBookTableSql = """
            CREATE TABLE IF NOT EXISTS explore_book(
                _id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                source_id INTEGER NOT NULL,
                url TEXT NOT NULL,
                title TEXT NOT NULL,
                author TEXT,
                description TEXT,
                genre TEXT,
                status INTEGER NOT NULL DEFAULT 0,
                cover TEXT,
                date_added INTEGER NOT NULL,
                UNIQUE(url, source_id)
            );
        """.trimIndent()
        
        driver.execute(null, createExploreBookTableSql, 0)
        Logger.logTableCreated("explore_book")
        
        // Create indexes
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_explore_book_source ON explore_book(source_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_explore_book_date ON explore_book(date_added ASC);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_explore_book_url ON explore_book(url, source_id);", 0)
        Logger.logIndexCreated("explore_book indexes")
        
        Logger.logMigrationSuccess(31)
        
    } catch (e: Exception) {
        Logger.logMigrationError(31, e)
    }
}

/**
 * Migration from version 31 to version 32
 * No-op migration to handle database version mismatch from previous builds
 */
internal fun DatabaseMigrations.migrateV31toV32(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(31, 32)
        // No schema changes - this migration exists to handle version mismatch
        Logger.logMigrationSuccess(32)
    } catch (e: Exception) {
        Logger.logMigrationError(32, e)
    }
}

/**
 * Migration from version 32 to version 33
 * Adds chapter_page column to book table for paginated chapter loading
 */
internal fun DatabaseMigrations.migrateV32toV33(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(32, 33)
        
        // Check if chapter_page column already exists
        val columnsCheck = "PRAGMA table_info(book)"
        var hasChapterPageColumn = false
        
        driver.executeQuery(
            identifier = null,
            sql = columnsCheck,
            mapper = { cursor ->
                var result = cursor.next()
                while (result.value) {
                    val columnName = cursor.getString(1)
                    if (columnName == "chapter_page") {
                        hasChapterPageColumn = true
                    }
                    result = cursor.next()
                }
                result
            },
            parameters = 0
        )
        
        // Add chapter_page column if it doesn't exist
        if (!hasChapterPageColumn) {
            driver.execute(null, "ALTER TABLE book ADD COLUMN chapter_page INTEGER NOT NULL DEFAULT 1;", 0)
            Logger.logColumnAdded("book", "chapter_page")
        }
        
        Logger.logMigrationSuccess(33)
        
    } catch (e: Exception) {
        Logger.logMigrationError(33, e)
        // Don't throw - allow the app to continue even if migration fails
    }
}

/**
 * Migration from version 33 to version 34
 * Adds category_auto_rules table for automatic categorization of books
 * based on genre or source
 */
internal fun DatabaseMigrations.migrateV33toV34(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(33, 34)
        
        // Create category_auto_rules table
        val createCategoryAutoRulesTableSql = """
            CREATE TABLE IF NOT EXISTS category_auto_rules(
                _id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                category_id INTEGER NOT NULL,
                rule_type TEXT NOT NULL,
                value TEXT NOT NULL,
                is_enabled INTEGER NOT NULL DEFAULT 1,
                FOREIGN KEY(category_id) REFERENCES categories (_id)
                ON DELETE CASCADE
            );
        """.trimIndent()
        
        driver.execute(null, createCategoryAutoRulesTableSql, 0)
        Logger.logTableCreated("category_auto_rules")
        
        // Create indexes
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_category_auto_rules_category_id ON category_auto_rules(category_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_category_auto_rules_type ON category_auto_rules(rule_type);", 0)
        Logger.logIndexCreated("category_auto_rules indexes")
        
        Logger.logMigrationSuccess(34)
        
    } catch (e: Exception) {
        Logger.logMigrationError(34, e)
        // Don't throw - allow the app to continue even if migration fails
    }
}

/**
 * Migration from version 34 to 35
 * Adds local_quote and quote_context tables for Quote Copy Mode feature
 */
internal fun DatabaseMigrations.migrateV34toV35(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(34, 35)
        
        // Create local_quote table
        val createLocalQuoteTableSql = """
            CREATE TABLE IF NOT EXISTS local_quote (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                text TEXT NOT NULL,
                book_id INTEGER NOT NULL,
                book_title TEXT NOT NULL,
                chapter_title TEXT NOT NULL,
                chapter_number INTEGER,
                author TEXT,
                created_at INTEGER NOT NULL,
                has_context_backup INTEGER NOT NULL DEFAULT 0
            );
        """.trimIndent()
        
        driver.execute(null, createLocalQuoteTableSql, 0)
        Logger.logTableCreated("local_quote")
        
        // Create indexes for local_quote
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_local_quote_book_id ON local_quote(book_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_local_quote_created_at ON local_quote(created_at DESC);", 0)
        Logger.logIndexCreated("local_quote indexes")
        
        // Create quote_context table
        val createQuoteContextTableSql = """
            CREATE TABLE IF NOT EXISTS quote_context (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                quote_id INTEGER NOT NULL,
                chapter_id INTEGER NOT NULL,
                chapter_title TEXT NOT NULL,
                content TEXT NOT NULL,
                FOREIGN KEY (quote_id) REFERENCES local_quote(id) ON DELETE CASCADE
            );
        """.trimIndent()
        
        driver.execute(null, createQuoteContextTableSql, 0)
        Logger.logTableCreated("quote_context")
        
        // Create index for quote_context
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_quote_context_quote_id ON quote_context(quote_id);", 0)
        Logger.logIndexCreated("quote_context indexes")
        
        Logger.logMigrationSuccess(35)
        
    } catch (e: Exception) {
        Logger.logMigrationError(35, e)
        // Don't throw - allow the app to continue even if migration fails
    }
}

/**
 * Migration from version 35 to version 36
 * Adds unique constraint on (book_id, url) to chapter table to prevent duplicate chapters
 * when fetching from remote sources.
 */
internal fun DatabaseMigrations.migrateV35toV36(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(35, 36)
        
        // First, remove any duplicate chapters that may exist (keep the one with lowest _id)
        // This is necessary before adding the unique constraint
        driver.execute(null, """
            DELETE FROM chapter
            WHERE _id NOT IN (
                SELECT MIN(_id)
                FROM chapter
                GROUP BY book_id, url
            );
        """.trimIndent(), 0)
        Logger.logDebug("Removed duplicate chapters before adding unique constraint")
        
        // Create unique index on (book_id, url) to prevent duplicate chapters
        driver.execute(null, """
            CREATE UNIQUE INDEX IF NOT EXISTS idx_chapter_book_url_unique
            ON chapter(book_id, url);
        """.trimIndent(), 0)
        Logger.logIndexCreated("idx_chapter_book_url_unique")
        
        Logger.logMigrationSuccess(36)
        
    } catch (e: Exception) {
        Logger.logMigrationError(36, e)
        // Don't throw - allow the app to continue even if migration fails
    }
}

/**
 * Migration from version 36 to version 37
 * Adds sync-related tables for Local WiFi Book Sync feature:
 * - sync_metadata: Device sync metadata
 * - trusted_devices: Paired/trusted devices
 * - sync_log: Sync operation history
 */
internal fun DatabaseMigrations.migrateV36toV37(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(36, 37)
        
        // Create sync_metadata table
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS sync_metadata(
                device_id TEXT NOT NULL PRIMARY KEY,
                device_name TEXT NOT NULL,
                device_type TEXT NOT NULL,
                last_sync_time INTEGER NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("sync_metadata")
        
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_sync_metadata_device_id ON sync_metadata(device_id);", 0)
        Logger.logIndexCreated("idx_sync_metadata_device_id")
        
        // Create trusted_devices table
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS trusted_devices(
                device_id TEXT NOT NULL PRIMARY KEY,
                device_name TEXT NOT NULL,
                paired_at INTEGER NOT NULL,
                expires_at INTEGER NOT NULL,
                is_active INTEGER NOT NULL DEFAULT 1
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("trusted_devices")
        
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_trusted_devices_device_id ON trusted_devices(device_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_trusted_devices_expires_at ON trusted_devices(expires_at);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_trusted_devices_is_active ON trusted_devices(is_active) WHERE is_active = 1;", 0)
        Logger.logIndexCreated("trusted_devices indexes")
        
        // Create sync_log table
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS sync_log(
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                sync_id TEXT NOT NULL,
                device_id TEXT NOT NULL,
                status TEXT NOT NULL,
                items_synced INTEGER NOT NULL,
                duration INTEGER NOT NULL,
                error_message TEXT,
                timestamp INTEGER NOT NULL
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("sync_log")
        
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_sync_log_device_id ON sync_log(device_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_sync_log_timestamp ON sync_log(timestamp DESC);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_sync_log_sync_id ON sync_log(sync_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_sync_log_status ON sync_log(status);", 0)
        Logger.logIndexCreated("sync_log indexes")
        
        Logger.logMigrationSuccess(37)
        
    } catch (e: Exception) {
        Logger.logMigrationError(37, e)
        // Don't throw - allow the app to continue even if migration fails
    }
}

/**
 * Migration from version 37 to version 38
 * Adds text_replacement table for find-and-replace functionality
 */
internal fun DatabaseMigrations.migrateV37toV38(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(37, 38)
        
        // Create text_replacement table
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS text_replacement(
                _id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                book_id INTEGER,
                name TEXT NOT NULL,
                find_text TEXT NOT NULL,
                replace_text TEXT NOT NULL,
                description TEXT,
                enabled INTEGER NOT NULL DEFAULT 1,
                case_sensitive INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                FOREIGN KEY(book_id) REFERENCES book (_id) ON DELETE CASCADE
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("text_replacement")
        
        // Create indexes for better performance
        driver.execute(null, "CREATE INDEX IF NOT EXISTS text_replacement_book_id_index ON text_replacement(book_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS text_replacement_enabled_index ON text_replacement(enabled);", 0)
        Logger.logIndexCreated("text_replacement indexes")
        
        Logger.logMigrationSuccess(38)
        
    } catch (e: Exception) {
        Logger.logMigrationError(38, e)
        // Don't throw - allow the app to continue even if migration fails
    }
}

/**
 * Migration from version 38 to version 39
 * Deduplicates book/category assignments created by repeated backup restores and
 * adds a unique index so a pair can never be inserted twice again.
 */
internal fun DatabaseMigrations.migrateV38toV39(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(38, 39)

        // Keep the oldest row for each (book, category) pair, exactly like the
        // chapter de-duplication in migrateV35toV36.
        driver.execute(null, """
            DELETE FROM bookcategories
            WHERE _id NOT IN (
                SELECT MIN(_id)
                FROM bookcategories
                GROUP BY book_id, category_id
            );
        """.trimIndent(), 0)
        Logger.logDebug("Removed duplicate book category assignments before adding unique constraint")

        driver.execute(null, """
            CREATE UNIQUE INDEX IF NOT EXISTS idx_bookcategories_book_category_unique
            ON bookcategories(book_id, category_id);
        """.trimIndent(), 0)
        Logger.logIndexCreated("idx_bookcategories_book_category_unique")

        Logger.logMigrationSuccess(39)
    } catch (e: Exception) {
        Logger.logMigrationError(39, e)
        // Don't throw - allow the app to continue even if migration fails
    }
}

