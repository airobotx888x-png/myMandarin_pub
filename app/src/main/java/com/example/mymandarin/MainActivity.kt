package com.example.mymandarin

import coil.compose.AsyncImage
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymandarin.nllb.NllbTranslationService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MyMandarinApp() }
    }
}

/** Untere Leiste. */
enum class MainTab(val label: String) {
    TRANSLATE("Translate"),
    CATEGORY("Category"),
    FAVS("Favorites"),
    HISTORY("History"),
    MENU("Menu")
}

/** Vollbild-Seiten, die eine Leiste ersetzen. */
enum class Sub { PRON, IMPORT, MODELS, CAMERA }

/** Aussprache-Beispiele: Pinyin, Schriftzeichen, Erklärung. */
private val PRON_EXAMPLES = listOf(
    Triple("bā", "八", "b + a · eight"),
    Triple("mā", "妈", "m + a · mother"),
    Triple("zhōng", "中", "zh + ong · middle"),
    Triple("sì", "四", "s + i · four"),
    Triple("shuǐ", "水", "sh + uei · water"),
    Triple("xuě", "雪", "x + ue · snow"),
    Triple("chī", "吃", "ch + i · eat"),
    Triple("jiǔ", "九", "j + iou · nine"),
    Triple("wǒ", "我", "w + o · I"),
    Triple("nǐ", "你", "n + i · you"),
    Triple("lǎo", "老", "l + ao · old"),
    Triple("hěn", "很", "h + en · very")
)

/** Zustand der ganzen App an einer Stelle. */
class AppState(val context: Context) {
    val nllb = NllbTranslationService(context)
    val chineseProofreader = ChineseProofreader(context)
    var nllbReady by mutableStateOf(nllb.isModelReady())
    var nllbLicenseAccepted by mutableStateOf(false)
    var nllbBusy by mutableStateOf(false)
    var nllbProgress by mutableStateOf(0f)
    var nllbMessage by mutableStateOf("")

    fun persistNllbLicenseAccepted(scope: CoroutineScope, accepted: Boolean) {
        nllbLicenseAccepted = accepted
        scope.launch { settingsRepository.setNllbNonCommercialAccepted(accepted) }
    }

    var tab by mutableStateOf(MainTab.TRANSLATE)
    var sub by mutableStateOf<Sub?>(null)
    var ask by mutableStateOf<Ask?>(null)
    var showMap by mutableStateOf(false)
    var showFavPicker by mutableStateOf(false)

    val settingsRepository = SettingsRepository.create(context)
    var theme by mutableStateOf(AppTheme.CHINA_FLAG)
    var provider by mutableStateOf(Provider.MYMEMORY)
    var deeplKey by mutableStateOf("")
    var openRouterKey by mutableStateOf("")
    var googleKey by mutableStateOf("")

    var favs by mutableStateOf(Storage.loadFavorites(context))
    var history by mutableStateOf(Storage.loadHistory(context))

    var from by mutableStateOf(Lang.DE)
    var input by mutableStateOf("")
    var counterpartyInput by mutableStateOf("")
    var counterpartyFrom by mutableStateOf(Lang.ZH)
    var counterpartyResult by mutableStateOf<HistoryEntry?>(null)
    var counterpartyError by mutableStateOf("")
    var counterpartyBusy by mutableStateOf(false)
    var correctionPrompt by mutableStateOf<CorrectionPrompt?>(null)
    var result by mutableStateOf<HistoryEntry?>(null)
    var splitMode by mutableStateOf(false)
    var error by mutableStateOf("")
    var busy by mutableStateOf(false)
    var speechRate by mutableStateOf(1.0f)

    fun updateSpeechRate(scope: CoroutineScope, rate: Float) {
        speechRate = sanitizeSpeechRate(rate)
        scope.launch { settingsRepository.setSpeechRate(speechRate) }
    }
    var lastSpokenText by mutableStateOf("")
    var lastSpokenLanguage by mutableStateOf(Lang.EN)
    var qwenVoiceBusy by mutableStateOf(false)
    var qwenVoiceProgress by mutableStateOf(0f)
    var qwenVoiceMessage by mutableStateOf("")

    var catQuery by mutableStateOf("")
    var catFilter by mutableStateOf("all")
    var pins by mutableStateOf(setOf<String>())
    var openCat by mutableStateOf<String?>(null)
    var histSelecting by mutableStateOf(false)
    var histSel by mutableStateOf(setOf<String>())
    var photos by mutableStateOf(Storage.loadPhotos(context))

    fun setPhoto(de: String, url: String) {
        photos = if (url.isEmpty()) photos - de else photos + (de to url)
        Storage.savePhotos(context, photos)
    }
    var selFav by mutableStateOf("")

    fun updateFavs(lists: List<FavoriteList>) {
        favs = lists
        Storage.saveFavorites(context, lists)
    }

    private fun backAction(): BackAction = resolveBackAction(
        favoritePickerVisible = showFavPicker,
        mapVisible = showMap,
        dialogVisible = ask != null,
        subScreenVisible = sub != null,
        mainTabIsTranslate = tab == MainTab.TRANSLATE
    )

    val canNavigateBack: Boolean
        get() = backAction() != BackAction.NONE

    fun navigateBack() {
        when (backAction()) {
            BackAction.DISMISS_FAVORITE_PICKER -> showFavPicker = false
            BackAction.CLOSE_MAP -> showMap = false
            BackAction.DISMISS_DIALOG -> ask = null
            BackAction.CLOSE_SUBSCREEN -> sub = null
            BackAction.RETURN_TO_TRANSLATE -> tab = MainTab.TRANSLATE
            BackAction.NONE -> Unit
        }
    }

    /** Selecting a destination also clears transient layers from the previous destination. */
    fun selectTab(destination: MainTab) {
        val next = selectMainTab(
            MainNavigationSnapshot(
                tab = tab,
                subScreenVisible = sub != null,
                dialogVisible = ask != null,
                mapVisible = showMap,
                favoritePickerVisible = showFavPicker
            ),
            destination
        )
        tab = next.tab
        if (!next.subScreenVisible) sub = null
        if (!next.dialogVisible) ask = null
        showMap = next.mapVisible
        showFavPicker = next.favoritePickerVisible
    }
}

