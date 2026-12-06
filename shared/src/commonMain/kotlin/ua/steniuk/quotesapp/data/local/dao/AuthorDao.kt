package ua.steniuk.quotesapp.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow
import ua.steniuk.quotesapp.data.local.entity.AuthorEntity
import ua.steniuk.quotesapp.data.local.entity.AuthorWithQuotes

@Dao
interface AuthorDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(author: AuthorEntity)

    @Delete
    suspend fun delete(author: AuthorEntity)

    @Query("SELECT * FROM authors ORDER BY name")
    fun observeAll(): Flow<List<AuthorEntity>>

    @Transaction
    @Query("SELECT * FROM authors ORDER BY name")
    fun observeAuthorsWithQuotes(): Flow<List<AuthorWithQuotes>>
}