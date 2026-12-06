package ua.steniuk.quotesapp.data.local

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

@RenameColumn(tableName = "quotes", fromColumnName = "text", toColumnName = "content")
class Migration2To3 : AutoMigrationSpec

val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `authors_new` (`name` TEXT NOT NULL, `firstName` TEXT NOT NULL, " +
                    "`lastName` TEXT NOT NULL, PRIMARY KEY(`name`))"
        )
        connection.execSQL(
            "INSERT INTO `authors_new` (`name`, `firstName`, `lastName`) " +
                    "SELECT `name`, " +
                    "CASE WHEN instr(`name`, ' ') > 0 THEN substr(`name`, 1, instr(`name`, ' ') - 1) ELSE `name` END, " +
                    "CASE WHEN instr(`name`, ' ') > 0 THEN substr(`name`, instr(`name`, ' ') + 1) ELSE '' END " +
                    "FROM `authors`"
        )
        connection.execSQL("DROP TABLE `authors`")
        connection.execSQL("ALTER TABLE `authors_new` RENAME TO `authors`")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_authors_lastName` ON `authors` (`lastName`)")
    }
}