package com.streamhub.app.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

object Parsers {
    private val attrRegex = Regex("([\\w-]+)=\"([^\"]*)\"")

    /** Standard M3U / M3U8 playlist. */
    fun m3u(text: String, source: Source): List<Item> {
        val out = ArrayList<Item>()
        var title: String? = null
        var logo: String? = null
        for (raw in text.lineSequence()) {
            val line = raw.trim()
            when {
                line.startsWith("#EXTINF") -> {
                    title = line.substringAfterLast(',').trim().ifBlank { "Kanal" }
                    logo = attrRegex.findAll(line).associate { it.groupValues[1] to it.groupValues[2] }["tvg-logo"]
                }
                line.isNotEmpty() && !line.startsWith("#") && title != null -> {
                    out += Item(title, line, logo?.ifBlank { null }, source.category, source.name)
                    title = null
                    logo = null
                }
            }
        }
        return out
    }

    @Serializable
    private data class Entry(val name: String, val url: String, val logo: String? = null)

    @Serializable
    private data class Manifest(val channels: List<Entry> = emptyList())

    /** JSON: either a plain array of entries or {"channels": [...]}. */
    fun json(text: String, source: Source): List<Item> {
        val j = Json { ignoreUnknownKeys = true }
        val entries: List<Entry> =
            if (text.trimStart().startsWith("[")) j.decodeFromString<List<Entry>>(text)
            else j.decodeFromString<Manifest>(text).channels
        return entries.map { Item(it.name, it.url, it.logo, source.category, source.name) }
    }
}
