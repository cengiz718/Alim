package com.streamhub.app.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient

object Info {
    /** Diyanet uyumlu vakitler (method=13) — aladhan.com ücretsiz API. */
    fun prayer(http: OkHttpClient, city: String, country: String): Map<String, String> {
        val url = "https://api.aladhan.com/v1/timingsByCity?city=${enc(city)}&country=${enc(country)}&method=13"
        val t = Json.parseToJsonElement(Net.get(http, url))
            .jsonObject["data"]!!.jsonObject["timings"]!!.jsonObject
        return listOf("Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha")
            .associateWith { t[it]!!.jsonPrimitive.content.substringBefore(' ') }
    }

    /** Open-Meteo — anahtar gerektirmez. */
    fun weather(http: OkHttpClient, lat: Double, lon: Double): String {
        val c = Json.parseToJsonElement(
            Net.get(http, "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,wind_speed_10m&timezone=auto")
        ).jsonObject["current"]!!.jsonObject
        return "${c["temperature_2m"]!!.jsonPrimitive.content}°C · Rüzgar ${c["wind_speed_10m"]!!.jsonPrimitive.content} km/s"
    }

    /** RSS başlıkları. */
    fun news(http: OkHttpClient, url: String): List<String> {
        val xml = Net.get(http, url)
        val re = Regex("<item>.*?<title>(?:<!\\[CDATA\\[)?(.*?)(?:\\]\\]>)?</title>", RegexOption.DOT_MATCHES_ALL)
        return re.findAll(xml).map { it.groupValues[1].trim() }.take(30).toList()
    }

    private fun enc(s: String) = java.net.URLEncoder.encode(s, "UTF-8")
}
