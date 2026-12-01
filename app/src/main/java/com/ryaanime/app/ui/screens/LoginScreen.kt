package com.ryaanime.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.ryaanime.app.data.local.TempestStorage
import com.ryaanime.app.gamification.TempestGamification
import com.ryaanime.app.ui.components.TempestAvatarWithBorder
import com.ryaanime.app.ui.components.findDrawableResId
import com.ryaanime.app.ui.theme.OctagramGold
import com.ryaanime.app.ui.theme.RimuruSlimeCyan
import com.ryaanime.app.ui.theme.TempestAbyss
import com.ryaanime.app.ui.theme.TempestCard
import com.ryaanime.app.ui.theme.TempestTextSecondary

@Composable
fun LoginScreen(
    storage: TempestStorage,
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val bgLoginResId = remember { findDrawableResId(context, "bg_login") }

    var isRegisterMode by remember { mutableStateOf(storage.passwordHash.isBlank()) }
    var nameInput by remember { mutableStateOf(if (storage.username == "Warga Tempest") "" else storage.username) }
    var passwordInput by remember { mutableStateOf("") }
    var secretCodeInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val matchedSecret = remember(secretCodeInput) {
        TempestGamification.secretCodes[secretCodeInput.trim().lowercase()]
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TempestAbyss)
    ) {
        if (bgLoginResId != 0) {
            Image(
                painter = painterResource(id = bgLoginResId),
                contentDescription = "Background Jura Tempest",
                contentScale = ContentScale.Crop,
                alpha = 0.25f,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0B1F3A), TempestAbyss)
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            TempestAvatarWithBorder(
                avatarUri = storage.avatarUri,
                borderId = matchedSecret?.borderId ?: storage.activeBorderId,
                size = 84.dp,
                allowGalleryPick = false,
                onPickImage = null
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "RYAANIME • JURA TEMPEST",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = RimuruSlimeCyan
            )
            Text(
                text = "Gerbang Warga Federasi",
                style = MaterialTheme.typography.bodyMedium,
                color = TempestTextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = !isRegisterMode,
                    onClick = {
                        isRegisterMode = false
                        errorMessage = null
                    },
                    label = { Text("Masuk Warga") }
                )
                FilterChip(
                    selected = isRegisterMode,
                    onClick = {
                        isRegisterMode = true
                        errorMessage = null
                    },
                    label = { Text("Daftar Warga") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TempestCard.copy(alpha = 0.92f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Nama Warga") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text("Kata Sandi") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = secretCodeInput,
                    onValueChange = { secretCodeInput = it },
                    label = { Text("Kode Rahasia (Opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (matchedSecret != null) {
                    Text(
                        text = "Kode aktif: ${matchedSecret.themeName} (${matchedSecret.title})",
                        style = MaterialTheme.typography.bodySmall,
                        color = OctagramGold,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                Button(
                    onClick = {
                        val cleanName = nameInput.trim()
                        if (cleanName.isBlank() || passwordInput.isBlank()) {
                            errorMessage = "Nama warga dan kata sandi wajib diisi."
                            return@Button
                        }

                        if (!isRegisterMode && storage.passwordHash.isNotBlank() && passwordInput != storage.passwordHash) {
                            errorMessage = "Kata sandi tidak sesuai."
                            return@Button
                        }

                        storage.username = cleanName
                        storage.passwordHash = passwordInput

                        val codeKey = secretCodeInput.trim().lowercase()
                        val secret = TempestGamification.secretCodes[codeKey]
                        if (secret != null) {
                            storage.addUnlockedCode(codeKey)
                            storage.activeTitle = secret.title
                            storage.activeBorderId = secret.borderId
                            storage.activeBgId = secret.bgId
                        }

                        storage.isLoggedIn = true
                        onLoginSuccess()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RimuruSlimeCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = if (isRegisterMode) "Daftar & Masuk" else "Masuk ke Tempest",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
