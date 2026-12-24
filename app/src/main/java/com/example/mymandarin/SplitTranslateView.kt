package com.example.mymandarin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope

/** Pronunciation details are shown in both independently translated halves. */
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

@Composable
private fun SplitResult(entry: HistoryEntry?, error: String, busy: Boolean) {
    if (busy) Text("Translating…", color = YellowText, fontSize = 13.sp)
    if (error.isNotBlank()) Text(error, color = CardRed, fontSize = 13.sp)
    if (entry != null) {
        Column(
            Modifier.fillMaxWidth().background(Color.Black).padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text("EN: ${entry.en}", color = Color.White, fontSize = 15.sp)
            Text("GER: ${entry.de}", color = Color.White, fontSize = 15.sp)
            Text(entry.zh.ifBlank { "…" }, color = YellowText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            if (entry.py.isNotBlank()) Text(entry.py, color = PronGreen, fontSize = 15.sp)
            if (entry.tr.isNotBlank()) Text("TR: ${entry.tr}", color = PronGreen, fontSize = 15.sp)
            if (entry.dePron.isNotBlank()) Text("GER pronunciation: ${entry.dePron}", color = YellowText, fontSize = 15.sp)
        }
    }
}

/**
 * Two-sided conversation mode. The top half is rotated for the counterpart sitting opposite;
 * each side has its own source language, input, auto-detect, translate, clear and pronunciation output.
 */
@Composable
fun SplitTranslateView(s: AppState, scope: CoroutineScope) {
    Column(Modifier.fillMaxSize()) {
        // Counterparty side: rotated 180 degrees so the person opposite can use it naturally.
        Column(
            Modifier.weight(1f).fillMaxWidth().graphicsLayer { rotationZ = 180f }
                .background(MintBtn).verticalScroll(rememberScrollState()).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text("COUNTERPARTY", color = DarkGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Lang.CORE_CHOICES.forEach { lang ->
                    FlagChip(lang, selected = s.counterpartyFrom == lang, modifier = Modifier.weight(1f)) {
                        s.counterpartyFrom = lang
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                MintButton("Auto-detect") {
                    val detection = LanguageDetector.detect(s.counterpartyInput)
                    if (detection.language != null) s.counterpartyFrom = detection.language
                    s.counterpartyError = detection.explanation
                }
            }
            OutlinedTextField(
                colors = splitInputColors(),
                value = s.counterpartyInput,
                onValueChange = { s.counterpartyInput = it },
                label = { Text("Counterparty text", fontWeight = FontWeight.Bold) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 5
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MintButton(if (s.counterpartyBusy) "…" else "Translate") {
                    translateCounterpartyNow(s, scope)
                }
                MintButton("Clear") {
                    s.counterpartyInput = ""
                    s.counterpartyResult = null
                    s.counterpartyError = ""
                }
            }
            SplitResult(s.counterpartyResult, s.counterpartyError, s.counterpartyBusy)
        }

        Box(Modifier.fillMaxWidth().height(3.dp).background(DarkGreen))

        // Owner side: same controls, independently managed state.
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
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MintButton(if (s.busy) "…" else "Translate") {
                    translateNow(s, scope)
                }
                MintButton("Clear") {
                    s.input = ""
                    s.result = null
                    s.error = ""
                }
                MintButton("Normal view") { s.splitMode = false }
            }
            SplitResult(s.result, s.error, s.busy)
        }
    }
}
