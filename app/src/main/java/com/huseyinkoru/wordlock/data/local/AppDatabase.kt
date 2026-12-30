package com.huseyinkoru.wordlock.data.local

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.huseyinkoru.wordlock.data.model.Word
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.InputStreamReader

private data class WordJsonDto(
    val english: String,
    val turkish: String,
    val phonetic: String = "",
    val partOfSpeech: String = "",
    val exampleEn: String = "",
    val exampleTr: String = "",
    val level: String = "B1",
    val imageKeyword: String = ""
)

private val populateMutex = Mutex()

@Database(entities = [Word::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun wordDao(): WordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "word_lock_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                populateAndActivateWords(context)
            }
        }

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            CoroutineScope(Dispatchers.IO).launch {
                populateAndActivateWords(context)
            }
        }
    }
}

suspend fun populateAndActivateWords(context: Context) {
    populateMutex.withLock {
        try {
            val database = AppDatabase.getInstance(context)
            val dao = database.wordDao()
            val level = PreferenceHelper(context).getSelectedLevel()

            if (dao.getWordCount() == 0) {
                val inputStream = context.assets.open("oxford_words.json")
                val reader = InputStreamReader(inputStream)
                val type = object : TypeToken<List<WordJsonDto>>() {}.type
                val rawWords: List<WordJsonDto> = Gson().fromJson(reader, type)
                reader.close()

                val words = rawWords.map { dto ->
                    Word(
                        english = dto.english.trim(),
                        turkish = dto.turkish.trim(),
                        phonetic = dto.phonetic,
                        partOfSpeech = dto.partOfSpeech,
                        exampleEn = dto.exampleEn,
                        exampleTr = dto.exampleTr,
                        level = dto.level,
                        imageKeyword = dto.imageKeyword,
                        easeFactor = 2.5f
                    )
                }
                dao.insertAll(words)
            }

            if (dao.getActivePoolCountByLevel(level) == 0) {
                dao.activateNextWords(7, level)
            }

            if (dao.getActiveWordSync() == null) {
                val due = dao.getWordDueForReview(System.currentTimeMillis(), level)
                    ?: dao.getNextNewWord(level)
                if (due != null) {
                    dao.clearActiveWord()
                    dao.setActiveWord(due.id)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
