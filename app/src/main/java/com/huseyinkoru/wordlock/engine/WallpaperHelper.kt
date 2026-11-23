package com.huseyinkoru.wordlock.engine

import android.app.WallpaperManager
import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.os.Build
import android.util.DisplayMetrics
import com.huseyinkoru.wordlock.data.model.Word
import com.huseyinkoru.wordlock.data.repository.WordRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WallpaperHelper(private val context: Context) {

    private val wallpaperManager = WallpaperManager.getInstance(context)
    private val repository = WordRepository(context)

    /**
     * Güncel kelimeyi ve görselini alıp kilit ekranı duvar kağıdını oluşturur ve uygular.
     */
    suspend fun updateLockScreenWallpaper(): Boolean = withContext(Dispatchers.IO) {
        try {
            val word = repository.getCurrentWord() ?: return@withContext false
            val imageFile = repository.getOrFetchImageForWord(word)

            val displayMetrics = Resources.getSystem().displayMetrics
            val screenWidth = displayMetrics.widthPixels
            val screenHeight = displayMetrics.heightPixels

            val renderedBitmap = WallpaperRenderer.renderLockWallpaper(
                context = context,
                word = word,
                imageFile = imageFile,
                width = screenWidth,
                height = screenHeight
            )

            applyToLockScreen(renderedBitmap)
            renderedBitmap.recycle()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun applyToLockScreen(bitmap: Bitmap) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            // Sadece Kilit Ekranına uygula (Ana ekran duvar kağıdı bozulmaz!)
            wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
        } else {
            wallpaperManager.setBitmap(bitmap)
        }
    }
}
