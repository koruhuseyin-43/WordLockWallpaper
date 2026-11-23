package com.huseyinkoru.wordlock.engine

import android.content.Context
import android.graphics.*
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.huseyinkoru.wordlock.data.model.Word
import java.io.File

object WallpaperRenderer {

    /**
     * Verilen kelime ve arka plan görselini harmanlayarak kilit ekranına uygun yüksek kaliteli
     * tipografik bir duvar kâğıdı Bitmap'i oluşturur.
     */
    fun renderLockWallpaper(
        context: Context,
        word: Word,
        imageFile: File?,
        width: Int = 1080,
        height: Int = 2400
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Arka Plan Fotoğrafını Çiz veya Gradyan Oluştur
        if (imageFile != null && imageFile.exists()) {
            val bgBitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
            if (bgBitmap != null) {
                drawScaledBackground(canvas, bgBitmap, width, height)
                bgBitmap.recycle()
            } else {
                drawGradientBackground(canvas, width, height)
            }
        } else {
            drawGradientBackground(canvas, width, height)
        }

        // 2. Kilit ekranı saati ve metin okunabilirliği için karanlık gradyan perde (Vignette)
        val overlayPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(
                    Color.argb(160, 10, 10, 15), // Üst kısım: saat okunabilsin
                    Color.argb(120, 15, 15, 20),
                    Color.argb(220, 10, 10, 15), // Kart arkası: yüksek kontrast
                    Color.argb(245, 5, 5, 10)    // Alt kısım
                ),
                floatArrayOf(0f, 0.35f, 0.70f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), overlayPaint)

        // 3. Kelime Kartı Alanı (Kilit ekranı saatinin altına gelecek şekilde Y konumu)
        val cardStartY = height * 0.42f
        val horizontalPadding = width * 0.08f
        val contentWidth = width - (horizontalPadding * 2)

        // Rozet (Seviye & Tekrar Sayacı)
        val badgePaint = TextPaint().apply {
            isAntiAlias = true
            textSize = width * 0.034f
            color = Color.parseColor("#E0E0E0")
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val badgeText = "SEVİYE: ${word.level}   •   TEKRAR: ${word.exposureCount}/${word.targetExposures}"
        canvas.drawText(badgeText, horizontalPadding, cardStartY, badgePaint)

        // İngilizce Kelime Başlığı
        val wordPaint = TextPaint().apply {
            isAntiAlias = true
            textSize = width * 0.11f
            color = Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(16f, 0f, 8f, Color.argb(180, 0, 0, 0))
        }
        val wordCapitalized = word.english.replaceFirstChar { it.uppercase() }
        val wordY = cardStartY + (width * 0.12f)
        canvas.drawText(wordCapitalized, horizontalPadding, wordY, wordPaint)

        // Fonetik & Kelime Türü
        val phoneticPaint = TextPaint().apply {
            isAntiAlias = true
            textSize = width * 0.040f
            color = Color.parseColor("#B0BEC5")
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        val phoneticText = buildString {
            if (word.phonetic.isNotEmpty()) append(word.phonetic)
            if (word.partOfSpeech.isNotEmpty()) {
                if (isNotEmpty()) append("   ")
                append("(${word.partOfSpeech})")
            }
        }
        val phoneticY = wordY + (width * 0.065f)
        if (phoneticText.isNotEmpty()) {
            canvas.drawText(phoneticText, horizontalPadding, phoneticY, phoneticPaint)
        }

        // Ayırıcı Zarif Çizgi
        val linePaint = Paint().apply {
            color = Color.parseColor("#50FFFFFF")
            strokeWidth = 3f
        }
        val lineY = phoneticY + (width * 0.05f)
        canvas.drawLine(horizontalPadding, lineY, horizontalPadding + (width * 0.35f), lineY, linePaint)

        // Türkçe Karşılığı (Vurgulu Renk)
        val turkishPaint = TextPaint().apply {
            isAntiAlias = true
            textSize = width * 0.058f
            color = Color.parseColor("#FFD54F") // Parlak altın sarısı
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(8f, 0f, 4f, Color.argb(150, 0, 0, 0))
        }
        val turkishY = lineY + (width * 0.08f)
        val turkishLayout = StaticLayout.Builder.obtain(
            word.turkish,
            0,
            word.turkish.length,
            turkishPaint,
            contentWidth.toInt()
        ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

        canvas.save()
        canvas.translate(horizontalPadding, turkishY)
        turkishLayout.draw(canvas)
        canvas.restore()

        // Örnek Cümle (İngilizce)
        val exampleStartY = turkishY + turkishLayout.height + (width * 0.06f)
        if (word.exampleEn.isNotEmpty()) {
            val exampleEnPaint = TextPaint().apply {
                isAntiAlias = true
                textSize = width * 0.038f
                color = Color.parseColor("#ECEFF1")
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val exampleEnLayout = StaticLayout.Builder.obtain(
                "“${word.exampleEn}”",
                0,
                word.exampleEn.length + 2,
                exampleEnPaint,
                contentWidth.toInt()
            ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

            canvas.save()
            canvas.translate(horizontalPadding, exampleStartY)
            exampleEnLayout.draw(canvas)
            canvas.restore()

            // Örnek Cümle Türkçe Çevirisi
            if (word.exampleTr.isNotEmpty()) {
                val exampleTrPaint = TextPaint().apply {
                    isAntiAlias = true
                    textSize = width * 0.033f
                    color = Color.parseColor("#90A4AE")
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                }
                val exampleTrY = exampleStartY + exampleEnLayout.height + (width * 0.02f)
                val exampleTrLayout = StaticLayout.Builder.obtain(
                    word.exampleTr,
                    0,
                    word.exampleTr.length,
                    exampleTrPaint,
                    contentWidth.toInt()
                ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

                canvas.save()
                canvas.translate(horizontalPadding, exampleTrY)
                exampleTrLayout.draw(canvas)
                canvas.restore()
            }
        }

        // Alt Bilgi / Motivasyon İmzası
        val footerPaint = TextPaint().apply {
            isAntiAlias = true
            textSize = width * 0.026f
            color = Color.parseColor("#60FFFFFF")
            letterSpacing = 0.06f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("WordLock • Bilimsel Aralıklı Tekrar", width / 2f, height - (width * 0.08f), footerPaint)

        return bitmap
    }

    private fun drawScaledBackground(canvas: Canvas, source: Bitmap, destWidth: Int, destHeight: Int) {
        val srcRatio = source.width.toFloat() / source.height.toFloat()
        val destRatio = destWidth.toFloat() / destHeight.toFloat()

        val srcRect = if (srcRatio > destRatio) {
            val newWidth = (source.height * destRatio).toInt()
            val left = (source.width - newWidth) / 2
            Rect(left, 0, left + newWidth, source.height)
        } else {
            val newHeight = (source.width / destRatio).toInt()
            val top = (source.height - newHeight) / 2
            Rect(0, top, source.width, top + newHeight)
        }
        val destRect = Rect(0, 0, destWidth, destHeight)
        canvas.drawBitmap(source, srcRect, destRect, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun drawGradientBackground(canvas: Canvas, width: Int, height: Int) {
        val paint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#1A237E"), // Koyu lacivert
                    Color.parseColor("#121212"),
                    Color.parseColor("#311B92")  // Gece moru
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }
}
