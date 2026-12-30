package com.huseyinkoru.wordlock.engine

import com.huseyinkoru.wordlock.data.model.Word

/**
 * SM-2 Tabanlı Aralıklı Tekrar Motoru
 *
 * Tekrar Takvimi:
 * Aşama 0 → Hemen göster (ilk kez)
 * Aşama 1 → +4 saat  (aynı gün 2. gösterim)
 * Aşama 2 → +10 saat (aynı gün 3. gösterim)
 * Aşama 3 → +1 gün
 * Aşama 4 → +3 gün
 * Aşama 5 → +7 gün
 * Aşama 6 → +14 gün
 * Aşama 7 → +30 gün → ✅ KALICI HAFIZA
 */
object SpacedRepetitionEngine {

    private const val HOUR_MS = 60 * 60 * 1000L
    private const val DAY_MS = 24 * HOUR_MS

    // Bir gösterim turunda kilidi açtıkça kaç kez görülsün (aynı oturumda gözden kaçmasın diye)
    const val REQUIRED_SESSION_EXPOSURES = 2

    private val STAGE_INTERVALS_MS = listOf(
        0L,           // Aşama 0: hemen
        4 * HOUR_MS,  // Aşama 1: 4 saat sonra (aynı gün)
        10 * HOUR_MS, // Aşama 2: 10 saat sonra (aynı gün)
        1 * DAY_MS,   // Aşama 3: 1 gün
        3 * DAY_MS,   // Aşama 4: 3 gün
        7 * DAY_MS,   // Aşama 5: 7 gün
        14 * DAY_MS,  // Aşama 6: 14 gün
        30 * DAY_MS   // Aşama 7: 30 gün → kalıcı hafıza
    )

    val MAX_STAGE = STAGE_INTERVALS_MS.size - 1 // 7

    /**
     * Kelime bir gösterim turunu tamamladıktan sonra bir sonraki gösterim zamanını ve aşamayı hesaplar.
     *
     * @param word Şu an gösterilen kelime
     * @param now Şu anki zaman (ms)
     * @param quizCorrect Sınavda doğru cevaplandıysa true, yanlışsa false, null ise normal kilit açma tekrarı
     * @return Güncellenmiş (nextReviewTime, newStage, newEaseFactor)
     */
    fun computeNextReview(
        word: Word,
        now: Long = System.currentTimeMillis(),
        quizCorrect: Boolean? = null
    ): Triple<Long, Int, Float> {

        var newStage = word.repetitionStage
        var newEaseFactor = if (word.easeFactor < 1.3f) 2.5f else word.easeFactor

        when (quizCorrect) {
            true -> {
                newStage = minOf(newStage + 1, MAX_STAGE)
                newEaseFactor = minOf(newEaseFactor + 0.1f, 3.0f)
            }
            false -> {
                newStage = maxOf(newStage - 2, 1)
                newEaseFactor = maxOf(newEaseFactor - 0.2f, 1.3f)
            }
            null -> {
                newStage = minOf(newStage + 1, MAX_STAGE)
            }
        }

        val intervalMs = STAGE_INTERVALS_MS[newStage]
        val adjustedInterval = if (newStage >= 3) {
            (intervalMs * newEaseFactor / 2.5f).toLong()
        } else {
            intervalMs
        }

        val nextReviewTime = now + adjustedInterval
        return Triple(nextReviewTime, newStage, newEaseFactor)
    }

    fun isWordDue(word: Word, now: Long = System.currentTimeMillis()): Boolean {
        return word.repetitionStage == 0 || word.nextReviewTime <= now
    }

    fun isLearned(stage: Int): Boolean {
        return stage >= MAX_STAGE
    }

    fun nextReviewDescription(word: Word, now: Long = System.currentTimeMillis()): String {
        if (word.isLearned) return "Kalıcı hafızada ✅"
        if (word.repetitionStage == 0) return "İlk gösterim bekleniyor"
        val remaining = word.nextReviewTime - now
        return when {
            remaining <= 0 -> "Tekrar zamanı geldi!"
            remaining < HOUR_MS -> "${maxOf(1, remaining / 60000)} dakika sonra"
            remaining < DAY_MS -> "${remaining / HOUR_MS} saat sonra"
            else -> "${remaining / DAY_MS} gün sonra"
        }
    }

    fun stageLabel(stage: Int): String = when (stage) {
        0 -> "🆕 Yeni Kelime"
        1 -> "👀 Gün İçi (4s)"
        2 -> "🧠 Gün İçi (10s)"
        3 -> "📅 1 Gün Tekrar"
        4 -> "📅 3 Gün Tekrar"
        5 -> "📅 7 Gün Tekrar"
        6 -> "📅 14 Gün Tekrar"
        7 -> "✅ Kalıcı Hafıza"
        else -> "📖 Tekrar"
    }
}
