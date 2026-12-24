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

/** Light green for pronunciation lines on the black result block. */
private val PronGreen = Color(0xFF9BD9B5)

/** Mint entry box with black text. */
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
 * Split-screen translate, exactly 50/50 with a divider. Top half: the counterpart's view, turned upside down,
 * with English and Chinese characters. Bottom half: mint entry box, buttons, then Chinese characters, pinyin,
 * Turkish and German pronunciation (per the Help setting). Alternative to the normal Translate view.
 */
@Composable
fun SplitTranslateView(s: AppState, scope: CoroutineScope) {
    val r = s.result
    Column(Modifier.fillMaxSize()) {
        // Top half (50%): counterpart, turned upside down. Compact, scrollable if long.
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .graphicsLayer { rotationZ = 180f }
                .background(MintBtn)
                .verticalScroll(rememberScrollState())
                .padding(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = "EN: ${r?.en.orEmpty().ifBlank { "…" }}", color = DarkGreen, fontSize = 16.sp)
                Text(
                    text = r?.zh.orEmpty().ifBlank { "…" },
                    color = CardRed,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Divider between the two halves.
        Box(Modifier.fillMaxWidth().height(3.dp).background(DarkGreen))

        // Bottom half (50%): input, buttons, result. Scrolls when the result is long.
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                colors = splitInputColors(),
                value = s.input,
                onValueChange = { s.input = it },
                label = { Text("Your text", fontWeight = FontWeight.Bold) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 10
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MintButton("Translate") { translateNow(s, scope) }
                MintButton("Clear") {
                    s.input = ""
                    s.result = null
                    s.error = ""
                }
                MintButton("Normal view") { s.splitMode = false }
            }
            if (s.error.isNotBlank()) {
                Text(text = s.error, color = CardRed)
            }
            if (r != null) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Color.Black)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = r.zh.ifBlank { "…" },
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (r.py.isNotBlank()) Text(text = r.py, color = PronGreen, fontSize = 15.sp)
                    if (r.tr.isNotBlank()) Text(text = "TR: ${r.tr}", color = PronGreen, fontSize = 15.sp)
                    if (r.dePron.isNotBlank()) Text(text = "GER: ${r.dePron}", color = YellowText, fontSize = 15.sp)
                }
            }
        }
    }
}
