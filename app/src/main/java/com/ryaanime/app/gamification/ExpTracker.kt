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
}
