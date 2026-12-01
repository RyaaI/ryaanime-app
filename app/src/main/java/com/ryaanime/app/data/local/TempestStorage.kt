package com.ryaanime.app.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ryaanime.app.data.model.AnimeCardItem
import com.ryaanime.app.data.model.TempestComment
import com.ryaanime.app.data.model.WatchHistoryItem

class TempestStorage(context: Context) {
    private val prefs = context.getSharedPreferences("ryaanime_tempest_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    var isLoggedIn: Boolean
        get() = prefs.getBoolean("is_logged_in", false)
        set(value) = prefs.edit().putBoolean("is_logged_in", value).apply()

    var username: String
        get() = prefs.getString("username", "Warga Tempest") ?: "Warga Tempest"
        set(value) = prefs.edit().putString("username", value).apply()

    var passwordHash: String
        get() = prefs.getString("password", "") ?: ""
        set(value) = prefs.edit().putString("password", value).apply()

    var avatarUri: String
        get() = prefs.getString("avatar_uri", "") ?: ""
        set(value) = prefs.edit().putString("avatar_uri", value).apply()

    var totalExp: Int
        get() = prefs.getInt("total_exp", 0)
        set(value) = prefs.edit().putInt("total_exp", value).apply()

    var activeTitle: String
        get() = prefs.getString("active_title", "Tempest Citizen") ?: "Tempest Citizen"
        set(value) = prefs.edit().putString("active_title", value).apply()

    var activeBorderId: String
        get() = prefs.getString("active_border", "border_lvl_1") ?: "border_lvl_1"
        set(value) = prefs.edit().putString("active_border", value).apply()

    var activeBgId: String
        get() = prefs.getString("active_bg", "bg_default") ?: "bg_default"
        set(value) = prefs.edit().putString("active_bg", value).apply()

    var serverUrl: String
        get() = prefs.getString("server_url", "http://191.222.39.226:30001/") ?: "http://191.222.39.226:30001/"
        set(value) = prefs.edit().putString("server_url", value).apply()

    fun getUsername(): String = username
    fun getAvatarUri(): String = avatarUri
    fun getActiveTitle(): String = activeTitle
    fun getExp(): Int = totalExp
    fun getActiveBorderId(): String = activeBorderId
    fun getActiveCommentBgId(): String = activeBgId

    fun setActiveBorderId(borderId: String) {
        activeBorderId = borderId
    }

    fun setActiveCommentBgId(bgId: String) {
        activeBgId = bgId
    }

    fun saveProfile(username: String, avatarUri: String, activeTitle: String) {
        this.username = username
        this.avatarUri = avatarUri
        this.activeTitle = activeTitle
    }

    fun getUnlockedCodes(): MutableSet<String> =
        prefs.getStringSet("unlocked_codes", emptySet())?.toMutableSet() ?: mutableSetOf()

    fun addUnlockedCode(code: String) {
        val current = getUnlockedCodes()
        current.add(code.lowercase().trim())
        prefs.edit().putStringSet("unlocked_codes", current).apply()
    }

    fun getClaimedEpisodes(): MutableSet<String> =
        prefs.getStringSet("claimed_episodes", emptySet())?.toMutableSet() ?: mutableSetOf()

    fun markEpisodeClaimed(episodeKey: String): Boolean {
        val current = getClaimedEpisodes()
        if (current.contains(episodeKey)) return false
        current.add(episodeKey)
        prefs.edit().putStringSet("claimed_episodes", current).apply()
        return true
    }

    fun getCompletedEpisodeCount(): Int = getClaimedEpisodes().size

    fun getClaimedQuests(): MutableSet<String> =
        prefs.getStringSet("claimed_quests", emptySet())?.toMutableSet() ?: mutableSetOf()

    fun isQuestClaimed(questId: String): Boolean = getClaimedQuests().contains(questId)

    fun markQuestClaimed(questId: String) {
        val current = getClaimedQuests()
        current.add(questId)
        prefs.edit().putStringSet("claimed_quests", current).apply()
    }

    fun getFavorites(): List<AnimeCardItem> {
        val json = prefs.getString("favorites_json", "[]") ?: "[]"
        val type = object : TypeToken<List<AnimeCardItem>>() {}.type
        return runCatching { gson.fromJson<List<AnimeCardItem>>(json, type) }.getOrDefault(emptyList())
    }

    fun toggleFavorite(item: AnimeCardItem): Boolean {
        val list = getFavorites().toMutableList()
        val idx = list.indexOfFirst { it.slug == item.slug }
        val added = if (idx >= 0) {
            list.removeAt(idx)
            false
        } else {
            list.add(0, item)
            true
        }
        prefs.edit().putString("favorites_json", gson.toJson(list)).apply()
        return added
    }

    fun toggleFavorite(slug: String, title: String, poster: String): Boolean {
        return toggleFavorite(AnimeCardItem(slug = slug, title = title, poster = poster))
    }

    fun isFavorite(slug: String): Boolean = getFavorites().any { it.slug == slug }

    fun getHistory(): List<WatchHistoryItem> {
        val json = prefs.getString("history_json", "[]") ?: "[]"
        val type = object : TypeToken<List<WatchHistoryItem>>() {}.type
        return runCatching { gson.fromJson<List<WatchHistoryItem>>(json, type) }.getOrDefault(emptyList())
    }

    fun getWatchHistory(): List<WatchHistoryItem> = getHistory()

    fun saveHistory(item: WatchHistoryItem) {
        val list = getHistory().toMutableList()
        list.removeAll { it.slug == item.slug && it.episode == item.episode }
        list.add(0, item)
        if (list.size > 100) list.subList(100, list.size).clear()
        prefs.edit().putString("history_json", gson.toJson(list)).apply()
    }

    fun saveWatchHistory(
        slug: String,
        title: String,
        poster: String = "",
        episode: Int = 1,
        episodeLabel: String = "Episode $episode",
        positionMs: Long = 0L,
        durationMs: Long = 0L,
        updatedAt: Long = System.currentTimeMillis()
    ) {
        val parsedEpisode = episodeLabel.filter { it.isDigit() }.toIntOrNull() ?: episode
        saveHistory(
            WatchHistoryItem(
                slug = slug,
                title = title,
                poster = poster,
                episode = parsedEpisode,
                positionMs = positionMs,
                durationMs = durationMs,
                updatedAt = updatedAt
            )
        )
    }

    fun removeWatchHistory(slug: String, episodeLabel: String) {
        val parsedEpisode = episodeLabel.filter { it.isDigit() }.toIntOrNull()
        val list = getHistory().toMutableList()
        list.removeAll { item ->
            item.slug == slug && (parsedEpisode == null || item.episode == parsedEpisode)
        }
        prefs.edit().putString("history_json", gson.toJson(list)).apply()
    }

    fun getWatchPositionMs(slug: String, episodeLabel: String): Long {
        val parsedEpisode = episodeLabel.filter { it.isDigit() }.toIntOrNull()
        return getHistory().firstOrNull { item ->
            item.slug == slug && (parsedEpisode == null || item.episode == parsedEpisode)
        }?.positionMs ?: 0L
    }

    fun getComments(): List<TempestComment> {
        val json = prefs.getString("comments_json", "[]") ?: "[]"
        val type = object : TypeToken<List<TempestComment>>() {}.type
        return runCatching { gson.fromJson<List<TempestComment>>(json, type) }.getOrDefault(emptyList())
    }

    fun getTotalCommentCount(): Int = getComments().size

    fun getCommentsForEpisode(episodeKey: String): List<TempestComment> {
        val parts = episodeKey.split("|", limit = 2)
        val slugPart = parts.firstOrNull().orEmpty()
        val epNumber = parts.getOrNull(1)?.filter { it.isDigit() }?.toIntOrNull()
        return getComments().filter { comment ->
            comment.animeSlug == slugPart && (epNumber == null || comment.episode == epNumber)
        }
    }

    fun addComment(comment: TempestComment) {
        val list = getComments().toMutableList()
        list.add(0, comment)
        prefs.edit().putString("comments_json", gson.toJson(list)).apply()
    }

    fun logout() {
        prefs.edit().putBoolean("is_logged_in", false).apply()
    }

    fun addComment(episodeKey: String, message: String) {
        val parts = episodeKey.split("|", limit = 2)
        val slugPart = parts.firstOrNull().orEmpty()
        val epNumber = parts.getOrNull(1)?.filter { it.isDigit() }?.toIntOrNull() ?: 1
        val current = getComments().toMutableList()
        current.add(
            0,
            TempestComment(
                id = "${System.currentTimeMillis()}_${current.size}",
                animeSlug = slugPart,
                episode = epNumber,
                username = username,
                avatarUri = avatarUri,
                title = activeTitle,
                borderId = activeBorderId,
                bgId = activeBgId,
                text = message,
                timestamp = System.currentTimeMillis()
            )
        )
        prefs.edit().putString("comments_json", gson.toJson(current)).apply()
    }
}
