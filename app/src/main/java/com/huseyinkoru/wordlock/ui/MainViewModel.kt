package com.huseyinkoru.wordlock.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.huseyinkoru.wordlock.data.local.PreferenceHelper
import com.huseyinkoru.wordlock.data.model.GrammarQuestion
import com.huseyinkoru.wordlock.data.model.Word
import com.huseyinkoru.wordlock.data.repository.QuizQuestion
import com.huseyinkoru.wordlock.data.repository.WordRepository
import com.huseyinkoru.wordlock.engine.SpacedRepetitionEngine
import com.huseyinkoru.wordlock.engine.WallpaperHelper
import com.huseyinkoru.wordlock.engine.WallpaperWorker
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WordRepository(application)
    private val wallpaperHelper = WallpaperHelper(application)
    private val prefs = PreferenceHelper(application)

    // ── Kelime akışları ──────────────────────────────────────────────────

    val activeWord: StateFlow<Word?> = repository.activeWordFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activePoolWords: StateFlow<List<Word>> = repository.activePoolFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val learnedWords: StateFlow<List<Word>> = repository.learnedWordsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skippedWords: StateFlow<List<Word>> = repository.skippedWordsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Seviye & Otomatik değişim süresi ────────────────────────────────

    private val _selectedLevel = MutableStateFlow(prefs.getSelectedLevel())
    val selectedLevel: StateFlow<String> = _selectedLevel.asStateFlow()

    private val _rotationMinutes = MutableStateFlow(prefs.getRotationMinutes())
    val rotationMinutes: StateFlow<Int> = _rotationMinutes.asStateFlow()

    fun setLevel(level: String) {
        prefs.setSelectedLevel(level)
        _selectedLevel.value = level
        viewModelScope.launch {
            repository.selectWordToShow(level = level)
            applyLockWallpaperNow()
        }
    }

    fun setRotationMinutes(minutes: Int) {
        prefs.setRotationMinutes(minutes)
        _rotationMinutes.value = minutes
        WallpaperWorker.schedulePeriodicSync(getApplication())
        _statusMessage.value = "Otomatik değişim süresi güncellendi ✅"
    }

    // ── Görsel & durum ──────────────────────────────────────────────────

    private val _currentImageFile = MutableStateFlow<File?>(null)
    val currentImageFile: StateFlow<File?> = _currentImageFile.asStateFlow()

    private val _isApplying = MutableStateFlow(false)
    val isApplying: StateFlow<Boolean> = _isApplying.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    // ── Kelime sınavı ───────────────────────────────────────────────────

    private val _quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val quizQuestions: StateFlow<List<QuizQuestion>> = _quizQuestions.asStateFlow()

    private val _quizAnswers = MutableStateFlow<Map<Int, String>>(emptyMap())
    val quizAnswers: StateFlow<Map<Int, String>> = _quizAnswers.asStateFlow()

    private val _quizFinished = MutableStateFlow(false)
    val quizFinished: StateFlow<Boolean> = _quizFinished.asStateFlow()

    // ── Grammar sınavı ──────────────────────────────────────────────────

    private val _grammarQuestions = MutableStateFlow<List<GrammarQuestion>>(emptyList())
    val grammarQuestions: StateFlow<List<GrammarQuestion>> = _grammarQuestions.asStateFlow()

    private val _grammarAnswers = MutableStateFlow<Map<Int, String>>(emptyMap())
    val grammarAnswers: StateFlow<Map<Int, String>> = _grammarAnswers.asStateFlow()

    private val _grammarFinished = MutableStateFlow(false)
    val grammarFinished: StateFlow<Boolean> = _grammarFinished.asStateFlow()

    private val _isLoadingGrammar = MutableStateFlow(false)
    val isLoadingGrammar: StateFlow<Boolean> = _isLoadingGrammar.asStateFlow()

    // ── Init ─────────────────────────────────────────────────────────────

    init {
        viewModelScope.launch {
            activeWord.collect { word ->
                if (word != null) {
                    val file = repository.getOrFetchImageForWord(word)
                    _currentImageFile.value = file
                    if (!prefs.isInitialWallpaperApplied()) {
                        val ok = wallpaperHelper.updateLockScreenWallpaper()
                        if (ok) {
                            prefs.setInitialWallpaperApplied(true)
                            prefs.setLastWordSwitchTime(System.currentTimeMillis())
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            if (repository.getActiveWord() == null) {
                repository.selectWordToShow(level = _selectedLevel.value)
            }
        }
    }

    // ── Duvar kâğıdı ─────────────────────────────────────────────────────

    fun applyLockWallpaperNow() {
        viewModelScope.launch {
            _isApplying.value = true
            _statusMessage.value = "Kilit ekranı hazırlanıyor..."
            val success = wallpaperHelper.updateLockScreenWallpaper()
            if (success) {
                prefs.setInitialWallpaperApplied(true)
                prefs.setLastWordSwitchTime(System.currentTimeMillis())
            }
            _isApplying.value = false
            _statusMessage.value = if (success) "Kilit ekranı güncellendi! ✅" else "Hata oluştu."
        }
    }

    fun switchToNextWord() {
        viewModelScope.launch {
            val next = repository.switchToNextAvailableWord(level = _selectedLevel.value)
            if (next != null) {
                applyLockWallpaperNow()
            } else {
                _statusMessage.value = "Havuzda başka kelime bulunamadı."
            }
        }
    }

    fun syncWordsFromInternet() {
        viewModelScope.launch {
            _isSyncing.value = true
            val count = repository.syncWordsFromInternet()
            _isSyncing.value = false
            _statusMessage.value = if (count > 0) {
                "$count yeni kelime internetten indirildi! 🌐"
            } else {
                "Kelime havuzun güncel veya internet bağlantısı yok."
            }
        }
    }

    // ── "Zaten Biliyorum" ────────────────────────────────────────────────

    fun skipCurrentWordAsKnown() {
        viewModelScope.launch {
            val next = repository.skipActiveWordAsKnown(level = _selectedLevel.value)
            if (next != null) {
                applyLockWallpaperNow()
                _statusMessage.value = "Kelime atlandı. Yeni kelime yüklendi! ✅"
            } else {
                _statusMessage.value = "Bu kelime atlandı."
            }
        }
    }

    fun restoreSkippedWord(wordId: Long) {
        viewModelScope.launch {
            repository.restoreSkippedWord(wordId)
            _statusMessage.value = "Kelime tekrar havuza eklendi."
        }
    }

    // ── Genel ────────────────────────────────────────────────────────────

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            applyLockWallpaperNow()
            _statusMessage.value = "İlerleme sıfırlandı ve ilk 7 kelime aktif edildi."
        }
    }

    fun nextReviewDescription(word: Word): String = SpacedRepetitionEngine.nextReviewDescription(word)
    fun stageLabel(stage: Int): String = SpacedRepetitionEngine.stageLabel(stage)

    fun clearStatus() { _statusMessage.value = null }

    // ── Kelime Sınavı ─────────────────────────────────────────────────────

    fun loadQuiz() {
        viewModelScope.launch {
            _quizQuestions.value = repository.buildQuizQuestions(5, _selectedLevel.value)
            _quizAnswers.value = emptyMap()
            _quizFinished.value = false
        }
    }

    fun answerQuestion(questionIndex: Int, selectedAnswer: String) {
        if (_quizFinished.value) return
        val current = _quizAnswers.value.toMutableMap()
        current[questionIndex] = selectedAnswer
        _quizAnswers.value = current
    }

    fun submitQuiz() {
        viewModelScope.launch {
            val questions = _quizQuestions.value
            val answers = _quizAnswers.value
            questions.forEachIndexed { index, question ->
                val userAnswer = answers[index]
                val isCorrect = userAnswer == question.correctAnswer
                repository.recordQuizAnswer(question.word.id, isCorrect)
            }
            _quizFinished.value = true
        }
    }

    fun quizScore(): Pair<Int, Int> {
        val questions = _quizQuestions.value
        val answers = _quizAnswers.value
        val correct = questions.indices.count { i -> answers[i] == questions[i].correctAnswer }
        return Pair(correct, questions.size)
    }

    // ── Grammar Sınavı ───────────────────────────────────────────────────

    fun loadGrammarQuiz() {
        viewModelScope.launch {
            _isLoadingGrammar.value = true
            _grammarQuestions.value = emptyList()
            _grammarAnswers.value = emptyMap()
            _grammarFinished.value = false
            _grammarQuestions.value = repository.buildGrammarQuiz(_selectedLevel.value)
            _isLoadingGrammar.value = false
        }
    }

    fun answerGrammarQuestion(questionIndex: Int, selectedAnswer: String) {
        if (_grammarFinished.value) return
        val current = _grammarAnswers.value.toMutableMap()
        current[questionIndex] = selectedAnswer
        _grammarAnswers.value = current
    }

    fun submitGrammarQuiz() {
        _grammarFinished.value = true
    }
}
