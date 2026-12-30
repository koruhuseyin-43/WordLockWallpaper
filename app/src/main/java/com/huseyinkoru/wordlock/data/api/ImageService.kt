package com.huseyinkoru.wordlock.data.api

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
     * İnternet yoksa veya daha önce indirildiyse önbellekten hızlıca döner.
     */
    suspend fun fetchAndCacheImageForWord(word: String, keyword: String): File? = withContext(Dispatchers.IO) {
        val sanitizedWord = word.trim().lowercase().replace(Regex("[^a-z0-9]"), "_")
        val cacheFile = File(context.cacheDir, "word_bg_${sanitizedWord}.jpg")

        if (cacheFile.exists() && cacheFile.length() > 2048) {
            return@withContext cacheFile
        }

        val searchTerms = if (keyword.isNotBlank()) keyword else word

        // 1. Strateji: Wikimedia Commons fotoğraf arama (gerçek yüksek çözünürlüklü JPEG fotoğraflar)
        var imageUrl = fetchWikimediaCommonsPhoto(searchTerms)

        // 2. Strateji: Wikipedia sayfa özeti fotoğrafı
        if (imageUrl.isNullOrEmpty()) {
            imageUrl = fetchWikipediaImageUrl(word)
        }

        // 3. Strateji: Yüksek çözünürlüklü estetik fotoğraf (Picsum seed fallback)
        if (imageUrl.isNullOrEmpty()) {
            val encodedQuery = URLEncoder.encode(searchTerms, "UTF-8")
            imageUrl = "https://picsum.photos/seed/$encodedQuery/1080/2400"
        }

        try {
            val request = Request.Builder()
                .url(imageUrl)
                .header("User-Agent", "WordLock-Android-App/2.0 (Educational Vocabulary App)")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful && response.body != null) {
                    val bytes = response.body!!.bytes()
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    if (bitmap != null && bitmap.width >= 300 && bitmap.height >= 300) {
                        FileOutputStream(cacheFile).use { out ->
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
                        }
                        bitmap.recycle()
                        return@withContext cacheFile
                    }
                    bitmap?.recycle()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return@withContext null
    }

    private fun fetchWikimediaCommonsPhoto(searchQuery: String): String? {
        return try {
            val encoded = URLEncoder.encode("$searchQuery filetype:bitmap", "UTF-8")
            val url = "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrnamespace=6&gsrsearch=$encoded&gsrlimit=5&prop=imageinfo&iiprop=url|mime|size&iiurlwidth=1080&format=json"

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "WordLock-Android-App/2.0 (Educational Vocabulary App)")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful && response.body != null) {
                    val jsonObj = JsonParser.parseString(response.body!!.string()).asJsonObject
                    val pages = jsonObj.getAsJsonObject("query")?.getAsJsonObject("pages") ?: return null
                    for ((_, pageElem) in pages.entrySet()) {
                        val imageInfoArr = pageElem.asJsonObject.getAsJsonArray("imageinfo") ?: continue
                        if (imageInfoArr.size() == 0) continue
                        val info = imageInfoArr[0].asJsonObject
                        val mime = info.get("mime")?.asString ?: ""
                        val width = info.get("width")?.asInt ?: 0
                        val height = info.get("height")?.asInt ?: 0
                        if ((mime == "image/jpeg" || mime == "image/png") && width >= 600 && height >= 600) {
                            return info.get("thumburl")?.asString ?: info.get("url")?.asString
                        }
                    }
                }
            }
            null
        } catch (e: Exception) {
            null
        }
    }

    private fun fetchWikipediaImageUrl(searchQuery: String): String? {
        return try {
            val firstTerm = searchQuery.split(" ").firstOrNull() ?: searchQuery
            val encoded = URLEncoder.encode(firstTerm, "UTF-8")
            val url = "https://en.wikipedia.org/api/rest_v1/page/summary/$encoded"

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "WordLock-Android-App/2.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful && response.body != null) {
                    val jsonObj = JsonParser.parseString(response.body!!.string()).asJsonObject
                    val source = jsonObj.getAsJsonObject("originalimage")?.get("source")?.asString
                        ?: jsonObj.getAsJsonObject("thumbnail")?.get("source")?.asString
                    if (source != null && (source.endsWith(".jpg", true) || source.endsWith(".jpeg", true) || source.endsWith(".png", true))) {
                        return source
                    }
                }
            }
            null
        } catch (e: Exception) {
            null
        }
    }
}
