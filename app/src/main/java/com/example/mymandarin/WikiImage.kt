package com.example.mymandarin

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Sucht ein Foto zu einem englischen Wort auf Wikimedia Commons. */
object WikiImages {
    suspend fun thumbUrl(term: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val q = URLEncoder.encode("$term filetype:bitmap", "UTF-8")
            val api = "https://commons.wikimedia.org/w/api.php?action=query&generator=search" +
                "&gsrnamespace=6&gsrlimit=1&gsrsearch=$q&prop=imageinfo&iiprop=url" +
                "&iiurlwidth=480&format=json&formatversion=2&origin=*"
            val conn = URL(api).openConnection() as HttpURLConnection
            try {
                conn.setRequestProperty("User-Agent", "myMANDARIN/1.0 (https://github.com/airobotx888x-png/mymandarin; Android app)")
                conn.connectTimeout = 10_000
                conn.readTimeout = 15_000
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                JSONObject(body)
                    .optJSONObject("query")
                    ?.optJSONArray("pages")
                    ?.optJSONObject(0)
                    ?.optJSONArray("imageinfo")
                    ?.optJSONObject(0)
                    ?.optString("thumburl")
                    ?.takeIf { it.isNotBlank() }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }
}

/** Mehrere Fotos zu einem Suchbegriff (Wikimedia Commons). */
suspend fun thumbUrls(term: String, count: Int = 2, width: Int = 320): List<String> = withContext(Dispatchers.IO) {
    runCatching {
        val q = URLEncoder.encode("$term filetype:bitmap", "UTF-8")
        val api = "https://commons.wikimedia.org/w/api.php?action=query&generator=search" +
            "&gsrnamespace=6&gsrlimit=$count&gsrsearch=$q&prop=imageinfo&iiprop=url" +
            "&iiurlwidth=$width&format=json&formatversion=2&origin=*"
        val conn = URL(api).openConnection() as HttpURLConnection
        try {
            conn.setRequestProperty("User-Agent", "myMANDARIN/1.0 (https://github.com/airobotx888x-png/mymandarin; Android app)")
            conn.connectTimeout = 10_000
            conn.readTimeout = 15_000
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val pages = JSONObject(body).optJSONObject("query")?.optJSONArray("pages")
            if (pages == null) {
                emptyList<String>()
            } else {
                (0 until pages.length()).mapNotNull { i ->
                    pages.optJSONObject(i)
                        ?.optJSONArray("imageinfo")
                        ?.optJSONObject(0)
                        ?.optString("thumburl")
                        ?.takeIf { it.isNotBlank() }
                }
            }
        } finally {
            conn.disconnect()
        }
    }.getOrDefault(emptyList())
}

/** Zustand des Wortfotos: lädt, gefunden oder nichts gefunden. */
sealed class PhotoState {
    object Loading : PhotoState()
    class Found(val url: String) : PhotoState()
    object None : PhotoState()
}

/** Zeigt das Foto zum Wort. Während der Suche steht „Loading photo…“, ohne Treffer „No photo found“. */
@Composable
fun WordImage(term: String) {
    val state by produceState<PhotoState>(initialValue = PhotoState.Loading, key1 = term) {
        val url = WikiImages.thumbUrl(term)
        value = if (url != null) PhotoState.Found(url) else PhotoState.None
    }
    when (val st = state) {
        is PhotoState.Loading -> Text("Loading photo…", color = InkBlack, fontSize = 12.sp)
        is PhotoState.None -> Text("No photo found for \"$term\"", color = InkBlack, fontSize = 12.sp)
        is PhotoState.Found -> SubcomposeAsyncImage(
            model = st.url,
            contentDescription = term,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(10.dp)),
            loading = { Text("Loading photo…", color = InkBlack, fontSize = 12.sp) },
            error = { Text("Photo could not be loaded for \"$term\"", color = InkBlack, fontSize = 12.sp) }
        )
    }
}

