package com.huseyinkoru.wordlock.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huseyinkoru.wordlock.data.model.Word
import com.huseyinkoru.wordlock.engine.SpacedRepetitionEngine
import com.huseyinkoru.wordlock.ui.MainViewModel
import com.huseyinkoru.wordlock.ui.theme.DarkSurface
import com.huseyinkoru.wordlock.ui.theme.EmeraldGreen
import com.huseyinkoru.wordlock.ui.theme.GlassBorder
import com.huseyinkoru.wordlock.ui.theme.GoldAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordListScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val activePool by viewModel.activePoolWords.collectAsState()
    val learnedWords by viewModel.learnedWords.collectAsState()
    val skippedWords by viewModel.skippedWords.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("İlerlemeyi Sıfırla") },
            text = { Text("Tüm tekrar aşamaları ve öğrenilenler sıfırlanıp en baştan başlansın mı?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetProgress()
                        showResetDialog = false
                    }
                ) {
                    Text("Sıfırla", color = Color(0xFFEF5350))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("İptal")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelime Havuzu") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    IconButton(onClick = { showResetDialog = true }) {
                        Icon(Icons.Default.RestartAlt, contentDescription = "Sıfırla", tint = Color.LightGray)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 3 sekme
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = Color.White
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Aktif (${activePool.size})", fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Kalıcı (${learnedWords.size})", fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Atlanan (${skippedWords.size})", fontSize = 12.sp) }
                )
            }

            when (selectedTab) {
                0 -> WordTabContent(
                    words = activePool,
                    emptyText = "Aktif havuz boş",
                    emptySubText = "",
                    isLearnedTab = false,
                    isSkippedTab = false,
                    onRestore = null
                )
                1 -> WordTabContent(
                    words = learnedWords,
                    emptyText = "Henüz kalıcı hafızaya geçen kelime yok",
                    emptySubText = "Kelimeler 30 günlük tekrarı tamamlayınca buraya geçer!",
                    isLearnedTab = true,
                    isSkippedTab = false,
                    onRestore = null
                )
                2 -> WordTabContent(
                    words = skippedWords,
                    emptyText = "Atlanmış kelime yok",
                    emptySubText = "\"Biliyorum\" dediğin kelimeler buraya gelir.",
                    isLearnedTab = false,
                    isSkippedTab = true,
                    onRestore = { wordId -> viewModel.restoreSkippedWord(wordId) }
                )
            }
        }
    }
}

@Composable
private fun WordTabContent(
    words: List<Word>,
    emptyText: String,
    emptySubText: String,
    isLearnedTab: Boolean,
    isSkippedTab: Boolean,
    onRestore: ((Long) -> Unit)?
) {
    if (words.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = emptyText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Gray
                )
                if (emptySubText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = emptySubText,
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(words, key = { it.id }) { word ->
                WordItemCard(
                    word = word,
                    isLearnedTab = isLearnedTab,
                    isSkippedTab = isSkippedTab,
                    onRestore = onRestore
                )
            }
        }
    }
}

@Composable
private fun WordItemCard(
    word: Word,
    isLearnedTab: Boolean,
    isSkippedTab: Boolean,
    onRestore: ((Long) -> Unit)?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, GlassBorder),
        colors = CardDefaults.cardColors(
            containerColor = if (isSkippedTab) Color(0xFF161A2E) else DarkSurface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = word.english.replaceFirstChar { it.uppercase() },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSkippedTab) Color.Gray else Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "[${word.level}]",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = word.turkish,
                    fontSize = 14.sp,
                    color = if (isSkippedTab) Color.DarkGray else GoldAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when {
                        isSkippedTab -> "Zaten biliyorum olarak işaretlendi"
                        isLearnedTab -> "Toplam ${word.totalExposures} kez tekrar edildi"
                        else -> "${SpacedRepetitionEngine.stageLabel(word.repetitionStage)} • ${SpacedRepetitionEngine.nextReviewDescription(word)}"
                    },
                    fontSize = 12.sp,
                    color = if (isSkippedTab) Color(0xFF555577) else Color(0xFF90A4AE)
                )
            }

            if (isSkippedTab && onRestore != null) {
                // Geri al butonu
                IconButton(onClick = { onRestore(word.id) }) {
                    Icon(
                        Icons.Default.Undo,
                        contentDescription = "Geri Al",
                        tint = Color(0xFF90CAF9)
                    )
                }
            } else {
                Icon(
                    imageVector = if (isLearnedTab) Icons.Default.Check else Icons.Default.Schedule,
                    contentDescription = null,
                    tint = if (isLearnedTab) EmeraldGreen else GoldAccent
                )
            }
        }
    }
}
