package com.ryaanime.app.gamification

import com.ryaanime.app.data.local.TempestStorage

enum class QuestTier(val label: String) {
    NORMAL("NORMAL"),
    HARD("HARD"),
    EXTREME("EXTREME")
}

data class RankMilestone(
    val minLevel: Int,
    val title: String,
    val borderId: String,
    val borderName: String
)

data class SecretCodeReward(
    val code: String,
    val themeName: String,
    val title: String,
    val borderId: String,
    val borderName: String,
    val bgId: String,
    val bgName: String
)

data class TempestQuest(
    val id: String,
    val tier: QuestTier,
    val name: String,
    val description: String,
    val expReward: Int,
    val borderId: String,
    val borderName: String,
    val bgId: String,
    val bgName: String,
    val targetEpisodes: Int = 0,
    val targetComments: Int = 0,
    val targetFavorites: Int = 0,
    val targetLevel: Int = 0
)

data class CosmeticItem(
    val id: String,
    val name: String,
    val requirementText: String
)

object TempestGamification {
    const val EXP_PER_EPISODE = 100
    const val EPISODE_COMPLETION_RATIO = 0.90f
    const val ACTIVE_WATCH_EXP_SECONDS = 1440L

    fun calculateLevel(totalExp: Int): Int {
        val safeExp = totalExp.coerceAtLeast(0)
        return ((safeExp / 250) + 1).coerceIn(1, 70)
    }

    fun expForLevel(level: Int): Int {
        val safeLevel = level.coerceIn(1, 70)
        return (safeLevel - 1) * 250
    }

    fun levelProgress(totalExp: Int): Float {
        val lvl = calculateLevel(totalExp)
        if (lvl >= 70) return 1f
        val startExp = expForLevel(lvl)
        val nextExp = expForLevel(lvl + 1)
        return ((totalExp - startExp).toFloat() / (nextExp - startExp).toFloat()).coerceIn(0f, 1f)
    }

    val rankMilestones: List<RankMilestone> = listOf(
        RankMilestone(1, "Tempest Citizen", "border_lvl_1", "Border Tempest Basic Ring"),
        RankMilestone(5, "Jura Forest Adventurer", "border_lvl_5", "Border Slime Aqua Pulse"),
        RankMilestone(15, "Tempest Guardian Knight", "border_lvl_15", "Border Tempest Neon Aura"),
        RankMilestone(25, "Demon Lord Seed", "border_lvl_25", "Border Crimson Seed Flame"),
        RankMilestone(35, "True Demon Lord", "border_lvl_35", "Border Awakened Demon Halo"),
        RankMilestone(50, "Octagram Star", "border_lvl_50", "Border Octagram Celestial Crown"),
        RankMilestone(70, "True Dragon", "border_lvl_70", "Border True Dragon Transcendence")
    )

    val secretCodes: Map<String, SecretCodeReward> = mapOf(
        "lontelah12" to SecretCodeReward(
            code = "lontelah12",
            themeName = "Milim Theme",
            title = "Destroyer Milim Nava",
            borderId = "border_secret_milim",
            borderName = "Milim Dragonic PNG Border",
            bgId = "bg_secret_milim",
            bgName = "Milim Comment Background"
        ),
        "hikachi" to SecretCodeReward(
            code = "hikachi",
            themeName = "Rimuru Theme",
            title = "Creator Rimuru Tempest",
            borderId = "border_secret_rimuru",
            borderName = "Rimuru Tempest PNG Border",
            bgId = "bg_secret_rimuru",
            bgName = "Rimuru Comment Background"
        )
    )

