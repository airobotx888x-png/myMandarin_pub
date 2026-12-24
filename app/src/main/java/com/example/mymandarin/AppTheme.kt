package com.example.mymandarin

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * App-Themes. Jedes Theme hat eine Hintergrundfarbe; alle Vordergrundfarben
 * (Text, Symbole, Knöpfe) werden so gewählt, dass sie darauf lesbar sind.
 */
enum class AppTheme(val label: String) {
    CHINA_FLAG("China Red"),
    BLACK("Black"),
    EMERALD("Green"),
    PETROL("Blue");

    fun colors(): ColorScheme = when (this) {
        // Hintergrund = Themenfarbe. Karten sind dunkel, Text und Knöpfe darauf sind hell.
        CHINA_FLAG -> palette(
            background = 0xFFB8200C, card = 0xFF5A0F05, text = 0xFFFFFFFF, accent = 0xFFFFDE00,
            onAccent = 0xFF5A0F05, chip = 0xFF8B1A1A
        )
        BLACK -> palette(
            background = 0xFF000000, card = 0xFF1A1A1A, text = 0xFFF2F2F2, accent = 0xFFF2F2F2,
            onAccent = 0xFF000000, chip = 0xFF2B2B2B
        )
        EMERALD -> palette(
            background = 0xFF187A4B, card = 0xFF00331C, text = 0xFFFFFFFF, accent = 0xFFFFFFFF,
            onAccent = 0xFF00331C, chip = 0xFF0E5A36
        )
        PETROL -> palette(
            background = 0xFF00606B, card = 0xFF003B42, text = 0xFFFFFFFF, accent = 0xFFBFF3F8,
            onAccent = 0xFF003B42, chip = 0xFF004C55
        )
    }

    private fun palette(
        background: Long, card: Long, text: Long, accent: Long, onAccent: Long, chip: Long
    ): ColorScheme {
        val bg = Color(background)
        val cardColor = Color(card)
        val txt = Color(text)
        return darkColorScheme(
            background = bg,
            onBackground = txt,
            surface = cardColor,
            onSurface = txt,
            surfaceVariant = cardColor,
            onSurfaceVariant = txt,
            surfaceContainerLowest = cardColor,
            surfaceContainerLow = cardColor,
            surfaceContainer = cardColor,
            surfaceContainerHigh = cardColor,
            surfaceContainerHighest = cardColor,
            primary = Color(accent),
            onPrimary = Color(onAccent),
            secondaryContainer = Color(chip),
            onSecondaryContainer = Color(accent),
            outline = Color(accent)
        )
    }

}

/** Eingabefelder hellgrün, Text dunkelgrün. Gilt in allen Themes. */
@Composable
fun appInputColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.Black,
    unfocusedTextColor = Color.Black,
    focusedPlaceholderColor = Color.Black,
    unfocusedPlaceholderColor = Color.Black,
    focusedSupportingTextColor = Color.Black,
    unfocusedSupportingTextColor = Color.Black,
    focusedContainerColor = Color(0xFFDDF6E8),
    unfocusedContainerColor = Color(0xFFDDF6E8),
    disabledContainerColor = Color(0xFFEEF8F2),
    focusedBorderColor = Color(0xFF0E5A36),
    unfocusedBorderColor = Color(0xFF1B8A55),
    focusedLabelColor = Color.Black,
    unfocusedLabelColor = Color.Black,
    cursorColor = Color(0xFF0E5A36)
)
