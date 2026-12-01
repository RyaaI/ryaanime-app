package com.ryaanime.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.ryaanime.app.data.local.TempestStorage
import com.ryaanime.app.data.model.AnimeDetailData
import com.ryaanime.app.data.model.EpisodeItem
import com.ryaanime.app.data.network.ApiClient
import com.ryaanime.app.ui.components.rememberTempestImageLoader
import com.ryaanime.app.ui.theme.MilimCrimson
import com.ryaanime.app.ui.theme.RimuruSlimeCyan
import com.ryaanime.app.ui.theme.TempestAbyss
import com.ryaanime.app.ui.theme.TempestCard
import com.ryaanime.app.ui.theme.TempestSurface
import com.ryaanime.app.ui.theme.TempestTextSecondary

private val QUALITY_LIST = listOf("360p", "480p", "720p", "1080p")

@Composable
fun DetailScreen(
    slug: String,
    initialTitle: String,
    initialPoster: String,
    storage: TempestStorage,
    onBack: () -> Unit,
    onOpenPlayer: (
        slug: String,
        animeTitle: String,
        episodeLabel: String,
        playUrl: String,
        quality: String,
        server: String
    ) -> Unit
) {
    val imageLoader = rememberTempestImageLoader()
    var detailData by remember { mutableStateOf<AnimeDetailData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var selectedQuality by remember { mutableStateOf("720p") }
    var selectedServer by remember { mutableStateOf("server1") }
    var isFavorite by remember { mutableStateOf(storage.isFavorite(slug)) }

    LaunchedEffect(slug) {
        isFavorite = storage.isFavorite(slug)
        isLoading = true
        errorMessage = null
        ApiClient.updateBaseUrl(storage.serverUrl)
        runCatching {
            val response = ApiClient.api.getAnimeDetail(slug)
            val data = response.data
            if (!response.status || data == null) {
                error(response.message ?: "Gagal memuat detail anime.")
            }
            data
        }.onSuccess { data ->
            detailData = data
            val firstEp = data.episodes.firstOrNull()
            if (firstEp != null) {
                val availableQualities = QUALITY_LIST.filter { q ->
                    val slot = firstEp.qualities[q]
                    !slot?.server1.isNullOrBlank() || !slot?.server2.isNullOrBlank()
                }
                if (availableQualities.isNotEmpty() && selectedQuality !in availableQualities) {
                    selectedQuality = availableQualities.first()
                }
            }
            isLoading = false
        }.onFailure { err ->
            errorMessage = err.localizedMessage ?: "Terjadi kesalahan memuat detail."
            isLoading = false
        }
    }

    val rawTitle = detailData?.title.orEmpty()
    val displayTitle = if (rawTitle.isNotBlank()) rawTitle else initialTitle

    val rawPoster = detailData?.poster.orEmpty()
    val displayPoster = if (rawPoster.isNotBlank()) rawPoster else initialPoster

    val rawSynopsis = detailData?.synopsis.orEmpty()
    val displaySynopsis = if (rawSynopsis.isNotBlank()) {
        rawSynopsis
    } else {
        "Sinopsis belum tersedia untuk judul ini."
    }

    val episodes = detailData?.episodes.orEmpty()

    fun resolvePlayUrl(episode: EpisodeItem): String {
        val qSlot = episode.qualities[selectedQuality]
        val primary = if (selectedServer == "server2") qSlot?.server2 else qSlot?.server1
        if (!primary.isNullOrBlank()) return primary

        val fallback = if (selectedServer == "server2") qSlot?.server1 else qSlot?.server2
        if (!fallback.isNullOrBlank()) return fallback

        for (q in QUALITY_LIST) {
            val slot = episode.qualities[q] ?: continue
            val candidate = slot.server1 ?: slot.server2
            if (!candidate.isNullOrBlank()) return candidate
        }
        return ""
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(TempestAbyss),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Detail & Sinopsis",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(TempestSurface)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(model = displayPoster, imageLoader = imageLoader),
                    contentDescription = displayTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(116.dp)
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(TempestCard)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (episodes.isNotEmpty()) {
                            "Total ${episodes.size} Episode"
                        } else {
                            "Menunggu daftar episode"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = RimuruSlimeCyan
                    )
                    OutlinedButton(
                        onClick = {
                            storage.toggleFavorite(slug, displayTitle, displayPoster)
                            isFavorite = storage.isFavorite(slug)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isFavorite) MilimCrimson else RimuruSlimeCyan
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorit",
                            tint = if (isFavorite) MilimCrimson else RimuruSlimeCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isFavorite) "Difavoritkan" else "Tambah Favorit",
                            color = if (isFavorite) MilimCrimson else RimuruSlimeCyan
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TempestCard)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Sinopsis",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = RimuruSlimeCyan
                )
                Text(
                    text = displaySynopsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TempestTextSecondary
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TempestCard)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Kualitas Resolusi",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = RimuruSlimeCyan
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(QUALITY_LIST) { quality ->
                        FilterChip(
                            selected = selectedQuality == quality,
                            onClick = { selectedQuality = quality },
                            label = { Text(quality) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RimuruSlimeCyan.copy(alpha = 0.22f),
                                selectedLabelColor = RimuruSlimeCyan
                            )
                        )
                    }
                }

                Text(
                    text = "Server Pemutar",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = RimuruSlimeCyan
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("server1" to "Server 1", "server2" to "Server 2").forEach { (key, label) ->
                        val active = selectedServer == key
                        Button(
                            onClick = { selectedServer = key },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) RimuruSlimeCyan else TempestSurface,
                                contentColor = if (active) TempestAbyss else Color.White
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(label, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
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
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage ?: "Terjadi kesalahan.",
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        } else if (episodes.isEmpty()) {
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
                        text = "Belum ada daftar episode tersedia.",
                        color = TempestTextSecondary
                    )
                }
            }
        } else {
            item {
                Text(
                    text = "Daftar Episode",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = RimuruSlimeCyan
                )
            }
            items(episodes) { ep ->
                val url = resolvePlayUrl(ep)
                val epLabel = "Episode ${ep.episode}"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (url.isNotBlank()) TempestSurface else TempestCard.copy(alpha = 0.6f))
                        .clickable(enabled = url.isNotBlank()) {
                            onOpenPlayer(
                                slug,
                                displayTitle,
                                epLabel,
                                url,
                                selectedQuality,
                                selectedServer
                            )
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = epLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (url.isNotBlank()) Color.White else TempestTextSecondary
                        )
                        Text(
                            text = if (url.isNotBlank()) {
                                "$selectedQuality • ${if (selectedServer == "server2") "Server 2" else "Server 1"}"
                            } else {
                                "Link belum tersedia"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TempestTextSecondary
                        )
                    }
                    if (url.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Putar $epLabel",
                            tint = RimuruSlimeCyan
                        )
                    }
                }
            }
        }
    }
}
