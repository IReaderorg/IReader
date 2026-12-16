package ireader.data.core

import androidx.paging.PagingSource
import app.cash.sqldelight.ExecutableQuery
import app.cash.sqldelight.Query
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.coroutines.mapToOne
import app.cash.sqldelight.coroutines.mapToOneOrNull
import data.DatabaseMigrations
import ir.kazemcodes.infinityreader.Database
import ireader.core.log.Log
import ireader.domain.preferences.prefs.AppPreferences
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AndroidDatabaseHandler(
    val db: Database,
    private val driver: SqlDriver,
    val queryDispatcher: CoroutineDispatcher = Dispatchers.IO,
    val transactionDispatcher: CoroutineDispatcher = queryDispatcher,
    val preferencesHelper: AppPreferences
) : DatabaseHandler {

    val suspendingTransactionId = ThreadLocal<Int>()
    
    override suspend fun checkpoint() {
        withContext(queryDispatcher) {
            try {
                // Execute WAL checkpoint to flush data to main database file
                driver.execute(null, "PRAGMA wal_checkpoint(TRUNCATE)", 0)
                Log.debug { "[AndroidDatabaseHandler] WAL checkpoint completed successfully" }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.warn(e, "[AndroidDatabaseHandler] WAL checkpoint failed")
            }
        }
    }
    
    override fun initialize() {
        try {
            // Get current version from preferences
            val oldVersion = preferencesHelper.database_version().get()
            val currentVersion = DatabaseMigrations.CURRENT_VERSION

            // Apply migrations if needed
            if (oldVersion < currentVersion) {
                try {
                    DatabaseMigrations.migrate(driver, oldVersion)
                    
                    // Update the stored version
                    preferencesHelper.database_version().set(currentVersion)
                    Log.info { "[AndroidDatabaseHandler] Migrated database from v$oldVersion to v$currentVersion" }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.warn(e, "[AndroidDatabaseHandler] Migration failed, attempting recovery")
                    // Try to recover by forcing view creation
                    try {
                        DatabaseMigrations.ensureRequiredColumns(driver)
                        DatabaseMigrations.forceViewReinit(driver)
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (recErr: Exception) {
                        Log.error(recErr, "[AndroidDatabaseHandler] Migration recovery failed")
                    }
                }
            } else {
                // Even if no migration is needed, ensure required columns and views exist
                DatabaseMigrations.ensureRequiredColumns(driver)
                DatabaseMigrations.initializeViewsDirectly(driver)
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error(e, "[AndroidDatabaseHandler] Database initialization failed")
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
            Log.info { "[AndroidDatabaseHandler] Database repaired successfully" }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error(e, "[AndroidDatabaseHandler] Database repair failed")
        }
    }
    
    override fun verifyDatabaseIntegrity(): Boolean {
        return try {
            // Check if required tables exist and are accessible
            val requiredTables = listOf(
                "book",
                "chapter",
                "categories",
                "bookcategories",
                "catalog",           // Sources table
                "plugin"             // Plugins table
            )
            
            for (table in requiredTables) {
                // Try to query each table - if it doesn't exist, this will throw
                driver.executeQuery(
                    identifier = null,
                    sql = "SELECT COUNT(*) FROM $table",
                    mapper = { cursor -> cursor.next() },
                    parameters = 0
                )
            }
            
            // All tables exist and are accessible
            true
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            // Database corruption detected - one or more tables are missing or corrupted
            ireader.core.log.Log.error("Database integrity check failed: ${e.message}", e)
            false
        }
    }

    override suspend fun <T> await(inTransaction: Boolean, block: suspend Database.() -> T): T {
        return dispatch(inTransaction, block)
    }

    override suspend fun <T : Any> awaitList(
        inTransaction: Boolean,
        block: suspend Database.() -> Query<T>,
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
        block: suspend Database.() -> Query<T>,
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
        block: suspend Database.() -> Query<T>,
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

    fun <T : Any> subscribeToPagingSource(
        countQuery: Database.() -> Query<Long>,
        queryProvider: Database.(Long, Long) -> Query<T>,
    ): PagingSource<Long, T> {
        return QueryPagingSource(
            handler = this,
            countQuery = countQuery,
            queryProvider = { limit, offset ->
                queryProvider.invoke(db, limit, offset)
            },
        )
    }

    private suspend fun <T> dispatch(inTransaction: Boolean, block: suspend Database.() -> T): T {
        // Create a transaction if needed and run the calling block inside it.
        if (inTransaction) {
            return withTransaction { block(db) }
        }

        // If we're currently in the transaction thread, there's no need to dispatch our query.
        if (driver.currentTransaction() != null) {
            return block(db)
        }

        // Get the current database context and run the calling block.
        val context = getCurrentDatabaseContext()
        return withContext(context) { block(db) }
    }
}
