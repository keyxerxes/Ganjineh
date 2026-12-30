package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import com.example.ui.theme.ReadingTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ganjoor_prefs")

data class ReaderSettings(
    val readingTheme: ReadingTheme = ReadingTheme.DAY,
    val poemFontSizeSp: Float = 18f,
    val useClassicSerifForPoetry: Boolean = true,
    val sideBySideCouplets: Boolean = true,
    val showCoupletNumbers: Boolean = true,
    val githubRepo: String = BuildConfig.GITHUB_REPO,
    val autoCheckUpdates: Boolean = true,
    val dismissedUpdateVersionCode: Int = 0
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val READING_THEME = stringPreferencesKey("reading_theme")
        val POEM_FONT_SIZE = floatPreferencesKey("poem_font_size")
        val CLASSIC_SERIF = booleanPreferencesKey("classic_serif_poetry")
        val SIDE_BY_SIDE = booleanPreferencesKey("side_by_side_couplets")
        val SHOW_NUMBERS = booleanPreferencesKey("show_couplet_numbers")
        val GITHUB_REPO = stringPreferencesKey("github_repo")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val DISMISSED_UPDATE_CODE = intPreferencesKey("dismissed_update_version_code")
    }

    val settingsFlow: Flow<ReaderSettings> = context.dataStore.data.map { prefs ->
        val themeName = prefs[Keys.READING_THEME] ?: ReadingTheme.DAY.name
        val theme = ReadingTheme.entries.firstOrNull { it.name == themeName } ?: ReadingTheme.DAY
        val savedRepo = prefs[Keys.GITHUB_REPO]?.trim().orEmpty()
        ReaderSettings(
            readingTheme = theme,
            poemFontSizeSp = prefs[Keys.POEM_FONT_SIZE] ?: 18f,
            useClassicSerifForPoetry = prefs[Keys.CLASSIC_SERIF] ?: true,
            sideBySideCouplets = prefs[Keys.SIDE_BY_SIDE] ?: true,
            showCoupletNumbers = prefs[Keys.SHOW_NUMBERS] ?: true,
            githubRepo = savedRepo.ifBlank { BuildConfig.GITHUB_REPO },
            autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
            dismissedUpdateVersionCode = prefs[Keys.DISMISSED_UPDATE_CODE] ?: 0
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

    suspend fun setGithubRepo(repo: String) {
        val normalized = repo.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .trim('/')
        context.dataStore.edit { it[Keys.GITHUB_REPO] = normalized }
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_CHECK_UPDATES] = enabled }
    }

    suspend fun setDismissedUpdateVersionCode(versionCode: Int) {
        context.dataStore.edit { it[Keys.DISMISSED_UPDATE_CODE] = versionCode }
    }
}
