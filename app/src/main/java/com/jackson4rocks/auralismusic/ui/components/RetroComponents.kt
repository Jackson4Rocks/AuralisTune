package com.jackson4rocks.auralismusic.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun RetroBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = LocalAuralisColors.current
    Box(modifier = modifier.fillMaxSize().background(colors.background)) {
        Canvas(Modifier.fillMaxSize()) {
            val spacing = 10.dp.toPx()
            val radius = 0.7.dp.toPx()
            var y = spacing / 2
            while (y < size.height) {
                var x = spacing / 2
                while (x < size.width) {
                    drawCircle(color = colors.scanline, radius = radius, center = Offset(x, y))
                    x += spacing
                }
                y += spacing
            }
        }
        content()
    }
}

@Composable
fun RetroTitle(text: String, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    val colors = LocalAuralisColors.current
    Text(
        text = text,
        color = colors.primaryText,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        modifier = modifier,
    )
}

@Composable
fun RetroLabel(text: String, modifier: Modifier = Modifier, color: Color? = null) {
    val colors = LocalAuralisColors.current
    Text(
        text = text,
        color = color ?: colors.secondaryText,
        fontFamily = FontFamily.Monospace,
        modifier = modifier,
    )
}

@Composable
fun RetroCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = LocalAuralisColors.current
    Box(
        modifier = modifier
            .border(1.dp, colors.border)
            .background(colors.surface)
            .padding(8.dp),
    ) {
        content()
    }
}

@Composable
fun RetroPill(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalAuralisColors.current
    Box(
        modifier = Modifier
            .border(1.dp, colors.border)
            .background(if (selected) colors.primaryText else colors.surface)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = text,
            color = if (selected) colors.background else colors.primaryText,
            fontFamily = FontFamily.Monospace,
        )
    }
}

@Composable
fun RetroProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val colors = LocalAuralisColors.current
    Box(modifier = modifier.fillMaxWidth().height(4.dp).background(colors.progressUnplayed)) {
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(4.dp).background(colors.progressPlayed))
    }
}

@Composable
fun RetroBottomBar(current: String?, onNavigate: (String) -> Unit) {
    val colors = LocalAuralisColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .border(1.dp, colors.border)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf("home" to "HOME", "explore" to "EXPLORE", "library" to "LIBRARY").forEach { (route, label) ->
            Box(
                modifier = Modifier
                    .background(if (current == route) colors.primaryText else colors.surfaceVariant)
                    .clickable { onNavigate(route) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = label,
                    color = if (current == route) colors.background else colors.primaryText,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
    }
}

@Composable
fun RetroMiniPlayer(
    title: String?,
    artist: String?,
    thumbnail: Any?,
    isPlaying: Boolean,
    progress: Float,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
) {
    val colors = LocalAuralisColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .border(1.dp, colors.border)
            .clickable { onOpen() }
            .padding(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            coil.compose.AsyncImage(model = thumbnail, contentDescription = title, modifier = Modifier.size(40.dp))
            Spacer(Modifier.padding(6.dp))
            Column(Modifier.weight(1f)) {
                Text(title ?: "", color = colors.primaryText, fontFamily = FontFamily.Monospace, maxLines = 1)
                Text(artist ?: "", color = colors.secondaryText, fontFamily = FontFamily.Monospace, maxLines = 1)
            }
            Box(
                modifier = Modifier
                    .border(1.dp, colors.border)
                    .background(colors.surfaceVariant)
                    .clickable { onToggle() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(if (isPlaying) "PAUSE" else "PLAY", color = colors.primaryText, fontFamily = FontFamily.Monospace)
            }
        }
        Spacer(Modifier.height(4.dp))
        RetroProgressBar(progress)
    }
}

@Composable
fun RetroArtworkFrame(thumbnail: Any?, modifier: Modifier = Modifier) {
    val colors = LocalAuralisColors.current
    Box(modifier = modifier.border(2.dp, colors.border).padding(4.dp).border(1.dp, colors.border)) {
        coil.compose.AsyncImage(model = thumbnail, contentDescription = null, modifier = Modifier.fillMaxSize())
    }
}