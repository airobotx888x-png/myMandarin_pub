package com.example.mymandarin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay

/** Pronunciation details are shown with the translated Mandarin text. */
private val PronGreen = Color(0xFF9BD9B5)

@Composable
private fun splitInputColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.Black,
    unfocusedTextColor = Color.Black,
    focusedContainerColor = MintBtn,
    unfocusedContainerColor = MintBtn,
    focusedBorderColor = DarkGreen,
    unfocusedBorderColor = DarkGreen,
    focusedLabelColor = Color.Black,
    unfocusedLabelColor = Color.Black,
    cursorColor = Color.Black
)

/**
 * Shows only translations for the receiving person. The sender's original language is
 * deliberately omitted because it remains in the sender's input box.
 */
@Composable
private fun SplitResult(
    entry: HistoryEntry?,
    source: Lang,
    counterpartyReceives: Boolean,
    error: String,
    busy: Boolean
) {
    if (busy) Text("Translating…", color = YellowText, fontSize = 13.sp)
    if (error.isNotBlank()) Text(error, color = CardRed, fontSize = 13.sp)
    if (entry != null) {
        val showEnglish = source != Lang.EN && entry.en.isNotBlank()
        val showGerman = !counterpartyReceives && source != Lang.DE && entry.de.isNotBlank()
        val showMandarin = !source.isMandarin && entry.zh.isNotBlank()
        if (showEnglish || showGerman || showMandarin) {
            Column(
                Modifier.fillMaxWidth().background(Color.Black).padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (showEnglish) {
                    Text("ENGLISH", color = YellowText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(entry.en, color = Color.White, fontSize = 17.sp)
                }
                if (showGerman) {
                    Text("GERMAN", color = YellowText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(entry.de, color = Color.White, fontSize = 17.sp)
                }
                if (showMandarin) {
                    Text("简体中文 · Simplified", color = YellowText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(entry.zh, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("繁體中文 · Traditional", color = YellowText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(ChineseScriptConverter.toTraditional(entry.zh), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    if (entry.py.isNotBlank()) Text("Pinyin: ${entry.py}", color = PronGreen, fontSize = 15.sp)
                    if (entry.tr.isNotBlank()) Text("Turkish pronunciation: ${entry.tr}", color = PronGreen, fontSize = 14.sp)
                    if (entry.dePron.isNotBlank()) Text("German pronunciation: ${entry.dePron}", color = YellowText, fontSize = 14.sp)
                }
            }
        }
    }
}

/**
 * Two-sided conversation mode. Results are routed across the divider:
 * your input is displayed as translations on the counterparty side, and vice versa.
 */
@Composable
fun SplitTranslateView(s: AppState, scope: CoroutineScope) {
    var mandarinMenu by remember { mutableStateOf(false) }
    var lastYourRequest by remember { mutableStateOf("") }
    var lastCounterpartyRequest by remember { mutableStateOf("") }
    var counterpartyInputFocused by remember { mutableStateOf(false) }
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    // Debounced live translation on both sides; retry automatically after an in-flight request ends.
    LaunchedEffect(s.input, s.from, s.splitMode, s.busy) {
        val text = s.input.trim()
        val requestKey = "${s.from.name}:$text"
        if (s.splitMode && text.isNotEmpty() && requestKey != lastYourRequest) {
            delay(600)
            if (!s.busy && s.input.trim() == text && s.from.name + ":" + text == requestKey) {
                lastYourRequest = requestKey
                requestTranslation(s, scope)
            }
        }
    }
    LaunchedEffect(s.counterpartyInput, s.counterpartyFrom, s.splitMode, s.counterpartyBusy) {
        val text = s.counterpartyInput.trim()
        val requestKey = "${s.counterpartyFrom.name}:$text"
        if (s.splitMode && text.isNotEmpty() && requestKey != lastCounterpartyRequest) {
            delay(600)
            if (!s.counterpartyBusy && s.counterpartyInput.trim() == text &&
                s.counterpartyFrom.name + ":" + text == requestKey
            ) {
                lastCounterpartyRequest = requestKey
                requestTranslation(s, scope, counterparty = true)
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        // Counterparty side: rotated 180 degrees so the person opposite can use it naturally.
        Column(
            Modifier.weight(1f).fillMaxWidth().graphicsLayer { rotationZ = 180f }
                .background(MintBtn).verticalScroll(rememberScrollState()).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text("COUNTERPARTY", color = DarkGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FlagChip(Lang.EN, selected = s.counterpartyFrom == Lang.EN, modifier = Modifier.weight(1f)) {
                    s.counterpartyFrom = Lang.EN
                }
                Box(Modifier.weight(2f)) {
                    MintButton(
                        if (s.counterpartyFrom == Lang.ZH_HANT) "繁體中文 · Traditional ▾"
                        else "简体中文 · Simplified ▾",
                        Modifier.fillMaxWidth()
                    ) { mandarinMenu = true }
                    DropdownMenu(expanded = mandarinMenu, onDismissRequest = { mandarinMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("简体中文 · Simplified") },
                            onClick = { s.counterpartyFrom = Lang.ZH; mandarinMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("繁體中文 · Traditional") },
                            onClick = { s.counterpartyFrom = Lang.ZH_HANT; mandarinMenu = false }
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                MintButton("Auto-detect") {
                    val detection = LanguageDetector.detect(s.counterpartyInput)
                    if (detection.language == Lang.EN || detection.language?.isMandarin == true) {
                        s.counterpartyFrom = detection.language
                        s.counterpartyError = ""
                    } else {
                        s.counterpartyError = "Counterparty input supports English, Simplified Chinese or Traditional Chinese only."
                    }
                }
            }
            OutlinedTextField(
                colors = splitInputColors(),
                value = s.counterpartyInput,
                onValueChange = { s.counterpartyInput = it },
                label = { Text("Counterparty text", fontWeight = FontWeight.Bold) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth().onFocusChanged { counterpartyInputFocused = it.isFocused },
            )
            if (counterpartyInputFocused && imeVisible) {
                Text(
                    "Upper keyboard test: this is your Android system keyboard. If your keyboard offers a Floating option, try it from the keyboard toolbar. myMandarin cannot force the system keyboard to rotate 180°; its orientation is controlled by Android and the keyboard app.",
                    color = DarkGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (s.counterpartyFrom.isMandarin && s.counterpartyInput.isNotBlank()) {
                val py = toPinyin(ChineseScriptConverter.toSimplified(s.counterpartyInput))
                Text("Pinyin: $py", color = DarkGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Turkish pronunciation: ${PinyinPronunciation.turkish(py)}", color = DarkGreen, fontSize = 12.sp)
                Text("German pronunciation: ${PinyinPronunciation.german(py)}", color = DarkGreen, fontSize = 12.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Live translation · updates after 600 ms pause", color = DarkGreen, fontSize = 11.sp)
                MintButton("Clear") {
                    s.counterpartyInput = ""
                    lastCounterpartyRequest = ""
                    s.counterpartyResult = null
                    s.counterpartyError = ""
                }
            }
            // The counterparty receives translations of YOUR input here.
            SplitResult(s.result, s.from, true, s.error, s.busy)
        }

        Box(Modifier.fillMaxWidth().height(3.dp).background(DarkGreen))

        // Owner side: translations of the counterparty's input appear here.
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text("YOUR SIDE", color = YellowText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Lang.CORE_CHOICES.forEach { lang ->
                    FlagChip(lang, selected = s.from == lang, modifier = Modifier.weight(1f)) {
                        s.from = lang
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                MintButton("Auto-detect") {
                    val detection = LanguageDetector.detect(s.input)
                    if (detection.language != null) s.from = detection.language
                    s.error = detection.explanation
                }
            }
            OutlinedTextField(
                colors = splitInputColors(),
                value = s.input,
                onValueChange = { s.input = it },
                label = { Text("Your text", fontWeight = FontWeight.Bold) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 5
            )
            if (s.from.isMandarin && s.input.isNotBlank()) {
                val py = toPinyin(ChineseScriptConverter.toSimplified(s.input))
                Text("Pinyin: $py", color = YellowText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Turkish pronunciation: ${PinyinPronunciation.turkish(py)}", color = YellowText, fontSize = 12.sp)
                Text("German pronunciation: ${PinyinPronunciation.german(py)}", color = YellowText, fontSize = 12.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Live translation · updates after 600 ms pause", color = YellowText, fontSize = 11.sp)
                MintButton("Clear") {
                    s.input = ""
                    lastYourRequest = ""
                    s.result = null
                    s.error = ""
                }
                MintButton("Normal view") { s.splitMode = false }
            }
            SplitResult(s.counterpartyResult, s.counterpartyFrom, false, s.counterpartyError, s.counterpartyBusy)
        }
    }
}
