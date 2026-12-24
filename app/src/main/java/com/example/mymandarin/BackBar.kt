package com.example.mymandarin

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Zurück-Knopf: dunkelrot mit gelber Schrift. Bleibt beim Scrollen oben sichtbar. */
@Composable
fun BackBar(onBack: () -> Unit) {
    Button(
        onClick = onBack,
        modifier = Modifier.padding(bottom = 4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF8B1A1A),
            contentColor = Color(0xFFFFDE00)
        )
    ) { Text("← Back") }
}
