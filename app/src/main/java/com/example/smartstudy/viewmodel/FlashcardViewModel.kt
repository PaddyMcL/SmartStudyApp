package com.example.smartstudy.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartstudy.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FlashcardViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val flashcardDao = database.flashcardDao()
    private val subjectDao = database.subjectDao()

    private val _subjects = MutableStateFlow<List<Subject>>(emptyList())
    val subjects: StateFlow<List<Subject>> = _subjects

    private val _currentSubjectFlashcards = MutableStateFlow<List<Flashcard>>(emptyList())
    val currentSubjectFlashcards: StateFlow<List<Flashcard>> = _currentSubjectFlashcards

    private val _onboardingComplete = MutableStateFlow(false)
    val onboardingComplete: StateFlow<Boolean> = _onboardingComplete

    init { loadSubjects() }

    private fun loadSubjects() {
        viewModelScope.launch {
            subjectDao.getAllSubjects().collect { _subjects.value = it }
        }
    }

    fun setCurrentSubject(subjectName: String) {
        viewModelScope.launch {
            flashcardDao.getFlashcardsBySubject(subjectName).collect { _currentSubjectFlashcards.value = it }
        }
    }

    fun addSubject(name: String) {
        viewModelScope.launch {
            if (subjectDao.getSubjectByName(name) == null) {
                subjectDao.insertSubject(Subject(name = name))
            }
        }
    }

    fun addFlashcard(subject: String, front: String, back: String) {
        viewModelScope.launch {
            val card = Flashcard(subject = subject, front = front, back = back)
            flashcardDao.insertFlashcard(card)
            subjectDao.updateCardCount(subject)
        }
    }

    fun addFlashcardWithColor(subject: String, front: String, back: String, color: String) {
        viewModelScope.launch {
            val card = Flashcard(subject = subject, front = front, back = back, color = color)
            flashcardDao.insertFlashcard(card)
            subjectDao.updateCardCount(subject)
        }
    }

    fun updateFlashcard(flashcard: Flashcard) {
        viewModelScope.launch {
            flashcardDao.updateFlashcard(flashcard)
            setCurrentSubject(flashcard.subject)
        }
    }

    fun updateFlashcardWithColor(flashcard: Flashcard, newFront: String, newBack: String, newColor: String) {
        viewModelScope.launch {
            val updated = flashcard.copy(front = newFront, back = newBack, color = newColor)
            flashcardDao.updateFlashcard(updated)
            setCurrentSubject(updated.subject)
        }
    }

    fun deleteFlashcard(flashcard: Flashcard) {
        viewModelScope.launch {
            flashcardDao.deleteFlashcard(flashcard)
            subjectDao.updateCardCount(flashcard.subject)
        }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            // Get flashcards once instead of collecting
            val flashcards = flashcardDao.getFlashcardsBySubjectOnce(subject.name)
            flashcards.forEach { flashcardDao.deleteFlashcard(it) }

            // Delete the subject
            subjectDao.deleteSubject(subject)

            // Reload subjects
            loadSubjects()
        }
    }

    fun completeOnboarding() { _onboardingComplete.value = true }

    suspend fun getFlashcardByIdSync(id: Int) = flashcardDao.getFlashcardById(id)
}
