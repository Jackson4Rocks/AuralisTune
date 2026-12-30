package com.jackson4rocks.auralismusic.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun RetroBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = LocalAuralisColors.current
    Box(modifier = modifier.fillMaxSize().background(colors.background)) {
        Canvas(Modifier.fillMaxSize()) {
            val spacing = 12.dp.toPx()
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
        fontSize = size.value.sp,
        lineHeight = (size.value * 1.15f).sp,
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
        fontSize = 12.sp,
        lineHeight = 15.sp,
        modifier = modifier,
    )
}

@Composable
fun RetroTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    trailing: @Composable BoxScope.() -> Unit = {},
) {
    val colors = LocalAuralisColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Text(
                text = "←",
                color = colors.primaryText,
                fontFamily = FontFamily.Monospace,
                fontSize = 22.sp,
                modifier = Modifier.clickable { onBack() }.padding(end = 12.dp),
            )
        }
        RetroTitle(title, modifier = Modifier.weight(1f), size = 18.dp)
        Box(content = trailing)
    }
}

@Composable
fun RetroScreen(
    title: String,
    onBack: (() -> Unit)? = null,
    trailing: @Composable BoxScope.() -> Unit = {},
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalAuralisColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        RetroTopBar(title = title, onBack = onBack, trailing = trailing)
        content()
        Spacer(Modifier.height(88.dp))
    }
}

@Composable
fun RetroCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = LocalAuralisColors.current
    Box(
        modifier = modifier
            .border(1.dp, colors.border)
            .background(colors.surface)
            .padding(10.dp),
    ) {
        content()
    }
}

@Composable
fun RetroButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
) {
    val colors = LocalAuralisColors.current
    Box(
        modifier = modifier
            .border(1.dp, colors.border)
            .background(if (selected) colors.primaryText else colors.surfaceVariant)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) colors.background else colors.primaryText,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
        )
    }
}

@Composable
fun RetroPill(text: String, selected: Boolean, onClick: () -> Unit) {
    RetroButton(text = text, onClick = onClick, selected = selected)
}

@Composable
fun RetroProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val colors = LocalAuralisColors.current
    Box(modifier = modifier.fillMaxWidth().height(4.dp).background(colors.progressUnplayed)) {
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(4.dp).background(colors.progressPlayed))
    }
}

@Composable
fun RetroSettingRow(
    title: String,
    subtitle: String? = null,
    trailing: @Composable () -> Unit = {},
) {
    val colors = LocalAuralisColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = colors.primaryText, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
            if (subtitle != null) {
                Text(subtitle, color = colors.secondaryText, fontFamily = FontFamily.Monospace, fontSize = 11.sp, lineHeight = 14.sp)
            }
        }
        trailing()
    }
}

@Composable
fun RetroDivider() {
    val colors = LocalAuralisColors.current
    Box(Modifier.fillMaxWidth().height(1.dp).background(colors.border).padding(vertical = 4.dp))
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
        val tabs = listOf(
            Triple("home", "HOME", Icons.Filled.Home),
            Triple("explore", "EXPLORE", Icons.Filled.Explore),
            Triple("library", "LIBRARY", Icons.Filled.LibraryMusic),
        )
        tabs.forEach { (route, label, icon) ->
            val selected = current == route
            Column(
                modifier = Modifier
                    .clickable { onNavigate(route) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) colors.primaryText else colors.secondaryText,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = label,
                    color = if (selected) colors.primaryText else colors.secondaryText,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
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
    if (title == null) return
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
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = colors.primaryText, fontFamily = FontFamily.Monospace, fontSize = 13.sp, maxLines = 1)
                Text(artist ?: "", color = colors.secondaryText, fontFamily = FontFamily.Monospace, fontSize = 11.sp, maxLines = 1)
            }
            Box(
                modifier = Modifier
                    .border(1.dp, colors.border)
                    .background(colors.surfaceVariant)
                    .clickable { onToggle() }
                    .padding(8.dp),
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = colors.primaryText,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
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

@Composable
fun RetroCircleButton(text: String, onClick: () -> Unit, size: Dp = 44.dp) {
    val colors = LocalAuralisColors.current
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .border(1.dp, colors.primaryText)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = colors.primaryText, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
    }
}