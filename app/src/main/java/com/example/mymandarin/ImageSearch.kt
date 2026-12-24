package com.example.mymandarin

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Ein Bildtreffer mit Quelle und Urheberangabe. */
data class ImageHit(
    val source: String,
    val thumbUrl: String,
    val pageUrl: String,
    val credit: String
)

/** Bildsuche bei Wikimedia Commons (ohne Schlüssel) und Pixabay (mit Schlüssel). */
object ImageSearch {
    private const val USER_AGENT = "UebersetzerApp/1.0 (persoenliche Android-App)"

    private fun get(url: String): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.setRequestProperty("User-Agent", USER_AGENT)
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Image search failed (HTTP $code).")
            }
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun stripHtml(text: String): String =
        text.replace(Regex("<[^>]*>"), "").trim()

    fun wikimedia(query: String, limit: Int = 4): List<ImageHit> {
        val q = URLEncoder.encode(query, "UTF-8")
        val url = "https://commons.wikimedia.org/w/api.php?action=query&format=json" +
            "&generator=search&gsrsearch=$q&gsrnamespace=6&gsrlimit=$limit" +
            "&prop=imageinfo&iiprop=url|extmetadata&iiurlwidth=400"
        val pages = JSONObject(get(url)).optJSONObject("query")?.optJSONObject("pages")
            ?: return emptyList()

        val indexed = mutableListOf<Pair<Int, ImageHit>>()
        val keys = pages.keys()
        while (keys.hasNext()) {
            val page = pages.getJSONObject(keys.next())
            val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
            val meta = info.optJSONObject("extmetadata")
            val artist = stripHtml(meta?.optJSONObject("Artist")?.optString("value", "") ?: "")
            val license = meta?.optJSONObject("LicenseShortName")?.optString("value", "") ?: ""
            val hit = ImageHit(
                source = "Wikimedia Commons",
                thumbUrl = info.optString("thumburl", info.optString("url")),
                pageUrl = info.optString("descriptionurl"),
                credit = listOf(artist, license).filter { it.isNotBlank() }.joinToString(" · ")
            )
            indexed += page.optInt("index", 0) to hit
        }
        return indexed.sortedBy { it.first }.map { it.second }
    }

    fun pixabay(query: String, apiKey: String, limit: Int = 4): List<ImageHit> {
        val q = URLEncoder.encode(query, "UTF-8")
        val url = "https://pixabay.com/api/?key=$apiKey&q=$q&image_type=photo" +
            "&per_page=$limit&safesearch=true"
        val hits = JSONObject(get(url)).optJSONArray("hits") ?: return emptyList()
        return (0 until hits.length()).map { i ->
            val h = hits.getJSONObject(i)
            ImageHit(
                source = "Pixabay",
                thumbUrl = h.getString("webformatURL"),
                pageUrl = h.getString("pageURL"),
                credit = "Photo: " + h.optString("user", "unknown")
            )
        }
    }
}
