package ua.steniuk.quotesapp.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import ua.steniuk.quotesapp.data.local.entity.QuoteEntity
import ua.steniuk.quotesapp.data.local.entity.QuoteWithAuthor

@Dao
interface QuoteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(quote: QuoteEntity)

    @Update
    suspend fun update(quote: QuoteEntity)

    @Query("DELETE FROM quotes WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM quotes ORDER BY id")
    fun observeAll(): Flow<List<QuoteEntity>>

    @Query("SELECT id FROM quotes")
    fun observeIds(): Flow<List<Int>>

    @Transaction
    @Query("SELECT * FROM quotes ORDER BY savedAt DESC")
    fun observeQuotesWithAuthor(): Flow<List<QuoteWithAuthor>>
}