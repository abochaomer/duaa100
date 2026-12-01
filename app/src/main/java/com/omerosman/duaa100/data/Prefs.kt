package com.omerosman.duaa100.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class Settings(
    val background: String = "auto",
    val fontScale: Float = 1f,
    val glassDim: Float = 0.34f,
    val showNotes: Boolean = true,
    val showTashkeel: Boolean = true,
    val keepScreenOn: Boolean = true,
    val haptics: Boolean = true,
    val reminder: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
)

class Prefs(context: Context) {
    private val store = context.applicationContext.dataStore

    private object K {
        val background = stringPreferencesKey("background")
        val fontScale = floatPreferencesKey("font_scale")
        val glassDim = floatPreferencesKey("glass_dim")
        val showNotes = booleanPreferencesKey("show_notes")
        val showTashkeel = booleanPreferencesKey("show_tashkeel")
        val keepScreenOn = booleanPreferencesKey("keep_screen_on")
        val haptics = booleanPreferencesKey("haptics")
        val reminder = booleanPreferencesKey("reminder")
        val reminderHour = intPreferencesKey("reminder_hour")
        val reminderMinute = intPreferencesKey("reminder_minute")
        val favorites = stringSetPreferencesKey("favorites")
        val read = stringSetPreferencesKey("read")
        val lastRead = intPreferencesKey("last_read")
        val streak = intPreferencesKey("streak")
        val streakDay = longPreferencesKey("streak_day")
    }

    val settings: Flow<Settings> = store.data.map { p ->
        val d = Settings()
        Settings(
            background = p[K.background] ?: d.background,
            fontScale = p[K.fontScale] ?: d.fontScale,
            glassDim = p[K.glassDim] ?: d.glassDim,
            showNotes = p[K.showNotes] ?: d.showNotes,
            showTashkeel = p[K.showTashkeel] ?: d.showTashkeel,
            keepScreenOn = p[K.keepScreenOn] ?: d.keepScreenOn,
            haptics = p[K.haptics] ?: d.haptics,
            reminder = p[K.reminder] ?: d.reminder,
            reminderHour = p[K.reminderHour] ?: d.reminderHour,
            reminderMinute = p[K.reminderMinute] ?: d.reminderMinute,
        )
    }

    val favorites: Flow<Set<Int>> = store.data.map { p ->
        p[K.favorites].orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
    }
    val read: Flow<Set<Int>> = store.data.map { p ->
        p[K.read].orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
    }
    val lastRead: Flow<Int> = store.data.map { p -> p[K.lastRead] ?: 0 }

    /** عدد الأيام المتتالية التي قرأ فيها المستخدم دعاءً واحدًا على الأقل */
    val streak: Flow<Int> = store.data.map { p ->
        val day = p[K.streakDay] ?: return@map 0
        if (day >= LocalDate.now().toEpochDay() - 1) p[K.streak] ?: 0 else 0
    }

    suspend fun toggleFavorite(id: Int) = store.edit { p ->
        val cur = p[K.favorites].orEmpty()
        val s = id.toString()
        p[K.favorites] = if (s in cur) cur - s else cur + s
    }

    suspend fun markRead(id: Int) = store.edit { p ->
        p[K.read] = p[K.read].orEmpty() + id.toString()
        p[K.lastRead] = id
        val today = LocalDate.now().toEpochDay()
        val last = p[K.streakDay]
        if (last != today) {
            p[K.streak] = if (last == today - 1) (p[K.streak] ?: 0) + 1 else 1
            p[K.streakDay] = today
        }
    }

    suspend fun resetProgress() = store.edit { p ->
        p.remove(K.read)
        p.remove(K.lastRead)
        p.remove(K.streak)
        p.remove(K.streakDay)
    }

    suspend fun setBackground(v: String) = store.edit { it[K.background] = v }
    suspend fun setFontScale(v: Float) = store.edit { it[K.fontScale] = v.coerceIn(0.8f, 1.8f) }
    suspend fun setGlassDim(v: Float) = store.edit { it[K.glassDim] = v.coerceIn(0.05f, 0.7f) }
    suspend fun setShowNotes(v: Boolean) = store.edit { it[K.showNotes] = v }
    suspend fun setShowTashkeel(v: Boolean) = store.edit { it[K.showTashkeel] = v }
    suspend fun setKeepScreenOn(v: Boolean) = store.edit { it[K.keepScreenOn] = v }
    suspend fun setHaptics(v: Boolean) = store.edit { it[K.haptics] = v }
    suspend fun setReminder(on: Boolean) = store.edit { it[K.reminder] = on }
    suspend fun setReminderTime(h: Int, m: Int) = store.edit {
        it[K.reminderHour] = h
        it[K.reminderMinute] = m
    }
}
