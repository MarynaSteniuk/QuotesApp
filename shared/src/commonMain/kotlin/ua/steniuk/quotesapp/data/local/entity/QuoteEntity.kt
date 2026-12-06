package ua.steniuk.quotesapp.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "quotes",
    foreignKeys = [
        ForeignKey(
            entity = AuthorEntity::class,
            parentColumns = ["name"],
            childColumns = ["authorName"],
        )
    ],
    indices = [Index(value = ["authorName"])],
)
data class QuoteEntity(
    @PrimaryKey val id: Int,
    val content: String,
    val authorName: String,
    @ColumnInfo(defaultValue = "0") val savedAt: Long = 0,
)