package com.ryaanime.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.ryaanime.app.ui.theme.MilimCrimson
import com.ryaanime.app.ui.theme.OctagramGold
import com.ryaanime.app.ui.theme.RimuruSlimeCyan
import com.ryaanime.app.ui.theme.TempestAbyss
import com.ryaanime.app.ui.theme.TempestCard
import com.ryaanime.app.ui.theme.TempestSurface
import com.ryaanime.app.ui.theme.TempestTextSecondary

private const val SUPPORT_EMAIL = "ryaaeulah12@gmail.com"
private const val SUPPORT_WA_GROUP = "https://chat.whatsapp.com/Jm3MgGSBiCJFO2PgQfMjMg"

@Composable
fun ProfileScreen(
    storage: TempestStorage,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    var usernameInput by remember { mutableStateOf(storage.getUsername()) }
    var avatarUri by remember { mutableStateOf(storage.getAvatarUri()) }
    var selectedTitle by remember { mutableStateOf(storage.getActiveTitle()) }

    val exp = remember { storage.getExp() }
    val level = remember(exp) { TempestGamification.calculateLevel(exp) }
    val availableTitles = remember(level) {
        TempestGamification.availableTitlesForUser(storage, level)
    }
    val activeBorderId = remember { storage.getActiveBorderId() }

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            avatarUri = uri.toString()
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
            Text(
                text = "Pengaturan Profil Warga",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(TempestCard)
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TempestAvatarWithBorder(
                    avatarUri = avatarUri,
                    borderId = activeBorderId,
                    size = 84.dp,
                    allowGalleryPick = true,
                    onPickImage = { mediaPickerLauncher.launch("image/*") }
                )
                Text(
                    text = "Level $level • $exp EXP",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = RimuruSlimeCyan
                )
                OutlinedButton(
                    onClick = { mediaPickerLauncher.launch("image/*") },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Pilih Foto / GIF dari Galeri",
                        color = RimuruSlimeCyan,
                        fontWeight = FontWeight.SemiBold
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Nama Pengguna",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = RimuruSlimeCyan
                )
                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = { usernameInput = it },
                    placeholder = { Text("Masukkan nama warga...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Pilih Title Aktif",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = RimuruSlimeCyan
                )
                availableTitles.forEach { titleOption ->
                    val isSelected = selectedTitle == titleOption
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) RimuruSlimeCyan.copy(alpha = 0.2f) else TempestSurface)
                            .clickable { selectedTitle = titleOption }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = titleOption,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) OctagramGold else Color.White
                        )
                        if (isSelected) {
                            Text(
                                text = "Dipilih",
                                style = MaterialTheme.typography.labelSmall,
                                color = RimuruSlimeCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val cleanName = usernameInput.trim().ifBlank { "Tempest Citizen" }
                    storage.saveProfile(
                        username = cleanName,
                        avatarUri = avatarUri,
                        activeTitle = selectedTitle
                    )
                    usernameInput = cleanName
                    Toast.makeText(context, "Perubahan profil disimpan.", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RimuruSlimeCyan,
                    contentColor = TempestAbyss
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Simpan Perubahan", fontWeight = FontWeight.Bold)
            }
        }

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
                    text = "Pusat Laporan & Bantuan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = RimuruSlimeCyan
                )
                Text(
                    text = "Laporkan bug atau minta bantuan melalui grup WhatsApp maupun email resmi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TempestTextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(SUPPORT_WA_GROUP))
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Grup WA", color = RimuruSlimeCyan, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:$SUPPORT_EMAIL")
                                putExtra(Intent.EXTRA_SUBJECT, "Laporan Bug RYAANIME")
                            }
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Gmail", color = OctagramGold, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        storage.logout()
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MilimCrimson,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text("Logout", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
