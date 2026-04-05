package com.example.flashcardapp.data

import androidx.room.*

@Dao
interface FlashcardDao {
    @Query("SELECT * FROM flashcards")
    fun getAllCards(): List<Flashcard>

    @Query("SELECT * FROM flashcards WHERE nextReview <= :currentTime")
    fun getCardsToReview(currentTime: Long): List<Flashcard>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(flashcard: Flashcard)

    @Update
    fun update(flashcard: Flashcard)
}