package com.huseyinkoru.wordlock.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.huseyinkoru.wordlock.data.model.Word
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.InputStreamReader

@Database(entities = [Word::class], version = 1, exportSchema = false)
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
                    .addCallback(DatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                populateInitialWords(context)
            }
        }
    }
}

suspend fun populateInitialWords(context: Context) {
    try {
        val database = AppDatabase.getInstance(context)
        val dao = database.wordDao()
        if (dao.getWordCount() == 0) {
            val assetManager = context.assets
            val inputStream = assetManager.open("oxford_words.json")
            val reader = InputStreamReader(inputStream)
            val type = object : TypeToken<List<Word>>() {}.type
            val initialWords: List<Word> = Gson().fromJson(reader, type)
            reader.close()

            if (initialWords.isNotEmpty()) {
                dao.insertAll(initialWords)
                // İlk kelimeyi varsayılan aktif kelime yap
                val first = dao.getNextUnlearnedWord(-1)
                if (first != null) {
                    dao.setCurrentWord(first.id)
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
