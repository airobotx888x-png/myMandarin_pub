package com.example.mymandarin

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Einfacher DeepL-Client ohne zusätzliche Bibliotheken. Muss im Hintergrund-Thread laufen. */
object DeepLClient {

    fun translate(text: String, from: Lang, to: Lang, apiKey: String): String {
        // Free-Schlüssel enden auf ":fx" und brauchen einen anderen Server.
        val host = if (apiKey.endsWith(":fx")) "api-free.deepl.com" else "api.deepl.com"
        val conn = URL("https://$host/v2/translate").openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Authorization", "DeepL-Auth-Key $apiKey")
            conn.setRequestProperty("Content-Type", "application/json")
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            conn.doOutput = true

            val body = JSONObject()
                .put("text", JSONArray().put(text))
                .put("source_lang", from.deeplSource)
                .put("target_lang", to.deeplTarget)
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException(errorMessage(code))
            }
            val response = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            return JSONObject(response)
                .getJSONArray("translations")
                .getJSONObject(0)
                .getString("text")
        } finally {
            conn.disconnect()
        }
    }

    /** Übersetzt mehrere Texte in einer Anfrage (DeepL erlaubt bis zu 50 Texte pro Anfrage). */
    fun translateBatch(texts: List<String>, from: Lang, to: Lang, apiKey: String): List<String> {
        if (texts.isEmpty()) return emptyList()
        val host = if (apiKey.endsWith(":fx")) "api-free.deepl.com" else "api.deepl.com"
        val conn = URL("https://$host/v2/translate").openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Authorization", "DeepL-Auth-Key $apiKey")
            conn.setRequestProperty("Content-Type", "application/json")
            conn.connectTimeout = 15_000
            conn.readTimeout = 60_000
            conn.doOutput = true

            val body = JSONObject()
                .put("text", JSONArray(texts))
                .put("source_lang", from.deeplSource)
                .put("target_lang", to.deeplTarget)
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException(errorMessage(code))
            }
            val response = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val arr = JSONObject(response).getJSONArray("translations")
            return (0 until arr.length()).map { arr.getJSONObject(it).getString("text") }
        } finally {
            conn.disconnect()
        }
    }

    private fun errorMessage(code: Int): String = when (code) {
        403 -> "API key invalid (error 403). Please check it in the settings."
        429 -> "Too many requests (error 429). Please wait a moment."
        456 -> "DeepL monthly quota used up (error 456)."
        else -> "Translation error (HTTP $code)."
    }
}
