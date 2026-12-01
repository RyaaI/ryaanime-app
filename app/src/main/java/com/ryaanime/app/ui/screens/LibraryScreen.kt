package com.ryaanime.app.ui.screens

import com.ryaanime.app.data.model.episodeLabel
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.ryaanime.app.data.local.TempestStorage
import com.ryaanime.app.ui.components.rememberTempestImageLoader
import com.ryaanime.app.ui.theme.MilimCrimson
import com.ryaanime.app.ui.theme.RimuruSlimeCyan
import com.ryaanime.app.ui.theme.TempestAbyss
import com.ryaanime.app.ui.theme.TempestCard
import com.ryaanime.app.ui.theme.TempestSurface
import com.ryaanime.app.ui.theme.TempestTextSecondary
import java.util.Locale

private fun formatDurationMs(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSec = ms / 1000L
    val hours = totalSec / 3600L
    val minutes = (totalSec % 3600L) / 60L
    val seconds = totalSec % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

@Composable
fun LibraryScreen(
    storage: TempestStorage,
    onOpenDetail: (slug: String, title: String, poster: String) -> Unit
) {
    val imageLoader = rememberTempestImageLoader()
    var selectedTab by remember { mutableIntStateOf(0) }
    var favorites by remember { mutableStateOf(storage.getFavorites()) }
    var history by remember { mutableStateOf(storage.getWatchHistory()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TempestAbyss)
    ) {
        Text(
            text = "Favorites & History",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp)
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = TempestSurface,
            contentColor = RimuruSlimeCyan
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = {
                    selectedTab = 0
                    favorites = storage.getFavorites()
                },
                text = { Text("Favorit (${favorites.size})", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = {
                    selectedTab = 1
                    history = storage.getWatchHistory()
                },
                text = { Text("Riwayat (${history.size})", fontWeight = FontWeight.SemiBold) }
            )
        }

        if (selectedTab == 0) {
            if (favorites.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada anime favorit tersimpan.",
                        color = TempestTextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(favorites) { fav ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(TempestCard)
                                .clickable { onOpenDetail(fav.slug, fav.title, fav.poster) }
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(model = fav.poster, imageLoader = imageLoader),
                                contentDescription = fav.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(66.dp)
                                    .aspectRatio(3f / 4f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(TempestSurface)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = fav.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tersimpan di Favorit",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RimuruSlimeCyan
                                )
                            }
                            IconButton(
                                onClick = {
                                    storage.toggleFavorite(fav.slug, fav.title, fav.poster)
                                    favorites = storage.getFavorites()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Hapus Favorit",
                                    tint = MilimCrimson
                                )
                            }
                        }
                    }
                }
            }
        } else {
            if (history.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada riwayat tontonan.",
                        color = TempestTextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(history) { item ->
                        val posText = formatDurationMs(item.positionMs)
                        val durText = formatDurationMs(item.durationMs)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(TempestCard)
                                .clickable { onOpenDetail(item.slug, item.title, "") }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.episodeLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RimuruSlimeCyan
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (item.durationMs > 0L) {
                                        "Posisi terakhir: $posText / $durText"
                                    } else {
                                        "Posisi terakhir: $posText"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TempestTextSecondary
                                )
                            }
                            IconButton(
                                onClick = {
                                    storage.removeWatchHistory(item.slug, item.episodeLabel)
                                    history = storage.getWatchHistory()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Hapus Riwayat",
                                    tint = TempestTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
