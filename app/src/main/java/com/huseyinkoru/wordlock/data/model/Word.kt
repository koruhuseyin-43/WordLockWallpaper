package com.huseyinkoru.wordlock.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class Word(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val english: String,
    val turkish: String,
    val phonetic: String = "",
    val partOfSpeech: String = "",
    val exampleEn: String = "",
    val exampleTr: String = "",
    val level: String = "B1", // A1, A2, B1, B2, C1
    val imageKeyword: String = "",
    val cachedImagePath: String? = null,
    val exposureCount: Int = 0, // Kilit ekranında kaç kere görüldü
    val targetExposures: Int = 10, // Bilimsel ezber eşiği (örn. 10 gösterim)
    val isLearned: Boolean = false,
    val isCurrent: Boolean = false, // Şu an kilit ekranında gösterilen kelime mi?
    val lastShownTimestamp: Long = 0L
)
