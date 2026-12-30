package com.huseyinkoru.wordlock.data.api

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.huseyinkoru.wordlock.data.model.GrammarQuestion

class GrammarApiService(private val context: Context) {

    private val gson = Gson()

    /**
     * Verilen seviyeye uygun 20 soruyu yükler.
     * Önce assets/grammar_questions.json'dan yükler.
     * İleride remote sync eklenebilir.
     */
    suspend fun loadQuestions(level: String = "ALL"): List<GrammarQuestion> {
        val allQuestions = loadLocalQuestions()
        val filtered = if (level == "ALL") {
            allQuestions
        } else {
            allQuestions.filter { it.level.equals(level, ignoreCase = true) }
        }

        // 20 soru seç; az ise tüm havuzdan tamamla
        val selected = filtered.shuffled().take(20)
        return if (selected.size >= 20) {
            selected
        } else {
            val extra = allQuestions.shuffled()
                .filter { q -> selected.none { it.id == q.id } }
                .take(20 - selected.size)
            (selected + extra).shuffled()
        }
    }

    private fun loadLocalQuestions(): List<GrammarQuestion> {
        return try {
            val json = context.assets.open("grammar_questions.json")
                .bufferedReader()
                .use { it.readText() }
            val type = object : TypeToken<List<GrammarQuestion>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
