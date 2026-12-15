package data

import app.cash.sqldelight.db.SqlDriver
import data.MigrationLogger as Logger

/**
 * Migration from version 15 to version 16
 * Adds sourceComparison table for comparing sources
 */
internal fun DatabaseMigrations.migrateV15toV16(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(15, 16)
        
        // Create sourceComparison table
        val createSourceComparisonSql = """
            CREATE TABLE IF NOT EXISTS sourceComparison(
                book_id INTEGER NOT NULL PRIMARY KEY,
                current_source_id INTEGER NOT NULL,
                better_source_id INTEGER,
                chapter_difference INTEGER NOT NULL,
                cached_at INTEGER NOT NULL,
                dismissed_until INTEGER,
                FOREIGN KEY(book_id) REFERENCES book (_id)
                ON DELETE CASCADE
            );
        """.trimIndent()
        
        driver.execute(null, createSourceComparisonSql, 0)
        Logger.logTableCreated("sourceComparison")
        
        // Create indexes for sourceComparison table
        driver.execute(null, "CREATE INDEX IF NOT EXISTS source_comparison_cached_at_index ON sourceComparison(cached_at);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS source_comparison_dismissed_until_index ON sourceComparison(dismissed_until);", 0)
        Logger.logIndexCreated("sourceComparison indexes")
        
        Logger.logMigrationSuccess(16)
        
    } catch (e: Exception) {
        Logger.logMigrationError(16, e)
    }
}

/**
 * Migration from version 16 to version 17
 * Previously added nftWallets table - removed as part of NFT feature removal
 */
internal fun DatabaseMigrations.migrateV16toV17(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(16, 17)
        // No-op: nftWallets table creation removed
        Logger.logMigrationSuccess(17)
    } catch (e: Exception) {
        Logger.logMigrationError(17, e)
    }
}

/**
 * Migration from version 17 to version 18
 * Adds chapterHealth table for tracking chapter health status
 */
internal fun DatabaseMigrations.migrateV17toV18(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(17, 18)
        
        // Create chapterHealth table
        val createChapterHealthSql = """
            CREATE TABLE IF NOT EXISTS chapterHealth(
                chapter_id INTEGER NOT NULL PRIMARY KEY,
                is_broken INTEGER NOT NULL,
                break_reason TEXT,
                checked_at INTEGER NOT NULL,
                repair_attempted_at INTEGER,
                repair_successful INTEGER,
                replacement_source_id INTEGER,
                FOREIGN KEY(chapter_id) REFERENCES chapter (_id)
                ON DELETE CASCADE
            );
        """.trimIndent()
        
        driver.execute(null, createChapterHealthSql, 0)
        Logger.logTableCreated("chapterHealth")
        
        // Create index for chapterHealth table
        driver.execute(null, "CREATE INDEX IF NOT EXISTS chapter_health_checked_at_index ON chapterHealth(checked_at);", 0)
        Logger.logIndexCreated("chapterHealth index")
        
        Logger.logMigrationSuccess(18)
        
    } catch (e: Exception) {
        Logger.logMigrationError(18, e)
    }
}

/**
 * Migration from version 18 to version 19
 * Adds chapterReport table for user-reported chapter issues
 */
internal fun DatabaseMigrations.migrateV18toV19(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(18, 19)
        
        // Create chapterReport table
        val createChapterReportSql = """
            CREATE TABLE IF NOT EXISTS chapterReport (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                chapterId INTEGER NOT NULL,
                bookId INTEGER NOT NULL,
                issueCategory TEXT NOT NULL,
                description TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                resolved INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY (chapterId) REFERENCES chapter(_id) ON DELETE CASCADE,
                FOREIGN KEY (bookId) REFERENCES book(_id) ON DELETE CASCADE
            );
        """.trimIndent()
        
        driver.execute(null, createChapterReportSql, 0)
        Logger.logTableCreated("chapterReport")
        
        // Create indexes for chapterReport table
        driver.execute(null, "CREATE INDEX IF NOT EXISTS chapterReport_chapterId_index ON chapterReport(chapterId);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS chapterReport_bookId_index ON chapterReport(bookId);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS chapterReport_resolved_index ON chapterReport(resolved);", 0)
        Logger.logIndexCreated("chapterReport indexes")
        
        Logger.logMigrationSuccess(19)
        
    } catch (e: Exception) {
        Logger.logMigrationError(19, e)
    }
}

