package com.streamhub.app.data

import com.streamhub.app.StreamHubApp
import com.streamhub.app.data.AppState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

/** Tüm kaynakları paralel yükler. Hatalı kaynak diğerlerini engellemez. */
object Library {
    suspend fun loadAll(state: AppState): List<Item> = coroutineScope {
        state.sources.toList().map { s ->
            async(Dispatchers.IO) {
                runCatching {
                    when (s.type) {
                        SourceType.M3U -> Parsers.m3u(Net.get(state.http, s.url), s)
                        SourceType.JSON -> Parsers.json(Net.get(state.http, s.url), s)
                        SourceType.XTREAM -> Xtream.load(state.http, s)
                    }
                }.getOrDefault(emptyList())
            }
        }.awaitAll().flatten()
    }
}
