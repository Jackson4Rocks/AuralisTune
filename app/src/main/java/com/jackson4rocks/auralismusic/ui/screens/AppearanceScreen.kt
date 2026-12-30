package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.ui.theme.AuralisThemes
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun AppearanceScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val theme by settingsRepo.themeName.collectAsState(initial = "CRT Ivory")
    val scanlines by settingsRepo.scanlines.collectAsState(initial = 0.65f)
    val dither by settingsRepo.dither.collectAsState(initial = 1f)
    val fontScale by settingsRepo.fontScale.collectAsState(initial = 1f)
    val amoled by settingsRepo.amoled.collectAsState(initial = true)
    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        Text("APPEARANCE", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        AuralisThemes.all.forEach { spec ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(spec.name, color = colors.primaryText, fontFamily = FontFamily.Monospace)
                Button(onClick = { scope.launch { settingsRepo.setThemeName(spec.name) } }) {
                    Text(if (theme == spec.name) "ACTIVE" else "APPLY", fontFamily = FontFamily.Monospace)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Scanlines", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Slider(value = scanlines, onValueChange = { scope.launch { settingsRepo.setScanlines(it) } })
        Text("Dithering", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Slider(value = dither, onValueChange = { scope.launch { settingsRepo.setDither(it) } })
        Text("Font scale", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Slider(value = fontScale, onValueChange = { scope.launch { settingsRepo.setFontScale(it) } })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("AMOLED", color = colors.primaryText, fontFamily = FontFamily.Monospace)
            Switch(checked = amoled, onCheckedChange = { scope.launch { settingsRepo.setAmoled(it) } })
        }
    }
}