/**
 * Migration from version 19 to version 20
 * Migrates extension repository URLs from old /repo branch to new /repov2 branch
 * This ensures existing users automatically get the updated repository URL
 */
internal fun DatabaseMigrations.migrateV19toV20(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(19, 20)
        
        // Old URL pattern: https://raw.githubusercontent.com/IReaderorg/IReader-extensions/repo
        // New URL pattern: https://raw.githubusercontent.com/IReaderorg/IReader-extensions/repov2
        val oldRepoUrl = "https://raw.githubusercontent.com/IReaderorg/IReader-extensions/repo"
        val newRepoUrl = "https://raw.githubusercontent.com/IReaderorg/IReader-extensions/repov2"
        
        // Update repository table - replace old URL with new URL in the key field
        val updateRepositorySql = """
            UPDATE repository 
            SET key = REPLACE(key, '$oldRepoUrl', '$newRepoUrl')
            WHERE key LIKE '%$oldRepoUrl%';
        """.trimIndent()
        
        driver.execute(null, updateRepositorySql, 0)
        Logger.logDebug("Updated repository URLs from /repo to /repov2")
        
        Logger.logMigrationSuccess(20)
        
    } catch (e: Exception) {
        Logger.logMigrationError(20, e)
    }
}

/**
 * Migration from version 20 to version 21
 * Adds multiple new tables: user_source, character tables, global_glossary, 
 * piperVoice, reader_theme, reading analytics, custom fonts, and plugin tables
 */
