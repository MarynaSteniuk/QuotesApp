package ua.steniuk.quotesapp.data.local.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "authors",
    indices = [Index(value = ["lastName"])],
)
data class AuthorEntity(
    @PrimaryKey val name: String,
    val firstName: String,
    val lastName: String,
)