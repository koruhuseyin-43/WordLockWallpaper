package com.huseyinkoru.wordlock.data.model

data class GrammarQuestion(
    val id: String,
    val level: String,          // A1, A2, B1, B2, C1
    val topic: String,          // Tenses, Conditionals, Prepositions, Modals, vb.
    val question: String,       // Boşluklu İngilizce soru cümlesi
    val options: List<String>,  // 4 şık
    val correctAnswer: String,  // Doğru cevap
    val explanation: String,    // Yanlışta gösterilecek Türkçe gramer açıklaması
    val fromInternet: Boolean = false
)
