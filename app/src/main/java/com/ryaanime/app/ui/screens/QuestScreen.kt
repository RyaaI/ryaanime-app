package com.ryaanime.app.ui.screens

import com.ryaanime.app.gamification.unlockHint
import com.ryaanime.app.gamification.requirementDesc
import com.ryaanime.app.gamification.title
import com.ryaanime.app.gamification.QuestTier
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ryaanime.app.data.local.TempestStorage
import com.ryaanime.app.gamification.TempestGamification
import com.ryaanime.app.ui.components.TempestAvatarWithBorder
import com.ryaanime.app.ui.components.TempestCommentCardBackground
import com.ryaanime.app.ui.theme.OctagramGold
import com.ryaanime.app.ui.theme.RimuruSlimeCyan
import com.ryaanime.app.ui.theme.TempestAbyss
import com.ryaanime.app.ui.theme.TempestCard
import com.ryaanime.app.ui.theme.TempestSurface
import com.ryaanime.app.ui.theme.TempestTextSecondary

@Composable
fun QuestScreen(storage: TempestStorage) {
    val context = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var activeBorderId by remember(refreshTick) { mutableStateOf(storage.getActiveBorderId()) }
    var activeBgId by remember(refreshTick) { mutableStateOf(storage.getActiveCommentBgId()) }

    val completedEpisodes = remember(refreshTick) { storage.getCompletedEpisodeCount() }
    val commentCount = remember(refreshTick) { storage.getTotalCommentCount() }
    val favoriteCount = remember(refreshTick) { storage.getFavorites().size }
    val currentLevel = remember(refreshTick) { TempestGamification.calculateLevel(storage.getExp()) }

    val quests = remember { TempestGamification.allQuests() }
    val borderCatalog = remember { TempestGamification.allBorders() }
    val bgCatalog = remember { TempestGamification.allCommentBackgrounds() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TempestAbyss)
    ) {
        Text(
            text = "Quest & Kosmetik Tempest",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp)
        )

        TabRow(
            selectedTabIndex = subTab,
            containerColor = TempestSurface,
            contentColor = RimuruSlimeCyan
        ) {
            Tab(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                text = { Text("Quest (6)", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                text = { Text("Border", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = subTab == 2,
                onClick = { subTab = 2 },
                text = { Text("Background", fontWeight = FontWeight.SemiBold) }
            )
        }

        when (subTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(quests) { quest ->
                        val isClaimed = storage.isQuestClaimed(quest.id)
                        val progressText = TempestGamification.questProgressText(
                            quest = quest,
                            episodesDone = completedEpisodes,
                            commentsDone = commentCount,
                            favoritesDone = favoriteCount,
                            level = currentLevel
                        )
                        val isEligible = TempestGamification.isQuestEligible(
                            quest = quest,
                            episodesDone = completedEpisodes,
                            commentsDone = commentCount,
                            favoritesDone = favoriteCount,
                            level = currentLevel
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(TempestCard)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "[${quest.tier}] ${quest.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (quest.tier == QuestTier.EXTREME) OctagramGold else RimuruSlimeCyan,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "+${quest.expReward} EXP",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OctagramGold
                                )
                            }
                            Text(
                                text = quest.requirementDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Hadiah: ${quest.borderName} + ${quest.bgName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TempestTextSecondary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = progressText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RimuruSlimeCyan
                                )
                                Button(
                                    onClick = {
                                        val claimed = TempestGamification.claimQuestReward(storage, quest)
                                        if (claimed) {
                                            refreshTick += 1
                                            Toast.makeText(
                                                context,
                                                "Quest selesai! +${quest.expReward} EXP",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    enabled = !isClaimed && isEligible,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RimuruSlimeCyan,
                                        contentColor = TempestAbyss
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = when {
                                            isClaimed -> "Diklaim"
                                            isEligible -> "Klaim Hadiah"
                                            else -> "Belum Selesai"
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(borderCatalog) { borderItem ->
                        val unlocked = TempestGamification.isBorderUnlocked(storage, borderItem.id)
                        val equipped = activeBorderId == borderItem.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(TempestCard)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TempestAvatarWithBorder(
                                avatarUri = storage.getAvatarUri(),
                                borderId = borderItem.id,
                                size = 56.dp,
                                allowGalleryPick = false,
                                onPickImage = null
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = borderItem.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = borderItem.unlockHint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TempestTextSecondary
                                )
                            }
                            if (equipped) {
                                OutlinedButton(
                                    onClick = {},
                                    enabled = false,
                                    border = BorderStroke(1.dp, RimuruSlimeCyan),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Aktif", color = RimuruSlimeCyan)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        storage.setActiveBorderId(borderItem.id)
                                        refreshTick += 1
                                        Toast.makeText(
                                            context,
                                            "Border ${borderItem.name} dipasang",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    enabled = unlocked,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RimuruSlimeCyan,
                                        contentColor = TempestAbyss
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (unlocked) "Pakai" else "Terkunci",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(bgCatalog) { bgItem ->
                        val unlocked = TempestGamification.isCommentBgUnlocked(storage, bgItem.id)
                        val equipped = activeBgId == bgItem.id

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(TempestCard)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = bgItem.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = bgItem.unlockHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = TempestTextSecondary
                            )
                            TempestCommentCardBackground(
                                bgId = bgItem.id,
                                borderId = activeBorderId,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text(
                                        text = "Pratinjau Komentar Warga Tempest",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = OctagramGold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Aura Tempest menyatu dengan gaya komentar ini.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = {
                                        storage.setActiveCommentBgId(bgItem.id)
                                        refreshTick += 1
                                        Toast.makeText(
                                            context,
                                            "Background ${bgItem.name} dipasang",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    enabled = unlocked && !equipped,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RimuruSlimeCyan,
                                        contentColor = TempestAbyss
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = when {
                                            equipped -> "Aktif"
                                            unlocked -> "Pakai"
                                            else -> "Terkunci"
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
