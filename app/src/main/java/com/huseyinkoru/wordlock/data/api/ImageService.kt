package com.huseyinkoru.wordlock.data.api

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class ImageService(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    /**
     * Kelime veya anahtar kelimeye karşılık gelen görseli internetten indirir ve yerel dosya olarak saklar.
     */
    suspend fun fetchAndCacheImageForWord(word: String, keyword: String): File? = withContext(Dispatchers.IO) {
        val sanitizedWord = word.trim().lowercase()
        val cacheFile = File(context.cacheDir, "word_bg_${sanitizedWord}.jpg")

        // Eğer daha önceden indirilmişse önbellekten dön
        if (cacheFile.exists() && cacheFile.length() > 1024) {
            return@withContext cacheFile
        }

        // 1. Strateji: Wikipedia Summary API'sinden ilgili fotoğrafı al
        var imageUrl = fetchWikipediaImageUrl(if (keyword.isNotEmpty()) keyword else word)

        // 2. Strateji: Bulunamazsa yüksek çözünürlüklü estetik seed görsel servisi (Picsum / Unsplash)
        if (imageUrl.isNullOrEmpty()) {
            val query = if (keyword.isNotEmpty()) keyword else word
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            imageUrl = "https://picsum.photos/seed/$encodedQuery/1080/2400"
        }

        // Görseli indir ve yerel dosyaya kaydet
        try {
            val request = Request.Builder()
                .url(imageUrl)
                .header("User-Agent", "WordLock-Android-App/1.0 (Personal Educational Project)")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful && response.body != null) {
                    val bytes = response.body!!.bytes()
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    if (bitmap != null) {
                        FileOutputStream(cacheFile).use { out ->
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                        }
                        return@withContext cacheFile
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return@withContext null
    }

    private fun fetchWikipediaImageUrl(searchQuery: String): String? {
        return try {
            val firstTerm = searchQuery.split(" ").firstOrNull() ?: searchQuery
            val encoded = URLEncoder.encode(firstTerm, "UTF-8")
            val url = "https://en.wikipedia.org/api/rest_v1/page/summary/$encoded"

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "WordLock-Android-App/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful && response.body != null) {
                    val jsonStr = response.body!!.string()
                    val jsonObj = JsonParser.parseString(jsonStr).asJsonObject
                    if (jsonObj.has("originalimage")) {
                        return jsonObj.getAsJsonObject("originalimage").get("source").asString
                    } else if (jsonObj.has("thumbnail")) {
                        return jsonObj.getAsJsonObject("thumbnail").get("source").asString
                    }
                }
            }
            null
        } catch (e: Exception) {
            null
        }
    }
}
