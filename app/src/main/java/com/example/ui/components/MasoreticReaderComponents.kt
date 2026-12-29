package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MasoreticProcessor
import com.example.data.local.PhoneticPronunciationEngine
import com.example.data.model.HebrewPronunciationStyle
import com.example.data.model.KetivQereVariant
import com.example.data.model.MasoreticDisplayMode
import com.example.data.model.MasoreticPauseMark
import com.example.data.model.MasoreticVerseData
import com.example.data.model.PauseLevel
import com.example.data.model.PronunciationViewMode
import com.example.data.remote.AudioPlaybackState
import com.example.data.remote.AudioStatus
import com.example.ui.theme.GreekScriptFamily
import com.example.ui.theme.HebrewScriptFamily
import com.example.ui.theme.PronunciationSansFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MasoreticModeBar(
    displayMode: MasoreticDisplayMode,
    pronunciationViewMode: PronunciationViewMode,
    accentColor: Color,
    onDisplayModeChange: (MasoreticDisplayMode) -> Unit,
    onPronunciationViewModeChange: (PronunciationViewMode) -> Unit,
    onOpenSymbolGuide: () -> Unit,
    onOpenMasoreticHub: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("masoretic_mode_bar")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("masoretic_mode_bar_toggle"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MenuBook,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "WLC · ${displayMode.shortLabel} · ${pronunciationViewMode.shortLabel}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Recolher opções massoréticas" else "Expandir opções massoréticas",
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CAMADA HEBRAICA (WLC)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            ),
                            color = accentColor
                        )
                        TextButton(
                            onClick = onOpenSymbolGuide,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_masoretic_symbols_from_reader")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoStories,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Símbolos",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1
                            )
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MasoreticDisplayMode.entries.forEach { mode ->
                            FilterChip(
                                selected = displayMode == mode,
                                onClick = { onDisplayModeChange(mode) },
                                label = {
                                    Text(
                                        text = mode.shortLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("masoretic_mode_chip_${mode.name.lowercase()}")
                            )
                        }
                    }

                    Text(
                        text = displayMode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PRONÚNCIA HEBRAICA",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = onOpenMasoreticHub,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_masoretic_hub_from_reader")
                        ) {
                            Text(
                                text = "Estúdio AT",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1
                            )
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PronunciationViewMode.entries.forEach { mode ->
                            FilterChip(
                                selected = pronunciationViewMode == mode,
                                onClick = { onPronunciationViewModeChange(mode) },
                                label = {
                                    Text(
                                        text = mode.shortLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("pron_view_chip_${mode.name.lowercase()}")
                            )
                        }
                    }
                    Text(
                        text = "Fontes: Open Scriptures Hebrew Bible Project (WLC, CC BY 4.0) · LXX Swete 1930 (Domínio Público)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
fun MasoreticComparisonPanel(
    data: MasoreticVerseData,
    fontScale: Float,
    accentColor: Color,
    lxxAccentColor: Color
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CompareArrows,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "COMPARAÇÃO · MASSORÉTICO × CONSONANTAL × LXX",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = accentColor
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val sideBySide = maxWidth >= 560.dp
            if (sideBySide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ComparisonBlock(
                        modifier = Modifier.weight(1f),
                        label = "Massorético Completo (WLC)",
                        badgeColor = accentColor,
                        text = data.wlcFull,
                        isHebrew = true,
                        fontScale = fontScale
                    )
                    ComparisonBlock(
                        modifier = Modifier.weight(1f),
                        label = "Consonantal (Sem vogais)",
                        badgeColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        text = data.consonantal,
                        isHebrew = true,
                        fontScale = fontScale
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ComparisonBlock(
                        modifier = Modifier.fillMaxWidth(),
                        label = "Massorético Completo (WLC · Niqqud + Te'amim)",
                        badgeColor = accentColor,
                        text = data.wlcFull,
                        isHebrew = true,
                        fontScale = fontScale
                    )
                    ComparisonBlock(
                        modifier = Modifier.fillMaxWidth(),
                        label = "Consonantal (Sem vogais)",
                        badgeColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        text = data.consonantal,
                        isHebrew = true,
                        fontScale = fontScale
                    )
                }
            }
        }

        // Septuagint Greek (LXX) parallel block
        Surface(
            color = lxxAccentColor.copy(alpha = 0.08f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(0.75.dp, lxxAccentColor.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawRect(color = lxxAccentColor, size = Size(3.dp.toPx(), size.height))
                    }
                    .padding(start = 14.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Septuaginta Grega (LXX · Swete 1930)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    ),
                    color = lxxAccentColor
                )
                if (!data.lxxGreek.isNullOrBlank()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = data.lxxGreek,
                            fontFamily = GreekScriptFamily,
                            fontSize = (18f * fontScale).sp,
                            lineHeight = (27f * fontScale).sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Text(
                        text = data.lxxNote ?: "Sem paralelo direto para este versículo na Septuaginta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!data.lxxGreek.isNullOrBlank() && !data.lxxNote.isNullOrBlank()) {
                    Text(
                        text = data.lxxNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ComparisonBlock(
    modifier: Modifier,
    label: String,
    badgeColor: Color,
    text: String,
    isHebrew: Boolean,
    fontScale: Float
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(color = badgeColor, size = Size(3.dp.toPx(), size.height))
                }
                .padding(start = 14.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp
                ),
                color = badgeColor
            )
            CompositionLocalProvider(
                LocalLayoutDirection provides if (isHebrew) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                Text(
                    text = text,
                    fontFamily = if (isHebrew) HebrewScriptFamily else GreekScriptFamily,
                    fontSize = ((if (isHebrew) 23f else 18f) * fontScale).sp,
                    lineHeight = ((if (isHebrew) 40f else 27f) * fontScale).sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MasoreticAnnotationsRow(
    data: MasoreticVerseData,
    verseId: String,
    accentColor: Color,
    onClickKetivQere: () -> Unit,
    onClickPause: (MasoreticPauseMark) -> Unit
) {
    val visiblePauses = data.pauses
        .filter { it.level != PauseLevel.VERSE_END }
        .take(3)
    if (data.ketivQere.isEmpty() && visiblePauses.isEmpty()) return

    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (data.ketivQere.isNotEmpty()) {
            val count = data.ketivQere.size
            Surface(
                onClick = onClickKetivQere,
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("kq_badge_$verseId")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoStories,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (count == 1) "Ketiv / Qere · 1 variante" else "Ketiv / Qere · $count variantes",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        visiblePauses.forEach { pause ->
            Surface(
                onClick = { onClickPause(pause) },
                color = accentColor.copy(alpha = 0.08f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(0.5.dp, accentColor.copy(alpha = 0.35f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("pause_chip_${pause.symbolId}_$verseId")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = pause.symbol,
                        fontFamily = HebrewScriptFamily,
                        fontSize = 16.sp,
                        color = accentColor
                    )
                    Text(
                        text = pause.namePt,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun DualHebrewPronunciationSection(
    wlcText: String,
    verseId: String,
    referenceLabel: String,
    viewMode: PronunciationViewMode,
    accentColor: Color,
    fontScale: Float,
    audioState: AudioPlaybackState,
    onSpeakStyle: (String, String, String, HebrewPronunciationStyle) -> Unit
) {
    val showSephardic = viewMode == PronunciationViewMode.SEPHARDIC || viewMode == PronunciationViewMode.BOTH
    val showTiberian = viewMode == PronunciationViewMode.TIBERIAN || viewMode == PronunciationViewMode.BOTH

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (showSephardic) {
            val sephText = MasoreticProcessor.pronounceWithPauses(
                wlcFull = wlcText,
                style = HebrewPronunciationStyle.SEPHARDIC_MODERN
            )
            if (sephText.isNotBlank()) {
                OrganizedPronunciationBlock(
                    phoneticText = sephText,
                    traditionLabel = "Sefardita Moderna · com pausas dos te'amim",
                    accentColor = accentColor,
                    isHebrewRtlSource = true,
                    fontScale = fontScale,
                    testTag = "verse_phonetic_seph_$verseId"
                )
            }
        }

        if (showTiberian) {
            val tibText = MasoreticProcessor.pronounceWithPauses(
                wlcFull = wlcText,
                style = HebrewPronunciationStyle.TIBERIAN_CLASSICAL
            )
            if (tibText.isNotBlank()) {
                OrganizedPronunciationBlock(
                    phoneticText = tibText,
                    traditionLabel = "Tiberiana Clássica · com pausas dos te'amim",
                    accentColor = MaterialTheme.colorScheme.primary,
                    isHebrewRtlSource = true,
                    fontScale = fontScale,
                    testTag = "verse_phonetic_tib_$verseId"
                )
            }
        }

        if (viewMode == PronunciationViewMode.BOTH) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TraditionAudioButton(
                    modifier = Modifier.weight(1f),
                    targetId = "verse:$verseId:he:seph",
                    label = "Ouvir Sefardita",
                    accent = accentColor,
                    audioState = audioState,
                    onClick = {
                        onSpeakStyle(
                            "verse:$verseId:he:seph",
                            "$referenceLabel · Sefardita",
                            wlcText,
                            HebrewPronunciationStyle.SEPHARDIC_MODERN
                        )
                    }
                )
                TraditionAudioButton(
                    modifier = Modifier.weight(1f),
                    targetId = "verse:$verseId:he:tib",
                    label = "Ouvir Tiberiana",
                    accent = MaterialTheme.colorScheme.primary,
                    audioState = audioState,
                    onClick = {
                        onSpeakStyle(
                            "verse:$verseId:he:tib",
                            "$referenceLabel · Tiberiana",
                            wlcText,
                            HebrewPronunciationStyle.TIBERIAN_CLASSICAL
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun TraditionAudioButton(
    modifier: Modifier,
    targetId: String,
    label: String,
    accent: Color,
    audioState: AudioPlaybackState,
    onClick: () -> Unit
) {
    val isLoading = audioState.targetId == targetId && audioState.status == AudioStatus.LOADING
    val isPlaying = audioState.targetId == targetId && audioState.status == AudioStatus.PLAYING

    if (isPlaying) {
        FilledTonalButton(
            onClick = onClick,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            modifier = modifier
                .heightIn(min = 48.dp)
                .testTag("audio_btn_$targetId")
        ) {
            Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "Parar",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1
            )
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            border = BorderStroke(0.75.dp, accent.copy(alpha = 0.5f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            modifier = modifier
                .heightIn(min = 48.dp)
                .testTag("audio_btn_$targetId")
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = accent,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Icon(Icons.Outlined.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KetivQereBottomSheet(
    referenceLabel: String,
    variants: List<KetivQereVariant>,
    audioState: AudioPlaybackState,
    onSpeakVariant: (String, String, String, HebrewPronunciationStyle) -> Unit,
    onCountStrong: (String) -> Unit,
    onOpenSymbolGuide: () -> Unit,
    onAskAi: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Ketiv / Qere · $referenceLabel",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Os massoretas preservaram as consoantes escritas no pergaminho (Ketiv) e registraram a leitura tradicional vocalizada (Qere) para a proclamação pública.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            variants.forEachIndexed { idx, v ->
                val sephQ = if (v.qere.isNotBlank()) {
                    PhoneticPronunciationEngine.pronounceHebrew(v.qere, HebrewPronunciationStyle.SEPHARDIC_MODERN)
                } else ""
                val tibQ = if (v.qere.isNotBlank()) {
                    PhoneticPronunciationEngine.pronounceHebrew(v.qere, HebrewPronunciationStyle.TIBERIAN_CLASSICAL)
                } else ""

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "KETIV (Escrito)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = v.ketiv.ifBlank { "— (ausente)" },
                                    fontFamily = HebrewScriptFamily,
                                    fontSize = 24.sp,
                                    lineHeight = 36.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "QERE (Lido)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = v.qere.ifBlank { "— (não lido)" },
                                    fontFamily = HebrewScriptFamily,
                                    fontSize = 24.sp,
                                    lineHeight = 36.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        if (sephQ.isNotBlank() || tibQ.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (sephQ.isNotBlank()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = "Sefardita:",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            PhoneticGuideText(
                                                phoneticText = sephQ,
                                                accentColor = MaterialTheme.colorScheme.secondary,
                                                fontSize = 14.sp,
                                                lineHeight = 20.sp
                                            )
                                        }
                                    }
                                    if (tibQ.isNotBlank()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = "Tiberiana:",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            PhoneticGuideText(
                                                phoneticText = tibQ,
                                                accentColor = MaterialTheme.colorScheme.primary,
                                                fontSize = 14.sp,
                                                lineHeight = 20.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (v.explanationPt.isNotBlank()) {
                            Text(
                                text = v.explanationPt,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (v.qere.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TraditionAudioButton(
                                    modifier = Modifier.weight(1f),
                                    targetId = "kq:${referenceLabel}:$idx:seph",
                                    label = "Sefardita",
                                    accent = MaterialTheme.colorScheme.secondary,
                                    audioState = audioState,
                                    onClick = {
                                        onSpeakVariant(
                                            "kq:${referenceLabel}:$idx:seph",
                                            "Qere · ${v.qere}",
                                            v.qere,
                                            HebrewPronunciationStyle.SEPHARDIC_MODERN
                                        )
                                    }
                                )
                                TraditionAudioButton(
                                    modifier = Modifier.weight(1f),
                                    targetId = "kq:${referenceLabel}:$idx:tib",
                                    label = "Tiberiana",
                                    accent = MaterialTheme.colorScheme.primary,
                                    audioState = audioState,
                                    onClick = {
                                        onSpeakVariant(
                                            "kq:${referenceLabel}:$idx:tib",
                                            "Qere · ${v.qere}",
                                            v.qere,
                                            HebrewPronunciationStyle.TIBERIAN_CLASSICAL
                                        )
                                    }
                                )
                            }
                        }

                        if (v.strongCode.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onCountStrong(v.strongCode)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Contar ocorrências de ${v.strongCode}")
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenSymbolGuide()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text("Guia K/Q", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = {
                        val summary = variants.joinToString("; ") {
                            "Ketiv '${it.ketiv}' vs Qere '${it.qere}'" +
                                if (it.strongCode.isNotBlank()) " (${it.strongCode})" else ""
                        }
                        onDismiss()
                        onAskAi(
                            "Explique detalhadamente em português (BR) a variante massorética Ketiv/Qere em $referenceLabel: $summary. Aborde diferença gramatical/morfológica, motivo textual e impacto na tradução."
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Explicar IA", maxLines = 1)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PauseAccentBottomSheet(
    pause: MasoreticPauseMark,
    referenceLabel: String,
    onOpenSymbolInGuide: (String) -> Unit,
    onAskAi: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = pause.symbol,
                        fontFamily = HebrewScriptFamily,
                        fontSize = 36.sp,
                        lineHeight = 52.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
                Column {
                    Text(
                        text = pause.level.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = pause.namePt,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = pause.nameHebrew,
                        fontFamily = HebrewScriptFamily,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = pause.rolePt,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Nos guias de pronúncia deste versículo, os divisores ‖ (pausa principal) e │ (pausa secundária) indicam onde respirar segundo os massoretas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenSymbolInGuide(pause.symbolId)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text("Ver no Guia", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = {
                        onDismiss()
                        onAskAi(
                            "Explique como o acento de cantilação massorético ${pause.namePt} (${pause.nameHebrew}) divide a sintaxe e o sentido teológico em $referenceLabel."
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Explicar IA", maxLines = 1)
                }
            }
        }
    }
}