    val quests: List<TempestQuest> = listOf(
        TempestQuest(
            id = "quest_1_first_step",
            tier = QuestTier.NORMAL,
            name = "First Step in Tempest",
            description = "Selesaikan 5 Episode",
            expReward = 300,
            borderId = "border_quest_1",
            borderName = "Border Slime Mist Glow",
            bgId = "bg_quest_1",
            bgName = "BG Jura Meadow",
            targetEpisodes = 5
        ),
        TempestQuest(
            id = "quest_2_voice_federation",
            tier = QuestTier.NORMAL,
            name = "Voice of Federation",
            description = "Tulis 10 Komentar",
            expReward = 400,
            borderId = "border_quest_2",
            borderName = "Border Tempest Sparkle",
            bgId = "bg_quest_2",
            bgName = "BG Tempest Town Square",
            targetComments = 10
        ),
        TempestQuest(
            id = "quest_3_dedicated_watcher",
            tier = QuestTier.HARD,
            name = "Dedicated Watcher",
            description = "Selesaikan 50 Episode",
            expReward = 1500,
            borderId = "border_quest_3",
            borderName = "Border Drago Nova Ring",
            bgId = "bg_quest_3",
            bgName = "BG Milim Sky Palace",
            targetEpisodes = 50
        ),
        TempestQuest(
            id = "quest_4_tempest_chronicler",
            tier = QuestTier.HARD,
            name = "Tempest Chronicler",
            description = "Tulis 50 Komentar & 15 Favorites",
            expReward = 1800,
            borderId = "border_quest_4",
            borderName = "Border True Hero Crest",
            bgId = "bg_quest_4",
            bgName = "BG Raphael Cyber Core",
            targetComments = 50,
            targetFavorites = 15
        ),
        TempestQuest(
            id = "quest_5_abyssal_marathoner",
            tier = QuestTier.EXTREME,
            name = "Abyssal Marathoner",
            description = "Selesaikan 250 Episode",
            expReward = 5000,
            borderId = "border_quest_5",
            borderName = "Border Stardust Dragon Emperor",
            bgId = "bg_quest_5",
            bgName = "BG Starry Dimension",
            targetEpisodes = 250
        ),
        TempestQuest(
            id = "quest_6_sovereign_jura",
            tier = QuestTier.EXTREME,
            name = "Sovereign of Jura Tempest",
            description = "Selesaikan 500 Episode & Level 50",
            expReward = 10000,
            borderId = "border_quest_6",
            borderName = "Border Godly Tempest Infinity",
            bgId = "bg_quest_6",
            bgName = "BG Octagram Throne Room",
            targetEpisodes = 500,
            targetLevel = 50
        )
    )

    fun availableTitles(level: Int, unlockedCodes: Set<String>): List<String> {
        val titles = mutableListOf<String>()
        rankMilestones.filter { level >= it.minLevel }.forEach { titles.add(it.title) }
        unlockedCodes.mapNotNull { secretCodes[it.lowercase()]?.title }.forEach { titles.add(it) }
        return titles.distinct()
    }

    fun availableTitlesForUser(storage: TempestStorage, level: Int): List<String> {
        return availableTitles(level, storage.getUnlockedCodes())
    }

    fun allQuests(): List<TempestQuest> = quests

    fun allBorders(): List<CosmeticItem> {
        val items = mutableListOf<CosmeticItem>()
        rankMilestones.forEach { items.add(CosmeticItem(it.borderId, it.borderName, "Level ${it.minLevel}")) }
        quests.forEach { items.add(CosmeticItem(it.borderId, it.borderName, "Quest: ${it.name}")) }
        secretCodes.values.forEach { items.add(CosmeticItem(it.borderId, it.borderName, "Kode Rahasia: ${it.code}")) }
        return items.distinctBy { it.id }
    }

    fun allCommentBackgrounds(): List<CosmeticItem> {
        val items = mutableListOf<CosmeticItem>(
            CosmeticItem("bg_default", "Default Tempest", "Bawaan")
        )
        quests.forEach { items.add(CosmeticItem(it.bgId, it.bgName, "Quest: ${it.name}")) }
        secretCodes.values.forEach { items.add(CosmeticItem(it.bgId, it.bgName, "Kode Rahasia: ${it.code}")) }
        return items.distinctBy { it.id }
    }

    fun questProgressText(
        quest: TempestQuest,
        episodesDone: Int = 0,
        commentsDone: Int = 0,
        favoritesDone: Int = 0,
        level: Int = 1
    ): String {
        val parts = mutableListOf<String>()
        if (quest.targetEpisodes > 0) parts.add("Episode: ${episodesDone.coerceAtMost(quest.targetEpisodes)}/${quest.targetEpisodes}")
        if (quest.targetComments > 0) parts.add("Komentar: ${commentsDone.coerceAtMost(quest.targetComments)}/${quest.targetComments}")
        if (quest.targetFavorites > 0) parts.add("Favorit: ${favoritesDone.coerceAtMost(quest.targetFavorites)}/${quest.targetFavorites}")
        if (quest.targetLevel > 0) parts.add("Level: ${level.coerceAtMost(quest.targetLevel)}/${quest.targetLevel}")
        return if (parts.isEmpty()) "Selesai" else parts.joinToString(" • ")
    }

