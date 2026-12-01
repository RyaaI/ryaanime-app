package com.ryaanime.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.rememberAsyncImagePainter
import com.ryaanime.app.data.local.TempestStorage
import com.ryaanime.app.data.model.AnimeCardItem
import com.ryaanime.app.data.network.ApiClient
import com.ryaanime.app.gamification.ExpTracker
import com.ryaanime.app.ui.components.TempestAvatarWithBorder
import com.ryaanime.app.ui.components.rememberTempestImageLoader
import com.ryaanime.app.ui.theme.OctagramGold
import com.ryaanime.app.ui.theme.RimuruSlimeCyan
import com.ryaanime.app.ui.theme.TempestAbyss
import com.ryaanime.app.ui.theme.TempestCard
import com.ryaanime.app.ui.theme.TempestSurface
import com.ryaanime.app.ui.theme.TempestTextSecondary
import com.ryaanime.app.ui.theme.VeldoraStormViolet
import kotlinx.coroutines.delay

private val GENRE_OPTIONS = listOf(
    "Semua" to "",
    "Action" to "action",
    "Fantasy" to "fantasy",
    "Adventure" to "adventure",
    "Isekai" to "isekai",
    "Comedy" to "comedy",
    "Supernatural" to "supernatural",
    "Drama" to "drama",
    "Romance" to "romance",
    "Sci-Fi" to "sci-fi"
)

@Composable
fun HomeScreen(
    storage: TempestStorage,
    onOpenDetail: (slug: String, title: String, poster: String) -> Unit,
    onOpenProfile: () -> Unit = {}
) {
    val imageLoader = rememberTempestImageLoader()
    var searchQuery by remember { mutableStateOf("") }
    var selectedGenreSlug by remember { mutableStateOf("") }
    var animeList by remember { mutableStateOf<List<AnimeCardItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val totalExp = storage.totalExp
    val levelInfo = remember(totalExp) { ExpTracker.calculateLevelInfo(totalExp) }

    LaunchedEffect(searchQuery, selectedGenreSlug) {
        val trimmed = searchQuery.trim()
        if (trimmed.isNotEmpty()) {
            delay(350L)
        }
        isLoading = true
        errorMessage = null
        ApiClient.updateBaseUrl(storage.serverUrl)
        runCatching {
            val response = when {
                trimmed.isNotEmpty() -> ApiClient.api.searchAnime(trimmed)
                selectedGenreSlug.isNotBlank() -> ApiClient.api.getAnimeByGenre(selectedGenreSlug)
                else -> ApiClient.api.getHomeAnime()
            }
            if (response.status) {
                response.data.orEmpty()
            } else {
                error(response.message ?: "Gagal memuat katalog anime.")
            }
        }.onSuccess { items ->
            animeList = items
            isLoading = false
        }.onFailure { err ->
            errorMessage = err.localizedMessage ?: "Terjadi kesalahan jaringan."
            isLoading = false
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(TempestAbyss),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(TempestSurface, TempestCard)
                        )
                    )
                    .clickable(onClick = onOpenProfile)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TempestAvatarWithBorder(
                    avatarUri = storage.avatarUri,
                    borderId = storage.activeBorderId,
                    size = 54.dp,
                    allowGalleryPick = false,
                    onPickImage = null
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = storage.username,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = storage.activeTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = OctagramGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Lv. ${levelInfo.level}",
                            style = MaterialTheme.typography.labelSmall,
                            color = RimuruSlimeCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${levelInfo.currentLevelExp}/${levelInfo.nextLevelExp} EXP",
                            style = MaterialTheme.typography.labelSmall,
                            color = TempestTextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { levelInfo.progressFraction.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = RimuruSlimeCyan,
                        trackColor = TempestAbyss
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari judul anime...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Cari", tint = RimuruSlimeCyan)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(GENRE_OPTIONS) { (label, slug) ->
                    val isSelected = searchQuery.isBlank() && selectedGenreSlug == slug
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            searchQuery = ""
                            selectedGenreSlug = slug
                        },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RimuruSlimeCyan.copy(alpha = 0.22f),
                            selectedLabelColor = RimuruSlimeCyan
                        )
                    )
                }
            }
        }

        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = RimuruSlimeCyan)
                }
            }
        } else if (errorMessage != null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(TempestCard)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.tertiary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else if (animeList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tidak ada anime ditemukan.",
                        color = TempestTextSecondary
                    )
                }
            }
        } else {
            val rows = animeList.chunked(2)
            items(rows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { item ->
                        AnimeGridCard(
                            item = item,
                            imageLoader = imageLoader,
                            onClick = { onOpenDetail(item.slug, item.title, item.poster) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimeGridCard(
    item: AnimeCardItem,
    imageLoader: ImageLoader,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(TempestCard)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
        ) {
            Image(
                painter = rememberAsyncImagePainter(model = item.poster, imageLoader = imageLoader),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (!item.latestEpisode.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    RimuruSlimeCyan.copy(alpha = 0.9f),
                                    VeldoraStormViolet.copy(alpha = 0.9f)
                                )
                            )
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = item.latestEpisode,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
