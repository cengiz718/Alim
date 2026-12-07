package com.streamhub.app.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient

class AppState(ctx: Context) {
    private val sp = ctx.getSharedPreferences("streamhub", Context.MODE_PRIVATE)

    val sources = mutableStateListOf<Source>().apply {
        addAll(runCatching { Json.decodeFromString<List<Source>>(sp.getString("sources", "[]")!!) }
            .getOrDefault(emptyList()))
    }

    var dnsUrl by mutableStateOf(sp.getString("dns", "") ?: "")
    var city by mutableStateOf(sp.getString("city", "Adiyaman") ?: "Adiyaman")
    var country by mutableStateOf(sp.getString("country", "Turkey") ?: "Turkey")
    var lat by mutableStateOf((sp.getString("lat", "37.7648")?.toDoubleOrNull() ?: 37.7648))
    var lon by mutableStateOf((sp.getString("lon", "38.2786")?.toDoubleOrNull() ?: 38.2786))
    var newsUrl by mutableStateOf(sp.getString("news", "https://feeds.bbci.co.uk/turkce/rss.xml") ?: "")
    var nowPlaying by mutableStateOf<Item?>(null)

    var http: OkHttpClient by mutableStateOf(Net.client(dnsUrl))
        private set

    fun saveSources() {
        sp.edit().putString("sources", Json.encodeToString(sources.toList())).apply()
    }

    fun savePrefs() {
        sp.edit()
            .putString("dns", dnsUrl.trim())
            .putString("city", city.trim())
            .putString("country", country.trim())
            .putString("lat", lat.toString())
            .putString("lon", lon.toString())
            .putString("news", newsUrl.trim())
            .apply()
        http = Net.client(dnsUrl)
    }
}