@Composable
fun MyMandarinApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tts = remember { TextToSpeech(context) { } }
    DisposableEffect(tts) {
        onDispose { tts.shutdown() }
    }
    val s = remember { AppState(context) }
    DisposableEffect(s) { onDispose { s.chineseProofreader.close() } }

    LaunchedEffect(s) {
        s.settingsRepository.settings.collect { settings ->
            s.theme = settings.theme
            s.speechRate = settings.speechRate
            s.deeplKey = settings.deeplApiKey
            s.openRouterKey = settings.openRouterApiKey
            s.googleKey = settings.googleApiKey
            s.provider = settings.provider
            s.nllbLicenseAccepted = settings.nllbNonCommercialAccepted
        }
    }

    // Handle Android system Back through the currently visible UI layers first.
    BackHandler(enabled = s.canNavigateBack) {
        s.navigateBack()
    }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) s.input = spoken
    }
    val sharedModelsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                s.nllb.setSharedModelsTreeUri(uri)
                scope.launch {
                    val nllbPublished = runCatching { s.nllb.publishLocalModelToShared() }.getOrDefault(false)
                    val qwen = QwenVoiceEngine(context)
                    val qwenPublished = runCatching { qwen.publishLocalModelsToShared() }.getOrDefault(false)
                    qwen.close()
                    s.nllbReady = s.nllb.isModelReady()
                    s.nllbMessage = when {
                        nllbPublished && qwenPublished -> "Existing NLLB and Qwen models copied to shared Downloads storage."
                        nllbPublished -> "Existing NLLB model copied to shared Downloads storage."
                        qwenPublished -> "Existing Qwen voice model copied to shared Downloads storage."
                        else -> "Shared model folder selected."
                    }
                }
            }.onFailure { toast(context, it.message ?: "Could not access the selected folder.") }
        }
    }
    val chooseSharedModelsFolder: () -> Unit = {
        sharedModelsLauncher.launch(null)
    }

    val onSpeak: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, s.from.speechTag)
            .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            .putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now … (offline recognition preferred)")
        try {
            speechLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            toast(context, "Speech input is not available on this device.")
        }
    }

    MaterialTheme(colorScheme = s.theme.colors()) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Column(
                Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        s.sub == Sub.PRON -> PronScreen(s, tts)
                        s.sub == Sub.IMPORT -> ImportExportScreen(onBack = { s.sub = null })
                        s.sub == Sub.MODELS -> OfflineModelsScreen(s, onBack = { s.sub = null }, onChooseSharedModelsFolder = chooseSharedModelsFolder)
                        s.sub == Sub.CAMERA -> CameraTranslateScreen(
                            s = s,
                            onBack = { s.sub = null },
                            onTranslate = { text, source ->
                                s.input = text
                                s.from = source
                                s.error = ""
                                requestTranslation(s, scope)
                            }
                        )
                        else -> when (s.tab) {
                            MainTab.TRANSLATE -> TranslateScreen(s, scope, tts, onSpeak, chooseSharedModelsFolder)
                            MainTab.CATEGORY -> CategoryScreen(s)
                            MainTab.FAVS -> FavoritesScreen(s)
                            MainTab.HISTORY -> HistoryScreen(s)
                            MainTab.MENU -> MenuScreen(s)
                        }
                    }
                }
                if (s.sub == null) {
                    TabBar(s.tab) { s.selectTab(it) }
                }
            }

            s.ask?.let { AskOverlay(it) { s.ask = null } }
            s.correctionPrompt?.let { prompt -> CorrectionOverlay(prompt, onChoose = { chosen -> if (prompt.counterparty) { s.counterpartyInput = chosen; s.correctionPrompt = null; translateCounterpartyNow(s, scope) } else { s.input = chosen; s.correctionPrompt = null; translateNow(s, scope) } }, onKeepOriginal = { s.correctionPrompt = null; if (prompt.counterparty) translateCounterpartyNow(s, scope) else translateNow(s, scope) }, onAbort = { s.correctionPrompt = null }) }
            if (s.showMap) MapOverlay { s.showMap = false }
            if (s.showFavPicker) s.result?.let { FavPickerOverlay(s, it) }
        }
    }
}

/* ---------- Untere Leiste ---------- */

@Composable
fun TabBar(current: MainTab, onSelect: (MainTab) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        MainTab.values().forEach { t ->
            val isSelected = t == current
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) DarkGreen else MintBtn)
                    .clickable(role = Role.Tab) { onSelect(t) }
                    .semantics { selected = isSelected }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    t.label,
                    color = if (isSelected) YellowText else InkBlack,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }
    }
}

/** Moving bar shown while a translation request is running; label is yellow on black for readability. */
@Composable
private fun WorkingIndicator(label: String = "Working…") {
    val transition = rememberInfiniteTransition(label = "working-indicator")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "working-position"
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            label,
            color = Color(0xFFFFDE00),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.background(Color.Black, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
        )
        BoxWithConstraints(
            Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFDCEEFF))
        ) {
            val blockWidth = 34.dp
            Box(
                Modifier.offset(x = (maxWidth - blockWidth) * progress)
                    .width(blockWidth).height(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1687E8))
            )
        }
    }
}

/* ---------- Übersetzen ---------- */

/**
 * Online chain, in this order: Google Cloud, DeepL, OpenRouter (each only if a key is saved), then MyMemory.
 * Returns null on any failure so the caller falls back to the offline models.
 */
private fun onlineTranslate(
    context: Context,
    text: String,
    src: Lang,
    target: Lang,
    googleKey: String,
    deeplKey: String,
    openRouterKey: String
): String? {
    if (googleKey.isNotBlank()) {
        runCatching { MyMandarinTranslators.translate(context, text, src, target, Provider.GOOGLE, googleKey) }
            .getOrNull()?.takeIf { it.isNotBlank() }?.let { return it }
    }
    if (deeplKey.isNotBlank()) {
        runCatching { MyMandarinTranslators.translate(context, text, src, target, Provider.DEEPL, deeplKey) }
            .getOrNull()?.takeIf { it.isNotBlank() }?.let { return it }
    }
    if (openRouterKey.isNotBlank()) {
        runCatching { MyMandarinTranslators.translate(context, text, src, target, Provider.OPENROUTER, openRouterKey) }
            .getOrNull()?.takeIf { it.isNotBlank() }?.let { return it }
    }
    return runCatching { MyMandarinTranslators.translate(context, text, src, target, Provider.MYMEMORY) }
        .getOrNull()?.takeIf { it.isNotBlank() }
}

/** Übersetzt den Text in die zwei anderen Sprachen und speichert ihn im Verlauf. */
private val PINYIN_FULL = Regex(
    "(?:(?:b|p|m|f|d|t|n|l|g|k|h|j|q|x|zh|ch|sh|r|z|c|s|y|w)?" +
        "(?:a|o|e|i|u|v|ai|ei|ao|ou|an|en|ang|eng|ong|er|ia|ie|iao|iu|ian|in|iang|ing|iong|ua|uo|uai|ui|uan|un|uang|ueng|ue|ve|van|vn))+"
)

/** A word the app already knows in some language, so it is not treated as pinyin. */
private fun isKnownWord(context: Context, token: String): Boolean =
    LanguageDetector.detect(token).language != null ||
        WordList.find(context, token, Lang.EN) != null ||
        WordList.find(context, token, Lang.DE) != null

/**
 * Returns a message when the typed text clearly belongs to another language than the selected
 * source (EN/DE only): Chinese characters, pinyin with tone marks, pinyin syllables, or the other
 * of EN/DE. Returns null when the text looks fine.
 */
fun sourceMismatch(context: Context, text: String, src: Lang): String? {
    if (src != Lang.DE && src != Lang.EN) return null
    val other = if (src == Lang.DE) Lang.EN else Lang.DE
    val trimmed = text.trim()
    val lower = trimmed.lowercase()

    // A confident match for the explicitly selected source always wins over the
    // heuristic pinyin check. Without this guard, ordinary German words such as
    // "wie" can match an untoned pinyin syllable and block valid German input.
    val selectedSourceDetection = LanguageDetector.detect(trimmed)
    if (selectedSourceDetection.language == src && selectedSourceDetection.confidence >= 0.75f) {
        return null
    }

    val mandarin = trimmed.any { Character.UnicodeScript.of(it.code) == Character.UnicodeScript.HAN } ||
        java.text.Normalizer.normalize(trimmed, java.text.Normalizer.Form.NFD).any { it in "\u0300\u0301\u0304\u030C" }
    val tokens = Regex("[\\p{L}]+").findAll(lower).map { it.value }.toList()
    // One Latin token is never enough to identify pinyin: common German/English
    // words (for example "wie") can also be valid untoned pinyin syllables.
    // Require at least two unrecognised pinyin syllables before warning.
    val pinyinMatches = tokens.count { t ->
        t.length >= 2 && PINYIN_FULL.matches(t) && !isKnownWord(context, t)
    }
    val pinyinWord = pinyinMatches >= 2
    if (mandarin || pinyinWord) {
        return "\"$trimmed\" looks like Mandarin (pinyin or Chinese), not ${langName(src)}. Choose Mandarin as source to translate it. No translation shown."
    }
    val curatedOther = WordList.find(context, trimmed, other)
    val isOther = (curatedOther != null && (if (src == Lang.DE) curatedOther.de else curatedOther.en).lowercase() != lower) ||
        LanguageDetector.detect(trimmed).let { it.language == other && it.confidence >= 0.7f }
    return if (isOther) "\"$trimmed\" looks like ${langName(other)}, not ${langName(src)}. Choose ${langName(other)} as source or use Auto-detect. No translation shown." else null
}

fun requestTranslation(s: AppState, scope: CoroutineScope, counterparty: Boolean = false) {
    val text = (if (counterparty) s.counterpartyInput else s.input).trim()
    val source = if (counterparty) s.counterpartyFrom else s.from
    if (text.isEmpty()) return

    // LanguageTool initializes rule data on first use; keep that work off the UI thread.
    scope.launch {
        val proposals = withContext(Dispatchers.IO) {
            correctionProposals(text, source, s.chineseProofreader)
        }
        val currentText = (if (counterparty) s.counterpartyInput else s.input).trim()
        val currentSource = if (counterparty) s.counterpartyFrom else s.from
        if (currentText != text || currentSource != source) return@launch

        if (proposals.isNotEmpty()) {
            s.correctionPrompt = CorrectionPrompt(text, proposals.take(3), counterparty)
        } else if (counterparty) {
            translateCounterpartyNow(s, scope)
        } else {
            translateNow(s, scope)
        }
    }
}

