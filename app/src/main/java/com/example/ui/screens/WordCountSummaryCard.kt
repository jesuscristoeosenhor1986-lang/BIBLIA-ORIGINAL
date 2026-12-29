package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BookOccurrenceCount
import com.example.data.model.Testament
import com.example.data.model.WordCountSummary
import com.example.data.model.WordMatchMode
import com.example.ui.components.TestamentBadge
import com.example.ui.components.testamentAccentColor
import kotlin.math.roundToInt

@Composable
fun WordCountSummaryCard(
    summary: WordCountSummary,
    selectedBookFilter: Int?,
    onSelectBook: (Int) -> Unit,
    onOpenFullRanking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val otColor = testamentAccentColor(Testament.OLD)
    val ntColor = testamentAccentColor(Testament.NEW)
    val apocColor = testamentAccentColor(Testament.APOCRYPHA)
    val totalOcc = summary.totalOccurrences
    val hasApoc = summary.apocryphaOccurrences > 0
    val otPercent = if (totalOcc > 0) ((summary.otOccurrences * 100f) / totalOcc).roundToInt() else 0
    val apocPercent = if (totalOcc > 0 && hasApoc) ((summary.apocryphaOccurrences * 100f) / totalOcc).roundToInt() else 0
    val ntPercent = if (totalOcc > 0) (100 - otPercent - apocPercent).coerceAtLeast(0) else 0
    val topBooks = summary.bookCounts.take(5)
    val maxBookOcc = summary.bookCounts.maxOfOrNull { it.occurrences }?.coerceAtLeast(1) ?: 1

    val modeBadgeText = when {
        summary.isStrongQuery && !summary.strongCodeNormalized.isNullOrBlank() ->
            "Strong ${summary.strongCodeNormalized} · Original"
        summary.isOriginalScriptQuery ->
            "Original · ${summary.matchMode.label}"
        else ->
            "${summary.matchMode.label} · sem acentos"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("word_count_summary_card"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card header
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
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BarChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(7.dp)
                                .size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "CONTAGEM NA BÍBLIA",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = modeBadgeText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = if (summary.booksCount == 1) "1 livro" else "${summary.booksCount} livros",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Big metric counters: Occurrences & Verses
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCounterTile(
                    label = if (summary.totalOccurrences == 1) "Ocorrência" else "Ocorrências",
                    value = summary.totalOccurrences,
                    sublabel = "total no texto",
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    testTag = "word_count_total_occurrences",
                    modifier = Modifier.weight(1f)
                )
                StatCounterTile(
                    label = if (summary.totalVerses == 1) "Versículo" else "Versículos",
                    value = summary.totalVerses,
                    sublabel = "com pelo menos 1",
                    accentColor = MaterialTheme.colorScheme.onSurface,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    testTag = "word_count_total_verses",
                    modifier = Modifier.weight(1f)
                )
            }

            // AT vs NT proportional split
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Divisão entre Testamentos",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    if (summary.otOccurrences > 0) {
                        Box(
                            modifier = Modifier
                                .weight(summary.otOccurrences.toFloat())
                                .fillMaxHeight()
                                .background(otColor)
                        )
                    }
                    if (summary.ntOccurrences > 0) {
                        Box(
                            modifier = Modifier
                                .weight(summary.ntOccurrences.toFloat())
                                .fillMaxHeight()
                                .background(ntColor)
                        )
                    }
                    if (summary.apocryphaOccurrences > 0) {
                        Box(
                            modifier = Modifier
                                .weight(summary.apocryphaOccurrences.toFloat())
                                .fillMaxHeight()
                                .background(apocColor)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TestamentSplitLegend(
                        label = "AT",
                        occurrences = summary.otOccurrences,
                        verses = summary.otVerses,
                        percent = otPercent,
                        dotColor = otColor
                    )
                    TestamentSplitLegend(
                        label = "NT",
                        occurrences = summary.ntOccurrences,
                        verses = summary.ntVerses,
                        percent = ntPercent,
                        dotColor = ntColor,
                        alignEnd = !hasApoc
                    )
                    if (hasApoc) {
                        TestamentSplitLegend(
                            label = "AP",
                            occurrences = summary.apocryphaOccurrences,
                            verses = summary.apocryphaVerses,
                            percent = apocPercent,
                            dotColor = apocColor,
                            alignEnd = true
                        )
                    }
                }
            }

            // Top 5 book ranking
            if (topBooks.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (summary.booksCount > 5) {
                                "Top 5 livros com mais ocorrências"
                            } else {
                                "Ocorrências por livro"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Toque para filtrar",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    topBooks.forEachIndexed { index, bookCount ->
                        BookRankingRow(
                            rank = index + 1,
                            item = bookCount,
                            maxOccurrences = maxBookOcc,
                            isSelected = selectedBookFilter == bookCount.bookOrder,
                            onClick = { onSelectBook(bookCount.bookOrder) },
                            testTag = "ranking_book_${bookCount.bookOrder}"
                        )
                    }
                }

                if (summary.booksCount > 5) {
                    OutlinedButton(
                        onClick = onOpenFullRanking,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_full_ranking_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FormatListNumbered,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ver ranking completo (${summary.booksCount} livros)")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCounterTile(
    label: String,
    value: Int,
    sublabel: String,
    accentColor: Color,
    containerColor: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = formatNumberPt(value),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = accentColor,
                modifier = Modifier.testTag(testTag)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sublabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TestamentSplitLegend(
    label: String,
    occurrences: Int,
    verses: Int,
    percent: Int,
    dotColor: Color,
    alignEnd: Boolean = false
) {
    Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!alignEnd) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(
                text = "$label: ${formatNumberPt(occurrences)} ($percent%)",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (alignEnd) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }
        Text(
            text = "${formatNumberPt(verses)} ${if (verses == 1) "versículo" else "versículos"}",
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun BookRankingRow(
    rank: Int,
    item: BookOccurrenceCount,
    maxOccurrences: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val accent = testamentAccentColor(item.testament)
    val fraction = (item.occurrences.toFloat() / maxOccurrences.toFloat()).coerceIn(0.04f, 1f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            Color.Transparent
        },
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
        } else {
            null
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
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
                    Text(
                        text = "$rank.",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = item.bookNamePt,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    TestamentBadge(testament = item.testament, compact = true)
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Livro filtrado",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "${formatNumberPt(item.occurrences)}× · ${formatNumberPt(item.verses)}v",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = accent
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(accent)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookRankingBottomSheet(
    summary: WordCountSummary,
    selectedBookFilter: Int?,
    onSelectBook: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val maxOcc = summary.bookCounts.maxOfOrNull { it.occurrences }?.coerceAtLeast(1) ?: 1

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Ranking por livro bíblico",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "“${summary.query}” · ${formatNumberPt(summary.totalOccurrences)} ocorrências em ${summary.booksCount} ${if (summary.booksCount == 1) "livro" else "livros"}",
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (summary.isStrongQuery || summary.matchMode == WordMatchMode.EXACT_WORD) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (summary.isStrongQuery) {
                        "Contagem exata pelo código Strong no original."
                    } else {
                        "Modo palavra exata (ignorando acentos). Toque em um livro para filtrar."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                contentPadding = PaddingValues(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(
                    items = summary.bookCounts,
                    key = { _, item -> item.bookOrder }
                ) { index, item ->
                    BookRankingRow(
                        rank = index + 1,
                        item = item,
                        maxOccurrences = maxOcc,
                        isSelected = selectedBookFilter == item.bookOrder,
                        onClick = {
                            onSelectBook(item.bookOrder)
                            onDismiss()
                        },
                        testTag = "sheet_ranking_book_${item.bookOrder}"
                    )
                }
            }
        }
    }
}

internal fun formatNumberPt(value: Int): String {
    val s = value.toString()
    if (s.length <= 3) return s
    val sb = StringBuilder()
    var count = 0
    for (i in s.length - 1 downTo 0) {
        sb.append(s[i])
        count++
        if (count == 3 && i != 0) {
            sb.append('.')
            count = 0
        }
    }
    return sb.reverse().toString()
}
