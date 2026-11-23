package com.huseyinkoru.wordlock.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.*
import com.huseyinkoru.wordlock.ui.screens.MainScreen
import com.huseyinkoru.wordlock.ui.screens.WordListScreen
import com.huseyinkoru.wordlock.ui.theme.WordLockWallpaperTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WordLockWallpaperTheme {
                var currentScreen by remember { mutableStateOf("main") }

                when (currentScreen) {
                    "main" -> MainScreen(
                        viewModel = viewModel,
                        onNavigateToLearned = { currentScreen = "learned" }
                    )
                    "learned" -> WordListScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = "main" }
                    )
                }
            }
        }
    }
}
