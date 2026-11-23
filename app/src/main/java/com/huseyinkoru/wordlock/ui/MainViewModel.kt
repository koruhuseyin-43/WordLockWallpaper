package com.huseyinkoru.wordlock.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.huseyinkoru.wordlock.data.model.Word
import com.huseyinkoru.wordlock.data.repository.WordRepository
import com.huseyinkoru.wordlock.engine.WallpaperHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WordRepository(application)
    private val wallpaperHelper = WallpaperHelper(application)

    val currentWord: StateFlow<Word?> = repository.currentWordFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val learnedWords: StateFlow<List<Word>> = repository.learnedWordsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentImageFile = MutableStateFlow<File?>(null)
    val currentImageFile: StateFlow<File?> = _currentImageFile.asStateFlow()

    private val _isApplying = MutableStateFlow(false)
    val isApplying: StateFlow<Boolean> = _isApplying.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            currentWord.collect { word ->
                if (word != null) {
                    loadImageForWord(word)
                }
            }
        }
    }

    private fun loadImageForWord(word: Word) {
        viewModelScope.launch {
            val file = repository.getOrFetchImageForWord(word)
            _currentImageFile.value = file
        }
    }

    fun applyLockWallpaperNow() {
        viewModelScope.launch {
            _isApplying.value = true
            _statusMessage.value = "Kilit ekranı duvar kâğıdı hazırlanıyor..."
            val success = wallpaperHelper.updateLockScreenWallpaper()
            _isApplying.value = false
            _statusMessage.value = if (success) {
                "Kilit ekranı başarıyla güncellendi!"
            } else {
                "Güncellenirken bir hata oluştu."
            }
        }
    }

    fun skipToNextWord() {
        viewModelScope.launch {
            val next = repository.selectNextWord()
            if (next != null) {
                applyLockWallpaperNow()
            }
        }
    }

    fun markAsLearned() {
        viewModelScope.launch {
            val next = repository.markCurrentWordAsLearned()
            if (next != null) {
                applyLockWallpaperNow()
            }
        }
    }

    fun syncWordsFromInternet() {
        viewModelScope.launch {
            _isSyncing.value = true
            val count = repository.syncWordsFromInternet()
            _isSyncing.value = false
            _statusMessage.value = if (count > 0) {
                "$count yeni kelime internetten başarıyla indirildi!"
            } else {
                "Tüm kelimeler güncel veya internet bağlantısı kontrol ediliyor."
            }
        }
    }

    fun clearStatus() {
        _statusMessage.value = null
    }
}
