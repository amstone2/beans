package org.beans.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import org.beans.BeansAppDatabase

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(
            schema = BeansAppDatabase.Schema,
            name = "app.db",
            // SQLite ignores foreign keys unless they are enabled per connection.
            onConfiguration = { config ->
                config.copy(
                    extendedConfig = config.extendedConfig.copy(foreignKeyConstraints = true)
                )
            },
        )
}
