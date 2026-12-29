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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.corpus.MasoreticSymbolCatalog
import com.example.data.model.HebrewPronunciationStyle
import com.example.data.model.MasoreticSymbolCategory
import com.example.data.model.MasoreticSymbolEntry
import com.example.data.model.Testament
import com.example.data.remote.AudioPlaybackState
import com.example.data.remote.AudioStatus
import com.example.ui.components.AudioMiniPlayerBar
import com.example.ui.components.PhoneticGuideText
import com.example.ui.components.testamentAccentColor
import com.example.ui.components.testamentContainerColor
import com.example.ui.components.testamentOnContainerColor
import com.example.ui.theme.HebrewScriptFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasoreticSymbolGuideScreen(
    initialSymbolId: String? = null,
    audioState: AudioPlaybackState = AudioPlaybackState(),
    onSpeakHebrewStyle: (String, String, String, HebrewPronunciationStyle) -> Unit,
    onOpenExamplePassage: (String) -> Unit,
    onCycleSpeechRate: () -> Unit,
    onRetryAudio: () -> Unit,
    onStopAudio: () -> Unit,
    onBack: () -> Unit
) {
    val accent = testamentAccentColor(Testament.OLD)
    val initialEntry = remember(initialSymbolId) {
        initialSymbolId?.let { MasoreticSymbolCatalog.byId(it) }
    }
    var selectedCategory by remember(initialEntry) {
        mutableStateOf<MasoreticSymbolCategory?>(initialEntry?.category)
    }
    val listState = rememberLazyListState()

    val filteredEntries = remember(selectedCategory) {
        val cat = selectedCategory
        if (cat == null) MasoreticSymbolCatalog.entries else MasoreticSymbolCatalog.byCategory(cat)
    }

    LaunchedEffect(initialEntry) {
        if (initialEntry != null) {
            val idx = filteredEntries.indexOfFirst { it.id == initialEntry.id }
            if (idx >= 0) {
                listState.animateScrollToItem(idx + 2)
            }
        }
    }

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
                        modifier = Modifier.testTag("masoretic_guide_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "Símbolos Massoréticos",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Niqqud · Daguesh · Te'amim · Ketiv/Qere",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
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
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "guide_intro") {
                    Text(
                        text = "Toque em \"Sem sinal\" para comparar o exemplo como num pergaminho antigo e ouça cada pronúncia nas tradições Sefardita e Tiberiana.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item(key = "categories") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("Todos (${MasoreticSymbolCatalog.entries.size})", maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sym_cat_all")
                            )
                        }
                        items(MasoreticSymbolCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.shortLabel, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sym_cat_${cat.name.lowercase()}")
                            )
                        }
                    }
                }

                items(items = filteredEntries, key = { it.id }) { entry ->
                    MasoreticSymbolCard(
                        entry = entry,
                        isHighlighted = entry.id == initialSymbolId,
                        accentColor = accent,
                        audioState = audioState,
                        onSpeakStyle = onSpeakHebrewStyle,
                        onOpenExamplePassage = { onOpenExamplePassage(entry.passageId) }
                    )
                }

                item(key = "bottom_pad") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MasoreticSymbolCard(
    entry: MasoreticSymbolEntry,
    isHighlighted: Boolean,
    accentColor: androidx.compose.ui.graphics.Color,
    audioState: AudioPlaybackState,
    onSpeakStyle: (String, String, String, HebrewPronunciationStyle) -> Unit,
    onOpenExamplePassage: () -> Unit
) {
    var showWithoutMark by remember(entry.id) { mutableStateOf(false) }
    val sephTargetId = "sym:${entry.id}:seph"
    val tibTargetId = "sym:${entry.id}:tib"
    val sephLoading = audioState.targetId == sephTargetId && audioState.status == AudioStatus.LOADING
    val sephPlaying = audioState.targetId == sephTargetId && audioState.status == AudioStatus.PLAYING
    val tibLoading = audioState.targetId == tibTargetId && audioState.status == AudioStatus.LOADING
    val tibPlaying = audioState.targetId == tibTargetId && audioState.status == AudioStatus.PLAYING

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (isHighlighted) 1.5.dp else 0.75.dp,
            color = if (isHighlighted) accentColor else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("masoretic_symbol_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = testamentContainerColor(Testament.OLD),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = entry.glyph,
                        fontFamily = HebrewScriptFamily,
                        fontSize = 26.sp,
                        lineHeight = 40.sp,
                        color = testamentOnContainerColor(Testament.OLD),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.category.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        ),
                        color = accentColor
                    )
                    Text(
                        text = entry.namePt,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = entry.nameHebrew,
                            fontFamily = HebrewScriptFamily,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "· ${entry.unicodeHex}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = entry.functionPt,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Interactive compare box: With mark vs Without mark
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (showWithoutMark) "EXEMPLO SEM SINAL (CONSONANTAL)" else "EXEMPLO COM SINAL MASSORÉTICO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.4.sp
                            ),
                            color = if (showWithoutMark) MaterialTheme.colorScheme.onSurfaceVariant else accentColor,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { showWithoutMark = !showWithoutMark },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sym_toggle_mark_${entry.id}")
                        ) {
                            Icon(
                                imageVector = if (showWithoutMark) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (showWithoutMark) "Com sinal" else "Sem sinal", maxLines = 1)
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = if (showWithoutMark) entry.exampleWithoutMark else entry.exampleWithMark,
                            fontFamily = HebrewScriptFamily,
                            fontSize = 26.sp,
                            lineHeight = 42.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text(
                        text = "Significado: ${entry.exampleMeaningPt}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Sefardita Moderna",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accentColor
                        )
                        PhoneticGuideText(
                            phoneticText = entry.phoneticSephardic,
                            accentColor = accentColor,
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tiberiana Clássica",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        PhoneticGuideText(
                            phoneticText = entry.phoneticTiberian,
                            accentColor = MaterialTheme.colorScheme.primary,
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onSpeakStyle(
                                    sephTargetId,
                                    "${entry.namePt} · Sefardita",
                                    entry.exampleWithMark,
                                    HebrewPronunciationStyle.SEPHARDIC_MODERN
                                )
                            },
                            border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = accentColor),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            when {
                                sephLoading -> CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(14.dp), color = accentColor)
                                sephPlaying -> Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                else -> Icon(Icons.Outlined.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (sephPlaying) "Parar" else "Sefardita", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                onSpeakStyle(
                                    tibTargetId,
                                    "${entry.namePt} · Tiberiana",
                                    entry.exampleWithMark,
                                    HebrewPronunciationStyle.TIBERIAN_CLASSICAL
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            when {
                                tibLoading -> CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                                tibPlaying -> Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                else -> Icon(Icons.Outlined.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (tibPlaying) "Parar" else "Tiberiana", maxLines = 1)
                        }
                    }
                }
            }

            if (entry.tipPt.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = entry.tipPt,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            TextButton(
                onClick = onOpenExamplePassage,
                modifier = Modifier
                    .align(Alignment.End)
                    .heightIn(min = 48.dp)
                    .testTag("sym_open_ref_${entry.id}")
            ) {
                Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ver em ${entry.referenceLabel}")
            }
        }
    }
}
