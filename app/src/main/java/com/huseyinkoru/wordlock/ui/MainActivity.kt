package com.huseyinkoru.wordlock.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import com.huseyinkoru.wordlock.engine.LockScreenMonitorService
import com.huseyinkoru.wordlock.ui.screens.GrammarQuizScreen
import com.huseyinkoru.wordlock.ui.screens.MainScreen
import com.huseyinkoru.wordlock.ui.screens.QuizScreen
import com.huseyinkoru.wordlock.ui.screens.SplashScreen
import com.huseyinkoru.wordlock.ui.screens.WordListScreen
import com.huseyinkoru.wordlock.ui.theme.WordLockWallpaperTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private val openQuizState = mutableStateOf(false)

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* İzin verildi veya reddedildi */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        openQuizState.value = intent?.getBooleanExtra("open_quiz", false) ?: false
        requestNotificationPermissionIfNeeded()

        setContent {
            WordLockWallpaperTheme {
                var currentScreen by remember {
                    mutableStateOf("splash")
                }

                LaunchedEffect(openQuizState.value) {
                    if (openQuizState.value) {
                        currentScreen = "quiz"
                        openQuizState.value = false
                    }
                }

                when (currentScreen) {
                    "splash" -> SplashScreen(
                        onSplashFinished = { currentScreen = "main" }
                    )
                    "main" -> MainScreen(
                        viewModel = viewModel,
                        onNavigateToLearned = { currentScreen = "learned" },
                        onNavigateToQuiz = {
                            viewModel.loadQuiz()
                            currentScreen = "quiz"
                        },
                        onNavigateToGrammarQuiz = {
                            viewModel.loadGrammarQuiz()
                            currentScreen = "grammar_quiz"
                        }
                    )
                    "learned" -> WordListScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = "main" }
                    )
                    "quiz" -> QuizScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = "main" }
                    )
                    "grammar_quiz" -> GrammarQuizScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = "main" }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        LockScreenMonitorService.ensureRunning(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra("open_quiz", false)) {
            openQuizState.value = true
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = Manifest.permission.POST_NOTIFICATIONS
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(permission)
            }
        }
    }
}
