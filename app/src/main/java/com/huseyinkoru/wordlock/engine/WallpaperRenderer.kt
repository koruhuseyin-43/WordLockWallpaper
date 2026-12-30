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
                    Color.argb(150, 9, 13, 22),
                    Color.argb(115, 12, 17, 30),
                    Color.argb(205, 9, 13, 22),
                    Color.argb(235, 6, 9, 16)
                ),
                floatArrayOf(0f, 0.35f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), overlayPaint)

        // 3. Ölçümler (Kart içi dinamik yükseklik hesabı)
        val cardMarginX = width * 0.065f
        val cardPadX = width * 0.06f
        val cardPadY = width * 0.055f
        val contentX = cardMarginX + cardPadX
        val contentWidth = (width - (cardMarginX + cardPadX) * 2).toInt().coerceAtLeast(100)

        val badgePaint = TextPaint().apply {
            isAntiAlias = true
            textSize = width * 0.030f
            color = Color.parseColor("#F6C453")
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.06f
        }
        val stageText = SpacedRepetitionEngine.stageLabel(word.repetitionStage)
        val badgeText = "OXFORD ${word.level}   •   $stageText (${word.repetitionStage}/${SpacedRepetitionEngine.MAX_STAGE})"
        val badgeFm = badgePaint.fontMetrics
        val badgeHeight = badgeFm.descent - badgeFm.ascent

        val wordPaint = TextPaint().apply {
            isAntiAlias = true
            textSize = width * 0.105f
            color = Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(16f, 0f, 8f, Color.argb(180, 0, 0, 0))
        }
        val wordCapitalized = word.english.replaceFirstChar { it.uppercase() }
        val wordLayout = StaticLayout.Builder.obtain(
            wordCapitalized, 0, wordCapitalized.length, wordPaint, contentWidth
        ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

        val phoneticPaint = TextPaint().apply {
            isAntiAlias = true
            textSize = width * 0.038f
            color = Color.parseColor("#94A3B8")
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        val phoneticText = buildString {
            if (word.phonetic.isNotEmpty()) append(word.phonetic)
            if (word.partOfSpeech.isNotEmpty()) {
                if (isNotEmpty()) append("   ")
                append("(${word.partOfSpeech})")
            }
        }
        val phoneticHeight = if (phoneticText.isNotEmpty()) {
            val fm = phoneticPaint.fontMetrics
            fm.descent - fm.ascent
        } else 0f

        val turkishPaint = TextPaint().apply {
            isAntiAlias = true
            textSize = width * 0.056f
            color = Color.parseColor("#F6C453")
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(8f, 0f, 4f, Color.argb(150, 0, 0, 0))
        }
        val turkishLayout = StaticLayout.Builder.obtain(
            word.turkish, 0, word.turkish.length, turkishPaint, contentWidth
        ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

        val exampleEnLayout = if (word.exampleEn.isNotEmpty()) {
            val exampleEnPaint = TextPaint().apply {
                isAntiAlias = true
                textSize = width * 0.036f
                color = Color.parseColor("#E2E8F0")
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val quoted = "\u201C${word.exampleEn}\u201D"
            StaticLayout.Builder.obtain(
                quoted, 0, quoted.length, exampleEnPaint, contentWidth
            ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
        } else null

        val exampleTrLayout = if (word.exampleEn.isNotEmpty() && word.exampleTr.isNotEmpty()) {
            val exampleTrPaint = TextPaint().apply {
                isAntiAlias = true
                textSize = width * 0.031f
                color = Color.parseColor("#94A3B8")
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            }
            StaticLayout.Builder.obtain(
                word.exampleTr, 0, word.exampleTr.length, exampleTrPaint, contentWidth
            ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
        } else null

        // Toplam kart yüksekliği
        var innerHeight = badgeHeight + (width * 0.030f) + wordLayout.height
        if (phoneticHeight > 0f) innerHeight += (width * 0.016f) + phoneticHeight
        innerHeight += (width * 0.040f) // ayırıcı çizgi aralığı
        innerHeight += (width * 0.036f) + turkishLayout.height
        if (exampleEnLayout != null) {
            innerHeight += (width * 0.045f) + exampleEnLayout.height
            if (exampleTrLayout != null) {
                innerHeight += (width * 0.018f) + exampleTrLayout.height
            }
        }

        val cardTop = height * 0.40f
        val cardBottom = (cardTop + cardPadY * 2 + innerHeight).coerceAtMost(height * 0.90f)
        val cornerRadius = width * 0.055f
        val cardRect = RectF(cardMarginX, cardTop, width - cardMarginX, cardBottom)

        // 4. Frosted Dark Glass Kart Arka Planı & Altın Kenarlık
        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(145, 12, 17, 30)
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, cardBgPaint)

        val cardStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(60, 246, 196, 83)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, cardStrokePaint)

        // 5. Kart İçeriğini Çiz
        var cursorY = cardTop + cardPadY

        canvas.drawText(badgeText, contentX, cursorY - badgeFm.ascent, badgePaint)
        cursorY += badgeHeight + (width * 0.030f)

        canvas.save()
        canvas.translate(contentX, cursorY)
        wordLayout.draw(canvas)
        canvas.restore()
        cursorY += wordLayout.height

        if (phoneticText.isNotEmpty()) {
            cursorY += (width * 0.016f)
            val fm = phoneticPaint.fontMetrics
            canvas.drawText(phoneticText, contentX, cursorY - fm.ascent, phoneticPaint)
            cursorY += fm.descent - fm.ascent
        }

        // Zarif altın ayırıcı çizgi
        cursorY += (width * 0.036f)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(130, 246, 196, 83)
            strokeWidth = 3f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(contentX, cursorY, contentX + (width * 0.24f), cursorY, linePaint)
        cursorY += (width * 0.038f)

        canvas.save()
        canvas.translate(contentX, cursorY)
        turkishLayout.draw(canvas)
        canvas.restore()
        cursorY += turkishLayout.height

        if (exampleEnLayout != null) {
            cursorY += (width * 0.045f)
            canvas.save()
            canvas.translate(contentX, cursorY)
            exampleEnLayout.draw(canvas)
            canvas.restore()
            cursorY += exampleEnLayout.height

            if (exampleTrLayout != null) {
                cursorY += (width * 0.018f)
                canvas.save()
                canvas.translate(contentX, cursorY)
                exampleTrLayout.draw(canvas)
                canvas.restore()
            }
        }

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
                    Color.parseColor("#0F1B3D"),
                    Color.parseColor("#090D16"),
                    Color.parseColor("#1E1B4B")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }
}
