package com.streamhub.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.streamhub.app.data.Category
import com.streamhub.app.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) {
                    val state = (application as StreamHubApp).state
                    val nav = rememberNavController()
                    val back: () -> Unit = { nav.popBackStack(); Unit }
                    NavHost(navController = nav, startDestination = "home") {
                        composable("home") {
                            HomeScreen(
                                onCategory = { nav.navigate("list/${it.name}") },
                                onScreen = { nav.navigate(it) }
                            )
                        }
                        composable("list/{cat}") { entry ->
                            val cat = Category.valueOf(entry.arguments?.getString("cat") ?: Category.LIVE.name)
                            CategoryScreen(cat, state, back) { item ->
                                state.nowPlaying = item
                                nav.navigate("player")
                            }
                        }
                        composable("player") {
                            state.nowPlaying?.let { PlayerScreen(it, back) }
                        }
                        composable("sources") { SourcesScreen(state, back) }
                        composable("settings") { SettingsScreen(state, back) }
                        composable("prayer") { PrayerScreen(state, back) }
                        composable("weather") { WeatherScreen(state, back) }
                        composable("news") { NewsScreen(state, back) }
                    }
                }
            }
        }
    }
}