fun translateNow(s: AppState, scope: CoroutineScope) {
    val text = s.input.trim()
    if (text.isEmpty()) return
    val context = s.context
    val src = s.from
    val mismatch = sourceMismatch(context, text, src)
    if (mismatch != null) {
        s.result = null
        s.showFavPicker = false
        s.error = mismatch
        return
    }
    val nllbAvailable = s.nllbReady && s.nllbLicenseAccepted
        val row = WordList.find(context, text, src)
    s.showFavPicker = false
    s.busy = true
    s.error = ""
    scope.launch {
        try {
            val out = withContext(Dispatchers.IO) {
                val targets = TranslationPlan.targetsFor(src)
                val translations = mutableMapOf<Lang, String>()
                for (target in targets) {
                    val curated = row?.textIn(target)?.takeIf { it.isNotBlank() }
                    if (curated != null) {
                        translations[target] = curated
                        continue
                    }
                    // Offline model ready and licence accepted: use it first. Otherwise online chain, then offline.
                    val translated = if (nllbAvailable) {
                            s.nllb.translate(text, src, target)
                        } else {
                            onlineTranslate(s.context, text, src, target, s.googleKey, s.deeplKey, s.openRouterKey)
                                ?: OfflineTranslationEngine.translate(text, src, target)
                        }
                    // A service that just hands the input back means it found no translation: show nothing.
                    if (translated.trim().equals(text, ignoreCase = true)) return@withContext null
                    translations[target] = translated
                }
                translations
            }
            if (out == null) {
                s.result = null
                s.showFavPicker = false
                s.error = "No translation found for \"$text\". Check that the source language is right."
                return@launch
            }
            val en = if (src == Lang.EN) text else out[Lang.EN].orEmpty()
            val de = if (src == Lang.DE) text else out[Lang.DE].orEmpty()
            val zh = if (src.isMandarin) ChineseScriptConverter.toSimplified(text) else out[Lang.ZH].orEmpty()
            val py = row?.py?.takeIf { it.isNotBlank() } ?: if (zh.isNotBlank()) toPinyin(zh) else ""
            val entry = HistoryEntry(
                source = text,
                result = listOf(en, de, zh).filter { it.isNotBlank() }.joinToString(" / "),
                from = src,
                to = Lang.EN,
                time = System.currentTimeMillis(),
                en = en,
                de = de,
                zh = zh,
                py = py,
                tr = row?.tr?.takeIf { it.isNotBlank() } ?: PinyinPronunciation.turkish(py),
                dePron = row?.dePron?.takeIf { it.isNotBlank() } ?: PinyinPronunciation.german(py),
            )
            s.result = entry
            s.history = Storage.addHistory(context, entry)
        } catch (e: IOException) {
            s.result = null
            s.showFavPicker = false
            s.error = e.message ?: "The free offline translation engine is unavailable. No paid fallback is enabled."
        } catch (e: Exception) {
            s.result = null
            s.showFavPicker = false
            s.error = e.message ?: "Unknown translation error."
        } finally {
            s.busy = false
        }
    }
}


/** Independent translation pipeline for the person sitting opposite in Split View. */
fun translateCounterpartyNow(s: AppState, scope: CoroutineScope) {
    val text = s.counterpartyInput.trim()
    if (text.isEmpty() || s.counterpartyBusy) return
    val context = s.context
    val src = s.counterpartyFrom
    val mismatch = sourceMismatch(context, text, src)
    if (mismatch != null) {
        s.counterpartyResult = null
        s.counterpartyError = mismatch
        return
    }
    val nllbAvailable = s.nllbReady && s.nllbLicenseAccepted
    val row = WordList.find(context, text, src)
    s.counterpartyBusy = true
    s.counterpartyError = ""
    scope.launch {
        try {
            val out = withContext(Dispatchers.IO) {
                val translations = mutableMapOf<Lang, String>()
                for (target in TranslationPlan.targetsFor(src)) {
                    val curated = row?.textIn(target)?.takeIf { it.isNotBlank() }
                    if (curated != null) {
                        translations[target] = curated
                        continue
                    }
                    val translated = if (nllbAvailable) {
                        s.nllb.translate(text, src, target)
                    } else {
                        onlineTranslate(context, text, src, target, s.googleKey, s.deeplKey, s.openRouterKey)
                            ?: OfflineTranslationEngine.translate(text, src, target)
                    }
                    if (translated.trim().equals(text, ignoreCase = true)) return@withContext null
                    translations[target] = translated
                }
                translations
            }
            if (out == null) {
                s.counterpartyResult = null
                s.counterpartyError = "No translation found for \"$text\". Check the selected source language."
                return@launch
            }
            val en = if (src == Lang.EN) text else out[Lang.EN].orEmpty()
            val de = if (src == Lang.DE) text else out[Lang.DE].orEmpty()
            val zh = if (src.isMandarin) ChineseScriptConverter.toSimplified(text) else out[Lang.ZH].orEmpty()
            val py = row?.py?.takeIf { it.isNotBlank() } ?: if (zh.isNotBlank()) toPinyin(zh) else ""
            val entry = HistoryEntry(
                source = text,
                result = listOf(en, de, zh).filter { it.isNotBlank() }.joinToString(" / "),
                from = src,
                to = Lang.EN,
                time = System.currentTimeMillis(),
                en = en,
                de = de,
                zh = zh,
                py = py,
                tr = row?.tr?.takeIf { it.isNotBlank() } ?: PinyinPronunciation.turkish(py),
                dePron = row?.dePron?.takeIf { it.isNotBlank() } ?: PinyinPronunciation.german(py),
            )
            s.counterpartyResult = entry
            s.history = Storage.addHistory(context, entry)
        } catch (e: IOException) {
            s.counterpartyResult = null
            s.counterpartyError = e.message ?: "The offline translation engine is unavailable."
        } catch (e: Exception) {
            s.counterpartyResult = null
            s.counterpartyError = e.message ?: "Unknown translation error."
        } finally {
            s.counterpartyBusy = false
        }
    }
}

