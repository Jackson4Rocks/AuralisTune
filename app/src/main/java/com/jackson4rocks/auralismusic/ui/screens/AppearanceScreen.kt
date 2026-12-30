package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.ui.components.RetroDivider
import com.jackson4rocks.auralismusic.ui.components.RetroLabel
import com.jackson4rocks.auralismusic.ui.components.RetroScreen
import com.jackson4rocks.auralismusic.ui.components.RetroSettingRow
import com.jackson4rocks.auralismusic.ui.theme.AuralisThemes
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun AppearanceScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val scope = rememberCoroutineScope()
    val theme by settingsRepo.themeName.collectAsState(initial = "CRT Ivory")
    val scanlines by settingsRepo.scanlines.collectAsState(initial = 0.65f)
    val dither by settingsRepo.dither.collectAsState(initial = 1f)
    val fontScale by settingsRepo.fontScale.collectAsState(initial = 1f)
    val amoled by settingsRepo.amoled.collectAsState(initial = true)

    RetroScreen(title = "APPEARANCE", onBack = { if (!navController.popBackStack()) navController.navigate("settings") }) {
        RetroLabel("THEMES")
        AuralisThemes.all.chunked(4).forEach { rowThemes ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowThemes.forEach { spec ->
                    Column(
                        modifier = Modifier.weight(1f).clickable { scope.launch { settingsRepo.setThemeName(spec.name) } },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .border(if (theme == spec.name) 2.dp else 1.dp, if (theme == spec.name) colors.accent else colors.border)
                                .padding(4.dp),
                        ) {
                            Box(Modifier.fillMaxWidth().height(40.dp).border(1.dp, spec.colors.border).padding(4.dp)) {
                                Box(Modifier.fillMaxWidth().height(32.dp).border(1.dp, spec.colors.primaryText))
                            }
                            if (theme == spec.name) {
                                Text("✓", color = spec.colors.primaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.Center))
                            }
                        }
                        RetroLabel(spec.name, modifier = Modifier.padding(top = 4.dp), color = if (theme == spec.name) colors.primaryText else colors.secondaryText)
                    }
                }
                repeat(4 - rowThemes.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(10.dp))
        }
        RetroDivider()
        RetroLabel("DISPLAY")
        RetroSettingRow("Scanlines", String.format("%d%%", (scanlines * 100).toInt())) {
            Slider(value = scanlines, onValueChange = { scope.launch { settingsRepo.setScanlines(it) } }, modifier = Modifier.fillMaxWidth(0.45f))
        }
        RetroSettingRow("Dithering", String.format("%d%%", (dither * 100).toInt())) {
            Slider(value = dither, onValueChange = { scope.launch { settingsRepo.setDither(it) } }, modifier = Modifier.fillMaxWidth(0.45f))
        }
        RetroSettingRow("Font scale", String.format("%.1fx", fontScale)) {
            Slider(value = fontScale, onValueChange = { scope.launch { settingsRepo.setFontScale(it) } }, valueRange = 0.8f..1.4f, modifier = Modifier.fillMaxWidth(0.45f))
        }
        RetroSettingRow("AMOLED black", "Use pure black backgrounds") {
            Switch(checked = amoled, onCheckedChange = { scope.launch { settingsRepo.setAmoled(it) } })
        }
    }
}