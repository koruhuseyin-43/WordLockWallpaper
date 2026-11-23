package com.huseyinkoru.wordlock.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.huseyinkoru.wordlock.ui.MainViewModel
import com.huseyinkoru.wordlock.ui.theme.DarkSurface
import com.huseyinkoru.wordlock.ui.theme.EmeraldGreen
import com.huseyinkoru.wordlock.ui.theme.GoldAccent

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onNavigateToLearned: () -> Unit
) {
    val currentWord by viewModel.currentWord.collectAsState()
    val imageFile by viewModel.currentImageFile.collectAsState()
    val isApplying by viewModel.isApplying.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val learnedWords by viewModel.learnedWords.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatus()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Üst Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "WordLock",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Kilit Ekranı Kelime Asistanı",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = { viewModel.syncWordsFromInternet() },
                        enabled = !isSyncing
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                Icons.Default.CloudDownload,
                                contentDescription = "İnternetten Yeni Kelimeler İndir",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    FilledTonalButton(onClick = onNavigateToLearned) {
                        Text("Öğrenilenler (${learnedWords.size})")
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Kilit Ekranı Önizleme Kartı
            currentWord?.let { word ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Arka Plan Görseli
                        AsyncImage(
                            model = imageFile,
                            contentDescription = word.english,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        // Karanlık Perde (Vignette)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x99000000),
                                            Color(0xDD000000)
                                        )
                                    )
                                )
                        )

                        // İçerik
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Rozetler
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    color = Color(0x40FFFFFF),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "Oxford ${word.level}",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }

                                Surface(
                                    color = Color(0x30FFD54F),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "Görülme: ${word.exposureCount} / ${word.targetExposures}",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                }
                            }

                            // Kelime ve Anlamı
                            Column {
                                Text(
                                    text = word.english.replaceFirstChar { it.uppercase() },
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "${word.phonetic}   (${word.partOfSpeech})",
                                    fontSize = 14.sp,
                                    color = Color(0xFFB0BEC5)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = word.turkish,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GoldAccent
                                )

                                if (word.exampleEn.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "“${word.exampleEn}”",
                                        fontSize = 13.sp,
                                        color = Color(0xFFECEFF1)
                                    )
                                    if (word.exampleTr.isNotEmpty()) {
                                        Text(
                                            text = word.exampleTr,
                                            fontSize = 12.sp,
                                            color = Color(0xFF90A4AE)
                                        )
                                    }
                                }
                            }

                            // Bilimsel Ezber İlerleme Çubuğu
                            val progress = (word.exposureCount.toFloat() / word.targetExposures).coerceIn(0f, 1f)
                            Column {
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = EmeraldGreen,
                                    trackColor = Color(0x40FFFFFF)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "%${(progress * 100).toInt()} ezberlendi (Hedef: ${word.targetExposures} kilit açma)",
                                    fontSize = 11.sp,
                                    color = Color.LightGray
                                )
                            }
                        }
                    }
                }
            } ?: run {
                CircularProgressIndicator(modifier = Modifier.padding(32.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Ana Buton: Kilit Ekranına Uygula
            Button(
                onClick = { viewModel.applyLockWallpaperNow() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = !isApplying,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                if (isApplying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Duvar Kâğıdı Yapılıyor...")
                } else {
                    Icon(Icons.Default.Wallpaper, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Kilit Ekranına Şimdi Uygula", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // İkincil Aksiyon Butonları
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.skipToNextWord() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.SkipNext, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sonraki")
                }

                Button(
                    onClick = { viewModel.markAsLearned() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ezberledim", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bilimsel Algoritma Bilgi Kartı
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🧠 Nasıl Çalışıyor?",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Telefonunun kilidini her açtığında kelime 1 defa görülmüş sayılır.\n" +
                                "• Ebbinghaus unutma eğrisi uyarınca, 10 kez görülen kelime uzun süreli belleğe geçer.\n" +
                                "• Sayaç 10 olduğunda sistem otomatik yeni kelimeye ve yeni bir fotoğrafa geçer.\n" +
                                "• Kelimeler ve fotoğraflar internetten otomatik olarak indirilir ve güncellenir.",
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = Color(0xFFB0BEC5)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