@Composable
fun TranslateScreen(
    s: AppState,
    scope: CoroutineScope,
    tts: TextToSpeech,
    onSpeak: () -> Unit,
    onChooseSharedModelsFolder: () -> Unit
) {
    val context = LocalContext.current
    val qwenVoice = remember(context) { QwenVoiceEngine(context) }
    DisposableEffect(qwenVoice) {
        onDispose { qwenVoice.close() }
    }
    DisposableEffect(s.nllb) {
        onDispose { scope.launch(Dispatchers.IO) { s.nllb.evictFromMemory() } }
    }
    fun playVoice(text: String, language: Lang) {
        if (s.qwenVoiceBusy) return
        scope.launch {
            s.qwenVoiceBusy = true
            try {
                val result = qwenVoice.speak(text, language, s.speechRate)
                if (result.status == QwenVoiceStatus.PLAYED) {
                    s.lastSpokenText = text
                    s.lastSpokenLanguage = language
                } else if (result.status != QwenVoiceStatus.CANCELLED) {
                    // System TTS is a local-only fallback for German, English and Mandarin.
                    if (speakText(tts, context, text, language, s.speechRate)) {
                        s.lastSpokenText = text
                        s.lastSpokenLanguage = language
                    }
                }
            } finally {
                s.qwenVoiceBusy = false
            }
        }
    }
    if (s.splitMode) {
        SplitTranslateView(s, scope)
        return
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(onClick = onChooseSharedModelsFolder, modifier = Modifier.fillMaxWidth()) {
            Text(if (s.nllb.isSharedModelsFolderConfigured()) "Change shared model folder" else "Choose shared Downloads folder")
        }
        Text("Select or create Downloads/myMandarin/models. Other installed APK versions can reuse the verified model from this folder.", color = Color.White, fontSize = 12.sp)

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GreenTag("Home · Translate")
            Spacer(Modifier.weight(1f))
            MintButton("Split") { s.splitMode = true }
            MintButton("Aa") { s.sub = Sub.PRON }
            LipsButton { s.sub = Sub.PRON }
        }

        // Sprachwahl auf schwarzem Block; gewählte Sprache dunkelgrün
        BlackBlock {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Lang.CORE_CHOICES.forEach { lang ->
                    FlagChip(lang, selected = s.from == lang, modifier = Modifier.weight(1f)) {
                        s.from = lang
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            MintButton("Auto-detect") {
                val detection = LanguageDetector.detect(s.input)
                if (detection.language != null) s.from = detection.language
                toast(context, detection.explanation)
            }
        }

        // Obere Box: Eingabe, wächst mit dem Text
        OutlinedTextField(
            value = s.input,
            onValueChange = { s.input = it },
            colors = appInputColors(),
            textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 18.sp),
            minLines = 3,
            maxLines = 10,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Type in ${langName(s.from)} …") },
            supportingText = {
                if (s.from.isMandarin && s.input.isNotBlank()) Text(toPinyin(ChineseScriptConverter.toSimplified(s.input)))
            }
        )

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MintButton("🎤") { onSpeak() }
            MintButton("✕") {
                s.input = ""
                s.result = null
                s.showFavPicker = false
                s.error = ""
            }
            Text("${s.input.length}", color = YellowText, fontSize = 13.sp)
            Spacer(Modifier.weight(1f))
            MintButton(if (s.busy) "…" else "Submit") {
                if (!s.busy && s.input.isNotBlank()) requestTranslation(s, scope)
            }
        }

        if (s.busy) WorkingIndicator("Translating…")

        DashedDivider()

        // Untere Box: Ergebnis in der anderen Sprache
        if (s.error.isNotBlank()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(RedBox)
                    .padding(12.dp)
            ) {
                Text(s.error, color = Color.White, fontSize = 15.sp)
            }
        }
        val r = s.result
        if (r != null) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardRed)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val ctx = LocalContext.current
                val isFruit = remember(r.en) {
                    WordList.rows(ctx).any { it.en.equals(r.en, ignoreCase = true) && it.cat in FRUIT_CATEGORIES }
                }
                ResultLine("EN", r.en)
                ResultLine("GER", r.de)
                if (isFruit) FruitPhoto(r.en)
                if (r.zh.isNotBlank()) {
                    Text("Simplified · 简体", color = Color.White, fontSize = 12.sp)
                    Text(r.zh, color = YellowText, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("Traditional · 繁體", color = Color.White, fontSize = 12.sp)
                    Text(ChineseScriptConverter.toTraditional(r.zh), color = YellowText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    ResultLine("Pinyin", r.py)
                    ResultLine("TR", r.tr)
                    ResultLine("GER", r.dePron)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (r.de.isNotBlank()) MintButton("🔊 DE") { playVoice(r.de, Lang.DE) }
                    if (r.en.isNotBlank()) MintButton("🔊 EN") { playVoice(r.en, Lang.EN) }
                    if (r.zh.isNotBlank()) MintButton("🔊 简体") { playVoice(r.zh, Lang.ZH) }
                    if (r.zh.isNotBlank()) MintButton("🔊 繁體") {
                        playVoice(ChineseScriptConverter.toTraditional(r.zh), Lang.ZH_HANT)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    MintButton("−") { s.updateSpeechRate(scope, s.speechRate - 0.1f) }
                    Text("Voice speed ${s.speechRate}×", color = Color.White, fontSize = 12.sp)
                    MintButton("+") { s.updateSpeechRate(scope, s.speechRate + 0.1f) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (s.lastSpokenText.isNotBlank()) {
                        MintButton("↻ Replay") { playVoice(s.lastSpokenText, s.lastSpokenLanguage) }
                    }
                    MintButton("■ Stop") { tts.stop(); qwenVoice.stop(); s.qwenVoiceBusy = false }
                    MintButton("★ Favorites") { s.showFavPicker = true }
                }
            }
        }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MintButton(if (qwenVoice.hasGeneralModels()) "Qwen voices ready" else "Install Qwen DE/EN/ZH · 860 MB") {
                        if (qwenVoice.hasGeneralModels()) {
                            toast(context, "Qwen German, English and Mandarin voices are installed.")
                        } else {
                            scope.launch {
                                s.qwenVoiceBusy = true
                                s.qwenVoiceProgress = 0f
                                s.qwenVoiceMessage = "Downloading Qwen German/English/Mandarin voice pack over unmetered Wi-Fi…"
                                val error = qwenVoice.installGeneralModels { done, total ->
                                    withContext(Dispatchers.Main) {
                                        s.qwenVoiceProgress = done.toFloat() / total.toFloat()
                                    }
                                }
                                s.qwenVoiceBusy = false
                                s.qwenVoiceMessage = error ?: "Qwen German/English/Mandarin voice pack installed."
                                toast(context, s.qwenVoiceMessage)
                            }
                        }
                    }
                }
                if (s.qwenVoiceBusy) {
                    WorkingIndicator(label = if (s.qwenVoiceProgress > 0f) "Downloading voice model ${(s.qwenVoiceProgress * 100).toInt()}%" else s.qwenVoiceMessage)
                }
                if (s.qwenVoiceMessage.isNotBlank()) {
                    Text(s.qwenVoiceMessage, color = Color.White, fontSize = 12.sp)
                }

        Text("Offline translation model · NLLB-200", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("658 MB download over unmetered Wi-Fi · about 1.8 GB free RAM recommended. Runs fully on this phone; no text is sent to a translation API. The model licence is CC-BY-NC-4.0 (non-commercial use only).", color = Color.White, fontSize = 12.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Checkbox(
                checked = s.nllbLicenseAccepted,
                onCheckedChange = { s.persistNllbLicenseAccepted(scope, it) }
            )
            Text("I accept the NLLB non-commercial licence and attribution terms.", color = Color.White, fontSize = 12.sp)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MintButton(if (s.nllbReady) "NLLB model ready" else "Install offline translation · 658 MB") {
                if (!s.nllbLicenseAccepted) {
                    toast(context, "Accept the non-commercial NLLB licence before downloading or using this model.")
                } else if (s.nllbReady) {
                    toast(context, "NLLB offline translation is ready.")
                } else {
                    scope.launch {
                        s.nllbBusy = true
                        s.nllbProgress = 0f
                        s.nllbMessage = "Downloading verified NLLB model…"
                        val failure = runCatching {
                            s.nllb.installModel { progress ->
                                scope.launch {
                                    s.nllbProgress = progress.fraction
                                    s.nllbMessage = if (progress.verifying) "Verifying ${progress.currentFileName}…" else "Downloading ${progress.currentFileName}…"
                                }
                            }
                        }.exceptionOrNull()
                        s.nllbBusy = false
                        s.nllbReady = s.nllb.isModelReady()
                        s.nllbMessage = failure?.message ?: "NLLB offline translation model installed and verified."
                        toast(context, s.nllbMessage)
                    }
                }
            }
            if (s.nllbReady) {
                DangerButton("Delete model") {
                    s.ask = Ask("Delete this APK's local NLLB model copy? The shared Downloads master and other APK versions will remain untouched. Apply to delete this local copy, or Abort to keep it.") {
                        scope.launch {
                            s.nllbBusy = true
                            s.nllb.deleteModel()
                            s.nllbReady = s.nllb.isModelReady()
                            s.nllbBusy = false
                            s.nllbMessage = if (s.nllbReady) "This APK's NLLB working copy was removed. The shared Downloads master is preserved for this and other APK versions." else "NLLB working copy removed."
                        }
                    }
                }
            }
        }
        if (s.nllbBusy) {
            WorkingIndicator(label = if (s.nllbProgress > 0f) "NLLB download ${(s.nllbProgress * 100).toInt()}%" else s.nllbMessage)
        }
        if (s.nllbMessage.isNotBlank()) {
            Text(s.nllbMessage, color = Color.White, fontSize = 12.sp)
        }

    }
}

