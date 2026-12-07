package com.streamhub.app.data

import kotlinx.serialization.Serializable

@Serializable
enum class Category(val label: String) {
    LIVE("Canlı TV"), MOVIE("Film"), SERIES("Dizi"), KIDS("Çocuk"),
    SPORT("Spor"), SPIRITUAL("Manevi"), NEWS("Haber")
}

@Serializable
enum class SourceType { M3U, JSON, XTREAM }

@Serializable
data class Source(
    val id: String,
    val name: String,
    val type: SourceType,
    val url: String,
    val category: Category,
    val username: String = "",
    val password: String = ""
)

data class Item(
    val title: String,
    val url: String,
    val logo: String?,
    val category: Category,
    val source: String
)
