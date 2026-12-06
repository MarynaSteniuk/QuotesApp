package ua.steniuk.quotesapp.data.local

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        schemaDirectoryPath = Path.of("schemas"),
        databasePath = Files.createTempDirectory("migration-test").resolve("test.db"),
        driver = BundledSQLiteDriver(),
        databaseClass = QuotesDatabase::class,
        databaseFactory = { QuotesDatabaseConstructor.initialize() },
    )

    @Test
    fun migrate1To2_oldRowsGetDefaultSavedAt() = runTest {
        helper.createDatabase(1).apply {
            execSQL("INSERT INTO authors (name) VALUES ('Albert Einstein')")
            execSQL("INSERT INTO quotes (id, text, authorName) VALUES (1, 'Life is like riding a bicycle', 'Albert Einstein')")
            close()
        }

        val connection = helper.runMigrationsAndValidate(2)

        connection.querySingleRow("SELECT text, authorName, savedAt FROM quotes WHERE id = 1") {
            assertEquals("Life is like riding a bicycle", getText(0))
            assertEquals("Albert Einstein", getText(1))
            assertEquals(0, getLong(2))
        }
        connection.close()
    }

    @Test
    fun migrate2To3_renamesTextToContent() = runTest {
        helper.createDatabase(2).apply {
            execSQL("INSERT INTO authors (name) VALUES ('Steve Jobs')")
            execSQL("INSERT INTO quotes (id, text, authorName, savedAt) VALUES (1, 'Stay hungry, stay foolish', 'Steve Jobs', 500)")
            close()
        }

        val connection = helper.runMigrationsAndValidate(3)

        connection.querySingleRow("SELECT content, authorName, savedAt FROM quotes WHERE id = 1") {
            assertEquals("Stay hungry, stay foolish", getText(0))
            assertEquals("Steve Jobs", getText(1))
            assertEquals(500, getLong(2))
        }
        connection.close()
    }
    @Test
    fun migrate3To4_splitsAuthorNameAndKeepsQuotes() = runTest {
        helper.createDatabase(3).apply {
            execSQL("INSERT INTO authors (name) VALUES ('Albert Einstein')")
            execSQL("INSERT INTO authors (name) VALUES ('Rumi')")
            execSQL("INSERT INTO quotes (id, content, authorName, savedAt) VALUES (5, 'Imagination is everything', 'Albert Einstein', 100)")
            execSQL("INSERT INTO quotes (id, content, authorName, savedAt) VALUES (7, 'What you seek is seeking you', 'Rumi', 200)")
            close()
        }

        val connection = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

        connection.querySingleRow("SELECT firstName, lastName FROM authors WHERE name = 'Albert Einstein'") {
            assertEquals("Albert", getText(0))
            assertEquals("Einstein", getText(1))
        }
        connection.querySingleRow("SELECT firstName, lastName FROM authors WHERE name = 'Rumi'") {
            assertEquals("Rumi", getText(0))
            assertEquals("", getText(1))
        }
        connection.querySingleRow("SELECT COUNT(*) FROM quotes WHERE id IN (5, 7)") {
            assertEquals(2, getLong(0))
        }
        connection.querySingleRow("SELECT COUNT(*) FROM quotes INNER JOIN authors ON authors.name = quotes.authorName") {
            assertEquals(2, getLong(0))
        }
        connection.close()
    }

    @Test
    fun migrateAll_from1To4() = runTest {
        helper.createDatabase(1).apply {
            execSQL("INSERT INTO authors (name) VALUES ('Albert Einstein')")
            execSQL("INSERT INTO quotes (id, text, authorName) VALUES (1, 'Life is like riding a bicycle', 'Albert Einstein')")
            close()
        }

        val connection = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

        connection.querySingleRow(
            "SELECT quotes.id, quotes.content, quotes.savedAt, authors.firstName, authors.lastName " +
                    "FROM quotes INNER JOIN authors ON authors.name = quotes.authorName"
        ) {
            assertEquals(1, getLong(0))
            assertEquals("Life is like riding a bicycle", getText(1))
            assertEquals(0, getLong(2))
            assertEquals("Albert", getText(3))
            assertEquals("Einstein", getText(4))
        }
        connection.close()
    }
    private fun SQLiteConnection.querySingleRow(sql: String, block: SQLiteStatement.() -> Unit) {
        prepare(sql).use { statement ->
            assertTrue(statement.step(), "Expected a row for: $sql")
            statement.block()
        }
    }
}