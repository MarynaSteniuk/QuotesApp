package ua.steniuk.quotesapp.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import java.io.File

fun getDatabaseBuilder(): RoomDatabase.Builder<QuotesDatabase> {
    val dbDir = File(System.getProperty("user.home"), ".quotes_app").apply { mkdirs() }
    val dbFile = File(dbDir, DATABASE_NAME)
    return Room.databaseBuilder<QuotesDatabase>(
        name = dbFile.absolutePath,
    )
}