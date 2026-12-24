package com.example.mymandarin

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Only the genuinely key-free online provider is enabled. */
enum class Provider(val label: String, val needsKey: Boolean) {
    MYMEMORY("MyMemory · Free limited online", false),
    DEEPL("DeepL · free key (api-free)", true),
    OPENROUTER("OpenRouter · free key", true),
    GOOGLE("Google Cloud · key and billing", true)
}

object MyMemoryLanguageCodes {
    fun code(language: Lang): String = when (language) {
        Lang.DE -> "de"
        Lang.EN -> "en"
        Lang.ZH, Lang.ZH_HANT -> "zh-CN"
        Lang.YUE -> throw UnsupportedOperationException("Cantonese is not supported by the online provider adapter.")
    }
}

/**
 * Key-free MyMemory client. A conservative per-install budget is enforced.
 * It cannot coordinate other apps/devices sharing the same public IP.
 */
object MyMandarinTranslators {
    const val DAILY_CHARACTER_BUDGET = 4_500
    private const val PREFS = "mymandarin_translation_usage"
    private const val DAY_KEY = "day"
    private const val USED_KEY = "characters"
    const val GOOGLE_MONTHLY_CHARACTER_BUDGET = 500_000L
    private const val GOOGLE_MONTH_KEY = "google_month"
    private const val GOOGLE_USED_KEY = "google_characters"

    const val DEFAULT_OR_MODEL = "deepseek/deepseek-chat-v3:free"

    fun translate(
        context: Context,
        text: String,
        from: Lang,
        to: Lang,
        provider: Provider = Provider.MYMEMORY,
        apiKey: String = ""
    ): String {
        require(text.isNotBlank()) { "Enter text to translate." }
        require(from != to) { "Choose two different languages." }
        if (provider == Provider.DEEPL) {
            require(apiKey.isNotBlank()) { "Please enter a DeepL key in Menu first." }
            return DeepLClient.translate(text, from, to, apiKey)
        }
        if (provider == Provider.OPENROUTER) {
            return openRouter(text, from, to, apiKey, DEFAULT_OR_MODEL)
        }
        if (provider == Provider.GOOGLE) {
            require(apiKey.isNotBlank()) { "Please enter a Google Cloud key in Menu first." }
            reserveMonthlyGoogleBudget(context, text.length)
            return googleTranslate(text, from, to, apiKey)
        }
        reserveDailyBudget(context, text.length)
        val query = URLEncoder.encode(text, "UTF-8")
        val pair = URLEncoder.encode("${MyMemoryLanguageCodes.code(from)}|${MyMemoryLanguageCodes.code(to)}", "UTF-8")
        val connection = URL("https://api.mymemory.translated.net/get?q=$query&langpair=$pair")
            .openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 12_000
            connection.readTimeout = 25_000
            connection.setRequestProperty("Accept", "application/json")
            val http = connection.responseCode
            val stream = if (http in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (http !in 200..299) {
                throw IllegalStateException("MyMemory unavailable (HTTP $http). No paid fallback is enabled.")
            }
            val json = JSONObject(body)
            if (json.optInt("responseStatus", http) != 200) {
                throw IllegalStateException("Free MyMemory translation unavailable: ${json.optString("responseDetails", "daily quota may be exhausted")}")
            }
            val result = json.getJSONObject("responseData").optString("translatedText").trim()
            if (result.isBlank()) throw IllegalStateException("The free service returned an empty translation.")
            return result
        } finally {
            connection.disconnect()
        }
    }

    private fun openRouter(text: String, from: Lang, to: Lang, key: String, model: String): String {
        if (key.isBlank()) throw IllegalStateException("Please enter an OpenRouter key.")
        val chosenModel = model.trim().ifBlank { DEFAULT_OR_MODEL }
        val conn = URL("https://openrouter.ai/api/v1/chat/completions").openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Authorization", "Bearer $key")
            conn.setRequestProperty("Content-Type", "application/json")
            conn.connectTimeout = 15_000
            conn.readTimeout = 60_000
            conn.doOutput = true

            val system = "Du bist ein Übersetzer. Übersetze den Text von ${from.label} nach ${to.label}. " +
                "Antworte nur mit der Übersetzung, ohne Erklärung."
            val messages = JSONArray()
                .put(JSONObject().put("role", "system").put("content", system))
                .put(JSONObject().put("role", "user").put("content", text))
            val body = JSONObject().put("model", chosenModel).put("messages", messages)
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException(openRouterError(code))
            val raw = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            return JSONObject(raw)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
        } finally {
            conn.disconnect()
        }
    }

    private fun openRouterError(code: Int): String = when (code) {
        401 -> "OpenRouter key invalid (error 401)."
        402 -> "OpenRouter credit used up (error 402)."
        429 -> "Too many requests or free model busy (error 429). Wait a moment or choose another model."
        else -> "OpenRouter error (HTTP $code)."
    }

    /** Official Cloud Translation v2 call. The key goes in a header, not in the URL. */
    private fun googleTranslate(text: String, from: Lang, to: Lang, key: String): String {
        val conn = URL("https://translation.googleapis.com/language/translate/v2").openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conn.setRequestProperty("X-goog-api-key", key)
            conn.doOutput = true
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            val body = JSONObject()
                .put("q", text)
                .put("source", googleCode(from))
                .put("target", googleCode(to))
                .put("format", "text")
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val raw = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IllegalStateException("Google Translate error (HTTP $code).")
            return JSONObject(raw).getJSONObject("data").getJSONArray("translations")
                .getJSONObject(0).getString("translatedText")
        } finally {
            conn.disconnect()
        }
    }

    private fun googleCode(language: Lang): String = when (language) {
        Lang.DE -> "de"
        Lang.EN -> "en"
        Lang.ZH -> "zh-CN"
        Lang.ZH_HANT -> "zh-TW"
        Lang.YUE -> throw UnsupportedOperationException("Cantonese is not supported by Google Translate here.")
    }

    /** Hard monthly cap that keeps Google usage inside its free 500,000 characters. */
    @Synchronized
    private fun reserveMonthlyGoogleBudget(context: Context, characters: Int) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val month = java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.US).format(java.util.Date())
        val used = if ((prefs.getString(GOOGLE_MONTH_KEY, "") ?: "") == month) prefs.getLong(GOOGLE_USED_KEY, 0L) else 0L
        if (used + characters > GOOGLE_MONTHLY_CHARACTER_BUDGET) {
            throw IllegalStateException("The monthly Google free limit ($GOOGLE_MONTHLY_CHARACTER_BUDGET characters) is reached. No paid usage is allowed.")
        }
        prefs.edit().putString(GOOGLE_MONTH_KEY, month).putLong(GOOGLE_USED_KEY, used + characters).apply()
    }

    @Synchronized
    private fun reserveDailyBudget(context: Context, characters: Int) {
        require(characters <= DAILY_CHARACTER_BUDGET) { "Text exceeds the app's free daily character safety limit." }
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
        val used = if ((prefs.getString(DAY_KEY, "") ?: "") == today) prefs.getInt(USED_KEY, 0) else 0
        if (used + characters > DAILY_CHARACTER_BUDGET) {
            throw IllegalStateException("The app's free daily safety limit ($DAILY_CHARACTER_BUDGET characters) is reached. Try tomorrow. No paid service will be used.")
        }
        prefs.edit().putString(DAY_KEY, today).putInt(USED_KEY, used + characters).apply()
    }
}
