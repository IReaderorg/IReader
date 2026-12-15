@file:JvmName("AndroidDatabaseDriverFactoryKt")

package ireader.data.core

import android.app.Application
import android.os.Build
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import ir.kazemcodes.infinityreader.Database

internal fun sqliteOpenHelperFactory(): SupportSQLiteOpenHelper.Factory {
    return FrameworkSQLiteOpenHelperFactory()
}

actual class DatabaseDriverFactory constructor(
    private val app: Application
) {

    actual fun create(): SqlDriver {
        val schema = Database.Schema

        // Chapter UPSERTs require SQLite 3.24+. Android 10 (API 29) and earlier ship older system
        // SQLite engines, so use official Jetpack androidx.sqlite:sqlite-bundled on API < 30.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return BundledAndroidSqlDriver(
                databaseFile = app.getDatabasePath("ireader.db"),
                schema = schema,
            )
        }

        val configuration = SupportSQLiteOpenHelper.Configuration.builder(app)
            .name("ireader.db")
            .callback(object : AndroidSqliteDriver.Callback(schema) {
                override fun onConfigure(db: SupportSQLiteDatabase) {
                    super.onConfigure(db)
                    db.enableWriteAheadLogging()
                    db.setForeignKeyConstraintsEnabled(true)
                    try {
                        db.execSQL("PRAGMA synchronous = NORMAL")
                        db.execSQL("PRAGMA temp_store = MEMORY")
                        db.execSQL("PRAGMA cache_size = -64000")
                        db.execSQL("PRAGMA mmap_size = 268435456")
                    } catch (_: Exception) {
                        // Ignore PRAGMA errors on older SQLite engines
                    }
                }

                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    AndroidDatabaseOptimizations.applyOptimalPragmas(db)
                }
            })
            .build()

        val openHelper = sqliteOpenHelperFactory().create(configuration)
        return AndroidSqliteDriver(openHelper)
    }
}
