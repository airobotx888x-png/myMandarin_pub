package com.example.mymandarin

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsRepositoryTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun repository(file: File = File(temporaryFolder.root, "settings.preferences_pb")): Pair<SettingsRepository, CoroutineScope> {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val dataStore = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { file }
        )
        return SettingsRepository.createForTest(dataStore) to scope
    }

    @Test
    fun freshInstallUsesSafeDefaultsAndFreeOnlyProvider() = runBlocking {
        val (repository, scope) = repository()
        try {
            val settings = repository.settings.first()
            assertEquals(AppTheme.CHINA_FLAG, settings.theme)
            assertEquals(1.0f, settings.speechRate, 0.001f)
            assertEquals(Provider.MYMEMORY, settings.provider)
            assertEquals(false, settings.nllbNonCommercialAccepted)
            assertEquals("", settings.pixabayApiKey)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun themeAndSpeechRateArePersistedInDataStore() = runBlocking {
        val (repository, scope) = repository()
        try {
            repository.setTheme(AppTheme.BLACK)
            repository.setSpeechRate(1.3f)
            repository.setNllbNonCommercialAccepted(true)
            repository.setPixabayApiKey("  free-api-key  ")

            val settings = repository.settings.first()
            assertEquals(AppTheme.BLACK, settings.theme)
            assertEquals(1.3f, settings.speechRate, 0.001f)
            assertEquals(true, settings.nllbNonCommercialAccepted)
            assertEquals("free-api-key", settings.pixabayApiKey)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun settingsSurviveRepositoryRecreationAndPixabayKeyCanBeRemoved() = runBlocking {
        val (firstRepository, firstScope) = repository()
        firstRepository.setTheme(AppTheme.EMERALD)
        firstRepository.setSpeechRate(1.2f)
        firstRepository.setPixabayApiKey("temporary-key")
        firstRepository.setNllbNonCommercialAccepted(true)
        firstScope.cancel()

        // DataStore intentionally forbids two active instances for one file. Copy the
        // flushed persisted snapshot to a fresh path to model a process restart safely.
        val persistedSnapshot = File(temporaryFolder.root, "settings-restart-snapshot.preferences_pb")
        File(temporaryFolder.root, "settings.preferences_pb").copyTo(persistedSnapshot, overwrite = true)
        val (reopenedRepository, reopenedScope) = repository(persistedSnapshot)
        try {
            val restored = reopenedRepository.settings.first()
            assertEquals(AppTheme.EMERALD, restored.theme)
            assertEquals(1.2f, restored.speechRate, 0.001f)
            assertEquals("temporary-key", restored.pixabayApiKey)
            assertTrue(restored.nllbNonCommercialAccepted)

            reopenedRepository.setPixabayApiKey("")
            assertEquals("", reopenedRepository.settings.first().pixabayApiKey)
        } finally {
            reopenedScope.cancel()
        }
    }

    @Test
    fun speechRateIsClampedToSupportedRangeAndNonFiniteValuesReset() = runBlocking {
        val (repository, scope) = repository()
        try {
            repository.setSpeechRate(9f)
            assertEquals(1.4f, repository.settings.first().speechRate, 0.001f)

            repository.setSpeechRate(Float.NaN)
            assertEquals(1.0f, repository.settings.first().speechRate, 0.001f)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun corruptOrUnknownPersistedValuesFallBackToSafeDefaults() = runBlocking {
        val (repository, scope) = repository()
        try {
            val themeKey = stringPreferencesKey("app_theme")
            val rateKey = androidx.datastore.preferences.core.floatPreferencesKey("speech_rate")
            repository.dataStore.edit {
                it[themeKey] = "UNKNOWN_THEME"
                it[rateKey] = Float.POSITIVE_INFINITY
            }

            val settings = repository.settings.first()
            assertEquals(AppTheme.CHINA_FLAG, settings.theme)
            assertEquals(1.0f, settings.speechRate, 0.001f)
            assertEquals(Provider.MYMEMORY, settings.provider)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun providerIsAlwaysTheStrictFreeAllowlistRegardlessOfLegacyValue() = runBlocking {
        val (repository, scope) = repository()
        try {
            val dataStoreField = androidx.datastore.preferences.core.stringPreferencesKey("provider")
            // An old saved provider must never re-enable a paid-capable integration.
            repository.dataStore.edit { it[dataStoreField] = "DEEPL" }

            assertEquals(Provider.MYMEMORY, repository.settings.first().provider)
            assertTrue(SettingsRepository.allowedTranslationProviders == setOf(Provider.MYMEMORY))
        } finally {
            scope.cancel()
        }
    }
}
