package com.example.mymandarin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun OfflineModelsScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val status = remember { mutableStateMapOf<Lang, String>() }
    var busy by remember { mutableStateOf(false) }

    fun refresh() {
        scope.launch {
            busy = true
            try {
                listOf(Lang.EN, Lang.DE, Lang.ZH).forEach { lang ->
                    status[lang] = if (lang == Lang.EN) "Included" else {
                        val installed = withContext(Dispatchers.IO) {
                            OfflineTranslationEngine.isModelDownloaded(lang)
                        }
                        if (installed) "Downloaded · ready offline" else "Not downloaded"
                    }
                }
                status[Lang.ZH_HANT] = "Uses the Mandarin Chinese model · script conversion is offline"
            } catch (e: Exception) {
                status[Lang.DE] = e.message ?: "Could not check model status."
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(Unit) { refresh() }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BackBar(onBack = onBack)
        Text("Offline translation models", style = MaterialTheme.typography.headlineSmall)
        Text("German, English and Mandarin translation models run locally after download. Downloads are user-triggered and Wi-Fi-only. Simplified/Traditional conversion is local.")
        listOf(Lang.EN, Lang.DE, Lang.ZH, Lang.ZH_HANT).forEach { lang ->
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(lang.label, style = MaterialTheme.typography.titleMedium)
                Text(status[lang] ?: "Checking…")
                if (lang == Lang.DE || lang == Lang.ZH) {
                    Row(Modifier.fillMaxWidth()) {
                        Button(
                            enabled = !busy && status[lang] != "Downloaded · ready offline",
                            onClick = {
                                scope.launch {
                                    busy = true
                                    status[lang] = "Downloading over Wi-Fi…"
                                    try {
                                        withContext(Dispatchers.IO) {
                                            OfflineTranslationEngine.downloadModel(lang)
                                        }
                                        status[lang] = "Downloaded · ready offline"
                                    } catch (e: Exception) {
                                        status[lang] = e.cause?.message ?: e.message ?: "Download failed. Connect to Wi-Fi and retry."
                                    } finally {
                                        busy = false
                                    }
                                }
                            }
                        ) { Text(if (status[lang] == "Downloaded · ready offline") "Ready" else "Download") }
                    }
                }
            }
        }
        Button(onClick = { refresh() }, enabled = !busy) { Text("Refresh status") }
    }
}
