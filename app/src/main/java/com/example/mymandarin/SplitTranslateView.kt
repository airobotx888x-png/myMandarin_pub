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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope

/** Light green for pronunciation lines on the dark block. */
private val PronGreen = Color(0xFF9BD9B5)

/**
 * Split-screen translate: the top half is the counterpart's view, turned upside down,
 * and the bottom half is the user's own input and result. Alternative to the normal Translate view.
 */
@Composable
fun SplitTranslateView(s: AppState, scope: CoroutineScope) {
    val r = s.result
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top half: counterpart, turned upside down. Chinese characters dark red, pinyin dark green.
        Column(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { rotationZ = 180f }
                .background(MintBtn)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = r?.zh.orEmpty().ifBlank { "…" },
                color = CardRed,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(text = r?.py.orEmpty(), color = DarkGreen, fontSize = 16.sp)
        }

        // Bottom half: the user's input and results.
        OutlinedTextField(
            colors = appInputColors(),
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
        if (r != null) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = "English: ${r.en}", color = YellowText, fontSize = 18.sp)
                Text(text = "German: ${r.de}", color = YellowText, fontSize = 18.sp)
                if (r.tr.isNotBlank()) Text(text = r.tr, color = PronGreen, fontSize = 16.sp)
            }
        }
    }
}
