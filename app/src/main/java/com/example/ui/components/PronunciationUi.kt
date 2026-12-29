package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.ViewModule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.AudioPlaybackState
import com.example.data.remote.AudioStatus
import com.example.ui.theme.PronunciationSansFamily

/**
 * Renders PT-BR syllabic phonetic pronunciation guides (e.g. "be-re-SHIT ba-RÁ")
 * using Atkinson Hyperlegible for clear letter differentiation, with stressed
 * syllables highlighted in Bold + accent color + subtle underline.
 */
@Composable
fun PhoneticGuideText(
    phoneticText: String,
    accentColor: Color,
    fontSize: TextUnit = 15.5.sp,
    lineHeight: TextUnit = 23.sp,
    modifier: Modifier = Modifier
) {
    val baseColor = MaterialTheme.colorScheme.onSurface
    val separatorColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    val styled = remember(phoneticText, accentColor, baseColor, separatorColor) {
        buildPhoneticAnnotatedString(phoneticText, accentColor, baseColor, separatorColor)
    }
    Text(
        text = styled,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = PronunciationSansFamily,
            fontSize = fontSize,
            lineHeight = lineHeight,
            letterSpacing = 0.45.sp
        ),
        modifier = modifier
    )
}

/**
 * Upright, ultra-legible Latin transliteration text (replaces cramped italic serif).
 */
@Composable
fun TransliterationLine(
    text: String,
    color: Color,
    fontSize: TextUnit = 15.sp,
    lineHeight: TextUnit = 22.sp,
    fontWeight: FontWeight = FontWeight.Medium,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        fontFamily = PronunciationSansFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        lineHeight = lineHeight,
        letterSpacing = 0.35.sp,
        color = color,
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier
    )
}

/**
 * Organized PT-BR pronunciation block for verses.
 * Defaults to a clean word-by-word pill layout (LTR) so every word and stressed
 * syllable is instantly readable, with a toggle to switch to flowing line view.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrganizedPronunciationBlock(
    phoneticText: String,
    traditionLabel: String,
    accentColor: Color,
    isHebrewRtlSource: Boolean = false,
    fontScale: Float = 1f,
    testTag: String = "organized_pronunciation_block",
    modifier: Modifier = Modifier
) {
    var byWordMode by remember(phoneticText) { mutableStateOf(true) }
    val words = remember(phoneticText) {
        phoneticText.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    val canToggle = words.size > 1

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.32f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header row: label + tradition badge + layout toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RecordVoiceOver,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "PRONÚNCIA PT-BR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PronunciationSansFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            ),
                            color = accentColor,
                            maxLines = 1
                        )
                        Text(
                            text = traditionLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PronunciationSansFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (canToggle) {
                    TextButton(
                        onClick = { byWordMode = !byWordMode },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${testTag}_toggle")
                    ) {
                        Icon(
                            imageVector = if (byWordMode) Icons.Outlined.ViewAgenda else Icons.Outlined.ViewModule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (byWordMode) "Corrido" else "Palavras",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PronunciationSansFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            // Legend row: stressed syllable key + LTR hint for Hebrew verses
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append("FORTE")
                        }
                        append(" = sílaba tônica")
                        if (isHebrewRtlSource) {
                            append("  ·  leia da esquerda → direita")
                        }
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = PronunciationSansFamily,
                        fontSize = 11.5.sp,
                        letterSpacing = 0.25.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Body: Word-by-word legible pills OR flowing paragraph (always LTR for PT-BR)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                if (byWordMode && words.size > 1) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        words.forEach { word ->
                            if (word == "‖" || word == "│") {
                                Surface(
                                    color = accentColor.copy(alpha = if (word == "‖") 0.16f else 0.10f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                ) {
                                    Text(
                                        text = if (word == "‖") "‖ pausa" else "│",
                                        fontFamily = PronunciationSansFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (11.5f * fontScale).sp,
                                        color = accentColor,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        0.75.dp,
                                        MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    PhoneticGuideText(
                                        phoneticText = word,
                                        accentColor = accentColor,
                                        fontSize = (15.5f * fontScale).sp,
                                        lineHeight = (22f * fontScale).sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PhoneticGuideText(
                            phoneticText = phoneticText,
                            accentColor = accentColor,
                            fontSize = (15.5f * fontScale).sp,
                            lineHeight = (25f * fontScale).sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun buildPhoneticAnnotatedString(
    text: String,
    accentColor: Color,
    baseColor: Color,
    separatorColor: Color
): AnnotatedString = buildAnnotatedString {
    val words = text.split(" ")
    words.forEachIndexed { wIdx, word ->
        if (wIdx > 0) append("   ")
        if (word == "‖" || word == "│") {
            withStyle(
                SpanStyle(
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(word)
            }
            return@forEachIndexed
        }
        val syllables = word.split("-")
        syllables.forEachIndexed { sIdx, syl ->
            if (sIdx > 0) {
                withStyle(
                    SpanStyle(
                        color = separatorColor,
                        fontWeight = FontWeight.Normal
                    )
                ) {
                    append(" · ")
                }
            }
            val letters = syl.filter { it.isLetter() }
            val isStressed = letters.isNotEmpty() && letters.all { it.isUpperCase() }
            if (isStressed) {
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        textDecoration = TextDecoration.Underline
                    )
                ) {
                    append(syl)
                }
            } else {
                withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = baseColor)) {
                    append(syl)
                }
            }
        }
    }
}

fun formatSpeechRateLabel(rate: Float): String = when {
    rate < 0.9f -> "0,75x"
    rate > 1.15f -> "1,25x"
    else -> "1,0x"
}

@Composable
fun AudioMiniPlayerBar(
    audioState: AudioPlaybackState,
    onCycleSpeed: () -> Unit,
    onRetry: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = audioState.status != AudioStatus.IDLE

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        val isError = audioState.status == AudioStatus.ERROR
        val containerColor = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }
        val contentColor = if (isError) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }

        Surface(
            color = containerColor,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("audio_mini_player")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (audioState.status) {
                    AudioStatus.LOADING -> {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    AudioStatus.PLAYING -> {
                        Icon(
                            imageVector = Icons.Outlined.GraphicEq,
                            contentDescription = "Reproduzindo áudio",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    AudioStatus.ERROR -> {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = "Erro de áudio",
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    AudioStatus.IDLE -> Unit
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isError) {
                            audioState.errorMessage ?: "Erro ao reproduzir áudio"
                        } else {
                            audioState.title
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = when (audioState.status) {
                        AudioStatus.LOADING -> "Gerando áudio de pronúncia…"
                        AudioStatus.PLAYING -> audioState.activeEngine?.label ?: "Reproduzindo"
                        AudioStatus.ERROR -> audioState.title
                        AudioStatus.IDLE -> ""
                    }
                    if (subtitle.isNotEmpty()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (isError) {
                    IconButton(
                        onClick = onRetry,
                        modifier = Modifier.testTag("audio_mini_retry")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Tentar novamente",
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onStop,
                        modifier = Modifier.testTag("audio_mini_close")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Fechar aviso",
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    TextButton(
                        onClick = onCycleSpeed,
                        modifier = Modifier.testTag("audio_mini_speed")
                    ) {
                        Text(
                            text = formatSpeechRateLabel(audioState.speechRate),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    IconButton(
                        onClick = onStop,
                        modifier = Modifier.testTag("audio_mini_stop")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Stop,
                            contentDescription = "Parar áudio",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
