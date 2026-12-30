package com.jackson4rocks.auralismusic.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AuralisColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accent: Color,
    val border: Color,
    val progressPlayed: Color,
    val progressUnplayed: Color,
    val scanline: Color,
)

data class AuralisThemeSpec(
    val name: String,
    val colors: AuralisColors,
)

val LocalAuralisColors = staticCompositionLocalOf<AuralisColors> {
    error("No AuralisColors provided")
}
val LocalAuralisThemeName = staticCompositionLocalOf { "CRT Ivory" }

object AuralisThemes {
    val Obsidian = AuralisThemeSpec(
        "Obsidian",
        AuralisColors(
            background = Color(0xFF0B0B0F),
            surface = Color(0xFF14141A),
            surfaceVariant = Color(0xFF1E1E26),
            primaryText = Color(0xFFE8E8F0),
            secondaryText = Color(0xFF9A9AA8),
            accent = Color(0xFF8B7CF6),
            border = Color(0xFF2A2A35),
            progressPlayed = Color(0xFF8B7CF6),
            progressUnplayed = Color(0xFF2A2A35),
            scanline = Color(0x22FFFFFF),
        ),
    )
    val CatppuccinMocha = AuralisThemeSpec(
        "Catppuccin Mocha",
        AuralisColors(
            background = Color(0xFF1E1E2E),
            surface = Color(0xFF181825),
            surfaceVariant = Color(0xFF313244),
            primaryText = Color(0xFFCDD6F4),
            secondaryText = Color(0xFFA6ADC8),
            accent = Color(0xFFCBA6F7),
            border = Color(0xFF45475A),
            progressPlayed = Color(0xFFCBA6F7),
            progressUnplayed = Color(0xFF45475A),
            scanline = Color(0x22FFFFFF),
        ),
    )
    val GruvboxDark = AuralisThemeSpec(
        "Gruvbox Dark",
        AuralisColors(
            background = Color(0xFF1D2021),
            surface = Color(0xFF282828),
            surfaceVariant = Color(0xFF3C3836),
            primaryText = Color(0xFFEBDBB2),
            secondaryText = Color(0xFFBDAE93),
            accent = Color(0xFFFE8019),
            border = Color(0xFF504945),
            progressPlayed = Color(0xFFFE8019),
            progressUnplayed = Color(0xFF504945),
            scanline = Color(0x22FFFFFF),
        ),
    )
    val TokyoNight = AuralisThemeSpec(
        "Tokyo Night",
        AuralisColors(
            background = Color(0xFF1A1B26),
            surface = Color(0xFF16161E),
            surfaceVariant = Color(0xFF24283B),
            primaryText = Color(0xFFC0CAF5),
            secondaryText = Color(0xFF9AA5CE),
            accent = Color(0xFF7AA2F7),
            border = Color(0xFF414868),
            progressPlayed = Color(0xFF7AA2F7),
            progressUnplayed = Color(0xFF414868),
            scanline = Color(0x22FFFFFF),
        ),
    )
    val Amoled = AuralisThemeSpec(
        "AMOLED",
        AuralisColors(
            background = Color(0xFF000000),
            surface = Color(0xFF000000),
            surfaceVariant = Color(0xFF0A0A0A),
            primaryText = Color(0xFFFFFFFF),
            secondaryText = Color(0xFFB0B0B0),
            accent = Color(0xFFFFFFFF),
            border = Color(0xFF1F1F1F),
            progressPlayed = Color(0xFFFFFFFF),
            progressUnplayed = Color(0xFF1F1F1F),
            scanline = Color(0x11FFFFFF),
        ),
    )
    val CrtIvory = AuralisThemeSpec(
        "CRT Ivory",
        AuralisColors(
            background = Color(0xFF000000),
            surface = Color(0xFF000000),
            surfaceVariant = Color(0xFF0A0A0A),
            primaryText = Color(0xFFE3DECC),
            secondaryText = Color(0xFFB8B29E),
            accent = Color(0xFFE3DECC),
            border = Color(0xFFE3DECC),
            progressPlayed = Color(0xFFE3DECC),
            progressUnplayed = Color(0xFF3A3A3A),
            scanline = Color(0x22E3DECC),
        ),
    )
    val Dracula = AuralisThemeSpec(
        "Dracula",
        AuralisColors(
            background = Color(0xFF282A36),
            surface = Color(0xFF21222C),
            surfaceVariant = Color(0xFF343746),
            primaryText = Color(0xFFF8F8F2),
            secondaryText = Color(0xFFBFBFBF),
            accent = Color(0xFFBD93F9),
            border = Color(0xFF44475A),
            progressPlayed = Color(0xFFBD93F9),
            progressUnplayed = Color(0xFF44475A),
            scanline = Color(0x22FFFFFF),
        ),
    )
    val Nord = AuralisThemeSpec(
        "Nord",
        AuralisColors(
            background = Color(0xFF2E3440),
            surface = Color(0xFF242933),
            surfaceVariant = Color(0xFF3B4252),
            primaryText = Color(0xFFECEFF4),
            secondaryText = Color(0xFFD8DEE9),
            accent = Color(0xFF88C0D0),
            border = Color(0xFF4C566A),
            progressPlayed = Color(0xFF88C0D0),
            progressUnplayed = Color(0xFF4C566A),
            scanline = Color(0x22FFFFFF),
        ),
    )
    val Monochrome = AuralisThemeSpec(
        "Monochrome",
        AuralisColors(
            background = Color(0xFF000000),
            surface = Color(0xFF000000),
            surfaceVariant = Color(0xFF111111),
            primaryText = Color(0xFFFFFFFF),
            secondaryText = Color(0xFF888888),
            accent = Color(0xFFFFFFFF),
            border = Color(0xFFFFFFFF),
            progressPlayed = Color(0xFFFFFFFF),
            progressUnplayed = Color(0xFF333333),
            scanline = Color(0x11FFFFFF),
        ),
    )
    val TerminalGreen = AuralisThemeSpec(
        "Terminal Green",
        AuralisColors(
            background = Color(0xFF000000),
            surface = Color(0xFF000000),
            surfaceVariant = Color(0xFF0A0F0A),
            primaryText = Color(0xFF33FF33),
            secondaryText = Color(0xFF1FAF1F),
            accent = Color(0xFF33FF33),
            border = Color(0xFF33FF33),
            progressPlayed = Color(0xFF33FF33),
            progressUnplayed = Color(0xFF1A3A1A),
            scanline = Color(0x2233FF33),
        ),
    )
    val VintageAmber = AuralisThemeSpec(
        "Vintage Amber",
        AuralisColors(
            background = Color(0xFF000000),
            surface = Color(0xFF000000),
            surfaceVariant = Color(0xFF0F0A00),
            primaryText = Color(0xFFFFB000),
            secondaryText = Color(0xFFCC8800),
            accent = Color(0xFFFFB000),
            border = Color(0xFFFFB000),
            progressPlayed = Color(0xFFFFB000),
            progressUnplayed = Color(0xFF3A2A00),
            scanline = Color(0x22FFB000),
        ),
    )

    val all: List<AuralisThemeSpec> = listOf(
        CrtIvory, Obsidian, CatppuccinMocha, GruvboxDark, TokyoNight, Amoled, Dracula,
        Nord, Monochrome, TerminalGreen, VintageAmber,
    )
}

@Composable
fun AuralisTheme(themeName: String, content: @Composable () -> Unit) {
    val spec = AuralisThemes.all.firstOrNull { it.name == themeName } ?: AuralisThemes.CrtIvory
    CompositionLocalProvider(
        LocalAuralisColors provides spec.colors,
        LocalAuralisThemeName provides spec.name,
    ) {
        content()
    }
}