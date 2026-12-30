package com.huseyinkoru.wordlock.data.local

import android.content.Context

class PreferenceHelper(context: Context) {

    private val prefs = context.getSharedPreferences("wordlock_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_SELECTED_LEVEL = "selected_level"
        private const val KEY_ROTATION_MINUTES = "rotation_minutes"
        private const val KEY_LAST_WORD_SWITCH_TIME = "last_word_switch_time"
        private const val KEY_LAST_EXPOSURE_TIME = "last_exposure_time"
        private const val KEY_INITIAL_WALLPAPER_APPLIED = "initial_wallpaper_applied"

        val AVAILABLE_LEVELS = listOf("ALL", "A1", "A2", "B1", "B2", "C1")
        val AVAILABLE_ROTATION_MINUTES = listOf(15, 30, 60, 180)
        const val DEFAULT_ROTATION_MINUTES = 60
    }

    fun getSelectedLevel(): String {
        return prefs.getString(KEY_SELECTED_LEVEL, "ALL") ?: "ALL"
    }

    fun setSelectedLevel(level: String) {
        prefs.edit().putString(KEY_SELECTED_LEVEL, level).apply()
    }

    fun getRotationMinutes(): Int {
        return prefs.getInt(KEY_ROTATION_MINUTES, DEFAULT_ROTATION_MINUTES)
    }

    fun setRotationMinutes(minutes: Int) {
        prefs.edit().putInt(KEY_ROTATION_MINUTES, minutes).apply()
    }

    fun getLastWordSwitchTime(): Long {
        return prefs.getLong(KEY_LAST_WORD_SWITCH_TIME, 0L)
    }

    fun setLastWordSwitchTime(timestampMs: Long) {
        prefs.edit().putLong(KEY_LAST_WORD_SWITCH_TIME, timestampMs).apply()
    }

    fun getLastExposureTime(): Long {
        return prefs.getLong(KEY_LAST_EXPOSURE_TIME, 0L)
    }

    fun setLastExposureTime(timestampMs: Long) {
        prefs.edit().putLong(KEY_LAST_EXPOSURE_TIME, timestampMs).apply()
    }

    fun isInitialWallpaperApplied(): Boolean {
        return prefs.getBoolean(KEY_INITIAL_WALLPAPER_APPLIED, false)
    }

    fun setInitialWallpaperApplied(applied: Boolean) {
        prefs.edit().putBoolean(KEY_INITIAL_WALLPAPER_APPLIED, applied).apply()
    }
}
