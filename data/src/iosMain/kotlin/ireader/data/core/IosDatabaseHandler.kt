/*
 * Copyright (C) 2018 The Tachiyomi Open Source Project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ireader.data.core

import app.cash.sqldelight.ExecutableQuery
import app.cash.sqldelight.Query
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.db.SqlDriver
import data.DatabaseMigrations
import ir.kazemcodes.infinityreader.Database
import ireader.domain.preferences.prefs.AppPreferences
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlin.concurrent.AtomicInt

internal class IosDatabaseHandler(
    val db: Database,
    private val driver: SqlDriver,
    val queryDispatcher: CoroutineDispatcher = Dispatchers.IO,
    val transactionDispatcher: CoroutineDispatcher = queryDispatcher,
    val preferencesHelper: AppPreferences
) : DatabaseHandler {

    // iOS doesn't have ThreadLocal, use AtomicInt for transaction tracking
    private val transactionCount = AtomicInt(0)
    
    override suspend fun checkpoint() {
        withContext(queryDispatcher) {
            try {
                driver.execute(null, "PRAGMA wal_checkpoint(TRUNCATE)", 0)
                ireader.core.log.Log.debug { "[IosDatabaseHandler] WAL checkpoint completed successfully" }
            } catch (e: Exception) {
                ireader.core.log.Log.debug { "[IosDatabaseHandler] WAL checkpoint failed: ${e.message}" }
            }
        }
    }

    override fun initialize() {
        // Get current version from preferences
        val oldVersion = preferencesHelper.database_version().get()

        // Apply migrations if needed
        if (oldVersion < DatabaseMigrations.CURRENT_VERSION) {
            DatabaseMigrations.migrate(driver, oldVersion)

            // Update the stored version
            preferencesHelper.database_version().set(DatabaseMigrations.CURRENT_VERSION)
        } else {
            // Even if no migration is needed, ensure required columns exist
            // This handles cases where migrations failed silently
            DatabaseMigrations.ensureRequiredColumns(driver)
        }
    }

    override fun repairDatabase() {
        try {
            // Ensure required columns exist before view creation
            DatabaseMigrations.ensureRequiredColumns(driver)
            
            // Force create views
            DatabaseMigrations.forceViewReinit(driver)

            // Verify library data is accessible
            driver.executeQuery(
                identifier = null,
                sql = "SELECT COUNT(*) FROM book WHERE favorite = 1",
                mapper = { cursor ->
                    cursor.next()
                },
                parameters = 0
            )
        } catch (_: Exception) {
            // Silently ignore repair errors
        }
    }
    
    override fun verifyDatabaseIntegrity(): Boolean {
        return try {
            val requiredTables = listOf("book", "chapter", "categories", "bookcategories", "catalog", "plugin")
            for (table in requiredTables) {
                driver.executeQuery(
                    identifier = null,
                    sql = "SELECT COUNT(*) FROM $table",
                    mapper = { cursor -> cursor.next() },
                    parameters = 0
                )
            }
            true
        } catch (e: Exception) {
            ireader.core.log.Log.error("Database integrity check failed: ${e.message}", e)
            false
        }
    }

    override suspend fun <T> await(inTransaction: Boolean, block: suspend Database.() -> T): T {
        return dispatch(inTransaction, block)
    }

    override suspend fun <T : Any> awaitList(
        inTransaction: Boolean,
        block: suspend Database.() -> Query<T>
    ): List<T> {
        return dispatch(inTransaction) { block(db).executeAsList() }
    }

    override suspend fun <T : Any> awaitListAsync(
        inTransaction: Boolean,
        block: suspend Database.() -> ExecutableQuery<T>
    ): List<T> {
        return dispatch(inTransaction) { block(db).executeAsList() }
    }

    override suspend fun <T : Any> awaitOne(
        inTransaction: Boolean,
        block: suspend Database.() -> Query<T>
    ): T {
        return dispatch(inTransaction) { block(db).executeAsOne() }
    }

    override suspend fun <T : Any> awaitOneAsync(
        inTransaction: Boolean,
        block: suspend Database.() -> ExecutableQuery<T>
    ): T {
        return dispatch(inTransaction) { block(db).executeAsOne() }
    }

    override suspend fun <T : Any> awaitOneOrNull(
        inTransaction: Boolean,
        block: suspend Database.() -> Query<T>
    ): T? {
        return dispatch(inTransaction) { block(db).executeAsOneOrNull() }
    }

    override suspend fun <T : Any> awaitOneOrNullAsync(
        inTransaction: Boolean,
        block: suspend Database.() -> ExecutableQuery<T>
    ): T? {
        return dispatch(inTransaction) { block(db).executeAsOneOrNull() }
    }

    override fun <T : Any> subscribeToList(block: Database.() -> Query<T>): Flow<List<T>> {
        return block(db).asFlow().mapToList(queryDispatcher)
    }

    override fun <T : Any> subscribeToOne(block: Database.() -> Query<T>): Flow<T> {
        return block(db).asFlow().mapToOne(queryDispatcher)
    }

    override fun <T : Any> subscribeToOneOrNull(block: Database.() -> Query<T>): Flow<T?> {
        return block(db).asFlow().mapToOneOrNull(queryDispatcher)
    }

    private suspend fun <T> dispatch(inTransaction: Boolean, block: suspend Database.() -> T): T {
        // Create a transaction if needed and run the calling block inside it.
        if (inTransaction) {
            return withTransaction { block(db) }
        }

        // If we're currently in a transaction, no need to dispatch
        if (driver.currentTransaction() != null) {
            return block(db)
        }

        // Run on the query dispatcher
        return withContext(queryDispatcher) { block(db) }
    }

    /**
     * Simplified transaction handling for iOS
     * Uses SQLDelight's built-in transaction support
     */
    internal suspend fun <T> withTransaction(block: suspend () -> T): T {
        return withContext(transactionDispatcher) {
            transactionCount.incrementAndGet()
            try {
                db.transactionWithResult {
                    runBlocking {
                        block()
                    }
                }
            } finally {
                transactionCount.decrementAndGet()
            }
        }
    }
}
