package data

import app.cash.sqldelight.db.SqlDriver
import data.MigrationLogger as Logger

/**
 * Migration from version 1 to version 2
 * Adds progress tracking to history table
 * 
 * For SQLDelight migrations, we need to:
 * 1. Create a new table with the desired schema
 * 2. Copy data from the old table to the new one
 * 3. Drop the old table
 * 4. Rename the new table to the original name
 */
internal fun DatabaseMigrations.migrateV1toV2(driver: SqlDriver) {
    // This migration is now handled by the SQLDelight migration file (1.sqm)
    // SQLDelight will apply the SQL statements in that file directly
    // No additional SQL execution is needed here
}

/**
 * Migration from version 2 to version 3
 * Adds translation and glossary tables
 * This migration applies the SQL from 2.sqm migration file
 */
internal fun DatabaseMigrations.migrateV2toV3(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(2, 3)
        
        // Create translated_chapter table
        val createTranslatedChapterSql = """
            CREATE TABLE IF NOT EXISTS translated_chapter(
                _id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                chapter_id INTEGER NOT NULL,
                book_id INTEGER NOT NULL,
                source_language TEXT NOT NULL,
                target_language TEXT NOT NULL,
                translator_engine_id INTEGER NOT NULL,
                translated_content TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                FOREIGN KEY(chapter_id) REFERENCES chapter (_id) ON DELETE CASCADE,
                FOREIGN KEY(book_id) REFERENCES book (_id) ON DELETE CASCADE,
                UNIQUE(chapter_id, target_language, translator_engine_id)
            );
        """.trimIndent()
        
        driver.execute(null, createTranslatedChapterSql, 0)
        Logger.logTableCreated("translated_chapter")
        
        // Create indices for translated_chapter
        driver.execute(null, "CREATE INDEX IF NOT EXISTS translated_chapter_chapter_id_index ON translated_chapter(chapter_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS translated_chapter_book_id_index ON translated_chapter(book_id);", 0)
        Logger.logIndexCreated("translated_chapter indexes")
        
        // Create glossary table
        val createGlossarySql = """
            CREATE TABLE IF NOT EXISTS glossary(
                _id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                book_id INTEGER NOT NULL,
                source_term TEXT NOT NULL,
                target_term TEXT NOT NULL,
                term_type TEXT NOT NULL,
                notes TEXT,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                FOREIGN KEY(book_id) REFERENCES book (_id) ON DELETE CASCADE,
                UNIQUE(book_id, source_term)
            );
        """.trimIndent()
        
        driver.execute(null, createGlossarySql, 0)
        Logger.logTableCreated("glossary")
        
        // Create indices for glossary
        driver.execute(null, "CREATE INDEX IF NOT EXISTS glossary_book_id_index ON glossary(book_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS glossary_source_term_index ON glossary(source_term);", 0)
        Logger.logIndexCreated("glossary indexes")
        
        Logger.logMigrationSuccess(3)
        
    } catch (e: Exception) {
        Logger.logMigrationError(3, e)
        // Don't throw - the tables might already exist which is fine
    }
}

/**
 * Migration from version 3 to version 4
 * Creates reading_statistics table for tracking reading progress
 */
