package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.HighlightColor
import com.example.data.model.Testament
import com.example.ui.theme.ApocryphaContainerDark
import com.example.ui.theme.ApocryphaContainerLight
import com.example.ui.theme.ApocryphaOnContainerDark
import com.example.ui.theme.ApocryphaOnContainerLight
import com.example.ui.theme.ApocryphaPlum
import com.example.ui.theme.ApocryphaPlumLight
import com.example.ui.theme.HighlightGold
import com.example.ui.theme.HighlightLapis
import com.example.ui.theme.HighlightOlive
import com.example.ui.theme.HighlightTerracotta

@Composable
fun testamentAccentColor(testament: Testament): Color = when (testament) {
    Testament.OLD -> MaterialTheme.colorScheme.secondary
    Testament.NEW -> MaterialTheme.colorScheme.tertiary
    Testament.APOCRYPHA -> if (isDarkSurface()) ApocryphaPlumLight else ApocryphaPlum
}

@Composable
fun testamentContainerColor(testament: Testament): Color = when (testament) {
    Testament.OLD -> MaterialTheme.colorScheme.secondaryContainer
    Testament.NEW -> MaterialTheme.colorScheme.tertiaryContainer
    Testament.APOCRYPHA -> if (isDarkSurface()) ApocryphaContainerDark else ApocryphaContainerLight
}

@Composable
fun testamentOnContainerColor(testament: Testament): Color = when (testament) {
    Testament.OLD -> MaterialTheme.colorScheme.onSecondaryContainer
    Testament.NEW -> MaterialTheme.colorScheme.onTertiaryContainer
    Testament.APOCRYPHA -> if (isDarkSurface()) ApocryphaOnContainerDark else ApocryphaOnContainerLight
}

@Composable
private fun isDarkSurface(): Boolean {
    val bg = MaterialTheme.colorScheme.background
    return (0.299f * bg.red + 0.587f * bg.green + 0.114f * bg.blue) < 0.5f
}

fun highlightColorValue(highlight: HighlightColor): Color? = when (highlight) {
    HighlightColor.NONE -> null
    HighlightColor.GOLD -> HighlightGold
    HighlightColor.OLIVE -> HighlightOlive
    HighlightColor.LAPIS -> HighlightLapis
    HighlightColor.TERRACOTTA -> HighlightTerracotta
}

@Composable
fun TestamentBadge(
    testament: Testament,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val containerColor = testamentContainerColor(testament)
    val contentColor = testamentOnContainerColor(testament)
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.5.dp, testamentAccentColor(testament).copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(testamentAccentColor(testament))
            )
            Text(
                text = if (compact) {
                    testament.shortLabel
                } else {
                    "${testament.shortLabel} · ${testament.languageLabel}"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor,
                modifier = Modifier.padding(start = 5.dp)
            )
        }
    }
}
