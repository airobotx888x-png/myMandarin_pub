package com.example.mymandarin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

private data class BulkRow(val source: String, val results: Map<Lang, String>)

/** Liest eine Textdatei: eine Zeile pro Wort. Bei CSV oder Tabellen wird die erste Spalte genommen. */
private fun parseWords(text: String): List<String> =
    text.removePrefix("﻿")
        .lineSequence()
        .map { line -> line.split(';', '\t', ',').first().trim() }
        .filter { it.isNotEmpty() }
        .toList()

@Composable
fun BulkScreen(onBack: () -> Unit, showBack: Boolean = true) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sourceLang by remember { mutableStateOf(Lang.DE) }
    var words by remember { mutableStateOf<List<String>>(emptyList()) }
    var fileName by remember { mutableStateOf("") }
    var rows by remember { mutableStateOf<List<BulkRow>>(emptyList()) }
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var listName by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = try {
                context.contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
            } catch (e: Exception) {
                null
            }
            if (text == null) {
                status = "The file could not be read."
            } else {
                words = parseWords(text)
                fileName = uri.lastPathSegment ?: "File"
                rows = emptyList()
                status = "${words.size} entries loaded."
            }
        }
    }

    fun translateAll() {
        if (words.isEmpty()) return
        busy = true
        val targets = TranslationPlan.targetsFor(sourceLang)
        scope.launch {
            try {
                val perTarget = mutableMapOf<Lang, List<String>>()
                for (target in targets) {
                    val translated = mutableListOf<String>()
                    val chunks = words.chunked(50)
                    for ((index, chunk) in chunks.withIndex()) {
                        status = "Translating to ${target.label}: block ${index + 1} of ${chunks.size} …"
                        val part = withContext(Dispatchers.IO) {
                            chunk.map { word -> OfflineTranslationEngine.translate(word, sourceLang, target) }
                        }
                        translated += part
                    }
                    perTarget[target] = translated
                }
                rows = words.mapIndexed { i, word ->
                    BulkRow(word, targets.associateWith { perTarget.getValue(it)[i] })
                }
                status = "Done: ${words.size} entries translated."
            } catch (e: IOException) {
                status = "The free translation service is unavailable or its daily limit was reached. No paid fallback is enabled."
            } catch (e: Exception) {
                status = e.message ?: "Unknown error."
            } finally {
                busy = false
            }
        }
    }

    fun saveAsList() {
        val name = listName.trim()
        val current = Storage.loadFavorites(context)
        if (name.isEmpty() || current.any { it.name == name }) {
            status = "Name is empty or already taken."
            return
        }
        val entries = rows.flatMap { row ->
            row.results.map { (lang, text) -> HistoryEntry(row.source, text, sourceLang, lang) }
        }
        Storage.saveFavorites(context, current + FavoriteList(name, entries))
        status = "List “$name” saved with ${entries.size} entries."
        listName = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showBack) BackBar(onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        Text("Translate file", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Upload a text file with one word per line (.txt or .csv). The file is read in the selected language and automatically translated into the other two languages."
        )

        Text("Source language", style = MaterialTheme.typography.titleSmall)
        LangPicker(selected = sourceLang, modifier = Modifier.fillMaxWidth()) {
            sourceLang = it
            rows = emptyList()
        }

        OutlinedButton(
            onClick = { picker.launch(arrayOf("text/*", "application/vnd.ms-excel")) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Choose file") }

        if (fileName.isNotBlank()) {
            Text("File: $fileName (${words.size} entries)")
        }

        Button(
            onClick = { translateAll() },
            enabled = !busy && words.isNotEmpty()
        ) { Text(if (busy) "Translating …" else "Translate") }

        if (status.isNotBlank()) {
            Text(status, style = MaterialTheme.typography.bodyMedium)
        }

        rows.forEach { row ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "${sourceLang.label}: ${row.source}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    row.results.forEach { (lang, text) ->
                        Text("${lang.label}: $text", style = MaterialTheme.typography.bodyMedium)
                        if (lang.isMandarin) {
                            Text(toPinyin(text), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        if (rows.isNotEmpty()) {
            Text("Save as favorite list", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                colors = appInputColors(),
                value = listName,
                onValueChange = { listName = it },
                label = { Text("List name, e.g. shopping supermarket", fontWeight = FontWeight.Bold) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { saveAsList() }) { Text("Save list") }
            }
        }
        }
    }
}
