package com.ryaanime.app.gamification

import com.ryaanime.app.data.local.TempestStorage

class ExpTracker(private val storage: TempestStorage) {

    fun evaluateAndClaimEpisodeExp(
        slug: String,
        episode: Int,
        positionMs: Long,
        durationMs: Long,
        activeWatchSeconds: Long,
        isEnded: Boolean
    ): Int {
        val reachedCompletion = durationMs > 0L &&
            ((positionMs.toFloat() / durationMs.toFloat()) >= TempestGamification.EPISODE_COMPLETION_RATIO || isEnded)
        val reachedActiveTime = activeWatchSeconds >= TempestGamification.ACTIVE_WATCH_EXP_SECONDS

        if (!reachedCompletion && !reachedActiveTime) {
            return 0
        }

        val episodeKey = "${slug}_ep_$episode"
        val isFirstClaim = storage.markEpisodeClaimed(episodeKey)
        if (!isFirstClaim) {
            return 0
        }

        storage.totalExp += TempestGamification.EXP_PER_EPISODE
        return TempestGamification.EXP_PER_EPISODE
    }

    fun isQuestCompleted(quest: TempestQuest): Boolean {
        val completedEpisodesCount = storage.getClaimedEpisodes().size
        val commentsCount = storage.getComments().size
        val favoritesCount = storage.getFavorites().size
        val currentLevel = TempestGamification.calculateLevel(storage.totalExp)

        val epOk = quest.targetEpisodes <= 0 || completedEpisodesCount >= quest.targetEpisodes
        val commentOk = quest.targetComments <= 0 || commentsCount >= quest.targetComments
        val favOk = quest.targetFavorites <= 0 || favoritesCount >= quest.targetFavorites
        val lvlOk = quest.targetLevel <= 0 || currentLevel >= quest.targetLevel

        return epOk && commentOk && favOk && lvlOk
    }

    fun claimQuestReward(quest: TempestQuest): Boolean {
        val claimed = storage.getClaimedQuests()
        if (claimed.contains(quest.id)) return false
        if (!isQuestCompleted(quest)) return false

        storage.markQuestClaimed(quest.id)
        storage.totalExp += quest.expReward
        return true
    }

    companion object {
        fun calculateLevelInfo(totalExp: Int): LevelInfo {
            val lvl = TempestGamification.calculateLevel(totalExp)
            val startExp = TempestGamification.expForLevel(lvl)
            val nextExp = TempestGamification.expForLevel((lvl + 1).coerceAtMost(70))
            val currentInLevel = (totalExp - startExp).coerceAtLeast(0)
            val span = (nextExp - startExp).coerceAtLeast(250)
            val progress = TempestGamification.levelProgress(totalExp)
            return LevelInfo(lvl, currentInLevel, span, progress)
        }

        fun claimEpisodeExpOnce(storage: TempestStorage, animeSlug: String, episodeLabel: String): Int {
            val epNum = episodeLabel.filter { it.isDigit() }.toIntOrNull() ?: 1
            return ExpTracker(storage).evaluateAndClaimEpisodeExp(
                slug = animeSlug,
                episode = epNum,
                positionMs = 1L,
                durationMs = 1L,
                activeWatchSeconds = TempestGamification.ACTIVE_WATCH_EXP_SECONDS,
                isEnded = true
            )
        }
    }
}

data class LevelInfo(
    val level: Int,
    val currentLevelExp: Int,
    val nextLevelExp: Int,
    val progressFraction: Float
)
