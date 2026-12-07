package com.streamhub.app.data

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.dnsoverhttps.DnsOverHttps
import java.util.concurrent.TimeUnit

object Net {
    val DNS_PRESETS = listOf(
        "" to "Sistem DNS",
        "https://cloudflare-dns.com/dns-query" to "Cloudflare DoH",
        "https://dns.google/dns-query" to "Google DoH",
        "https://dns.quad9.net/dns-query" to "Quad9 DoH"
    )

    fun client(dnsUrl: String): OkHttpClient {
        val b = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
        if (dnsUrl.isNotBlank()) {
            b.dns(
                DnsOverHttps.Builder()
                    .client(OkHttpClient())
                    .url(dnsUrl.trim().toHttpUrl())
                    .build()
            )
        }
        return b.build()
    }

    fun get(http: OkHttpClient, url: String): String =
        http.newCall(Request.Builder().url(url).build()).execute().use { r ->
            if (!r.isSuccessful) error("HTTP ${r.code}")
            r.body?.string().orEmpty()
        }
}
