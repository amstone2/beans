package org.beans.db

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import org.beans.BeansAppDatabase

actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver =
        AndroidSqliteDriver(
            schema = BeansAppDatabase.Schema,
            context = context,
            name = "app.db",
            callback = object : AndroidSqliteDriver.Callback(BeansAppDatabase.Schema) {
                // SQLite ignores foreign keys unless they are enabled per connection.
                override fun onConfigure(db: SupportSQLiteDatabase) {
                    super.onConfigure(db)
                    db.setForeignKeyConstraintsEnabled(true)
                }
            },
        )
}