@Composable
fun ResultLine(label: String, value: String) {
    if (value.isBlank()) return
    Text(withLabel(label, value), color = YellowText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
}

/* ---------- Kategorie: Wortliste durchsuchen ---------- */

/** Kategorie-Gruppen wie im Mockup. Die Namen entsprechen der Spalte „Category“ in der Wortliste. */
private val CATEGORY_GROUPS = listOf(
    "Everyday" to listOf("Numbers", "Colors", "Greetings", "Small talk", "Family"),
    "Health" to listOf("Doctor visit", "Body parts"),
    "Shopping" to listOf("Shopping phrases", "Fabrics"),
    "Food" to listOf("Meat", "Fish", "Seafood", "Rice", "Noodles", "Bread"),
    "Drinks" to listOf("Water", "Soda", "Fruit drinks"),
    "Fruits" to listOf("Fruit standard", "More fruit", "Exotic fruit"),
    "Vegetables" to listOf("Vegetables standard", "Asian vegetables"),
    "Animals" to listOf("Animals", "Animals for food", "Pets", "Insects"),
    "Hotel" to listOf("Hotel"),
    "Travel" to listOf("Airport", "Metro & Train", "Taxi & Didi"),
    "Restaurant" to listOf("Vegetarian", "Night market")
)

/**
 * Name shown in the Category screen. Sub-lists of a parent start with the parent name,
 * e.g. "Fruits / Standard fruit". The internal name is still used for search and filtering.
 */
private val CATEGORY_DISPLAY = mapOf(
    "Fruit standard" to "Fruits / Standard fruit",
    "More fruit" to "Fruits / More fruit",
    "Exotic fruit" to "Fruits / Exotic fruit",
    "Fruit drinks" to "Drinks / Fruit drinks",
    "Airport" to "Travel / Airport",
    "Metro & Train" to "Travel / Metro & Train",
    "Taxi & Didi" to "Travel / Taxi & Didi",
    "Vegetarian" to "Restaurant / Vegetarian",
    "Night market" to "Restaurant / Night market",
    "Vegetables standard" to "Vegetables / Standard vegetables",
    "Asian vegetables" to "Vegetables / Asian vegetables",
    "Hotel" to "Hotel / Phrases",
    "Animals" to "Animals / General"
)

fun displayCategory(name: String): String =
    CATEGORY_DISPLAY[name] ?: CATEGORY_GROUPS.firstOrNull { name in it.second }?.let { "${it.first} / $name" } ?: name

/** Suchbegriff (englisch) für das Foto jeder Kategorie. */
private val CATEGORY_SEARCH = mapOf(
    "Numbers" to "number", "Colors" to "colors", "Greetings" to "greeting", "Small talk" to "conversation", "Family" to "family",
    "Doctor visit" to "doctor", "Body parts" to "human body", "Shopping phrases" to "shopping", "Fabrics" to "fabric textile",
    "Meat" to "meat", "Fish" to "fish food", "Seafood" to "seafood", "Rice" to "rice", "Noodles" to "noodles", "Bread" to "bread",
    "Water" to "water glass", "Soda" to "soda bottle", "Fruit drinks" to "fruit juice",
    "Fruit standard" to "fruit", "More fruit" to "tropical fruit", "Exotic fruit" to "dragon fruit",
    "Vegetables standard" to "vegetables", "Asian vegetables" to "bok choy",
    "Animals" to "animals", "Animals for food" to "livestock", "Pets" to "pets dog cat", "Insects" to "insect"
)

@Composable
fun CategoryScreen(s: AppState) {
    val context = LocalContext.current
    val all = remember { WordList.rows(context) }
    val open = s.openCat
    if (open != null) {
        CategoryWords(s, all.filter { it.cat == open }, open)
        return
    }
    val counts = remember(all) { all.groupingBy { it.cat }.eachCount() }
    val q = s.catQuery.trim().lowercase()
    val categoryCount = CATEGORY_GROUPS.sumOf { it.second.size }
    val wordCount = CATEGORY_GROUPS.sumOf { g -> g.second.sumOf { counts[it] ?: 0 } }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GreenTag("Home · Category")
        Text("$wordCount words in $categoryCount categories", color = YellowText, fontSize = 13.sp)
        OutlinedTextField(
            value = s.catQuery,
            onValueChange = { s.catQuery = it },
            colors = appInputColors(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search lists") }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SelPill("All", selected = s.catFilter == "all") { s.catFilter = "all" }
            SelPill("Pinned", selected = s.catFilter == "pinned") { s.catFilter = "pinned" }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CATEGORY_GROUPS.forEach { (group, names) ->
                val visible = names.filter { name ->
                    (counts[name] ?: 0) > 0 &&
                        (q.isEmpty() || name.lowercase().contains(q)) &&
                        (s.catFilter == "all" || name in s.pins)
                }
                if (visible.isNotEmpty()) {
                    item { GreenTag(group) }
                    items(visible) { name -> CategoryRow(s, name, counts[name] ?: 0) }
                }
            }
            if (s.catFilter == "pinned" && s.pins.isEmpty()) {
                item { Text("No pinned lists yet. Tap ☆ on a category.", color = Color.White) }
            }
        }
        MintButton("Import / Export word list", Modifier.fillMaxWidth()) { s.sub = Sub.IMPORT }
    }
}

/** Eine Kategorie als anklickbares Feld; ☆ pinnt sie. */
@Composable
fun CategoryRow(s: AppState, name: String, count: Int) {
    val pinned = name in s.pins
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable { s.openCat = name }
        ) {
            val bg = CATEGORY_BG[name]
            if (bg != null) {
                AsyncImage(
                    model = "file:///android_asset/fruit/${bg}_1.jpg",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize().alpha(0.45f)
                )
            }
            Box(Modifier.matchParentSize().background(MintBtn.copy(alpha = if (bg != null) 0.6f else 1f)))
            Row(
                Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CATEGORY_SEARCH[name]?.let { CategoryThumb(it) }
                Text("$count", color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(displayCategory(name), color = InkBlack, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
        SelPill(if (pinned) "★" else "☆", selected = pinned) {
            s.pins = if (pinned) s.pins - name else s.pins + name
        }
    }
}

/** Hintergrundfoto (mitgeliefert) je Fruchtkategorie. */
private val CATEGORY_BG = mapOf("Fruit standard" to "apple", "More fruit" to "fig", "Exotic fruit" to "mango")

/** Wörter einer Kategorie; ein Tipp übernimmt das Wort in Translate. */
private val FRUIT_CATEGORIES = setOf("Fruit standard", "More fruit", "Exotic fruit")

/** Suchbegriff für das Wortfoto: der englische Begriff mit einem Zusatz aus der Kategorie, z. B. "apple fruit". */
private fun imageQuery(category: String, en: String): String {
    val extra = when (category) {
        "Fruit standard", "More fruit", "Exotic fruit" -> "fruit"
        "Vegetables standard", "Asian vegetables" -> "vegetable"
        "Animals", "Animals for food", "Pets", "Insects" -> "animal"
        else -> ""
    }
    return if (extra.isEmpty() || en.lowercase().contains(extra)) en else "$en $extra"
}

@Composable
fun CategoryWords(s: AppState, words: List<WordRow>, name: String) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val parent = CATEGORY_GROUPS.firstOrNull { name in it.second }?.first ?: name
        BackRow("Category / $parent") { s.openCat = null }
        val group = CATEGORY_GROUPS.firstOrNull { name in it.second }?.second ?: listOf(name)
        var catMenu by remember { mutableStateOf(false) }
        Box {
            Row(
                Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkGreen)
                    .clickable { catMenu = true }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${displayCategory(name)}  ▾", color = YellowText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            DropdownMenu(expanded = catMenu, onDismissRequest = { catMenu = false }) {
                group.forEach { g ->
                    DropdownMenuItem(
                        text = { Text(displayCategory(g)) },
                        onClick = { catMenu = false; s.openCat = g }
                    )
                }
            }
        }
        Text("${words.size} words · tap a word to translate it", color = YellowText, fontSize = 13.sp)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(words) { row ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MintBtn)
                        .clickable {
                            s.input = row.de
                            s.from = Lang.DE
                            s.result = null
                            s.error = ""
                            s.openCat = null
                            s.tab = MainTab.TRANSLATE
                        }
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val digits = if (name == "Numbers") germanNumber(row.de) else null
                    val lines: @Composable () -> Unit = {
                        if (digits != null) {
                            Text("$digits", color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 30.sp)
                        }
                        Text("${row.de} · ${row.en}", color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("${row.zh}  ${row.py}", color = InkBlack, fontSize = 18.sp)
                        Text(withLabel("TR", row.tr), color = InkBlack, fontSize = 13.sp)
                        Text("GER: ${row.dePron}", color = InkBlack, fontSize = 13.sp)
                    }
                    if (name in FRUIT_CATEGORIES) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) { lines() }
                            FruitThumb(row.en, Modifier.width(130.dp))
                        }
                    } else {
                        lines()
                        WordImage(imageQuery(name, row.en))
                    }
                }
            }
        }
    }
}

