package com.streamhub.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.streamhub.app.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

@Composable
fun HomeScreen(onCategory: (Category) -> Unit, onScreen: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("StreamHub", style = MaterialTheme.typography.headlineMedium)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(Category.entries.toList()) { c -> Tile(c.label) { onCategory(c) } }
            items(listOf("Namaz Vakitleri" to "prayer", "Hava Durumu" to "weather",
                "Haber" to "news", "Kaynaklar" to "sources", "Ayarlar" to "settings")) { (label, route) ->
                Tile(label) { onScreen(route) }
            }
        }
    }
}

@Composable
private fun Tile(label: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().height(96.dp)) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun CategoryScreen(cat: Category, state: AppState, onBack: () -> Unit, onPlay: (Item) -> Unit) {
    var all by remember { mutableStateOf<List<Item>?>(null) }
    var query by remember { mutableStateOf("") }
    LaunchedEffect(state.sources.size, state.http) {
        all = null
        all = Library.loadAll(state)
    }
    Page(cat.label, onBack) {
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text("Ara") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        val list = all?.filter { it.category == cat && it.title.contains(query, ignoreCase = true) }
        when {
            all == null -> Text("Yükleniyor…")
            list.isNullOrEmpty() -> Text("Bu kategoride içerik yok. Kaynaklar ekranından ekleyin.")
            else -> LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list) { item ->
                    Card(onClick = { onPlay(item) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                            Text(item.source, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SourcesScreen(state: AppState, onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(SourceType.M3U) }
    var cat by remember { mutableStateOf(Category.LIVE) }

    Page("Kaynaklar", onBack) {
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.sources) { s ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(s.name, style = MaterialTheme.typography.titleMedium)
                            Text("${s.type} · ${s.category.label}", style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = { state.sources.remove(s); state.saveSources() }) { Text("Sil") }
                    }
                }
            }
            item {
                Text("Yeni kaynak", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
                OutlinedTextField(name, { name = it }, label = { Text("Ad") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(url, { url = it }, label = { Text("URL (M3U / JSON / Xtream sunucu)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row {
                    TextButton(onClick = { type = SourceType.entries[(type.ordinal + 1) % SourceType.entries.size] }) { Text("Tür: $type") }
                    TextButton(onClick = { cat = Category.entries[(cat.ordinal + 1) % Category.entries.size] }) { Text("Kategori: ${cat.label}") }
                }
                if (type == SourceType.XTREAM) {
                    OutlinedTextField(user, { user = it }, label = { Text("Kullanıcı adı") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(pass, { pass = it }, label = { Text("Şifre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                Button(
                    onClick = {
                        if (url.isNotBlank()) {
                            state.sources += Source(UUID.randomUUID().toString(), name.ifBlank { "Kaynak" },
                                type, url.trim(), cat, user.trim(), pass.trim())
                            state.saveSources()
                            url = ""; name = ""; user = ""; pass = ""
                        }
                    },
                    modifier = Modifier.padding(top = 8.dp)
                ) { Text("Ekle") }
            }
        }
    }
}

@Composable
fun SettingsScreen(state: AppState, onBack: () -> Unit) {
    Page("Ayarlar", onBack) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Text("DNS (DNS-over-HTTPS)", style = MaterialTheme.typography.titleMedium)
            Net.DNS_PRESETS.forEach { (u, label) ->
                TextButton(onClick = { state.dnsUrl = u }) { Text((if (state.dnsUrl == u) "● " else "○ ") + label) }
            }
            OutlinedTextField(state.dnsUrl, { state.dnsUrl = it }, label = { Text("Özel DoH adresi") },
                singleLine = true, modifier = Modifier.fillMaxWidth())
            Text("Hava durumu ve namaz vakti", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
            OutlinedTextField(state.city, { state.city = it }, label = { Text("Şehir (namaz)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(state.country, { state.country = it }, label = { Text("Ülke") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(state.lat.toString(), { v -> v.toDoubleOrNull()?.let { state.lat = it } },
                label = { Text("Enlem") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(state.lon.toString(), { v -> v.toDoubleOrNull()?.let { state.lon = it } },
                label = { Text("Boylam") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Text("Haber", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
            OutlinedTextField(state.newsUrl, { state.newsUrl = it }, label = { Text("RSS adresi") },
                singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(onClick = { state.savePrefs() }, modifier = Modifier.padding(top = 12.dp)) { Text("Kaydet") }
        }
    }
}

@Composable
fun PrayerScreen(state: AppState, onBack: () -> Unit) {
    var data by remember { mutableStateOf<Map<String, String>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(state.city, state.country, state.http) {
        runCatching { withContext(Dispatchers.IO) { Info.prayer(state.http, state.city, state.country) } }
            .onSuccess { data = it }
            .onFailure { error = it.message }
    }
    val names = mapOf("Fajr" to "İmsak", "Sunrise" to "Güneş", "Dhuhr" to "Öğle",
        "Asr" to "İkindi", "Maghrib" to "Akşam", "Isha" to "Yatsı")
    Page("Namaz Vakitleri · ${state.city}", onBack) {
        val d = data
        when {
            error != null -> Text("Hata: $error")
            d == null -> Text("Yükleniyor…")
            else -> d.forEach { (k, v) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text(names[k] ?: k, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text(v, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun WeatherScreen(state: AppState, onBack: () -> Unit) {
    var text by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(state.lat, state.lon, state.http) {
        runCatching { withContext(Dispatchers.IO) { Info.weather(state.http, state.lat, state.lon) } }
            .onSuccess { text = it }
            .onFailure { error = it.message }
    }
    Page("Hava Durumu", onBack) {
        Text(error?.let { "Hata: $it" } ?: text ?: "Yükleniyor…", style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable
fun NewsScreen(state: AppState, onBack: () -> Unit) {
    var news by remember { mutableStateOf<List<String>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(state.newsUrl, state.http) {
        runCatching { withContext(Dispatchers.IO) { Info.news(state.http, state.newsUrl) } }
            .onSuccess { news = it }
            .onFailure { error = it.message }
    }
    Page("Haber Akışı", onBack) {
        val list = news
        when {
            error != null -> Text("Hata: $error")
            list == null -> Text("Yükleniyor…")
            else -> LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list) { title ->
                    Card(Modifier.fillMaxWidth()) {
                        Text(title, Modifier.padding(12.dp), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
