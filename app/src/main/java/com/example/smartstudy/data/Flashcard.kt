package com.example.smartstudy.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "flashcards")
data class Flashcard(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val subject: String,
    val front: String,
    val back: String,
    val color: String = "Blue",
    val createdAt: Long = System.currentTimeMillis()
)
