package com.example.mymandarin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class Pron(val symbol: String, val hint: String)

private val tones = listOf(
    Pron("ā", "1st tone: high and level"),
    Pron("á", "2nd tone: rising, like a questioning “Huh?”"),
    Pron("ǎ", "3rd tone: low, first falling, then briefly rising"),
    Pron("à", "4th tone: short and sharp falling, like a “No!”"),
    Pron("a", "Neutral tone: short and light")
)

// Initials. Compared with Turkish (tr) and German (de).
private val initials = listOf(
    Pron("b", "unaspirated, similar to Turkish p (pak). German: “p” in “Sport”"),
    Pron("p", "strongly aspirated, like German “p” in “Post”. Turkish p is unaspirated, so it sounds more like b"),
    Pron("m", "like “m” (de and tr)"),
    Pron("f", "like “f” (de and tr)"),
    Pron("d", "unaspirated, similar to Turkish t (tat). German: “t” in “Stadt”"),
    Pron("t", "aspirated, like German “t” in “Tag”. Turkish t is unaspirated, so it sounds more like d"),
    Pron("n", "like “n” (de and tr)"),
    Pron("l", "like “l” (de and tr)"),
    Pron("g", "unaspirated, similar to Turkish k (kedi). German: “k” in “Skat”"),
    Pron("k", "aspirated, like German “k” in “Kind”. Turkish k, with a little more air"),
    Pron("h", "like “ch” in “Bach”, at the back of the throat. Not like Turkish h (hayat)"),
    Pron("j", "unaspirated, similar to Turkish c in “cam”, but voiceless (no humming)"),
    Pron("q", "strongly aspirated, similar to Turkish ç in “çay”, but with more air"),
    Pron("x", "similar to Turkish ş in “şapka”, but softer, tongue flat. German: “ich” sound with a hiss"),
    Pron("zh", "voiceless, unaspirated. Like Turkish ç in “çay”, but the tongue tip curled up and back"),
    Pron("ch", "voiceless, strongly aspirated. Like Turkish ç, but the tongue tip curled up and back"),
    Pron("sh", "voiceless. Like Turkish ş in “şapka”, but the tongue tip curled up and back"),
    Pron("r", "voiced. Like Turkish j (as in “Journal”), but the tongue tip curled up and back. Not like the rolled Turkish r"),
    Pron("z", "unaspirated, voiceless. Similar to “ds”. Not like Turkish z (zarf)"),
    Pron("c", "aspirated, similar to German “z” in “Zeit” (more like “ts”). Not like Turkish c in “cam”"),
    Pron("s", "like “s” in “Haus” (de and tr)")
)

// Finals
private val finals = listOf(
    Pron("a", "like “a” in “Vater” (de and tr: “ay” occurs with ai)"),
    Pron("o", "like Turkish o in “ok”, rounded"),
    Pron("e", "dull, similar to “ö” in “zwölf”, but lips not rounded. Turkish: similar to ı"),
    Pron("i", "like Turkish i in “bir” or German “ie” in “Biene”"),
    Pron("ı", "Dotless i. Write i after z, c, s, zh, ch, sh, r. Like Turkish ı in “kız”: a short, dull sound"),
    Pron("u", "like Turkish u in “su” (water) or German “u” in “Schuh”"),
    Pron("ü", "exactly like Turkish ü in “üç” (three). After j, q, x you write u but say ü"),
    Pron("ai", "like Turkish “ay” in “ay” (moon) or German “ai” in “Mai”"),
    Pron("ei", "like Turkish “ey” in “ey” or German “ei” in “Wein”"),
    Pron("ao", "like “au” in “Haus”. Turkish: au (approximately)"),
    Pron("ou", "like “o” in “so”. Turkish: ou (approximately)"),
    Pron("an / en / in / un", "like in Turkish and German, with a nasal n at the end"),
    Pron("ang / eng / ong", "nasal at the back of the palate: “ng” as in “Ding”, not like “n”. Turkish: ang, eng, ung (approximately)")
)

@Composable
fun HelpScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BackBar(onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
        Text("Pinyin pronunciation", style = MaterialTheme.typography.headlineSmall)
        Text(
            "These hints are approximations with German and Turkish examples. Some Chinese sounds do not exist in either language. It is best to also listen to the text-to-speech."
        )

        PronList("Tone marks", tones)
        PronList("Initials (consonants at the start of a syllable)", initials)
        PronList("Finals (vowels and endings)", finals)
        }
    }
}

@Composable
private fun PronList(title: String, items: List<Pron>) {
    Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
    items.forEach { p ->
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    p.symbol,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Text(
                p.hint,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 10.dp)
            )
        }
    }
}