/* ---------- Favoriten ---------- */

@Composable
fun FavoritesScreen(s: AppState) {
    val context = LocalContext.current
    val current = s.favs.firstOrNull { it.name == s.selFav } ?: s.favs.firstOrNull()
    var menuOpen by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GreenTag("Home · Favorites")

        // Auswahl der Liste
        Box {
            MintButton(current?.name ?: "No list yet", Modifier.fillMaxWidth()) { menuOpen = true }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                s.favs.forEach { list ->
                    DropdownMenuItem(
                        text = { Text("${list.name} (${list.entries.size})") },
                        onClick = {
                            s.selFav = list.name
                            menuOpen = false
                        }
                    )
                }
            }
        }

        // Create, Rename, Delete in einer Zeile
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MintButton("Create", Modifier.weight(1f)) {
                s.ask = Ask("Create a new favourite list?", withInput = true) { name ->
                    val clean = name.trim()
                    if (clean.isEmpty()) {
                        toast(context, "Name is empty.")
                    } else if (s.favs.any { it.name.equals(clean, ignoreCase = true) }) {
                        toast(context, "This name already exists.")
                    } else {
                        s.updateFavs(s.favs + FavoriteList(clean, emptyList()))
                        s.selFav = clean
                    }
                }
            }
            MintButton("Rename", Modifier.weight(1f)) {
                if (current == null) {
                    toast(context, "Create a list first.")
                } else {
                    val old = current.name
                    s.ask = Ask("Rename this list?", withInput = true, initial = old) { newName ->
                        val clean = newName.trim()
                        if (clean.isEmpty()) {
                            toast(context, "Name is empty.")
                        } else if (clean != old && s.favs.any { it.name.equals(clean, ignoreCase = true) }) {
                            toast(context, "This name already exists.")
                        } else {
                            s.updateFavs(s.favs.map { if (it.name == old) it.copy(name = clean) else it })
                            s.selFav = clean
                        }
                    }
                }
            }
            DangerButton("Delete list", Modifier.weight(1f)) {
                if (current == null) {
                    toast(context, "Create a list first.")
                } else {
                    val old = current.name
                    s.ask = Ask("Delete list \"$old\" and all its entries?") { _ ->
                        s.updateFavs(s.favs.filter { it.name != old })
                        s.selFav = ""
                    }
                }
            }
        }

        // Einträge der gewählten Liste
        if (current != null) {
            if (current.entries.isEmpty()) {
                Text("Empty. Translate a word and tap ★ Favorites.", color = YellowText)
            }
            current.entries.forEach { entry ->
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MintBtn)
                            .clickable {
                                s.input = entry.source
                                s.from = entry.from
                                s.result = entry
                                s.error = ""
                                s.tab = MainTab.TRANSLATE
                            }
                            .padding(10.dp)
                    ) {
                        Text(
                            "${entry.source} → ${entry.zh.ifBlank { entry.en }}",
                            color = InkBlack,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    MintButton("×") {
                        s.ask = Ask("Remove this entry from the list?") { _ ->
                            s.updateFavs(
                                s.favs.map {
                                    if (it.name == current.name) it.copy(entries = it.entries - entry) else it
                                }
                            )
                        }
                    }
                }
            }
        }

        // Export und Import über Zwischenablage / Teilen
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MintButton("Export", Modifier.weight(1f)) { exportFavorites(context, s.favs) }
            MintButton("Import", Modifier.weight(1f)) { importFavorites(context, s) }
        }
    }
}

/** Exportiert alle Listen als JSON: in die Zwischenablage und zum Teilen. */
fun exportFavorites(context: Context, favs: List<FavoriteList>) {
    val text = Storage.favoritesToText(favs)
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText("myMANDARIN favorites", text))
    val share = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(share, "Export favorites"))
    toast(context, "Favorites copied to clipboard.")
}

/** Liest JSON aus der Zwischenablage und fragt vor dem Zusammenführen. */
fun importFavorites(context: Context, s: AppState) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val text = cb.primaryClip?.takeIf { it.itemCount > 0 }
        ?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
    val incoming = try {
        Storage.favoritesFromText(text)
    } catch (e: Exception) {
        toast(context, "Clipboard has no valid favourites data. Copy an export first.")
        return
    }
    if (incoming.isEmpty()) {
        toast(context, "Nothing to import.")
        return
    }
    s.ask = Ask("Import ${incoming.size} list(s) from the clipboard? Same-named lists get the new entries added.") { _ ->
        var merged = s.favs
        incoming.forEach { imp ->
            val existing = merged.firstOrNull { it.name == imp.name }
            merged = if (existing == null) {
                merged + imp
            } else {
                merged.map {
                    if (it.name == imp.name) {
                        it.copy(entries = it.entries + imp.entries.filter { e -> e !in it.entries })
                    } else {
                        it
                    }
                }
            }
        }
        s.updateFavs(merged)
        toast(context, "Imported.")
    }
}

/* ---------- Verlauf ---------- */

@Composable
fun HistoryScreen(s: AppState) {
    val context = LocalContext.current
    val fmt = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMANY) }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GreenTag("Home · History")
            Spacer(Modifier.weight(1f))
            if (s.histSelecting) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MintButton("Cancel") {
                        s.histSelecting = false
                        s.histSel = emptySet()
                    }
                    DangerButton("Delete ${s.histSel.size}") {
                        if (s.histSel.isNotEmpty()) {
                            s.ask = Ask("Delete ${s.histSel.size} selected entries?") { _ ->
                                s.history = Storage.removeHistory(context, s.histSel)
                                s.histSel = emptySet()
                                s.histSelecting = false
                            }
                        }
                    }
                }
            } else if (s.history.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MintButton("Select") { s.histSelecting = true }
                    DangerButton("Clear all") {
                        s.ask = Ask("Clear the whole history?") { _ ->
                            Storage.clearHistory(context)
                            s.history = emptyList()
                        }
                    }
                }
            }
        }
        if (s.history.isEmpty()) {
            Text("No translations yet.", color = YellowText)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(s.history) { e ->
                val key = Storage.historyKey(e)
                Row(verticalAlignment = Alignment.Top) {
                if (s.histSelecting) {
                    Checkbox(
                        checked = key in s.histSel,
                        onCheckedChange = { checked ->
                            s.histSel = if (checked) s.histSel + key else s.histSel - key
                        }
                    )
                }
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MintBtn)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (e.time > 0L) {
                        Text(fmt.format(Date(e.time)), color = InkBlack, fontSize = 12.sp)
                    }
                    Text(e.source, color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    if (e.zh.isNotBlank() && e.zh != e.source) {
                        Text("${e.zh} · ${e.py}", color = InkBlack, fontSize = 16.sp)
                    }
                    if (e.en.isNotBlank() && e.en != e.source) {
                        Text("EN: ${e.en}", color = InkBlack)
                    }
                    if (e.de.isNotBlank() && e.de != e.source) {
                        Text("GER: ${e.de}", color = InkBlack)
                    }
                    if (e.tr.isNotBlank() || e.dePron.isNotBlank()) {
                        Text("Pronunciations:", color = InkBlack, fontWeight = FontWeight.Bold)
                        if (e.tr.isNotBlank()) Text(withLabel("TR", e.tr), color = InkBlack)
                        if (e.dePron.isNotBlank()) Text("GER: ${e.dePron}", color = InkBlack)
                    }
                }
                }
            }
        }
    }
}

