package com.huseyinkoru.wordlock.data.repository

import android.content.Context
import com.huseyinkoru.wordlock.data.api.GrammarApiService
import com.huseyinkoru.wordlock.data.api.ImageService
import com.huseyinkoru.wordlock.data.api.WordApiService
import com.huseyinkoru.wordlock.data.local.AppDatabase
import com.huseyinkoru.wordlock.data.local.PreferenceHelper
import com.huseyinkoru.wordlock.data.local.WordDao
import com.huseyinkoru.wordlock.data.model.GrammarQuestion
import com.huseyinkoru.wordlock.data.model.Word
import com.huseyinkoru.wordlock.engine.SpacedRepetitionEngine
import kotlinx.coroutines.flow.Flow
import java.io.File

class WordRepository(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val dao: WordDao = db.wordDao()
    private val prefs = PreferenceHelper(context)
    private val imageService = ImageService(context)
    private val wordApiService = WordApiService(context)
    private val grammarApiService = GrammarApiService(context)

    val activeWordFlow: Flow<Word?> = dao.getActiveWordFlow()
    val activePoolFlow: Flow<List<Word>> = dao.getActivePoolWordsFlow()
    val learnedWordsFlow: Flow<List<Word>> = dao.getLearnedWords()
    val allWordsFlow: Flow<List<Word>> = dao.getAllWords()
    val skippedWordsFlow: Flow<List<Word>> = dao.getSkippedWords()

    suspend fun getActiveWord(): Word? = dao.getActiveWordSync()

    private suspend fun activateWord(wordId: Long, now: Long) {
        dao.clearActiveWord()
        dao.setActiveWord(wordId, now)
        prefs.setLastWordSwitchTime(now)
    }

    private suspend fun completeWordTurn(word: Word, now: Long, level: String) {
        val (nextTime, newStage, newEase) = SpacedRepetitionEngine.computeNextReview(
            word = word,
            now = now,
            quizCorrect = null
        )

        if (SpacedRepetitionEngine.isLearned(newStage)) {
            dao.markAsLearned(word.id)
            ensurePoolHealthy(level)
        } else {
            dao.updateReviewSchedule(word.id, newStage, nextTime, now, newEase)
        }
    }

    private suspend fun pickNextCandidateFromLevel(excludeId: Long, now: Long, level: String): Word? {
        val due = if (excludeId > 0L) {
            dao.getOtherWordDueForReview(excludeId, now, level)
        } else {
            dao.getWordDueForReview(now, level)
        }
        if (due != null) return due

        val newWord = dao.getNextNewWord(level)?.takeIf { it.id != excludeId }
        if (newWord != null) return newWord

        return dao.getLeastRecentlyShownWordExcluding(excludeId, level)
    }

    private suspend fun pickNextCandidate(excludeId: Long, now: Long, level: String): Word? {
        pickNextCandidateFromLevel(excludeId, now, level)?.let { return it }
        if (level != "ALL") {
            pickNextCandidateFromLevel(excludeId, now, "ALL")?.let { return it }
        }
        return dao.getActiveWordSync()
    }

    /**
     * Telefon kilidi her açıldığında çağrılır (hem süre bazlı hem kilit açılış sayısına göre hibrit rotasyon).
     */
    suspend fun onScreenUnlocked(level: String = prefs.getSelectedLevel()): Boolean {
        val now = System.currentTimeMillis()
        val rotationMs = prefs.getRotationMinutes() * 60_000L
        ensurePoolHealthy(level)

        val current = dao.getActiveWordSync() ?: return selectWordToShow(now, level) != null

        if (prefs.getLastWordSwitchTime() == 0L) {
            prefs.setLastWordSwitchTime(if (current.lastReviewTime > 0L) current.lastReviewTime else now)
        }

        if (level != "ALL" && !current.level.equals(level, ignoreCase = true) && dao.getActivePoolCountByLevel(level) > 0) {
            val next = pickNextCandidate(current.id, now, level)
            if (next != null && next.id != current.id) {
                activateWord(next.id, now)
                return true
            }
        }

        // Süre bazlı kontrol
        if (now - prefs.getLastWordSwitchTime() >= rotationMs) {
            if (SpacedRepetitionEngine.isWordDue(current, now)) {
                dao.incrementSessionExposure(current.id, now)
                completeWordTurn(current, now, level)
            }
            val next = pickNextCandidate(current.id, now, level)
            if (next != null && next.id != current.id) {
                activateWord(next.id, now)
                prefs.setLastExposureTime(now)
                return true
            }
        }

        // Kilit açılış sayısı kontrolü (30 saniye debounce)
        if (now - prefs.getLastExposureTime() >= 30_000L) {
            prefs.setLastExposureTime(now)
            if (SpacedRepetitionEngine.isWordDue(current, now)) {
                dao.incrementSessionExposure(current.id, now)
                if (current.sessionExposures + 1 >= SpacedRepetitionEngine.REQUIRED_SESSION_EXPOSURES) {
                    completeWordTurn(current, now, level)
                    val next = pickNextCandidate(current.id, now, level)
                    if (next != null && next.id != current.id) {
                        activateWord(next.id, now)
                        return true
                    }
                }
            } else {
                val dueOther = dao.getOtherWordDueForReview(current.id, now, level)
                if (dueOther != null) {
                    activateWord(dueOther.id, now)
                    return true
                }
            }
        }

        return false
    }

    /**
     * Periyodik WorkManager ve ekran açılma olayı tarafından çağrılır.
     * Süre dolduysa veya mevcut kelime beklemede olup başka bir kelimenin tekrar vakti geldiyse değiştirir.
     */
    suspend fun checkAndSwitchIfDue(level: String = prefs.getSelectedLevel()): Boolean {
        val now = System.currentTimeMillis()
        val rotationMs = prefs.getRotationMinutes() * 60_000L
        ensurePoolHealthy(level)

        val current = dao.getActiveWordSync() ?: return selectWordToShow(now, level) != null

        if (prefs.getLastWordSwitchTime() == 0L) {
            prefs.setLastWordSwitchTime(if (current.lastReviewTime > 0L) current.lastReviewTime else now)
        }

        if (now - prefs.getLastWordSwitchTime() >= rotationMs) {
            if (SpacedRepetitionEngine.isWordDue(current, now)) {
                dao.incrementSessionExposure(current.id, now)
                completeWordTurn(current, now, level)
            }
            val next = pickNextCandidate(current.id, now, level)
            if (next != null && next.id != current.id) {
                activateWord(next.id, now)
                return true
            }
        } else if (!SpacedRepetitionEngine.isWordDue(current, now)) {
            val dueOther = dao.getOtherWordDueForReview(current.id, now, level)
            if (dueOther != null) {
                activateWord(dueOther.id, now)
                return true
            }
        }

        return false
    }

    suspend fun selectWordToShow(
        now: Long = System.currentTimeMillis(),
        level: String = prefs.getSelectedLevel()
    ): Word? {
        ensurePoolHealthy(level)
        val candidate = pickNextCandidate(-1L, now, level)
        if (candidate != null) {
            activateWord(candidate.id, now)
            return dao.getActiveWordSync()
        }
        return null
    }

    suspend fun switchToNextAvailableWord(level: String = prefs.getSelectedLevel()): Word? {
        val now = System.currentTimeMillis()
        ensurePoolHealthy(level)
        val currentId = dao.getActiveWordSync()?.id ?: -1L
        val next = pickNextCandidate(currentId, now, level)
        if (next != null) {
            activateWord(next.id, now)
            return dao.getActiveWordSync()
        }
        return dao.getActiveWordSync()
    }

    /**
     * Kullanıcı "Zaten Biliyorum" dediğinde kelimeyi atlar.
     */
    suspend fun skipActiveWordAsKnown(level: String = prefs.getSelectedLevel()): Word? {
        val now = System.currentTimeMillis()
        val current = dao.getActiveWordSync() ?: return null
        dao.markAsSkippedKnown(current.id, now)
        return selectWordToShow(now, level)
    }

    /**
     * Atlanan kelimeyi geri döndür.
     */
    suspend fun restoreSkippedWord(wordId: Long) {
        dao.restoreSkippedWord(wordId)
    }

    private suspend fun ensurePoolHealthy(level: String = prefs.getSelectedLevel()) {
        val countInLevel = dao.getActivePoolCountByLevel(level)
        if (countInLevel < 5) {
            if (dao.getUnactivatedCountByLevel(level) == 0 && dao.getUnactivatedCount() == 0) {
                syncWordsFromInternet()
            }
            dao.activateNextWords(7 - countInLevel, level)
            if (dao.getActivePoolCountByLevel(level) == 0 && level != "ALL") {
                dao.activateNextWords(7, "ALL")
            }
        }

        val updatedCount = dao.getActivePoolCountByLevel(level)
        val earliestReview = dao.getEarliestNextReviewTimeByLevel(level)
        if (earliestReview != null &&
            earliestReview > System.currentTimeMillis() + 6 * 3_600_000L &&
            updatedCount < 14 &&
            dao.getUnactivatedCountByLevel(level) > 0
        ) {
            dao.activateNextWords(3, level)
        }
    }

    suspend fun getOrFetchImageForWord(word: Word): File? {
        return imageService.fetchAndCacheImageForWord(word.english, word.imageKeyword)
    }

    suspend fun syncWordsFromInternet(): Int {
        val fetched = wordApiService.fetchOnlineWords(
            existingWordChecker = { eng -> dao.wordExists(eng) },
            batchSize = 10
        )
        if (fetched.isNotEmpty()) {
            dao.insertAll(fetched)
            val level = prefs.getSelectedLevel()
            val activeCount = dao.getActivePoolCountByLevel(level)
            if (activeCount < 7) {
                dao.activateNextWords(7 - activeCount, level)
            }
            return fetched.size
        }
        return 0
    }

    // ── Kelime Sınavı ──────────────────────────────────────────────────

    suspend fun buildQuizQuestions(count: Int = 5, level: String = prefs.getSelectedLevel()): List<QuizQuestion> {
        var quizWords = dao.getWordsForQuiz(count, level)
        if (quizWords.size < count) {
            val extra = dao.getFallbackQuizWords(count, level)
            quizWords = (quizWords + extra).distinctBy { it.id }.take(count)
        }

        return quizWords.map { correct ->
            val wrongOptions = dao.getRandomWordsExcluding(correct.id)
                .map { it.turkish }
                .filter { it != correct.turkish }
                .distinct()
                .take(3)
            val allOptions = (wrongOptions + correct.turkish).shuffled()
            QuizQuestion(
                word = correct,
                correctAnswer = correct.turkish,
                options = allOptions
            )
        }
    }

    suspend fun recordQuizAnswer(wordId: Long, isCorrect: Boolean) {
        if (isCorrect) {
            dao.recordCorrectAnswer(wordId)
        } else {
            val word = dao.getWordById(wordId) ?: return
            val now = System.currentTimeMillis()
            val (nextTime, newStage, newEase) = SpacedRepetitionEngine.computeNextReview(
                word = word,
                now = now,
                quizCorrect = false
            )
            dao.recordWrongAnswerWithPenalty(
                wordId = wordId,
                newStage = newStage,
                newEaseFactor = newEase,
                nextTime = nextTime
            )
        }
    }

    // ── Grammar Sınavı ─────────────────────────────────────────────────

    suspend fun buildGrammarQuiz(level: String = prefs.getSelectedLevel()): List<GrammarQuestion> {
        return grammarApiService.loadQuestions(level)
    }

    // ── Genel ──────────────────────────────────────────────────────────

    suspend fun resetAllProgress() {
        val level = prefs.getSelectedLevel()
        dao.resetAllProgress()
        prefs.setLastWordSwitchTime(0L)
        prefs.setLastExposureTime(0L)
        dao.activateNextWords(7, level)
        selectWordToShow(level = level)
    }
}

data class QuizQuestion(
    val word: Word,
    val correctAnswer: String,
    val options: List<String>
)
