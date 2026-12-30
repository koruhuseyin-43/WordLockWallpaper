package com.huseyinkoru.wordlock.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huseyinkoru.wordlock.data.model.GrammarQuestion
import com.huseyinkoru.wordlock.ui.MainViewModel
import com.huseyinkoru.wordlock.ui.theme.GoldAccent
import com.huseyinkoru.wordlock.ui.theme.EmeraldGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarQuizScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val grammarQuestions by viewModel.grammarQuestions.collectAsState()
    val grammarAnswers by viewModel.grammarAnswers.collectAsState()
    val grammarFinished by viewModel.grammarFinished.collectAsState()
    val isLoadingGrammar by viewModel.isLoadingGrammar.collectAsState()
    val selectedLevel by viewModel.selectedLevel.collectAsState()

    LaunchedEffect(Unit) {
        if (grammarQuestions.isEmpty()) {
            viewModel.loadGrammarQuiz()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Grammar Testi", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        if (grammarQuestions.isNotEmpty() && !grammarFinished) {
                            val answered = grammarAnswers.size
                            Text(
                                text = "$answered/${grammarQuestions.size} cevaplandı",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    // Seviye rozeti
                    Surface(
                        color = Color(0x30FFD700),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text(
                            text = if (selectedLevel == "ALL") "Tüm Seviyeler" else selectedLevel,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0D1117)
                )
            )
        },
        containerColor = Color(0xFF0D1117)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                isLoadingGrammar -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = GoldAccent)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Sorular yükleniyor...", color = Color.Gray)
                    }
                }

                grammarFinished -> {
                    GrammarResultScreen(
                        questions = grammarQuestions,
                        answers = grammarAnswers,
                        selectedLevel = selectedLevel,
                        onRetake = { viewModel.loadGrammarQuiz() },
                        onBack = onBack
                    )
                }

                grammarQuestions.isNotEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // İlerleme çubuğu
                        val progress = grammarAnswers.size.toFloat() / grammarQuestions.size
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = EmeraldGreen,
                            trackColor = Color(0xFF1E2D5A)
                        )

                        // Sorular
                        grammarQuestions.forEachIndexed { index, question ->
                            val userAnswer = grammarAnswers[index]
                            GrammarQuestionCard(
                                index = index,
                                question = question,
                                userAnswer = userAnswer,
                                onAnswerSelected = { answer ->
                                    viewModel.answerGrammarQuestion(index, answer)
                                }
                            )
                        }

                        // Bitir butonu
                        if (grammarAnswers.size == grammarQuestions.size) {
                            Button(
                                onClick = { viewModel.submitGrammarQuiz() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                            ) {
                                Text(
                                    "Sınavı Bitir",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Sorular yüklenemedi.", color = Color.Gray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { viewModel.loadGrammarQuiz() }) {
                            Text("Tekrar Dene")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GrammarQuestionCard(
    index: Int,
    question: GrammarQuestion,
    userAnswer: String?,
    onAnswerSelected: (String) -> Unit
) {
    var showExplanation by remember(userAnswer) { mutableStateOf(userAnswer != null && userAnswer != question.correctAnswer) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161B27))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Soru numarası + konu rozeti
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Soru ${index + 1}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent
                )
                Surface(
                    color = Color(0xFF1E2D5A),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = question.level,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF90CAF9)
                        )
                        Text(
                            text = "• ${question.topic}",
                            modifier = Modifier.padding(end = 6.dp, top = 3.dp, bottom = 3.dp),
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Soru metni
            Text(
                text = question.question,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Şıklar
            question.options.forEach { option ->
                val isSelected = userAnswer == option
                val isCorrect = option == question.correctAnswer
                val isWrong = isSelected && !isCorrect
                val answered = userAnswer != null

                val bgColor = when {
                    answered && isCorrect -> Color(0x2500E676)
                    answered && isWrong -> Color(0x25FF5252)
                    isSelected -> Color(0x25FFD700)
                    else -> Color(0xFF1E2534)
                }
                val borderColor = when {
                    answered && isCorrect -> EmeraldGreen
                    answered && isWrong -> Color(0xFFFF5252)
                    isSelected -> GoldAccent
                    else -> Color(0xFF2A3040)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgColor)
                        .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                        .clickable(enabled = !answered) { onAnswerSelected(option) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option,
                        fontSize = 14.sp,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    if (answered) {
                        when {
                            isCorrect -> Icon(Icons.Default.CheckCircle, null, tint = EmeraldGreen, modifier = Modifier.size(18.dp))
                            isWrong -> Icon(Icons.Default.Cancel, null, tint = Color(0xFFFF5252), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Yanlış cevap açıklaması
            if (userAnswer != null && userAnswer != question.correctAnswer) {
                Spacer(modifier = Modifier.height(10.dp))
                AnimatedVisibility(visible = true) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0x30FF5252), Color(0x10FF5252))
                                ),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "📚 Gramer Açıklaması",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF8A80)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = question.explanation,
                            fontSize = 13.sp,
                            color = Color(0xFFECEFF1),
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "✅ Doğru cevap: ${question.correctAnswer}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GrammarResultScreen(
    questions: List<GrammarQuestion>,
    answers: Map<Int, String>,
    selectedLevel: String,
    onRetake: () -> Unit,
    onBack: () -> Unit
) {
    val correct = questions.indices.count { i -> answers[i] == questions[i].correctAnswer }
    val total = questions.size
    val percentage = if (total > 0) (correct * 100f / total).toInt() else 0

    val (grade, gradeColor) = when {
        percentage >= 90 -> "Mükemmel! 🎉" to EmeraldGreen
        percentage >= 70 -> "İyi! 👍" to Color(0xFF64B5F6)
        percentage >= 50 -> "Orta 📖" to GoldAccent
        else -> "Daha Çok Çalış 💪" to Color(0xFFFF8A80)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Skor kartı
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161B27))
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = grade,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = gradeColor
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "$correct / $total",
                    fontSize = 52.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "doğru cevap",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(16.dp))

                LinearProgressIndicator(
                    progress = { percentage / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = gradeColor,
                    trackColor = Color(0xFF2A3040)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "%$percentage başarı",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = gradeColor
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Yanlış cevapların özeti
        val wrongOnes = questions.indices.filter { i -> answers[i] != questions[i].correctAnswer }
        if (wrongOnes.isNotEmpty()) {
            Text(
                text = "Yanlış Cevaplar (${wrongOnes.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            wrongOnes.forEach { i ->
                val q = questions[i]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A0A0A))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = q.topic,
                                fontSize = 11.sp,
                                color = Color(0xFF90CAF9)
                            )
                            Text(
                                text = q.level,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = q.question,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Senin cevabın: ${answers[i] ?: "-"}",
                            fontSize = 12.sp,
                            color = Color(0xFFFF8A80)
                        )
                        Text(
                            text = "Doğru cevap: ${q.correctAnswer}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = q.explanation,
                            fontSize = 12.sp,
                            color = Color(0xFFB0BEC5),
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Tekrar et butonu
        Button(
            onClick = onRetake,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
        ) {
            Text(
                "Tekrar Test Et",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Ana Ekrana Dön", color = Color.White)
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}
