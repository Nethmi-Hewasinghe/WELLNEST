package com.example.wellnest4.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class WellnessPrefs(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    // ---------- Habits ----------
    fun getHabits(): MutableList<Habit> {
        val json = prefs.getString(KEY_HABITS, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<Habit>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }
    fun saveHabits(habits: List<Habit>) {
        prefs.edit().putString(KEY_HABITS, gson.toJson(habits)).apply()
    }

    // ---------- Moods ----------
    fun getMoods(): MutableList<MoodEntry> {
        val json = prefs.getString(KEY_MOODS, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<MoodEntry>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }
    fun saveMoods(moods: List<MoodEntry>) {
        prefs.edit().putString(KEY_MOODS, gson.toJson(moods)).apply()
    }

    // ---------- Hydration & settings ----------
    var hydrationIntervalMinutes: Int
        get() = prefs.getInt(KEY_HYDRATION_INTERVAL_MIN, 60)
        set(value) { prefs.edit().putInt(KEY_HYDRATION_INTERVAL_MIN, value).apply() }

    var hydrationEnabled: Boolean
        get() = prefs.getBoolean(KEY_HYDRATION_ENABLED, false)
        set(value) { prefs.edit().putBoolean(KEY_HYDRATION_ENABLED, value).apply() }

    var cupSizeMl: Int
        get() = prefs.getInt(KEY_CUP_SIZE_ML, 250)
        set(value) { prefs.edit().putInt(KEY_CUP_SIZE_ML, value).apply() }

    var dailyGoalMl: Int
        get() = prefs.getInt(KEY_DAILY_GOAL_ML, 2000)
        set(value) { prefs.edit().putInt(KEY_DAILY_GOAL_ML, value).apply() }

    var waterTodayMl: Int
        get() = prefs.getInt(KEY_WATER_TODAY_ML, 0)
        set(value) { prefs.edit().putInt(KEY_WATER_TODAY_ML, value).apply() }

    var windowStartMinutes: Int
        get() = prefs.getInt(KEY_WINDOW_START, 8 * 60)
        set(value) { prefs.edit().putInt(KEY_WINDOW_START, value).apply() }

    var windowEndMinutes: Int
        get() = prefs.getInt(KEY_WINDOW_END, 22 * 60)
        set(value) { prefs.edit().putInt(KEY_WINDOW_END, value).apply() }

    var userName: String?
        get() = prefs.getString(KEY_USER_NAME, null)
        set(value) { prefs.edit().putString(KEY_USER_NAME, value).apply() }

    var notificationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true)
        set(value) { prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, value).apply() }

    var darkTheme: Boolean
        get() = prefs.getBoolean(KEY_DARK_THEME, false)
        set(value) { prefs.edit().putBoolean(KEY_DARK_THEME, value).apply() }

    var password: String?
        get() = prefs.getString(KEY_PASSWORD, null)
        set(value) { prefs.edit().putString(KEY_PASSWORD, value).apply() }

    var profilePhotoUri: String?
        get() = prefs.getString(KEY_PROFILE_PHOTO_URI, null)
        set(value) { prefs.edit().putString(KEY_PROFILE_PHOTO_URI, value).apply() }

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) { prefs.edit().putBoolean(KEY_IS_LOGGED_IN, value).apply() }

    // ---------- Change listeners for auto-refresh UIs ----------
    fun registerChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener) =
        prefs.registerOnSharedPreferenceChangeListener(l)

    fun unregisterChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener) =
        prefs.unregisterOnSharedPreferenceChangeListener(l)

    // ---------- Clear everything ----------
    /** Deletes ALL stored preferences for the app (habits, moods, water, settings, etc.). */
    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        const val PREFS_NAME = "wellness_prefs"

        // Exposed keys used by listeners
        const val KEY_HABITS = "habits"
        const val KEY_MOODS = "moods"
        const val KEY_CUP_SIZE_ML = "cup_size_ml"
        const val KEY_DAILY_GOAL_ML = "daily_goal_ml"
        const val KEY_WATER_TODAY_ML = "water_today_ml"

        // Other keys
        const val KEY_HYDRATION_INTERVAL_MIN = "hydration_interval_min"
        const val KEY_HYDRATION_ENABLED = "hydration_enabled"
        const val KEY_WINDOW_START = "window_start"
        const val KEY_WINDOW_END = "window_end"
        const val KEY_USER_NAME = "user_name"
        const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        const val KEY_DARK_THEME = "dark_theme"
        const val KEY_PASSWORD = "password"
        const val KEY_PROFILE_PHOTO_URI = "profile_photo_uri"
        const val KEY_IS_LOGGED_IN = "is_logged_in"
    }
}
