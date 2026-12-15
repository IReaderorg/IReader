package ireader.data.core

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import app.cash.sqldelight.Query
import app.cash.sqldelight.Transacter
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlPreparedStatement
import app.cash.sqldelight.db.SqlSchema
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * SQLDelight [SqlDriver] backed by official Jetpack `androidx.sqlite:sqlite-bundled`
 * ([BundledSQLiteDriver]).
 *
 * Used on Android 8–10 (API 26–29) where the platform SQLite predates 3.24 (`UPSERT`),
 * replacing the unmaintained `com.github.requery:sqlite-android` fork with a consistent
 * modern SQLite build maintained by AndroidX.
 */
internal class BundledAndroidSqlDriver(
    databaseFile: File,
    schema: SqlSchema<QueryResult.Value<Unit>>,
) : SqlDriver {

    private val driver = BundledSQLiteDriver()
    private val connection: SQLiteConnection
    private val lock = Any()
    private val transactions = ThreadLocal<Transaction>()
    private val listeners = ConcurrentHashMap<String, MutableSet<Query.Listener>>()

    init {
        databaseFile.parentFile?.mkdirs()
        connection = driver.open(databaseFile.absolutePath)
        configurePragmas()
        migrateIfNeeded(schema)
    }

    private fun configurePragmas() {
        synchronized(lock) {
            execPragma("PRAGMA journal_mode = WAL")
            execPragma("PRAGMA foreign_keys = ON")
            execPragma("PRAGMA synchronous = NORMAL")
            execPragma("PRAGMA temp_store = MEMORY")
            execPragma("PRAGMA cache_size = -64000")
            execPragma("PRAGMA mmap_size = 268435456")
        }
    }

    private fun execPragma(sql: String) {
        try {
            connection.prepare(sql).use { it.step() }
        } catch (_: Exception) {
            // Best-effort tuning PRAGMAs
        }
    }

    private fun migrateIfNeeded(schema: SqlSchema<QueryResult.Value<Unit>>) {
        synchronized(lock) {
            val currentVersion = connection.prepare("PRAGMA user_version").use { stmt ->
                if (stmt.step()) stmt.getLong(0) else 0L
            }
            if (currentVersion == 0L) {
                schema.create(this)
                execPragma("PRAGMA user_version = ${schema.version}")
            } else if (currentVersion < schema.version) {
                schema.migrate(this, currentVersion, schema.version)
                execPragma("PRAGMA user_version = ${schema.version}")
            }
        }
    }

    override fun execute(
        identifier: Int?,
        sql: String,
        parameters: Int,
        binders: (SqlPreparedStatement.() -> Unit)?,
    ): QueryResult<Long> = synchronized(lock) {
        connection.prepare(sql).use { stmt ->
            if (binders != null) {
                BundledPreparedStatement(stmt).binders()
            }
            stmt.step()
        }
        val changes = connection.prepare("SELECT changes()").use { stmt ->
            if (stmt.step()) stmt.getLong(0) else 0L
        }
        QueryResult.Value(changes)
    }

    override fun <R> executeQuery(
        identifier: Int?,
        sql: String,
        mapper: (SqlCursor) -> QueryResult<R>,
        parameters: Int,
        binders: (SqlPreparedStatement.() -> Unit)?,
    ): QueryResult<R> = synchronized(lock) {
        connection.prepare(sql).use { stmt ->
            if (binders != null) {
                BundledPreparedStatement(stmt).binders()
            }
            mapper(BundledSqlCursor(stmt))
        }
    }

    override fun newTransaction(): QueryResult<Transacter.Transaction> = synchronized(lock) {
        val enclosing = transactions.get()
        val transaction = Transaction(enclosing)
        transactions.set(transaction)
        if (enclosing == null) {
            connection.prepare("BEGIN IMMEDIATE").use { it.step() }
        }
        QueryResult.Value(transaction)
    }

    override fun currentTransaction(): Transacter.Transaction? = transactions.get()

    override fun addListener(vararg queryKeys: String, listener: Query.Listener) {
        queryKeys.forEach { key ->
            listeners.computeIfAbsent(key) { ConcurrentHashMap.newKeySet() }.add(listener)
        }
    }

    override fun removeListener(vararg queryKeys: String, listener: Query.Listener) {
        queryKeys.forEach { key ->
            listeners[key]?.remove(listener)
        }
    }

    override fun notifyListeners(vararg queryKeys: String) {
        val notified = HashSet<Query.Listener>()
        queryKeys.forEach { key ->
            listeners[key]?.forEach { listener ->
                if (notified.add(listener)) {
                    listener.queryResultsChanged()
                }
            }
        }
    }

    override fun close() = synchronized(lock) {
        connection.close()
    }

    private inner class Transaction(
        override val enclosingTransaction: Transaction?,
    ) : Transacter.Transaction() {
        override fun endTransaction(successful: Boolean): QueryResult<Unit> = synchronized(lock) {
            if (enclosingTransaction == null) {
                val sql = if (successful) "COMMIT" else "ROLLBACK"
                connection.prepare(sql).use { it.step() }
            }
            transactions.set(enclosingTransaction)
            QueryResult.Unit
        }
    }

    private class BundledPreparedStatement(
        private val stmt: SQLiteStatement,
    ) : SqlPreparedStatement {
        override fun bindBytes(index: Int, bytes: ByteArray?) {
            val pos = index + 1
            if (bytes == null) stmt.bindNull(pos) else stmt.bindBlob(pos, bytes)
        }

        override fun bindLong(index: Int, long: Long?) {
            val pos = index + 1
            if (long == null) stmt.bindNull(pos) else stmt.bindLong(pos, long)
        }

        override fun bindDouble(index: Int, double: Double?) {
            val pos = index + 1
            if (double == null) stmt.bindNull(pos) else stmt.bindDouble(pos, double)
        }

        override fun bindString(index: Int, string: String?) {
            val pos = index + 1
            if (string == null) stmt.bindNull(pos) else stmt.bindText(pos, string)
        }

        override fun bindBoolean(index: Int, boolean: Boolean?) {
            val pos = index + 1
            if (boolean == null) stmt.bindNull(pos) else stmt.bindLong(pos, if (boolean) 1L else 0L)
        }
    }

    private class BundledSqlCursor(
        private val stmt: SQLiteStatement,
    ) : SqlCursor {
        override fun next(): QueryResult<Boolean> = QueryResult.Value(stmt.step())
        override fun getString(index: Int): String? = if (stmt.isNull(index)) null else stmt.getText(index)
        override fun getLong(index: Int): Long? = if (stmt.isNull(index)) null else stmt.getLong(index)
        override fun getBytes(index: Int): ByteArray? = if (stmt.isNull(index)) null else stmt.getBlob(index)
        override fun getDouble(index: Int): Double? = if (stmt.isNull(index)) null else stmt.getDouble(index)
        override fun getBoolean(index: Int): Boolean? = if (stmt.isNull(index)) null else stmt.getLong(index) != 0L
    }
}
