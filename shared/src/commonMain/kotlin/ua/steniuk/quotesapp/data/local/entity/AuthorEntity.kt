package ua.steniuk.quotesapp.data.local.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "authors")
data class AuthorEntity(
    @PrimaryKey val name: String,
)