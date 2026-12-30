package com.huseyinkoru.wordlock.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huseyinkoru.wordlock.ui.MainViewModel
import com.huseyinkoru.wordlock.ui.theme.DarkSurface
import com.huseyinkoru.wordlock.ui.theme.EmeraldGreen
import com.huseyinkoru.wordlock.ui.theme.GlassBorder
import com.huseyinkoru.wordlock.ui.theme.GoldAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val questions by viewModel.quizQuestions.collectAsState()
    val answers by viewModel.quizAnswers.collectAsState()
    val finished by viewModel.quizFinished.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadQuiz()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📝 Haftalık Sınav") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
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
        if (questions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (finished) {
                item {
                    val (correctCount, totalCount) = viewModel.quizScore()
                    val weakWords = questions.filterIndexed { i, q ->
                        answers[i] != q.correctAnswer
                    }.map { it.word.english }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (correctCount >= 4) Color(0xFF1B3A26) else Color(0xFF3A241B)
                        )
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = if (correctCount == totalCount) "🎉 Mükemmel! $correctCount / $totalCount Doğru!"
                                else "📊 Sonuç: $correctCount / $totalCount Doğru",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (weakWords.isEmpty()) {
                                    "Tüm kelimeleri harika hatırlıyorsun! Tekrar aralıkların uzatıldı."
                                } else {
                                    "Yanlış bilinenler daha sık tekrar edilecek: ${weakWords.joinToString(", ")}"
                                },
                                fontSize = 14.sp,
                                color = Color(0xFFE0E0E0)
                            )
                        }
                    }
                }
            }

            itemsIndexed(questions) { index, question ->
                val selectedOption = answers[index]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, GlassBorder),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Soru ${index + 1} / ${questions.size}",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Oxford ${question.word.level}",
                                fontSize = 12.sp,
                                color = GoldAccent
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = question.word.english.replaceFirstChar { it.uppercase() },
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (question.word.phonetic.isNotEmpty()) {
                            Text(
                                text = "${question.word.phonetic} (${question.word.partOfSpeech})",
                                fontSize = 13.sp,
                                color = Color(0xFFB0BEC5)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        question.options.forEach { option ->
                            val isSelected = selectedOption == option
                            val isCorrect = option == question.correctAnswer

                            val containerColor = when {
                                finished && isCorrect -> Color(0xFF1F4D2E)
                                finished && isSelected && !isCorrect -> Color(0xFF5A1F1F)
                                isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                else -> Color(0xFF282832)
                            }

                            val borderColor = when {
                                finished && isCorrect -> EmeraldGreen
                                finished && isSelected && !isCorrect -> Color(0xFFEF5350)
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> Color.Transparent
                            }

                            Surface(
                                onClick = { viewModel.answerQuestion(index, option) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = containerColor,
                                border = if (borderColor != Color.Transparent) BorderStroke(1.5.dp, borderColor) else null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = option,
                                        fontSize = 15.sp,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (finished && isCorrect) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = "Doğru",
                                            tint = EmeraldGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else if (finished && isSelected && !isCorrect) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Yanlış",
                                            tint = Color(0xFFEF5350),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                if (!finished) {
                    val allAnswered = answers.size == questions.size
                    Button(
                        onClick = { viewModel.submitQuiz() },
                        enabled = allAnswered,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                    ) {
                        Text(
                            text = if (allAnswered) "Sınavı Bitir ve Değerlendir" else "Tüm Soruları İşaretle (${answers.size}/${questions.size})",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.loadQuiz() },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Yeni Test")
                        }
                        Button(
                            onClick = onBack,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Ana Ekrana Dön")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
