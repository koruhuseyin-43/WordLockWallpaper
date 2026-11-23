package com.huseyinkoru.wordlock.data.repository

import android.content.Context
import com.huseyinkoru.wordlock.data.api.ImageService
import com.huseyinkoru.wordlock.data.api.WordApiService
import com.huseyinkoru.wordlock.data.local.AppDatabase
import com.huseyinkoru.wordlock.data.local.WordDao
import com.huseyinkoru.wordlock.data.model.Word
import kotlinx.coroutines.flow.Flow
import java.io.File

class WordRepository(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val dao: WordDao = db.wordDao()
    private val imageService = ImageService(context)
    private val wordApiService = WordApiService(context)

    val currentWordFlow: Flow<Word?> = dao.getCurrentWordFlow()
    val learnedWordsFlow: Flow<List<Word>> = dao.getLearnedWords()
    val allWordsFlow: Flow<List<Word>> = dao.getAllWords()

    suspend fun getCurrentWord(): Word? {
        var word = dao.getCurrentWordSync()
        if (word == null) {
            val next = dao.getNextUnlearnedWord(-1)
            if (next != null) {
                dao.setCurrentWord(next.id)
                word = dao.getCurrentWordSync()
            }
        }
        return word
    }

    /**
     * Kilit ekranı her açıldığında çağrılır.
     * Eşik dolduğunda (örn. 10 gösterim) otomatik olarak sonraki kelimeye geçer.
     * @return Yeni bir kelimeye geçildiyse true, aynı kelime devam ediyorsa false.
     */
    suspend fun recordExposureAndCheckProgression(): Boolean {
        val current = getCurrentWord() ?: return false
        val newExposure = current.exposureCount + 1

        if (newExposure >= current.targetExposures) {
            // Bilimsel ezberleme hedefi tamamlandı!
            dao.markAsLearned(current.id)
            selectNextWord()
            return true
        } else {
            dao.incrementExposure(current.id)
            return false
        }
    }

    suspend fun selectNextWord(): Word? {
        val current = dao.getCurrentWordSync()
        var next = dao.getNextUnlearnedWord(current?.id ?: -1)

        // Eğer yerelde hiç öğrenilmemiş kelime kalmadıysa internetten yeni kelimeleri çek
        if (next == null) {
            syncWordsFromInternet()
            next = dao.getNextUnlearnedWord(current?.id ?: -1)
        }

        if (next != null) {
            dao.clearCurrentWord()
            dao.setCurrentWord(next.id)
            return dao.getCurrentWordSync()
        }
        return null
    }

    suspend fun markCurrentWordAsLearned(): Word? {
        val current = dao.getCurrentWordSync() ?: return null
        dao.markAsLearned(current.id)
        return selectNextWord()
    }

    suspend fun getOrFetchImageForWord(word: Word): File? {
        return imageService.fetchAndCacheImageForWord(
            word = word.english,
            keyword = word.imageKeyword
        )
    }

    /**
     * İnternetten yeni kelimeleri indirip veritabanına ekler
     */
    suspend fun syncWordsFromInternet(): Int {
        val onlineWords = wordApiService.fetchOnlineWords()
        if (onlineWords.isNotEmpty()) {
            dao.insertAll(onlineWords)
            return onlineWords.size
        }
        return 0
    }
}
