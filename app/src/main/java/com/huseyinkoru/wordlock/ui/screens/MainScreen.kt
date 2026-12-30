package com.huseyinkoru.wordlock.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.huseyinkoru.wordlock.data.local.PreferenceHelper
import com.huseyinkoru.wordlock.engine.SpacedRepetitionEngine
import com.huseyinkoru.wordlock.ui.MainViewModel
import com.huseyinkoru.wordlock.ui.theme.DarkBackground
import com.huseyinkoru.wordlock.ui.theme.DarkSurface
import com.huseyinkoru.wordlock.ui.theme.DarkSurfaceElevated
import com.huseyinkoru.wordlock.ui.theme.EmeraldGreen
import com.huseyinkoru.wordlock.ui.theme.GlassBorder
import com.huseyinkoru.wordlock.ui.theme.GoldAccent
import com.huseyinkoru.wordlock.ui.theme.RoyalBlue
import com.huseyinkoru.wordlock.ui.theme.SlateMuted
import com.huseyinkoru.wordlock.ui.theme.VioletAccent

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onNavigateToLearned: () -> Unit,
    onNavigateToQuiz: () -> Unit,
    onNavigateToGrammarQuiz: () -> Unit
) {
    val activeWord by viewModel.activeWord.collectAsState()
    val activePool by viewModel.activePoolWords.collectAsState()
    val imageFile by viewModel.currentImageFile.collectAsState()
    val isApplying by viewModel.isApplying.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val learnedWords by viewModel.learnedWords.collectAsState()
    val skippedWords by viewModel.skippedWords.collectAsState()
    val selectedLevel by viewModel.selectedLevel.collectAsState()
    val rotationMinutes by viewModel.rotationMinutes.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatus()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DarkBackground
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DarkBackground,
                            Color(0xFF10182B),
                            DarkBackground
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(14.dp))

                // ── Üst Bar ──────────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(Color(0xFF192544), RoundedCornerShape(13.dp))
                                .border(1.dp, GoldAccent.copy(alpha = 0.4f), RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "W",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldAccent
                            )
                        }
                        Column {
                            Text(
                                text = "WordLock",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "\u25CF Otomatik Aktif",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = EmeraldGreen
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(DarkSurface)
                                .border(1.dp, GlassBorder, CircleShape)
                                .clickable(enabled = !isSyncing) { viewModel.syncWordsFromInternet() },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = RoyalBlue
                                )
                            } else {
                                Icon(
                                    Icons.Default.CloudDownload,
                                    contentDescription = "Yeni Kelimeler İndir",
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = onNavigateToLearned,
                            shape = RoundedCornerShape(20.dp),
                            color = DarkSurface,
                            border = BorderStroke(1.dp, GlassBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Havuz",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ── Kompakt 3'lü İstatistik Şeridi ───────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToLearned() },
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMiniCard(
                        modifier = Modifier.weight(1f),
                        label = "Aktif",
                        value = activePool.size.toString(),
                        accent = RoyalBlue
                    )
                    StatMiniCard(
                        modifier = Modifier.weight(1f),
                        label = "Kalıcı",
                        value = learnedWords.size.toString(),
                        accent = EmeraldGreen
                    )
                    StatMiniCard(
                        modifier = Modifier.weight(1f),
                        label = "Bilinen",
                        value = skippedWords.size.toString(),
                        accent = GoldAccent
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // ── Seviye Seçici ────────────────────────────────────────
                LevelSelector(
                    selectedLevel = selectedLevel,
                    onLevelSelected = { viewModel.setLevel(it) }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // ── Kilit Ekranı Önizleme Kartı ──────────────────────────
                activeWord?.let { word ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(385.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        GoldAccent.copy(alpha = 0.45f),
                                        GlassBorder,
                                        RoyalBlue.copy(alpha = 0.45f)
                                    )
                                ),
                                shape = RoundedCornerShape(26.dp)
                            )
                    ) {
                        // Atmosferik arka plan gradyanı (resim yüklenirken veya yoksa)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF17254A),
                                            Color(0xFF0F172A),
                                            Color(0xFF1E1B4B)
                                        )
                                    )
                                )
                        )

                        AsyncImage(
                            model = imageFile,
                            contentDescription = word.english,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x99090D16),
                                            Color(0xB8090D16),
                                            Color(0xE8090D16)
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Üst rozetler
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color(0x38FFFFFF),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.5.dp, Color(0x45FFFFFF))
                                ) {
                                    Text(
                                        text = "OXFORD ${word.level}",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp,
                                        color = Color.White
                                    )
                                }

                                Surface(
                                    color = GoldAccent.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.5.dp, GoldAccent.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = viewModel.stageLabel(word.repetitionStage),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                }
                            }

                            // Kelime içeriği
                            Column {
                                Text(
                                    text = word.english.replaceFirstChar { it.uppercase() },
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    lineHeight = 38.sp
                                )
                                val subtitle = buildString {
                                    if (word.phonetic.isNotEmpty()) append(word.phonetic)
                                    if (word.partOfSpeech.isNotEmpty()) {
                                        if (isNotEmpty()) append("   ")
                                        append("(${word.partOfSpeech})")
                                    }
                                }
                                if (subtitle.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = subtitle,
                                        fontSize = 14.sp,
                                        fontStyle = FontStyle.Italic,
                                        color = SlateMuted
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Box(
                                    modifier = Modifier
                                        .width(44.dp)
                                        .height(3.dp)
                                        .background(GoldAccent.copy(alpha = 0.85f), RoundedCornerShape(2.dp))
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = word.turkish,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent
                                )

                                if (word.exampleEn.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0x1FFFFFFF), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = "\u201C${word.exampleEn}\u201D",
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = Color(0xFFF1F5F9)
                                        )
                                        if (word.exampleTr.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = word.exampleTr,
                                                fontSize = 12.sp,
                                                fontStyle = FontStyle.Italic,
                                                color = SlateMuted
                                            )
                                        }
                                    }
                                }
                            }

                            // İlerleme çubuğu
                            val progress = (word.repetitionStage.toFloat() / SpacedRepetitionEngine.MAX_STAGE).coerceIn(0f, 1f)
                            Column {
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = EmeraldGreen,
                                    trackColor = Color(0x35FFFFFF)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Aşama ${word.repetitionStage}/${SpacedRepetitionEngine.MAX_STAGE}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFCBD5E1)
                                    )
                                    Text(
                                        text = viewModel.nextReviewDescription(word),
                                        fontSize = 11.sp,
                                        color = SlateMuted
                                    )
                                }
                            }
                        }
                    }
                } ?: run {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = GoldAccent)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ── Ana Buton: Kilit Ekranına Uygula ─────────────────────
                Button(
                    onClick = { viewModel.applyLockWallpaperNow() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !isApplying,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    if (isApplying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Uygulanıyor...", color = Color.White, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.Wallpaper, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Kilit Ekranına Uygula",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // ── Biliyorum, Geç & Sonraki Kelime ──────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { viewModel.skipCurrentWordAsKnown() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF112A24),
                        border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.45f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Biliyorum, Geç",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EmeraldGreen,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = { viewModel.switchToNextWord() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = DarkSurface,
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                Icons.Default.SkipNext,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Sonraki Kelime",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ── Otomatik Değişim Süresi Seçici Kartı ─────────────────
                RotationIntervalCard(
                    selectedMinutes = rotationMinutes,
                    onMinutesSelected = { viewModel.setRotationMinutes(it) }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // ── Sınav Kartları ───────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExamActionCard(
                        modifier = Modifier.weight(1f),
                        title = "Kelime Sınavı",
                        subtitle = "5 Soru • Pekiştir",
                        icon = Icons.Default.Quiz,
                        accent = EmeraldGreen,
                        gradientStart = Color(0xFF0E2923),
                        onClick = onNavigateToQuiz
                    )
                    ExamActionCard(
                        modifier = Modifier.weight(1f),
                        title = "Grammar Testi",
                        subtitle = "20 Soru • Açıklamalı",
                        icon = Icons.Default.School,
                        accent = VioletAccent,
                        gradientStart = Color(0xFF1E163B),
                        onClick = onNavigateToGrammarQuiz
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun StatMiniCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    accent: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = SlateMuted
            )
        }
    }
}

