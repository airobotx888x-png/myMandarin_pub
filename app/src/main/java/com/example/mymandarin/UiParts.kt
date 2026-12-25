package com.example.mymandarin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val MintBtn = Color(0xFFA8E0C0)
val MintField = Color(0xFFDDF6E8)
val MintEdge = Color(0xFF1B8A55)
val DarkGreen = Color(0xFF0E5A36)
val InkGreen = Color(0xFF00331C)
val InkBlack = Color(0xFF0B0F0D)
val YellowText = Color(0xFFFFDE00)
val RedBox = Color(0xFF8B1A1A)
val CardRed = Color(0xFF5A0F05)
val DarkRedText = Color(0xFF8B1A1A)
val DotlessRed = Color(0xFFD00000)

/** Turkish pronunciation: every dotless ı is shown bold red. */
fun turkishAnnotated(text: String): AnnotatedString = buildAnnotatedString {
    text.forEach { ch ->
        if (ch == 'ı') {
            withStyle(SpanStyle(color = DotlessRed, fontWeight = FontWeight.Bold)) { append(ch) }
        } else {
            append(ch)
        }
    }
}

/** "Label: value" with the value's dotless ı in bold red. */
fun withLabel(label: String, value: String): AnnotatedString = buildAnnotatedString {
    append("$label: ")
    append(turkishAnnotated(value))
}

fun langName(l: Lang): String = when (l) {
    Lang.DE -> "German"
    Lang.EN -> "English"
    Lang.ZH -> "Mandarin · 简体"
    Lang.ZH_HANT -> "Mandarin · 繁體"
    Lang.YUE -> "Cantonese · 粵語"
}

/** Mint button with black text. */
@Composable
fun MintButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MintBtn)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = InkBlack, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

/** Destructive action button: red in every theme, with high-contrast white text. */
@Composable
fun DangerButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier = modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xFFB3261E)).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

/** Selectable item: mint when not selected, dark green with yellow text when selected. */
@Composable
fun SelPill(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) DarkGreen else MintBtn)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (selected) YellowText else InkBlack,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

/** Black block that holds a row of selections. */
@Composable
fun BlackBlock(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(InkBlack)
            .padding(6.dp)
    ) { content() }
}

/** Round lips button: opens the pronunciation help. */
@Composable
fun LipsButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Color(0xFF0E2A21))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(22.dp)) {
            drawOval(
                color = MintBtn,
                topLeft = Offset(0f, size.height * 0.2f),
                size = Size(size.width, size.height * 0.6f),
                style = Stroke(width = 3f)
            )
            drawLine(
                color = MintBtn,
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 3f
            )
        }
    }
}

/** Dark green tag with yellow text, e.g. "Home · Translate". */
@Composable
fun GreenTag(text: String, textColor: Color = YellowText) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(DarkGreen)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(text, color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

/** Red back bar: yellow Back button and a dark green path label. */
@Composable
fun BackRow(label: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1B8A55))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(RedBox)
                .clickable(onClick = onBack)
                .padding(horizontal = 16.dp, vertical = 9.dp)
        ) {
            Text("← Back", color = YellowText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(DarkGreen)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

/** Flag chip: the flag is the background, the selected one is dark green. */
@Composable
fun FlagChip(lang: Lang, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(50))
            .border(2.dp, Color.White, RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) { drawFlag(lang) }
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(if (selected) DarkGreen.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.35f))
        )
        Text(
            lang.shortLabel,
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 4.dp),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            maxLines = 1
        )
    }
}

private fun DrawScope.drawFlag(lang: Lang) {
    val w = size.width
    val h = size.height
    when (lang) {
        Lang.DE -> {
            drawRect(Color.Black, Offset.Zero, Size(w, h / 3f))
            drawRect(Color(0xFFDD0000), Offset(0f, h / 3f), Size(w, h / 3f))
            drawRect(Color(0xFFFFCE00), Offset(0f, 2 * h / 3f), Size(w, h / 3f))
        }
        Lang.EN -> {
            drawRect(Color(0xFF012169))
            drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = h * 0.25f)
            drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = h * 0.25f)
            drawLine(Color(0xFFC8102E), Offset(0f, 0f), Offset(w, h), strokeWidth = h * 0.1f)
            drawLine(Color(0xFFC8102E), Offset(w, 0f), Offset(0f, h), strokeWidth = h * 0.1f)
            drawLine(Color.White, Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = h * 0.3f)
            drawLine(Color.White, Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = h * 0.3f)
            drawLine(Color(0xFFC8102E), Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = h * 0.18f)
            drawLine(Color(0xFFC8102E), Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = h * 0.18f)
        }
        Lang.ZH, Lang.ZH_HANT -> {
            drawRect(Color(0xFFDE2910))
            drawCircle(Color(0xFFFFDE00), radius = h * 0.12f, center = Offset(w * 0.15f, h * 0.2f))
        }
        Lang.YUE -> {
            // Hong Kong flag: red field and a simple white bauhinia marker.
            drawRect(Color(0xFFDE2910))
            drawCircle(Color.White, radius = h * 0.17f, center = Offset(w * 0.5f, h * 0.5f))
            drawCircle(Color(0xFFDE2910), radius = h * 0.075f, center = Offset(w * 0.5f, h * 0.5f))
        }
    }
}

/** Dashed dark green divider. */
@Composable
fun DashedDivider() {
    Canvas(modifier = Modifier.fillMaxWidth().height(6.dp)) {
        drawLine(
            color = DarkGreen,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f))
        )
    }
}

/** A question shown as a red pop-up with Accept and Deny; optionally with a text field. */
class Ask(
    val message: String,
    val withInput: Boolean = false,
    val initial: String = "",
    val onAccept: (String) -> Unit
)

@Composable
fun AskOverlay(ask: Ask, onClose: () -> Unit) {
    var text by remember(ask) { mutableStateOf(ask.initial) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA000000))
            .clickable(enabled = false) { },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(16.dp))
                .background(RedBox)
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Text("ⓘ", color = YellowText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                Text(ask.message, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            if (ask.withInput) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    colors = appInputColors(),
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. shopping clothes") }
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                MintButton("Deny") { onClose() }
                Spacer(Modifier.width(10.dp))
                DangerButton("Apply / Confirm") {
                    ask.onAccept(text)
                    onClose()
                }
            }
        }
    }
}
