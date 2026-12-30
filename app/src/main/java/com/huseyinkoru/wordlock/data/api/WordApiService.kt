package com.huseyinkoru.wordlock.data.api

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import com.huseyinkoru.wordlock.data.model.Word
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private data class RemoteWordDto(
    val english: String,
    val turkish: String,
    val phonetic: String = "",
    val partOfSpeech: String = "",
    val exampleEn: String = "",
    val exampleTr: String = "",
    val level: String = "B1",
    val imageKeyword: String = ""
)

class WordApiService(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    /**
     * İnternet üzerinden yeni kelimeleri çeker:
     * 1) Projenin GitHub reposundaki güncel Oxford JSON listesi
     * 2) Ek Oxford/CEFR kelime keşfi (Datamuse + Free Dictionary API + MyMemory Çeviri)
     */
    suspend fun fetchOnlineWords(
        existingWordChecker: suspend (String) -> Boolean,
        batchSize: Int = 7
    ): List<Word> = withContext(Dispatchers.IO) {
        val result = mutableListOf<Word>()

        // 1. Uzak GitHub reposundan güncel listeyi dene
        val githubWords = fetchFromGithubRepo()
        for (w in githubWords) {
            if (!existingWordChecker(w.english)) {
                result.add(w)
            }
        }
        if (result.size >= batchSize) {
            return@withContext result.take(batchSize)
        }

        // 2. Yeterli yeni kelime yoksa açık sözlük API'lerinden yeni Oxford seviye kelimeler keşfet
        val candidates = fetchCandidateWordsFromDatamuse(limit = 25)
        for (candidate in candidates) {
            if (result.size >= batchSize) break
            if (existingWordChecker(candidate) || result.any { it.english.equals(candidate, ignoreCase = true) }) {
                continue
            }
            val builtWord = buildWordFromDictionaryApis(candidate)
            if (builtWord != null) {
                result.add(builtWord)
            }
        }

        return@withContext result
    }

    private fun fetchFromGithubRepo(): List<Word> {
        val urls = listOf(
            "https://raw.githubusercontent.com/koruhuseyin-43/WordLockWallpaper/master/app/src/main/assets/oxford_words.json",
            "https://raw.githubusercontent.com/koruhuseyin-43/WordLockWallpaper/main/app/src/main/assets/oxford_words.json"
        )
        for (url in urls) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "WordLock-Android-App/2.0")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful && response.body != null) {
                        val jsonString = response.body!!.string()
                        val type = object : TypeToken<List<RemoteWordDto>>() {}.type
                        val dtos: List<RemoteWordDto> = Gson().fromJson(jsonString, type)
                        return dtos.map { dto ->
                            Word(
                                english = dto.english.trim(),
                                turkish = dto.turkish.trim(),
                                phonetic = dto.phonetic,
                                partOfSpeech = dto.partOfSpeech,
                                exampleEn = dto.exampleEn,
                                exampleTr = dto.exampleTr,
                                level = dto.level,
                                imageKeyword = dto.imageKeyword,
                                easeFactor = 2.5f
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                // Diğer kaynağa geç
            }
        }
        return emptyList()
    }

    private fun fetchCandidateWordsFromDatamuse(limit: Int = 25): List<String> {
        val topics = listOf("nature", "science", "mind", "success", "society", "emotion", "travel", "skill")
        val topic = topics.random()
        return try {
            val url = "https://api.datamuse.com/words?ml=$topic&md=f&max=$limit"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "WordLock-Android-App/2.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful && response.body != null) {
                    val arr = JsonParser.parseString(response.body!!.string()).asJsonArray
                    val words = mutableListOf<String>()
                    for (elem in arr) {
                        val obj = elem.asJsonObject
                        val w = obj.get("word")?.asString ?: continue
                        if (!w.contains(" ") && w.length in 5..12 && w.all { it.isLetter() }) {
                            words.add(w.lowercase())
                        }
                    }
                    words.shuffled()
                } else emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Free Dictionary API (İngilizce fonetik, tür ve örnek cümle) +
     * MyMemory API (Türkçe çeviri) ile eksiksiz kelime kartı oluşturur.
     */
    private fun buildWordFromDictionaryApis(englishWord: String): Word? {
        try {
            val dictUrl = "https://api.dictionaryapi.dev/api/v2/entries/en/${URLEncoder.encode(englishWord, "UTF-8")}"
            val dictReq = Request.Builder()
                .url(dictUrl)
                .header("User-Agent", "WordLock-Android-App/2.0")
                .build()

            var phonetic = ""
            var partOfSpeech = ""
            var exampleEn = ""

            client.newCall(dictReq).execute().use { response ->
                if (!response.isSuccessful || response.body == null) return null
                val rootArr = JsonParser.parseString(response.body!!.string()).asJsonArray
                if (rootArr.size() == 0) return null
                val entry = rootArr[0].asJsonObject

                if (entry.has("phonetic")) {
                    phonetic = entry.get("phonetic")?.asString ?: ""
                }
                if (phonetic.isEmpty() && entry.has("phonetics")) {
                    for (p in entry.getAsJsonArray("phonetics")) {
                        val pObj = p.asJsonObject
                        val text = pObj.get("text")?.asString
                        if (!text.isNullOrEmpty()) {
                            phonetic = text
                            break
                        }
                    }
                }

                if (entry.has("meanings")) {
                    val meanings = entry.getAsJsonArray("meanings")
                    if (meanings.size() > 0) {
                        val firstMeaning = meanings[0].asJsonObject
                        partOfSpeech = firstMeaning.get("partOfSpeech")?.asString ?: ""
                        if (firstMeaning.has("definitions")) {
                            for (d in firstMeaning.getAsJsonArray("definitions")) {
                                val dObj = d.asJsonObject
                                val ex = dObj.get("example")?.asString
                                if (!ex.isNullOrEmpty()) {
                                    exampleEn = ex
                                    break
                                }
                            }
                        }
                    }
                }
            }

            val turkishMeaning = translateToTurkish(englishWord) ?: return null
            if (turkishMeaning.equals(englishWord, ignoreCase = true)) return null

            val exampleTr = if (exampleEn.isNotEmpty()) {
                translateToTurkish(exampleEn) ?: ""
            } else ""

            return Word(
                english = englishWord,
                turkish = turkishMeaning.lowercase(),
                phonetic = phonetic,
                partOfSpeech = partOfSpeech,
                exampleEn = exampleEn,
                exampleTr = exampleTr,
                level = "B2",
                imageKeyword = englishWord,
                easeFactor = 2.5f
            )
        } catch (e: Exception) {
            return null
        }
    }

    private fun translateToTurkish(text: String): String? {
        return try {
            val encoded = URLEncoder.encode(text, "UTF-8")
            val url = "https://api.mymemory.translated.net/get?q=$encoded&langpair=en|tr"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "WordLock-Android-App/2.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful && response.body != null) {
                    val jsonObj = JsonParser.parseString(response.body!!.string()).asJsonObject
                    val responseData = jsonObj.getAsJsonObject("responseData")
                    val translated = responseData?.get("translatedText")?.asString
                    if (!translated.isNullOrBlank()) translated.trim() else null
                } else null
            }
        } catch (e: Exception) {
            null
        }
    }
}