internal fun DatabaseMigrations.migrateV3toV4(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(3, 4)
        
        // Check if columns already exist
        val columnsCheck = "PRAGMA table_info(book)"
        var hasPinnedColumn = false
        var hasPinnedOrderColumn = false
        var hasArchivedColumn = false
        
        driver.executeQuery(
            identifier = null,
            sql = columnsCheck,
            mapper = { cursor ->
                var result = cursor.next()
                while (result.value) {
                    val columnName = cursor.getString(1)
                    when (columnName) {
                        "is_pinned" -> hasPinnedColumn = true
                        "pinned_order" -> hasPinnedOrderColumn = true
                        "is_archived" -> hasArchivedColumn = true
                    }
                    result = cursor.next()
                }
                result
            },
            parameters = 0
        )
        
        // Add missing columns
        if (!hasPinnedColumn) {
            driver.execute(null, "ALTER TABLE book ADD COLUMN is_pinned INTEGER NOT NULL DEFAULT 0;", 0)
            Logger.logColumnAdded("book", "is_pinned")
        }
        
        if (!hasPinnedOrderColumn) {
            driver.execute(null, "ALTER TABLE book ADD COLUMN pinned_order INTEGER NOT NULL DEFAULT 0;", 0)
            Logger.logColumnAdded("book", "pinned_order")
        }
        
        if (!hasArchivedColumn) {
            driver.execute(null, "ALTER TABLE book ADD COLUMN is_archived INTEGER NOT NULL DEFAULT 0;", 0)
            Logger.logColumnAdded("book", "is_archived")
        }

        // Create reading_statistics table
        val createReadingStatisticsSql = """
            CREATE TABLE IF NOT EXISTS reading_statistics(
                _id INTEGER NOT NULL PRIMARY KEY,
                total_chapters_read INTEGER NOT NULL DEFAULT 0,
                total_reading_time_minutes INTEGER NOT NULL DEFAULT 0,
                reading_streak INTEGER NOT NULL DEFAULT 0,
                last_read_date INTEGER,
                total_words_read INTEGER NOT NULL DEFAULT 0,
                books_completed INTEGER NOT NULL DEFAULT 0
            );
        """.trimIndent()
        
        driver.execute(null, createReadingStatisticsSql, 0)
        Logger.logTableCreated("reading_statistics")
        
        // Initialize with a single row
        val initializeStatisticsSql = """
            INSERT OR IGNORE INTO reading_statistics(_id, total_chapters_read, total_reading_time_minutes, reading_streak, last_read_date, total_words_read, books_completed)
            VALUES (1, 0, 0, 0, 0, 0, 0);
        """.trimIndent()
        
        driver.execute(null, initializeStatisticsSql, 0)
        Logger.logDebug("Initialized reading_statistics table")
        
        Logger.logMigrationSuccess(4)
        
    } catch (e: Exception) {
        Logger.logMigrationError(4, e)
        // Don't throw - the table might already exist which is fine
    }
}

/**
 * Migration from version 4 to version 5
 * Fixes sync_queue table and adds indexes for better performance
 */
internal fun DatabaseMigrations.migrateV4toV5(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(4, 5)
        
        // Drop and recreate sync_queue table to ensure clean state
        driver.execute(null, "DROP TABLE IF EXISTS sync_queue;", 0)
        Logger.logTableDropped("sync_queue")
        
        // Create sync_queue table with proper schema
        val createSyncQueueSql = """
            CREATE TABLE sync_queue (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                book_id TEXT NOT NULL,
                data TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                retry_count INTEGER DEFAULT 0
            );
        """.trimIndent()
        
        driver.execute(null, createSyncQueueSql, 0)
        Logger.logTableCreated("sync_queue")
        
        // Create indexes for better performance
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_sync_queue_timestamp ON sync_queue(timestamp ASC);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_sync_queue_book_id ON sync_queue(book_id);", 0)
        Logger.logIndexCreated("sync_queue indexes")
        
        Logger.logMigrationSuccess(5)
        
    } catch (e: Exception) {
        Logger.logMigrationError(5, e)
        // Don't throw - allow the app to continue even if migration fails
    }
}

/**
 * Migration from version 5 to version 6
 * Adds book and chapter review tables
 */
internal fun DatabaseMigrations.migrateV5toV6(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(5, 6)
        
        // Create book reviews table
        val createBookReviewSql = """
            CREATE TABLE IF NOT EXISTS bookReview (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                book_title TEXT NOT NULL,
                rating INTEGER NOT NULL CHECK (rating >= 1 AND rating <= 5),
                review_text TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                synced INTEGER NOT NULL DEFAULT 0,
                UNIQUE(book_title)
            );
        """.trimIndent()
        
        driver.execute(null, createBookReviewSql, 0)
        Logger.logTableCreated("bookReview")
        
        // Create indexes for book reviews
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_book_review_title ON bookReview(book_title);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_book_review_rating ON bookReview(rating DESC);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_book_review_synced ON bookReview(synced) WHERE synced = 0;", 0)
        Logger.logIndexCreated("bookReview indexes")
        
        // Create chapter reviews table
        val createChapterReviewSql = """
            CREATE TABLE IF NOT EXISTS chapterReview (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                book_title TEXT NOT NULL,
                chapter_name TEXT NOT NULL,
                rating INTEGER NOT NULL CHECK (rating >= 1 AND rating <= 5),
                review_text TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                synced INTEGER NOT NULL DEFAULT 0,
                UNIQUE(book_title, chapter_name)
            );
        """.trimIndent()
        
        driver.execute(null, createChapterReviewSql, 0)
        Logger.logTableCreated("chapterReview")
        
        // Create indexes for chapter reviews
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_chapter_review_book ON chapterReview(book_title);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_chapter_review_book_chapter ON chapterReview(book_title, chapter_name);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_chapter_review_rating ON chapterReview(rating DESC);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_chapter_review_synced ON chapterReview(synced) WHERE synced = 0;", 0)
        Logger.logIndexCreated("chapterReview indexes")
        
        Logger.logMigrationSuccess(6)
        
    } catch (e: Exception) {
        Logger.logMigrationError(6, e)
        // Don't throw - allow the app to continue even if migration fails
    }
}

