package com.example.smartstudy.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcard(flashcard: Flashcard)

    @Update
    suspend fun updateFlashcard(flashcard: Flashcard)

    @Delete
    suspend fun deleteFlashcard(flashcard: Flashcard)

    @Query("SELECT * FROM flashcards WHERE subject = :subject ORDER BY createdAt DESC")
    fun getFlashcardsBySubject(subject: String): Flow<List<Flashcard>>

    @Query("SELECT * FROM flashcards WHERE id = :id")
    suspend fun getFlashcardById(id: Int): Flashcard?

    @Query("SELECT * FROM flashcards WHERE subject = :subjectName")
    suspend fun getFlashcardsBySubjectOnce(subjectName: String): List<Flashcard>

}

