package com.example.mymandarin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
 * Split-screen translate. Top half: the counterpart's view, turned upside down, with English and
 * Chinese characters. Bottom half: mint entry box, then Chinese characters, pinyin, Turkish
 * pronunciation (per the Help setting) and German pronunciation. Alternative to the normal Translate view.
 */
@Composable
fun SplitTranslateView(s: AppState, scope: CoroutineScope) {
    val r = s.result
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top half: counterpart, turned upside down. English and Chinese characters.
        Column(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { rotationZ = 180f }
                .background(MintBtn)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = r?.en.orEmpty().ifBlank { "…" }, color = DarkGreen, fontSize = 18.sp)
            Text(
                text = r?.zh.orEmpty().ifBlank { "…" },
                color = CardRed,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Bottom half: mint entry box with black text.
        OutlinedTextField(
            colors = splitInputColors(),
            value = s.input,
            onValueChange = { s.input = it },
            label = { Text("Your text", fontWeight = FontWeight.Bold) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

        // Bottom output: Chinese characters, pinyin, Turkish pronunciation, German pronunciation (per the Help setting).
        if (r != null) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Color.Black)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = r.zh.ifBlank { "…" },
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                if (r.py.isNotBlank()) Text(text = r.py, color = PronGreen, fontSize = 16.sp)
                if (r.tr.isNotBlank()) Text(text = "Turkish: ${r.tr}", color = PronGreen, fontSize = 16.sp)
                if (r.dePron.isNotBlank()) Text(text = "German: ${r.dePron}", color = YellowText, fontSize = 16.sp)
            }
        }
    }
}