/* ---------- Menü (Startseite) ---------- */

@Composable
fun MenuScreen(s: AppState) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    Column(
        Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)).background(CardRed).padding(12.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("myMANDARIN v${BuildConfig.VERSION_NAME}", color = YellowText, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        GreenTag("Home · Menu")
        Image(
            painter = painterResource(R.drawable.china_map),
            contentDescription = "Map of China. Tap to enlarge.",
            modifier = Modifier.fillMaxWidth().height(120.dp).clickable { s.showMap = true },
            contentScale = ContentScale.Fit
        )
        Text("Appearance", color = YellowText, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AppTheme.values().forEach { theme ->
                SelPill(theme.label, selected = s.theme == theme) {
                    s.theme = theme
                    scope.launch { s.settingsRepository.setTheme(theme) }
                }
            }
        }
        Text("Voice output speed", color = YellowText, fontWeight = FontWeight.Bold)
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MintButton("−") { s.updateSpeechRate(scope, s.speechRate - 0.1f) }
            Text(String.format(Locale.ROOT, "%.1f×", s.speechRate), color = YellowText, fontWeight = FontWeight.Bold)
            MintButton("+") { s.updateSpeechRate(scope, s.speechRate + 0.1f) }
            Spacer(Modifier.weight(1f))
            MintButton("Reset") { s.updateSpeechRate(scope, 1.0f) }
        }
        Text("Translation provider", color = YellowText, fontWeight = FontWeight.Bold)
        Text(
            "MyMemory · key-free free tier. Daily limits apply. No API key, paid provider, billing or paid fallback is configured.",
            color = Color.White
        )
        DeeplKeyField()
        GoogleKeyField()
        OpenRouterKeyField()
        MintButton("Camera Translate · Lens", Modifier.fillMaxWidth()) { s.sub = Sub.CAMERA }
        MintButton("Pronunciation help", Modifier.fillMaxWidth()) { s.sub = Sub.PRON }
        MintButton("Offline translation models", Modifier.fillMaxWidth()) { s.sub = Sub.MODELS }
        Text(
            "Translations run on this device after the selected language models have been downloaded. Model downloads are user-triggered and Wi-Fi-only. No API key, account, paid provider, or paid fallback is used.",
            color = Color.White
        )
    }
}

/** Optional API key field. Stored only on this device; never committed to the repo. */
@Composable
fun ApiKeyField(
    title: String,
    label: String,
    hint: String,
    load: (AppSettings) -> String,
    save: suspend (SettingsRepository, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settingsRepository = remember(context) { SettingsRepository.create(context) }
    var savedKey by remember { mutableStateOf("") }
    var keyInput by remember { mutableStateOf("") }
    var editingKey by remember { mutableStateOf(false) }
    var pendingKey by remember { mutableStateOf<String?>(null) }
    val isEditingKey = rememberUpdatedState(editingKey)

    LaunchedEffect(settingsRepository) {
        settingsRepository.settings.collect { settings ->
            savedKey = load(settings)
            if (!isEditingKey.value) keyInput = savedKey
        }
    }

    Text(title, color = YellowText, fontWeight = FontWeight.Bold)
    if (savedKey.isNotBlank() && !editingKey) {
        Text("Key saved.", color = YellowText)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { editingKey = true; keyInput = savedKey }) { Text("Change key") }
            TextButton(onClick = {
                savedKey = ""
                keyInput = ""
                scope.launch { save(settingsRepository, "") }
            }) { Text("Remove key") }
        }
    }
    if (savedKey.isBlank() || editingKey) {
        OutlinedTextField(
            colors = appInputColors(),
            value = keyInput,
            onValueChange = { keyInput = it },
            label = { Text(label, fontWeight = FontWeight.Bold) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            supportingText = { Text(hint) }
        )
        if (pendingKey == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { pendingKey = keyInput.trim() }) { Text("Save key") }
                if (editingKey) {
                    TextButton(onClick = { editingKey = false; keyInput = savedKey }) { Text("Cancel") }
                }
            }
        } else {
            Text("Save this key on this device?", color = YellowText, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val key = pendingKey.orEmpty()
                    pendingKey = null
                    savedKey = key
                    editingKey = false
                    scope.launch { save(settingsRepository, key) }
                }) { Text("Accept") }
                TextButton(onClick = { pendingKey = null }) { Text("Deny") }
            }
        }
    }
}

@Composable
fun DeeplKeyField() = ApiKeyField(
    title = "DeepL key (optional)",
    label = "DeepL API key",
    hint = "Free key from deepl.com (API Free). Ends in :fx.",
    load = { it.deeplApiKey },
    save = { repo, key -> repo.setDeeplApiKey(key) }
)

@Composable
fun GoogleKeyField() = ApiKeyField(
    title = "Google Cloud key (optional, billing needed)",
    label = "Google Cloud API key",
    hint = "Official Cloud Translation key. Needs a billing account. Free up to 500,000 characters a month; the app stops at that cap.",
    load = { it.googleApiKey },
    save = { repo, key -> repo.setGoogleApiKey(key) }
)

@Composable
fun OpenRouterKeyField() = ApiKeyField(
    title = "OpenRouter key (optional)",
    label = "OpenRouter API key",
    hint = "Free key from openrouter.ai. Free models are the ones ending in :free.",
    load = { it.openRouterApiKey },
    save = { repo, key -> repo.setOpenRouterApiKey(key) }
)

/* ---------- Aussprache-Hilfe ---------- */

@Composable
fun PronScreen(s: AppState, tts: TextToSpeech) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        BackRow("Pronunciation help") { s.sub = null }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Pronunciation help", color = YellowText, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(
                "These hints are approximations with German and Turkish examples. Some Chinese sounds do not exist in either language. It is best to also listen to the text-to-speech.",
                color = Color.White,
                fontSize = 13.sp
            )
            PronSection("Tone marks", PRON_TONES)
            PronSection("Initials (consonants at the start of a syllable)", PRON_INITIALS)
            PronSection("Finals (vowels and endings)", PRON_FINALS)

            GreenTag("Example")
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardRed)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("zhōngguó", color = YellowText, fontWeight = FontWeight.Bold, fontSize = 26.sp)
                    Text("中国 · China", color = Color.White)
                }
                MintButton("Listen") { speakText(tts, context, "中国", Lang.ZH) }
            }

            GreenTag("More examples")
            PRON_EXAMPLES.forEach { (py, ch, expl) ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MintBtn)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("$py  $ch", color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text(expl, color = InkBlack)
                    }
                    MintButton("Listen") { speakText(tts, context, ch, Lang.ZH) }
                }
            }
            Text(
                "Capital letter = spoken with aspiration. Hold a sheet of paper in front of your mouth: with aspiration it moves.",
                color = Color.White,
                fontSize = 12.sp
            )
        }
    }
}

/* ---------- Aussprache-Daten (aus dem Mockup) ---------- */

private val PRON_TONES = listOf(
    "ā" to "1st tone: high and level",
    "á" to "2nd tone: rising, like a questioning “Huh?”",
    "ǎ" to "3rd tone: low, first falling, then briefly rising",
    "à" to "4th tone: short and sharp falling, like a “No!”",
    "a" to "Neutral tone: short and light"
)

private val PRON_INITIALS = listOf(
    "b" to "unaspirated, similar to Turkish p (pak). German: “p” in “Sport”",
    "p" to "strongly aspirated, like German “p” in “Post”. Turkish p is unaspirated, so it sounds more like b",
    "m" to "like “m” (de and tr)",
    "f" to "like “f” (de and tr)",
    "d" to "unaspirated, similar to Turkish t (tat). German: “t” in “Stadt”",
    "t" to "aspirated, like German “t” in “Tag”. Turkish t is unaspirated, so it sounds more like d",
    "n" to "like “n” (de and tr)",
    "l" to "like “l” (de and tr)",
    "g" to "unaspirated, similar to Turkish k (kedi). German: “k” in “Skat”",
    "k" to "aspirated, like German “k” in “Kind”",
    "h" to "like “ch” in “Bach”, at the back of the throat. Not like Turkish h (hayat)",
    "j" to "unaspirated, similar to Turkish c in “cam”, but voiceless (no humming)",
    "q" to "strongly aspirated, similar to Turkish ç in “çay”, but with more air",
    "x" to "similar to Turkish ş in “şapka”, but softer, tongue flat. German: “ich” sound with a hiss",
    "zh" to "voiceless, unaspirated. Like Turkish ç in “çay”, but the tongue tip curled up and back",
    "ch" to "voiceless, strongly aspirated. Like Turkish ç, but the tongue tip curled up and back",
    "sh" to "voiceless. Like Turkish ş in “şapka”, but the tongue tip curled up and back",
    "r" to "voiced. Like Turkish j (as in “Journal”), but the tongue tip curled up and back. Not like the rolled Turkish r",
    "z" to "unaspirated, voiceless. Similar to “ds”. Not like Turkish z (zarf)",
    "c" to "aspirated, similar to German “z” in “Zeit” (more like “ts”). Not like Turkish c in “cam”",
    "s" to "like “s” in “Haus” (de and tr)"
)

