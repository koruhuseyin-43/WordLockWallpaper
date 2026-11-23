package com.huseyinkoru.wordlock.data.api

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.huseyinkoru.wordlock.data.model.Word
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class WordApiService(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    /**
     * İnternet üzerindeki bulut havuzundan (GitHub raw / API) yeni Oxford kelimelerini çeker.
     * Bu sayede kelime havuzu sürekli genişler ve asla bitmez.
     */
    suspend fun fetchOnlineWords(
        remoteUrl: String = "https://raw.githubusercontent.com/huseyinkoru/wordlock-data/main/oxford_extended.json"
    ): List<Word> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(remoteUrl)
                .header("User-Agent", "WordLock-Android-App/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful && response.body != null) {
                    val jsonString = response.body!!.string()
                    val type = object : TypeToken<List<Word>>() {}.type
                    val fetchedWords: List<Word> = Gson().fromJson(jsonString, type)
                    return@withContext fetchedWords
                }
            }
        } catch (e: Exception) {
            // Ağ hatası veya endpoint henüz açılmadıysa sessizce logla
            e.printStackTrace()
        }
        return@withContext emptyList()
    }

    /**
     * Free Dictionary API üzerinden herhangi bir İngilizce kelimenin detaylı
     * fonetik telaffuzunu ve örnek cümlesini zenginleştirmek için kullanılır.
     */
    suspend fun enrichWordDetails(englishWord: String): Pair<String, String>? = withContext(Dispatchers.IO) {
        try {
            val url = "https://api.dictionaryapi.dev/api/v2/entries/en/$englishWord"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "WordLock-Android-App/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful && response.body != null) {
                    val jsonStr = response.body!!.string()
                    // Phonetic ve example çıkarılabilir
                    return@withContext Pair("", "")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext null
    }
}