    fun isQuestEligible(
        quest: TempestQuest,
        episodesDone: Int = 0,
        commentsDone: Int = 0,
        favoritesDone: Int = 0,
        level: Int = 1
    ): Boolean {
        if (quest.targetEpisodes > 0 && episodesDone < quest.targetEpisodes) return false
        if (quest.targetComments > 0 && commentsDone < quest.targetComments) return false
        if (quest.targetFavorites > 0 && favoritesDone < quest.targetFavorites) return false
        if (quest.targetLevel > 0 && level < quest.targetLevel) return false
        return true
    }

    fun isBorderUnlocked(storage: TempestStorage, borderId: String): Boolean {
        if (borderId == "border_lvl_1") return true
        val level = calculateLevel(storage.totalExp)
        val claimedQuests = storage.getClaimedQuests()
        val unlockedCodes = storage.getUnlockedCodes().map { it.lowercase() }.toSet()

        if (rankMilestones.any { it.borderId == borderId && level >= it.minLevel }) return true
        if (quests.any { it.borderId == borderId && claimedQuests.contains(it.id) }) return true
        if (secretCodes.values.any { it.borderId == borderId && unlockedCodes.contains(it.code.lowercase()) }) return true
        return false
    }

    fun isCommentBgUnlocked(storage: TempestStorage, bgId: String): Boolean {
        if (bgId == "bg_default") return true
        val claimedQuests = storage.getClaimedQuests()
        val unlockedCodes = storage.getUnlockedCodes().map { it.lowercase() }.toSet()

        if (quests.any { it.bgId == bgId && claimedQuests.contains(it.id) }) return true
        if (secretCodes.values.any { it.bgId == bgId && unlockedCodes.contains(it.code.lowercase()) }) return true
        return false
    }

    fun claimQuestReward(storage: TempestStorage, quest: TempestQuest): Boolean {
        if (storage.isQuestClaimed(quest.id)) return false
        val episodesDone = storage.getCompletedEpisodeCount()
        val commentsDone = storage.getTotalCommentCount()
        val favoritesDone = storage.getFavorites().size
        val level = calculateLevel(storage.totalExp)
        if (!isQuestEligible(quest, episodesDone, commentsDone, favoritesDone, level)) return false
        storage.markQuestClaimed(quest.id)
        storage.totalExp = (storage.totalExp + quest.expReward).coerceAtLeast(0)
        return true
    }
}

val TempestQuest.title: String
    get() = name

val TempestQuest.requirementDesc: String
    get() = description

val CosmeticItem.unlockHint: String
    get() = requirementText

fun TempestGamification.claimQuestReward(storage: TempestStorage, quest: TempestQuest): Boolean {
    return ExpTracker(storage).claimQuestReward(quest)
}

fun TempestGamification.allCommentBackgrounds(): List<CosmeticItem> {
    val items = mutableListOf<CosmeticItem>()
    items.add(CosmeticItem("bg_default", "BG Tempest Default", "Bawaan Awal"))
    allQuests().forEach { items.add(CosmeticItem(it.bgId, it.bgName, "Quest: ${it.name}")) }
    secretCodes.values.forEach { items.add(CosmeticItem(it.bgId, it.bgName, "Kode Rahasia: ${it.code}")) }
    return items.distinctBy { it.id }
}

fun TempestGamification.isBorderUnlocked(storage: TempestStorage, borderId: String): Boolean {
    val lvl = calculateLevel(storage.totalExp)
    val claimed = storage.getClaimedQuests()
    val codes = storage.getUnlockedCodes()
    if (rankMilestones.any { it.borderId == borderId && lvl >= it.minLevel }) return true
    if (allQuests().any { it.borderId == borderId && claimed.contains(it.id) }) return true
    if (secretCodes.values.any { it.borderId == borderId && codes.contains(it.code.lowercase()) }) return true
    return borderId == "border_lvl_1"
}

fun TempestGamification.isCommentBgUnlocked(storage: TempestStorage, bgId: String): Boolean {
    if (bgId == "bg_default") return true
    val claimed = storage.getClaimedQuests()
    val codes = storage.getUnlockedCodes()
    if (allQuests().any { it.bgId == bgId && claimed.contains(it.id) }) return true
    if (secretCodes.values.any { it.bgId == bgId && codes.contains(it.code.lowercase()) }) return true
    return false
}