/**
 * Migration from version 6 to version 7
 * Updates sync_queue table schema for better sync management
 */
internal fun DatabaseMigrations.migrateV6toV7(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(6, 7)
        
        // Check if sync_queue table exists
        var syncQueueExists = false
        driver.executeQuery(
            identifier = null,
            sql = "SELECT name FROM sqlite_master WHERE type='table' AND name='sync_queue'",
            mapper = { cursor ->
                val result = cursor.next()
                syncQueueExists = result.value
                result
            },
            parameters = 0
        )
        
        if (syncQueueExists) {
            driver.execute(null, "DROP TABLE IF EXISTS sync_queue;", 0)
            Logger.logTableDropped("sync_queue")
        }
        
        // Create new sync_queue table with updated schema
        val createSyncQueueSql = """
            CREATE TABLE sync_queue (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                operation TEXT NOT NULL,
                entity_type TEXT NOT NULL,
                entity_id TEXT NOT NULL,
                data TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                retry_count INTEGER NOT NULL DEFAULT 0,
                last_error TEXT,
                status TEXT NOT NULL DEFAULT 'pending'
            );
        """.trimIndent()
        
        driver.execute(null, createSyncQueueSql, 0)
        Logger.logTableCreated("sync_queue")
        
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_sync_queue_status ON sync_queue(status);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_sync_queue_created_at ON sync_queue(created_at);", 0)
        Logger.logIndexCreated("sync_queue indexes")
        
        Logger.logMigrationSuccess(7)
        
    } catch (e: Exception) {
        Logger.logMigrationError(7, e)
    }
}

/**
 * Migration from version 7 to version 8
 * Reverts sync_queue table to simpler schema
 */
internal fun DatabaseMigrations.migrateV7toV8(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(7, 8)
        
        // Check if sync_queue table exists
        var syncQueueExists = false
        driver.executeQuery(
            identifier = null,
            sql = "SELECT name FROM sqlite_master WHERE type='table' AND name='sync_queue'",
            mapper = { cursor ->
                val result = cursor.next()
                syncQueueExists = result.value
                result
            },
            parameters = 0
        )
        
        if (syncQueueExists) {
            driver.execute(null, "DROP TABLE IF EXISTS sync_queue;", 0)
            Logger.logTableDropped("sync_queue")
        }
        
        // Create sync_queue table with final schema (matching sync_queue.sq)
        val createSyncQueueSql = """
            CREATE TABLE sync_queue (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                book_id TEXT NOT NULL,
                data TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                retry_count INTEGER DEFAULT 0
            );
        """.trimIndent()
        
        driver.execute(null, createSyncQueueSql, 0)
        Logger.logTableCreated("sync_queue")
        
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_sync_queue_timestamp ON sync_queue(timestamp ASC);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_sync_queue_book_id ON sync_queue(book_id);", 0)
        Logger.logIndexCreated("sync_queue indexes")
        
        Logger.logMigrationSuccess(8)
        
    } catch (e: Exception) {
        Logger.logMigrationError(8, e)
    }
}

/**
 * Migration from version 8 to version 9
 * Adds plugin system tables (plugin, plugin_purchase, plugin_review)
 */
