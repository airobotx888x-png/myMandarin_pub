package com.example.mymandarin

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.collect
import java.io.IOException

private fun openUrl(context: Context, url: String) {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}

@Composable
fun ImageScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val settingsRepository = remember(context) { SettingsRepository.create(context) }
    var savedKey by remember { mutableStateOf("") }
    var keyInput by remember { mutableStateOf("") }
    var editingKey by remember { mutableStateOf(false) }
    val isEditingKey = rememberUpdatedState(editingKey)

    LaunchedEffect(settingsRepository) {
        settingsRepository.settings.collect { settings ->
            savedKey = settings.pixabayApiKey
            if (!isEditingKey.value) keyInput = settings.pixabayApiKey
        }
    }
    var query by remember { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<ImageHit>>(emptyList()) }
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    fun search() {
        val term = query.trim()
        if (term.isEmpty()) return
        val key = savedKey
        busy = true
        status = "Searching …"
        scope.launch {
            try {
                val results = withContext(Dispatchers.IO) {
                    val wiki = ImageSearch.wikimedia(term)
                    val pix = if (key.isNotBlank()) {
                        runCatching { ImageSearch.pixabay(term, key) }.getOrDefault(emptyList())
                    } else {
                        emptyList()
                    }
                    wiki + pix
                }
                hits = results
                status = when {
                    results.isEmpty() -> "No images found."
                    key.isBlank() -> "${results.size} images from Wikimedia. The Pixabay key is missing."
                    else -> "${results.size} images found."
                }
            } catch (e: IOException) {
                hits = emptyList()
                status = "No connection to image search."
            } catch (e: Exception) {
                hits = emptyList()
                status = e.message ?: "Image search failed."
            } finally {
                busy = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BackBar(onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        Text("Search images", style = MaterialTheme.typography.headlineSmall)
        Text("English search terms usually give better images, e.g. “mango” or “cucumber”.")

        if (savedKey.isNotBlank() && !editingKey) {
            Text("Pixabay API key saved.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { editingKey = true; keyInput = savedKey }) { Text("Change key") }
                TextButton(onClick = {
                    savedKey = ""
                    keyInput = ""
                    scope.launch { settingsRepository.setPixabayApiKey("") }
                }) { Text("Remove key") }
            }
        }
        if (savedKey.isBlank() || editingKey) {
            OutlinedTextField(
                colors = appInputColors(),
                value = keyInput,
                onValueChange = { keyInput = it },
                label = { Text("Pixabay API key (optional)", fontWeight = FontWeight.Bold) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                supportingText = {
                    Text("Free at pixabay.com/api/docs. Without a key there are only Wikimedia images.")
                }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    savedKey = keyInput.trim()
                    editingKey = false
                    scope.launch { settingsRepository.setPixabayApiKey(savedKey) }
                }) { Text("Save key") }
                if (editingKey) {
                    TextButton(onClick = { editingKey = false; keyInput = savedKey }) { Text("Cancel") }
                }
            }
        }

        OutlinedTextField(

            colors = appInputColors(),
            value = query,
            onValueChange = { query = it },
            label = { Text("Search term (English)", fontWeight = FontWeight.Bold) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { search() },
            enabled = !busy && query.isNotBlank()
        ) { Text(if (busy) "…" else "Search") }

        if (status.isNotBlank()) {
            Text(status, style = MaterialTheme.typography.bodyMedium)
        }

        hits.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { hit ->
                    Card(
                        modifier = Modifier.weight(1f),
                        onClick = { openUrl(context, hit.pageUrl) }
                    ) {
                        Column {
                            AsyncImage(
                                model = hit.thumbUrl,
                                contentDescription = query,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            )
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(hit.source, style = MaterialTheme.typography.labelSmall)
                                Text(hit.credit, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
        }
    }
}