@Composable
private fun LevelSelector(
    selectedLevel: String,
    onLevelSelected: (String) -> Unit
) {
    val levels = PreferenceHelper.AVAILABLE_LEVELS

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF111829),
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            levels.forEach { level ->
                val isSelected = level == selectedLevel
                val displayText = if (level == "ALL") "Tümü" else level

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) GoldAccent else Color.Transparent)
                        .clickable { onLevelSelected(level) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = displayText,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.Black else SlateMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun RotationIntervalCard(
    selectedMinutes: Int,
    onMinutesSelected: (Int) -> Unit
) {
    val options = PreferenceHelper.AVAILABLE_ROTATION_MINUTES

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        tint = RoyalBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Otomatik Değişim Süresi",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Kilit açılışında & süre dolunca",
                fontSize = 11.sp,
                color = SlateMuted
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                options.forEach { minutes ->
                    val isSelected = minutes == selectedMinutes
                    val label = when (minutes) {
                        15 -> "15 Dk"
                        30 -> "30 Dk"
                        60 -> "1 Saat"
                        180 -> "3 Saat"
                        else -> "$minutes Dk"
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) RoyalBlue else DarkSurfaceElevated)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) RoyalBlue else GlassBorder,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onMinutesSelected(minutes) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else SlateMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamActionCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    gradientStart: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(gradientStart, DarkSurface)
                )
            )
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(accent.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = SlateMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
