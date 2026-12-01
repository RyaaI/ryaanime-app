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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.ryaanime.app.data.model.AnimeCardItem
import com.ryaanime.app.data.network.ApiClient
import com.ryaanime.app.ui.components.rememberTempestImageLoader
import com.ryaanime.app.ui.theme.RimuruSlimeCyan
import com.ryaanime.app.ui.theme.TempestAbyss
import com.ryaanime.app.ui.theme.TempestCard
import com.ryaanime.app.ui.theme.TempestSurface
import com.ryaanime.app.ui.theme.TempestTextSecondary

private val SCHEDULE_DAYS = listOf(
    "Senin",
    "Selasa",
    "Rabu",
    "Kamis",
    "Jumat",
    "Sabtu",
    "Minggu"
)

@Composable
fun ScheduleScreen(
    storage: TempestStorage,
    onOpenDetail: (slug: String, title: String, poster: String) -> Unit
) {
    val imageLoader = rememberTempestImageLoader()
    var selectedDayIndex by remember { mutableIntStateOf(0) }
    var allScheduleItems by remember { mutableStateOf<List<AnimeCardItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        errorMessage = null
        ApiClient.updateBaseUrl(storage.serverUrl)
        runCatching {
            val response = ApiClient.api.getSchedule()
            if (!response.status) {
                error(response.message ?: "Gagal memuat jadwal rilis.")
            }
            response.data.orEmpty()
        }.onSuccess { items ->
            allScheduleItems = items
            isLoading = false
        }.onFailure { err ->
            errorMessage = err.localizedMessage ?: "Terjadi kesalahan memuat jadwal."
            isLoading = false
        }
    }

    val activeDay = SCHEDULE_DAYS.getOrElse(selectedDayIndex) { "Senin" }
    val filteredItems = remember(allScheduleItems, activeDay) {
        val matched = allScheduleItems.filter { card ->
            card.day?.equals(activeDay, ignoreCase = true) == true
        }
        if (matched.isNotEmpty()) matched else allScheduleItems
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TempestAbyss)
    ) {
        Text(
            text = "Jadwal Rilis Anime",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            items(SCHEDULE_DAYS.indices.toList()) { idx ->
                val dayName = SCHEDULE_DAYS[idx]
                FilterChip(
                    selected = selectedDayIndex == idx,
                    onClick = { selectedDayIndex = idx },
                    label = { Text(dayName, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RimuruSlimeCyan.copy(alpha = 0.22f),
                        selectedLabelColor = RimuruSlimeCyan
                    )
                )
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = RimuruSlimeCyan)
            }
        } else if (errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = errorMessage ?: "Gagal memuat jadwal.",
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        } else if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada jadwal untuk hari $activeDay.",
                    color = TempestTextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredItems) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(TempestCard)
                            .clickable {
                                onOpenDetail(
                                    item.slug,
                                    item.title,
                                    item.poster.orEmpty()
                                )
                            }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(
                                model = item.poster.orEmpty(),
                                imageLoader = imageLoader
                            ),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(64.dp)
                                .aspectRatio(3f / 4f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(TempestSurface)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.latestEpisode?.takeIf { it.isNotBlank() } ?: "Jadwal $activeDay",
                                style = MaterialTheme.typography.labelMedium,
                                color = RimuruSlimeCyan
                            )
                        }
                    }
                }
            }
        }
    }
}
