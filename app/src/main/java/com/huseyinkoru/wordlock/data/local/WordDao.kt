package com.huseyinkoru.wordlock.data.local

import androidx.room.*
import com.huseyinkoru.wordlock.data.model.Word
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {

    @Query("SELECT * FROM words WHERE isCurrent = 1 LIMIT 1")
    fun getCurrentWordFlow(): Flow<Word?>

    @Query("SELECT * FROM words WHERE isCurrent = 1 LIMIT 1")
    suspend fun getCurrentWordSync(): Word?

    @Query("SELECT * FROM words WHERE isLearned = 1 ORDER BY lastShownTimestamp DESC")
    fun getLearnedWords(): Flow<List<Word>>

    @Query("SELECT * FROM words ORDER BY id ASC")
    fun getAllWords(): Flow<List<Word>>

    @Query("SELECT * FROM words WHERE isLearned = 0 AND id != :excludeId ORDER BY exposureCount ASC, id ASC LIMIT 1")
    suspend fun getNextUnlearnedWord(excludeId: Long): Word?

    @Query("SELECT * FROM words WHERE isLearned = 0 AND level = :level AND id != :excludeId ORDER BY exposureCount ASC, id ASC LIMIT 1")
    suspend fun getNextUnlearnedWordByLevel(level: String, excludeId: Long): Word?

    @Query("SELECT COUNT(*) FROM words")
    suspend fun getWordCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(words: List<Word>)

    @Update
    suspend fun update(word: Word)

    @Query("UPDATE words SET isCurrent = 0 WHERE isCurrent = 1")
    suspend fun clearCurrentWord()

    @Query("UPDATE words SET isCurrent = 1, lastShownTimestamp = :timestamp WHERE id = :wordId")
    suspend fun setCurrentWord(wordId: Long, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE words SET exposureCount = exposureCount + 1 WHERE id = :wordId")
    suspend fun incrementExposure(wordId: Long)

    @Query("UPDATE words SET isLearned = 1, isCurrent = 0 WHERE id = :wordId")
    suspend fun markAsLearned(wordId: Long)
}