internal fun DatabaseMigrations.migrateV8toV9(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(8, 9)
        
        // Create plugin table
        val createPluginSql = """
            CREATE TABLE IF NOT EXISTS plugin (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                version TEXT NOT NULL,
                version_code INTEGER NOT NULL,
                type TEXT NOT NULL,
                author TEXT NOT NULL,
                description TEXT NOT NULL,
                icon_url TEXT,
                status TEXT NOT NULL,
                install_date INTEGER NOT NULL,
                last_update INTEGER,
                manifest_json TEXT NOT NULL
            );
        """.trimIndent()
        
        driver.execute(null, createPluginSql, 0)
        Logger.logTableCreated("plugin")
        
        // Create indexes for plugin table
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_type ON plugin(type);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_status ON plugin(status);", 0)
        Logger.logIndexCreated("plugin indexes")
        
        // Create plugin_purchase table
        val createPluginPurchaseSql = """
            CREATE TABLE IF NOT EXISTS plugin_purchase (
                id TEXT NOT NULL PRIMARY KEY,
                plugin_id TEXT NOT NULL,
                feature_id TEXT,
                amount REAL NOT NULL,
                currency TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                user_id TEXT NOT NULL,
                receipt_data TEXT,
                FOREIGN KEY (plugin_id) REFERENCES plugin(id) ON DELETE CASCADE
            );
        """.trimIndent()
        
        driver.execute(null, createPluginPurchaseSql, 0)
        Logger.logTableCreated("plugin_purchase")
        
        // Create indexes for plugin_purchase table
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_purchase_plugin_id ON plugin_purchase(plugin_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_purchase_user_id ON plugin_purchase(user_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_purchase_timestamp ON plugin_purchase(timestamp DESC);", 0)
        Logger.logIndexCreated("plugin_purchase indexes")
        
        // Create plugin_review table
        val createPluginReviewSql = """
            CREATE TABLE IF NOT EXISTS plugin_review (
                id TEXT NOT NULL PRIMARY KEY,
                plugin_id TEXT NOT NULL,
                user_id TEXT NOT NULL,
                rating REAL NOT NULL CHECK (rating >= 1.0 AND rating <= 5.0),
                review_text TEXT,
                timestamp INTEGER NOT NULL,
                helpful INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY (plugin_id) REFERENCES plugin(id) ON DELETE CASCADE,
                UNIQUE(plugin_id, user_id)
            );
        """.trimIndent()
        
        driver.execute(null, createPluginReviewSql, 0)
        Logger.logTableCreated("plugin_review")
        
        // Create indexes for plugin_review table
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_review_plugin_id ON plugin_review(plugin_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_review_user_id ON plugin_review(user_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_review_rating ON plugin_review(rating DESC);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_review_timestamp ON plugin_review(timestamp DESC);", 0)
        Logger.logIndexCreated("plugin_review indexes")
        
        Logger.logMigrationSuccess(9)
        
    } catch (e: Exception) {
        Logger.logMigrationError(9, e)
    }
}

/**
 * Migration from version 9 to version 10
 * Adds plugin_trial table for tracking trial periods
 */
internal fun DatabaseMigrations.migrateV9toV10(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(9, 10)
        
        // Create plugin_trial table
        val createPluginTrialSql = """
            CREATE TABLE IF NOT EXISTS plugin_trial (
                id TEXT NOT NULL PRIMARY KEY,
                plugin_id TEXT NOT NULL,
                user_id TEXT NOT NULL,
                start_date INTEGER NOT NULL,
                expiration_date INTEGER NOT NULL,
                is_active INTEGER NOT NULL DEFAULT 1,
                FOREIGN KEY (plugin_id) REFERENCES plugin(id) ON DELETE CASCADE
            );
        """.trimIndent()
        
        driver.execute(null, createPluginTrialSql, 0)
        Logger.logTableCreated("plugin_trial")
        
        // Create indexes for plugin_trial table
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_trial_plugin_id ON plugin_trial(plugin_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_trial_user_id ON plugin_trial(user_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_trial_active ON plugin_trial(is_active);", 0)
        Logger.logIndexCreated("plugin_trial indexes")
        
        Logger.logMigrationSuccess(10)
        
    } catch (e: Exception) {
        Logger.logMigrationError(10, e)
    }
}

/**
 * Migration from version 10 to version 11
 * Adds repository_type column to repository table
 */
internal fun DatabaseMigrations.migrateV10toV11(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(10, 11)
        
        // Check if repository_type column already exists
        val columnsCheck = "PRAGMA table_info(repository)"
        var hasRepositoryTypeColumn = false
        
        driver.executeQuery(
            identifier = null,
            sql = columnsCheck,
            mapper = { cursor ->
                var result = cursor.next()
                while (result.value) {
                    val columnName = cursor.getString(1)
                    if (columnName == "repository_type") {
                        hasRepositoryTypeColumn = true
                    }
                    result = cursor.next()
                }
                result
            },
            parameters = 0
        )
        
        // Add repository_type column if it doesn't exist
        if (!hasRepositoryTypeColumn) {
            driver.execute(null, "ALTER TABLE repository ADD COLUMN repository_type TEXT NOT NULL DEFAULT 'IREADER';", 0)
            Logger.logColumnAdded("repository", "repository_type")
        }
        
        Logger.logMigrationSuccess(11)
        
    } catch (e: Exception) {
        Logger.logMigrationError(11, e)
    }
}

/**
 * Migration from version 11 to version 12
 * Removes default repository and its protection trigger
 */
internal fun DatabaseMigrations.migrateV11toV12(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(11, 12)
        
        // Drop the trigger that prevents deletion of system repository
        driver.execute(null, "DROP TRIGGER IF EXISTS system_repository_delete_trigger;", 0)
        Logger.logDebug("Dropped system_repository_delete_trigger")
        
        // Delete the default repository with id = -1 if it exists
        driver.execute(null, "DELETE FROM repository WHERE _id = -1;", 0)
        Logger.logDebug("Deleted default repository with id = -1")
        
        Logger.logMigrationSuccess(12)
        
    } catch (e: Exception) {
        Logger.logMigrationError(12, e)
    }
}

/**
 * Migration from version 12 to version 13
 * Adds repositoryType column to catalog table
 */
internal fun DatabaseMigrations.migrateV12toV13(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(12, 13)
        
        // Check if repositoryType column already exists
        val columnsCheck = "PRAGMA table_info(catalog)"
        var hasRepositoryTypeColumn = false
        
        driver.executeQuery(
            identifier = null,
            sql = columnsCheck,
            mapper = { cursor ->
                var result = cursor.next()
                while (result.value) {
                    val columnName = cursor.getString(1)
                    if (columnName == "repositoryType") {
                        hasRepositoryTypeColumn = true
                    }
                    result = cursor.next()
                }
                result
            },
            parameters = 0
        )
        
        // Add repositoryType column if it doesn't exist
        if (!hasRepositoryTypeColumn) {
            driver.execute(null, "ALTER TABLE catalog ADD COLUMN repositoryType TEXT NOT NULL DEFAULT 'IREADER';", 0)
            Logger.logColumnAdded("catalog", "repositoryType")
            
            // Update existing LNReader plugins based on their URL pattern
            driver.execute(null, "UPDATE catalog SET repositoryType = 'LNREADER' WHERE pkgUrl LIKE '%.js';", 0)
            Logger.logDebug("Updated existing LNReader plugins in catalog table")
        }
        
        Logger.logMigrationSuccess(13)
        
    } catch (e: Exception) {
        Logger.logMigrationError(13, e)
    }
}

/**
 * Migration from version 13 to version 14
 * Adds update_history table for tracking book updates
 */
internal fun DatabaseMigrations.migrateV13toV14(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(13, 14)
        
        // Create update_history table
        val createUpdateHistorySql = """
            CREATE TABLE IF NOT EXISTS update_history(
                _id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                book_id INTEGER NOT NULL,
                book_title TEXT NOT NULL,
                chapters_added INTEGER NOT NULL,
                timestamp INTEGER NOT NULL,
                FOREIGN KEY(book_id) REFERENCES book(_id) ON DELETE CASCADE
            );
        """.trimIndent()
        
        driver.execute(null, createUpdateHistorySql, 0)
        Logger.logTableCreated("update_history")
        
        // Create indexes for update_history table
        driver.execute(null, "CREATE INDEX IF NOT EXISTS update_history_book_id_index ON update_history(book_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS update_history_timestamp_index ON update_history(timestamp);", 0)
        Logger.logIndexCreated("update_history indexes")
        
        Logger.logMigrationSuccess(14)
        
    } catch (e: Exception) {
        Logger.logMigrationError(14, e)
    }
}

/**
 * Migration from version 14 to version 15
 * Adds sourceReport table for tracking source issues
 */
internal fun DatabaseMigrations.migrateV14toV15(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(14, 15)
        
        // Create sourceReport table
        val createSourceReportSql = """
            CREATE TABLE IF NOT EXISTS sourceReport (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                sourceId INTEGER NOT NULL,
                packageName TEXT NOT NULL,
                version TEXT NOT NULL,
                reason TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                status TEXT NOT NULL DEFAULT 'pending'
            );
        """.trimIndent()
        
        driver.execute(null, createSourceReportSql, 0)
        Logger.logTableCreated("sourceReport")
        
        // Create indexes for sourceReport table
        driver.execute(null, "CREATE INDEX IF NOT EXISTS sourceReport_sourceId_index ON sourceReport(sourceId);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS sourceReport_status_index ON sourceReport(status);", 0)
        Logger.logIndexCreated("sourceReport indexes")
        
        Logger.logMigrationSuccess(15)
        
    } catch (e: Exception) {
        Logger.logMigrationError(15, e)
    }
}

