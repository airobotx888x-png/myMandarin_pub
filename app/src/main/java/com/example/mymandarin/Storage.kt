package com.example.mymandarin

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Ein Übersetzungseintrag. Die neuen Felder haben Standardwerte,
 * damit alte Aufrufe weiter funktionieren.
 */
data class HistoryEntry(
    val source: String,
    val result: String,
    val from: Lang,
    val to: Lang,
    val time: Long = 0L,
    val en: String = "",
    val de: String = "",
    val zh: String = "",
    val py: String = "",
    val tr: String = "",
    val dePron: String = "",
    val yue: String = "",
    val jyutping: String = ""
)

/** Speichert Verlauf, Favoriten und Fotoauswahl lokal auf dem Gerät. Settings use DataStore. */
object Storage {
    private const val PREFS = "mymandarin"
    private const val KEY_HISTORY = "history"
    private const val KEY_FAVORITES = "favorites"
    private const val KEY_PHOTOS = "photo_choice"
    private const val MAX_HISTORY = 50

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun loadHistory(c: Context): List<HistoryEntry> {
        val raw = prefs(c).getString(KEY_HISTORY, "[]") ?: "[]"
        val arr = JSONArray(raw)
        return (0 until arr.length()).map { i -> historyFromJson(arr.getJSONObject(i)) }
    }

    /** Fügt einen Eintrag vorne an und gibt den aktualisierten Verlauf zurück. */
    fun addHistory(c: Context, entry: HistoryEntry): List<HistoryEntry> {
        val list = (listOf(entry) + loadHistory(c)).take(MAX_HISTORY)
        val arr = JSONArray()
        list.forEach { arr.put(historyToJson(it)) }
        prefs(c).edit().putString(KEY_HISTORY, arr.toString()).apply()
        return list
    }

    /** Gewähltes Foto je deutschem Wort. */
    fun loadPhotos(c: Context): Map<String, String> {
        val raw = prefs(c).getString(KEY_PHOTOS, "{}") ?: "{}"
        val o = JSONObject(raw)
        return o.keys().asSequence().associateWith { o.getString(it) }
    }

    fun savePhotos(c: Context, photos: Map<String, String>) {
        val o = JSONObject()
        photos.forEach { (k, v) -> o.put(k, v) }
        prefs(c).edit().putString(KEY_PHOTOS, o.toString()).apply()
    }

    /** Eindeutiger Schlüssel eines Verlaufseintrags (Zeit + Quelltext). */
    fun historyKey(e: HistoryEntry): String = "${e.time}|${e.source}"

    /** Entfernt die Einträge mit den gegebenen Schlüsseln und gibt den Rest zurück. */
    fun removeHistory(c: Context, keys: Set<String>): List<HistoryEntry> {
        val left = loadHistory(c).filterNot { historyKey(it) in keys }
        val arr = JSONArray()
        left.forEach { arr.put(historyToJson(it)) }
        prefs(c).edit().putString(KEY_HISTORY, arr.toString()).apply()
        return left
    }

    fun clearHistory(c: Context) {
        prefs(c).edit().remove(KEY_HISTORY).apply()
    }

    fun loadFavorites(c: Context): List<FavoriteList> {
        val raw = prefs(c).getString(KEY_FAVORITES, "[]") ?: "[]"
        val arr = JSONArray(raw)
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val items = o.getJSONArray("e")
            FavoriteList(
                name = o.getString("n"),
                entries = (0 until items.length()).map { j -> historyFromJson(items.getJSONObject(j)) }
            )
        }
    }

    fun saveFavorites(c: Context, lists: List<FavoriteList>) {
        val arr = JSONArray()
        lists.forEach { list ->
            val items = JSONArray()
            list.entries.forEach { items.put(historyToJson(it)) }
            arr.put(JSONObject().put("n", list.name).put("e", items))
        }
        prefs(c).edit().putString(KEY_FAVORITES, arr.toString()).apply()
    }

    /** Export: alle Favoritenlisten als JSON-Text. */
    fun favoritesToText(lists: List<FavoriteList>): String {
        val arr = JSONArray()
        lists.forEach { list ->
            val items = JSONArray()
            list.entries.forEach { items.put(historyToJson(it)) }
            arr.put(JSONObject().put("n", list.name).put("e", items))
        }
        return arr.toString(2)
    }

    /** Import: liest JSON-Text und gibt die Listen zurück; wirft bei ungültigem Text eine Exception. */
    fun favoritesFromText(text: String): List<FavoriteList> {
        val arr = JSONArray(text.trim())
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val items = o.getJSONArray("e")
            FavoriteList(
                name = o.getString("n"),
                entries = (0 until items.length()).map { j -> historyFromJson(items.getJSONObject(j)) }
            )
        }
    }

    private fun historyToJson(e: HistoryEntry): JSONObject = JSONObject()
        .put("s", e.source)
        .put("r", e.result)
        .put("f", e.from.name)
        .put("t", e.to.name)
        .put("ts", e.time)
        .put("en", e.en)
        .put("de", e.de)
        .put("zh", e.zh)
        .put("py", e.py)
        .put("tr", e.tr)
        .put("dp", e.dePron)
        .put("yue", e.yue)
        .put("jy", e.jyutping)

    private fun historyFromJson(o: JSONObject): HistoryEntry = HistoryEntry(
        source = o.getString("s"),
        result = o.getString("r"),
        from = Lang.valueOf(o.getString("f")),
        to = Lang.valueOf(o.getString("t")),
        time = o.optLong("ts", 0L),
        en = o.optString("en", ""),
        de = o.optString("de", ""),
        zh = o.optString("zh", ""),
        py = o.optString("py", ""),
        tr = o.optString("tr", ""),
        dePron = o.optString("dp", ""),
        yue = o.optString("yue", ""),
        jyutping = o.optString("jy", "")
    )
}

/** Eine benannte Favoritenliste, z. B. „einkaufen Supermarkt“. */
data class FavoriteList(
    val name: String,
    val entries: List<HistoryEntry>
)
