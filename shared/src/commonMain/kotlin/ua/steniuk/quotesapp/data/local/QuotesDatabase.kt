package ua.steniuk.quotesapp.data.local

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import ua.steniuk.quotesapp.data.local.dao.AuthorDao
import ua.steniuk.quotesapp.data.local.dao.QuoteDao
import ua.steniuk.quotesapp.data.local.entity.AuthorEntity
import ua.steniuk.quotesapp.data.local.entity.QuoteEntity

const val DATABASE_NAME = "quotes.db"

@Database(
    entities = [AuthorEntity::class, QuoteEntity::class],
    version = 4,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3, spec = Migration2To3::class),
    ],
)
@ConstructedBy(QuotesDatabaseConstructor::class)
abstract class QuotesDatabase : RoomDatabase() {
    abstract fun authorDao(): AuthorDao
    abstract fun quoteDao(): QuoteDao
}

@Suppress("KotlinNoActualForExpect")
expect object QuotesDatabaseConstructor : RoomDatabaseConstructor<QuotesDatabase> {
    override fun initialize(): QuotesDatabase
}

fun getRoomDatabase(builder: RoomDatabase.Builder<QuotesDatabase>): QuotesDatabase {
    return builder
        .addMigrations(MIGRATION_3_4)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}