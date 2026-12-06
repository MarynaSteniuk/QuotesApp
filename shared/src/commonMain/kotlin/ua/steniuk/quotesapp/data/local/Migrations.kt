package ua.steniuk.quotesapp.data.local

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec

@RenameColumn(tableName = "quotes", fromColumnName = "text", toColumnName = "content")
class Migration2To3 : AutoMigrationSpec