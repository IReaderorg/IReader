package data

import app.cash.sqldelight.db.SqlDriver
import data.DatabaseMigrations.CURRENT_VERSION
import data.MigrationLogger as Logger

/**
 * DatabaseMigrations class that manages schema migrations between different database versions.
 * It maintains a list of migration scripts and applies them in sequence when needed.
 */
object DatabaseMigrations {
    
    /**
     * Current database schema version. Increment this when adding new migrations.
     */
    const val CURRENT_VERSION = 39
    
    /**
     * Applies all necessary migrations to bring the database from [oldVersion] to [CURRENT_VERSION]
     * 
     * @param driver The SqlDriver instance to execute migrations on
     * @param oldVersion The current version of the database schema
     */
    fun migrate(driver: SqlDriver, oldVersion: Int) {
        if (oldVersion < CURRENT_VERSION) {
            try {
                // Apply migrations one by one in order
                for (version in oldVersion until CURRENT_VERSION) {
                    try {
                        applyMigration(driver, version)
                    } catch (e: Exception) {
                        // For specific errors, try to recover
                        if (e.message?.contains("table history_new already exists") == true) {
                            cleanupInterruptedMigration(driver, version)
                            // Try again after cleanup
                            applyMigration(driver, version)
                        } else {
                            throw e // Re-throw if unrecoverable
                        }
                    }
                }
                
                // Initialize views after all migrations
                initializeViews(driver)
            } catch (e: Exception) {
                // Try to at least initialize views even if migrations failed
                try {
                    initializeViews(driver)
                } catch (viewErr: Exception) {
                    // Ignore view errors
                }
                throw e
            }
        }
    }
    
    fun initializeViewsDirectly(driver: SqlDriver) {
        initializeViews(driver)
    }
    
    /**
     * Applies a specific migration script for the given [fromVersion]
     * 
     * @param driver The SqlDriver instance to execute migrations on
     * @param fromVersion The version from which to migrate (migrates to fromVersion + 1)
     */
    private fun applyMigration(driver: SqlDriver, fromVersion: Int) {
        when (fromVersion) {
            1 -> migrateV1toV2(driver)
            2 -> migrateV2toV3(driver)
            3 -> migrateV3toV4(driver)
            4 -> migrateV4toV5(driver)
            5 -> migrateV5toV6(driver)
            6 -> migrateV6toV7(driver)
            7 -> migrateV7toV8(driver)
            8 -> migrateV8toV9(driver)
            9 -> migrateV9toV10(driver)
            10 -> migrateV10toV11(driver)
            11 -> migrateV11toV12(driver)
            12 -> migrateV12toV13(driver)
            13 -> migrateV13toV14(driver)
            14 -> migrateV14toV15(driver)
            15 -> migrateV15toV16(driver)
            16 -> migrateV16toV17(driver)
            17 -> migrateV17toV18(driver)
            18 -> migrateV18toV19(driver)
            19 -> migrateV19toV20(driver)
            20 -> migrateV20toV21(driver)
            21 -> migrateV21toV22(driver)
            22 -> migrateV22toV23(driver)
            23 -> migrateV23toV24(driver)
            24 -> migrateV24toV25(driver)
            25 -> migrateV25toV26(driver)
            26 -> migrateV26toV27(driver)
            27 -> migrateV27toV28(driver)
            28 -> migrateV28toV29(driver)
            29 -> migrateV29toV30(driver)
            30 -> migrateV30toV31(driver)
            31 -> migrateV31toV32(driver)
            32 -> migrateV32toV33(driver)
            33 -> migrateV33toV34(driver)
            34 -> migrateV34toV35(driver)
            35 -> migrateV35toV36(driver)
            36 -> migrateV36toV37(driver)
            37 -> migrateV37toV38(driver)
            38 -> migrateV38toV39(driver)
            // Add more migration cases as the database evolves
        }
    }
    
