package com.example.mymandarin

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private const val SETTINGS_FILE = "mymandarin_settings"
private const val LEGACY_PREFS = "mymandarin"
private const val LEGACY_THEME = "app_theme"
private const val LEGACY_SPEECH_RATE = "speech_rate"
private const val LEGACY_NLLB_LICENSE = "nllb_noncommercial_accepted"
private const val LEGACY_PIXABAY_KEY = "pixabay_key"

private val THEME_KEY = stringPreferencesKey(LEGACY_THEME)
private val SPEECH_RATE_KEY = floatPreferencesKey(LEGACY_SPEECH_RATE)
private val NLLB_LICENSE_KEY = booleanPreferencesKey(LEGACY_NLLB_LICENSE)
private val PIXABAY_KEY = stringPreferencesKey(LEGACY_PIXABAY_KEY)
private val DEEPL_KEY = stringPreferencesKey("deepl_api_key")
private val OPENROUTER_KEY = stringPreferencesKey("openrouter_api_key")
private val GOOGLE_KEY = stringPreferencesKey("google_api_key")

private val Context.myMandarinSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = SETTINGS_FILE,
    produceMigrations = { context ->
        // Migrate only actual app preferences. Never migrate legacy API/provider keys.
        listOf(
            SharedPreferencesMigration(
                context = context,
                sharedPreferencesName = LEGACY_PREFS,
                keysToMigrate = setOf(LEGACY_THEME, LEGACY_SPEECH_RATE, LEGACY_NLLB_LICENSE, LEGACY_PIXABAY_KEY)
            )
        )
    }
)

/** Persisted user preferences. The provider is intentionally fixed to the €0 allowlist. */
data class AppSettings(
    val theme: AppTheme = AppTheme.CHINA_FLAG,
    val speechRate: Float = 1.0f,
    val provider: Provider = Provider.MYMEMORY,
    val nllbNonCommercialAccepted: Boolean = false,
    val pixabayApiKey: String = "",
    val deeplApiKey: String = "",
    val openRouterApiKey: String = "",
    val googleApiKey: String = ""
)

/**
 * Single source of truth for user settings.
 *
 * DataStore replaces synchronous SharedPreferences access for settings only. History,
 * favourites and photo selections remain in their existing storage until their own tasks.
 */
class SettingsRepository private constructor(
    internal val dataStore: DataStore<Preferences>
) {
    val settings: Flow<AppSettings> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map(::decodeSettings)

    suspend fun setTheme(theme: AppTheme) {
        dataStore.edit { it[THEME_KEY] = theme.name }
    }

    suspend fun setSpeechRate(rate: Float) {
        dataStore.edit { it[SPEECH_RATE_KEY] = sanitizeSpeechRate(rate) }
    }

    suspend fun setNllbNonCommercialAccepted(accepted: Boolean) {
        dataStore.edit { it[NLLB_LICENSE_KEY] = accepted }
    }

    suspend fun setDeeplApiKey(key: String) {
        dataStore.edit { it[DEEPL_KEY] = key.trim() }
    }

    suspend fun setOpenRouterApiKey(key: String) {
        dataStore.edit { it[OPENROUTER_KEY] = key.trim() }
    }

    suspend fun setGoogleApiKey(key: String) {
        dataStore.edit { it[GOOGLE_KEY] = key.trim() }
    }

    suspend fun setPixabayApiKey(key: String) {
        dataStore.edit { it[PIXABAY_KEY] = key.trim() }
    }

    companion object {
        val allowedTranslationProviders: Set<Provider> = setOf(Provider.MYMEMORY, Provider.DEEPL, Provider.OPENROUTER, Provider.GOOGLE)

        fun create(context: Context): SettingsRepository =
            SettingsRepository(context.myMandarinSettingsDataStore)

        internal fun createForTest(dataStore: DataStore<Preferences>) =
            SettingsRepository(dataStore)
    }
}

internal fun sanitizeSpeechRate(rate: Float): Float =
    if (rate.isFinite()) rate.coerceIn(0.6f, 1.4f) else 1.0f

private fun decodeSettings(preferences: Preferences): AppSettings {
    val themeName = preferences[THEME_KEY]
    val theme = AppTheme.values().firstOrNull { it.name == themeName } ?: AppTheme.CHINA_FLAG
    val speechRate = sanitizeSpeechRate(preferences[SPEECH_RATE_KEY] ?: 1.0f)
    return AppSettings(
        theme = theme,
        speechRate = speechRate,
        // Never restore a legacy or unknown paid-capable provider from preferences.
        provider = Provider.MYMEMORY,
        nllbNonCommercialAccepted = preferences[NLLB_LICENSE_KEY] ?: false,
        pixabayApiKey = preferences[PIXABAY_KEY].orEmpty(),
        deeplApiKey = preferences[DEEPL_KEY].orEmpty(),
        openRouterApiKey = preferences[OPENROUTER_KEY].orEmpty(),
        googleApiKey = preferences[GOOGLE_KEY].orEmpty()
    )
}
