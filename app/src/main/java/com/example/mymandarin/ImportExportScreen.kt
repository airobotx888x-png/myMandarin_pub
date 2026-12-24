package com.example.mymandarin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** Import / Export word list: a switch between importing a file and exporting built-in categories. */
@Composable
fun ImportExportScreen(onBack: () -> Unit) {
    var exporting by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BackBar(onBack = onBack)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MintButton(if (exporting) "Import" else "Import ✓") { exporting = false }
            MintButton(if (exporting) "Export ✓" else "Export") { exporting = true }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (exporting) ExportPanel() else BulkScreen(onBack = onBack, showBack = false)
        }
    }
}

/** Export: tick whole categories (or select all) and save them as one CSV file. */
@Composable
fun ExportPanel() {
    val context = LocalContext.current
    val all = remember { WordList.rows(context) }
    val categories = remember(all) { all.map { it.cat }.filter { it.isNotBlank() }.distinct() }
    val selected = remember { mutableStateListOf<String>() }
    var status by remember { mutableStateOf("") }
    var pendingCsv by remember { mutableStateOf("") }

    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            status = try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(pendingCsv) }
                "Export saved."
            } catch (e: Exception) {
                "Export failed: ${e.message}"
            }
        }
    }

    val chosen = all.filter { it.cat in selected }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Export word lists", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        Text("Tick the categories to export, or select all. Each word is saved with its category, translations and pronunciations.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { selected.clear(); selected.addAll(categories) }) { Text("Select all") }
            OutlinedButton(onClick = { selected.clear() }) { Text("Clear") }
        }
        categories.forEach { name ->
            val count = all.count { it.cat == name }
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Checkbox(
                    checked = name in selected,
                    onCheckedChange = { checked -> if (checked) selected.add(name) else selected.remove(name) }
                )
                Text("$name ($count)")
            }
        }
        Button(
            enabled = chosen.isNotEmpty(),
            onClick = {
                pendingCsv = buildString {
                    append("category;de;en;zh;py;tr;dePron\n")
                    chosen.forEach { r ->
                        append(listOf(r.cat, r.de, r.en, r.zh, r.py, r.tr, r.dePron).joinToString(";"))
                        append("\n")
                    }
                }
                saver.launch("myMANDARIN-wordlist.csv")
            }
        ) { Text("Export ${chosen.size} words") }
        if (status.isNotBlank()) Text(status)
    }
}
