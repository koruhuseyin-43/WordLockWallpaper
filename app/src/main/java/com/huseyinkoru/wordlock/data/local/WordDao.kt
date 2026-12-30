package com.huseyinkoru.wordlock.data.local

import androidx.room.*
import com.huseyinkoru.wordlock.data.model.Word
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {

    // ── Temel Sorgular ──────────────────────────────────────────────────

    @Query("SELECT * FROM words WHERE isActive = 1 LIMIT 1")
    fun getActiveWordFlow(): Flow<Word?>

    @Query("SELECT * FROM words WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveWordSync(): Word?

    @Query("SELECT * FROM words WHERE id = :wordId LIMIT 1")
    suspend fun getWordById(wordId: Long): Word?

    @Query("SELECT * FROM words WHERE isLearned = 1 AND isSkippedKnown = 0 ORDER BY lastReviewTime DESC")
    fun getLearnedWords(): Flow<List<Word>>

    @Query("SELECT * FROM words WHERE isSkippedKnown = 1 ORDER BY lastReviewTime DESC")
    fun getSkippedWords(): Flow<List<Word>>

    @Query("SELECT * FROM words WHERE isAvailable = 1 AND isLearned = 0 AND isSkippedKnown = 0 ORDER BY nextReviewTime ASC")
    fun getActivePoolWordsFlow(): Flow<List<Word>>

    @Query("SELECT * FROM words ORDER BY addedWeek ASC, id ASC")
    fun getAllWords(): Flow<List<Word>>

    @Query("SELECT COUNT(*) FROM words")
    suspend fun getWordCount(): Int

    @Query("SELECT COUNT(*) FROM words WHERE isAvailable = 1 AND isLearned = 0 AND isSkippedKnown = 0")
    suspend fun getActivePoolCount(): Int

    @Query("SELECT COUNT(*) FROM words WHERE isAvailable = 1 AND isLearned = 0 AND isSkippedKnown = 0 AND (:level = 'ALL' OR level = :level)")
    suspend fun getActivePoolCountByLevel(level: String): Int

    @Query("SELECT COUNT(*) FROM words WHERE isAvailable = 0 AND isLearned = 0 AND isSkippedKnown = 0")
    suspend fun getUnactivatedCount(): Int

    @Query("SELECT COUNT(*) FROM words WHERE isAvailable = 0 AND isLearned = 0 AND isSkippedKnown = 0 AND (:level = 'ALL' OR level = :level)")
    suspend fun getUnactivatedCountByLevel(level: String): Int

    @Query("SELECT EXISTS(SELECT 1 FROM words WHERE LOWER(english) = LOWER(:english))")
    suspend fun wordExists(english: String): Boolean

    // ── SM-2 Tekrar Sorguları ────────────────────────────────────────────

    @Query("""
        SELECT * FROM words 
        WHERE isAvailable = 1 AND isLearned = 0 AND isSkippedKnown = 0 
          AND (:level = 'ALL' OR level = :level)
          AND nextReviewTime <= :now
        ORDER BY CASE WHEN repetitionStage > 0 THEN 0 ELSE 1 END, nextReviewTime ASC, id ASC
        LIMIT 1
    """)
    suspend fun getWordDueForReview(now: Long, level: String = "ALL"): Word?

    @Query("""
        SELECT * FROM words 
        WHERE isAvailable = 1 AND isLearned = 0 AND isSkippedKnown = 0 
          AND (:level = 'ALL' OR level = :level)
          AND id != :excludeId AND nextReviewTime <= :now
        ORDER BY CASE WHEN repetitionStage > 0 THEN 0 ELSE 1 END, nextReviewTime ASC, id ASC
        LIMIT 1
    """)
    suspend fun getOtherWordDueForReview(excludeId: Long, now: Long, level: String = "ALL"): Word?

    @Query("""
        SELECT * FROM words 
        WHERE isAvailable = 1 AND repetitionStage = 0 AND isLearned = 0 AND isSkippedKnown = 0
          AND (:level = 'ALL' OR level = :level)
        ORDER BY addedWeek ASC, id ASC
        LIMIT 1
    """)
    suspend fun getNextNewWord(level: String = "ALL"): Word?

    @Query("""
        SELECT * FROM words 
        WHERE isAvailable = 1 AND isLearned = 0 AND isSkippedKnown = 0
          AND (:level = 'ALL' OR level = :level)
          AND id != :excludeId
        ORDER BY nextReviewTime ASC, id ASC
        LIMIT 1
    """)
    suspend fun getNextAvailableWordExcluding(excludeId: Long, level: String = "ALL"): Word?

    @Query("""
        SELECT * FROM words
        WHERE isAvailable = 1 AND isLearned = 0 AND isSkippedKnown = 0
          AND (:level = 'ALL' OR level = :level)
          AND id != :excludeId
        ORDER BY lastReviewTime ASC, nextReviewTime ASC, id ASC
        LIMIT 1
    """)
    suspend fun getLeastRecentlyShownWordExcluding(excludeId: Long, level: String = "ALL"): Word?

    @Query("""
        SELECT MIN(nextReviewTime) FROM words
        WHERE isAvailable = 1 AND isLearned = 0 AND isSkippedKnown = 0
          AND (:level = 'ALL' OR level = :level)
          AND repetitionStage > 0
    """)
    suspend fun getEarliestNextReviewTimeByLevel(level: String = "ALL"): Long?

    // ── Haftalık Kelime Sınavı Sorguları ─────────────────────────────────

    @Query("""
        SELECT * FROM words 
        WHERE isAvailable = 1 AND isSkippedKnown = 0
          AND (:level = 'ALL' OR level = :level)
          AND (totalExposures >= 1 OR repetitionStage >= 1)
        ORDER BY wrongAnswerCount DESC, RANDOM()
        LIMIT :count
    """)
    suspend fun getWordsForQuiz(count: Int = 5, level: String = "ALL"): List<Word>

    @Query("""
        SELECT * FROM words 
        WHERE isSkippedKnown = 0 AND (:level = 'ALL' OR level = :level)
        ORDER BY isAvailable DESC, RANDOM()
        LIMIT :count
    """)
    suspend fun getFallbackQuizWords(count: Int = 5, level: String = "ALL"): List<Word>

    @Query("""
        SELECT * FROM words 
        WHERE id != :excludeId
        ORDER BY RANDOM()
        LIMIT 3
    """)
    suspend fun getRandomWordsExcluding(excludeId: Long): List<Word>

    // ── Yazma Operasyonları ──────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(words: List<Word>)

    @Update
    suspend fun update(word: Word)

    @Query("UPDATE words SET isActive = 0 WHERE isActive = 1")
    suspend fun clearActiveWord()

    @Query("""
        UPDATE words 
        SET isActive = 1, sessionExposures = 0, lastReviewTime = :now
        WHERE id = :wordId
    """)
    suspend fun setActiveWord(wordId: Long, now: Long = System.currentTimeMillis())

    @Query("""
        UPDATE words 
        SET sessionExposures = sessionExposures + 1,
            totalExposures = totalExposures + 1,
            lastReviewTime = :now
        WHERE id = :wordId
    """)
    suspend fun incrementSessionExposure(wordId: Long, now: Long = System.currentTimeMillis())

    @Query("""
        UPDATE words 
        SET repetitionStage = :stage,
            nextReviewTime = :nextTime,
            lastReviewTime = :now,
            sessionExposures = 0,
            easeFactor = :easeFactor
        WHERE id = :wordId
    """)
    suspend fun updateReviewSchedule(
        wordId: Long,
        stage: Int,
        nextTime: Long,
        now: Long,
        easeFactor: Float
    )

    @Query("UPDATE words SET isLearned = 1, isActive = 0, sessionExposures = 0 WHERE id = :wordId")
    suspend fun markAsLearned(wordId: Long)

    @Query("UPDATE words SET isSkippedKnown = 1, isActive = 0, isAvailable = 0, sessionExposures = 0, lastReviewTime = :now WHERE id = :wordId")
    suspend fun markAsSkippedKnown(wordId: Long, now: Long = System.currentTimeMillis())

    @Query("UPDATE words SET isSkippedKnown = 0, isAvailable = 1, repetitionStage = 0, nextReviewTime = 0 WHERE id = :wordId")
    suspend fun restoreSkippedWord(wordId: Long)

    @Query("""
        UPDATE words 
        SET wrongAnswerCount = wrongAnswerCount + 1,
            lastQuizResult = 0,
            repetitionStage = :newStage,
            easeFactor = :newEaseFactor,
            nextReviewTime = :nextTime
        WHERE id = :wordId
    """)
    suspend fun recordWrongAnswerWithPenalty(
        wordId: Long,
        newStage: Int,
        newEaseFactor: Float,
        nextTime: Long
    )

    @Query("UPDATE words SET lastQuizResult = 1 WHERE id = :wordId")
    suspend fun recordCorrectAnswer(wordId: Long)

    @Query("""
        UPDATE words SET isAvailable = 1 
        WHERE id IN (
            SELECT id FROM words 
            WHERE isAvailable = 0 AND isLearned = 0 AND isSkippedKnown = 0
              AND (:level = 'ALL' OR level = :level)
            ORDER BY id ASC
            LIMIT :count
        )
    """)
    suspend fun activateNextWords(count: Int = 7, level: String = "ALL")

    @Query("""
        UPDATE words SET 
            repetitionStage = 0,
            easeFactor = 2.5,
            nextReviewTime = 0,
            lastReviewTime = 0,
            sessionExposures = 0,
            totalExposures = 0,
            wrongAnswerCount = 0,
            lastQuizResult = NULL,
            isActive = 0,
            isLearned = 0,
            isSkippedKnown = 0,
            isAvailable = 0
    """)
    suspend fun resetAllProgress()
}
