package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FullBibleStore
import com.example.data.local.MasoreticProcessor
import com.example.data.model.BibleCatalog
import com.example.data.model.HebrewPronunciationStyle
import com.example.data.model.KetivQereVerseRef
import com.example.data.model.MasoreticBookSummary
import com.example.data.model.MasoreticDisplayMode
import com.example.data.model.MasoreticVerseData
import com.example.data.model.Testament
import com.example.data.remote.AudioPlaybackState
import com.example.data.remote.AudioStatus
import com.example.ui.components.AudioMiniPlayerBar
import com.example.ui.components.MasoreticComparisonPanel
import com.example.ui.components.testamentAccentColor
import com.example.ui.components.testamentContainerColor
import com.example.ui.components.testamentOnContainerColor
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.HebrewScriptFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MasoreticHubScreen(
    bookSummaries: List<MasoreticBookSummary>,
    ketivQereVerses: List<KetivQereVerseRef>,
    selectedBookOrder: Int?,
    isLoading: Boolean,
    previewVerse: MasoreticVerseData?,
    audioState: AudioPlaybackState,
    onLoadData: (Int?) -> Unit,
    onOpenChapterInMode: (Int, Int, String?, MasoreticDisplayMode) -> Unit,
    onOpenSymbolGuide: (String?) -> Unit,
    onSpeakHebrewStyle: (String, String, String, HebrewPronunciationStyle) -> Unit,
    onCycleSpeechRate: () -> Unit,
    onRetryAudio: () -> Unit,
    onStopAudio: () -> Unit,
    onBack: () -> Unit
) {
    val accent = testamentAccentColor(Testament.OLD)
    var showKqOnlyTab by remember { mutableStateOf(false) }
    var previewMode by remember { mutableStateOf(MasoreticDisplayMode.FULL_CANTILLATION) }

    LaunchedEffect(Unit) {
        onLoadData(selectedBookOrder)
    }

    val totalKqVerses = remember(bookSummaries) { bookSummaries.sumOf { it.kqVersesCount } }
    val totalKqVariants = remember(bookSummaries) { bookSummaries.sumOf { it.kqVariantsCount } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("masoretic_hub_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "Texto Massorético",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Códice de Leningrado (WLC) · Antigo Testamento",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onOpenSymbolGuide(null) },
                        modifier = Modifier.testTag("masoretic_hub_symbols_action")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = "Guia de símbolos massoréticos"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Box(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                AudioMiniPlayerBar(
                    audioState = audioState,
                    onCycleSpeed = onCycleSpeechRate,
                    onRetry = onRetryAudio,
                    onStop = onStopAudio
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "intro") {
                    Surface(
                        color = testamentContainerColor(Testament.OLD),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(0.75.dp, accent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "מַסּוֹרָה · TRADIÇÃO MASSORÉTICA",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = accent
                            )
                            Text(
                                text = "Hebraico completo com niqqud, te'amim e Ketiv/Qere",
                                style = MaterialTheme.typography.titleLarge,
                                color = testamentOnContainerColor(Testament.OLD)
                            )
                            Text(
                                text = "Todos os 39 livros do Antigo Testamento com o texto do Códice de Leningrado (WLC), sinais de cantilação (te'amim), comparação com a Septuaginta Grega (LXX Swete 1930) e pronúncia dupla (Sefardita e Tiberiana).",
                                style = MaterialTheme.typography.bodySmall,
                                color = testamentOnContainerColor(Testament.OLD).copy(alpha = 0.88f)
                            )
                            if (totalKqVariants > 0) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StatPill(label = "39 livros AT", color = accent)
                                    StatPill(label = "929 capítulos", color = accent)
                                    StatPill(label = "$totalKqVerses vv. Ketiv/Qere", color = accent)
                                    StatPill(label = "$totalKqVariants variantes", color = accent)
                                }
                            }
                        }
                    }
                }

                // Live Genesis 1:1 comparative preview
                previewVerse?.let { preview ->
                    item(key = "live_preview") {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                    Text(
                                        text = "Prévia interativa · Gênesis 1:1",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    TextButton(
                                        onClick = {
                                            onOpenChapterInMode(1, 1, null, previewMode)
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Abrir")
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    MasoreticDisplayMode.entries.forEach { mode ->
                                        FilterChip(
                                            selected = previewMode == mode,
                                            onClick = { previewMode = mode },
                                            label = { Text(mode.shortLabel, maxLines = 1) },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("hub_preview_chip_${mode.name.lowercase()}")
                                        )
                                    }
                                }

                                if (previewMode == MasoreticDisplayMode.PARALLEL_LXX) {
                                    MasoreticComparisonPanel(
                                        data = preview,
                                        fontScale = 1f,
                                        accentColor = accent,
                                        lxxAccentColor = MaterialTheme.colorScheme.tertiary
                                    )
                                } else {
                                    val text = MasoreticProcessor.textForMode(preview, previewMode)
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = text,
                                            fontFamily = HebrewScriptFamily,
                                            fontSize = 24.sp,
                                            lineHeight = 40.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val sephId = "hub_preview:seph"
                                    val tibId = "hub_preview:tib"
                                    val sephPlaying = audioState.targetId == sephId && audioState.status == AudioStatus.PLAYING
                                    val tibPlaying = audioState.targetId == tibId && audioState.status == AudioStatus.PLAYING
                                    OutlinedButton(
                                        onClick = {
                                            onSpeakHebrewStyle(
                                                sephId,
                                                "Gênesis 1:1 · Sefardita",
                                                preview.wlcFull,
                                                HebrewPronunciationStyle.SEPHARDIC_MODERN
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (sephPlaying) Icons.Filled.Stop else Icons.Outlined.VolumeUp,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (sephPlaying) "Parar" else "Sefardita", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            onSpeakHebrewStyle(
                                                tibId,
                                                "Gênesis 1:1 · Tiberiana",
                                                preview.wlcFull,
                                                HebrewPronunciationStyle.TIBERIAN_CLASSICAL
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (tibPlaying) Icons.Filled.Stop else Icons.Outlined.VolumeUp,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (tibPlaying) "Parar" else "Tiberiana", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }

                // Symbol guide entry card
                item(key = "symbol_guide_banner") {
                    Surface(
                        onClick = { onOpenSymbolGuide(null) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hub_open_symbol_guide_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoStories,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Guia Interativo de Símbolos Massoréticos",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Niqqud, daguesh, shin/sin, maqaf, meteg, te'amim, formas pausais e Ketiv/Qere com áudio",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Abrir guia",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Mode switch: Books (39) vs Ketiv/Qere Filter
                item(key = "browse_tabs") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = !showKqOnlyTab,
                                onClick = { showKqOnlyTab = false },
                                leadingIcon = {
                                    Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text("39 Livros do AT") },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("hub_tab_books")
                            )
                            FilterChip(
                                selected = showKqOnlyTab,
                                onClick = {
                                    showKqOnlyTab = true
                                    onLoadData(selectedBookOrder)
                                },
                                leadingIcon = {
                                    Icon(Icons.Outlined.FilterList, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text("Com Ketiv/Qere") },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("hub_tab_kq")
                            )
                        }

                        if (showKqOnlyTab && selectedBookOrder != null) {
                            val selectedName = BibleCatalog.getBook(selectedBookOrder)?.namePt ?: "Livro"
                            TextButton(
                                onClick = { onLoadData(null) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Filtrando por $selectedName · Limpar filtro")
                            }
                        }
                    }
                }

                if (isLoading && (bookSummaries.isEmpty() || (showKqOnlyTab && ketivQereVerses.isEmpty()))) {
                    item(key = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (!showKqOnlyTab) {
                    items(items = bookSummaries, key = { "book_${it.bookOrder}" }) { summary ->
                        Surface(
                            onClick = {
                                onOpenChapterInMode(
                                    summary.bookOrder,
                                    1,
                                    null,
                                    MasoreticDisplayMode.FULL_CANTILLATION
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hub_book_${summary.bookOrder}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = summary.bookNamePt,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${summary.sectionLabel} · ${summary.chaptersCount} cap.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (summary.kqVariantsCount > 0) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        FilledTonalButton(
                                            onClick = {
                                                showKqOnlyTab = true
                                                onLoadData(summary.bookOrder)
                                            },
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                            ),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(
                                                text = "Ver ${summary.kqVariantsCount} Ketiv/Qere",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = summary.nameOriginal,
                                    fontFamily = HebrewScriptFamily,
                                    fontSize = 20.sp,
                                    color = accent
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = ketivQereVerses,
                        key = { "kq_${it.bookOrder}_${it.chapter}_${it.verse}" }
                    ) { item ->
                        Surface(
                            onClick = {
                                val verseId = FullBibleStore.fullVerseId(item.bookOrder, item.chapter, item.verse)
                                onOpenChapterInMode(
                                    item.bookOrder,
                                    item.chapter,
                                    verseId,
                                    MasoreticDisplayMode.FULL_CANTILLATION
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .drawBehind {
                                        drawRect(color = accent, size = Size(3.5.dp.toPx(), size.height))
                                    }
                                    .padding(start = 16.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${item.bookNamePt} ${item.chapter}:${item.verse}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = accent
                                    )
                                    Text(
                                        text = if (item.variants.size == 1) "1 variante" else "${item.variants.size} variantes",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    item.variants.forEach { v ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(0.5.dp, accent.copy(alpha = 0.3f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "K: ${v.ketiv.ifBlank { "—" }}",
                                                    fontFamily = HebrewScriptFamily,
                                                    fontSize = 15.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = "→",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = accent
                                                )
                                                Text(
                                                    text = "Q: ${v.qere.ifBlank { "—" }}",
                                                    fontFamily = HebrewScriptFamily,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = accent
                                                )
                                            }
                                        }
                                    }
                                }

                                if (item.ptBrText.isNotBlank()) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    Text(
                                        text = item.ptBrText,
                                        fontFamily = EditorialSerifFamily,
                                        fontSize = 14.5.sp,
                                        lineHeight = 22.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "bottom_pad") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun StatPill(label: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.3f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
