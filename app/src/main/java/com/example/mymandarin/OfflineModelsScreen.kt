package com.example.mymandarin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OfflineModelsScreen(
    s: AppState,
    onBack: () -> Unit,
    onChooseSharedModelsFolder: () -> Unit
) {
    CompositionLocalProvider(LocalContentColor provides Color.White) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val qwen = remember(context) { QwenVoiceEngine(context) }
    val chineseProofreader = remember(context) { ChineseProofreader(context) }
    var chineseProofreadReady by remember { mutableStateOf(chineseProofreader.isVerifiedInstalled()) }
    var chineseProofreadProgress by remember { mutableStateOf(0f) }
    var chineseProofreadMessage by remember { mutableStateOf("") }
    val status = remember { mutableStateMapOf<Lang, String>() }
    var busy by remember { mutableStateOf(false) }
    var selectedPack by remember { mutableStateOf("NLLB translation") }
    var dropdownOpen by remember { mutableStateOf(false) }
    var qwenReady by remember { mutableStateOf(qwen.hasGeneralModels()) }
    var nllbMessage by remember { mutableStateOf("") }
    var voiceMessage by remember { mutableStateOf("") }
    var localMessage by remember { mutableStateOf("") }
    var progress by remember { mutableStateOf(0f) }
    var confirmDeleteShared by remember { mutableStateOf(false) }
    var confirmDeleteLocal by remember { mutableStateOf(false) }
    var selectedMetadata by remember { mutableStateOf<String?>(null) }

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
                s.nllbReady = s.nllb.isModelReady()
                qwenReady = withContext(Dispatchers.IO) { qwen.hasGeneralModels() }
            } catch (e: Exception) {
                status[Lang.DE] = e.message ?: "Could not check model status."
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(Unit) { refresh() }
    LaunchedEffect(selectedPack, s.nllbReady, qwenReady) {
        selectedMetadata = withContext(Dispatchers.IO) {
            when (selectedPack) {
                "NLLB translation" -> s.nllb.sharedModelMetadata()
                "Qwen voice" -> qwen.sharedModelMetadata()
                else -> null
            }
        }
    }

    fun metadataSummary(raw: String?): String {
        if (raw.isNullOrBlank()) return "No shared archive metadata (this pack may exist only in this APK's private cache)."
        val values = raw.lineSequence().mapNotNull { line ->
            val split = line.indexOf('=')
            if (split <= 0) null else line.substring(0, split) to line.substring(split + 1)
        }.toMap()
        val timestamp = values["created_at_epoch_ms"]?.toLongOrNull()?.let {
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(it))
        } ?: "unknown"
        val version = values["created_by_app_version"] ?: "unknown"
        val revision = values["revision"] ?: "unknown"
        val license = values["license"] ?: "unknown"
        val hashes = values.filterKeys { it.startsWith("sha256.") }.entries.joinToString { entry -> entry.key.removePrefix("sha256.") + ": " + entry.value.take(12) + "…" }
        return "Shared copy created: $timestamp · app version $version · revision $revision · licence $license" + if (hashes.isBlank()) "" else "\nSHA-256: " + hashes
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BackBar(onBack = onBack)
        Text("Offline models & installations", style = MaterialTheme.typography.headlineSmall, color = YellowText, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Text("Downloaded model packs are kept in Downloads/myMandarin/models as shared master copies when the shared folder is selected. Each APK keeps its own working cache so installed versions do not overwrite each other.", color = Color.White, fontSize = 14.sp)
        Button(colors = ButtonDefaults.buttonColors(containerColor = MintBtn, contentColor = InkBlack, disabledContainerColor = Color(0xFFB8C9BE), disabledContentColor = Color(0xFF46534B)), onClick = onChooseSharedModelsFolder, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(if (s.nllb.isSharedModelsFolderConfigured()) "Change shared Downloads folder" else "Choose shared Downloads folder")
        }

        GreenTag("Installed model packs")
        Row {
            TextButton(colors = ButtonDefaults.textButtonColors(contentColor = YellowText), onClick = { dropdownOpen = true }) { Text("Selected: $selectedPack  ▾") }
            DropdownMenu(expanded = dropdownOpen, onDismissRequest = { dropdownOpen = false }) {
                listOf("NLLB translation", "Qwen voice", "ML Kit German", "ML Kit Mandarin").forEach { pack ->
                    DropdownMenuItem(
                        text = { Text(pack, color = YellowText) },
                        onClick = { selectedPack = pack; dropdownOpen = false }
                    )
                }
            }
        }
        Text(
            when (selectedPack) {
                "NLLB translation" -> if (s.nllbReady) "NLLB-200 distilled 600M INT8 · available (shared or local)" else "NLLB-200 distilled 600M INT8 · not installed"
                "Qwen voice" -> if (qwenReady) "Qwen3-TTS multilingual voice pack · available (shared or local)" else "Qwen3-TTS multilingual voice pack · not installed"
                "ML Kit German" -> status[Lang.DE] ?: "Checking…"
                else -> status[Lang.ZH] ?: "Checking…"
            }
        )
        Text(metadataSummary(selectedMetadata), style = MaterialTheme.typography.bodySmall, color = Color.White)

        GreenTag("NLLB offline translation")
        Text(if (s.nllbReady) "Available · German / English / Mandarin" else "Not installed · requires about 658 MB for the model", color = Color.White, fontSize = 14.sp)
        if (!s.nllb.isSharedModelsFolderConfigured()) {
            Text("Choose the shared Downloads folder above before downloading NLLB.")
        }
        Button(
            colors = ButtonDefaults.buttonColors(containerColor = MintBtn, contentColor = InkBlack, disabledContainerColor = Color(0xFFB8C9BE), disabledContentColor = Color(0xFF46534B)),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            enabled = !busy && !s.nllbReady && s.nllb.isSharedModelsFolderConfigured(),
            onClick = {
                scope.launch {
                    busy = true
                    progress = 0f
                    nllbMessage = "Preparing NLLB model…"
                    val failure = runCatching {
                        s.nllb.installModel { p -> progress = p.fraction }
                    }.exceptionOrNull()
                    s.nllbReady = s.nllb.isModelReady()
                    nllbMessage = failure?.message ?: "NLLB model installed and verified."
                    busy = false
                }
            }
        ) { Text(if (s.nllbReady) "NLLB ready" else "Download / restore NLLB") }
        if (busy && progress > 0f) Text("NLLB download: ${(progress * 100).toInt()}%")
        if (nllbMessage.isNotBlank()) Text(nllbMessage)

        GreenTag("Qwen offline voice")
        Text(if (qwenReady) "Available · German / English / Mandarin voice" else "Not installed · approximately 860 MB of model files", color = Color.White, fontSize = 14.sp)
        if (!s.nllb.isSharedModelsFolderConfigured()) {
            Text("Choose the shared Downloads folder above before downloading Qwen. Interrupted downloads can be resumed when you retry.")
        } else {
            Text("If a Qwen download is interrupted, retrying continues from the saved partial file.")
        }
        Button(
            colors = ButtonDefaults.buttonColors(containerColor = MintBtn, contentColor = InkBlack, disabledContainerColor = Color(0xFFB8C9BE), disabledContentColor = Color(0xFF46534B)),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            enabled = !busy && !qwenReady && s.nllb.isSharedModelsFolderConfigured(),
            onClick = {
                scope.launch {
                    busy = true
                    voiceMessage = "Preparing Qwen voice pack…"
                    val failure = withContext(Dispatchers.IO) {
                        qwen.installGeneralModels { copied, total ->
                            progress = if (total > 0L) copied.toFloat() / total else 0f
                        }
                    }
                    qwenReady = qwen.hasGeneralModels()
                    voiceMessage = failure ?: "Qwen voice pack installed and verified."
                    busy = false
                }
            }
        ) { Text(if (qwenReady) "Qwen voice ready" else "Download / restore Qwen voice") }
        if (voiceMessage.isNotBlank()) Text(voiceMessage)

        GreenTag("ML Kit translation models")
        Text("Google ML Kit manages these language files internally. They cannot be moved into the shared Downloads folder by this app. They remain managed by Android/ML Kit for each installation.", color = Color.White, fontSize = 14.sp)
        listOf(Lang.EN, Lang.DE, Lang.ZH, Lang.ZH_HANT).forEach { lang ->
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(lang.label, style = MaterialTheme.typography.titleMedium)
                Text(status[lang] ?: "Checking…")
                if (lang == Lang.DE || lang == Lang.ZH) {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = MintBtn, contentColor = InkBlack, disabledContainerColor = Color(0xFFB8C9BE), disabledContentColor = Color(0xFF46534B)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        enabled = !busy && status[lang] != "Downloaded · ready offline",
                        onClick = {
                            scope.launch {
                                busy = true
                                status[lang] = "Downloading over Wi-Fi…"
                                try {
                                    withContext(Dispatchers.IO) { OfflineTranslationEngine.downloadModel(lang) }
                                    status[lang] = "Downloaded · ready offline"
                                } catch (e: Exception) {
                                    status[lang] = e.cause?.message ?: e.message ?: "Download failed. Connect to Wi-Fi and retry."
                                } finally { busy = false }
                            }
                        }
                    ) { Text(if (status[lang] == "Downloaded · ready offline") "Ready" else "Download") }
                }
            }
        }
        GreenTag("Offline Mandarin proofreading · 简体 / 繁體")
        Text(
            if (chineseProofreadReady) "MacBERT CSC · installed and verified · runs locally without internet"
            else "Optional MacBERT Chinese spelling-correction model · about 475 MB download. Apache-2.0. Text stays on this device.",
            color = Color.White,
            fontSize = 14.sp
        )
        Button(
            colors = ButtonDefaults.buttonColors(containerColor = MintBtn, contentColor = InkBlack, disabledContainerColor = Color(0xFFB8C9BE), disabledContentColor = Color(0xFF46534B)),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            enabled = !busy && !chineseProofreadReady,
            onClick = {
                scope.launch {
                    busy = true
                    chineseProofreadProgress = 0f
                    chineseProofreadMessage = "Downloading the Chinese proofreading model over unmetered Wi-Fi…"
                    val failure = runCatching {
                        chineseProofreader.install { p -> chineseProofreadProgress = p }
                    }.exceptionOrNull()
                    chineseProofreadReady = chineseProofreader.isVerifiedInstalled()
                    chineseProofreadMessage = failure?.message ?: "Chinese proofreading model installed and verified."
                    busy = false
                }
            }
        ) { Text(if (chineseProofreadReady) "Mandarin proofreading ready" else "Download Mandarin proofreading model") }
        if (busy && chineseProofreadProgress > 0f) {
            Text("Mandarin proofreading download: ${(chineseProofreadProgress * 100).toInt()}%")
        }
        if (chineseProofreadMessage.isNotBlank()) Text(chineseProofreadMessage, color = Color.White)

        GreenTag("This APK's local working copy")
        Text("Remove only the private working copy for the selected NLLB or Qwen pack. The shared master in Downloads is kept, so this APK can restore it later.")
        if (selectedPack == "NLLB translation" || selectedPack == "Qwen voice") {
            DangerButton("Delete this APK's local copy…", Modifier.fillMaxWidth()) { confirmDeleteLocal = true }
            if (localMessage.isNotBlank()) Text(localMessage)
        }

        GreenTag("Shared model cleanup")
        Text("Deleting shared masters affects every installed APK version that reuses them. Local APK working copies are not deleted by this action.")
        DangerButton("Delete shared NLLB + Qwen masters…", Modifier.fillMaxWidth()) { confirmDeleteShared = true }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MintBtn, contentColor = InkBlack, disabledContainerColor = Color(0xFFB8C9BE), disabledContentColor = Color(0xFF46534B)),
                onClick = { refresh() },
                enabled = !busy,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) { Text("Refresh status") }
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MintBtn, contentColor = InkBlack),
                onClick = onBack,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) { Text("Done") }
        }
    }
    if (confirmDeleteLocal) {
        AlertDialog(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            onDismissRequest = { confirmDeleteLocal = false },
            title = { Text("Delete local $selectedPack copy?") },
            text = { Text("Only this installed APK's private working files will be removed. The shared master in Downloads/myMandarin/models and every other installed APK's files remain untouched. You can restore this copy later.") },
            confirmButton = {
                DangerButton("Apply / Delete") {
                    scope.launch {
                        busy = true
                        try {
                            if (selectedPack == "NLLB translation") {
                                s.nllb.deleteModel()
                                s.nllbReady = s.nllb.isModelReady()
                            } else {
                                val deleted = withContext(Dispatchers.IO) { qwen.deleteLocalModels() }
                                if (!deleted) throw IllegalStateException("Could not remove the local Qwen working files.")
                                qwenReady = qwen.hasGeneralModels()
                            }
                            localMessage = "Local $selectedPack copy removed. Shared master preserved."
                        } catch (e: Exception) {
                            localMessage = e.message ?: "Could not delete the local model copy."
                        } finally {
                            busy = false
                            confirmDeleteLocal = false
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteLocal = false }) { Text("Abort · Keep data") }
            }
        )
    }
    if (confirmDeleteShared) {
        AlertDialog(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            onDismissRequest = { confirmDeleteShared = false },
            title = { Text("Delete shared offline models?") },
            text = { Text("This removes the shared NLLB and Qwen master files from Downloads/myMandarin/models. Every APK version will lose access to those shared copies. Local copies already installed inside each APK remain untouched. ML Kit models are not affected.") },
            confirmButton = {
                DangerButton("Apply / Delete shared masters") {
                    s.nllb.deleteSharedModel()
                    qwen.deleteSharedModels()
                    s.nllbReady = s.nllb.isModelReady()
                    qwenReady = qwen.hasGeneralModels()
                    confirmDeleteShared = false
                    nllbMessage = "Shared NLLB and Qwen master files deleted. Local APK copies were kept."
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteShared = false }) { Text("Abort · Keep data") }
            }
        )
    }
    }
}
