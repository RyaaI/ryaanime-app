package com.ryaanime.app.data.model

import com.google.gson.annotations.SerializedName

data class AnimeListResponse(
    val status: Boolean = false,
    val data: List<AnimeCardItem> = emptyList(),
    val message: String? = null
)

data class AnimeCardItem(
    val slug: String = "",
    val title: String = "",
    val poster: String = "",
    @SerializedName("latest_episode")
    val latestEpisode: String = "",
    val day: String = ""
)

data class AnimeDetailResponse(
    val status: Boolean = false,
    val data: AnimeDetailData? = null,
    val message: String? = null
)

data class AnimeDetailData(
    val slug: String = "",
    val title: String = "",
    val poster: String = "",
    val synopsis: String = "",
    val episodes: List<EpisodeItem> = emptyList()
)

data class EpisodeItem(
    val episode: Int = 1,
    val qualities: Map<String, ServerLinks> = emptyMap()
)

data class ServerLinks(
    val server1: String? = null,
    val server2: String? = null
)

data class StreamResponse(
    val status: Boolean = false,
    @SerializedName("stream_url")
    val streamUrl: String = "",
    val headers: Map<String, String> = emptyMap(),
    val type: String = "video/mp4",
    val message: String? = null
)

data class WatchHistoryItem(
    val slug: String,
    val title: String,
    val poster: String,
    val episode: Int,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long
)

data class TempestComment(
    val id: String,
    val animeSlug: String,
    val episode: Int,
    val username: String,
    val avatarUri: String,
    val title: String,
    val borderId: String,
    val bgId: String,
    val text: String,
    val timestamp: Long
)

val WatchHistoryItem.episodeLabel: String
    get() = "Episode $episode"

val TempestComment.commentBgId: String
    get() = bgId

val TempestComment.message: String
    get() = text