/** Kleines Foto zu einer Kategorie (56 dp). */
@Composable
fun CategoryThumb(term: String) {
    val url by produceState<String?>(initialValue = null, key1 = term) {
        value = WikiImages.thumbUrl(term)
    }
    url?.let {
        AsyncImage(
            model = it,
            contentDescription = term,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(10.dp))
        )
    }
}

/** Zwei Beispielfotos mit Häkchen; angehakt = dieses Foto wird für das Wort benutzt. */
@Composable
fun PhotoPicker(term: String, chosen: String?, onChoose: (String) -> Unit) {
    val candidates by produceState<List<String>?>(initialValue = null, key1 = term) {
        value = thumbUrls(term, 2)
    }
    val list = candidates
    when {
        list == null -> Text("Loading photos…", color = InkBlack, fontSize = 12.sp)
        list.isEmpty() -> Text("No photos found for \"$term\"", color = InkBlack, fontSize = 12.sp)
        else -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            list.forEach { url ->
                val index = list.indexOf(url)
                val isChecked = chosen == url || (chosen.isNullOrEmpty() && index == 1)
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SubcomposeAsyncImage(
                        model = url,
                        contentDescription = term,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        loading = { Text("…", color = InkBlack, fontSize = 12.sp) },
                        error = { Text("Could not load", color = InkBlack, fontSize = 12.sp) }
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { checked -> onChoose(if (checked) url else "") }
                        )
                        Text("Use", color = InkBlack, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

/** Zwei Fotos je Frucht nebeneinander: aus dem Netz, sonst die mitgelieferten Dateien. */
@Composable
private fun FruitSlot(url: String, localFile: String, en: String, modifier: Modifier) {
    if (url.isEmpty()) {
        AsyncImage(
            model = "file:///android_asset/fruit/$localFile",
            contentDescription = en,
            contentScale = ContentScale.Fit,
            modifier = modifier.height(150.dp).clip(RoundedCornerShape(10.dp))
        )
    } else {
        SubcomposeAsyncImage(
            model = url,
            contentDescription = en,
            contentScale = ContentScale.Fit,
            modifier = modifier.height(150.dp).clip(RoundedCornerShape(10.dp)),
            loading = { },
            error = {
                AsyncImage(
                    model = "file:///android_asset/fruit/$localFile",
                    contentDescription = en,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        )
    }
}

/** Fruchtfotos (zwei nebeneinander) unter dem Text. */
@Composable
fun FruitPhoto(en: String) {
    val name = en.substringBefore('/').trim().replace(' ', '_')
    val urls by produceState<List<String>?>(initialValue = null, key1 = en) {
        val q = if (en.contains("fruit", ignoreCase = true)) en else "$en fruit"
        value = runCatching { thumbUrls(q, 2, 640) }.getOrDefault(emptyList())
    }
    val list = urls
    if (list == null) {
        Text("Loading photos…", color = InkBlack, fontSize = 12.sp)
    } else {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 0..1) {
                FruitSlot(
                    url = list.getOrElse(i) { "" },
                    localFile = "${name}_${i + 1}.jpg",
                    en = en,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Ein Fruchtfoto (rechts neben dem Text): aus dem Netz, sonst das mitgelieferte _1-Foto. */
@Composable
fun FruitThumb(en: String, modifier: Modifier) {
    val name = en.substringBefore('/').trim().replace(' ', '_')
    val url by produceState<String?>(initialValue = null, key1 = en) {
        val q = if (en.contains("fruit", ignoreCase = true)) en else "$en fruit"
        value = runCatching { thumbUrls(q, 1, 640).firstOrNull() }.getOrNull() ?: ""
    }
    val u = url
    if (u == null) {
        Text("Loading…", color = InkBlack, fontSize = 12.sp)
    } else {
        FruitSlot(url = u, localFile = "${name}_1.jpg", en = en, modifier = modifier)
    }
}
