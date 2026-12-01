package com.ryaanime.app.ui.screens

import com.ryaanime.app.data.model.message
import com.ryaanime.app.data.model.commentBgId
import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Environment
import android.widget.Toast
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.ryaanime.app.data.local.TempestStorage
import com.ryaanime.app.data.model.EpisodeItem
import com.ryaanime.app.data.network.ApiClient
import com.ryaanime.app.gamification.ExpTracker
import com.ryaanime.app.ui.components.TempestAvatarWithBorder
import com.ryaanime.app.ui.components.TempestCommentCardBackground
import com.ryaanime.app.ui.theme.OctagramGold
import com.ryaanime.app.ui.theme.RimuruSlimeCyan
import com.ryaanime.app.ui.theme.TempestAbyss
import com.ryaanime.app.ui.theme.TempestCard
import com.ryaanime.app.ui.theme.TempestSurface
import com.ryaanime.app.ui.theme.TempestTextSecondary
import kotlinx.coroutines.delay
import java.net.URLEncoder

private val PLAYER_QUALITIES = listOf("360p", "480p", "720p", "1080p")

@Composable
fun AnimePlayerScreen(
    slug: String,
    animeTitle: String,
    initialEpisodeLabel: String,
    initialPlayUrl: String,
    initialQuality: String,
    initialServer: String,
    episodes: List<EpisodeItem> = emptyList(),
    storage: TempestStorage,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    var currentEpisodeLabel by remember { mutableStateOf(initialEpisodeLabel) }
    var currentPlayUrl by remember { mutableStateOf(initialPlayUrl) }
    var selectedQuality by remember {
        mutableStateOf(if (initialQuality in PLAYER_QUALITIES) initialQuality else "720p")
    }
    var selectedServer by remember {
        mutableStateOf(if (initialServer == "server2") "server2" else "server1")
    }

    var resolvedStreamUrl by remember { mutableStateOf("") }
    var refererHeader by remember { mutableStateOf("https://nimegami.id/") }
    var userAgentHeader by remember { mutableStateOf("Mozilla/5.0") }
    var isResolving by remember { mutableStateOf(true) }
    var streamError by remember { mutableStateOf<String?>(null) }

    var isLocked by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }

    var activeWatchSeconds by remember { mutableIntStateOf(0) }
    var expClaimedForSession by remember { mutableStateOf(false) }
    var lastSavedPosMs by remember { mutableLongStateOf(0L) }

    var commentInput by remember { mutableStateOf("") }
    var comments by remember {
        mutableStateOf(storage.getCommentsForEpisode("$slug|$currentEpisodeLabel"))
    }

    fun updateFullscreenMode(fullscreen: Boolean) {
        isFullscreen = fullscreen
        val win = activity?.window ?: return
        val controller = WindowCompat.getInsetsController(win, win.decorView)
        if (fullscreen) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    fun pickUrlForSelection(epLabel: String, quality: String, server: String): String {
        val epNum = epLabel.removePrefix("Episode ").trim().toIntOrNull()
        val matchedEp = episodes.firstOrNull { it.episode == epNum }
        if (matchedEp != null) {
            val slot = matchedEp.qualities[quality]
            val chosen = if (server == "server2") slot?.server2 else slot?.server1
            if (!chosen.isNullOrBlank()) return chosen
            val alt = if (server == "server2") slot?.server1 else slot?.server2
            if (!alt.isNullOrBlank()) return alt
        }
        return currentPlayUrl
    }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build()
    }

    LaunchedEffect(currentPlayUrl) {
        if (currentPlayUrl.isBlank()) {
            isResolving = false
            streamError = "URL pemutaran belum tersedia."
            return@LaunchedEffect
        }
        isResolving = true
        streamError = null
        expClaimedForSession = false
        activeWatchSeconds = 0
        comments = storage.getCommentsForEpisode("$slug|$currentEpisodeLabel")

        ApiClient.updateBaseUrl(storage.serverUrl)
        runCatching {
            val encoded = URLEncoder.encode(currentPlayUrl, "UTF-8")
            val res = ApiClient.api.getStream(encoded)
            val stream = res.streamUrl.orEmpty()
            if (!res.status || stream.isBlank()) {
                error(res.message ?: "Gagal mengambil stream video.")
            }
            val ref = res.headers?.get("Referer")?.takeIf { it.isNotBlank() } ?: "https://nimegami.id/"
            val ua = res.headers?.get("User-Agent")?.takeIf { it.isNotBlank() } ?: "Mozilla/5.0"
            Triple(stream, ref, ua)
        }.onSuccess { (stream, ref, ua) ->
            resolvedStreamUrl = stream
            refererHeader = ref
            userAgentHeader = ua
            isResolving = false

            val httpFactory = DefaultHttpDataSource.Factory()
                .setUserAgent(ua)
                .setDefaultRequestProperties(mapOf("Referer" to ref))
            val mediaSourceFactory = DefaultMediaSourceFactory(context)
                .setDataSourceFactory(httpFactory)

            exoPlayer.setMediaSource(mediaSourceFactory.createMediaSource(MediaItem.fromUri(stream)))
            val savedPos = storage.getWatchPositionMs(slug, currentEpisodeLabel)
            if (savedPos > 0L) {
                exoPlayer.seekTo(savedPos)
            }
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }.onFailure { err ->
            isResolving = false
            streamError = err.localizedMessage ?: "Gagal memuat stream video."
        }
    }

    fun tryClaimEpisodeExp() {
        if (expClaimedForSession) return
        expClaimedForSession = true
        val gained = ExpTracker.claimEpisodeExpOnce(
            storage = storage,
            animeSlug = slug,
            episodeLabel = currentEpisodeLabel
        )
        if (gained > 0) {
            Toast.makeText(context, "+$gained EXP Episode selesai!", Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    tryClaimEpisodeExp()
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            storage.saveWatchHistory(
                slug = slug,
                title = animeTitle,
                episodeLabel = currentEpisodeLabel,
                positionMs = pos,
                durationMs = dur
            )
            exoPlayer.release()
            updateFullscreenMode(false)
        }
    }

    LaunchedEffect(exoPlayer, currentEpisodeLabel) {
        while (true) {
            delay(1000L)
            if (exoPlayer.isPlaying) {
                activeWatchSeconds += 1
                val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                val dur = exoPlayer.duration
                if (dur != C.TIME_UNSET && dur > 0L) {
                    if ((pos.toFloat() / dur.toFloat()) >= 0.90f || activeWatchSeconds >= 1440) {
                        tryClaimEpisodeExp()
                    }
                } else if (activeWatchSeconds >= 1440) {
                    tryClaimEpisodeExp()
                }
                if (kotlin.math.abs(pos - lastSavedPosMs) >= 5000L) {
                    lastSavedPosMs = pos
                    storage.saveWatchHistory(
                        slug = slug,
                        title = animeTitle,
                        episodeLabel = currentEpisodeLabel,
                        positionMs = pos,
                        durationMs = if (dur != C.TIME_UNSET && dur > 0L) dur else 0L
                    )
                }
            }
        }
    }

    fun startDownloadMp4() {
        val targetUrl = resolvedStreamUrl.ifBlank { currentPlayUrl }
        if (targetUrl.isBlank()) {
            Toast.makeText(context, "Link video belum tersedia untuk diunduh.", Toast.LENGTH_SHORT).show()
            return
        }
        runCatching {
            val safeName = "${slug}_${currentEpisodeLabel.replace(" ", "_")}_${selectedQuality}.mp4"
            val request = DownloadManager.Request(Uri.parse(targetUrl))
                .setTitle(safeName)
                .setDescription("$animeTitle - $currentEpisodeLabel")
                .addRequestHeader("Referer", refererHeader)
                .addRequestHeader("User-Agent", userAgentHeader)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeName)

            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)
            Toast.makeText(context, "Mengunduh $safeName...", Toast.LENGTH_SHORT).show()
        }.onFailure { err ->
            Toast.makeText(
                context,
                "Gagal memulai download: ${err.localizedMessage ?: "error"}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    if (isFullscreen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = !isLocked
                    }
                },
                update = { pv ->
                    pv.player = exoPlayer
                    pv.useController = !isLocked
                },
                modifier = Modifier.fillMaxSize()
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { isLocked = !isLocked },
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                        contentDescription = "Kunci Layar",
                        tint = if (isLocked) OctagramGold else Color.White
                    )
                }
                if (!isLocked) {
                    IconButton(
                        onClick = { updateFullscreenMode(false) },
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.FullscreenExit,
                            contentDescription = "Keluar Fullscreen",
                            tint = Color.White
                        )
                    }
                }
            }
        }
        return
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = animeTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = currentEpisodeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = RimuruSlimeCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = { isLocked = !isLocked }) {
                    Icon(
                        imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                        contentDescription = "Kunci Kontrol",
                        tint = if (isLocked) OctagramGold else Color.White
                    )
                }
                IconButton(onClick = { updateFullscreenMode(true) }) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = "Fullscreen",
                        tint = RimuruSlimeCyan
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = !isLocked
                        }
                    },
                    update = { pv ->
                        pv.player = exoPlayer
                        pv.useController = !isLocked
                    },
                    modifier = Modifier.fillMaxSize()
                )

                if (isResolving) {
                    CircularProgressIndicator(color = RimuruSlimeCyan)
                } else if (streamError != null) {
                    Text(
                        text = streamError ?: "Gagal memutar video.",
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(16.dp)
                    )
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kualitas & Server",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = RimuruSlimeCyan
                    )
                    Button(
                        onClick = { startDownloadMp4() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RimuruSlimeCyan,
                            contentColor = TempestAbyss
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download MP4",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Download .mp4", fontWeight = FontWeight.Bold)
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PLAYER_QUALITIES) { q ->
                        FilterChip(
                            selected = selectedQuality == q,
                            onClick = {
                                selectedQuality = q
                                currentPlayUrl = pickUrlForSelection(currentEpisodeLabel, q, selectedServer)
                            },
                            label = { Text(q) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RimuruSlimeCyan.copy(alpha = 0.22f),
                                selectedLabelColor = RimuruSlimeCyan
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("server1" to "Server 1", "server2" to "Server 2").forEach { (sKey, sLabel) ->
                        val active = selectedServer == sKey
                        Button(
                            onClick = {
                                selectedServer = sKey
                                currentPlayUrl = pickUrlForSelection(currentEpisodeLabel, selectedQuality, sKey)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) RimuruSlimeCyan else TempestSurface,
                                contentColor = if (active) TempestAbyss else Color.White
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(sLabel, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        if (episodes.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(TempestCard)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Pilih Episode",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = RimuruSlimeCyan
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(episodes) { ep ->
                            val isCurrent = currentEpisodeLabel == "Episode ${ep.episode}"
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isCurrent) RimuruSlimeCyan else TempestSurface)
                                    .clickable {
                                        currentEpisodeLabel = "Episode ${ep.episode}"
                                        currentPlayUrl = pickUrlForSelection(
                                            currentEpisodeLabel,
                                            selectedQuality,
                                            selectedServer
                                        )
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Ep ${ep.episode}",
                                    color = if (isCurrent) TempestAbyss else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Komentar Tempest",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = RimuruSlimeCyan
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = commentInput,
                        onValueChange = { commentInput = it },
                        placeholder = { Text("Tulis komentar warga...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            val msg = commentInput.trim()
                            if (msg.isNotEmpty()) {
                                storage.addComment(
                                    episodeKey = "$slug|$currentEpisodeLabel",
                                    message = msg
                                )
                                commentInput = ""
                                comments = storage.getCommentsForEpisode("$slug|$currentEpisodeLabel")
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Kirim Komentar",
                            tint = RimuruSlimeCyan
                        )
                    }
                }
            }
        }

        items(comments) { cmt ->
            TempestCommentCardBackground(
                bgId = cmt.commentBgId,
                borderId = cmt.borderId,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    TempestAvatarWithBorder(
                        avatarUri = cmt.avatarUri,
                        borderId = cmt.borderId,
                        size = 44.dp,
                        allowGalleryPick = false,
                        onPickImage = null
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = cmt.username,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = cmt.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = OctagramGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = cmt.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