private val PRON_FINALS = listOf(
    "a" to "like “a” in “Vater” (de and tr: “ay” occurs with ai)",
    "o" to "like Turkish o in “ok”, rounded",
    "e" to "dull, similar to “ö” in “zwölf”, but lips not rounded. Turkish: similar to ı",
    "i" to "like Turkish i in “bir” or German “ie” in “Biene”",
    "i" to "After z, c, s, zh, ch, sh and r the i is pronounced like Turkish ı in “kız”: a short, dull sound. No dot is written",
    "u" to "like Turkish u in “su” (water) or German “u” in “Schuh”",
    "ü" to "exactly like Turkish ü in “üç” (three). After j, q, x you write u but say ü",
    "ai" to "like Turkish “ay” in “ay” (moon) or German “ai” in “Mai”",
    "ei" to "like Turkish “ey” in “ey” or German “ei” in “Wein”",
    "ao" to "like “au” in “Haus”",
    "ou" to "like “o” in “so”",
    "an / en / in / un" to "like in Turkish and German, with a nasal n at the end",
    "ang / eng / ong" to "nasal at the back of the palate: “ng” as in “Ding”, not like “n”"
)

/** Eine Gruppe von Aussprache-Regeln: Symbol in einem Kasten, daneben die Erklärung. */
@Composable
fun PronSection(title: String, items: List<Pair<String, String>>) {
    GreenTag(title)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardRed)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (sym, hint) ->
            val special = hint.startsWith("After z")
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    Modifier
                        .width(96.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (special) Color.White else DarkGreen)
                        .border(1.dp, Color.White, RoundedCornerShape(8.dp))
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        sym,
                        color = if (special) DarkRedText else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Text(hint, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CorrectionOverlay(prompt: CorrectionPrompt, onChoose: (String) -> Unit, onKeepOriginal: () -> Unit, onAbort: () -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onAbort,
        title = { Text("Check your text", color = YellowText, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Original", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                Text(prompt.original, color = Color(0xFFFF5252), fontSize = 17.sp)
                Text("Suggested corrections", color = Color(0xFF35C76F), fontWeight = FontWeight.Bold)
                prompt.proposals.take(3).forEachIndexed { index, proposal ->
                    MintButton("${index + 1}. $proposal", Modifier.fillMaxWidth()) { onChoose(proposal) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onKeepOriginal) { Text("Keep original", color = YellowText) } },
        dismissButton = { TextButton(onClick = onAbort) { Text("Abort", color = Color.White) } },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

/* ---------- Overlays ---------- */

@Composable
fun MapOverlay(onClose: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black).clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.china_map),
            contentDescription = "Map of China with cities",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
        Box(Modifier.align(Alignment.TopEnd).padding(12.dp)) {
            MintButton("Close") { onClose() }
        }
    }
}

@Composable
fun FavPickerOverlay(s: AppState, entry: HistoryEntry) {
    Box(
        Modifier.fillMaxSize().background(Color(0xAA000000)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Save to a favourite list", color = YellowText, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            if (s.favs.isEmpty()) {
                Text("No list yet. Create one in Favorites.", color = Color.White)
            }
            s.favs.forEach { list ->
                SelPill(list.name, selected = false, modifier = Modifier.fillMaxWidth()) {
                    s.updateFavs(
                        s.favs.map {
                            if (it.name == list.name && entry !in it.entries) it.copy(entries = it.entries + entry) else it
                        }
                    )
                    s.showFavPicker = false
                    toast(s.context, "Saved to “${list.name}”.")
                }
            }
            MintButton("Close", Modifier.fillMaxWidth()) { s.showFavPicker = false }
        }
    }
}

/* ---------- Deutsche Zahlwörter in Ziffern ---------- */

private val GER_UNITS = mapOf(
    "null" to 0, "ein" to 1, "eins" to 1, "zwei" to 2, "drei" to 3, "vier" to 4, "fünf" to 5,
    "sechs" to 6, "sieben" to 7, "acht" to 8, "neun" to 9
)
private val GER_TEENS = mapOf(
    "zehn" to 10, "elf" to 11, "zwölf" to 12, "dreizehn" to 13, "vierzehn" to 14, "fünfzehn" to 15,
    "sechzehn" to 16, "siebzehn" to 17, "achtzehn" to 18, "neunzehn" to 19
)
private val GER_TENS = mapOf(
    "zwanzig" to 20, "dreißig" to 30, "vierzig" to 40, "fünfzig" to 50, "sechzig" to 60,
    "siebzig" to 70, "achtzig" to 80, "neunzig" to 90
)

/** Zahl unter 100, z. B. "zehn", "zwanzig", "einundzwanzig". */
private fun germanBelow100(w: String): Int? {
    GER_UNITS[w]?.let { return it }
    GER_TEENS[w]?.let { return it }
    GER_TENS[w]?.let { return it }
    val und = w.indexOf("und")
    if (und > 0) {
        val unit = GER_UNITS[w.substring(0, und)] ?: return null
        val tens = GER_TENS[w.substring(und + 3)] ?: return null
        return tens + unit
    }
    return null
}

/** Deutsches Zahlwort bis 999 in Ziffern, z. B. "zehn" → 10, "hundertelf" → 111. Sonst null. */
fun germanNumber(word: String): Int? {
    val w = word.trim().lowercase()
    val h = w.indexOf("hundert")
    if (h < 0) return germanBelow100(w)
    val pre = w.substring(0, h)
    val hundreds = if (pre.isEmpty()) 1 else GER_UNITS[pre] ?: return null
    val rest = w.substring(h + 7).removePrefix("und")
    val below = if (rest.isEmpty()) 0 else germanBelow100(rest) ?: return null
    return hundreds * 100 + below
}

/* ---------- Hilfen ---------- */

/** Sprachauswahl als Knopf mit Menü; wird auch von BulkScreen benutzt. */
@Composable
fun LangPicker(selected: Lang, modifier: Modifier = Modifier, onSelect: (Lang) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        MintButton("${langName(selected)}  ▼", Modifier.fillMaxWidth()) { expanded = true }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Lang.CORE_CHOICES.forEach { lang ->
                DropdownMenuItem(
                    text = { Text(langName(lang)) },
                    onClick = {
                        onSelect(lang)
                        expanded = false
                    }
                )
            }
        }
    }
}

/** Spricht Text in der Sprache; zeigt eine Meldung, wenn die Stimme fehlt. */
fun speakText(tts: TextToSpeech, context: Context, text: String, lang: Lang, speechRate: Float = 1.0f): Boolean {
    if (text.isBlank()) return false
    val voice = OfflineVoiceSupport.findOfflineVoice(tts.voices, lang)
    if (voice == null) {
        val message = if (lang == Lang.YUE) {
            "This legacy language entry is no longer supported. Choose German, English or Mandarin."
        } else {
            "No matching offline ${lang.label} voice is installed. Install an offline voice in Android text-to-speech settings."
        }
        toast(context, message)
        return false
    }
    tts.voice = voice
    tts.setSpeechRate(speechRate.coerceIn(0.6f, 1.4f))
    val result = tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "myMANDARIN-${lang.name}")
    if (result != TextToSpeech.SUCCESS) toast(context, "Voice playback could not start.")
    return result == TextToSpeech.SUCCESS
}

private fun toast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
}
