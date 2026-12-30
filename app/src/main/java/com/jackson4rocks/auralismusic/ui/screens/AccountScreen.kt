package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.jackson4rocks.auralismusic.data.AccountRepository
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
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
    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        Text("ACCOUNT", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        Text(status, color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = cookie, onValueChange = { cookie = it }, label = { Text("YouTube Music cookie", color = colors.secondaryText) }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            InnerTubeHolder.applyCookie(cookie.trim().takeIf { it.isNotEmpty() })
            accountRepo.setCookie(cookie.trim().takeIf { it.isNotEmpty() })
            status = if (InnerTubeHolder.innerTube.hasSapCookieAuth()) "Signed in" else "Signed out"
            cookie = ""
        }) { Text("Sign in", fontFamily = FontFamily.Monospace) }
        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            InnerTubeHolder.applyCookie(null)
            accountRepo.clear()
            status = "Signed out"
        }) { Text("Sign out", fontFamily = FontFamily.Monospace) }
    }
}