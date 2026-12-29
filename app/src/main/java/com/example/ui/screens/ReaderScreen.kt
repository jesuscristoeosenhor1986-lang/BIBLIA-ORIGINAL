package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FullBibleStore
import com.example.data.local.MasoreticProcessor
import com.example.data.local.ParallelReference
import com.example.data.local.ParentheticalNote
import com.example.data.local.ParentheticalNotesExtractor
import com.example.data.local.PhoneticPronunciationEngine
import com.example.data.local.ReaderSettings
import com.example.data.local.VerseMarkerEntity
import com.example.data.model.ReferenceCatalogEntry
import com.example.data.model.BibleCatalog
import com.example.data.model.DisplayMode
import com.example.data.model.GreekPronunciationStyle
import com.example.data.model.HebrewPronunciationStyle
import com.example.data.model.HighlightColor
import com.example.data.model.InterlinearWord
import com.example.data.model.MasoreticDisplayMode
import com.example.data.model.MasoreticPauseMark
import com.example.data.model.MasoreticVerseData
import com.example.data.model.Passage
import com.example.data.model.PronunciationTextMode
import com.example.data.model.PronunciationViewMode
import com.example.data.corpus.TranslationCatalog
import com.example.data.model.ComparedVerseEntry
import com.example.data.model.Testament
import com.example.data.model.Verse
import com.example.data.model.VoiceEngineMode
import com.example.data.remote.AudioPlaybackState
import com.example.data.remote.AudioStatus
import com.example.data.remote.LexiconEntryPtBr
import com.example.data.remote.VerseAnalysisFocus
import com.example.ui.ChapterTranslationState
import com.example.ui.VerseAnalysisUiState
import com.example.ui.components.AudioMiniPlayerBar
import com.example.ui.components.CommercialVersionInfoSheet
import com.example.ui.components.DualHebrewPronunciationSection
import com.example.ui.components.KetivQereBottomSheet
import com.example.ui.components.MasoreticAnnotationsRow
import com.example.ui.components.MasoreticComparisonPanel
import com.example.ui.components.MasoreticModeBar
import com.example.ui.components.OrganizedPronunciationBlock
import com.example.ui.components.PauseAccentBottomSheet
import com.example.ui.components.PhoneticGuideText
import com.example.ui.components.TestamentBadge
import com.example.ui.components.TranslationQuickPickerSheet
import com.example.ui.components.TransliterationLine
import com.example.ui.components.VerseParentheticalAndParallelsSheet
import com.example.ui.components.VerseTranslationsComparisonSheet
import com.example.ui.components.highlightColorValue
import com.example.ui.components.testamentAccentColor
import com.example.ui.components.testamentContainerColor
import com.example.ui.components.testamentOnContainerColor
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.GreekScriptFamily
import com.example.ui.theme.HebrewScriptFamily
import com.example.ui.theme.PronunciationSansFamily
import com.example.ui.theme.ReaderThemeMode
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    passage: Passage,
    focusVerseId: String?,
    previousPassageId: String?,
    nextPassageId: String?,
    curatedChapters: Set<Int> = emptySet(),
    settings: ReaderSettings,
    markers: Map<String, VerseMarkerEntity>,
    audioState: AudioPlaybackState = AudioPlaybackState(),
    onBack: () -> Unit,
    onOpenPassage: (String) -> Unit,
    onOpenAlphabetGuide: (Testament) -> Unit,
    onOpenCulturalContext: (Testament) -> Unit = {},
    onFetchLexiconPtBr: (suspend (InterlinearWord, Testament) -> Result<LexiconEntryPtBr>)? = null,
    onCountOccurrences: (String) -> Unit = {},
    onOpenBooksMenu: (() -> Unit)? = null,
    onToggleBookmark: (String) -> Unit,
    onSetHighlight: (String, HighlightColor) -> Unit,
    onThemeChange: (ReaderThemeMode) -> Unit,
    onDisplayModeChange: (DisplayMode) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onShowOriginalChange: (Boolean) -> Unit,
    onShowNotesChange: (Boolean) -> Unit,
    onHebrewPronunciationChange: (HebrewPronunciationStyle) -> Unit = {},
    onGreekPronunciationChange: (GreekPronunciationStyle) -> Unit = {},
    onPronunciationTextModeChange: (PronunciationTextMode) -> Unit = {},
    onVoiceEngineModeChange: (VoiceEngineMode) -> Unit = {},
    onSpeechRateChange: (Float) -> Unit = {},
    onSpeakVerseOriginal: (Passage, Verse) -> Unit = { _, _ -> },
    onSpeakVersePortuguese: (Passage, Verse) -> Unit = { _, _ -> },
    onSpeakWord: (InterlinearWord, Boolean) -> Unit = { _, _ -> },
    onCycleSpeechRate: () -> Unit = {},
    onRetryAudio: () -> Unit = {},
    onStopAudio: () -> Unit = {},
    verseAnalysisFocus: VerseAnalysisFocus = VerseAnalysisFocus.EXEGESIS,
    verseAnalysisState: VerseAnalysisUiState = VerseAnalysisUiState.Idle,
    onAnalyzeVerse: (Passage, Verse, VerseAnalysisFocus) -> Unit = { _, _, _ -> },
    onClearVerseAnalysis: () -> Unit = {},
    chapterCulturalState: VerseAnalysisUiState = VerseAnalysisUiState.Idle,
    onAnalyzeChapterCulture: (Passage, Boolean) -> Unit = { _, _ -> },
    onClearChapterCulture: () -> Unit = {},
    translatedVersesPtBr: Map<Int, String> = emptyMap(),
    translationState: ChapterTranslationState = ChapterTranslationState.Idle,
    showOriginalSource: Boolean = false,
    onTranslateChapter: () -> Unit = {},
    onToggleShowOriginalSource: () -> Unit = {},
    masoreticChapterData: Map<Int, MasoreticVerseData> = emptyMap(),
    onMasoreticDisplayModeChange: (MasoreticDisplayMode) -> Unit = {},
    onPronunciationViewModeChange: (PronunciationViewMode) -> Unit = {},
    onSpeakHebrewTradition: (String, String, String, HebrewPronunciationStyle) -> Unit = { _, _, _, _ -> },
    onOpenMasoreticSymbolGuide: (String?) -> Unit = {},
    onOpenMasoreticHub: () -> Unit = {},
    onAskAiAboutMasoretic: (String) -> Unit = {},
    activeTranslationChapter: Map<Int, String> = emptyMap(),
    activeTranslationLoading: Boolean = false,
    activeTranslationError: String? = null,
    verseComparisonEntries: List<ComparedVerseEntry> = emptyList(),
    cachedRemoteChapterCounts: Map<String, Int> = emptyMap(),
    onSelectActiveTranslation: (String) -> Unit = {},
    onLoadVerseComparisons: (Passage, Verse) -> Unit = { _, _ -> },
    onClearVerseComparisons: () -> Unit = {},
    onOpenTranslationsHub: () -> Unit = {},
    chapterCrossRefs: Map<Int, List<ParallelReference>> = emptyMap(),
    activeVerseParallels: List<ParallelReference> = emptyList(),
    activeVerseParentheticals: List<ParentheticalNote> = emptyList(),
    onLoadVerseStudyDetails: (Passage, Verse, String) -> Unit = { _, _, _ -> },
    onClearVerseStudyDetails: () -> Unit = {},
    onOpenThematicConcordance: () -> Unit = {},
    onOpenParallelVerse: (String, String) -> Unit = { pId, _ -> onOpenPassage(pId) }
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val listState = rememberLazyListState()

    var selectedWord by remember { mutableStateOf<InterlinearWord?>(null) }
    var analyzingVerse by remember { mutableStateOf<Verse?>(null) }
    var showChapterCultureSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showTranslationPicker by remember { mutableStateOf(false) }
    var showVersionDropdown by remember { mutableStateOf(false) }
    var commercialInfoEntry by remember { mutableStateOf<ReferenceCatalogEntry?>(null) }
    var studySheetTarget by remember { mutableStateOf<Pair<Verse, Int>?>(null) }
    var comparingVerse by remember { mutableStateOf<Verse?>(null) }
    val activeTranslationShort = remember(settings.activeTranslationId) {
        TranslationCatalog.findById(settings.activeTranslationId)?.shortCode
            ?: settings.activeTranslationId.uppercase().take(8)
    }
    val extraWorldTranslations = remember(
        settings.activeTranslationId,
        settings.comparisonTranslationIds,
        cachedRemoteChapterCounts
    ) {
        TranslationCatalog.featuredWorldTranslations.filter {
            it.id == settings.activeTranslationId ||
                it.id in settings.comparisonTranslationIds ||
                (cachedRemoteChapterCounts[it.id] ?: 0) > 0
        }.take(4)
    }
    var showChapterPicker by remember { mutableStateOf(false) }
    var activeKqVerse by remember { mutableStateOf<Pair<String, MasoreticVerseData>?>(null) }
    var activePauseInfo by remember { mutableStateOf<Pair<String, MasoreticPauseMark>?>(null) }

    val accentColor = testamentAccentColor(passage.testament)
    val needsPtBrTranslation = FullBibleStore.needsPtBrTranslation(passage.bookOrder)
    val isOldTestament = passage.testament == Testament.OLD

    LaunchedEffect(passage.id, focusVerseId, needsPtBrTranslation) {
        if (focusVerseId != null) {
            val idx = passage.verses.indexOfFirst { it.id == focusVerseId }
            if (idx >= 0) {
                val headerOffset = if (needsPtBrTranslation) 2 else 1
                listState.animateScrollToItem(idx + headerOffset)
            }
        } else {
            listState.scrollToItem(0)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                title = {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showChapterPicker = true }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("reader_chapter_picker_trigger")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${passage.bookNamePt} ${passage.chapter}",
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Escolher capítulo",
                                tint = accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = passage.bookNameOriginal,
                                fontFamily = if (passage.testament == Testament.OLD) {
                                    HebrewScriptFamily
                                } else {
                                    GreekScriptFamily
                                },
                                fontSize = 13.sp,
                                color = accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "· ${passage.bookTranslit}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                    }
                },
                actions = {
                    Box {
                        Surface(
                            onClick = { showVersionDropdown = true },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 36.dp)
                                .testTag("reader_topbar_version_dropdown")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = activeTranslationShort,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                    contentDescription = "Selecionar versão bíblica",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showVersionDropdown,
                            onDismissRequest = { showVersionDropdown = false },
                            modifier = Modifier
                                .widthIn(min = 248.dp, max = 300.dp)
                                .testTag("reader_version_dropdown_menu")
                        ) {
                            Text(
                                text = "PORTUGUÊS (OFFLINE)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                            TranslationCatalog.bundledPortuguese.forEach { meta ->
                                val selected = meta.id == settings.activeTranslationId
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = meta.shortCode,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = meta.name,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    },
                                    trailingIcon = if (selected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = "Ativa",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        showVersionDropdown = false
                                        onSelectActiveTranslation(meta.id)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Versão ativa: ${meta.shortCode}")
                                        }
                                    },
                                    modifier = Modifier.testTag("dropdown_version_${meta.shortCode.lowercase()}")
                                )
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                            Text(
                                text = "COMERCIAIS (LICENÇA EXIGIDA)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                ),
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                            TranslationCatalog.topBarCommercialVersions.forEach { entry ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = entry.shortCode,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = entry.name,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Lock,
                                            contentDescription = "Abrir online / ver alternativa",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    onClick = {
                                        showVersionDropdown = false
                                        commercialInfoEntry = entry
                                    },
                                    modifier = Modifier.testTag("dropdown_commercial_${entry.shortCode.lowercase()}")
                                )
                            }

                            if (extraWorldTranslations.isNotEmpty()) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                Text(
                                    text = "MUNDIAIS E HISTÓRICAS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                                extraWorldTranslations.forEach { meta ->
                                    val selected = meta.id == settings.activeTranslationId
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "${meta.shortCode} · ${meta.name}",
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        trailingIcon = if (selected) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Outlined.Check,
                                                    contentDescription = "Ativa",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else null,
                                        onClick = {
                                            showVersionDropdown = false
                                            onSelectActiveTranslation(meta.id)
                                        }
                                    )
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                            DropdownMenuItem(
                                text = { Text("Ver todas as versões (1.500+)…") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Language,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showVersionDropdown = false
                                    onOpenTranslationsHub()
                                },
                                modifier = Modifier.testTag("dropdown_open_translations_hub")
                            )
                            DropdownMenuItem(
                                text = { Text("Concordância Temática") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.AccountTree,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showVersionDropdown = false
                                    onOpenThematicConcordance()
                                },
                                modifier = Modifier.testTag("dropdown_open_thematic_concordance")
                            )
                            DropdownMenuItem(
                                text = { Text("Guia do Alfabeto") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.School,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showVersionDropdown = false
                                    onOpenAlphabetGuide(passage.testament)
                                }
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            showChapterCultureSheet = true
                            onAnalyzeChapterCulture(passage, false)
                        },
                        modifier = Modifier.testTag("reader_cultural_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccountBalance,
                            contentDescription = "Contexto cultural do capítulo"
                        )
                    }
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("reader_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Configurações de leitura"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                AudioMiniPlayerBar(
                    audioState = audioState,
                    onCycleSpeed = onCycleSpeechRate,
                    onRetry = onRetryAudio,
                    onStop = onStopAudio
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 2.dp,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { previousPassageId?.let(onOpenPassage) },
                            enabled = previousPassageId != null,
                            modifier = Modifier.testTag("prev_passage_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Anterior")
                        }

                        Text(
                            text = passage.referenceLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        TextButton(
                            onClick = { nextPassageId?.let(onOpenPassage) },
                            enabled = nextPassageId != null,
                            modifier = Modifier.testTag("next_passage_button")
                        ) {
                            Text("Próximo")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "header") {
                    PassageHeaderCard(
                        passage = passage,
                        displayMode = settings.displayMode,
                        activeTranslationShort = activeTranslationShort,
                        masoreticDisplayMode = settings.masoreticDisplayMode,
                        pronunciationViewMode = settings.pronunciationViewMode,
                        onDisplayModeChange = onDisplayModeChange,
                        onOpenTranslationPicker = { showTranslationPicker = true },
                        onMasoreticDisplayModeChange = onMasoreticDisplayModeChange,
                        onPronunciationViewModeChange = onPronunciationViewModeChange,
                        onOpenMasoreticSymbolGuide = { onOpenMasoreticSymbolGuide(null) },
                        onOpenMasoreticHub = onOpenMasoreticHub,
                        onOpenChapterCulture = {
                            showChapterCultureSheet = true
                            onAnalyzeChapterCulture(passage, false)
                        }
                    )
                }

                if (needsPtBrTranslation) {
                    item(key = "ptbr_translation_banner") {
                        ChapterPtBrTranslationBanner(
                            state = translationState,
                            hasAnyTranslation = translatedVersesPtBr.isNotEmpty(),
                            showOriginalSource = showOriginalSource,
                            totalVerses = passage.verses.size,
                            onToggleShowOriginal = onToggleShowOriginalSource,
                            onRetry = onTranslateChapter
                        )
                    }
                }

                items(items = passage.verses, key = { it.id }) { verse ->
                    val marker = markers[verse.id]
                    val isBookmarked = marker?.isBookmarked ?: false
                    val highlight = HighlightColor.fromKey(marker?.highlightColor)
                    val translatedText = translatedVersesPtBr[verse.number]
                    val altVersionText = if (settings.activeTranslationId != TranslationCatalog.PRIMARY_PT_ID) {
                        activeTranslationChapter[verse.number]
                    } else {
                        null
                    }
                    val effectiveVerse = when {
                        !showOriginalSource && !altVersionText.isNullOrBlank() ->
                            verse.copy(ptBrText = altVersionText)
                        !showOriginalSource && !translatedText.isNullOrBlank() ->
                            verse.copy(ptBrText = translatedText)
                        else -> verse
                    }
                    val masoreticData = if (isOldTestament) masoreticChapterData[verse.number] else null
                    val refLabel = "${passage.bookNamePt} ${passage.chapter}:${effectiveVerse.number}"
                    val parallelCount = chapterCrossRefs[verse.number]?.size ?: 0
                    val parenCount = ParentheticalNotesExtractor.countParentheticals(effectiveVerse.ptBrText)
                    VerseStudyCard(
                        passage = passage,
                        verse = effectiveVerse,
                        masoreticData = masoreticData,
                        settings = settings,
                        audioState = audioState,
                        isBookmarked = isBookmarked,
                        highlight = highlight,
                        isFocused = verse.id == focusVerseId,
                        parallelCount = parallelCount,
                        parentheticalCount = parenCount,
                        onOpenParentheticals = {
                            studySheetTarget = effectiveVerse to 0
                            onLoadVerseStudyDetails(passage, effectiveVerse, effectiveVerse.ptBrText)
                        },
                        onOpenParallels = {
                            studySheetTarget = effectiveVerse to 1
                            onLoadVerseStudyDetails(passage, effectiveVerse, effectiveVerse.ptBrText)
                        },
                        onWordClick = { selectedWord = it },
                        onSpeakOriginal = { onSpeakVerseOriginal(passage, effectiveVerse) },
                        onSpeakPortuguese = { onSpeakVersePortuguese(passage, effectiveVerse) },
                        onSpeakHebrewStyle = onSpeakHebrewTradition,
                        onOpenKetivQere = {
                            if (masoreticData != null && masoreticData.ketivQere.isNotEmpty()) {
                                activeKqVerse = refLabel to masoreticData
                            }
                        },
                        onOpenPauseInfo = { pause ->
                            activePauseInfo = refLabel to pause
                        },
                        onCompareTranslations = {
                            comparingVerse = effectiveVerse
                            onLoadVerseComparisons(passage, effectiveVerse)
                        },
                        onAnalyzeWithAi = {
                            analyzingVerse = effectiveVerse
                            onAnalyzeVerse(passage, effectiveVerse, verseAnalysisFocus)
                        },
                        onToggleBookmark = { onToggleBookmark(verse.id) },
                        onSetHighlight = { color -> onSetHighlight(verse.id, color) },
                        onCopyVerse = {
                            val sourceForCopy = masoreticData?.let {
                                MasoreticProcessor.textForMode(it, settings.masoreticDisplayMode)
                            } ?: effectiveVerse.originalText
                            val phonetic = if (masoreticData != null) {
                                MasoreticProcessor.pronounceWithPauses(masoreticData.wlcFull, settings.hebrewPronunciation)
                            } else {
                                PhoneticPronunciationEngine.pronounce(
                                    originalText = effectiveVerse.originalText,
                                    testament = passage.testament,
                                    hebrewStyle = settings.hebrewPronunciation,
                                    greekStyle = settings.greekPronunciation
                                )
                            }
                            val text = buildString {
                                append("$refLabel\n")
                                if (settings.showOriginalScript && sourceForCopy.isNotBlank()) {
                                    append("$sourceForCopy\n")
                                }
                                if (phonetic.isNotBlank()) {
                                    append("Pronúncia PT-BR: $phonetic\n")
                                }
                                if (effectiveVerse.transliteration.isNotBlank()) {
                                    append("${effectiveVerse.transliteration}\n")
                                }
                                append(effectiveVerse.ptBrText)
                            }
                            clipboard.setText(AnnotatedString(text))
                            scope.launch {
                                snackbarHostState.showSnackbar("Versículo copiado")
                            }
                        }
                    )
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    selectedWord?.let { word ->
        LexiconBottomSheet(
            word = word,
            testament = passage.testament,
            settings = settings,
            audioState = audioState,
            onSpeakWord = onSpeakWord,
            onFetchLexiconPtBr = onFetchLexiconPtBr,
            onCountOccurrences = onCountOccurrences,
            onDismiss = { selectedWord = null },
            onCopied = {
                scope.launch {
                    snackbarHostState.showSnackbar("Análise lexical copiada")
                }
            }
        )
    }

    analyzingVerse?.let { targetVerse ->
        VerseAiAnalysisSheet(
            passage = passage,
            verse = targetVerse,
            selectedFocus = verseAnalysisFocus,
            analysisState = verseAnalysisState,
            onSelectFocus = { focus ->
                onAnalyzeVerse(passage, targetVerse, focus)
            },
            onRetry = {
                onAnalyzeVerse(passage, targetVerse, verseAnalysisFocus)
            },
            onDismiss = {
                analyzingVerse = null
                onClearVerseAnalysis()
            },
            onCopied = {
                scope.launch {
                    snackbarHostState.showSnackbar("Análise com IA copiada")
                }
            }
        )
    }

    if (showChapterCultureSheet) {
        ChapterCulturalContextSheet(
            passage = passage,
            state = chapterCulturalState,
            onRetry = { onAnalyzeChapterCulture(passage, true) },
            onOpenFullGuide = {
                showChapterCultureSheet = false
                onClearChapterCulture()
                onOpenCulturalContext(passage.testament)
            },
            onDismiss = {
                showChapterCultureSheet = false
                onClearChapterCulture()
            },
            onCopied = {
                scope.launch {
                    snackbarHostState.showSnackbar("Contexto cultural copiado")
                }
            }
        )
    }

    if (showChapterPicker) {
        BibleCatalog.getBook(passage.bookOrder)?.let { book ->
            ChapterPickerSheet(
                book = book,
                currentChapter = passage.chapter,
                curatedChapters = curatedChapters,
                onSelectChapter = { ch ->
                    showChapterPicker = false
                    if (ch != passage.chapter) {
                        onOpenPassage(BibleCatalog.chapterId(book.order, ch))
                    }
                },
                onOpenBooksMenu = onOpenBooksMenu,
                onDismiss = { showChapterPicker = false }
            )
        }
    }

    if (showSettingsSheet) {
        ReaderSettingsSheet(
            settings = settings,
            onThemeChange = onThemeChange,
            onDisplayModeChange = onDisplayModeChange,
            onFontScaleChange = onFontScaleChange,
            onShowOriginalChange = onShowOriginalChange,
            onShowNotesChange = onShowNotesChange,
            onHebrewPronunciationChange = onHebrewPronunciationChange,
            onGreekPronunciationChange = onGreekPronunciationChange,
            onPronunciationTextModeChange = onPronunciationTextModeChange,
            onVoiceEngineModeChange = onVoiceEngineModeChange,
            onSpeechRateChange = onSpeechRateChange,
            onDismiss = { showSettingsSheet = false }
        )
    }

    activeKqVerse?.let { (refLabel, data) ->
        KetivQereBottomSheet(
            referenceLabel = refLabel,
            variants = data.ketivQere,
            audioState = audioState,
            onSpeakVariant = onSpeakHebrewTradition,
            onCountStrong = onCountOccurrences,
            onOpenSymbolGuide = { onOpenMasoreticSymbolGuide("kq_classic") },
            onAskAi = onAskAiAboutMasoretic,
            onDismiss = { activeKqVerse = null }
        )
    }

    activePauseInfo?.let { (refLabel, pause) ->
        PauseAccentBottomSheet(
            pause = pause,
            referenceLabel = refLabel,
            onOpenSymbolInGuide = { symbolId -> onOpenMasoreticSymbolGuide(symbolId) },
            onAskAi = onAskAiAboutMasoretic,
            onDismiss = { activePauseInfo = null }
        )
    }

    if (showTranslationPicker) {
        TranslationQuickPickerSheet(
            activeTranslationId = settings.activeTranslationId,
            comparisonIds = settings.comparisonTranslationIds,
            cachedRemoteCounts = cachedRemoteChapterCounts,
            onSelectTranslation = { tid ->
                onSelectActiveTranslation(tid)
                val short = TranslationCatalog.findById(tid)?.shortCode ?: tid.uppercase()
                scope.launch {
                    snackbarHostState.showSnackbar("Versão ativa: $short")
                }
            },
            onOpenTranslationsHub = onOpenTranslationsHub,
            onDismiss = { showTranslationPicker = false }
        )
    }

    comparingVerse?.let { targetVerse ->
        VerseTranslationsComparisonSheet(
            referenceLabel = "${passage.bookNamePt} ${passage.chapter}:${targetVerse.number}",
            entries = verseComparisonEntries,
            onSetActiveTranslation = { tid ->
                onSelectActiveTranslation(tid)
                val short = TranslationCatalog.findById(tid)?.shortCode ?: tid.uppercase()
                scope.launch {
                    snackbarHostState.showSnackbar("Versão ativa: $short")
                }
            },
            onCopyText = { code, text ->
                clipboard.setText(
                    AnnotatedString("${passage.bookNamePt} ${passage.chapter}:${targetVerse.number} ($code)\n$text")
                )
                scope.launch {
                    snackbarHostState.showSnackbar("Versículo ($code) copiado")
                }
            },
            onOpenTranslationsHub = {
                comparingVerse = null
                onClearVerseComparisons()
                onOpenTranslationsHub()
            },
            onDismiss = {
                comparingVerse = null
                onClearVerseComparisons()
            }
        )
    }

    commercialInfoEntry?.let { entry ->
        val bookCode = BibleCatalog.getBook(passage.bookOrder)?.code ?: "GEN"
        CommercialVersionInfoSheet(
            entry = entry,
            bookCode = bookCode,
            chapter = passage.chapter,
            bookNamePt = passage.bookNamePt,
            onUseOpenEquivalent = { equivalentId ->
                onSelectActiveTranslation(equivalentId)
                val short = TranslationCatalog.findById(equivalentId)?.shortCode ?: equivalentId.uppercase()
                scope.launch {
                    snackbarHostState.showSnackbar("Usando equivalente offline: $short")
                }
            },
            onOpenTranslationsHub = onOpenTranslationsHub,
            onDismiss = { commercialInfoEntry = null }
        )
    }

    studySheetTarget?.let { (targetVerse, initialTab) ->
        VerseParentheticalAndParallelsSheet(
            referenceLabel = "${passage.bookNamePt} ${passage.chapter}:${targetVerse.number}",
            initialTab = initialTab,
            parentheticalNotes = activeVerseParentheticals,
            parallelRefs = activeVerseParallels,
            onOpenParallel = { pId, fId ->
                studySheetTarget = null
                onClearVerseStudyDetails()
                onOpenParallelVerse(pId, fId)
            },
            onOpenThematicConcordance = {
                studySheetTarget = null
                onClearVerseStudyDetails()
                onOpenThematicConcordance()
            },
            onDismiss = {
                studySheetTarget = null
                onClearVerseStudyDetails()
            }
        )
    }

    LaunchedEffect(activeTranslationError) {
        if (!activeTranslationError.isNullOrBlank()) {
            snackbarHostState.showSnackbar(activeTranslationError)
        }
    }
    if (activeTranslationLoading) {
        // Non-blocking loading state reflected by version dropdown label
    }
}

@Composable
private fun PassageHeaderCard(
    passage: Passage,
    displayMode: DisplayMode,
    activeTranslationShort: String,
    masoreticDisplayMode: MasoreticDisplayMode,
    pronunciationViewMode: PronunciationViewMode,
    onDisplayModeChange: (DisplayMode) -> Unit,
    onOpenTranslationPicker: () -> Unit,
    onMasoreticDisplayModeChange: (MasoreticDisplayMode) -> Unit,
    onPronunciationViewModeChange: (PronunciationViewMode) -> Unit,
    onOpenMasoreticSymbolGuide: () -> Unit,
    onOpenMasoreticHub: () -> Unit,
    onOpenChapterCulture: () -> Unit
) {
    val accent = testamentAccentColor(passage.testament)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = passage.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            TestamentBadge(testament = passage.testament, compact = true)
            Text(
                text = "vv. ${passage.verseRangeLabel}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Text(
            text = passage.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Compact Testament-specific cultural context pill (48dp touch target)
        Surface(
            onClick = onOpenChapterCulture,
            color = testamentContainerColor(passage.testament).copy(alpha = 0.65f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(0.75.dp, accent.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("reader_cultural_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccountBalance,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = when (passage.testament) {
                        Testament.OLD -> "Contexto Cultural · Cultura Judaica (AT)"
                        Testament.NEW -> "Contexto Cultural · Judaica, Grega e Romana (NT)"
                        Testament.APOCRYPHA -> "Contexto Cultural · 2º Templo e Septuaginta (LXX)"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = testamentOnContainerColor(passage.testament),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Abrir contexto cultural",
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DisplayMode.entries.forEach { mode ->
                FilterChip(
                    selected = displayMode == mode,
                    onClick = { onDisplayModeChange(mode) },
                    label = {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("reader_chip_${mode.name.lowercase()}")
                )
            }
        }

        if (passage.testament == Testament.OLD) {
            Spacer(modifier = Modifier.height(4.dp))
            MasoreticModeBar(
                displayMode = masoreticDisplayMode,
                pronunciationViewMode = pronunciationViewMode,
                accentColor = accent,
                onDisplayModeChange = onMasoreticDisplayModeChange,
                onPronunciationViewModeChange = onPronunciationViewModeChange,
                onOpenSymbolGuide = onOpenMasoreticSymbolGuide,
                onOpenMasoreticHub = onOpenMasoreticHub
            )
        }

        if (displayMode == DisplayMode.INTERLINEAR) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = when (passage.testament) {
                    Testament.OLD -> "Toque em uma palavra para ver o léxico (←)."
                    Testament.NEW -> "Toque em uma palavra grega para abrir o léxico."
                    Testament.APOCRYPHA -> "Septuaginta (LXX). Use a IA para morfologia e exegese."
                },
                style = MaterialTheme.typography.bodySmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VerseStudyCard(
    passage: Passage,
    verse: Verse,
    masoreticData: MasoreticVerseData?,
    settings: ReaderSettings,
    audioState: AudioPlaybackState,
    isBookmarked: Boolean,
    highlight: HighlightColor,
    isFocused: Boolean,
    parallelCount: Int = 0,
    parentheticalCount: Int = 0,
    onOpenParentheticals: () -> Unit = {},
    onOpenParallels: () -> Unit = {},
    onWordClick: (InterlinearWord) -> Unit,
    onSpeakOriginal: () -> Unit,
    onSpeakPortuguese: () -> Unit,
    onSpeakHebrewStyle: (String, String, String, HebrewPronunciationStyle) -> Unit,
    onOpenKetivQere: () -> Unit,
    onOpenPauseInfo: (MasoreticPauseMark) -> Unit,
    onCompareTranslations: () -> Unit,
    onAnalyzeWithAi: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSetHighlight: (HighlightColor) -> Unit,
    onCopyVerse: () -> Unit
) {
    val accent = testamentAccentColor(passage.testament)
    val highlightTint = highlightColorValue(highlight)
    val stripeColor = highlightTint ?: accent.copy(alpha = if (isFocused) 1f else 0.45f)
    val cardBackground = highlightTint?.copy(alpha = 0.11f) ?: MaterialTheme.colorScheme.surface
    var showNote by remember(settings.showStudyNotes) { mutableStateOf(settings.showStudyNotes) }
    val scale = settings.fontScale

    val phoneticPt = remember(
        verse.originalText,
        passage.testament,
        settings.hebrewPronunciation,
        settings.greekPronunciation
    ) {
        PhoneticPronunciationEngine.pronounce(
            originalText = verse.originalText,
            testament = passage.testament,
            hebrewStyle = settings.hebrewPronunciation,
            greekStyle = settings.greekPronunciation
        )
    }
    val traditionLabel = if (passage.testament == Testament.OLD) {
        settings.hebrewPronunciation.label
    } else {
        settings.greekPronunciation.label
    }
    val showPhoneticBlock = phoneticPt.isNotBlank() &&
        settings.pronunciationTextMode != PronunciationTextMode.TRANSLIT_ONLY
    val showTranslitLine = settings.pronunciationTextMode != PronunciationTextMode.PHONETIC_PT_ONLY ||
        phoneticPt.isBlank()

    val origTargetId = "verse:${verse.id}:orig"
    val ptTargetId = "verse:${verse.id}:pt"
    val isOrigLoading = audioState.targetId == origTargetId && audioState.status == AudioStatus.LOADING
    val isOrigPlaying = audioState.targetId == origTargetId && audioState.status == AudioStatus.PLAYING
    val isPtLoading = audioState.targetId == ptTargetId && audioState.status == AudioStatus.LOADING
    val isPtPlaying = audioState.targetId == ptTargetId && audioState.status == AudioStatus.PLAYING
    val origLangShort = if (passage.testament == Testament.OLD) "Hebraico" else "Grego"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("verse_card_${verse.id}"),
        color = cardBackground,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (isFocused) 1.5.dp else 0.75.dp,
            color = if (isFocused) accent else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        color = stripeColor,
                        size = Size(4.dp.toPx(), size.height)
                    )
                }
                .padding(start = 18.dp, end = 14.dp, top = 8.dp, bottom = 14.dp)
        ) {
            // Header row: Verse badge + AI/copy/bookmark (dots wrap cleanly below if narrow)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = testamentContainerColor(passage.testament),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${verse.number}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = testamentOnContainerColor(passage.testament),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCompareTranslations,
                        modifier = Modifier.testTag("compare_verse_${verse.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CompareArrows,
                            contentDescription = "Comparar traduções",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onAnalyzeWithAi,
                        modifier = Modifier.testTag("ai_verse_${verse.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = "Analisar versículo com IA",
                            tint = accent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onCopyVerse,
                        modifier = Modifier.testTag("copy_verse_${verse.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copiar versículo",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_verse_${verse.id}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBookmarked) "Remover marcador" else "Salvar versículo",
                            tint = if (isBookmarked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Subtle highlight color selector row (never overflows or squeezes verse badge)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf(
                    HighlightColor.GOLD,
                    HighlightColor.OLIVE,
                    HighlightColor.LAPIS,
                    HighlightColor.TERRACOTTA
                ).forEach { colorOption ->
                    val swatch = highlightColorValue(colorOption) ?: Color.Transparent
                    val active = highlight == colorOption
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(if (active) 22.dp else 18.dp)
                            .clip(CircleShape)
                            .background(swatch.copy(alpha = if (active) 1f else 0.45f))
                            .then(
                                if (active) {
                                    Modifier.border(
                                        2.dp,
                                        MaterialTheme.colorScheme.onSurface,
                                        CircleShape
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { onSetHighlight(colorOption) }
                            .testTag("highlight_${colorOption.key}_${verse.id}")
                    )
                }
            }

                Spacer(modifier = Modifier.height(6.dp))

                if (masoreticData != null && settings.masoreticDisplayMode == MasoreticDisplayMode.PARALLEL_LXX) {
                    MasoreticComparisonPanel(
                        data = masoreticData,
                        fontScale = scale,
                        accentColor = accent,
                        lxxAccentColor = MaterialTheme.colorScheme.tertiary
                    )
                    if (showTranslitLine && verse.transliteration.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TransliterationLine(
                            text = verse.transliteration,
                            color = accent,
                            fontSize = (15f * scale).sp,
                            lineHeight = (22f * scale).sp
                        )
                    }
                } else {
                    when (settings.displayMode) {
                        DisplayMode.INTERLINEAR -> {
                            // When OT uses Consonantal or Full Cantillation, display the Masoretic strip above word chips
                            if (masoreticData != null && settings.showOriginalScript &&
                                settings.masoreticDisplayMode != MasoreticDisplayMode.NIQQUD
                            ) {
                                val displayedHeb = MasoreticProcessor.textForMode(
                                    masoreticData,
                                    settings.masoreticDisplayMode
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(0.5.dp, accent.copy(alpha = 0.28f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = settings.masoreticDisplayMode.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = accent
                                        )
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = displayedHeb,
                                                fontFamily = HebrewScriptFamily,
                                                fontSize = (24f * scale).sp,
                                                lineHeight = (40f * scale).sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            val isRtl = passage.testament == Testament.OLD
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                            ) {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    verse.words.forEach { word ->
                                        val wordDisplay = if (masoreticData != null && passage.testament == Testament.OLD) {
                                            when (settings.masoreticDisplayMode) {
                                                MasoreticDisplayMode.CONSONANTAL -> word.copy(
                                                    original = MasoreticProcessor.stripVowelsAndTeamim(word.original)
                                                )
                                                else -> word
                                            }
                                        } else {
                                            word
                                        }
                                        InterlinearWordChip(
                                            word = wordDisplay,
                                            testament = passage.testament,
                                            settings = settings,
                                            fontScale = scale,
                                            onClick = { onWordClick(word) }
                                        )
                                    }
                                }
                            }
                        }

                        DisplayMode.PARALLEL -> {
                            if (settings.showOriginalScript) {
                                val displayedOrig = masoreticData?.let {
                                    MasoreticProcessor.textForMode(it, settings.masoreticDisplayMode)
                                } ?: verse.originalText
                                CompositionLocalProvider(
                                    LocalLayoutDirection provides if (passage.testament == Testament.OLD) {
                                        LayoutDirection.Rtl
                                    } else {
                                        LayoutDirection.Ltr
                                    }
                                ) {
                                    Text(
                                        text = displayedOrig,
                                        fontFamily = if (passage.testament == Testament.OLD) {
                                            HebrewScriptFamily
                                        } else {
                                            GreekScriptFamily
                                        },
                                        fontSize = ((if (passage.testament == Testament.OLD) 24f else 19f) * scale).sp,
                                        lineHeight = ((if (passage.testament == Testament.OLD) 40f else 28f) * scale).sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            if (showTranslitLine && verse.transliteration.isNotBlank()) {
                                Text(
                                    text = "Transliteração",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = PronunciationSansFamily,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                TransliterationLine(
                                    text = verse.transliteration,
                                    color = accent,
                                    fontSize = (15.5f * scale).sp,
                                    lineHeight = (23f * scale).sp
                                )
                            }
                        }

                        DisplayMode.TRANSLIT_PT -> {
                            if (showTranslitLine && verse.transliteration.isNotBlank()) {
                                Text(
                                    text = "Transliteração",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = PronunciationSansFamily,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                TransliterationLine(
                                    text = verse.transliteration,
                                    color = accent,
                                    fontSize = (16f * scale).sp,
                                    lineHeight = (24f * scale).sp
                                )
                            }
                        }
                    }
                }

                if (masoreticData != null) {
                    MasoreticAnnotationsRow(
                        data = masoreticData,
                        verseId = verse.id,
                        accentColor = accent,
                        onClickKetivQere = onOpenKetivQere,
                        onClickPause = onOpenPauseInfo
                    )
                }

                if (masoreticData != null && settings.pronunciationTextMode != PronunciationTextMode.TRANSLIT_ONLY) {
                    Spacer(modifier = Modifier.height(10.dp))
                    DualHebrewPronunciationSection(
                        wlcText = masoreticData.wlcFull,
                        verseId = verse.id,
                        referenceLabel = "${passage.bookNamePt} ${passage.chapter}:${verse.number}",
                        viewMode = settings.pronunciationViewMode,
                        accentColor = accent,
                        fontScale = scale,
                        audioState = audioState,
                        onSpeakStyle = onSpeakHebrewStyle
                    )
                } else if (showPhoneticBlock) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OrganizedPronunciationBlock(
                        phoneticText = phoneticPt,
                        traditionLabel = traditionLabel,
                        accentColor = accent,
                        isHebrewRtlSource = passage.testament == Testament.OLD,
                        fontScale = scale,
                        testTag = "verse_phonetic_${verse.id}"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Português (BR)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(3.dp))
                val mutedParenColor = MaterialTheme.colorScheme.onSurfaceVariant
                val styledPtText = remember(verse.ptBrText, mutedParenColor) {
                    val raw = verse.ptBrText
                    val parenRegex = Regex("\\([^()]{1,260}\\)|\\[(MET|MTY|HYP|EUP|SIM|IRO|SYD|PRS|RTH|CHI|DOU|SAR|IDM|LIT)\\]")
                    if (!parenRegex.containsMatchIn(raw)) {
                        AnnotatedString(raw)
                    } else {
                        buildAnnotatedString {
                            append(raw)
                            parenRegex.findAll(raw).forEach { match ->
                                addStyle(
                                    style = SpanStyle(
                                        fontStyle = FontStyle.Italic,
                                        color = mutedParenColor
                                    ),
                                    start = match.range.first,
                                    end = match.range.last + 1
                                )
                            }
                        }
                    }
                }
                Text(
                    text = styledPtText,
                    fontFamily = EditorialSerifFamily,
                    fontSize = (17.5f * scale).sp,
                    lineHeight = (26.5f * scale).sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Parenthetical notes & ranked TSK cross-references chips
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        onClick = onOpenParentheticals,
                        shape = RoundedCornerShape(10.dp),
                        color = if (parentheticalCount > 0) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 34.dp)
                            .testTag("verse_parentheticals_${verse.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notes,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (parentheticalCount > 0) "Parênteses ($parentheticalCount)" else "Parênteses",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (parallelCount > 0) {
                        Surface(
                            onClick = onOpenParallels,
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            border = BorderStroke(0.5.dp, accent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 34.dp)
                                .testTag("verse_parallels_${verse.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountTree,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Paralelos ($parallelCount)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = accent
                                )
                            }
                        }
                    }
                }

                // Voice playback row: Original (Hebrew/Greek) + PT-BR
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isOrigPlaying) {
                        FilledTonalButton(
                            onClick = onSpeakOriginal,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = testamentContainerColor(passage.testament),
                                contentColor = testamentOnContainerColor(passage.testament)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("listen_orig_${verse.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stop,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Parar $origLangShort",
                                maxLines = 2,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = onSpeakOriginal,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("listen_orig_${verse.id}")
                        ) {
                            if (isOrigLoading) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Ouvir $origLangShort",
                                maxLines = 2,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    if (isPtPlaying) {
                        FilledTonalButton(
                            onClick = onSpeakPortuguese,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("listen_pt_${verse.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stop,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Parar PT-BR",
                                maxLines = 2,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = onSpeakPortuguese,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("listen_pt_${verse.id}")
                        ) {
                            if (isPtLoading) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Ouvir PT-BR",
                                maxLines = 2,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                if (verse.studyNote.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        onClick = { showNote = !showNote },
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lightbulb,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (showNote) "Nota de estudo" else "Ver nota de estudo",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = accent
                                )
                            }
                            AnimatedVisibility(
                                visible = showNote,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Text(
                                    text = verse.studyNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    lineHeight = 19.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                        }
                    }
                }
        }
    }
}

@Composable
private fun InterlinearWordChip(
    word: InterlinearWord,
    testament: Testament,
    settings: ReaderSettings,
    fontScale: Float,
    onClick: () -> Unit
) {
    val accent = testamentAccentColor(testament)
    val wordPhonetic = remember(
        word.original,
        testament,
        settings.hebrewPronunciation,
        settings.greekPronunciation,
        settings.pronunciationTextMode
    ) {
        if (settings.pronunciationTextMode == PronunciationTextMode.PHONETIC_PT_ONLY) {
            PhoneticPronunciationEngine.pronounce(
                originalText = word.original,
                testament = testament,
                hebrewStyle = settings.hebrewPronunciation,
                greekStyle = settings.greekPronunciation
            )
        } else {
            ""
        }
    }
    val subLine = if (settings.pronunciationTextMode == PronunciationTextMode.PHONETIC_PT_ONLY && wordPhonetic.isNotBlank()) {
        wordPhonetic
    } else {
        word.transliteration
    }

    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("word_chip_${word.strongCode}")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (settings.showOriginalScript) {
                    Text(
                        text = word.original,
                        fontFamily = if (testament == Testament.OLD) {
                            HebrewScriptFamily
                        } else {
                            GreekScriptFamily
                        },
                        fontSize = ((if (testament == Testament.OLD) 22f else 18f) * fontScale).sp,
                        lineHeight = ((if (testament == Testament.OLD) 30f else 24f) * fontScale).sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                }
                if (settings.pronunciationTextMode == PronunciationTextMode.PHONETIC_PT_ONLY && wordPhonetic.isNotBlank()) {
                    PhoneticGuideText(
                        phoneticText = wordPhonetic,
                        accentColor = accent,
                        fontSize = (13.5f * fontScale).sp,
                        lineHeight = (19f * fontScale).sp
                    )
                } else {
                    Text(
                        text = subLine,
                        fontFamily = PronunciationSansFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = (13.5f * fontScale).sp,
                        lineHeight = (18.5f * fontScale).sp,
                        letterSpacing = 0.3.sp,
                        color = accent,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = word.ptGloss,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = PronunciationSansFamily
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    fontSize = (11.5f * fontScale).sp
                )
            }
        }
    }
}

@Composable
private fun ChapterPtBrTranslationBanner(
    state: ChapterTranslationState,
    hasAnyTranslation: Boolean,
    showOriginalSource: Boolean,
    totalVerses: Int,
    onToggleShowOriginal: () -> Unit,
    onRetry: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ptbr_translation_banner"),
        shape = RoundedCornerShape(14.dp),
        color = when (state) {
            is ChapterTranslationState.Error -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
            is ChapterTranslationState.Ready -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        },
        border = BorderStroke(
            0.75.dp,
            when (state) {
                is ChapterTranslationState.Error -> MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            when (state) {
                is ChapterTranslationState.Translating -> {
                    val safeTotal = state.total.coerceAtLeast(1)
                    val progress = (state.done.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Traduzindo para Português (PT-BR)… ${state.done}/$safeTotal versículos (salvo offline)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }

                is ChapterTranslationState.Ready -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (showOriginalSource) {
                                "Exibindo fonte original (${if (state.fromCache) "PT-BR salvo offline" else "PT-BR pronto"})"
                            } else {
                                "PT-BR traduzido (salvo offline)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onToggleShowOriginal,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("toggle_original_source_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Translate,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (showOriginalSource) "Ver em PT-BR" else "Ver original")
                        }
                    }
                }

                is ChapterTranslationState.Error -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onRetry,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("retry_translate_chapter_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Traduzir")
                        }
                    }
                }

                ChapterTranslationState.Idle -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (hasAnyTranslation) {
                                "Tradução PT-BR disponível ($totalVerses vv.)"
                            } else {
                                "Este apócrifo está sendo preparado para leitura em PT-BR."
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = if (hasAnyTranslation) onToggleShowOriginal else onRetry,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                if (hasAnyTranslation) {
                                    if (showOriginalSource) "Ver em PT-BR" else "Ver original"
                                } else {
                                    "Traduzir para PT-BR"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

