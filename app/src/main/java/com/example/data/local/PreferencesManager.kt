package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ReadingTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ganjoor_prefs")

data class ReaderSettings(
    val readingTheme: ReadingTheme = ReadingTheme.DAY,
    val poemFontSizeSp: Float = 18f,
    val useClassicSerifForPoetry: Boolean = true,
    val sideBySideCouplets: Boolean = true,
    val showCoupletNumbers: Boolean = true
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val READING_THEME = stringPreferencesKey("reading_theme")
        val POEM_FONT_SIZE = floatPreferencesKey("poem_font_size")
        val CLASSIC_SERIF = booleanPreferencesKey("classic_serif_poetry")
        val SIDE_BY_SIDE = booleanPreferencesKey("side_by_side_couplets")
        val SHOW_NUMBERS = booleanPreferencesKey("show_couplet_numbers")
    }

    val settingsFlow: Flow<ReaderSettings> = context.dataStore.data.map { prefs ->
        val themeName = prefs[Keys.READING_THEME] ?: ReadingTheme.DAY.name
        val theme = ReadingTheme.entries.firstOrNull { it.name == themeName } ?: ReadingTheme.DAY
        ReaderSettings(
            readingTheme = theme,
            poemFontSizeSp = prefs[Keys.POEM_FONT_SIZE] ?: 18f,
            useClassicSerifForPoetry = prefs[Keys.CLASSIC_SERIF] ?: true,
            sideBySideCouplets = prefs[Keys.SIDE_BY_SIDE] ?: true,
            showCoupletNumbers = prefs[Keys.SHOW_NUMBERS] ?: true
        )
    }

    suspend fun setReadingTheme(theme: ReadingTheme) {
        context.dataStore.edit { it[Keys.READING_THEME] = theme.name }
    }

    suspend fun setPoemFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.POEM_FONT_SIZE] = sizeSp.coerceIn(14f, 28f) }
    }

    suspend fun setClassicSerif(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CLASSIC_SERIF] = enabled }
    }

    suspend fun setSideBySideCouplets(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SIDE_BY_SIDE] = enabled }
    }

    suspend fun setShowCoupletNumbers(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_NUMBERS] = enabled }
    }
}