internal fun DatabaseMigrations.migrateV20toV21(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(20, 21)
        
        // ==================== User Source Table ====================
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS user_source (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                source_url TEXT NOT NULL UNIQUE,
                source_name TEXT NOT NULL,
                source_group TEXT NOT NULL DEFAULT '',
                source_type INTEGER NOT NULL DEFAULT 0,
                enabled INTEGER NOT NULL DEFAULT 1,
                lang TEXT NOT NULL DEFAULT 'en',
                custom_order INTEGER NOT NULL DEFAULT 0,
                comment TEXT NOT NULL DEFAULT '',
                last_update_time INTEGER NOT NULL DEFAULT 0,
                header TEXT NOT NULL DEFAULT '',
                search_url TEXT NOT NULL DEFAULT '',
                explore_url TEXT NOT NULL DEFAULT '',
                rule_search TEXT NOT NULL DEFAULT '{}',
                rule_book_info TEXT NOT NULL DEFAULT '{}',
                rule_toc TEXT NOT NULL DEFAULT '{}',
                rule_content TEXT NOT NULL DEFAULT '{}',
                rule_explore TEXT NOT NULL DEFAULT '{}'
            );
        """.trimIndent(), 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_user_source_enabled ON user_source(enabled);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_user_source_group ON user_source(source_group);", 0)
        Logger.logTableCreated("user_source")
        
        // ==================== Character Tables ====================
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS character (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                aliases TEXT NOT NULL DEFAULT '',
                description TEXT NOT NULL DEFAULT '',
                image_url TEXT,
                role TEXT NOT NULL DEFAULT 'UNKNOWN',
                traits TEXT NOT NULL DEFAULT '',
                tags TEXT NOT NULL DEFAULT '',
                book_ids TEXT NOT NULL DEFAULT '',
                series_id TEXT,
                first_appearance_id TEXT,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                is_user_created INTEGER NOT NULL DEFAULT 0,
                confidence REAL NOT NULL DEFAULT 1.0,
                metadata TEXT NOT NULL DEFAULT '{}'
            );
        """.trimIndent(), 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_character_name ON character(name);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_character_series ON character(series_id);", 0)
        Logger.logTableCreated("character")
        
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS character_relationship (
                id TEXT NOT NULL PRIMARY KEY,
                character1_id TEXT NOT NULL,
                character2_id TEXT NOT NULL,
                relationship_type TEXT NOT NULL,
                custom_type TEXT,
                description TEXT NOT NULL DEFAULT '',
                strength REAL NOT NULL DEFAULT 0.5,
                is_symmetric INTEGER NOT NULL DEFAULT 1,
                book_ids TEXT NOT NULL DEFAULT '',
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                FOREIGN KEY (character1_id) REFERENCES character(id) ON DELETE CASCADE,
                FOREIGN KEY (character2_id) REFERENCES character(id) ON DELETE CASCADE
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("character_relationship")
        
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS character_appearance (
                id TEXT NOT NULL PRIMARY KEY,
                character_id TEXT NOT NULL,
                book_id INTEGER NOT NULL,
                chapter_id INTEGER NOT NULL,
                chapter_title TEXT NOT NULL,
                paragraph_index INTEGER NOT NULL,
                text_snippet TEXT NOT NULL,
                appearance_type TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                FOREIGN KEY (character_id) REFERENCES character(id) ON DELETE CASCADE
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("character_appearance")
        
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS character_note (
                id TEXT NOT NULL PRIMARY KEY,
                character_id TEXT NOT NULL,
                content TEXT NOT NULL,
                book_id INTEGER,
                chapter_id INTEGER,
                note_type TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                FOREIGN KEY (character_id) REFERENCES character(id) ON DELETE CASCADE
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("character_note")
        
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS character_timeline_event (
                id TEXT NOT NULL PRIMARY KEY,
                character_id TEXT NOT NULL,
                book_id INTEGER NOT NULL,
                chapter_id INTEGER NOT NULL,
                event_type TEXT NOT NULL,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                order_index INTEGER NOT NULL,
                timestamp INTEGER NOT NULL,
                FOREIGN KEY (character_id) REFERENCES character(id) ON DELETE CASCADE
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("character_timeline_event")
        
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS character_group (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                description TEXT NOT NULL,
                character_ids TEXT NOT NULL DEFAULT '',
                group_type TEXT NOT NULL,
                book_ids TEXT NOT NULL DEFAULT '',
                image_url TEXT,
                created_at INTEGER NOT NULL
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("character_group")
        
        // ==================== Global Glossary Table ====================
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS global_glossary(
                _id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                book_key TEXT NOT NULL,
                book_title TEXT NOT NULL,
                source_term TEXT NOT NULL,
                target_term TEXT NOT NULL,
                term_type TEXT NOT NULL,
                notes TEXT,
                source_language TEXT NOT NULL DEFAULT 'auto',
                target_language TEXT NOT NULL DEFAULT 'en',
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                synced_at INTEGER,
                remote_id TEXT,
                UNIQUE(book_key, source_term)
            );
        """.trimIndent(), 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS global_glossary_book_key_index ON global_glossary(book_key);", 0)
        Logger.logTableCreated("global_glossary")
        
        // ==================== Piper Voice Table ====================
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS piperVoice (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                language TEXT NOT NULL,
                locale TEXT NOT NULL,
                gender TEXT NOT NULL,
                quality TEXT NOT NULL,
                sampleRate INTEGER NOT NULL DEFAULT 22050,
                modelSize INTEGER NOT NULL DEFAULT 0,
                downloadUrl TEXT NOT NULL,
                configUrl TEXT NOT NULL,
                checksum TEXT NOT NULL DEFAULT '',
                license TEXT NOT NULL DEFAULT 'MIT',
                description TEXT NOT NULL DEFAULT '',
                tags TEXT NOT NULL DEFAULT '',
                isDownloaded INTEGER NOT NULL DEFAULT 0,
                lastUpdated INTEGER NOT NULL DEFAULT 0
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("piperVoice")
        
        // ==================== Reader Theme Table ====================
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS reader_theme (
                _id INTEGER NOT NULL PRIMARY KEY,
                background_color INTEGER NOT NULL,
                on_textcolor INTEGER NOT NULL
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("reader_theme")
        
        // ==================== Custom Fonts Table ====================
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS customFonts(
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                filePath TEXT NOT NULL,
                isSystemFont INTEGER NOT NULL DEFAULT 0,
                dateAdded INTEGER NOT NULL
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("customFonts")
        
        // ==================== Reading Analytics Tables ====================
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS reading_session (
                id TEXT NOT NULL PRIMARY KEY,
                book_id INTEGER NOT NULL,
                book_title TEXT NOT NULL,
                start_time INTEGER NOT NULL,
                end_time INTEGER,
                start_chapter_id INTEGER NOT NULL,
                end_chapter_id INTEGER,
                start_position INTEGER NOT NULL,
                end_position INTEGER,
                pages_read INTEGER NOT NULL DEFAULT 0,
                words_read INTEGER NOT NULL DEFAULT 0,
                characters_read INTEGER NOT NULL DEFAULT 0,
                pause_duration_ms INTEGER NOT NULL DEFAULT 0,
                device_type TEXT NOT NULL,
                is_completed INTEGER NOT NULL DEFAULT 0
            );
        """.trimIndent(), 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_session_book ON reading_session(book_id);", 0)
        Logger.logTableCreated("reading_session")
        
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS daily_reading_stats (
                date TEXT NOT NULL PRIMARY KEY,
                total_reading_time_ms INTEGER NOT NULL DEFAULT 0,
                sessions_count INTEGER NOT NULL DEFAULT 0,
                books_read INTEGER NOT NULL DEFAULT 0,
                chapters_read INTEGER NOT NULL DEFAULT 0,
                pages_read INTEGER NOT NULL DEFAULT 0,
                words_read INTEGER NOT NULL DEFAULT 0,
                average_wpm REAL NOT NULL DEFAULT 0,
                longest_session_ms INTEGER NOT NULL DEFAULT 0,
                peak_reading_hour INTEGER NOT NULL DEFAULT 0
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("daily_reading_stats")
        
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS reading_goal (
                id TEXT NOT NULL PRIMARY KEY,
                type TEXT NOT NULL,
                target INTEGER NOT NULL,
                period TEXT NOT NULL,
                start_date INTEGER NOT NULL,
                end_date INTEGER,
                current_progress INTEGER NOT NULL DEFAULT 0,
                is_active INTEGER NOT NULL DEFAULT 1,
                is_completed INTEGER NOT NULL DEFAULT 0,
                completed_date INTEGER,
                streak_days INTEGER NOT NULL DEFAULT 0
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("reading_goal")
        
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS reading_achievement (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                description TEXT NOT NULL,
                icon_url TEXT,
                category TEXT NOT NULL,
                tier TEXT NOT NULL,
                requirement_type TEXT NOT NULL,
                requirement_value INTEGER NOT NULL,
                requirement_description TEXT NOT NULL,
                progress INTEGER NOT NULL DEFAULT 0,
                is_unlocked INTEGER NOT NULL DEFAULT 0,
                unlocked_date INTEGER,
                points INTEGER NOT NULL DEFAULT 0
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("reading_achievement")
        
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS reading_milestone (
                id TEXT NOT NULL PRIMARY KEY,
                type TEXT NOT NULL,
                value INTEGER NOT NULL,
                reached_date INTEGER NOT NULL,
                book_id INTEGER,
                book_title TEXT
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("reading_milestone")
        
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS reading_streak (
                id INTEGER NOT NULL PRIMARY KEY,
                current_streak INTEGER NOT NULL DEFAULT 0,
                longest_streak INTEGER NOT NULL DEFAULT 0,
                last_read_date TEXT,
                streak_start_date TEXT
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("reading_streak")
        
        // ==================== Plugin Analytics Tables ====================
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS plugin_analytics_event (
                id TEXT NOT NULL PRIMARY KEY,
                plugin_id TEXT NOT NULL,
                event_type TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                session_id TEXT NOT NULL,
                user_id TEXT,
                properties_json TEXT NOT NULL DEFAULT '{}',
                metrics_json TEXT NOT NULL DEFAULT '{}',
                device_info_json TEXT,
                uploaded INTEGER NOT NULL DEFAULT 0
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("plugin_analytics_event")
        
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS plugin_crash_report (
                id TEXT NOT NULL PRIMARY KEY,
                plugin_id TEXT NOT NULL,
                plugin_version TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                error_type TEXT NOT NULL,
                error_message TEXT NOT NULL,
                stack_trace TEXT NOT NULL,
                device_info_json TEXT NOT NULL,
                breadcrumbs_json TEXT NOT NULL DEFAULT '[]',
                custom_data_json TEXT NOT NULL DEFAULT '{}',
                uploaded INTEGER NOT NULL DEFAULT 0
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("plugin_crash_report")
        
        // ==================== Plugin Cache Table ====================
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS plugin_cache (
                plugin_id TEXT NOT NULL,
                version TEXT NOT NULL,
                plugin_name TEXT NOT NULL,
                version_code INTEGER NOT NULL,
                cached_at INTEGER NOT NULL,
                expires_at INTEGER,
                file_path TEXT NOT NULL,
                file_size INTEGER NOT NULL,
                checksum TEXT NOT NULL,
                is_update INTEGER NOT NULL DEFAULT 0,
                current_installed_version TEXT,
                download_url TEXT NOT NULL,
                status TEXT NOT NULL,
                PRIMARY KEY (plugin_id, version)
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("plugin_cache")
        
        // ==================== Plugin Collection Table ====================
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS plugin_collection (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                description TEXT NOT NULL,
                author_id TEXT NOT NULL,
                author_name TEXT NOT NULL,
                plugin_ids TEXT NOT NULL DEFAULT '',
                cover_image_url TEXT,
                tags TEXT NOT NULL DEFAULT '',
                is_public INTEGER NOT NULL DEFAULT 1,
                is_featured INTEGER NOT NULL DEFAULT 0,
                likes_count INTEGER NOT NULL DEFAULT 0,
                saves_count INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                is_synced INTEGER NOT NULL DEFAULT 0
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("plugin_collection")
        
        // ==================== Plugin Permission Table ====================
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS plugin_permission (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                plugin_id TEXT NOT NULL,
                permission TEXT NOT NULL,
                granted_at INTEGER NOT NULL,
                is_active INTEGER NOT NULL DEFAULT 1,
                UNIQUE(plugin_id, permission)
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("plugin_permission")
        
        // ==================== Plugin Pipeline Table ====================
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS plugin_pipeline (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                description TEXT NOT NULL,
                steps_json TEXT NOT NULL,
                input_type TEXT NOT NULL,
                output_type TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                is_public INTEGER NOT NULL DEFAULT 0,
                author_id TEXT,
                tags TEXT NOT NULL DEFAULT ''
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("plugin_pipeline")
        
        // ==================== Plugin Sync Tables ====================
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS plugin_sync_change (
                id TEXT NOT NULL PRIMARY KEY,
                change_type TEXT NOT NULL,
                entity_type TEXT NOT NULL,
                entity_id TEXT NOT NULL,
                old_value TEXT,
                new_value TEXT,
                timestamp INTEGER NOT NULL,
                synced INTEGER NOT NULL DEFAULT 0
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("plugin_sync_change")
        
        driver.execute(null, """
            CREATE TABLE IF NOT EXISTS plugin_sync_conflict (
                id TEXT NOT NULL PRIMARY KEY,
                plugin_id TEXT NOT NULL,
                conflict_type TEXT NOT NULL,
                local_value TEXT NOT NULL,
                remote_value TEXT NOT NULL,
                local_timestamp INTEGER NOT NULL,
                remote_timestamp INTEGER NOT NULL,
                device_id TEXT NOT NULL,
                resolved INTEGER NOT NULL DEFAULT 0,
                resolution TEXT
            );
        """.trimIndent(), 0)
        Logger.logTableCreated("plugin_sync_conflict")
        
        Logger.logMigrationSuccess(21)
        
    } catch (e: Exception) {
        Logger.logMigrationError(21, e)
    }
}

/**
 * Migration from version 21 to version 22
 * Adds Piper Voice Model table for TTS voice catalog
 */
internal fun DatabaseMigrations.migrateV21toV22(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(21, 22)
        
        val createPiperVoiceSql = """
            CREATE TABLE IF NOT EXISTS piperVoice (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                language TEXT NOT NULL,
                locale TEXT NOT NULL,
                gender TEXT NOT NULL,
                quality TEXT NOT NULL,
                sampleRate INTEGER NOT NULL DEFAULT 22050,
                modelSize INTEGER NOT NULL DEFAULT 0,
                downloadUrl TEXT NOT NULL,
                configUrl TEXT NOT NULL,
                checksum TEXT NOT NULL DEFAULT '',
                license TEXT NOT NULL DEFAULT 'MIT',
                description TEXT NOT NULL DEFAULT '',
                tags TEXT NOT NULL DEFAULT '',
                isDownloaded INTEGER NOT NULL DEFAULT 0,
                lastUpdated INTEGER NOT NULL DEFAULT 0
            );
        """.trimIndent()
        
        driver.execute(null, createPiperVoiceSql, 0)
        Logger.logTableCreated("piperVoice")
        
        Logger.logMigrationSuccess(22)
        
    } catch (e: Exception) {
        Logger.logMigrationError(22, e)
    }
}

/**
 * Migration from version 22 to version 23
 * Adds global_glossary table for glossaries independent of library books
 */
internal fun DatabaseMigrations.migrateV22toV23(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(22, 23)
        
        val createGlobalGlossarySql = """
            CREATE TABLE IF NOT EXISTS global_glossary(
                _id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                book_key TEXT NOT NULL,
                book_title TEXT NOT NULL,
                source_term TEXT NOT NULL,
                target_term TEXT NOT NULL,
                term_type TEXT NOT NULL,
                notes TEXT,
                source_language TEXT NOT NULL DEFAULT 'auto',
                target_language TEXT NOT NULL DEFAULT 'en',
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                synced_at INTEGER,
                remote_id TEXT,
                UNIQUE(book_key, source_term)
            );
        """.trimIndent()
        
        driver.execute(null, createGlobalGlossarySql, 0)
        Logger.logTableCreated("global_glossary")
        
        driver.execute(null, "CREATE INDEX IF NOT EXISTS global_glossary_book_key_index ON global_glossary(book_key);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS global_glossary_source_term_index ON global_glossary(source_term);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS global_glossary_remote_id_index ON global_glossary(remote_id);", 0)
        Logger.logIndexCreated("global_glossary indexes")
        
        Logger.logMigrationSuccess(23)
        
    } catch (e: Exception) {
        Logger.logMigrationError(23, e)
    }
}

/**
 * Migration from version 23 to version 24
 * Adds plugin_repository table for managing plugin sources
 */
internal fun DatabaseMigrations.migrateV23toV24(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(23, 24)
        
        val createPluginRepositorySql = """
            CREATE TABLE IF NOT EXISTS plugin_repository (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                url TEXT NOT NULL UNIQUE,
                name TEXT NOT NULL,
                is_enabled INTEGER NOT NULL DEFAULT 1,
                is_official INTEGER NOT NULL DEFAULT 0,
                plugin_count INTEGER NOT NULL DEFAULT 0,
                last_updated INTEGER NOT NULL DEFAULT 0,
                last_error TEXT,
                created_at INTEGER NOT NULL
            );
        """.trimIndent()
        
        driver.execute(null, createPluginRepositorySql, 0)
        Logger.logTableCreated("plugin_repository")
        
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_repository_enabled ON plugin_repository(is_enabled);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_repository_official ON plugin_repository(is_official);", 0)
        Logger.logIndexCreated("plugin_repository indexes")
        
        Logger.logMigrationSuccess(24)
        
    } catch (e: Exception) {
        Logger.logMigrationError(24, e)
    }
}

/**
 * Migration from version 24 to version 25
 * Adds plugin_permission table for storing granted permissions
 */
internal fun DatabaseMigrations.migrateV24toV25(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(24, 25)
        
        val createPluginPermissionSql = """
            CREATE TABLE IF NOT EXISTS plugin_permission (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                plugin_id TEXT NOT NULL,
                permission TEXT NOT NULL,
                granted_at INTEGER NOT NULL,
                is_active INTEGER NOT NULL DEFAULT 1,
                UNIQUE(plugin_id, permission)
            );
        """.trimIndent()
        
        driver.execute(null, createPluginPermissionSql, 0)
        Logger.logTableCreated("plugin_permission")
        
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_permission_plugin ON plugin_permission(plugin_id);", 0)
        driver.execute(null, "CREATE INDEX IF NOT EXISTS idx_plugin_permission_active ON plugin_permission(is_active);", 0)
        Logger.logIndexCreated("plugin_permission indexes")
        
        Logger.logMigrationSuccess(25)
        
    } catch (e: Exception) {
        Logger.logMigrationError(25, e)
    }
}

/**
 * Migration from version 25 to version 26
 * Adds Reading Buddy fields to reading_statistics table
 */
internal fun DatabaseMigrations.migrateV25toV26(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(25, 26)
        
        addColumnIfNotExists(driver, "reading_statistics", "longest_streak", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfNotExists(driver, "reading_statistics", "buddy_level", "INTEGER NOT NULL DEFAULT 1")
        addColumnIfNotExists(driver, "reading_statistics", "buddy_experience", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfNotExists(driver, "reading_statistics", "unlocked_achievements", "TEXT NOT NULL DEFAULT ''")
        addColumnIfNotExists(driver, "reading_statistics", "last_interaction_time", "INTEGER NOT NULL DEFAULT 0")
        
        Logger.logMigrationSuccess(26)
        
    } catch (e: Exception) {
        Logger.logMigrationError(26, e)
    }
}

/**
 * Migration from version 26 to version 27
 * Adds custom_cover column to book table for user-set cover images
 * Also recreates views to include custom_cover column
 */
internal fun DatabaseMigrations.migrateV26toV27(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(26, 27)
        
        addColumnIfNotExists(driver, "book", "custom_cover", "TEXT NOT NULL DEFAULT ''")
        
        // Drop and recreate views to include custom_cover
        driver.execute(null, "DROP VIEW IF EXISTS historyView;", 0)
        driver.execute(null, "DROP VIEW IF EXISTS updatesView;", 0)
        Logger.logDebug("Dropped views for recreation with custom_cover")
        
        // Recreate historyView with custom_cover
        val historyViewSql = """
            CREATE VIEW IF NOT EXISTS historyView AS
            SELECT
                history._id AS id,
                book._id AS bookId,
                chapter._id AS chapterId,
                chapter.name AS chapterName,
                book.title,
                book.thumbnail_url AS thumbnailUrl,
                book.custom_cover AS customCover,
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
            JOIN chapter ON book._id = chapter.book_id
            JOIN history ON chapter._id = history.chapter_id
            JOIN (
                SELECT chapter.book_id, chapter._id AS chapter_id, MAX(history.last_read) AS last_read
                FROM chapter JOIN history ON chapter._id = history.chapter_id
                GROUP BY chapter.book_id
            ) AS max_last_read ON chapter.book_id = max_last_read.book_id;
        """.trimIndent()
        driver.execute(null, historyViewSql, 0)
        Logger.logDebug("Recreated historyView with custom_cover")
        
        // Recreate updatesView with custom_cover
        val updatesViewSql = """
            CREATE VIEW IF NOT EXISTS updatesView AS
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
                book.custom_cover AS customCover,
                book.cover_last_modified AS coverLastModified,
                chapter.date_upload AS dateUpload,
                chapter.date_fetch AS datefetch,
                chapter.content IS NOT '' AS downlaoded,
                history.progress AS readingProgress,
                history.last_read AS lastReadAt
            FROM book JOIN chapter ON book._id = chapter.book_id
            LEFT JOIN history ON chapter._id = history.chapter_id
            WHERE favorite = 1 AND date_fetch > date_added
            ORDER BY date_fetch DESC;
        """.trimIndent()
        driver.execute(null, updatesViewSql, 0)
        Logger.logDebug("Recreated updatesView with custom_cover")
        
        Logger.logMigrationSuccess(27)
        
    } catch (e: Exception) {
        Logger.logMigrationError(27, e)
    }
}

/**
 * Migration from version 27 to version 28
 * Fixes translated_chapter table UNIQUE constraint to be (chapter_id, target_language) only
 * Previously was (chapter_id, target_language, translator_engine_id) which caused issues
 * when loading translations regardless of which engine created them.
 */
internal fun DatabaseMigrations.migrateV27toV28(driver: SqlDriver) {
    try {
        Logger.logMigrationStart(27, 28)
        
        // Check if translated_chapter table exists
        var tableExists = false
        driver.executeQuery(
            identifier = null,
            sql = "SELECT name FROM sqlite_master WHERE type='table' AND name='translated_chapter'",
            mapper = { cursor ->
                val result = cursor.next()
                tableExists = result.value
                result
            },
            parameters = 0
        )
        
        if (!tableExists) {
            Logger.logDebug("translated_chapter table doesn't exist, creating fresh")
            
            // Create the table with correct schema
            val createTableSql = """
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
                    UNIQUE(chapter_id, target_language)
                );
            """.trimIndent()
            driver.execute(null, createTableSql, 0)
            
            // Create indexes
            driver.execute(null, "CREATE INDEX IF NOT EXISTS translated_chapter_chapter_id_index ON translated_chapter(chapter_id);", 0)
            driver.execute(null, "CREATE INDEX IF NOT EXISTS translated_chapter_book_id_index ON translated_chapter(book_id);", 0)
            driver.execute(null, "CREATE INDEX IF NOT EXISTS translated_chapter_target_language_index ON translated_chapter(target_language);", 0)
            
            Logger.logTableCreated("translated_chapter")
        } else {
            Logger.logDebug("Migrating translated_chapter table to new schema")
            
            // SQLite doesn't support ALTER TABLE to change constraints
            // We need to recreate the table
            
            // 1. Create new table with correct schema
            val createNewTableSql = """
                CREATE TABLE translated_chapter_new(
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
                    UNIQUE(chapter_id, target_language)
                );
            """.trimIndent()
            driver.execute(null, createNewTableSql, 0)
            
            // 2. Copy data, keeping only the most recent translation per chapter+language
            val copyDataSql = """
                INSERT INTO translated_chapter_new 
                SELECT t1._id, t1.chapter_id, t1.book_id, t1.source_language, t1.target_language,
                       t1.translator_engine_id, t1.translated_content, t1.created_at, t1.updated_at
                FROM translated_chapter t1
                INNER JOIN (
                    SELECT chapter_id, target_language, MAX(updated_at) as max_updated
                    FROM translated_chapter
                    GROUP BY chapter_id, target_language
                ) t2 ON t1.chapter_id = t2.chapter_id 
                    AND t1.target_language = t2.target_language 
                    AND t1.updated_at = t2.max_updated;
            """.trimIndent()
            driver.execute(null, copyDataSql, 0)
            
            // 3. Drop old table
            driver.execute(null, "DROP TABLE translated_chapter;", 0)
            
            // 4. Rename new table
            driver.execute(null, "ALTER TABLE translated_chapter_new RENAME TO translated_chapter;", 0)
            
            // 5. Recreate indexes
            driver.execute(null, "CREATE INDEX IF NOT EXISTS translated_chapter_chapter_id_index ON translated_chapter(chapter_id);", 0)
            driver.execute(null, "CREATE INDEX IF NOT EXISTS translated_chapter_book_id_index ON translated_chapter(book_id);", 0)
            driver.execute(null, "CREATE INDEX IF NOT EXISTS translated_chapter_target_language_index ON translated_chapter(target_language);", 0)
            
            Logger.logDebug("Migrated translated_chapter table with new UNIQUE constraint")
        }
        
        Logger.logMigrationSuccess(28)
        
    } catch (e: Exception) {
        Logger.logMigrationError(28, e)
    }
}

