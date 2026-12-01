package com.ryaanime.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.ryaanime.app.data.local.TempestStorage
import com.ryaanime.app.data.model.EpisodeItem
import com.ryaanime.app.ui.screens.AnimePlayerScreen
import com.ryaanime.app.ui.screens.DetailScreen
import com.ryaanime.app.ui.screens.HomeScreen
import com.ryaanime.app.ui.screens.LibraryScreen
import com.ryaanime.app.ui.screens.LoginScreen
import com.ryaanime.app.ui.screens.ProfileScreen
import com.ryaanime.app.ui.screens.QuestScreen
import com.ryaanime.app.ui.screens.ScheduleScreen
import com.ryaanime.app.ui.theme.RimuruSlimeCyan
import com.ryaanime.app.ui.theme.TempestAbyss
import com.ryaanime.app.ui.theme.TempestSurface
import com.ryaanime.app.ui.theme.TempestTextSecondary
import com.ryaanime.app.ui.theme.TempestTheme

private enum class MainTab(
    val label: String,
    val icon: ImageVector
) {
    HOME("Home", Icons.Default.Home),
    LIBRARY("Library", Icons.Default.Favorite),
    QUEST("Quest", Icons.Default.EmojiEvents),
    SCHEDULE("Jadwal", Icons.Default.DateRange),
    PROFILE("Profil", Icons.Default.Person)
}

private data class DetailRouteState(
    val slug: String,
    val title: String,
    val poster: String
)

private data class PlayerRouteState(
    val slug: String,
    val animeTitle: String,
    val episodeLabel: String,
    val playUrl: String,
    val quality: String,
    val server: String,
    val episodes: List<EpisodeItem>
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val storage = TempestStorage(applicationContext)

        setContent {
            TempestTheme {
                RyaanimeRootApp(storage = storage)
            }
        }
    }
}

@Composable
private fun RyaanimeRootApp(storage: TempestStorage) {
    var isLoggedIn by remember { mutableStateOf(storage.isLoggedIn) }
    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var detailRoute by remember { mutableStateOf<DetailRouteState?>(null) }
    var playerRoute by remember { mutableStateOf<PlayerRouteState?>(null) }

    if (!isLoggedIn) {
        LoginScreen(
            storage = storage,
            onLoginSuccess = {
                detailRoute = null
                playerRoute = null
                activeTab = MainTab.HOME
                isLoggedIn = true
            }
        )
        return
    }

    val currentPlayer = playerRoute
    if (currentPlayer != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TempestAbyss)
        ) {
            AnimePlayerScreen(
                slug = currentPlayer.slug,
                animeTitle = currentPlayer.animeTitle,
                initialEpisodeLabel = currentPlayer.episodeLabel,
                initialPlayUrl = currentPlayer.playUrl,
                initialQuality = currentPlayer.quality,
                initialServer = currentPlayer.server,
                episodes = currentPlayer.episodes,
                storage = storage,
                onBack = { playerRoute = null }
            )
        }
        return
    }

    val currentDetail = detailRoute
    if (currentDetail != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TempestAbyss)
        ) {
            DetailScreen(
                slug = currentDetail.slug,
                initialTitle = currentDetail.title,
                initialPoster = currentDetail.poster,
                storage = storage,
                onBack = { detailRoute = null },
                onOpenPlayer = { _, _, epLabel: String, playUrl: String, quality: String, server: String ->
                    playerRoute = PlayerRouteState(
                        slug = currentDetail.slug,
                        animeTitle = currentDetail.title,
                        episodeLabel = epLabel,
                        playUrl = playUrl,
                        quality = quality,
                        server = server,
                        episodes = emptyList()
                    )
                }
            )
        }
        return
    }

    Scaffold(
        containerColor = TempestAbyss,
        bottomBar = {
            NavigationBar(containerColor = TempestSurface) {
                MainTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { activeTab = tab },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = RimuruSlimeCyan,
                            selectedTextColor = RimuruSlimeCyan,
                            indicatorColor = RimuruSlimeCyan.copy(alpha = 0.16f),
                            unselectedIconColor = TempestTextSecondary,
                            unselectedTextColor = TempestTextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TempestAbyss)
                .padding(innerPadding)
        ) {
            when (activeTab) {
                MainTab.HOME -> HomeScreen(
                    storage = storage,
                    onOpenDetail = { slug, title, poster ->
                        detailRoute = DetailRouteState(slug = slug, title = title, poster = poster)
                    }
                )

                MainTab.LIBRARY -> LibraryScreen(
                    storage = storage,
                    onOpenDetail = { slug, title, poster ->
                        detailRoute = DetailRouteState(slug = slug, title = title, poster = poster)
                    }
                )

                MainTab.QUEST -> QuestScreen(storage = storage)

                MainTab.SCHEDULE -> ScheduleScreen(
                    storage = storage,
                    onOpenDetail = { slug, title, poster ->
                        detailRoute = DetailRouteState(slug = slug, title = title, poster = poster)
                    }
                )

                MainTab.PROFILE -> ProfileScreen(
                    storage = storage,
                    onLogout = {
                        detailRoute = null
                        playerRoute = null
                        activeTab = MainTab.HOME
                        isLoggedIn = false
                    }
                )
            }
        }
    }
}