    internal fun verifyRequiredTables(driver: SqlDriver) {
        try {
            // Check if history table exists
            val historyTableCheck = "SELECT name FROM sqlite_master WHERE type='table' AND name='history'"
            var historyTableExists = false
            driver.executeQuery(
                identifier = null,
                sql = historyTableCheck,
                mapper = { cursor ->
                    val result = cursor.next()
                    historyTableExists = result.value
                    result
                },
                parameters = 0
            )
            
            if (!historyTableExists) {
                Logger.logInfo("History table not found, creating required tables...")
                
                // Ensure book table exists first (required by chapter foreign key)
                val createBookTableSql = """
                    CREATE TABLE IF NOT EXISTS book(
                        _id INTEGER NOT NULL PRIMARY KEY,
                        source INTEGER NOT NULL,
                        url TEXT NOT NULL,
                        artist TEXT,
                        author TEXT,
                        description TEXT,
                        genre TEXT,
                        title TEXT NOT NULL,
                        status INTEGER NOT NULL,
                        thumbnail_url TEXT,
                        favorite INTEGER NOT NULL,
                        last_update INTEGER,
                        next_update INTEGER,
                        initialized INTEGER NOT NULL,
                        viewer INTEGER NOT NULL,
                        chapter_flags INTEGER NOT NULL,
                        cover_last_modified INTEGER NOT NULL,
                        date_added INTEGER NOT NULL,
                        is_pinned INTEGER NOT NULL DEFAULT 0,
                        pinned_order INTEGER NOT NULL DEFAULT 0,
                        is_archived INTEGER NOT NULL DEFAULT 0
                    );
                """.trimIndent()
                
                driver.execute(null, createBookTableSql, 0)
                Logger.logTableCreated("book")
                
                // Create chapter table with complete schema including type column
                val createChapterTableSql = """
                    CREATE TABLE IF NOT EXISTS chapter(
                        _id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                        book_id INTEGER NOT NULL,
                        url TEXT NOT NULL,
                        name TEXT NOT NULL,
                        scanlator TEXT,
                        read INTEGER NOT NULL,
                        bookmark INTEGER NOT NULL,
                        last_page_read INTEGER NOT NULL,
                        chapter_number REAL NOT NULL,
                        source_order INTEGER NOT NULL,
                        date_fetch INTEGER NOT NULL,
                        date_upload INTEGER NOT NULL,
                        content TEXT NOT NULL,
                        type INTEGER NOT NULL,
                        FOREIGN KEY(book_id) REFERENCES book(_id) ON DELETE CASCADE
                    );
                """.trimIndent()
                
                driver.execute(null, createChapterTableSql, 0)
                Logger.logTableCreated("chapter")
                
                // Create history table with progress column (post-migration schema)
                val createHistoryTableSql = """
                    CREATE TABLE IF NOT EXISTS history(
                        _id INTEGER NOT NULL PRIMARY KEY,
                        chapter_id INTEGER NOT NULL UNIQUE,
                        last_read INTEGER,
                        time_read INTEGER NOT NULL,
                        progress REAL DEFAULT 0.0,
                        FOREIGN KEY(chapter_id) REFERENCES chapter(_id)
                        ON DELETE CASCADE
                    );
                """.trimIndent()
                
                driver.execute(null, createHistoryTableSql, 0)
                Logger.logTableCreated("history")
                
                // Create indexes for history table
                driver.execute(null, "CREATE INDEX IF NOT EXISTS history_history_chapter_id_index ON history(chapter_id);", 0)
                driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_history_last_read ON history(last_read);", 0)
                driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_history_progress ON history(progress);", 0)
                Logger.logIndexCreated("history indexes")
                
                // Create chapter indexes
                driver.execute(null, "CREATE INDEX IF NOT EXISTS chapters_manga_id_index ON chapter(book_id);", 0)
                Logger.logIndexCreated("chapter indexes")
            }
            
        } catch (e: Exception) {
            Logger.logError("Error verifying required tables: ${e.message}", e)
        }
    }

