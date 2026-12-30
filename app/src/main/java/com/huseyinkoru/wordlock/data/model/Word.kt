package com.huseyinkoru.wordlock.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * SM-2 Algoritması ile güçlendirilmiş kelime modeli.
 */
@Entity(
    tableName = "words",
    indices = [Index(value = ["english"], unique = true)]
)
data class Word(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Kelime İçeriği
    val english: String,
    val turkish: String,
    val phonetic: String = "",
    val partOfSpeech: String = "",
    val exampleEn: String = "",
    val exampleTr: String = "",
    val level: String = "B1",
    val imageKeyword: String = "",
    val cachedImagePath: String? = null,

    // SM-2 Aralıklı Tekrar Alanları
    val repetitionStage: Int = 0,        // Kaçıncı tekrar aşamasında (0-7)
    val easeFactor: Float = 2.5f,        // SM-2 kolaylık faktörü (2.5 başlangıç)
    val nextReviewTime: Long = 0L,       // Bir sonraki gösterim için Unix timestamp (ms)
    val lastReviewTime: Long = 0L,       // Son gösterim zamanı
    val sessionExposures: Int = 0,       // Mevcut gösterim turunda kilit ekranında kaç kez görüldü
    val totalExposures: Int = 0,         // Toplam kaç kere görüldü

    // Haftalık sınav için
    val wrongAnswerCount: Int = 0,       // Sınavda kaç kez yanlış cevaplandı
    val lastQuizResult: Boolean? = null, // Son sınavdaki sonuç

    // Durum
    val isActive: Boolean = false,       // Şu an kilit ekranında gösterilen mi?
    val isLearned: Boolean = false,      // 30 günlük tekrardan geçti mi? (kalıcı)
    val isSkippedKnown: Boolean = false, // Kullanıcı "Zaten Biliyorum" diyip atladı mı?
    val addedWeek: Int = 0,              // Hangi haftada havuza eklendi
    val isAvailable: Boolean = false     // Bu hafta aktif öğrenme havuzunda mı?
)
