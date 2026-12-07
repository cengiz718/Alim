package com.streamhub.app.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import java.net.URLEncoder

/** Xtream Codes API: canlı yayınlar (LIVE) ve filmler/diziler için VOD listesi. */
object Xtream {
    fun load(http: OkHttpClient, s: Source): List<Item> {
        val base = s.url.trim().trimEnd('/')
        val u = enc(s.username)
        val p = enc(s.password)
        val isVod = s.category != Category.LIVE
        val action = if (isVod) "get_vod_streams" else "get_live_streams"

        val body = Net.get(http, "$base/player_api.php?username=$u&password=$p&action=$action")
        return Json.parseToJsonElement(body).jsonArray.mapNotNull { el ->
            val o = el.jsonObject
            val id = o["stream_id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            val name = o["name"]?.jsonPrimitive?.contentOrNull ?: "Kanal $id"
            val logo = o["stream_icon"]?.jsonPrimitive?.contentOrNull?.ifBlank { null }
            val url = if (isVod) {
                val ext = o["container_extension"]?.jsonPrimitive?.contentOrNull ?: "mp4"
                "$base/movie/$u/$p/$id.$ext"
            } else {
                "$base/live/$u/$p/$id.ts"
            }
            Item(name, url, logo, s.category, s.name)
        }
    }

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
}
