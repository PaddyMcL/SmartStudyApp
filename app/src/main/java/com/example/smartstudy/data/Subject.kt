package com.example.smartstudy.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val cardCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)