package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.jackson4rocks.auralismusic.data.AccountRepository
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.ui.components.RetroButton
import com.jackson4rocks.auralismusic.ui.components.RetroLabel
import com.jackson4rocks.auralismusic.ui.components.RetroScreen
import com.jackson4rocks.auralismusic.ui.components.RetroSettingRow
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun AccountScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val context = LocalContext.current
    val accountRepo = remember { AccountRepository(context) }
    val scope = rememberCoroutineScope()
    var cookie by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { status = if (InnerTubeHolder.innerTube.hasSapCookieAuth()) "Signed in" else "Signed out" }

    RetroScreen(title = "ACCOUNT", onBack = { if (!navController.popBackStack()) navController.navigate("settings") }) {
        RetroLabel("YOUTUBE MUSIC SESSION")
        RetroSettingRow("Status", status) {
            RetroLabel(if (status == "Signed in") "●" else "○", color = colors.primaryText)
        }
        RetroLabel("The authentication cookie is stored encrypted and is never shown in full.")
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = cookie,
            onValueChange = { cookie = it },
            label = { Text("Paste YouTube Music cookie", color = colors.secondaryText) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Spacer(Modifier.height(8.dp))
        RetroButton("SIGN IN", {
            InnerTubeHolder.applyCookie(cookie.trim().takeIf { it.isNotEmpty() })
            accountRepo.setCookie(cookie.trim().takeIf { it.isNotEmpty() })
            status = if (InnerTubeHolder.innerTube.hasSapCookieAuth()) "Signed in" else "Signed out"
            cookie = ""
        })
        Spacer(Modifier.height(8.dp))
        RetroButton("SIGN OUT", {
            InnerTubeHolder.applyCookie(null)
            accountRepo.clear()
            status = "Signed out"
        })
    }
}