    /**
     * Initialize or recreate database views
     * This should be called after running all migrations to ensure views are properly set up
     */
    internal fun initializeViews(driver: SqlDriver) {
        try {
            verifyRequiredTables(driver)
            
            val viewCheckQuery = "SELECT name FROM sqlite_master WHERE type='view' AND name='historyView'"
            var historyViewExists = false
            driver.executeQuery(
                identifier = null,
                sql = viewCheckQuery,
                mapper = { cursor ->
                    val result = cursor.next()
                    historyViewExists = result.value
                    result
                },
                parameters = 0
            )
            
            driver.execute(null, "DROP VIEW IF EXISTS historyView;", 0)
            driver.execute(null, "DROP VIEW IF EXISTS updatesView;", 0)
            
            val historyTableExists = checkTableExists(driver, "history")
            if (!historyTableExists) {
                Logger.logWarning("History table still doesn't exist after verification, cannot create views")
                return
            }
            
            // Verify history table has progress column (added in migration 1)
            try {
                val columnsCheck = "PRAGMA table_info(history)"
                var hasProgressColumn = false
                driver.executeQuery(
                    identifier = null,
                    sql = columnsCheck,
                    mapper = { cursor ->
                        var result = cursor.next()
                        while (result.value) {
                            val columnName = cursor.getString(1)
                            if (columnName == "progress") {
                                hasProgressColumn = true
                            }
                            result = cursor.next()
                        }
                        result
                    },
                    parameters = 0
                )
                
                if (!hasProgressColumn) {
                    Logger.logInfo("History table missing progress column, adding it...")
                    try {
                        driver.execute(null, "ALTER TABLE history ADD COLUMN progress REAL DEFAULT 0.0;", 0)
                        Logger.logColumnAdded("history", "progress")
                    } catch (e: Exception) {
                        Logger.logWarning("Could not add progress column: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                Logger.logError("Error checking history table schema: ${e.message}", e)
            }
            
            val categoryInitSql ="""
                INSERT OR IGNORE INTO categories(_id, name, sort, flags) VALUES (0, "", -1, 0);
                INSERT OR IGNORE INTO categories(_id, name, sort, flags) VALUES (-1, "", -1, 0);
                CREATE TRIGGER IF NOT EXISTS system_category_delete_trigger BEFORE DELETE
                ON categories
                BEGIN SELECT CASE
                    WHEN old._id <= 0 THEN
                        RAISE(ABORT, "System category can't be deleted")
                    END;
                END;
            """.trimIndent()
            
            try {
                driver.execute(null, categoryInitSql, 0)
            } catch (e: Exception) {
                // Ignore
            }
            
            // Create historyView with progress column and customCover
            val historyViewSql = """
                CREATE VIEW IF NOT EXISTS historyView AS
                SELECT
                    history._id AS id,
                    book._id AS bookId,
                    chapter._id AS chapterId,
                    chapter.name AS chapterName,
                    book.title,
                    book.thumbnail_url AS thumbnailUrl,
                    COALESCE(book.custom_cover, '') AS customCover,
                    book.source,
                    book.favorite,
                    book.cover_last_modified,
                    chapter.chapter_number AS chapterNumber,
                    history.last_read AS readAt,
                    history.time_read AS readDuration,
                    history.progress,
                    max_last_read.last_read AS maxReadAt,
                    max_last_read.chapter_id AS maxReadAtChapterId
                FROM book
                JOIN chapter
                ON book._id = chapter.book_id
                JOIN history
                ON chapter._id = history.chapter_id
                JOIN (
                    SELECT chapter.book_id, chapter._id AS chapter_id, MAX(history.last_read) AS last_read
                    FROM chapter JOIN history
                    ON chapter._id = history.chapter_id
                    GROUP BY chapter.book_id
                ) AS max_last_read
                ON chapter.book_id = max_last_read.book_id;
            """.trimIndent()
            
            try {
                driver.execute(null, historyViewSql, 0)
                Logger.logViewCreated("historyView")
            } catch (e: Exception) {
                Logger.logViewError("historyView", e)
                // Re-verify tables exist before giving up
                verifyRequiredTables(driver)
            }
            
            // Create updatesView with progress information and customCover
            val updatesViewSql = """
                CREATE VIEW updatesView AS
                SELECT
                    book._id AS mangaId,
                    book.title AS mangaTitle,
                    chapter._id AS chapterId,
                    chapter.name AS chapterName,
                    chapter.scanlator,
                    chapter.read,
                    chapter.bookmark,
                    book.source,
                    book.favorite,
                    book.thumbnail_url AS thumbnailUrl,
                    COALESCE(book.custom_cover, '') AS customCover,
                    book.cover_last_modified AS coverLastModified,
                    chapter.date_upload AS dateUpload,
                    chapter.date_fetch AS datefetch,
                    chapter.content IS NOT '' AS downlaoded,
                    history.progress AS readingProgress,
                    history.last_read AS lastReadAt
                FROM book JOIN chapter
                ON book._id = chapter.book_id
                LEFT JOIN history
                ON chapter._id = history.chapter_id
                WHERE favorite = 1
                AND date_fetch > date_added
                ORDER BY date_fetch DESC;
            """.trimIndent()
            
            try {
                driver.execute(null, updatesViewSql, 0)
                Logger.logViewCreated("updatesView")
            } catch (e: Exception) {
                Logger.logViewError("updatesView", e)
            }
            
            driver.executeQuery(
                identifier = null,
                sql = "SELECT name FROM sqlite_master WHERE type='view'",
                mapper = { cursor ->
                    cursor.next()
                },
                parameters = 0
            )
        } catch (e: Exception) {
            ireader.core.log.Log.error(e, "Unexpected error")
        }
    }
    
    internal fun checkTableExists(driver: SqlDriver, tableName: String): Boolean {
        var exists = false
        try {
            val tableCheckQuery = "SELECT name FROM sqlite_master WHERE type='table' AND name='$tableName'"
            driver.executeQuery(
                identifier = null,
                sql = tableCheckQuery,
                mapper = { cursor ->
                    val result = cursor.next()
                    exists = result.value
                    result
                },
                parameters = 0
            )
        } catch (e: Exception) {
            // Ignore
        }
        return exists
    }

    internal fun addColumnIfNotExists(driver: SqlDriver, tableName: String, columnName: String, columnDef: String) {
        var columnExists = false
        try {
            driver.executeQuery(
                identifier = null,
                sql = "PRAGMA table_info($tableName)",
                mapper = { cursor ->
                    var result = cursor.next()
                    while (result.value) {
                        if (cursor.getString(1) == columnName) {
                            columnExists = true
                        }
                        result = cursor.next()
                    }
                    result
                },
                parameters = 0
            )
        } catch (_: Exception) {
        }
        if (!columnExists) {
            driver.execute(null, "ALTER TABLE $tableName ADD COLUMN $columnName $columnDef;", 0)
            Logger.logColumnAdded(tableName, columnName)
        }
    }

    fun forceViewReinit(driver: SqlDriver) {
        try {
            // First ensure all required columns exist
            ensureRequiredColumns(driver)
            
            driver.execute(null, "DROP VIEW IF EXISTS historyView;", 0)
            driver.execute(null, "DROP VIEW IF EXISTS updatesView;", 0)
            initializeViews(driver)
        } catch (e: Exception) {
            ireader.core.log.Log.error(e, "Unexpected error")
        }
    }
    
    /**
     * Ensures all required columns exist in the database tables.
     * This is a repair mechanism for cases where migrations may have failed silently.
     * Public so it can be called from JvmDatabaseHandler.repairDatabase()
     */
    fun ensureRequiredColumns(driver: SqlDriver) {
        try {
            // Check and add chapter_page column to book table if missing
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
            
            if (!hasChapterPageColumn) {
                driver.execute(null, "ALTER TABLE book ADD COLUMN chapter_page INTEGER NOT NULL DEFAULT 1;", 0)
                ireader.core.log.Log.debug { "[DatabaseMigrations] Added missing chapter_page column to book table" }
            }
            
            // Ensure category_auto_rules table exists
            ensureCategoryAutoRulesTable(driver)
        } catch (e: Exception) {
            ireader.core.log.Log.debug { "[DatabaseMigrations] Error ensuring required columns: ${e.message}" }
        }
    }
    
    /**
     * Ensures the category_auto_rules table exists.
     * This is called from ensureRequiredColumns to handle cases where the migration didn't run.
     */
    internal fun ensureCategoryAutoRulesTable(driver: SqlDriver) {
        try {
            // Check if table exists
            var tableExists = false
            driver.executeQuery(
                identifier = null,
                sql = "SELECT name FROM sqlite_master WHERE type='table' AND name='category_auto_rules'",
                mapper = { cursor ->
                    val result = cursor.next()
                    tableExists = result.value
                    result
                },
                parameters = 0
            )
            
            if (!tableExists) {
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
                ireader.core.log.Log.debug { "[DatabaseMigrations] Created missing category_auto_rules table" }
                
                // Create indexes
                driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_category_auto_rules_category_id ON category_auto_rules(category_id);", 0)
                driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_category_auto_rules_type ON category_auto_rules(rule_type);", 0)
                ireader.core.log.Log.debug { "[DatabaseMigrations] Created category_auto_rules indexes" }
            }
        } catch (e: Exception) {
            ireader.core.log.Log.debug { "[DatabaseMigrations] Error ensuring category_auto_rules table: ${e.message}" }
        }
    }
    
    private fun cleanupInterruptedMigration(driver: SqlDriver, version: Int) {
        when (version) {
            1 -> {
                try {
                    driver.execute(null, "DROP TABLE IF EXISTS history_new;", 0)
                    
                    val columnsCheck = "PRAGMA table_info(history)"
                    var hasProgressColumn = false
                    driver.executeQuery(
                        identifier = null,
                        sql = columnsCheck,
                        mapper = { cursor ->
                            val res = cursor.next()
                            while (res.value) {
                                if (cursor.getString(1) == "progress") {
                                    hasProgressColumn = true
                                }
                            }
                            res
                        },
                        parameters = 0
                    )
                    
                    if (hasProgressColumn) {
                        return
                    }
                } catch (e: Exception) {
                    throw e
                }
            }
            2 -> {
                try {
                    driver.execute(null, "DROP TABLE IF EXISTS book_backup;", 0)
                } catch (e: Exception) {
                    throw e
                }
            }
        }
    }
}
