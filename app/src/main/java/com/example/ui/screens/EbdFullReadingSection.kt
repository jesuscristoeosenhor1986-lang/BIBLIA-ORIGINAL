package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EbdLensEntry
import com.example.data.model.InterlinearWord
import com.example.data.model.Verse
import com.example.ui.components.TransliterationLine
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.GreekScriptFamily
import com.example.ui.theme.HebrewScriptFamily

data class EbdLoadedVerse(
    val bookOrder: Int,
    val bookAbbrev: String,
    val chapter: Int,
    val verse: Verse,
    val isHebrew: Boolean
)

data class EbdLessonFullTextState(
    val isLoading: Boolean = false,
    val goldenVerse: EbdLoadedVerse? = null,
    val readingVerses: List<EbdLoadedVerse> = emptyList(),
    val errorMessage: String? = null
)

private enum class EbdReadingDisplayMode(val label: String) {
    COMPLETE("Original + Translit. + PT"),
    INTERLINEAR("Interlinear (Strong)"),
    PORTUGUESE("Português Completo")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EbdGoldenTextGrammarCard(
    languageLabel: String,
    goldenVerse: EbdLoadedVerse?,
    isLoading: Boolean,
    grammarNote: String,
    onOpenInReader: ((bookOrder: Int, chapter: Int, verse: Int) -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surface,
        border = BorderStroke(0.75.dp, colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Translate,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Exegese Gramatical do Texto Áureo ($languageLabel)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colorScheme.primary
                    )
                }
                if (goldenVerse != null && onOpenInReader != null) {
                    IconButton(
                        onClick = {
                            onOpenInReader(
                                goldenVerse.bookOrder,
                                goldenVerse.chapter,
                                goldenVerse.verse.number
                            )
                        },
                        modifier = Modifier.testTag("ebd_open_golden_in_reader")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = "Abrir Texto Áureo no leitor",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (isLoading && goldenVerse == null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text(
                        text = "Carregando texto original da Bíblia offline…",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            } else if (goldenVerse != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.5.dp, colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${goldenVerse.bookAbbrev} ${goldenVerse.chapter}.${goldenVerse.verse.number} · ${if (goldenVerse.isHebrew) "Texto Massorético (Hebraico)" else "Texto Grego Koinê"}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colorScheme.primary
                        )
                        if (goldenVerse.verse.originalText.isNotBlank()) {
                            OriginalScriptBlock(
                                text = goldenVerse.verse.originalText,
                                isHebrew = goldenVerse.isHebrew,
                                fontSizeSp = 21
                            )
                        }
                        if (goldenVerse.verse.transliteration.isNotBlank()) {
                            TransliterationLine(
                                text = goldenVerse.verse.transliteration,
                                color = colorScheme.primary,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        }
                        if (goldenVerse.verse.words.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                goldenVerse.verse.words.forEach { word ->
                                    InterlinearWordChip(word = word, isHebrew = goldenVerse.isHebrew)
                                }
                            }
                        }
                    }
                }
            }

            if (grammarNote.isNotBlank()) {
                Text(
                    text = grammarNote,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = colorScheme.onSurface
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EbdFullBiblicalTextHeaderCard(
    readingRef: String,
    state: EbdLessonFullTextState,
    displayModeLabel: String,
    selectedModeIndex: Int,
    onSelectMode: (Int) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(0.75.dp, colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Texto Bíblico Completo (Sem Resumo)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colorScheme.primary
                    )
                }
                if (state.readingVerses.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${state.readingVerses.size} vers.",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Text(
                text = "Leitura Bíblica em Classe: $readingRef — carregada integralmente da base offline em Português, Hebraico/Grego original, transliteração e análise Strong ($displayModeLabel).",
                style = MaterialTheme.typography.bodySmall,
                lineHeight = 18.sp,
                color = colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EbdReadingDisplayMode.entries.forEachIndexed { idx, mode ->
                    FilterChip(
                        selected = selectedModeIndex == idx,
                        onClick = { onSelectMode(idx) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ebd_reading_mode_${mode.name.lowercase()}"),
                        label = { Text(mode.label) }
                    )
                }
            }

            if (state.isLoading && state.readingVerses.isEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text(
                        text = "Carregando todos os versículos da lição…",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            } else if (!state.errorMessage.isNullOrBlank() && state.readingVerses.isEmpty()) {
                Text(
                    text = state.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.error
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EbdFullVerseCard(
    item: EbdLoadedVerse,
    modeIndex: Int,
    onOpenInReader: (bookOrder: Int, chapter: Int, verse: Int) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val mode = EbdReadingDisplayMode.entries.getOrElse(modeIndex) { EbdReadingDisplayMode.COMPLETE }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(0.75.dp, colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${item.bookAbbrev} ${item.chapter}.${item.verse.number}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = { onOpenInReader(item.bookOrder, item.chapter, item.verse.number) },
                    modifier = Modifier.testTag("ebd_verse_reader_${item.bookOrder}_${item.chapter}_${item.verse.number}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = "Abrir ${item.bookAbbrev} ${item.chapter}.${item.verse.number} no leitor completo",
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (mode == EbdReadingDisplayMode.COMPLETE) {
                if (item.verse.originalText.isNotBlank()) {
                    OriginalScriptBlock(
                        text = item.verse.originalText,
                        isHebrew = item.isHebrew,
                        fontSizeSp = 21
                    )
                }
                if (item.verse.transliteration.isNotBlank()) {
                    TransliterationLine(
                        text = item.verse.transliteration,
                        color = colorScheme.primary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }
            } else if (mode == EbdReadingDisplayMode.INTERLINEAR) {
                if (item.verse.words.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item.verse.words.forEach { word ->
                            InterlinearWordChip(word = word, isHebrew = item.isHebrew)
                        }
                    }
                } else if (item.verse.originalText.isNotBlank()) {
                    OriginalScriptBlock(
                        text = item.verse.originalText,
                        isHebrew = item.isHebrew,
                        fontSizeSp = 20
                    )
                }
            }

            Text(
                text = item.verse.ptBrText,
                fontFamily = EditorialSerifFamily,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = colorScheme.onSurface
            )

            if (item.verse.studyNote.isNotBlank() && mode != EbdReadingDisplayMode.PORTUGUESE) {
                HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
                Text(
                    text = item.verse.studyNote,
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 18.sp,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun EbdLensesSectionCard(
    title: String,
    subtitle: String,
    isEschatological: Boolean,
    lenses: List<EbdLensEntry>
) {
    val colorScheme = MaterialTheme.colorScheme
    val accentBg = if (isEschatological) {
        colorScheme.tertiaryContainer.copy(alpha = 0.35f)
    } else {
        colorScheme.secondaryContainer.copy(alpha = 0.35f)
    }
    val accentBorder = if (isEschatological) {
        colorScheme.tertiary.copy(alpha = 0.35f)
    } else {
        colorScheme.secondary.copy(alpha = 0.35f)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = accentBg,
        border = BorderStroke(0.75.dp, accentBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isEschatological) Icons.Outlined.Public else Icons.Outlined.Balance,
                    contentDescription = null,
                    tint = if (isEschatological) colorScheme.tertiary else colorScheme.secondary,
                    modifier = Modifier.size(19.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            lenses.forEach { lens ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colorScheme.surface,
                    border = BorderStroke(0.5.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = lens.schoolName,
                                fontFamily = EditorialSerifFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (lens.focusLabel.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isEschatological) {
                                    colorScheme.tertiaryContainer
                                } else {
                                    colorScheme.secondaryContainer
                                }
                            ) {
                                Text(
                                    text = lens.focusLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isEschatological) {
                                        colorScheme.onTertiaryContainer
                                    } else {
                                        colorScheme.onSecondaryContainer
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = lens.analysis,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 21.sp,
                            color = colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun EbdLiveSourceLessonBanner(
    lessonNumber: Int,
    url: String,
    title: String,
    onOpenUrl: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        onClick = { onOpenUrl(url) },
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceContainerHigh,
        border = BorderStroke(0.5.dp, colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("ebd_open_live_lesson_source_$lessonNumber")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Fonte direta atualizada — Lição $lessonNumber",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colorScheme.primary
                )
                Text(
                    text = title.ifBlank { url },
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = "Abrir lição na fonte",
                tint = colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun OriginalScriptBlock(
    text: String,
    isHebrew: Boolean,
    fontSizeSp: Int
) {
    val colorScheme = MaterialTheme.colorScheme
    if (isHebrew) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = text,
                fontFamily = HebrewScriptFamily,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp + 11).sp,
                color = colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        Text(
            text = text,
            fontFamily = GreekScriptFamily,
            fontSize = (fontSizeSp - 2).sp,
            lineHeight = (fontSizeSp + 8).sp,
            color = colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun InterlinearWordChip(
    word: InterlinearWord,
    isHebrew: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(0.5.dp, colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (isHebrew) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = word.original,
                        fontFamily = HebrewScriptFamily,
                        fontSize = 17.sp,
                        color = colorScheme.onSurface
                    )
                }
            } else {
                Text(
                    text = word.original,
                    fontFamily = GreekScriptFamily,
                    fontSize = 15.sp,
                    color = colorScheme.onSurface
                )
            }
            if (word.transliteration.isNotBlank()) {
                Text(
                    text = word.transliteration,
                    style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                    color = colorScheme.primary
                )
            }
            if (word.ptGloss.isNotBlank()) {
                Text(
                    text = word.ptGloss,
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurface
                )
            }
            if (word.strongCode.isNotBlank() || word.morphology.isNotBlank()) {
                Text(
                    text = listOf(word.strongCode, word.morphology).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
